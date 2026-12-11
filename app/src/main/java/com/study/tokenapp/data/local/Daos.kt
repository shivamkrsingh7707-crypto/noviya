package com.study.tokenapp.data.local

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
interface PrivateNoteDao {
    @Query("SELECT * FROM private_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PrivateNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: PrivateNoteEntity)

    @Delete
    suspend fun delete(note: PrivateNoteEntity)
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
