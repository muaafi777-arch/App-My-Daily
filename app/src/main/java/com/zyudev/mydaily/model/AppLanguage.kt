package com.zyudev.mydaily.model

enum class AppLanguage(val code: String, val displayName: String) {
    INDONESIAN("id", "Bahasa Indonesia"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return values().firstOrNull { it.code == code } ?: INDONESIAN
        }
    }
}
