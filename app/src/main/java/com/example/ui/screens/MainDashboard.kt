package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.core.tween
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.Field
import com.example.data.model.Profile
import com.example.ui.ProfileViewModel
import com.example.ui.SyncState
import com.example.ui.components.GlassyCard
import com.example.ui.components.GlowingDivider
import com.example.ui.components.NeonButton
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(
    viewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentProfile by viewModel.currentProfile.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CosmicDarkBg, Color(0xFF040508))
                )
            )
    ) {
        Crossfade(
            targetState = currentProfile,
            animationSpec = tween(300),
            label = "ScreenNavigator"
        ) { profile ->
            if (profile == null) {
                ProfilesListScreen(
                    profiles = allProfiles,
                    onCreateNew = { name -> viewModel.createNewProfile(name) },
                    onSelect = { id -> viewModel.selectProfile(id) },
                    onDelete = { p -> viewModel.deleteProfile(p) },
                    onClone = { p -> viewModel.cloneProfile(p) }
                )
            } else {
                ProfileEditorScreen(
                    profile = profile,
                    viewModel = viewModel,
                    onBack = { viewModel.selectProfile(null) }
                )
            }
        }
    }
}

/**
 * Screen 1: Dashboard listing of existing profiles
 */
@Composable
fun ProfilesListScreen(
    profiles: List<Profile>,
    onCreateNew: (String) -> Unit,
    onSelect: (Int) -> Unit,
    onDelete: (Profile) -> Unit,
    onClone: (Profile) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = NeonBlue,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create New",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Elegant Cosmic Header Banner
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(NeonPurple.copy(alpha = 0.35f), NeonBlue.copy(alpha = 0.1f))
                        )
                    )
                    .border(1.dp, GlassBorderLight, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(
                        text = "BIODATA & RESUME",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonBlue,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Design the Future",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Craft premium resumes offline or backup safely to cloud.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "YOUR DOCUMENTS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            GlowingDivider(color = NeonBlue.copy(alpha = 0.4f), modifier = Modifier.padding(bottom = 16.dp))

            if (profiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = "No Profiles",
                            tint = TextMuted,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Resumes Created Yet",
                            fontSize = 16.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap + to design your first premium biodata",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(profiles) { profile ->
                        val themeColor = Color(android.graphics.Color.parseColor(profile.accentColor))
                        GlassyCard(
                            isHighlighted = true,
                            highlightColor = themeColor,
                            onClick = { onSelect(profile.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Shape avatar preview
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(if (profile.photoShape.uppercase() == "CIRCLE") CircleShape else RoundedCornerShape(6.dp))
                                            .background(themeColor.copy(alpha = 0.2f))
                                            .border(
                                                1.dp,
                                                themeColor,
                                                if (profile.photoShape.uppercase() == "CIRCLE") CircleShape else RoundedCornerShape(6.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (profile.photoPath != null) {
                                            AsyncImage(
                                                model = profile.photoPath,
                                                contentDescription = "Avatar",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = "Avatar",
                                                tint = themeColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    // Quick settings row
                                    Row {
                                        IconButton(
                                            onClick = { onClone(profile) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Clone",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(
                                            onClick = { onDelete(profile) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = NeonPink,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = profile.name.ifEmpty { "Untitled" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0x22FFFFFF), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = profile.pageSize.uppercase(),
                                            fontSize = 9.sp,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${profile.sections.size} Sections",
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "Open Details",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = "Edit",
                                        tint = themeColor,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .padding(start = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // New Profile creation Dialog
    if (showCreateDialog) {
        Dialog(onDismissRequest = { showCreateDialog = false }) {
            GlassyCard(
                isHighlighted = true,
                highlightColor = NeonBlue,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Create Premium Biodata",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text("Profile/Owner Name", color = TextSecondary) },
                    placeholder = { Text("e.g. Alex Carter", color = TextMuted) },
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = GlassBorderLight,
                        cursorColor = NeonBlue
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newProfileName.isNotBlank()) {
                                onCreateNew(newProfileName.trim())
                                showCreateDialog = false
                                newProfileName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Build", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Screen 2: Editor Workspace Screen containing custom panels and headers
 */
@Composable
fun ProfileEditorScreen(
    profile: Profile,
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    val accentColorInt = android.graphics.Color.parseColor(profile.accentColor)
    val accentColor = Color(accentColorInt)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            // Glassmorphic Fixed Top Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassBackground)
                    .border(BorderStroke(1.dp, GlassBorderLight), RoundedCornerShape(0.dp))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    // Directly editable title field
                    var isEditingName by remember { mutableStateOf(false) }
                    var tempName by remember { mutableStateOf(profile.name) }
                    
                    LaunchedEffect(profile.name) {
                        tempName = profile.name
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        if (isEditingName) {
                            OutlinedTextField(
                                value = tempName,
                                onValueChange = { tempName = it },
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentColor,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            viewModel.updateProfileBasics(name = tempName)
                                            isEditingName = false
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Save",
                                            tint = NeonGreen
                                        )
                                    }
                                }
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isEditingName = true }
                            ) {
                                Text(
                                    text = profile.name.ifEmpty { "Edit Name" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Name",
                                    tint = accentColor.copy(alpha = 0.8f),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(start = 6.dp)
                                )
                            }
                        }
                    }

                    // Quick Actions
                    IconButton(
                        onClick = {
                            viewModel.downloadProfilePdf(context) { uri ->
                                if (uri != null) {
                                    Toast.makeText(context, "PDF successfully downloaded to device!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Error saving PDF.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download PDF",
                            tint = accentColor
                        )
                    }

                    IconButton(
                        onClick = { selectedTab = 2 } // sync tab
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = "Cloud Backup",
                            tint = accentColor
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Switcher
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = accentColor,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = accentColor
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Sections Editor", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.List, contentDescription = "Sections") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Page & Style", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Palette, contentDescription = "Style") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Cloud Backup", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Sync, contentDescription = "Sync") }
                )
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        slideInHorizontally { width -> if (targetState > initialState) width else -width } togetherWith
                                slideOutHorizontally { width -> if (targetState > initialState) -width else width }
                    },
                    label = "TabContentAnimation"
                ) { targetTab ->
                    when (targetTab) {
                        0 -> SectionsEditorTab(profile, viewModel, accentColor)
                        1 -> StyleSettingsTab(profile, viewModel, accentColor, context)
                        2 -> CloudBackupTab(profile, viewModel, accentColor, context)
                    }
                }
            }
        }
    }
}

/**
 * Tab 1: Sections and Fields Editor Layout
 */
@Composable
fun SectionsEditorTab(
    profile: Profile,
    viewModel: ProfileViewModel,
    accentColor: Color
) {
    var showAddSectionDialog by remember { mutableStateOf(false) }
    var newSectionTitle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Row to create Custom Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DOCUMENT STRUCTURE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )
            
            TextButton(
                onClick = { showAddSectionDialog = true },
                colors = ButtonDefaults.textButtonColors(contentColor = NeonBlue)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Section", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Custom Section", fontWeight = FontWeight.Bold)
            }
        }

        GlowingDivider(color = accentColor.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 12.dp))

        // Lists of Sections and nested fields
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(profile.sections, key = { it.id }) { section ->
                var showAddFieldDialog by remember { mutableStateOf(false) }
                var fieldLabelInput by remember { mutableStateOf("") }
                var fieldValueInput by remember { mutableStateOf("") }
                var fieldTypeInput by remember { mutableStateOf(Field.TYPE_TEXT) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize() // elegant size expansion animations
                        .background(GlassBackground, RoundedCornerShape(16.dp))
                        .border(1.dp, GlassBorderLight, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    // Section Title Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = section.sectionTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (section.isSystemDefault) {
                                Text(
                                    text = "System Default",
                                    fontSize = 9.sp,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Add Field Button
                            IconButton(onClick = { showAddFieldDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.AddCircle,
                                    contentDescription = "Add Field",
                                    tint = accentColor
                                )
                            }
                            // Delete Section button
                            IconButton(onClick = { viewModel.deleteSection(section.id) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Section",
                                    tint = NeonPink
                                )
                            }
                        }
                    }

                    GlowingDivider(color = accentColor.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 10.dp))

                    if (section.fields.isEmpty()) {
                        Text(
                            text = "No fields inside this section yet. Click '+' to insert.",
                            fontSize = 11.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    } else {
                        // Render each field
                        section.fields.forEach { field ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .background(Color(0x0AFFFFFF), RoundedCornerShape(8.dp))
                                    .border(0.5.dp, GlassBorderLight.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Custom Label text field
                                    OutlinedTextField(
                                        value = field.fieldLabel,
                                        onValueChange = { newLabel ->
                                            viewModel.updateFieldContent(section.id, field.id, newLabel, field.fieldValue)
                                        },
                                        textStyle = TextStyle(color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = accentColor.copy(alpha = 0.5f),
                                            unfocusedBorderColor = Color.Transparent
                                        ),
                                        modifier = Modifier.weight(0.7f),
                                        singleLine = true
                                    )

                                    IconButton(
                                        onClick = { viewModel.deleteFieldFromSection(section.id, field.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Delete Field",
                                            tint = NeonPink,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Field Value Input box
                                if (field.fieldType == Field.TYPE_MULTI_LINE) {
                                    OutlinedTextField(
                                        value = field.fieldValue,
                                        onValueChange = { newValue ->
                                            viewModel.updateFieldContent(section.id, field.id, field.fieldLabel, newValue)
                                        },
                                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = accentColor,
                                            unfocusedBorderColor = GlassBorderLight.copy(alpha = 0.4f)
                                        ),
                                        minLines = 3,
                                        maxLines = 6,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = field.fieldValue,
                                        onValueChange = { newValue ->
                                            viewModel.updateFieldContent(section.id, field.id, field.fieldLabel, newValue)
                                        },
                                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = accentColor,
                                            unfocusedBorderColor = GlassBorderLight.copy(alpha = 0.4f)
                                        ),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Add Field Dialog inside Section
                if (showAddFieldDialog) {
                    Dialog(onDismissRequest = { showAddFieldDialog = false }) {
                        GlassyCard(isHighlighted = true, highlightColor = accentColor) {
                            Text(
                                text = "New Field in '${section.sectionTitle}'",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            OutlinedTextField(
                                value = fieldLabelInput,
                                onValueChange = { fieldLabelInput = it },
                                label = { Text("Field Label / Prompt", color = TextSecondary) },
                                textStyle = TextStyle(color = Color.White),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentColor, unfocusedBorderColor = GlassBorderLight),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = fieldValueInput,
                                onValueChange = { fieldValueInput = it },
                                label = { Text("Value", color = TextSecondary) },
                                textStyle = TextStyle(color = Color.White),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentColor, unfocusedBorderColor = GlassBorderLight),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text("Input Style:", fontSize = 12.sp, color = TextSecondary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = fieldTypeInput == Field.TYPE_TEXT,
                                    onClick = { fieldTypeInput = Field.TYPE_TEXT },
                                    label = { Text("Standard") }
                                )
                                FilterChip(
                                    selected = fieldTypeInput == Field.TYPE_DATE,
                                    onClick = { fieldTypeInput = Field.TYPE_DATE },
                                    label = { Text("Date") }
                                )
                                FilterChip(
                                    selected = fieldTypeInput == Field.TYPE_MULTI_LINE,
                                    onClick = { fieldTypeInput = Field.TYPE_MULTI_LINE },
                                    label = { Text("Paragraph") }
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showAddFieldDialog = false }) {
                                    Text("Cancel", color = TextSecondary)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (fieldLabelInput.isNotBlank()) {
                                            viewModel.addFieldToSection(section.id, fieldLabelInput.trim(), fieldValueInput, fieldTypeInput)
                                            showAddFieldDialog = false
                                            fieldLabelInput = ""
                                            fieldValueInput = ""
                                            fieldTypeInput = Field.TYPE_TEXT
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                                ) {
                                    Text("Add", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Section Dialog
    if (showAddSectionDialog) {
        Dialog(onDismissRequest = { showAddSectionDialog = false }) {
            GlassyCard(isHighlighted = true, highlightColor = accentColor) {
                Text(
                    text = "Add Custom Section",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = newSectionTitle,
                    onValueChange = { newSectionTitle = it },
                    label = { Text("Section Title", color = TextSecondary) },
                    placeholder = { Text("e.g. Projects, Certifications", color = TextMuted) },
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = GlassBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showAddSectionDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newSectionTitle.isNotBlank()) {
                                viewModel.addCustomSection(newSectionTitle.trim())
                                showAddSectionDialog = false
                                newSectionTitle = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = Color.Black)
                    ) {
                        Text("Add Section", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Tab 2: Style and Layout Configurations
 */
@Composable
fun StyleSettingsTab(
    profile: Profile,
    viewModel: ProfileViewModel,
    accentColor: Color,
    context: Context
) {
    // Media Picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                // Persist the selected image content Uri path
                viewModel.updateProfileBasics(photoPath = uri.toString())
            }
        }
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Document Dimensions Config
        item {
            GlassyCard(isHighlighted = false) {
                Text(
                    text = "PAGE CONFIGURATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Configure standard workspace dimensions for printing and rendering layout.",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // A4 Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(55.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (profile.pageSize.uppercase() == "A4") accentColor.copy(alpha = 0.15f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (profile.pageSize.uppercase() == "A4") accentColor else GlassBorderLight,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.updateProfileBasics(pageSize = "A4") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("A4 Format", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("210 x 297 mm", color = TextSecondary, fontSize = 9.sp)
                        }
                    }

                    // Letter Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(55.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (profile.pageSize.uppercase() == "LETTER") accentColor.copy(alpha = 0.15f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (profile.pageSize.uppercase() == "LETTER") accentColor else GlassBorderLight,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.updateProfileBasics(pageSize = "LETTER") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Letter Format", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("8.5 x 11 inches", color = TextSecondary, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // Photo Uploader & Shape toggles
        item {
            GlassyCard(isHighlighted = false) {
                Text(
                    text = "PROFILE PHOTO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Circle or square preview container
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(if (profile.photoShape.uppercase() == "CIRCLE") CircleShape else RoundedCornerShape(12.dp))
                            .background(Color(0x1AFFFFFF))
                            .border(
                                2.dp,
                                accentColor,
                                if (profile.photoShape.uppercase() == "CIRCLE") CircleShape else RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profile.photoPath != null) {
                            AsyncImage(
                                model = profile.photoPath,
                                contentDescription = "Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Add Picture",
                                tint = accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row {
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Pick Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            if (profile.photoPath != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { viewModel.updateProfileBasics(photoPath = "REMOVE") },
                                    border = BorderStroke(1.dp, NeonPink),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonPink),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Clear", fontSize = 12.sp)
                                }
                            }
                        }
                        Text(
                            text = "Import a custom portrait picture from local storage.",
                            fontSize = 10.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Toggles for photo visibility and crop style
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show photo on document:", fontSize = 13.sp, color = Color.White)
                    Switch(
                        checked = profile.showPhoto,
                        onCheckedChange = { viewModel.updateProfileBasics(showPhoto = it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.5f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Photo display shape:", fontSize = 13.sp, color = Color.White)
                    Row(
                        modifier = Modifier
                            .background(Color(0x14FFFFFF), RoundedCornerShape(8.dp))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (profile.photoShape.uppercase() == "CIRCLE") accentColor else Color.Transparent)
                                .clickable { viewModel.updateProfileBasics(photoShape = "CIRCLE") }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "Circle",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (profile.photoShape.uppercase() == "CIRCLE") Color.Black else Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (profile.photoShape.uppercase() == "SQUARE") accentColor else Color.Transparent)
                                .clickable { viewModel.updateProfileBasics(photoShape = "SQUARE") }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "Square",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (profile.photoShape.uppercase() == "SQUARE") Color.Black else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Color Accent Picker row
        item {
            GlassyCard(isHighlighted = false) {
                Text(
                    text = "NEON ACCENT PALETTE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val presetColors = listOf(
                    "#00F2FE" to "Electric Cyan",
                    "#00FFCC" to "Neon Green",
                    "#7000FF" to "Vivid Purple",
                    "#FF2E93" to "Hot Pink",
                    "#FFA500" to "Retro Gold",
                    "#FF0000" to "Cyberpunk Red"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    presetColors.forEach { (hex, name) ->
                        val itemColor = Color(android.graphics.Color.parseColor(hex))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(itemColor)
                                .border(
                                    2.dp,
                                    if (profile.accentColor.uppercase() == hex.uppercase()) Color.White else Color.Transparent,
                                    CircleShape
                                )
                                .clickable { viewModel.updateProfileBasics(accentColor = hex) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab 3: Simulated Cloud Synchronization and Account Sync
 */
@Composable
fun CloudBackupTab(
    profile: Profile,
    viewModel: ProfileViewModel,
    accentColor: Color,
    context: Context
) {
    val isAuth by viewModel.isCloudAuthenticated.collectAsStateWithLifecycle()
    val email by viewModel.cloudUserEmail.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()

    var inputEmail by remember { mutableStateOf(email) }

    // Clear dialog or toast states when successful
    LaunchedEffect(syncState) {
        if (syncState is SyncState.Success) {
            Toast.makeText(context, (syncState as SyncState.Success).message, Toast.LENGTH_LONG).show()
            viewModel.clearSyncState()
        } else if (syncState is SyncState.Error) {
            Toast.makeText(context, (syncState as SyncState.Error).error, Toast.LENGTH_LONG).show()
            viewModel.clearSyncState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "CLOUD COOPERATIVE SYNC",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            letterSpacing = 1.sp
        )

        GlowingDivider(color = accentColor.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 8.dp))

        if (!isAuth) {
            // Unauthenticated Flow
            GlassyCard(
                isHighlighted = true,
                highlightColor = NeonPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CloudQueue,
                    contentDescription = "Cloud Queue",
                    tint = NeonPurple,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Google Cloud Backup Server",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Sign in using your developer account to back up and sync your dynamic resume document layouts.",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = inputEmail,
                    onValueChange = { inputEmail = it },
                    label = { Text("Developer Account Email", color = TextSecondary) },
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = GlassBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.authenticateCloud(inputEmail) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Authenticate Sync Session", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Authenticated Flow
            GlassyCard(
                isHighlighted = true,
                highlightColor = NeonGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.15f))
                            .border(1.dp, NeonGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = "Done", tint = NeonGreen)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cloud Sync Session Active",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = email,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    TextButton(onClick = { viewModel.logoutCloud() }) {
                        Text("Log Out", color = NeonPink, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Text(
                text = "SYNCHRONIZATION CONTROLS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Upload/Backup
                GlassyCard(
                    isHighlighted = false,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.backupToCloud(context) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Backup", tint = accentColor, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Cloud Backup", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                        Text("Push current form", color = TextMuted, fontSize = 9.sp)
                    }
                }

                // Download/Restore
                GlassyCard(
                    isHighlighted = false,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.restoreFromCloud(context, profile.id) {
                                Toast.makeText(context, "Successfully pulled layout state from server!", Toast.LENGTH_SHORT).show()
                            }
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = "Restore", tint = NeonGreen, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Pull Backup", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                        Text("Fetch remote records", color = TextMuted, fontSize = 9.sp)
                    }
                }
            }

            // Sync loading spinner
            if (syncState is SyncState.Syncing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = accentColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Transmitting dynamic state...", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
