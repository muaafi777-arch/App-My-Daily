package com.zyudev.mydaily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.AppLanguage
import com.zyudev.mydaily.model.AppSound
import com.zyudev.mydaily.ui.components.NotificationSoundDialog
import com.zyudev.mydaily.ui.theme.SoftBrown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userName: String,
    onUserNameChange: (String) -> Unit,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    isNotificationEnabled: Boolean,
    onToggleNotification: (Boolean) -> Unit,
    selectedSound: AppSound,
    onSelectSound: (AppSound) -> Unit,
    strings: AppStrings,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    var tempUserName by remember(userName) { mutableStateOf(userName) }
    var showUserNameDialog by remember { mutableStateOf(false) }
    var showSoundDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        // --- FIXED HEADER (TIDAK IKUT SCROLL) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(line.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = strings.settingsTitle,
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    text = strings.settingsSubTitle,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = textSecondary
                )
            }
        }

        HorizontalDivider(color = line.copy(alpha = 0.3f), thickness = 1.dp)

        // --- SCROLLABLE BODY CONTENT ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            // --- CARD 0: EDIT NAMA PENGGUNA (DENGAN TOMBOL GANTI & POPUP) ---
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = strings.userNameTitle,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (userName.trim().isNotEmpty()) userName.trim() else "User",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.SansSerif,
                                color = SoftBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = {
                            tempUserName = if (userName.trim().isNotEmpty()) userName.trim() else "User"
                            showUserNameDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftBrown),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.changeBtn, fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            // POPUP DIALOG EDIT NAMA PENGGUNA
            if (showUserNameDialog) {
                AlertDialog(
                    onDismissRequest = { showUserNameDialog = false },
                    title = {
                        Text(
                            text = strings.editProfileTitle,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    },
                    text = {
                        Column {
                            Text(
                                text = strings.userNameSubTitle,
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = tempUserName,
                                onValueChange = { tempUserName = it },
                                placeholder = { Text("User", fontSize = 13.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SoftBrown,
                                    unfocusedBorderColor = line,
                                    focusedTextColor = textPrimary,
                                    unfocusedTextColor = textPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val finalName = if (tempUserName.trim().isEmpty()) "User" else tempUserName.trim()
                                onUserNameChange(finalName)
                                showUserNameDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBrown)
                        ) {
                            Text(strings.save, color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showUserNameDialog = false }) {
                            Text(strings.cancel, color = textSecondary)
                        }
                    },
                    containerColor = surface,
                    shape = RoundedCornerShape(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CARD 1: BAHASA APLIKASI ---
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = strings.languageSettingTitle,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = currentLanguage.displayName,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.SansSerif,
                                color = SoftBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = { showLanguageDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftBrown),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.changeBtn, fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            if (showLanguageDialog) {
                AlertDialog(
                    onDismissRequest = { showLanguageDialog = false },
                    title = {
                        Text(
                            text = strings.languageSettingTitle,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.values().forEach { lang ->
                                val isSelected = currentLanguage == lang
                                Card(
                                    onClick = {
                                        onSelectLanguage(lang)
                                        showLanguageDialog = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) SoftBrown.copy(alpha = 0.15f) else line.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) SoftBrown else line,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = lang.displayName,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) SoftBrown else textPrimary
                                        )
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                onSelectLanguage(lang)
                                                showLanguageDialog = false
                                            },
                                            colors = RadioButtonDefaults.colors(selectedColor = SoftBrown)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showLanguageDialog = false }) {
                            Text(strings.cancel, color = textSecondary)
                        }
                    },
                    containerColor = surface,
                    shape = RoundedCornerShape(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CARD 2: PENGATURAN TEMA (DARK / LIGHT MODE) ---
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = strings.darkThemeTitle,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                            Text(
                                text = if (isDarkMode) strings.darkThemeActive else strings.darkThemeInactive,
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }
                    }

                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SoftBrown,
                            uncheckedThumbColor = SoftBrown,
                            uncheckedTrackColor = line
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CARD 3: PENGATURAN NOTIFIKASI ---
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = strings.notifSettingTitle,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary
                            )
                            Text(
                                text = if (isNotificationEnabled) strings.notifEnabledText else strings.notifDisabledText,
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }
                    }

                    Switch(
                        checked = isNotificationEnabled,
                        onCheckedChange = onToggleNotification,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SoftBrown,
                            uncheckedThumbColor = SoftBrown,
                            uncheckedTrackColor = line
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CARD 4: SUARA NOTIFIKASI ---
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                val selectedSoundName = when (selectedSound) {
                    AppSound.DEFAULT -> strings.soundDefaultLabel
                    AppSound.BELL -> strings.soundBellLabel
                    AppSound.CHIME -> strings.soundChimeLabel
                    AppSound.ALARM -> strings.soundAlarmLabel
                    AppSound.CATMEOW1 -> strings.soundCatMeow1Label
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.soundSettingTitle,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${strings.soundSelectedPrefix} $selectedSoundName",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.SansSerif,
                            color = SoftBrown,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { showSoundDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftBrown),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.changeBtn, fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            if (showSoundDialog) {
                NotificationSoundDialog(
                    currentSound = selectedSound,
                    strings = strings,
                    surface = surface,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    line = line,
                    onDismiss = { showSoundDialog = false },
                    onSelectSound = { sound ->
                        onSelectSound(sound)
                        showSoundDialog = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- INFO APLIKASI ---
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(SoftBrown.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "MD",
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = SoftBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "My Daily",
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = "Versi Beta 1.3",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = textSecondary,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    HorizontalDivider(color = line, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = strings.appDescriptionText,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = textSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
