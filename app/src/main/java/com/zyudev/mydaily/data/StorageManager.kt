package com.zyudev.mydaily.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.zyudev.mydaily.model.AppSound
import com.zyudev.mydaily.model.Note
import com.zyudev.mydaily.model.Task
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class StorageManager(context: Context) {
    private val appContext = context.applicationContext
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

    fun saveTasks(tasks: List<Task>) {
        val jsonArray = JSONArray()
        tasks.forEach { task ->
            val obj = JSONObject().apply {
                put("id", task.id)
                put("date", task.date.toString())
                put("time", task.time)
                put("title", task.title)
                put("isCompleted", task.isCompleted)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("saved_tasks", jsonArray.toString()).apply()
    }

    fun loadTasks(): List<Task> {
        val jsonString = prefs.getString("saved_tasks", null) ?: return emptyList()
        val list = mutableListOf<Task>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val task = Task(
                    id = obj.getString("id"),
                    date = LocalDate.parse(obj.getString("date")),
                    time = obj.getString("time"),
                    title = obj.getString("title"),
                    isCompleted = obj.getBoolean("isCompleted")
                )
                list.add(task)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveNotes(notes: List<Note>) {
        val jsonArray = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("dateCreated", note.dateCreated.toString())
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("saved_notes", jsonArray.toString()).apply()
    }

    fun loadNotes(): List<Note> {
        val jsonString = prefs.getString("saved_notes", null) ?: return emptyList()
        val list = mutableListOf<Note>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val note = Note(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    content = obj.getString("content"),
                    dateCreated = LocalDate.parse(obj.getString("dateCreated"))
                )
                list.add(note)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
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
    fun loadUserName(): String = prefs.getString("user_name", "") ?: ""
}
