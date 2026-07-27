package com.zyudev.mydaily

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.zyudev.mydaily.data.StorageManager
import com.zyudev.mydaily.data.cancelTaskNotification
import com.zyudev.mydaily.data.scheduleFocusGoalNotifications
import com.zyudev.mydaily.data.cancelFocusGoalNotifications
import com.zyudev.mydaily.data.getAppStrings
import com.zyudev.mydaily.data.scheduleTaskNotification
import com.zyudev.mydaily.model.AppLanguage
import com.zyudev.mydaily.model.FocusGoal
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.model.isTaskTimePassed
import com.zyudev.mydaily.ui.components.FullMonthCalendarDialog

import com.zyudev.mydaily.ui.components.SidebarDrawer
import com.zyudev.mydaily.ui.components.TaskDialog
import com.zyudev.mydaily.ui.screens.FocusModeScreen
import com.zyudev.mydaily.ui.screens.HomeScreen
import com.zyudev.mydaily.ui.screens.NoteEditorScreen
import com.zyudev.mydaily.ui.screens.NotesScreen
import com.zyudev.mydaily.ui.screens.ProfileScreen
import com.zyudev.mydaily.ui.screens.ScheduleScreen
import com.zyudev.mydaily.ui.screens.SettingsScreen
import com.zyudev.mydaily.ui.theme.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyDailyApp()
        }
    }
}

enum class NavScreen(val index: Int) {
    HOME(0), SCHEDULE(1), PROFILE(2)
}

@Composable
fun MyDailyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isAppReady by remember { mutableStateOf(false) }
    var storageManagerOpt by remember { mutableStateOf<StorageManager?>(null) }

    // State Pengaturan (Tema & Bahasa)
    var isDarkMode by remember { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf(AppLanguage.INDONESIAN) }

    var isNotificationEnabled by remember { mutableStateOf(true) }
    var selectedSound by remember { mutableStateOf(com.zyudev.mydaily.model.AppSound.DEFAULT) }
    var userName by remember { mutableStateOf("User") }
    
    // Persistent State
    var tasks by remember { mutableStateOf<List<Task>>(emptyList()) }
    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }
    var focusGoals by remember { mutableStateOf<List<FocusGoal>>(emptyList()) }
    var noteFolders by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val sm = StorageManager(context)
            sm.initialize()
            
            val darkMode = sm.loadDarkMode()
            val langStr = sm.loadLanguage()
            val notif = sm.loadNotificationEnabled()
            val sound = sm.loadSelectedSound()
            val name = sm.loadUserName()
            
            val initialTasks = sm.loadTasks()
            val initialNotes = sm.loadNotes()
            val initialFocusGoals = sm.loadFocusGoals()
            val initialFolders = sm.loadNoteFolders()
            
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                storageManagerOpt = sm
                isDarkMode = darkMode
                currentLanguage = AppLanguage.fromCode(langStr)
                isNotificationEnabled = notif
                selectedSound = sound
                userName = name
                tasks = initialTasks
                notes = initialNotes
                focusGoals = initialFocusGoals
                noteFolders = initialFolders
                isAppReady = true
            }
        }
    }

    if (!isAppReady || storageManagerOpt == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(WarmCream),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "MyDaily",
                    fontSize = 32.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = SoftBrown
                )
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator(color = SoftBrown)
            }
        }
        return
    }

    val storageManager = storageManagerOpt!!
    val strings = getAppStrings(currentLanguage)

    // Dynamic Theme Palette
    val bg = if (isDarkMode) DarkBackground else WarmCream
    val surface = if (isDarkMode) DarkSurface else Color.White
    val textPrimary = if (isDarkMode) DarkText else DarkGray
    val textSecondary = if (isDarkMode) DarkSubText else SoftBrown
    val line = if (isDarkMode) DarkLine else MutedLine
    val bannerBg = if (isDarkMode) DarkBannerBg else SoftBrown

    // State Launcher Izin Notifikasi (Android 13+)
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            isNotificationEnabled = false
            storageManager.saveNotificationEnabled(false)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // State Navigasi Utama & Tanggal
    var currentScreen by remember { mutableStateOf(NavScreen.HOME) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentWeekStart by remember { mutableStateOf(LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))) }

    // Reset tanggal ke Hari Ini saat beralih dari Layar Jadwal
    LaunchedEffect(currentScreen) {
        if (currentScreen != NavScreen.SCHEDULE) {
            val today = LocalDate.now()
            selectedDate = today
            currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        }
    }

    val displayTasks: List<Task> = remember(tasks, focusGoals) {
        val focusTasksList = mutableListOf<Task>()
        focusGoals.forEach { goal ->
            val endGoalDate = goal.startDate.plusDays(goal.targetDays.toLong() - 1)
            var curr = goal.startDate
            while (!curr.isAfter(endGoalDate)) {
                focusTasksList.add(
                    Task(
                        id = "focus_${goal.id}_$curr",
                        date = curr,
                        time = goal.time,
                        title = goal.title,
                        isCompleted = goal.isCompletedForDate(curr),
                        isFocusTask = true,
                        focusGoalId = goal.id
                    )
                )
                curr = curr.plusDays(1)
            }
        }
        tasks + focusTasksList
    }

    // Dialog & Frame States
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    var editingNote by remember { mutableStateOf<Note?>(null) }
    var showFullCalendar by remember { mutableStateOf(false) }
    var isSettingsFrameOpen by remember { mutableStateOf(false) }
    var isFocusModeOpen by remember { mutableStateOf(false) }
    var isSidebarOpen by remember { mutableStateOf(false) }
    var isNotesFrameOpen by remember { mutableStateOf(false) }
    var isNoteEditorOpen by remember { mutableStateOf(false) }
    var activeNoteForEditor by remember { mutableStateOf<Note?>(null) }

    // Auto-refresh notes & folders from Storage whenever Notes frame opens or App resumes from background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, isNotesFrameOpen) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch {
                    notes = storageManager.loadNotes()
                    noteFolders = storageManager.loadNoteFolders()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (isNotesFrameOpen) {
            scope.launch {
                notes = storageManager.loadNotes()
                noteFolders = storageManager.loadNoteFolders()
            }
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle System Back Button (Hardware / Gesture Back)
    BackHandler(enabled = showFullCalendar) {
        showFullCalendar = false
    }
    BackHandler(enabled = isNoteEditorOpen) {
        isNoteEditorOpen = false
    }
    BackHandler(enabled = isNotesFrameOpen && !isNoteEditorOpen) {
        isNotesFrameOpen = false
    }
    BackHandler(enabled = showTaskDialog && !showFullCalendar) {
        showTaskDialog = false
    }
    BackHandler(enabled = isFocusModeOpen && !isNotesFrameOpen && !isNoteEditorOpen && !showTaskDialog && !showFullCalendar) {
        isFocusModeOpen = false
    }
    BackHandler(enabled = isSidebarOpen) {
        isSidebarOpen = false
    }
    BackHandler(enabled = isSettingsFrameOpen && !isSidebarOpen && !isFocusModeOpen && !isNotesFrameOpen && !isNoteEditorOpen && !showTaskDialog && !showFullCalendar) {
        isSettingsFrameOpen = false
    }
    BackHandler(enabled = !isSidebarOpen && !isSettingsFrameOpen && !isFocusModeOpen && !isNotesFrameOpen && !isNoteEditorOpen && !showTaskDialog && !showFullCalendar && currentScreen != NavScreen.HOME) {
        currentScreen = NavScreen.HOME
    }

    // Task Toggle Handler
    val handleToggleTask: (String) -> Unit = { taskId ->
        val targetTask = displayTasks.find { it.id == taskId }
        if (targetTask != null && !targetTask.isCompleted && !isTaskTimePassed(targetTask.date, targetTask.time)) {
            Toast.makeText(context, strings.taskTimeNotReachedToast, Toast.LENGTH_SHORT).show()
        } else {
            if (taskId.startsWith("focus_")) {
                val parts = taskId.split("_")
                if (parts.size >= 3) {
                    val goalId = parts[1]
                    val dateStr = parts[2]
                    val targetDate = LocalDate.parse(dateStr)
                    val updatedGoals = focusGoals.map { goal ->
                        if (goal.id == goalId) {
                            val alreadyDone = goal.isCompletedForDate(targetDate)
                            val newCompletedDates = if (alreadyDone) {
                                goal.completedDates.filter { it != targetDate }
                            } else {
                                goal.completedDates + targetDate
                            }
                            goal.copy(
                                completedDates = newCompletedDates,
                                completedDays = newCompletedDates.size,
                                lastCompletedDate = if (!alreadyDone) targetDate else goal.lastCompletedDate
                            )
                        } else goal
                    }
                    focusGoals = updatedGoals
                    scope.launch { storageManager.saveFocusGoals(updatedGoals) }
                }
            } else {
                val updated = tasks.map { if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it }
                tasks = updated
                scope.launch { storageManager.saveTasks(updated) }
            }
        }
    }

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
                if (!isSettingsFrameOpen && !isFocusModeOpen && !isNotesFrameOpen && !isNoteEditorOpen) {
                    NavigationBar(
                        containerColor = surface,
                        contentColor = textPrimary
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == NavScreen.HOME,
                            onClick = { currentScreen = NavScreen.HOME },
                            label = { Text(strings.navHome) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == NavScreen.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                    contentDescription = strings.navHome
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SoftBrown,
                                selectedTextColor = SoftBrown,
                                unselectedIconColor = textSecondary,
                                unselectedTextColor = textSecondary,
                                indicatorColor = SoftBrown.copy(alpha = 0.2f)
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == NavScreen.SCHEDULE,
                            onClick = { currentScreen = NavScreen.SCHEDULE },
                            label = { Text(strings.navSchedule) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == NavScreen.SCHEDULE) Icons.Filled.DateRange else Icons.Outlined.DateRange,
                                    contentDescription = strings.navSchedule
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SoftBrown,
                                selectedTextColor = SoftBrown,
                                unselectedIconColor = textSecondary,
                                unselectedTextColor = textSecondary,
                                indicatorColor = SoftBrown.copy(alpha = 0.2f)
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == NavScreen.PROFILE,
                            onClick = { currentScreen = NavScreen.PROFILE },
                            label = { Text(strings.navProfile) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == NavScreen.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                    contentDescription = strings.navProfile
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SoftBrown,
                                selectedTextColor = SoftBrown,
                                unselectedIconColor = textSecondary,
                                unselectedTextColor = textSecondary,
                                indicatorColor = SoftBrown.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            },
            floatingActionButton = {
                if (!isSettingsFrameOpen && !isFocusModeOpen && !isNotesFrameOpen && !isNoteEditorOpen && currentScreen == NavScreen.SCHEDULE) {
                    FloatingActionButton(
                        onClick = {
                            editingTask = null
                            showTaskDialog = true
                        },
                        containerColor = SoftBrown,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Task")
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
                    targetState = Pair(Pair(isNoteEditorOpen, isNotesFrameOpen), Pair(Pair(isSettingsFrameOpen, isFocusModeOpen), currentScreen)),
                    transitionSpec = {
                        val targetNav = targetState.second.second
                        val initialNav = initialState.second.second
                        val isNavigatingRight = targetNav.index >= initialNav.index

                        if (isNavigatingRight) {
                            slideInHorizontally(animationSpec = tween(200), initialOffsetX = { fullWidth -> fullWidth })
                                .togetherWith(slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { fullWidth -> -fullWidth }))
                        } else {
                            slideInHorizontally(animationSpec = tween(200), initialOffsetX = { fullWidth -> -fullWidth })
                                .togetherWith(slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { fullWidth -> fullWidth }))
                        } using SizeTransform(clip = false)
                    },
                    label = "MainScreenTransition"
                ) { (editorAndNotes, settingsFocusScreen) ->
                    val (editorOpen, notesFrameOpen) = editorAndNotes
                    val (settingsAndFocus, screen) = settingsFocusScreen
                    val (settingsOpen, focusOpen) = settingsAndFocus
                    if (editorOpen) {
                        NoteEditorScreen(
                            initialNote = activeNoteForEditor,
                            folders = noteFolders,
                            strings = strings,
                            bg = bg,
                            surface = surface,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            line = line,
                            onSaveNote = { savedNote ->
                                val exists = notes.any { it.id == savedNote.id }
                                val updatedNotes = if (exists) {
                                    notes.map { if (it.id == savedNote.id) savedNote else it }
                                } else {
                                    notes + savedNote
                                }
                                notes = updatedNotes
                                scope.launch { storageManager.saveNotes(updatedNotes) }
                                isNoteEditorOpen = false
                            },
                            onDeleteNote = { noteId ->
                                val updatedNotes = notes.filter { it.id != noteId }
                                notes = updatedNotes
                                scope.launch { storageManager.saveNotes(updatedNotes) }
                                isNoteEditorOpen = false
                            },
                            onBack = { isNoteEditorOpen = false }
                        )
                    } else if (notesFrameOpen) {
                        NotesScreen(
                            notes = notes,
                            folders = noteFolders,
                            strings = strings,
                            bg = bg,
                            surface = surface,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            line = line,
                            onOpenEditor = { note ->
                                activeNoteForEditor = note
                                isNoteEditorOpen = true
                            },
                            onAddFolder = { newFolder ->
                                if (!noteFolders.contains(newFolder)) {
                                    val updatedFolders = noteFolders + newFolder
                                    noteFolders = updatedFolders
                                    scope.launch { storageManager.saveNoteFolders(updatedFolders) }
                                }
                            },
                            onBack = { isNotesFrameOpen = false }
                        )
                    } else if (focusOpen) {
                        FocusModeScreen(
                            focusGoals = focusGoals,
                            strings = strings,
                            bg = bg,
                            surface = surface,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            line = line,
                            onAddGoal = { title, time, days, startDate ->
                                val newGoal = FocusGoal(
                                    title = title,
                                    time = time,
                                    targetDays = days,
                                    startDate = startDate
                                )
                                val updated = focusGoals + newGoal
                                focusGoals = updated
                                scope.launch { storageManager.saveFocusGoals(updated) }
                                if (isNotificationEnabled) {
                                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        scheduleFocusGoalNotifications(context, newGoal, strings)
                                    }
                                }
                            },
                            onToggleGoalDone = { goalId ->
                                 val todayDate = LocalDate.now()
                                 val goalToToggle = focusGoals.find { it.id == goalId }
                                 if (goalToToggle != null && !goalToToggle.isCompletedForDate(todayDate) && !isTaskTimePassed(todayDate, goalToToggle.time)) {
                                     Toast.makeText(context, strings.taskTimeNotReachedToast, Toast.LENGTH_SHORT).show()
                                 } else {
                                     val updatedGoals = focusGoals.map { goal ->
                                         if (goal.id == goalId) {
                                             val alreadyDone = goal.isCompletedForDate(todayDate)
                                             val newCompletedDates = if (alreadyDone) {
                                                 goal.completedDates.filter { it != todayDate }
                                             } else {
                                                 goal.completedDates + todayDate
                                             }
                                             goal.copy(
                                                 completedDates = newCompletedDates,
                                                 completedDays = newCompletedDates.size,
                                                 lastCompletedDate = if (!alreadyDone) todayDate else goal.lastCompletedDate
                                             )
                                         } else goal
                                     }
                                     focusGoals = updatedGoals
                                     scope.launch { storageManager.saveFocusGoals(updatedGoals) }
                                 }
                             },
                            onDeleteGoal = { goalId ->
                                val goalToDelete = focusGoals.find { it.id == goalId }
                                goalToDelete?.let {
                                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        cancelFocusGoalNotifications(context, it)
                                    }
                                }
                                val updated = focusGoals.filter { it.id != goalId }
                                focusGoals = updated
                                scope.launch { storageManager.saveFocusGoals(updated) }
                            },
                            onBack = { isFocusModeOpen = false }
                        )
                    } else if (settingsOpen) {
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
                        when (screen) {
                            NavScreen.HOME -> HomeScreen(
                                userName = userName,
                                tasks = displayTasks,
                                strings = strings,
                                bannerBg = bannerBg,
                                surface = surface,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                line = line,
                                onToggleTask = handleToggleTask,
                                onNavigateToSchedule = { currentScreen = NavScreen.SCHEDULE },
                                onOpenSidebar = { isSidebarOpen = true }
                            )
                            NavScreen.SCHEDULE -> ScheduleScreen(
                                tasks = displayTasks,
                                selectedDate = selectedDate,
                                strings = strings,
                                bg = bg,
                                surface = surface,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                line = line,
                                onDateSelected = { selectedDate = it },
                                onToggleTask = handleToggleTask,
                                onEditTask = { task ->
                                    editingTask = task
                                    showTaskDialog = true
                                },
                                onDeleteTask = { taskId ->
                                    cancelTaskNotification(context, taskId)
                                    val updated = tasks.filter { it.id != taskId }
                                    tasks = updated
                                    scope.launch { storageManager.saveTasks(updated) }
                                }
                            )
                            NavScreen.PROFILE -> ProfileScreen(
                                userName = userName,
                                tasks = displayTasks,
                                notes = notes,
                                strings = strings,
                                bannerBg = bannerBg,
                                surface = surface,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                line = line,
                                onOpenSettings = { isSettingsFrameOpen = true },
                                onOpenFocusMode = { isFocusModeOpen = true }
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
                tasks = displayTasks,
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

        // Task Add/Edit Dialog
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
                onDismiss = {
                    showTaskDialog = false
                    editingTask = null
                },
                onSave = { savedTask ->
                    if (editingTask != null) {
                        val updated = tasks.map { if (it.id == savedTask.id) savedTask else it }
                        tasks = updated
                        scope.launch { storageManager.saveTasks(updated) }
                        if (isNotificationEnabled) {
                            scheduleTaskNotification(context, savedTask, strings)
                        }
                    } else {
                        val updated = tasks + savedTask
                        tasks = updated
                        scope.launch { storageManager.saveTasks(updated) }
                        if (isNotificationEnabled) {
                            scheduleTaskNotification(context, savedTask, strings)
                        }
                    }
                    showTaskDialog = false
                    editingTask = null
                }
            )
        }


        // Sidebar Menu Drawer Sheet
        if (isSidebarOpen) {
            SidebarDrawer(
                userName = userName,
                strings = strings,
                bannerBg = bannerBg,
                surface = surface,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                line = line,
                onDismiss = { isSidebarOpen = false },
                onOpenSettings = { isSettingsFrameOpen = true },
                onOpenFocusMode = { isFocusModeOpen = true },
                onNavigateToSchedule = { currentScreen = NavScreen.SCHEDULE },
                onNavigateToNotes = { isNotesFrameOpen = true },
                onNavigateToProfile = { currentScreen = NavScreen.PROFILE }
            )
        }
    }
}
