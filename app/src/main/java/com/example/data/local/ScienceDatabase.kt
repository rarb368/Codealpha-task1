package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FlashcardEntity::class, StudyNoteEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ScienceDatabase : RoomDatabase() {
    abstract fun flashcardDao(): FlashcardDao
    abstract fun studyNoteDao(): StudyNoteDao

    companion object {
        @Volatile
        private var INSTANCE: ScienceDatabase? = null

        fun getInstance(context: Context): ScienceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ScienceDatabase::class.java,
                    "science_flashcards_notes.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun createInMemory(context: Context): ScienceDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                ScienceDatabase::class.java,
            )
                .allowMainThreadQueries()
                .build()
        }
    }
}
