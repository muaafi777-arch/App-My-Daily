@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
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
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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

    var selectedHour by remember { mutableIntStateOf(9) }
    var selectedMinute by remember { mutableIntStateOf(0) }
    
    var taskDate by remember { mutableStateOf(initialTask?.date ?: selectedDate) }

    var showHourPopup by remember { mutableStateOf(false) }
    var showMinutePopup by remember { mutableStateOf(false) }
    var showCalendarPopup by remember { mutableStateOf(false) }
    
    val dateFormatter = remember(strings.locale) { DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", strings.locale) }

    val hourItems = remember { (0..23).toList() }
    val minuteItems = remember { (0..59).toList() }
    val formatVal: (Int) -> String = remember { { if (it < 10) "0$it" else "$it" } }
    val softBrownDisabled = remember { SoftBrown.copy(alpha = 0.4f) }
    val whiteDisabled = remember { Color.White.copy(alpha = 0.6f) }

    LaunchedEffect(initialTask) {
        initialTask?.time?.let { timeStr ->
            try {
                val parts = timeStr.trim().split(":")
                if (parts.size == 2) {
                    selectedHour = parts[0].trim().toInt().coerceIn(0, 23)
                    val minPart = parts[1].split(" ")[0].trim().toInt()
                    selectedMinute = minPart.coerceIn(0, 59)
                }
            } catch (_: Exception) {
                // fallback
            }
        }
    }

    val formattedTime = remember(selectedHour, selectedMinute) {
        val h = if (selectedHour < 10) "0$selectedHour" else "$selectedHour"
        val m = if (selectedMinute < 10) "0$selectedMinute" else "$selectedMinute"
        "$h:$m"
    }

    val hourDisplay = if (selectedHour < 10) "0$selectedHour" else "$selectedHour"
    val minuteDisplay = if (selectedMinute < 10) "0$selectedMinute" else "$selectedMinute"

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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Input Judul Kegiatan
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

                // Input Tanggal Kegiatan
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCalendarPopup = true }
                ) {
                    OutlinedTextField(
                        value = taskDate.format(dateFormatter),
                        onValueChange = {},
                        label = { Text(strings.taskDateLabel) },
                        readOnly = true,
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = textPrimary,
                            disabledBorderColor = line,
                            disabledLabelColor = textSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // --- DUAL-BOX TIME PICKER (KIRI: JAM, KANAN: MENIT) ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.selectTimePrompt,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = textSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // KOTAK KIRI: JAM (Tekan untuk Buka Pop-up Gulir Jam)
                        Card(
                            onClick = { showHourPopup = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = bg),
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .border(1.5.dp, SoftBrown, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = hourDisplay,
                                    fontSize = 34.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftBrown
                                )
                                Text(
                                    text = strings.hourTabLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textSecondary
                                )
                            }
                        }

                        // PEMISAH TITIK DUA (:)
                        Text(
                            text = ":",
                            fontSize = 34.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = SoftBrown,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )

                        // KOTAK KANAN: MENIT (Tekan untuk Buka Pop-up Gulir Menit)
                        Card(
                            onClick = { showMinutePopup = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = bg),
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .border(1.5.dp, SoftBrown, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = minuteDisplay,
                                    fontSize = 34.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftBrown
                                )
                                Text(
                                    text = strings.minuteTabLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textSecondary
                                )
                            }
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
                        val taskToSave = initialTask?.copy(title = title.trim(), time = formattedTime, date = taskDate) 
                            ?: Task(date = taskDate, time = formattedTime, title = title.trim())
                        onSave(taskToSave)
                    }
                },
                enabled = isTitleValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftBrown,
                    disabledContainerColor = softBrownDisabled,
                    disabledContentColor = whiteDisabled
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

    // --- POP-UP DIALOG GULIR JAM (00 - 23) ---
    if (showHourPopup) {
        ScrollablePickerModalDialog(
            title = strings.selectHourLabel,
            items = hourItems,
            selectedVal = selectedHour,
            formatVal = formatVal,
            strings = strings,
            surface = surface,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            onDismiss = { showHourPopup = false },
            onConfirm = { hour ->
                selectedHour = hour
                showHourPopup = false
                showMinutePopup = true // Otomatis buka pop-up menit untuk kenyamanan pengguna
            }
        )
    }

    // --- POP-UP DIALOG GULIR MENIT (00 - 59 MURNI) ---
    if (showMinutePopup) {
        ScrollablePickerModalDialog(
            title = strings.selectMinuteLabel,
            items = minuteItems,
            selectedVal = selectedMinute,
            formatVal = formatVal,
            strings = strings,
            surface = surface,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            onDismiss = { showMinutePopup = false },
            onConfirm = { minute ->
                selectedMinute = minute
                showMinutePopup = false
            }
        )
    }
    
    // --- POP-UP DIALOG KALENDER ---
    if (showCalendarPopup) {
        FullMonthCalendarDialog(
            selectedDate = taskDate,
            strings = strings,
            bg = bg,
            surface = surface,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            onDateSelected = { 
                taskDate = it
                showCalendarPopup = false
            },
            onDismiss = { showCalendarPopup = false }
        )
    }
}

@Composable
private fun ScrollablePickerModalDialog(
    title: String,
    items: List<Int>,
    selectedVal: Int,
    formatVal: (Int) -> String,
    strings: AppStrings,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var tempVal by remember(selectedVal) { mutableIntStateOf(selectedVal) }
    val initialIndex = remember { items.indexOf(selectedVal).coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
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
        if (currentIndex in items.indices) {
            tempVal = items[currentIndex]
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surface,
        title = {
            Text(
                text = title,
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
                // Highlight Bar Tengah
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(SoftBrown.copy(alpha = 0.15f), RoundedCornerShape(10.dp)) // static composable, ok
                )

                // List Vertikal Wheel Picker dengan Auto Snap
                LazyColumn(
                    state = listState,
                    flingBehavior = snapFlingBehavior,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 78.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(items) { valItem ->
                        val isSelected = valItem == tempVal
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clickable {
                                    tempVal = valItem
                                    onConfirm(valItem)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formatVal(valItem),
                                fontSize = if (isSelected) 22.sp else 16.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) SoftBrown else textSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(tempVal)
            }) {
                Text(strings.save, color = SoftBrown)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = textSecondary)
            }
        }
    )
}
