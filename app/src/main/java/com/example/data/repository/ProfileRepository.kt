package com.example.data.repository

import com.example.data.local.ProfileDao
import com.example.data.model.Field
import com.example.data.model.Profile
import com.example.data.model.Section
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ProfileRepository(private val profileDao: ProfileDao) {

    val allProfiles: Flow<List<Profile>> = profileDao.getAllProfiles()

    fun getProfile(id: Int): Flow<Profile?> = profileDao.getProfileById(id)

    suspend fun getProfileOneShot(id: Int): Profile? = profileDao.getProfileByIdOneShot(id)

    suspend fun saveProfile(profile: Profile): Long {
        return profileDao.insertProfile(profile)
    }

    suspend fun deleteProfile(profile: Profile) {
        profileDao.deleteProfile(profile)
    }

    suspend fun deleteProfileById(id: Int) {
        profileDao.deleteProfileById(id)
    }

    /**
     * Creates a pre-populated default profile that the user can immediately customize.
     */
    fun generateDefaultProfile(name: String): Profile {
        val personalSec = Section(
            id = UUID.randomUUID().toString(),
            sectionTitle = "Personal Details",
            isSystemDefault = true,
            fields = listOf(
                Field(UUID.randomUUID().toString(), "Full Name", name, Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Email", "alex.carter@email.com", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Phone", "+1 (555) 019-2834", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Address", "San Francisco, California", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Date of Birth", "Oct 12, 1996", Field.TYPE_DATE),
                Field(UUID.randomUUID().toString(), "LinkedIn / Website", "linkedin.com/in/alexcarter", Field.TYPE_TEXT)
            )
        )

        val summarySec = Section(
            id = UUID.randomUUID().toString(),
            sectionTitle = "Professional Summary",
            isSystemDefault = true,
            fields = listOf(
                Field(
                    id = UUID.randomUUID().toString(),
                    fieldLabel = "Executive Summary",
                    fieldValue = "Innovative and detail-oriented Software Engineer with over 4 years of experience building responsive, user-centric mobile applications. Adept at collaborating in agile environments, solving complex UI challenges, and optimizing local storage systems.",
                    fieldType = Field.TYPE_MULTI_LINE
                )
            )
        )

        val experienceSec = Section(
            id = UUID.randomUUID().toString(),
            sectionTitle = "Work Experience",
            isSystemDefault = false,
            fields = listOf(
                Field(UUID.randomUUID().toString(), "Job Title", "Senior App Developer", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Company", "TechNova Labs", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Duration", "2022 - Present", Field.TYPE_TEXT),
                Field(
                    id = UUID.randomUUID().toString(),
                    fieldLabel = "Key Contributions",
                    fieldValue = "• Led the frontend development of 3 mobile applications, achieving a 4.9-star average rating.\n• Reduced page load times by 30% by implementing native caching and optimized asset rendering workflows.\n• Managed a team of 4 junior developers to consistently deliver high-quality code sprints on time.",
                    fieldType = Field.TYPE_MULTI_LINE
                )
            )
        )

        val educationSec = Section(
            id = UUID.randomUUID().toString(),
            sectionTitle = "Education",
            isSystemDefault = false,
            fields = listOf(
                Field(UUID.randomUUID().toString(), "Degree / Major", "B.S. in Computer Science", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "School / University", "State Tech University", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Graduation Year", "2018", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "GPA / Honors", "3.8/4.0 (Cum Laude)", Field.TYPE_TEXT)
            )
        )

        val skillsSec = Section(
            id = UUID.randomUUID().toString(),
            sectionTitle = "Core Skills",
            isSystemDefault = false,
            fields = listOf(
                Field(UUID.randomUUID().toString(), "Languages & Frameworks", "Kotlin, Jetpack Compose, Swift, React Native, Java", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Database & Storage", "SQLite, Android Room, CoreData, Realm", Field.TYPE_TEXT),
                Field(UUID.randomUUID().toString(), "Tools & Workflows", "Git, Docker, CI/CD, JIRA, Figma", Field.TYPE_TEXT)
            )
        )

        return Profile(
            name = name,
            showPhoto = true,
            photoShape = "CIRCLE",
            accentColor = "#00F2FE", // neon bright cyan/blue
            pageSize = "A4",
            sections = listOf(personalSec, summarySec, experienceSec, educationSec, skillsSec)
        )
    }
}
