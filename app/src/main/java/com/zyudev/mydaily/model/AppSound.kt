package com.zyudev.mydaily.model

enum class AppSound(val id: String, val rawFileName: String?) {
    DEFAULT("default", null),
    BELL("bell", "sound_bell"),
    CHIME("chime", "sound_chime"),
    ALARM("alarm", "sound_alarm"),
    CATMEOW1("catmeow1","meow_1");

    companion object {
        fun fromId(id: String?): AppSound {
            return entries.firstOrNull { it.id == id } ?: DEFAULT
        }
    }
}
