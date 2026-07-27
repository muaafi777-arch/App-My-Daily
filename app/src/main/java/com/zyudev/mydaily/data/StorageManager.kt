package com.zyudev.mydaily.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.zyudev.mydaily.data.db.AppDatabase
import com.zyudev.mydaily.data.db.NoteEntity
import com.zyudev.mydaily.data.db.TaskEntity
import com.zyudev.mydaily.model.AppSound
import com.zyudev.mydaily.model.FocusGoal
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import org.json.JSONArray
import org.json.JSONObject

import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StorageManager(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getDatabase(appContext)
    private val taskDao = database.taskDao()
    private val noteDao = database.noteDao()
    private val prefs: SharedPreferences = appContext.getSharedPreferences("daily_schedule_prefs_standard", Context.MODE_PRIVATE)

    private fun migrateFromEncryptedPrefsIfNecessary() {
        if (!prefs.getBoolean("migrated_from_encrypted", false)) {
            try {
                val masterKey = MasterKey.Builder(appContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                val oldPrefs = EncryptedSharedPreferences.create(
                    appContext,
                    "encrypted_daily_schedule_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
                
                if (oldPrefs.all.isNotEmpty()) {
                    val editor = prefs.edit()
                    for ((key, value) in oldPrefs.all) {
                        when (value) {
                            is String -> editor.putString(key, value)
                            is Boolean -> editor.putBoolean(key, value)
                            is Int -> editor.putInt(key, value)
                            is Float -> editor.putFloat(key, value)
                            is Long -> editor.putLong(key, value)
                        }
                    }
                    editor.putBoolean("migrated_from_encrypted", true)
                    editor.apply()
                    oldPrefs.edit().clear().apply()
                } else {
                    prefs.edit().putBoolean("migrated_from_encrypted", true).apply()
                }
            } catch (e: Exception) {
                // If it fails, possibly Keystore is locked or no data exists.
                // Mark as migrated to prevent repeating heavy Keystore operations.
                prefs.edit().putBoolean("migrated_from_encrypted", true).apply()
            }
        }
    }

    suspend fun initialize() {
        withContext(Dispatchers.IO) {
            migrateFromEncryptedPrefsIfNecessary()
        }
    }

    suspend fun saveTasks(tasks: List<Task>) {
        withContext(Dispatchers.IO) {
            taskDao.deleteAllTasks()
            if (tasks.isNotEmpty()) {
                taskDao.insertTasks(tasks.map { TaskEntity.fromTask(it) })
            }
        }
    }

    suspend fun loadTasks(): List<Task> {
        return withContext(Dispatchers.IO) {
            try {
                taskDao.getAllTasks().map { it.toTask() }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    suspend fun saveNotes(notes: List<Note>) {
        withContext(Dispatchers.IO) {
            try {
                noteDao.deleteAllNotes()
                if (notes.isNotEmpty()) {
                    noteDao.insertNotes(notes.map { NoteEntity.fromNote(it) })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun loadNotes(): List<Note> {
        return withContext(Dispatchers.IO) {
            try {
                noteDao.getAllNotes().map { it.toNote() }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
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

    suspend fun saveFocusGoals(goals: List<FocusGoal>) {
        withContext(Dispatchers.IO) {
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
                        goal.completedDates.forEach { completedDatesArr.put(it.toString()) }
                        put("completedDates", completedDatesArr)
                    }
                    jsonArray.put(obj)
                }
                prefs.edit().putString("saved_focus_goals", jsonArray.toString()).apply()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun loadFocusGoals(): List<FocusGoal> {
        return withContext(Dispatchers.IO) {
            val jsonStr = prefs.getString("saved_focus_goals", null) ?: return@withContext emptyList()
            val list = mutableListOf<FocusGoal>()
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
                            } catch (_: Exception) {}
                        }
                    }

                    list.add(
                        FocusGoal(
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
            list
        }
    }

    suspend fun saveNoteFolders(folders: List<String>) {
        withContext(Dispatchers.IO) {
            val jsonArray = JSONArray()
            folders.forEach { jsonArray.put(it) }
            prefs.edit().putString("saved_note_folders", jsonArray.toString()).apply()
        }
    }

    suspend fun loadNoteFolders(): List<String> {
        return withContext(Dispatchers.IO) {
            val list = mutableListOf<String>()
            val jsonStr = prefs.getString("saved_note_folders", null)
            if (!jsonStr.isNullOrEmpty()) {
                try {
                    val jsonArray = JSONArray(jsonStr)
                    for (i in 0 until jsonArray.length()) {
                    list.add(jsonArray.getString(i))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        val defaultFolders = listOf("Umum", "Pekerjaan", "Pribadi")
        defaultFolders.forEach { if (!list.contains(it)) list.add(it) }
        list.distinct()
        }
    }
}

