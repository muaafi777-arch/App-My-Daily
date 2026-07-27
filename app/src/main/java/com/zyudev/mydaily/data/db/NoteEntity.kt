package com.zyudev.mydaily.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zyudev.mydaily.model.Note
import java.time.LocalDate

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    @ColumnInfo(defaultValue = "Umum") val folderName: String = "Umum",
    val dateCreated: LocalDate
) {
    fun toNote(): Note = Note(
        id = id,
        title = title,
        content = content,
        folderName = folderName,
        dateCreated = dateCreated
    )

    companion object {
        fun fromNote(note: Note): NoteEntity = NoteEntity(
            id = note.id,
            title = note.title,
            content = note.content,
            folderName = note.folderName,
            dateCreated = note.dateCreated
        )
    }
}
