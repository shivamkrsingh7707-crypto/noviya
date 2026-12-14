package com.noviya.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracked_study_apps")
data class TrackedStudyAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val lastRecordedSeconds: Long = 0L,
    val totalEarnedSeconds: Long = 0L,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val durationMinutes: Long,
    val tokensEarned: Long,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "note_folders")
data class NoteFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subjectName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "private_notes")
data class PrivateNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val folderId: Long = 0L,
    val subjectName: String = "General",
    val title: String,
    val content: String,
    val imagePath: String? = null,
    val isMindmap: Boolean = false,
    val mindmapJson: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val title: String,
    val examDateText: String,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ChapterStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED
}

@Entity(tableName = "syllabus_chapters")
data class SyllabusChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val chapterTitle: String,
    val status: ChapterStatus = ChapterStatus.NOT_STARTED,
    val createdAt: Long = System.currentTimeMillis()
)
