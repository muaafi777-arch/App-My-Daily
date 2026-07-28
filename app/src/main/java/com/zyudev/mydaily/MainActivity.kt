package com.zyudev.mydaily

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zyudev.mydaily.data.cancelTaskNotification
import com.zyudev.mydaily.data.cancelFocusGoalNotifications
import com.zyudev.mydaily.data.scheduleFocusGoalNotifications
import com.zyudev.mydaily.data.scheduleTaskNotification
import com.zyudev.mydaily.model.FocusGoal
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.model.isTaskTimePassed
import com.zyudev.mydaily.ui.MainViewModel
import com.zyudev.mydaily.ui.components.FullMonthCalendarDialog
import com.zyudev.mydaily.ui.components.SidebarDrawer
import com.zyudev.mydaily.ui.components.TaskDialog
import com.zyudev.mydaily.ui.screens.*
import com.zyudev.mydaily.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@AndroidEntryPoint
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
fun MyDailyApp(viewModel: MainViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isAppReady by viewModel.isAppReady.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isNotificationEnabled by viewModel.isNotificationEnabled.collectAsState()
    val selectedSound by viewModel.selectedSound.collectAsState()
    val noteFolders by viewModel.noteFolders.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val focusGoals by viewModel.focusGoals.collectAsState()
    val displayTasks by viewModel.displayTasks.collectAsState()
    val strings by viewModel.appStrings.collectAsState()

    if (!isAppReady) {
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
            viewModel.setNotificationEnabled(false)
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

    // Dialog & Frame States
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    var showFullCalendar by remember { mutableStateOf(false) }
    var isSettingsFrameOpen by remember { mutableStateOf(false) }
    var isFocusModeOpen by remember { mutableStateOf(false) }
    var isSidebarOpen by remember { mutableStateOf(false) }
    var isNotesFrameOpen by remember { mutableStateOf(false) }
    var isNoteEditorOpen by remember { mutableStateOf(false) }
    var activeNoteForEditor by remember { mutableStateOf<Note?>(null) }

    // Handle System Back Button
    BackHandler(enabled = showFullCalendar) { showFullCalendar = false }
    BackHandler(enabled = isNoteEditorOpen) { isNoteEditorOpen = false }
    BackHandler(enabled = isNotesFrameOpen && !isNoteEditorOpen) { isNotesFrameOpen = false }
    BackHandler(enabled = showTaskDialog && !showFullCalendar) { showTaskDialog = false }
    BackHandler(enabled = isFocusModeOpen && !isNotesFrameOpen && !isNoteEditorOpen && !showTaskDialog && !showFullCalendar) { isFocusModeOpen = false }
    BackHandler(enabled = isSidebarOpen) { isSidebarOpen = false }
    BackHandler(enabled = isSettingsFrameOpen && !isSidebarOpen && !isFocusModeOpen && !isNotesFrameOpen && !isNoteEditorOpen && !showTaskDialog && !showFullCalendar) { isSettingsFrameOpen = false }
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
                    val goal = focusGoals.find { it.id == goalId }
                    if (goal != null) {
                        viewModel.toggleFocusGoalDate(goal, targetDate)
                    }
                }
            } else {
                targetTask?.let {
                    viewModel.upsertTask(it.copy(isCompleted = !it.isCompleted))
                }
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
                    NavigationBar(containerColor = surface, contentColor = textPrimary) {
                        NavigationBarItem(
                            selected = currentScreen == NavScreen.HOME,
                            onClick = { currentScreen = NavScreen.HOME },
                            label = { Text(strings.navHome) },
                            icon = { Icon(imageVector = if (currentScreen == NavScreen.HOME) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = strings.navHome) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = SoftBrown, selectedTextColor = SoftBrown, unselectedIconColor = textSecondary, unselectedTextColor = textSecondary, indicatorColor = SoftBrown.copy(alpha = 0.2f))
                        )
                        NavigationBarItem(
                            selected = currentScreen == NavScreen.SCHEDULE,
                            onClick = { currentScreen = NavScreen.SCHEDULE },
                            label = { Text(strings.navSchedule) },
                            icon = { Icon(imageVector = if (currentScreen == NavScreen.SCHEDULE) Icons.Filled.DateRange else Icons.Outlined.DateRange, contentDescription = strings.navSchedule) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = SoftBrown, selectedTextColor = SoftBrown, unselectedIconColor = textSecondary, unselectedTextColor = textSecondary, indicatorColor = SoftBrown.copy(alpha = 0.2f))
                        )
                        NavigationBarItem(
                            selected = currentScreen == NavScreen.PROFILE,
                            onClick = { currentScreen = NavScreen.PROFILE },
                            label = { Text(strings.navProfile) },
                            icon = { Icon(imageVector = if (currentScreen == NavScreen.PROFILE) Icons.Filled.Person else Icons.Outlined.Person, contentDescription = strings.navProfile) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = SoftBrown, selectedTextColor = SoftBrown, unselectedIconColor = textSecondary, unselectedTextColor = textSecondary, indicatorColor = SoftBrown.copy(alpha = 0.2f))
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
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                AnimatedContent(
                    targetState = Pair(Pair(isNoteEditorOpen, isNotesFrameOpen), Pair(Pair(isSettingsFrameOpen, isFocusModeOpen), currentScreen)),
                    transitionSpec = {
                        val targetNav = targetState.second.second
                        val initialNav = initialState.second.second
                        val isNavigatingRight = targetNav.index >= initialNav.index
                        if (isNavigatingRight) {
                            slideInHorizontally(animationSpec = tween(200), initialOffsetX = { fullWidth -> fullWidth }).togetherWith(slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { fullWidth -> -fullWidth }))
                        } else {
                            slideInHorizontally(animationSpec = tween(200), initialOffsetX = { fullWidth -> -fullWidth }).togetherWith(slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { fullWidth -> fullWidth }))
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
                            bg = bg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line,
                            onSaveNote = { viewModel.upsertNote(it); isNoteEditorOpen = false },
                            onDeleteNote = { viewModel.deleteNoteById(it); isNoteEditorOpen = false },
                            onBack = { isNoteEditorOpen = false }
                        )
                    } else if (notesFrameOpen) {
                        NotesScreen(
                            notes = notes,
                            folders = noteFolders,
                            strings = strings,
                            bg = bg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line,
                            onOpenEditor = { activeNoteForEditor = it; isNoteEditorOpen = true },
                            onAddFolder = { viewModel.addNoteFolder(it) },
                            onBack = { isNotesFrameOpen = false }
                        )
                    } else if (focusOpen) {
                        FocusModeScreen(
                            focusGoals = focusGoals,
                            strings = strings,
                            bg = bg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line,
                            onAddGoal = { title, time, days, startDate ->
                                val newGoal = FocusGoal(title = title, time = time, targetDays = days, startDate = startDate)
                                viewModel.upsertFocusGoal(newGoal)
                                if (isNotificationEnabled) {
                                    scope.launch(kotlinx.coroutines.Dispatchers.IO) { scheduleFocusGoalNotifications(context, newGoal, strings) }
                                }
                            },
                            onToggleGoalDone = { goalId ->
                                val todayDate = LocalDate.now()
                                val goal = focusGoals.find { it.id == goalId }
                                if (goal != null) {
                                    if (!goal.isCompletedForDate(todayDate) && !isTaskTimePassed(todayDate, goal.time)) {
                                        Toast.makeText(context, strings.taskTimeNotReachedToast, Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.toggleFocusGoalDate(goal, todayDate)
                                    }
                                }
                            },
                            onDeleteGoal = { goalId ->
                                focusGoals.find { it.id == goalId }?.let {
                                    scope.launch(kotlinx.coroutines.Dispatchers.IO) { cancelFocusGoalNotifications(context, it) }
                                }
                                viewModel.deleteFocusGoal(goalId)
                            },
                            onBack = { isFocusModeOpen = false }
                        )
                    } else if (settingsOpen) {
                        SettingsScreen(
                            userName = userName, onUserNameChange = { viewModel.setUserName(it) },
                            currentLanguage = currentLanguage, onSelectLanguage = { viewModel.setLanguage(it) },
                            isDarkMode = isDarkMode, onToggleDarkMode = { viewModel.setDarkMode(it) },
                            isNotificationEnabled = isNotificationEnabled, onToggleNotification = { viewModel.setNotificationEnabled(it) },
                            selectedSound = selectedSound, onSelectSound = { viewModel.setSelectedSound(it) },
                            strings = strings, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line,
                            onBack = { isSettingsFrameOpen = false }
                        )
                    } else {
                        when (screen) {
                            NavScreen.HOME -> HomeScreen(userName = userName, tasks = displayTasks, strings = strings, bannerBg = bannerBg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line, onToggleTask = handleToggleTask, onNavigateToSchedule = { currentScreen = NavScreen.SCHEDULE }, onOpenSidebar = { isSidebarOpen = true })
                            NavScreen.SCHEDULE -> ScheduleScreen(tasks = displayTasks, selectedDate = selectedDate, strings = strings, bg = bg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line, onDateSelected = { selectedDate = it }, onToggleTask = handleToggleTask, onEditTask = { editingTask = it; showTaskDialog = true }, onDeleteTask = { cancelTaskNotification(context, it); viewModel.deleteTaskById(it) })
                            NavScreen.PROFILE -> ProfileScreen(userName = userName, tasks = displayTasks, notes = notes, strings = strings, bannerBg = bannerBg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line, onOpenSettings = { isSettingsFrameOpen = true }, onOpenFocusMode = { isFocusModeOpen = true })
                        }
                    }
                }
            }
        }

        if (showFullCalendar) {
            FullMonthCalendarDialog(selectedDate = selectedDate, tasks = displayTasks, strings = strings, bg = bg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, onDateSelected = { selectedDate = it; currentWeekStart = it.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }, onDismiss = { showFullCalendar = false })
        }

        if (showTaskDialog) {
            TaskDialog(
                initialTask = editingTask, selectedDate = selectedDate, strings = strings, bg = bg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line,
                onDismiss = { showTaskDialog = false; editingTask = null },
                onSave = { savedTask ->
                    viewModel.upsertTask(savedTask)
                    if (isNotificationEnabled) scheduleTaskNotification(context, savedTask, strings)
                    showTaskDialog = false; editingTask = null
                }
            )
        }

        if (isSidebarOpen) {
            SidebarDrawer(userName = userName, strings = strings, bannerBg = bannerBg, surface = surface, textPrimary = textPrimary, textSecondary = textSecondary, line = line, onDismiss = { isSidebarOpen = false }, onOpenSettings = { isSettingsFrameOpen = true }, onOpenFocusMode = { isFocusModeOpen = true }, onNavigateToSchedule = { currentScreen = NavScreen.SCHEDULE }, onNavigateToNotes = { isNotesFrameOpen = true }, onNavigateToProfile = { currentScreen = NavScreen.PROFILE })
        }
    }
}
