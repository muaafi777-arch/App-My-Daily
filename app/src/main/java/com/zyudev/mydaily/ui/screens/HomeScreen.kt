package com.zyudev.mydaily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.R
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.ui.theme.SoftBrown
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    userName: String,
    tasks: List<Task>,
    strings: AppStrings,
    bannerBg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onToggleTask: (String) -> Unit,
    onNavigateToSchedule: () -> Unit,
    onOpenSidebar: () -> Unit
) {
    val today = remember { LocalDate.now() }
    val todayTasks = remember(tasks, today) { tasks.filter { it.date == today } }
    
    val (completedCount, activeCount) = remember(todayTasks) {
        val completed = todayTasks.count { it.isCompleted }
        val active = (todayTasks.size - completed).coerceAtLeast(0)
        Pair(completed, active)
    }

    val dateFormatter = remember(strings.locale) { DateTimeFormatter.ofPattern("EEEE, d MMMM", strings.locale) }
    val monthFormatter = remember(strings.locale) { DateTimeFormatter.ofPattern("MMM yyyy", strings.locale) }

    val lineLight = remember(line) { line.copy(alpha = 0.25f) }
    val textSecondaryHalf = remember(textSecondary) { textSecondary.copy(alpha = 0.5f) }
    val softBrownLight = remember { SoftBrown.copy(alpha = 0.15f) }
    val whiteOverlay20 = remember { Color.White.copy(alpha = 0.2f) }
    val whiteOverlay15 = remember { Color.White.copy(alpha = 0.15f) }
    val whiteOverlay85 = remember { Color.White.copy(alpha = 0.85f) }
    val bannerGradient = remember(bannerBg) { Brush.verticalGradient(colors = listOf(bannerBg, SoftBrown)) }

    val displayName = if (userName.trim().isNotEmpty()) userName.trim() else "User"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
    ) {
        // --- TOP USER PROFILE HEADER WITH SIDEBAR ICON ON LEFT ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // TOP LEFT: SIDEBAR MENU BUTTON
                IconButton(
                    onClick = onOpenSidebar,
                    modifier = Modifier
                        .size(44.dp)
                        .background(lineLight, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Sidebar Menu",
                        tint = textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // User Greeting & Date Subtitle
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.welcomeBack}, $displayName",
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = today.format(dateFormatter),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = textSecondary
                    )
                }
            }
        }

        // --- CLEAN HERO OVERVIEW BANNER CARD WITH 3 METRIC BOXES ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(brush = bannerGradient)
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header inside Overview Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.todaysOverview,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        // Month Year Badge Pill
                        Box(
                            modifier = Modifier
                                .background(whiteOverlay20, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = today.format(monthFormatter),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3 Metric Blocks Row: Aktif, Selesai, Total
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Metric 1: Aktif (Active)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(whiteOverlay15, RoundedCornerShape(16.dp))
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$activeCount",
                                    fontSize = 24.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Aktif",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = whiteOverlay85
                                )
                            }
                        }

                        // Metric 2: Selesai (Completed)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(whiteOverlay15, RoundedCornerShape(16.dp))
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$completedCount",
                                    fontSize = 24.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = strings.completed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = whiteOverlay85
                                )
                            }
                        }

                        // Metric 3: Total
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(whiteOverlay15, RoundedCornerShape(16.dp))
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${todayTasks.size}",
                                    fontSize = 24.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Total",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = whiteOverlay85
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        // --- OVERVIEW RECENT SCHEDULE HEADER ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.todaysSchedule,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                TextButton(
                    onClick = onNavigateToSchedule,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(strings.viewAll, color = SoftBrown, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // --- TASK LIST SECTION ---
        if (todayTasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = line,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.noTasksToday,
                            color = textSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            items(todayTasks, key = { it.id }) { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable { onToggleTask(task.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Time Column
                        Column(
                            modifier = Modifier.width(56.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = task.time,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (task.isCompleted) textSecondaryHalf else textPrimary
                            )
                        }

                        // Vertical Divider Line
                        Box(
                            modifier = Modifier
                                .height(24.dp)
                                .width(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(if (task.isCompleted) line else SoftBrown)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (task.isCompleted) textSecondaryHalf else textPrimary,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                            if (task.isFocusTask) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .background(softBrownLight, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_target_focus),
                                            contentDescription = null,
                                            tint = SoftBrown,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.focusTaskBadge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftBrown
                                        )
                                    }
                                }
                            }
                        }

                        // Checkbox Icon
                        IconButton(
                            onClick = { onToggleTask(task.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            if (task.isCompleted) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SoftBrown,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .border(2.dp, textSecondaryHalf, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
