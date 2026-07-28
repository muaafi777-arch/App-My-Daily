package com.zyudev.mydaily.data.db

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let {
            try {
                LocalDate.parse(it)
            } catch (_: Exception) {
                null
            }
        }
    }

    @TypeConverter
    fun fromLocalDateList(value: List<LocalDate>?): String? {
        return value?.joinToString(",") { it.toString() }
    }

    @TypeConverter
    fun toLocalDateList(value: String?): List<LocalDate>? {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(",").mapNotNull {
            try {
                LocalDate.parse(it)
            } catch (_: Exception) {
                null
            }
        }
    }
}
