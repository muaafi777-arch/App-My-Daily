package com.zyudev.mydaily.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
    line: Color
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    var tempUserName by remember(userName) { mutableStateOf(userName) }
    val isUserNameChanged = tempUserName != userName
    var showSoundDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
            .verticalScroll(scrollState)
            .padding(24.dp)
    ) {
        Text(
            text = strings.settingsTitle,
            fontSize = 24.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
        Text(
            text = strings.settingsSubTitle,
            fontSize = 13.sp,
            fontFamily = FontFamily.SansSerif,
            color = textSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Card 0: Profil Pengguna (User Name)
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = surface),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = strings.userNameTitle,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    color = textPrimary
                )
                Text(
                    text = strings.userNameSubTitle,
                    fontSize = 12.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = tempUserName,
                    onValueChange = { tempUserName = it },
                    placeholder = { Text(strings.userNamePlaceholder, fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftBrown,
                        unfocusedBorderColor = line,
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isUserNameChanged) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { tempUserName = userName }) {
                            Text(strings.cancel, color = textSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onUserNameChange(tempUserName) },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBrown)
                        ) {
                            Text(strings.save, color = Color.White)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 1: Bahasa Aplikasi (Indonesian / English)
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = surface),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                        Text(
                            text = strings.languageSettingSubTitle,
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.values().forEach { lang ->
                        val isSelected = currentLanguage == lang
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.displayName, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftBrown,
                                selectedLabelColor = Color.White,
                                containerColor = line.copy(alpha = 0.3f),
                                labelColor = textPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Pengaturan Tema (Dark / Light Mode)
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

        // Card 3: Pengaturan Notifikasi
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

        // Card 4: Sound Notifikasi Selector Card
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

        // Info Aplikasi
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
                // Logo Inisial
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
                    text = "Versi Beta 1.2",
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
