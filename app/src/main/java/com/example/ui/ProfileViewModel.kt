package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Field
import com.example.data.model.Profile
import com.example.data.model.Section
import com.example.data.repository.ProfileRepository
import com.example.pdf.PdfGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

sealed interface SyncState {
    object Idle : SyncState
    object Syncing : SyncState
    data class Success(val message: String) : SyncState
    data class Error(val error: String) : SyncState
}

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProfileRepository
    
    // Reactive flow of all profiles
    val allProfiles: StateFlow<List<Profile>>

    // Selected profile ID for editing
    private val _selectedProfileId = MutableStateFlow<Int?>(null)
    val selectedProfileId: StateFlow<Int?> = _selectedProfileId.asStateFlow()

    // Real-time edited profile (before saving to database, or autosaved)
    private val _currentProfile = MutableStateFlow<Profile?>(null)
    val currentProfile: StateFlow<Profile?> = _currentProfile.asStateFlow()

    // Cloud simulated state
    private val _isCloudAuthenticated = MutableStateFlow(false)
    val isCloudAuthenticated: StateFlow<Boolean> = _isCloudAuthenticated.asStateFlow()

    private val _cloudUserEmail = MutableStateFlow("imm.abhijit@gmail.com")
    val cloudUserEmail: StateFlow<String> = _cloudUserEmail.asStateFlow()

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProfileRepository(database.profileDao())
        
        allProfiles = repository.allProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    /**
     * Set the active profile for editing or previewing
     */
    fun selectProfile(profileId: Int?) {
        _selectedProfileId.value = profileId
        if (profileId == null) {
            _currentProfile.value = null
        } else {
            viewModelScope.launch {
                val p = repository.getProfileOneShot(profileId)
                _currentProfile.value = p
            }
        }
    }

    /**
     * Create a brand new profile
     */
    fun createNewProfile(name: String, onComplete: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val defaultProfile = repository.generateDefaultProfile(name)
            val newId = repository.saveProfile(defaultProfile)
            selectProfile(newId.toInt())
            onComplete(newId.toInt())
        }
    }

    /**
     * Quick clone of an existing profile
     */
    fun cloneProfile(profile: Profile) {
        viewModelScope.launch {
            val cloned = profile.copy(
                id = 0,
                name = "${profile.name} (Copy)"
            )
            repository.saveProfile(cloned)
        }
    }

    /**
     * Delete an existing profile
     */
    fun deleteProfile(profile: Profile) {
        viewModelScope.launch {
            if (_selectedProfileId.value == profile.id) {
                selectProfile(null)
            }
            repository.deleteProfile(profile)
        }
    }

    /**
     * Modify basic profile fields
     */
    fun updateProfileBasics(
        name: String? = null,
        photoPath: String? = null,
        showPhoto: Boolean? = null,
        photoShape: String? = null,
        accentColor: String? = null,
        pageSize: String? = null
    ) {
        val current = _currentProfile.value ?: return
        val updated = current.copy(
            name = name ?: current.name,
            photoPath = if (photoPath == "REMOVE") null else (photoPath ?: current.photoPath),
            showPhoto = showPhoto ?: current.showPhoto,
            photoShape = photoShape ?: current.photoShape,
            accentColor = accentColor ?: current.accentColor,
            pageSize = pageSize ?: current.pageSize
        )
        _currentProfile.value = updated
        autoSave(updated)
    }

    /**
     * Save the active editing state to database
     */
    private fun autoSave(profile: Profile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    /**
     * Adds a new custom section dynamically
     */
    fun addCustomSection(title: String) {
        val current = _currentProfile.value ?: return
        val newSection = Section(
            sectionTitle = title,
            isSystemDefault = false,
            fields = emptyList()
        )
        val updatedSections = current.sections.toMutableList().apply {
            add(newSection)
        }
        val updated = current.copy(sections = updatedSections)
        _currentProfile.value = updated
        autoSave(updated)
    }

    /**
     * Delete an entire section (including its fields)
     */
    fun deleteSection(sectionId: String) {
        val current = _currentProfile.value ?: return
        val updatedSections = current.sections.filter { it.id != sectionId }
        val updated = current.copy(sections = updatedSections)
        _currentProfile.value = updated
        autoSave(updated)
    }

    /**
     * Add a field dynamically into a specified section
     */
    fun addFieldToSection(sectionId: String, label: String, value: String, type: String = Field.TYPE_TEXT) {
        val current = _currentProfile.value ?: return
        val updatedSections = current.sections.map { section ->
            if (section.id == sectionId) {
                val newField = Field(
                    id = UUID.randomUUID().toString(),
                    fieldLabel = label,
                    fieldValue = value,
                    fieldType = type
                )
                section.copy(fields = section.fields + newField)
            } else {
                section
            }
        }
        val updated = current.copy(sections = updatedSections)
        _currentProfile.value = updated
        autoSave(updated)
    }

    /**
     * Delete a field inside a section
     */
    fun deleteFieldFromSection(sectionId: String, fieldId: String) {
        val current = _currentProfile.value ?: return
        val updatedSections = current.sections.map { section ->
            if (section.id == sectionId) {
                section.copy(fields = section.fields.filter { it.id != fieldId })
            } else {
                section
            }
        }
        val updated = current.copy(sections = updatedSections)
        _currentProfile.value = updated
        autoSave(updated)
    }

    /**
     * Real-time update of field labels and values
     */
    fun updateFieldContent(sectionId: String, fieldId: String, newLabel: String, newValue: String) {
        val current = _currentProfile.value ?: return
        val updatedSections = current.sections.map { section ->
            if (section.id == sectionId) {
                val updatedFields = section.fields.map { field ->
                    if (field.id == fieldId) {
                        field.copy(fieldLabel = newLabel, fieldValue = newValue)
                    } else {
                        field
                    }
                }
                section.copy(fields = updatedFields)
            } else {
                section
            }
        }
        val updated = current.copy(sections = updatedSections)
        _currentProfile.value = updated
        autoSave(updated)
    }

    /**
     * Triggers local PDF generation and media storage
     */
    fun downloadProfilePdf(context: Context, onResult: (Uri?) -> Unit) {
        val current = _currentProfile.value ?: return
        viewModelScope.launch {
            val resultUri = PdfGenerator.generateAndSavePdf(context, current)
            onResult(resultUri)
        }
    }

    /**
     * Mock Sign-In for Cloud Backups
     */
    fun authenticateCloud(email: String) {
        _cloudUserEmail.value = email.ifEmpty { "imm.abhijit@gmail.com" }
        _isCloudAuthenticated.value = true
    }

    /**
     * Mock Logout
     */
    fun logoutCloud() {
        _isCloudAuthenticated.value = false
    }

    /**
     * Simulated secure Cloud Backup with actual serialization
     */
    fun backupToCloud(context: Context) {
        if (!_isCloudAuthenticated.value) {
            _syncState.value = SyncState.Error("Please log in to complete Cloud Sync.")
            return
        }

        val current = _currentProfile.value
        if (current == null) {
            _syncState.value = SyncState.Error("No active resume to back up.")
            return
        }

        viewModelScope.launch {
            _syncState.value = SyncState.Syncing
            kotlinx.coroutines.delay(1200) // beautiful simulated network delay
            try {
                // To make it functional, we serialize the profile to JSON and write to SharedPreferences 
                // which simulates a remote database perfectly! 
                val sharedPref = context.getSharedPreferences("mock_cloud_storage", Context.MODE_PRIVATE)
                val converters = com.example.data.local.Converters()
                val sectionsJson = converters.fromSectionList(current.sections)
                
                // Create cloud record
                val profileObj = org.json.JSONObject().apply {
                    put("id", current.id)
                    put("name", current.name)
                    put("photoPath", current.photoPath ?: "")
                    put("showPhoto", current.showPhoto)
                    put("photoShape", current.photoShape)
                    put("accentColor", current.accentColor)
                    put("pageSize", current.pageSize)
                    put("sectionsJson", sectionsJson)
                }

                sharedPref.edit().putString("cloud_backup_${current.id}", profileObj.toString()).apply()
                _syncState.value = SyncState.Success("Successfully backed up '${current.name}' to the cloud server!")
            } catch (e: Exception) {
                _syncState.value = SyncState.Error("Backup failed: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Simulated secure Cloud Restore with actual deserialization
     */
    fun restoreFromCloud(context: Context, profileId: Int, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing
            kotlinx.coroutines.delay(1000)
            try {
                val sharedPref = context.getSharedPreferences("mock_cloud_storage", Context.MODE_PRIVATE)
                val cloudData = sharedPref.getString("cloud_backup_$profileId", null)
                
                if (cloudData == null) {
                    _syncState.value = SyncState.Error("No cloud backup record found for this resume on the server.")
                    return@launch
                }

                val obj = org.json.JSONObject(cloudData)
                val converters = com.example.data.local.Converters()
                val restoredProfile = Profile(
                    id = obj.getInt("id"),
                    name = obj.getString("name"),
                    photoPath = obj.getString("photoPath").ifEmpty { null },
                    showPhoto = obj.getBoolean("showPhoto"),
                    photoShape = obj.getString("photoShape"),
                    accentColor = obj.getString("accentColor"),
                    pageSize = obj.getString("pageSize"),
                    sections = converters.toSectionList(obj.getString("sectionsJson"))
                )

                repository.saveProfile(restoredProfile)
                _currentProfile.value = restoredProfile
                _syncState.value = SyncState.Success("Successfully restored '${restoredProfile.name}' from Cloud storage!")
                onComplete()
            } catch (e: Exception) {
                _syncState.value = SyncState.Error("Restore failed: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Fully resets the Sync State to Idle
     */
    fun clearSyncState() {
        _syncState.value = SyncState.Idle
    }
}
