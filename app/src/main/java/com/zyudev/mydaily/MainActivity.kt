package com.zyudev.mydaily

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyudev.mydaily.data.StorageManager
import com.zyudev.mydaily.data.cancelTaskNotification
import com.zyudev.mydaily.data.getAppStrings
import com.zyudev.mydaily.data.scheduleTaskNotification
import com.zyudev.mydaily.model.AppLanguage
import com.zyudev.mydaily.model.NavScreen
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.ui.components.FullMonthCalendarDialog
import com.zyudev.mydaily.ui.components.NoteDialog
import com.zyudev.mydaily.ui.components.TaskDialog
import com.zyudev.mydaily.ui.screens.HomeScreen
import com.zyudev.mydaily.ui.screens.NotesScreen
import com.zyudev.mydaily.ui.screens.ProfileScreen
import com.zyudev.mydaily.ui.screens.ScheduleScreen
import com.zyudev.mydaily.ui.screens.SettingsScreen
import com.zyudev.mydaily.ui.theme.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DailyScheduleApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyScheduleApp() {
    val context = LocalContext.current
    val storageManager = remember { StorageManager(context) }

    var currentScreen by remember { mutableStateOf(NavScreen.HOME) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentWeekStart by remember { 
        mutableStateOf(LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))) 
    }

    // Persistent App Language State
    var currentLanguage by remember { 
        val savedLang = storageManager.loadLanguage()
        val lang = if (savedLang == "en") AppLanguage.ENGLISH else AppLanguage.INDONESIAN
        mutableStateOf(lang) 
    }
    val strings = remember(currentLanguage) { getAppStrings(currentLanguage) }

    // Persistent App Settings State
    var isDarkMode by remember { mutableStateOf(storageManager.loadDarkMode()) }
    var isNotificationEnabled by remember { mutableStateOf(storageManager.loadNotificationEnabled()) }
    var selectedSound by remember { mutableStateOf(storageManager.loadSelectedSound()) }
    var userName by remember { mutableStateOf(storageManager.loadUserName()) }

    // Android 13+ Notification Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Dynamic Theme Color Mapping
    val bg = if (isDarkMode) DarkBackground else WarmCream
    val surface = if (isDarkMode) DarkSurface else Color.White
    val textPrimary = if (isDarkMode) DarkText else DarkGray
    val textSecondary = if (isDarkMode) DarkSubText else SoftBrown
    val line = if (isDarkMode) DarkLine else MutedLine
    val bannerBg = if (isDarkMode) DarkBannerBg else SoftBrown

    // Persistent State
    var tasks by remember { mutableStateOf(storageManager.loadTasks()) }
    var notes by remember { mutableStateOf(storageManager.loadNotes()) }

    // Dialog & Frame States
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var showFullCalendar by remember { mutableStateOf(false) }
    var isSettingsFrameOpen by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            background = bg,
            surface = surface,
            onBackground = textPrimary,
            onSurface = textPrimary
        )
    ) {
        Scaffold(
            bottomBar = {
                if (!isSettingsFrameOpen) {
                    NavigationBar(
                        containerColor = surface,
                        tonalElevation = 8.dp
                    ) {
                        NavScreen.values().forEach { screen ->
                            val isSelected = currentScreen == screen
                            val navTitle = when (screen) {
                                NavScreen.HOME -> strings.navHome
                                NavScreen.SCHEDULE -> strings.navSchedule
                                NavScreen.NOTES -> strings.navNotes
                                NavScreen.PROFILE -> strings.navProfile
                            }

                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { 
                                    isSettingsFrameOpen = false
                                    currentScreen = screen 
                                },
                                label = {
                                    Text(
                                        text = navTitle,
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) textPrimary else textSecondary
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                        contentDescription = navTitle,
                                        tint = if (isSelected) textPrimary else textSecondary
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = bg
                                )
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (!isSettingsFrameOpen && (currentScreen == NavScreen.SCHEDULE || currentScreen == NavScreen.NOTES)) {
                    FloatingActionButton(
                        onClick = {
                            if (currentScreen == NavScreen.SCHEDULE) {
                                editingTask = null
                                showTaskDialog = true
                            } else {
                                editingNote = null
                                showNoteDialog = true
                            }
                        },
                        containerColor = FabColor,
                        contentColor = Color.White,
                        shape = CircleShape,
                        elevation = FloatingActionButtonDefaults.elevation(4.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add")
                    }
                }
            },
            containerColor = bg
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                AnimatedContent(
                    targetState = isSettingsFrameOpen,
                    transitionSpec = {
                        if (targetState) {
                            (slideInHorizontally(animationSpec = tween(300), initialOffsetX = { fullWidth -> fullWidth }) + fadeIn(animationSpec = tween(300)))
                                .togetherWith(slideOutHorizontally(animationSpec = tween(300), targetOffsetX = { fullWidth -> -fullWidth }) + fadeOut(animationSpec = tween(300)))
                        } else {
                            (slideInHorizontally(animationSpec = tween(300), initialOffsetX = { fullWidth -> -fullWidth }) + fadeIn(animationSpec = tween(300)))
                                .togetherWith(slideOutHorizontally(animationSpec = tween(300), targetOffsetX = { fullWidth -> fullWidth }) + fadeOut(animationSpec = tween(300)))
                        }
                    },
                    label = "SettingsScreenTransition"
                ) { settingsOpen ->
                    if (settingsOpen) {
                        SettingsScreen(
                            userName = userName,
                            onUserNameChange = { newName ->
                                userName = newName
                                storageManager.saveUserName(newName)
                            },
                            currentLanguage = currentLanguage,
                            onSelectLanguage = { newLang ->
                                currentLanguage = newLang
                                storageManager.saveLanguage(newLang.code)
                            },
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = { enabled ->
                                isDarkMode = enabled
                                storageManager.saveDarkMode(enabled)
                            },
                            isNotificationEnabled = isNotificationEnabled,
                            onToggleNotification = { enabled ->
                                isNotificationEnabled = enabled
                                storageManager.saveNotificationEnabled(enabled)
                            },
                            selectedSound = selectedSound,
                            onSelectSound = { sound ->
                                selectedSound = sound
                                storageManager.saveSelectedSound(sound.id)
                            },
                            strings = strings,
                            surface = surface,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            line = line,
                            onBack = { isSettingsFrameOpen = false }
                        )
                    } else {
                        when (currentScreen) {
                            NavScreen.HOME -> HomeScreen(
                                userName = userName,
                                tasks = tasks,
                                strings = strings,
                                bannerBg = bannerBg,
                                surface = surface,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                line = line,
                                onToggleTask = { taskId ->
                                    val updated = tasks.map { if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it }
                                    tasks = updated
                                    storageManager.saveTasks(updated)
                                },
                                onNavigateToSchedule = { currentScreen = NavScreen.SCHEDULE }
                            )
                            NavScreen.SCHEDULE -> ScheduleScreen(
                                tasks = tasks,
                                selectedDate = selectedDate,
                                currentWeekStart = currentWeekStart,
                                strings = strings,
                                bg = bg,
                                surface = surface,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                line = line,
                                onDateSelected = { selectedDate = it },
                                onPrevWeek = { currentWeekStart = currentWeekStart.minusWeeks(1) },
                                onNextWeek = { currentWeekStart = currentWeekStart.plusWeeks(1) },
                                onOpenFullCalendar = { showFullCalendar = true },
                                onToggleTask = { taskId ->
                                    val updated = tasks.map { if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it }
                                    tasks = updated
                                    storageManager.saveTasks(updated)
                                },
                                onEditTask = { task ->
                                    editingTask = task
                                    showTaskDialog = true
                                },
                                onDeleteTask = { taskId ->
                                    cancelTaskNotification(context, taskId)
                                    val updated = tasks.filter { it.id != taskId }
                                    tasks = updated
                                    storageManager.saveTasks(updated)
                                }
                            )
                            NavScreen.NOTES -> NotesScreen(
                                notes = notes,
                                strings = strings,
                                bannerBg = bannerBg,
                                surface = surface,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                onEditNote = { note ->
                                    editingNote = note
                                    showNoteDialog = true
                                },
                                onDeleteNote = { noteId ->
                                    val updated = notes.filter { it.id != noteId }
                                    notes = updated
                                    storageManager.saveNotes(updated)
                                }
                            )
                            NavScreen.PROFILE -> ProfileScreen(
                                userName = userName,
                                tasks = tasks,
                                notes = notes,
                                strings = strings,
                                bannerBg = bannerBg,
                                surface = surface,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                line = line,
                                onOpenSettings = { isSettingsFrameOpen = true }
                            )
                        }
                    }
                }
            }
        }

        // Full Month Calendar Dialog
        if (showFullCalendar) {
            FullMonthCalendarDialog(
                selectedDate = selectedDate,
                tasks = tasks,
                strings = strings,
                bg = bg,
                surface = surface,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                onDateSelected = { newDate ->
                    selectedDate = newDate
                    currentWeekStart = newDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                },
                onDismiss = { showFullCalendar = false }
            )
        }

        // Task Dialog
        if (showTaskDialog) {
            TaskDialog(
                initialTask = editingTask,
                selectedDate = selectedDate,
                strings = strings,
                bg = bg,
                surface = surface,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                line = line,
                onDismiss = { showTaskDialog = false },
                onSave = { taskToSave ->
                    val updated = if (editingTask == null) {
                        tasks + taskToSave
                    } else {
                        tasks.map { if (it.id == taskToSave.id) taskToSave else it }
                    }
                    tasks = updated
                    storageManager.saveTasks(updated)
                    if (isNotificationEnabled) {
                        scheduleTaskNotification(context, taskToSave, strings)
                    }
                    showTaskDialog = false
                }
            )
        }

        // Note Dialog
        if (showNoteDialog) {
            NoteDialog(
                initialNote = editingNote,
                strings = strings,
                surface = surface,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                line = line,
                onDismiss = { showNoteDialog = false },
                onSave = { noteToSave ->
                    val updated = if (editingNote == null) {
                        notes + noteToSave
                    } else {
                        notes.map { if (it.id == noteToSave.id) noteToSave else it }
                    }
                    notes = updated
                    storageManager.saveNotes(updated)
                    showNoteDialog = false
                }
            )
        }
    }
}
