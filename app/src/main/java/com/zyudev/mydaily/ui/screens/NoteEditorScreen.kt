package com.zyudev.mydaily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun NoteEditorScreen(
    initialNote: Note?,
    folders: List<String>,
    strings: AppStrings,
    bg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onSaveNote: (Note) -> Unit,
    onDeleteNote: (String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    var selectedFolder by remember { mutableStateOf(initialNote?.folderName ?: folders.firstOrNull() ?: "Umum") }
    var showFolderDropdown by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val noteDate = initialNote?.dateCreated ?: remember { LocalDate.now() }

    val handleSave = {
        if (title.trim().isNotEmpty() || content.trim().isNotEmpty()) {
            val noteToSave = Note(
                id = initialNote?.id ?: java.util.UUID.randomUUID().toString(),
                title = title.ifEmpty { "Tanpa Judul" },
                content = content,
                folderName = selectedFolder,
                dateCreated = noteDate
            )
            onSaveNote(noteToSave)
        }
        onBack()
    }

    Scaffold(
        containerColor = surface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button (Auto Saves)
                IconButton(onClick = { handleSave() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = textPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Folder Selector Dropdown Chip
                    Box {
                        Surface(
                            onClick = { showFolderDropdown = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SoftBrown.copy(alpha = 0.12f),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = SoftBrown,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedFolder,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SoftBrown
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showFolderDropdown,
                            onDismissRequest = { showFolderDropdown = false },
                            modifier = Modifier.background(surface)
                        ) {
                            folders.forEach { folder ->
                                DropdownMenuItem(
                                    text = { Text(folder, color = textPrimary, fontSize = 13.sp) },
                                    onClick = {
                                        selectedFolder = folder
                                        showFolderDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Delete Note Button (If editing existing note)
                    if (initialNote != null) {
                        IconButton(onClick = { showDeleteConfirmDialog = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Hapus Catatan",
                                tint = Color(0xFFD9534F)
                            )
                        }
                    }

                    // Save / Done Button
                    IconButton(onClick = { handleSave() }) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Simpan",
                            tint = SoftBrown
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
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Title Input Field
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = {
                    Text(
                        text = "Judul Catatan",
                        fontSize = 22.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = textSecondary.copy(alpha = 0.4f)
                    )
                },
                textStyle = TextStyle(
                    fontSize = 22.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = SoftBrown
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Date Created Subtitle
            Text(
                text = noteDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", strings.locale)),
                fontSize = 12.sp,
                color = textSecondary.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Body Content Input Field (Full Screen Multiline Canvas)
            TextField(
                value = content,
                onValueChange = { content = it },
                placeholder = {
                    Text(
                        text = "Tulis catatan Anda di sini...",
                        fontSize = 16.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = textSecondary.copy(alpha = 0.4f)
                    )
                },
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = textPrimary,
                    lineHeight = 24.sp
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = SoftBrown
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            )
        }

        // Delete Confirmation Alert Dialog
        if (showDeleteConfirmDialog && initialNote != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false },
                containerColor = surface,
                title = {
                    Text(
                        text = "Hapus Catatan Ini?",
                        fontFamily = FontFamily.Serif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                },
                text = {
                    Text(
                        text = "Apakah Anda yakin ingin menghapus catatan \"${title.ifEmpty { "Tanpa Judul" }}\"? Tindakan ini tidak dapat dibatalkan.",
                        fontSize = 14.sp,
                        color = textSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteConfirmDialog = false
                            onDeleteNote(initialNote.id)
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD9534F))
                    ) {
                        Text("Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmDialog = false }) {
                        Text(strings.cancel, color = textSecondary)
                    }
                }
            )
        }
    }
}
