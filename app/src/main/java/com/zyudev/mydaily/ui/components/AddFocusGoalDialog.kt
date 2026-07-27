@file:OptIn(ExperimentalFoundationApi::class)
package com.zyudev.mydaily.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AddFocusGoalDialog(
    strings: AppStrings,
    bg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    onSave: (String, String, Int, LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedHour by remember { mutableIntStateOf(15) }
    var selectedMinute by remember { mutableIntStateOf(0) }
    var selectedTargetDays by remember { mutableIntStateOf(30) }
    var customDaysInput by remember { mutableStateOf(selectedTargetDays.toString()) }

    var activeWheelType by remember { mutableStateOf<String?>(null) } // "HOUR" or "MINUTE"
    
    var goalDate by remember { mutableStateOf(LocalDate.now()) }
    var showCalendarPopup by remember { mutableStateOf(false) }
    
    val dateFormatter = remember(strings.locale) { DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", strings.locale) }

    val presetDays = listOf(7, 14, 30, 60, 90)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surface,
        title = {
            Text(
                text = strings.addFocusGoalTitle,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // --- NAMA KEGIATAN ---
                Text(
                    text = strings.taskTitleLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text(strings.taskTitlePlaceholder, color = textSecondary.copy(alpha = 0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = SoftBrown,
                        unfocusedBorderColor = textSecondary.copy(alpha = 0.3f)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // --- PILIH TANGGAL MULAI ---
                Text(
                    text = strings.taskDateLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCalendarPopup = true }
                ) {
                    OutlinedTextField(
                        value = goalDate.format(dateFormatter),
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = textPrimary,
                            disabledBorderColor = textSecondary.copy(alpha = 0.3f),
                            disabledLabelColor = textSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- PILIH JAM REMINDER (DUAL BOX) ---
                Text(
                    text = strings.selectTimeFormat,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Box Jam
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(56.dp)
                            .background(SoftBrown.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                            .border(1.5.dp, SoftBrown, RoundedCornerShape(14.dp))
                            .clickable { activeWheelType = "HOUR" },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%02d", selectedHour),
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(strings.hourTabLabel, fontSize = 9.sp, color = textSecondary)
                        }
                    }

                    Text(
                        text = ":",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Box Menit
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(56.dp)
                            .background(SoftBrown.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                            .border(1.5.dp, SoftBrown, RoundedCornerShape(14.dp))
                            .clickable { activeWheelType = "MINUTE" },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%02d", selectedMinute),
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(strings.minuteTabLabel, fontSize = 9.sp, color = textSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- PILIH TARGET HARI KONSISTENSI ---
                Text(
                    text = strings.targetDaysLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetDays.forEach { days ->
                        val isSelected = selectedTargetDays == days
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(
                                    color = if (isSelected) SoftBrown else SoftBrown.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedTargetDays = days
                                    customDaysInput = days.toString()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$days H",
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // INPUT KUSTOM HARI VIA KEYBOARD NUMERIK
                OutlinedTextField(
                    value = customDaysInput,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }
                        var parsed = filtered.toIntOrNull()
                        if (parsed != null) {
                            if (parsed > 365) parsed = 365
                            customDaysInput = parsed.toString()
                            if (parsed > 0) {
                                selectedTargetDays = parsed
                            }
                        } else {
                            customDaysInput = ""
                        }
                    },
                    label = { Text(strings.customDaysFieldLabel, fontSize = 12.sp, color = textSecondary) },
                    placeholder = { Text("misal: 45", color = textSecondary.copy(alpha = 0.5f)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = SoftBrown,
                        unfocusedBorderColor = textSecondary.copy(alpha = 0.3f)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isNotEmpty() && selectedTargetDays > 0) {
                        val formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                        onSave(title.trim(), formattedTime, selectedTargetDays, goalDate)
                        onDismiss()
                    }
                },
                enabled = title.trim().isNotEmpty() && selectedTargetDays > 0,
                colors = ButtonDefaults.buttonColors(containerColor = SoftBrown)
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

    // POP-UP WHEEL TIME PICKER DIALOG
    if (activeWheelType != null) {
        val isHour = activeWheelType == "HOUR"
        val itemsList = if (isHour) (0..23).toList() else (0..59).toList()
        val currentVal = if (isHour) selectedHour else selectedMinute
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentVal.coerceIn(0, itemsList.lastIndex))
        val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

        val currentIndex by remember {
            derivedStateOf {
                val layoutInfo = listState.layoutInfo
                val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                var closestIndex = 0
                var minDiff = Int.MAX_VALUE
                for (item in layoutInfo.visibleItemsInfo) {
                    val itemCenter = item.offset + item.size / 2
                    val diff = kotlin.math.abs(itemCenter - center)
                    if (diff < minDiff) {
                        minDiff = diff
                        closestIndex = item.index
                    }
                }
                closestIndex
            }
        }

        LaunchedEffect(currentIndex) {
            if (currentIndex in itemsList.indices) {
                val snappedValue = itemsList[currentIndex]
                if (isHour) {
                    selectedHour = snappedValue
                } else {
                    selectedMinute = snappedValue
                }
            }
        }

        AlertDialog(
            onDismissRequest = { activeWheelType = null },
            containerColor = surface,
            title = {
                Text(
                    text = if (isHour) strings.selectHourLabel else strings.selectMinuteLabel,
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(SoftBrown.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    )

                    LazyColumn(
                        state = listState,
                        flingBehavior = snapFlingBehavior,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 78.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(itemsList) { num ->
                            val isSelected = num == currentVal
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clickable {
                                        if (isHour) {
                                            selectedHour = num
                                            activeWheelType = "MINUTE"
                                        } else {
                                            selectedMinute = num
                                            activeWheelType = null
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = String.format("%02d", num),
                                    fontSize = if (isSelected) 22.sp else 16.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) SoftBrown else textSecondary.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (isHour) {
                        activeWheelType = "MINUTE"
                    } else {
                        activeWheelType = null
                    }
                }) {
                    Text(strings.save, color = SoftBrown)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeWheelType = null }) {
                    Text(strings.cancel, color = textSecondary)
                }
            }
        )
    }

    // --- POP-UP DIALOG KALENDER ---
    if (showCalendarPopup) {
        FullMonthCalendarDialog(
            selectedDate = goalDate,
            strings = strings,
            bg = bg,
            surface = surface,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            onDateSelected = { 
                goalDate = it
                showCalendarPopup = false
            },
            onDismiss = { showCalendarPopup = false }
        )
    }
}
