package com.study.tokenapp.data.local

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
        PrivateNoteEntity::class,
        SyllabusChapterEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun trackedAppDao(): TrackedAppDao
    abstract fun privateNoteDao(): PrivateNoteDao
    abstract fun syllabusDao(): SyllabusDao

    companion object {
        @Volatile
        private var INSTANCE: StudyDatabase? = null

        fun getInstance(context: Context): StudyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "study_token_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
