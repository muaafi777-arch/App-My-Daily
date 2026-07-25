package com.zyudev.mydaily.model

import java.time.LocalDate
import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val time: String,
    val title: String,
    val isCompleted: Boolean = false
)
