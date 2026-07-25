package com.zyudev.mydaily.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.ui.theme.FabColor
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    initialTask: Task?,
    selectedDate: LocalDate,
    strings: AppStrings,
    bg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    var title by remember { mutableStateOf(initialTask?.title ?: "") }

    var selectedHour by remember { mutableStateOf(9) }
    var selectedMinute by remember { mutableStateOf(0) }

    LaunchedEffect(initialTask) {
        initialTask?.time?.let { timeStr ->
            try {
                val parts = timeStr.trim().split(":")
                if (parts.size == 2) {
                    selectedHour = parts[0].trim().toInt().coerceIn(0, 23)
                    val minPart = parts[1].split(" ")[0].trim().toInt()
                    selectedMinute = minPart.coerceIn(0, 59)
                }
            } catch (e: Exception) {
                // fallback
            }
        }
    }

    val formattedTime = remember(selectedHour, selectedMinute) {
        val h = if (selectedHour < 10) "0$selectedHour" else "$selectedHour"
        val m = if (selectedMinute < 10) "0$selectedMinute" else "$selectedMinute"
        "$h:$m"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surface,
        title = {
            Text(
                text = if (initialTask == null) strings.addScheduleTitle else strings.editScheduleTitle,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.taskTitleLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftBrown,
                        unfocusedBorderColor = line,
                        focusedLabelColor = SoftBrown
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text(
                        text = strings.selectTimeFormat,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = textSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bg, RoundedCornerShape(12.dp))
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formattedTime,
                            fontSize = 28.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(strings.selectHourLabel, fontSize = 11.sp, color = textSecondary, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items((0..23).toList()) { hour ->
                            val isSelected = selectedHour == hour
                            val hourStr = if (hour < 10) "0$hour" else "$hour"
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedHour = hour },
                                label = { Text(hourStr, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftBrown,
                                    selectedLabelColor = Color.White,
                                    containerColor = bg,
                                    labelColor = textPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.selectMinuteLabel, fontSize = 11.sp, color = textSecondary, fontWeight = FontWeight.Medium)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { selectedMinute = if (selectedMinute > 0) selectedMinute - 1 else 59 },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textSecondary)
                            }
                            Text(
                                text = if (selectedMinute < 10) "0$selectedMinute" else "$selectedMinute",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = { selectedMinute = if (selectedMinute < 59) selectedMinute + 1 else 0 },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textSecondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(listOf(0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55)) { min ->
                            val isSelected = selectedMinute == min
                            val minStr = if (min < 10) "0$min" else "$min"
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedMinute = min },
                                label = { Text(":$minStr", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftBrown,
                                    selectedLabelColor = Color.White,
                                    containerColor = bg,
                                    labelColor = textPrimary
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val isTitleValid = title.trim().isNotEmpty()
            Button(
                onClick = {
                    if (isTitleValid) {
                        val taskToSave = initialTask?.copy(title = title.trim(), time = formattedTime) 
                            ?: Task(date = selectedDate, time = formattedTime, title = title.trim())
                        onSave(taskToSave)
                    }
                },
                enabled = isTitleValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftBrown,
                    disabledContainerColor = SoftBrown.copy(alpha = 0.4f),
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
