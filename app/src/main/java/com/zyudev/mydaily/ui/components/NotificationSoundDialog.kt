package com.zyudev.mydaily.ui.components

import android.media.MediaPlayer
import android.media.RingtoneManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.AppStrings
import com.zyudev.mydaily.model.AppSound
import com.zyudev.mydaily.ui.theme.FabColor
import com.zyudev.mydaily.ui.theme.SoftBrown

@Composable
fun NotificationSoundDialog(
    currentSound: AppSound,
    strings: AppStrings,
    surface: Color,
    textPrimary: Color,
    textSecondary: Color,
    line: Color,
    onDismiss: () -> Unit,
    onSelectSound: (AppSound) -> Unit
) {
    val context = LocalContext.current
    var tempSelectedSound by remember { mutableStateOf(currentSound) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun playSoundPreview(sound: AppSound) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null

            val player = if (sound.rawFileName != null) {
                val resId = context.resources.getIdentifier(sound.rawFileName, "raw", context.packageName)
                if (resId != 0) MediaPlayer.create(context, resId) else null
            } else {
                val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                MediaPlayer.create(context, defaultUri)
            }

            player?.setOnCompletionListener {
                it.release()
                mediaPlayer = null
            }
            player?.start()
            mediaPlayer = player
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            onDismiss()
        },
        containerColor = surface,
        title = {
            Text(
                text = strings.soundSettingTitle,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.soundSettingSubTitle,
                    fontSize = 12.sp,
                    color = textSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                AppSound.values().forEach { sound ->
                    val isSelected = tempSelectedSound == sound
                    val soundName = when (sound) {
                        AppSound.DEFAULT -> strings.soundDefaultLabel
                        AppSound.BELL -> strings.soundBellLabel
                        AppSound.CHIME -> strings.soundChimeLabel
                        AppSound.ALARM -> strings.soundAlarmLabel
                        AppSound.CATMEOW1 -> strings.soundCatMeow1Label
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) SoftBrown.copy(alpha = 0.15f) else Color.Transparent
                            )
                            .clickable {
                                tempSelectedSound = sound
                                playSoundPreview(sound)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                tempSelectedSound = sound
                                playSoundPreview(sound)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = SoftBrown,
                                unselectedColor = line
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = soundName,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) SoftBrown else textPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    mediaPlayer?.stop()
                    mediaPlayer?.release()
                    mediaPlayer = null
                    onSelectSound(tempSelectedSound)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = FabColor)
            ) {
                Text(strings.save, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    mediaPlayer?.stop()
                    mediaPlayer?.release()
                    mediaPlayer = null
                    onDismiss()
                }
            ) {
                Text(strings.cancel, color = textSecondary)
            }
        }
    )
}
