package com.noviya.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackedAppDao {
    @Query("SELECT * FROM tracked_study_apps ORDER BY appName ASC")
    fun observeAll(): Flow<List<TrackedStudyAppEntity>>

    @Query("SELECT * FROM tracked_study_apps")
    suspend fun getAllOnce(): List<TrackedStudyAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(app: TrackedStudyAppEntity)

    @Delete
    suspend fun delete(app: TrackedStudyAppEntity)
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSessionEntity)
}

@Dao
interface NoteFolderDao {
    @Query("SELECT * FROM note_folders ORDER BY subjectName ASC")
    fun observeAll(): Flow<List<NoteFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: NoteFolderEntity)

    @Delete
    suspend fun delete(folder: NoteFolderEntity)
}

@Dao
interface PrivateNoteDao {
    @Query("SELECT * FROM private_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PrivateNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: PrivateNoteEntity)

    @Update
    suspend fun update(note: PrivateNoteEntity)

    @Delete
    suspend fun delete(note: PrivateNoteEntity)
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exam: ExamEntity)

    @Delete
    suspend fun delete(exam: ExamEntity)
}

@Dao
interface SyllabusDao {
    @Query("SELECT * FROM syllabus_chapters ORDER BY subject ASC, createdAt ASC")
    fun observeAll(): Flow<List<SyllabusChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: SyllabusChapterEntity)

    @Update
    suspend fun update(chapter: SyllabusChapterEntity)

    @Delete
    suspend fun delete(chapter: SyllabusChapterEntity)
}
