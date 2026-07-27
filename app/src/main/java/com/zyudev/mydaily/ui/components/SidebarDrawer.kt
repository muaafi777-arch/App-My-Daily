package com.zyudev.mydaily.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.R
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.ui.theme.SoftBrown

@Composable
fun SidebarDrawer(
    userName: String,
    strings: AppStrings,
    bannerBg: Color,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFocusMode: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val displayName = if (userName.trim().isNotEmpty()) userName.trim() else "User"
    val initialLetter = displayName.take(1).uppercase()

    var isVisible by remember { mutableStateOf(false) }

    val lineLight25 = remember(line) { line.copy(alpha = 0.25f) }
    val lineLight20 = remember(line) { line.copy(alpha = 0.2f) }
    val lineLight10 = remember(line) { line.copy(alpha = 0.1f) }
    val textSecondary60 = remember(textSecondary) { textSecondary.copy(alpha = 0.6f) }
    val softBrown15 = remember { SoftBrown.copy(alpha = 0.15f) }
    val backdropColor = remember { Color.Black.copy(alpha = 0.55f) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dimmed Semi-Transparent Backdrop Overlay
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(animationSpec = tween(250)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backdropColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        // Slide-In Left Side Navigation Panel
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(300)) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(250)) + fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(280.dp),
                color = surface,
                shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 28.dp)
                ) {
                    // --- SIDE PANEL HEADER (CLEAN USER NAME ONLY) ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(bannerBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initialLetter,
                                    fontSize = 20.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Text(
                                text = displayName,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .background(lineLight25, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Sidebar",
                                tint = textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = lineLight25, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(20.dp))

                    // --- MENU ITEMS LIST (CLEAN CRISP SANS-SERIF TYPOGRAPHY WITHOUT LONG DESCRIPTIONS) ---
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Item 1: Pengaturan (Settings)
                        SidebarMenuItem(
                            title = strings.settingsTitle,
                            iconVector = Icons.Default.Settings,
                            textPrimary = textPrimary,
                            line = line,
                            onClick = {
                                onDismiss()
                                onOpenSettings()
                            }
                        )

                        // Item 2: Mode Fokus & Konsistensi
                        SidebarMenuItem(
                            title = strings.focusModeTitle,
                            painterResId = R.drawable.ic_target_focus,
                            textPrimary = textPrimary,
                            line = line,
                            onClick = {
                                onDismiss()
                                onOpenFocusMode()
                            }
                        )

                        // Item 3: Jadwal Harian
                        SidebarMenuItem(
                            title = strings.navSchedule,
                            iconVector = Icons.Default.DateRange,
                            textPrimary = textPrimary,
                            line = line,
                            onClick = {
                                onDismiss()
                                onNavigateToSchedule()
                            }
                        )

                        // Item 4: Catatan Saya
                        SidebarMenuItem(
                            title = strings.myNotesTitle,
                            iconVector = Icons.Outlined.Description,
                            textPrimary = textPrimary,
                            line = line,
                            onClick = {
                                onDismiss()
                                onNavigateToNotes()
                            }
                        )

                        // Item 5: Profil Saya
                        SidebarMenuItem(
                            title = strings.profileTitle,
                            iconVector = Icons.Default.Person,
                            textPrimary = textPrimary,
                            line = line,
                            onClick = {
                                onDismiss()
                                onNavigateToProfile()
                            }
                        )
                    }

                    HorizontalDivider(color = lineLight20, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Beta v1.4",
                        fontSize = 11.sp,
                        color = textSecondary60,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarMenuItem(
    title: String,
    iconVector: ImageVector? = null,
    painterResId: Int? = null,
    textPrimary: Color,
    line: Color,
    onClick: () -> Unit
) {
    val lineLight10 = remember(line) { line.copy(alpha = 0.1f) }
    val softBrown15 = remember { SoftBrown.copy(alpha = 0.15f) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = lineLight10),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(color = softBrown15, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (iconVector != null) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = title,
                        tint = SoftBrown,
                        modifier = Modifier.size(20.dp)
                    )
                } else if (painterResId != null) {
                    Icon(
                        painter = painterResource(id = painterResId),
                        contentDescription = title,
                        tint = SoftBrown,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                color = textPrimary
            )
        }
    }
}
