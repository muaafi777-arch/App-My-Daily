package com.zyudev.mydaily.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.R
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.FocusGoal
import com.zyudev.mydaily.ui.components.AddFocusGoalDialog
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.LocalDate

@Composable
fun FocusModeScreen(
    focusGoals: List<FocusGoal>,
    strings: AppStrings,
    bg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onAddGoal: (String, String, Int, LocalDate) -> Unit,
    onToggleGoalDone: (String) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var isHistoryFrameOpen by remember { mutableStateOf(false) }
    var selectedHistoryTab by remember { mutableStateOf("7") }
    var deletingGoalId by remember { mutableStateOf<String?>(null) }
    val today = LocalDate.now()

    val lineLight40 = remember(line) { line.copy(alpha = 0.4f) }
    val lineLight20 = remember(line) { line.copy(alpha = 0.2f) }
    val softBrown10 = remember { SoftBrown.copy(alpha = 0.1f) }
    val softBrown12 = remember { SoftBrown.copy(alpha = 0.12f) }
    val softBrown15 = remember { SoftBrown.copy(alpha = 0.15f) }
    val textSecondary40 = remember(textSecondary) { textSecondary.copy(alpha = 0.4f) }
    val redLight = remember { Color.Red.copy(alpha = 0.7f) }
    val redDark = remember { Color.Red.copy(alpha = 0.85f) }

    val completedGoals = remember(focusGoals) {
        focusGoals.filter { it.completedDays >= it.targetDays }
    }

    val standardPresetDays = listOf(7, 14, 30, 60, 90)

    BackHandler(enabled = isHistoryFrameOpen) {
        isHistoryFrameOpen = false
    }

    AnimatedContent(
        targetState = isHistoryFrameOpen,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally(animationSpec = tween(200), initialOffsetX = { fullWidth -> fullWidth }) + fadeIn(animationSpec = tween(200)))
                    .togetherWith(slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { fullWidth -> -fullWidth }) + fadeOut(animationSpec = tween(200)))
            } else {
                (slideInHorizontally(animationSpec = tween(200), initialOffsetX = { fullWidth -> -fullWidth }) + fadeIn(animationSpec = tween(200)))
                    .togetherWith(slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { fullWidth -> fullWidth }) + fadeOut(animationSpec = tween(200)))
            }
        },
        label = "FocusHistoryFrameTransition"
    ) { historyOpen ->
        if (historyOpen) {
            // --- FRAME FULL-SCREEN HISTORI PENCAPAIAN GELAR ---
            val categoryTabs = listOf(
                "7" to strings.tabDays7,
                "14" to strings.tabDays14,
                "30" to strings.tabDays30,
                "60" to strings.tabDays60,
                "90" to strings.tabDays90,
                "KUSTOM" to strings.tabCustom
            )

            val filteredCompletedGoals = remember(completedGoals, selectedHistoryTab) {
                when (selectedHistoryTab) {
                    "7" -> completedGoals.filter { it.targetDays == 7 }
                    "14" -> completedGoals.filter { it.targetDays == 14 }
                    "30" -> completedGoals.filter { it.targetDays == 30 }
                    "60" -> completedGoals.filter { it.targetDays == 60 }
                    "90" -> completedGoals.filter { it.targetDays == 90 }
                    "KUSTOM" -> completedGoals.filter { it.targetDays !in standardPresetDays }
                    else -> completedGoals.filter { it.targetDays == 7 }
                }
            }

            val (gelarName, gelarCount, gelarDesc) = when (selectedHistoryTab) {
                "7" -> Triple(strings.title7Days, completedGoals.count { it.targetDays == 7 }, "${strings.targetDaysLabel} 7 ${strings.daysCountSuffix} ${strings.completed}")
                "14" -> Triple(strings.title14Days, completedGoals.count { it.targetDays == 14 }, "${strings.targetDaysLabel} 14 ${strings.daysCountSuffix} ${strings.completed}")
                "30" -> Triple(strings.title30Days, completedGoals.count { it.targetDays == 30 }, "${strings.targetDaysLabel} 30 ${strings.daysCountSuffix} ${strings.completed}")
                "60" -> Triple(strings.title60Days, completedGoals.count { it.targetDays == 60 }, "${strings.targetDaysLabel} 60 ${strings.daysCountSuffix} ${strings.completed}")
                "90" -> Triple(strings.title90Days, completedGoals.count { it.targetDays == 90 }, "${strings.targetDaysLabel} 90 ${strings.daysCountSuffix} ${strings.completed}")
                else -> Triple(strings.titleCustomDays, completedGoals.count { it.targetDays !in standardPresetDays }, "${strings.targetDaysLabel} ${strings.tabCustom} ${strings.completed}")
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surface)
            ) {
                // HEADER FRAME HISTORI
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(surface)
                        .padding(top = 40.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { isHistoryFrameOpen = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.focusHistoryTitle,
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = strings.focusHistorySubtitle,
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(lineLight40)
                )

                // CONTENT FRAME HISTORI
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp, start = 20.dp, end = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // TAB BAR KATEGORI (7H, 14H, 30H, 60H, 90H, KUSTOM - TANPA TAB "SEMUA")
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(categoryTabs) { (key, label) ->
                                val isSelected = selectedHistoryTab == key
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (isSelected) SoftBrown else softBrown10,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedHistoryTab = key }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else textPrimary
                                    )
                                }
                            }
                        }
                    }

                    // KARTU SUMMARY GELAR TERPILIH
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = softBrown12),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(SoftBrown, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = "Trophy",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "$gelarName",
                                            fontSize = 16.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = gelarDesc,
                                            fontSize = 12.sp,
                                            color = textSecondary
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .background(SoftBrown, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "$gelarCount ${strings.timesAchievedSuffix}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // DAFTAR HISTORI NAMA KEGIATAN SESUAI KATEGORI HARI
                    if (filteredCompletedGoals.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = null,
                                        tint = textSecondary40,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = strings.noCompletedGoalsInTier,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = strings.completeTargetToEarnTitle,
                                        fontSize = 12.sp,
                                        color = textSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredCompletedGoals) { goal ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = goal.title,
                                            fontSize = 16.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${strings.targetDaysLabel} ${goal.targetDays} ${strings.daysCountSuffix} • ${goal.startDate}",
                                            fontSize = 12.sp,
                                            color = textSecondary
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(softBrown15, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Completed",
                                                tint = SoftBrown,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "100%",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SoftBrown
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // --- MAIN FOCUS MODE SCREEN ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surface)
            ) {
                // HEADER SECTION FIXED
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(surface)
                        .padding(top = 40.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.focusModeTitle,
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = strings.focusModeSubtitle,
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(lineLight40)
                )

                // CONTENT AREA
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp, start = 20.dp, end = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // KARTU HISTORI TANTANGAN SELESAI
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isHistoryFrameOpen = true },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = softBrown12),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .background(SoftBrown, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.EmojiEvents,
                                                contentDescription = "History",
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = strings.historyCardTitle,
                                                fontSize = 15.sp,
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold,
                                                color = textPrimary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${completedGoals.size} ${strings.targetCompletedCountSuffix}",
                                                fontSize = 12.sp,
                                                color = textSecondary
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "View History",
                                        tint = SoftBrown
                                    )
                                }
                            }
                        }

                        if (focusGoals.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 60.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_target_focus),
                                            contentDescription = null,
                                            tint = SoftBrown,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = strings.noFocusGoalsYet,
                                            fontSize = 16.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = strings.tapPlusToCreateGoalPrompt,
                                            fontSize = 13.sp,
                                            color = textSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            items(focusGoals, key = { it.id }) { goal ->
                                val isDoneToday = goal.isCompletedForDate(today)
                                val progressFraction = if (goal.targetDays > 0) (goal.completedDays.toFloat() / goal.targetDays.toFloat()).coerceIn(0f, 1f) else 0f

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_target_focus),
                                                        contentDescription = "Focus Goal",
                                                        tint = SoftBrown,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = goal.title,
                                                        fontSize = 18.sp,
                                                        fontFamily = FontFamily.Serif,
                                                        fontWeight = FontWeight.Bold,
                                                        color = textPrimary
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "${strings.routineReminderPrefix} ${goal.time}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = SoftBrown
                                                )
                                            }

                                            IconButton(onClick = { deletingGoalId = goal.id }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Delete,
                                                    contentDescription = "Delete Goal",
                                                    tint = redLight
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // PROGRES HARI & STREAK (VEKTOR ICON FIRE FLAME ORANGE RED)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${strings.progressLabel} ${goal.completedDays} / ${goal.targetDays} ${strings.daysCountSuffix}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textPrimary
                                            )

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.LocalFireDepartment,
                                                    contentDescription = "Streak",
                                                    tint = Color(0xFFFF5722),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "${goal.completedDays} ${strings.streakDaysSuffix}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFFF5722)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // PROGRESS BAR
                                        LinearProgressIndicator(
                                            progress = { progressFraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(CircleShape),
                                            color = SoftBrown,
                                            trackColor = softBrown15
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // KETERANGAN STATUS HARI INI
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    color = if (isDoneToday) softBrown15 else lineLight20,
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = if (isDoneToday) Icons.Filled.CheckCircle else Icons.Filled.Schedule,
                                                        contentDescription = null,
                                                        tint = if (isDoneToday) SoftBrown else textSecondary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = strings.statusTodayLabel,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = textSecondary
                                                    )
                                                }

                                                Text(
                                                    text = if (isDoneToday) strings.statusCompletedToday else strings.statusPendingToday,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDoneToday) SoftBrown else textSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // FAB ADD TARGET FOKUS
                    FloatingActionButton(
                        onClick = { showAddDialog = true },
                        containerColor = SoftBrown,
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Goal")
                    }
                }
            }
        }
    }

    // DIALOG TAMBAH TARGET FOKUS
    if (showAddDialog) {
        AddFocusGoalDialog(
            strings = strings,
            bg = bg,
            surface = surface,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            onSave = { title, time, days, startDate ->
                onAddGoal(title, time, days, startDate)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    // DIALOG HAPUS GOAL
    if (deletingGoalId != null) {
        AlertDialog(
            onDismissRequest = { deletingGoalId = null },
            containerColor = surface,
            title = {
                Text(
                    text = strings.deleteFocusGoalTitle,
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            },
            text = {
                Text(
                    text = strings.deleteFocusGoalMessage,
                    fontSize = 14.sp,
                    color = textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deletingGoalId?.let { onDeleteGoal(it) }
                        deletingGoalId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = redDark)
                ) {
                    Text(strings.deletePermanentBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingGoalId = null }) {
                    Text(strings.cancel, color = textSecondary)
                }
            }
        )
    }
}
