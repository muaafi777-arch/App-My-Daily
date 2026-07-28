package com.zyudev.mydaily.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyudev.mydaily.data.StorageManager
import com.zyudev.mydaily.data.getAppStrings
import com.zyudev.mydaily.model.AppLanguage
import com.zyudev.mydaily.model.AppSound
import com.zyudev.mydaily.model.FocusGoal
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val storageManager: StorageManager
) : ViewModel() {

    // --- Application State ---
    private val _isAppReady = MutableStateFlow(false)
    val isAppReady: StateFlow<Boolean> = _isAppReady.asStateFlow()

    private val _userName = MutableStateFlow("User")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow(AppLanguage.INDONESIAN)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _isNotificationEnabled = MutableStateFlow(true)
    val isNotificationEnabled: StateFlow<Boolean> = _isNotificationEnabled.asStateFlow()

    private val _selectedSound = MutableStateFlow(AppSound.DEFAULT)
    val selectedSound: StateFlow<AppSound> = _selectedSound.asStateFlow()

    private val _noteFolders = MutableStateFlow<List<String>>(emptyList())
    val noteFolders: StateFlow<List<String>> = _noteFolders.asStateFlow()

    // --- Data Flows ---
    val tasks: StateFlow<List<Task>> = storageManager.getTasksFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<Note>> = storageManager.getNotesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val focusGoals: StateFlow<List<FocusGoal>> = storageManager.getFocusGoalsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Derived Data ---
    val displayTasks: StateFlow<List<Task>> = combine(tasks, focusGoals) { taskList, goalList ->
        val focusTasksList = mutableListOf<Task>()
        goalList.forEach { goal ->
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
        taskList + focusTasksList
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appStrings = currentLanguage.map { getAppStrings(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), getAppStrings(AppLanguage.INDONESIAN))

    init {
        viewModelScope.launch {
            storageManager.initialize()
            _userName.value = storageManager.loadUserName()
            _isDarkMode.value = storageManager.loadDarkMode()
            _currentLanguage.value = AppLanguage.fromCode(storageManager.loadLanguage())
            _isNotificationEnabled.value = storageManager.loadNotificationEnabled()
            _selectedSound.value = storageManager.loadSelectedSound()
            _noteFolders.value = storageManager.loadNoteFolders()
            _isAppReady.value = true
        }
    }

    // --- Actions ---

    fun setUserName(name: String) {
        _userName.value = name
        storageManager.saveUserName(name)
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        storageManager.saveDarkMode(enabled)
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        storageManager.saveLanguage(language.code)
    }

    fun setNotificationEnabled(enabled: Boolean) {
        _isNotificationEnabled.value = enabled
        storageManager.saveNotificationEnabled(enabled)
    }

    fun setSelectedSound(sound: AppSound) {
        _selectedSound.value = sound
        storageManager.saveSelectedSound(sound.id)
    }

    fun upsertTask(task: Task) {
        viewModelScope.launch {
            storageManager.upsertTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            storageManager.deleteTask(task)
        }
    }

    fun deleteTaskById(id: String) {
        viewModelScope.launch {
            storageManager.deleteTaskById(id)
        }
    }

    fun upsertNote(note: Note) {
        viewModelScope.launch {
            storageManager.upsertNote(note)
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            storageManager.deleteNote(note)
        }
    }

    fun deleteNoteById(id: String) {
        viewModelScope.launch {
            storageManager.deleteNoteById(id)
        }
    }

    fun addNoteFolder(folder: String) {
        viewModelScope.launch {
            val updated = _noteFolders.value + folder
            _noteFolders.value = updated.distinct()
            storageManager.saveNoteFolders(updated.distinct())
        }
    }

    fun upsertFocusGoal(goal: FocusGoal) {
        viewModelScope.launch {
            storageManager.upsertFocusGoal(goal)
        }
    }

    fun deleteFocusGoal(goalId: String) {
        viewModelScope.launch {
            storageManager.deleteFocusGoal(goalId)
        }
    }

    fun toggleFocusGoalDate(goal: FocusGoal, date: LocalDate) {
        viewModelScope.launch {
            val alreadyDone = goal.isCompletedForDate(date)
            val newCompletedDates = if (alreadyDone) {
                goal.completedDates.filter { it != date }
            } else {
                goal.completedDates + date
            }
            val updatedGoal = goal.copy(
                completedDates = newCompletedDates,
                completedDays = newCompletedDates.size,
                lastCompletedDate = if (!alreadyDone) date else goal.lastCompletedDate
            )
            storageManager.upsertFocusGoal(updatedGoal)
        }
    }
}
