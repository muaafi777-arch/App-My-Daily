package com.zyudev.mydaily.model

import java.time.LocalDate
import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val folderName: String = "Umum",
    val dateCreated: LocalDate = LocalDate.now()
)
