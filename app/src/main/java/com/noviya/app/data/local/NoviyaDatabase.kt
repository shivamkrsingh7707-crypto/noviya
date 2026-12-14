package com.noviya.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromStatus(status: ChapterStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): ChapterStatus =
        ChapterStatus.entries.firstOrNull { it.name == value } ?: ChapterStatus.NOT_STARTED
}

@Database(
    entities = [
        TrackedStudyAppEntity::class,
        FocusSessionEntity::class,
        NoteFolderEntity::class,
        PrivateNoteEntity::class,
        ExamEntity::class,
        SyllabusChapterEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NoviyaDatabase : RoomDatabase() {
    abstract fun trackedAppDao(): TrackedAppDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun noteFolderDao(): NoteFolderDao
    abstract fun privateNoteDao(): PrivateNoteDao
    abstract fun examDao(): ExamDao
    abstract fun syllabusDao(): SyllabusDao

    companion object {
        @Volatile
        private var INSTANCE: NoviyaDatabase? = null

        fun getInstance(context: Context): NoviyaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoviyaDatabase::class.java,
                    "noviya_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
