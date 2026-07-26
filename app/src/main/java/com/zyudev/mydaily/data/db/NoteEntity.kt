package com.zyudev.mydaily.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zyudev.mydaily.model.Note
import java.time.LocalDate

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val dateCreated: LocalDate
) {
    fun toNote(): Note = Note(
        id = id,
        title = title,
        content = content,
        dateCreated = dateCreated
    )

    companion object {
        fun fromNote(note: Note): NoteEntity = NoteEntity(
            id = note.id,
            title = note.title,
            content = note.content,
            dateCreated = note.dateCreated
        )
    }
}
