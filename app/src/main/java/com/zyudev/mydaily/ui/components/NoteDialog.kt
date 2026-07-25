package com.zyudev.mydaily.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.ui.theme.FabColor
import com.zyudev.mydaily.ui.theme.SoftBrown

@Composable
fun NoteDialog(
    initialNote: Note?,
    strings: AppStrings,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onDismiss: () -> Unit,
    onSave: (Note) -> Unit
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surface,
        title = {
            Text(
                text = if (initialNote == null) strings.addNoteTitle else strings.editNoteTitle,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.noteTitleLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftBrown,
                        unfocusedBorderColor = line,
                        focusedLabelColor = SoftBrown
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(strings.noteContentLabel) },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftBrown,
                        unfocusedBorderColor = line,
                        focusedLabelColor = SoftBrown
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val isNoteValid = title.trim().isNotEmpty() || content.trim().isNotEmpty()
            Button(
                onClick = {
                    if (isNoteValid) {
                        val noteToSave = initialNote?.copy(title = title.trim(), content = content.trim())
                            ?: Note(title = title.trim(), content = content.trim())
                        onSave(noteToSave)
                    }
                },
                enabled = isNoteValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FabColor,
                    disabledContainerColor = FabColor.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.6f)
                )
            ) {
                Text(strings.save, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = textSecondary)
            }
        }
    )
}
