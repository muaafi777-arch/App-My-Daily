package com.zyudev.mydaily.data

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
import com.zyudev.mydaily.model.Note
import java.io.File
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DocumentStorageSync(private val context: Context) {

    private fun getPrimaryNotesDir(): File {
        val externalFiles = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            ?: context.getExternalFilesDir(null)
            ?: File(context.filesDir, "Documents")
        val targetDir = File(externalFiles, "MyDaily/Catatan")
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
        return targetDir
    }

    fun cleanUpLegacyPublicDir() {
        try {
            val publicDocs = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val legacyPublicMyDaily = File(publicDocs, "MyDaily")
            if (legacyPublicMyDaily.exists()) {
                legacyPublicMyDaily.deleteRecursively()
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(legacyPublicMyDaily.absolutePath),
                    null,
                    null
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getCandidateNotesDirs(): List<File> {
        val list = mutableListOf<File>()
        val primary = getPrimaryNotesDir()
        list.add(primary)
        return list.distinct()
    }

    private fun sanitizeFileName(name: String): String {
        val sanitized = name.replace(UNSAFE_CHARS_REGEX, "_").trim()
        return if (sanitized.isEmpty()) "Tanpa_Judul" else sanitized
    }

    suspend fun syncNotesToDocuments(notes: List<Note>, folders: List<String>) {
        withContext(Dispatchers.IO) {
            try {
            val primaryDir = getPrimaryNotesDir()
            val validFolderNames = (folders + notes.map { it.folderName }).distinct()

            validFolderNames.forEach { folderName ->
                val safeFolderName = sanitizeFileName(folderName)
                val folderDir = File(primaryDir, safeFolderName)
                if (!folderDir.exists()) {
                    folderDir.mkdirs()
                }
            }

            val createdOrUpdatedFiles = mutableListOf<String>()

            notes.forEach { note ->
                val safeFolderName = sanitizeFileName(note.folderName)
                val folderDir = File(primaryDir, safeFolderName)
                if (!folderDir.exists()) {
                    folderDir.mkdirs()
                }

                val safeTitle = sanitizeFileName(note.title)
                val noteFile = File(folderDir, "$safeTitle.txt")

                val dateStr = note.dateCreated.format(NOTE_DATE_FORMATTER)
                val fileContent = buildString {
                    appendLine("========================================")
                    appendLine("JUDUL  : ${note.title}")
                    appendLine("FOLDER : ${note.folderName}")
                    appendLine("TANGGAL: $dateStr")
                    appendLine("========================================")
                    appendLine()
                    appendLine(note.content)
                }

                noteFile.writeText(fileContent, Charsets.UTF_8)
                createdOrUpdatedFiles.add(noteFile.absolutePath)
            }

            // 3. Hapus file .txt fisik yang sudah dihapus dari daftar catatan aplikasi
            getCandidateNotesDirs().forEach { baseDir ->
                val folderDirs = baseDir.listFiles { file -> file.isDirectory } ?: emptyArray()
                folderDirs.forEach { folderDir ->
                    val txtFiles = folderDir.listFiles { file -> file.isFile && file.name.endsWith(".txt") } ?: emptyArray()
                    txtFiles.forEach { file ->
                        val isStillValidNote = notes.any { note ->
                            val safeFolder = sanitizeFileName(note.folderName)
                            val safeTitle = sanitizeFileName(note.title)
                            folderDir.name.equals(safeFolder, ignoreCase = true) && file.nameWithoutExtension.equals(safeTitle, ignoreCase = true)
                        }
                        if (!isStillValidNote) {
                            file.delete()
                            MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("text/plain"), null)
                        }
                    }
                }
            }

            if (createdOrUpdatedFiles.isNotEmpty()) {
                MediaScannerConnection.scanFile(
                    context,
                    createdOrUpdatedFiles.toTypedArray(),
                    arrayOf("text/plain"),
                    null
                )
            }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteNoteFileFromDocuments(note: Note) {
        try {
            getCandidateNotesDirs().forEach { baseDir ->
                val safeFolderName = sanitizeFileName(note.folderName)
                val safeTitle = sanitizeFileName(note.title)
                val file = File(File(baseDir, safeFolderName), "$safeTitle.txt")
                if (file.exists()) {
                    file.delete()
                    MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("text/plain"), null)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun readNotesFromDocuments(): List<Note> {
        val notesList = mutableListOf<Note>()
        try {
            getCandidateNotesDirs().forEach { baseDir ->
                val folderDirs = baseDir.listFiles { file -> file.isDirectory } ?: emptyArray()

                folderDirs.forEach { folderDir ->
                    val folderName = folderDir.name
                    val txtFiles = folderDir.listFiles { file -> file.isFile && file.name.endsWith(".txt") } ?: emptyArray()

                    txtFiles.forEach { file ->
                        try {
                            val fileText = file.readText(Charsets.UTF_8)
                            val lines = fileText.lines()

                            var parsedTitle = file.nameWithoutExtension
                            var parsedFolder = folderName
                            var parsedContent = fileText

                            if (lines.size >= 4 && lines[0].startsWith("===") && lines[3].startsWith("===")) {
                                val headerTitleLine = lines.find { it.startsWith("JUDUL  :") }
                                val headerFolderLine = lines.find { it.startsWith("FOLDER :") }

                                if (headerTitleLine != null) {
                                    parsedTitle = headerTitleLine.removePrefix("JUDUL  :").trim()
                                }
                                if (headerFolderLine != null) {
                                    parsedFolder = headerFolderLine.removePrefix("FOLDER :").trim()
                                }

                                val secondHeaderIndex = lines.indexOfFirst { it.startsWith("===") && lines.indexOf(it) > 0 }
                                if (secondHeaderIndex != -1 && lines.size > secondHeaderIndex + 1) {
                                    parsedContent = lines.drop(secondHeaderIndex + 1).joinToString("\n").trim()
                                }
                            }

                            val isDuplicate = notesList.any { it.title.equals(parsedTitle, ignoreCase = true) && it.folderName.equals(parsedFolder, ignoreCase = true) }
                            if (!isDuplicate) {
                                notesList.add(
                                    Note(
                                        id = java.util.UUID.randomUUID().toString(),
                                        title = parsedTitle.ifEmpty { file.nameWithoutExtension },
                                        content = parsedContent,
                                        folderName = parsedFolder.ifEmpty { folderName },
                                        dateCreated = java.time.LocalDate.now()
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return notesList
    }

    fun readFoldersFromDocuments(): List<String> {
        val foldersList = mutableListOf<String>()
        try {
            getCandidateNotesDirs().forEach { baseDir ->
                val folderDirs = baseDir.listFiles { file -> file.isDirectory } ?: emptyArray()
                folderDirs.forEach { foldersList.add(it.name) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return if (foldersList.isEmpty()) listOf("Umum", "Pekerjaan", "Pribadi") else foldersList.distinct()
    }

    companion object {
        private val UNSAFE_CHARS_REGEX = Regex("[\\\\/:*?\"<>|]")
        private val NOTE_DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID"))
    }
}
