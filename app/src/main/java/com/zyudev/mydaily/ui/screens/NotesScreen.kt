package com.zyudev.mydaily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.material3.Card
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.format.DateTimeFormatter

@Composable
fun NotesScreen(
    notes: List<Note>,
    folders: List<String>,
    strings: AppStrings,
    bg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onOpenEditor: (Note?) -> Unit,
    onAddFolder: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedMainTab by remember { mutableStateOf("Semua") } // "Semua" or "Folder"
    var activeFolder by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddFolderDialog by remember { mutableStateOf(false) }
    var newFolderNameInput by remember { mutableStateOf("") }
    
    val noteCountMap = remember(notes) { notes.groupingBy { it.folderName }.eachCount() }

    val filteredNotes = remember(notes, selectedMainTab, activeFolder, searchQuery) {
        notes.filter { note ->
            val matchesFolder = when {
                selectedMainTab == "Semua" -> true
                activeFolder != null -> note.folderName == activeFolder
                else -> true
            }
            val matchesSearch = if (searchQuery.trim().isEmpty()) true else {
                note.title.contains(searchQuery, ignoreCase = true) || note.content.contains(searchQuery, ignoreCase = true)
            }
            matchesFolder && matchesSearch
        }
    }

    var showSelectFolderDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    val textSecondaryHalf = remember(textSecondary) { textSecondary.copy(alpha = 0.5f) }
    val textSecondary30 = remember(textSecondary) { textSecondary.copy(alpha = 0.3f) }
    val textSecondary60 = remember(textSecondary) { textSecondary.copy(alpha = 0.6f) }
    val lineLight40 = remember(line) { line.copy(alpha = 0.4f) }
    val lineLight15 = remember(line) { line.copy(alpha = 0.15f) }
    val lineLight10 = remember(line) { line.copy(alpha = 0.1f) }
    val softBrown15 = remember { SoftBrown.copy(alpha = 0.15f) }
    val softBrown12 = remember { SoftBrown.copy(alpha = 0.12f) }
    val softBrown08 = remember { SoftBrown.copy(alpha = 0.08f) }
    val softBrown40 = remember { SoftBrown.copy(alpha = 0.4f) }

    Scaffold(
        containerColor = bg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surface)
                    .statusBarsPadding()
                    .padding(bottom = 14.dp)
            ) {
                // Header Bar with Back Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backContentDesc,
                            tint = textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.myNotesTitle,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "${notes.size} ${strings.notesSavedCount}",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Search Bar with Auto-Clear Focus
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchNotesPlaceholder, fontSize = 13.sp, color = textSecondaryHalf) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = textSecondary, modifier = Modifier.size(20.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = {
                                searchQuery = ""
                                focusManager.clearFocus()
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = strings.clearSearchDesc,
                                    tint = textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Search
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSearch = { focusManager.clearFocus() }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = SoftBrown,
                        unfocusedBorderColor = lineLight40
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2-Segmented Tab Row ("Semua" & "Folder")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // "Semua" Tab
                    Surface(
                        onClick = {
                            selectedMainTab = "Semua"
                            activeFolder = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selectedMainTab == "Semua") SoftBrown else lineLight15,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.tabAllNotes,
                                fontSize = 13.sp,
                                fontWeight = if (selectedMainTab == "Semua") FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedMainTab == "Semua") Color.White else textPrimary
                            )
                        }
                    }

                    // "Folder" Tab
                    Surface(
                        onClick = {
                            selectedMainTab = "Folder"
                            activeFolder = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selectedMainTab == "Folder") SoftBrown else lineLight15,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${strings.tabFolders} (${folders.size})",
                                fontSize = 13.sp,
                                fontWeight = if (selectedMainTab == "Folder") FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedMainTab == "Folder") Color.White else textPrimary
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSelectFolderDialog = true },
                containerColor = SoftBrown,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = strings.addNoteDesc)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                }
        ) {
            if (selectedMainTab == "Folder" && activeFolder == null) {
                // --- TAMPILAN KATEGORI FOLDER ---
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(folders, key = { it }) { folderName ->
                        val noteCountInFolder = noteCountMap[folderName] ?: 0
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeFolder = folderName },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(softBrown15, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = SoftBrown,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = folderName,
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "$noteCountInFolder ${strings.notesCountSuffix}",
                                    fontSize = 12.sp,
                                    color = textSecondary
                                )
                            }
                        }
                    }

                    // Card "+ Buat Folder Baru"
                    item {
                        Surface(
                            onClick = { showAddFolderDialog = true },
                            shape = RoundedCornerShape(18.dp),
                            color = softBrown08,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, softBrown40),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(softBrown15, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = SoftBrown,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = strings.createNewFolderBtn,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftBrown
                                )
                            }
                        }
                    }
                }
            } else {
                // --- TAMPILAN LIST CATATAN (SEMUA / DALAM FOLDER AKTIF) ---
                Column(modifier = Modifier.fillMaxSize()) {
                    if (activeFolder != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { activeFolder = null }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = strings.backToFolderDesc,
                                    tint = textPrimary
                                )
                            }
                            Text(
                                text = "${strings.folderPrefixLabel} $activeFolder",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                    }

                    if (filteredNotes.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = line,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (activeFolder != null) strings.noNotesInFolder else strings.noNotesYet,
                                    color = textSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredNotes, key = { it.id }) { note ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenEditor(note) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        // Folder Badge Tag
                                        Box(
                                            modifier = Modifier
                                                .background(softBrown12, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Folder,
                                                    contentDescription = null,
                                                    tint = SoftBrown,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = note.folderName,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftBrown
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = note.title,
                                            fontSize = 16.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = note.content,
                                            fontSize = 13.sp,
                                            fontFamily = FontFamily.SansSerif,
                                            color = textSecondary,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text(
                                            text = note.dateCreated.format(DateTimeFormatter.ofPattern("d MMM yyyy", strings.locale)),
                                            fontSize = 10.sp,
                                            color = textSecondary60
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- POP-UP DIALOG PILIH FOLDER CATATAN BARU ---
        if (showSelectFolderDialog) {
            AlertDialog(
                onDismissRequest = { showSelectFolderDialog = false },
                containerColor = surface,
                title = {
                    Text(
                        text = strings.selectFolderTitle,
                        fontFamily = FontFamily.Serif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.saveNewNoteInFolderLabel,
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        folders.forEach { folderName ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showSelectFolderDialog = false
                                        onOpenEditor(Note(title = "", content = "", folderName = folderName))
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = lineLight10),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(softBrown15, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Folder,
                                            contentDescription = null,
                                            tint = SoftBrown,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = folderName,
                                        fontSize = 15.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textPrimary
                                    )
                                }
                            }
                        }

                        // Button "+ Buat Folder Baru" inside Pop-up
                        OutlinedButton(
                            onClick = {
                                showSelectFolderDialog = false
                                showAddFolderDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SoftBrown)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = SoftBrown, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.createNewFolderBtn, color = SoftBrown, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showSelectFolderDialog = false }) {
                        Text(strings.cancel, color = textSecondary)
                    }
                }
            )
        }

        // Add Folder Dialog
        if (showAddFolderDialog) {
            AlertDialog(
                onDismissRequest = { showAddFolderDialog = false },
                containerColor = surface,
                title = {
                    Text(
                        text = strings.createNewFolderBtn,
                        fontFamily = FontFamily.Serif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                },
                text = {
                    OutlinedTextField(
                        value = newFolderNameInput,
                        onValueChange = { newFolderNameInput = it },
                        label = { Text(strings.newFolderNameLabel, fontSize = 12.sp, color = textSecondary) },
                        placeholder = { Text(strings.folderNamePlaceholder, color = textSecondaryHalf) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedBorderColor = SoftBrown,
                            unfocusedBorderColor = textSecondary30
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newFolderNameInput.trim().isNotEmpty()) {
                                val createdFolder = newFolderNameInput.trim()
                                onAddFolder(createdFolder)
                                selectedMainTab = "Folder"
                                activeFolder = createdFolder
                                newFolderNameInput = ""
                                showAddFolderDialog = false
                                onOpenEditor(Note(title = "", content = "", folderName = createdFolder))
                            }
                        },
                        enabled = newFolderNameInput.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = SoftBrown)
                    ) {
                        Text(strings.save, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        newFolderNameInput = ""
                        showAddFolderDialog = false
                    }) {
                        Text(strings.cancel, color = textSecondary)
                    }
                }
            )
        }
    }
}
