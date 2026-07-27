package com.zyudev.mydaily.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.zyudev.mydaily.data.db.AppDatabase
import com.zyudev.mydaily.data.db.NoteEntity
import com.zyudev.mydaily.data.db.TaskEntity
import com.zyudev.mydaily.model.AppSound
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class StorageManager(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getDatabase(appContext)
    private val taskDao = database.taskDao()
    private val noteDao = database.noteDao()

    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            appContext,
            "encrypted_daily_schedule_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        // Fallback for devices without Hardware Keystore support
        appContext.getSharedPreferences("daily_schedule_prefs", Context.MODE_PRIVATE)
    }

    init {
        migrateLegacyDataIfNecessary()
    }

    private fun migrateLegacyDataIfNecessary() {
        val legacyTasksJson = prefs.getString("saved_tasks", null)
        if (!legacyTasksJson.isNullOrEmpty()) {
            try {
                val jsonArray = JSONArray(legacyTasksJson)
                val legacyTasks = mutableListOf<TaskEntity>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    legacyTasks.add(
                        TaskEntity(
                            id = obj.getString("id"),
                            date = LocalDate.parse(obj.getString("date")),
                            time = obj.getString("time"),
                            title = obj.getString("title"),
                            isCompleted = obj.getBoolean("isCompleted")
                        )
                    )
                }
                if (legacyTasks.isNotEmpty()) {
                    taskDao.insertTasks(legacyTasks)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            prefs.edit().remove("saved_tasks").apply()
        }

        val legacyNotesJson = prefs.getString("saved_notes", null)
        if (!legacyNotesJson.isNullOrEmpty()) {
            try {
                val jsonArray = JSONArray(legacyNotesJson)
                val legacyNotes = mutableListOf<NoteEntity>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    legacyNotes.add(
                        NoteEntity(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            content = obj.getString("content"),
                            dateCreated = LocalDate.parse(obj.getString("dateCreated"))
                        )
                    )
                }
                if (legacyNotes.isNotEmpty()) {
                    noteDao.insertNotes(legacyNotes)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            prefs.edit().remove("saved_notes").apply()
        }
    }

    fun saveTasks(tasks: List<Task>) {
        taskDao.deleteAllTasks()
        if (tasks.isNotEmpty()) {
            taskDao.insertTasks(tasks.map { TaskEntity.fromTask(it) })
        }
    }

    fun loadTasks(): List<Task> {
        return taskDao.getAllTasks().map { it.toTask() }
    }

    fun saveNotes(notes: List<Note>) {
        noteDao.deleteAllNotes()
        if (notes.isNotEmpty()) {
            noteDao.insertNotes(notes.map { NoteEntity.fromNote(it) })
        }
    }

    fun loadNotes(): List<Note> {
        return noteDao.getAllNotes().map { it.toNote() }
    }

    fun saveDarkMode(enabled: Boolean) = prefs.edit().putBoolean("is_dark_mode", enabled).apply()
    fun loadDarkMode(): Boolean = prefs.getBoolean("is_dark_mode", false)

    fun saveNotificationEnabled(enabled: Boolean) = prefs.edit().putBoolean("is_notif_enabled", enabled).apply()
    fun loadNotificationEnabled(): Boolean = prefs.getBoolean("is_notif_enabled", true)

    fun saveSelectedSound(soundId: String) = prefs.edit().putString("selected_sound_id", soundId).apply()
    fun loadSelectedSound(): AppSound = AppSound.fromId(prefs.getString("selected_sound_id", AppSound.DEFAULT.id))

    fun saveLanguage(langCode: String) = prefs.edit().putString("app_language", langCode).apply()
    fun loadLanguage(): String = prefs.getString("app_language", "id") ?: "id"

    fun saveUserName(name: String) = prefs.edit().putString("user_name", name).apply()
    fun loadUserName(): String = prefs.getString("user_name", "User") ?: "User"

    fun saveFocusGoals(goals: List<com.zyudev.mydaily.model.FocusGoal>) {
        try {
            val jsonArray = JSONArray()
            goals.forEach { goal ->
                val obj = JSONObject().apply {
                    put("id", goal.id)
                    put("title", goal.title)
                    put("time", goal.time)
                    put("targetDays", goal.targetDays)
                    put("completedDays", goal.completedDays)
                    put("startDate", goal.startDate.toString())
                    put("lastCompletedDate", goal.lastCompletedDate?.toString() ?: "")
                    val completedDatesArr = JSONArray()
                    goal.completedDates.forEach { completedDatesArr.put(it.toString() as Any) }
                    put("completedDates", completedDatesArr)
                }
                jsonArray.put(obj as Any)
            }
            prefs.edit().putString("saved_focus_goals", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadFocusGoals(): List<com.zyudev.mydaily.model.FocusGoal> {
        val jsonStr = prefs.getString("saved_focus_goals", null) ?: return emptyList()
        val list = mutableListOf<com.zyudev.mydaily.model.FocusGoal>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val lastDateStr = obj.optString("lastCompletedDate", "")
                val completedDatesArr = obj.optJSONArray("completedDates")
                val completedDatesList = mutableListOf<LocalDate>()
                if (completedDatesArr != null) {
                    for (j in 0 until completedDatesArr.length()) {
                        try {
                            completedDatesList.add(LocalDate.parse(completedDatesArr.getString(j)))
                        } catch (e: Exception) {}
                    }
                }

                list.add(
                    com.zyudev.mydaily.model.FocusGoal(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        time = obj.getString("time"),
                        targetDays = obj.getInt("targetDays"),
                        completedDays = obj.getInt("completedDays"),
                        startDate = LocalDate.parse(obj.getString("startDate")),
                        lastCompletedDate = if (lastDateStr.isNotEmpty()) LocalDate.parse(lastDateStr) else null,
                        completedDates = completedDatesList
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}

