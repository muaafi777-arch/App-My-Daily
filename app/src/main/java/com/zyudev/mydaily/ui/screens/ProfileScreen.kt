package com.zyudev.mydaily.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.material3.Card
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.R
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.LocalDate

@Composable
fun ProfileScreen(
    userName: String,
    tasks: List<Task>,
    notes: List<Note>,
    strings: AppStrings,
    bannerBg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onOpenSettings: () -> Unit,
    onOpenFocusMode: () -> Unit
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    val displayName = if (userName.trim().isNotEmpty()) userName.trim() else "User"
    val initialLetter = displayName.take(1).uppercase()

    val (totalTasks, completedTasks, completionRate, totalNotes) = remember(tasks, notes) {
        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val rate = if (total > 0) (completed * 100 / total) else 0
        val noteCount = notes.size
        object {
            operator fun component1() = total
            operator fun component2() = completed
            operator fun component3() = rate
            operator fun component4() = noteCount
        }
    }

    val today = remember { LocalDate.now() }
    val currentDayOfWeek = today.dayOfWeek.value // 1 (Mon) to 7 (Sun)

    val lineLight25 = remember(line) { line.copy(alpha = 0.25f) }
    val lineLight20 = remember(line) { line.copy(alpha = 0.2f) }
    val softBrown12 = remember { SoftBrown.copy(alpha = 0.12f) }
    val softBrown15 = remember { SoftBrown.copy(alpha = 0.15f) }
    val lineLight35 = remember(line) { line.copy(alpha = 0.35f) }
    val bannerGradient = remember(bannerBg) { Brush.verticalGradient(colors = listOf(bannerBg, SoftBrown)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        // --- SCROLLABLE CONTAINER ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // --- TOP CURVED GRADIENT HEADER WITH CENTERED AVATAR ---
            val headerCurveShape = remember {
                androidx.compose.foundation.shape.GenericShape { size, _ ->
                    val w = size.width
                    val h = size.height
                    moveTo(0f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h - 36f)
                    // Lengkungan halus ke bawah di tengah
                    quadraticBezierTo(w * 0.5f, h + 24f, 0f, h - 36f)
                    close()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                // Header Background with Mesh Gradient and Curved Bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(headerCurveShape)
                        .background(brush = bannerGradient)
                ) {
                    // Decorative Translucent Circles
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 40.dp, y = (-30).dp)
                            .background(Color.White.copy(alpha = 0.08f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.TopStart)
                            .offset(x = (-30).dp, y = 20.dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                    )

                    // Header Top Action Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.profileTitle,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        // Glassmorphic Settings Icon Button
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // CENTERED GEOMETRIC AVATAR
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = 5.dp)
                        .border(3.dp, surface, RoundedCornerShape(26.dp))
                        .padding(3.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SoftBrown),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initialLetter,
                        fontSize = 34.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // --- CENTERED USER NAME ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayName,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- STATISTIK AKTIVITAS (OPSI B: CIRCULAR PROGRESS GAUGE DASHBOARD) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = strings.statsTitle,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // DASHBOARD ROW: CIRCULAR PROGRESS GAUGE (LEFT) + METRICS (RIGHT)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Sisi Kiri: Circular Progress Gauge Ring
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    progress = { (completionRate / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxSize(),
                                    color = SoftBrown,
                                    strokeWidth = 7.dp,
                                    trackColor = lineLight25
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$completionRate%",
                                        fontSize = 18.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    )
                                    Text(
                                        text = "Selesai",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = textSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Sisi Kanan: Metrik Vertikal (Total Jadwal & Total Catatan)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Metric 1: Total Jadwal
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(softBrown12, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                            contentDescription = null,
                                            tint = SoftBrown,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "$totalTasks",
                                            fontSize = 18.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        Text(
                                            text = strings.totalTasks,
                                            fontSize = 11.sp,
                                            color = textSecondary
                                        )
                                    }
                                }

                                // Metric 2: Jadwal Selesai (Completed Tasks)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(softBrown12, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = SoftBrown,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "$completedTasks",
                                            fontSize = 18.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        Text(
                                            text = strings.completedTasksStat,
                                            fontSize = 11.sp,
                                            color = textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(color = lineLight20, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // WEEKDAY ACTIVITY TRACKER ROW (S S R K J S M)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val weekHeaderDays = strings.weekDayHeaders
                            weekHeaderDays.forEachIndexed { index, dayLabel ->
                                val isTodayIndex = (index + 1) == currentDayOfWeek
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = dayLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (isTodayIndex) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isTodayIndex) SoftBrown else textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(if (isTodayIndex) 8.dp else 5.dp)
                                            .background(
                                                color = if (isTodayIndex) SoftBrown else lineLight35,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- SECONDARY FLOATING FEATURE CARD (MODE FOKUS & KONSISTENSI) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFocusMode() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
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
                                    .background(softBrown15, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_target_focus),
                                    contentDescription = "Focus Mode",
                                    tint = SoftBrown,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = strings.focusModeTitle,
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = strings.focusModeSubtitle,
                                    fontSize = 11.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(softBrown12, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Focus Mode",
                                tint = SoftBrown,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
