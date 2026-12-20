package com.example.data.repository

import com.example.data.local.FlashcardDao
import com.example.data.local.FlashcardEntity
import com.example.data.local.StudyNoteDao
import com.example.data.local.StudyNoteEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.ThemeMode
import com.example.data.seed.ScienceSeedData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ScienceRepository(
    private val flashcardDao: FlashcardDao,
    private val studyNoteDao: StudyNoteDao,
    private val preferencesRepository: UserPreferencesRepository? = null,
) {
    private val seedMutex = Mutex()
    private var seeded = false

    val allFlashcards: Flow<List<FlashcardEntity>> = flashcardDao.observeAllFlashcards()
    val favoriteFlashcards: Flow<List<FlashcardEntity>> = flashcardDao.observeFavoriteFlashcards()
    val allNotes: Flow<List<StudyNoteEntity>> = studyNoteDao.observeAllNotes()
    val favoriteNotes: Flow<List<StudyNoteEntity>> = studyNoteDao.observeFavoriteNotes()
    val userPreferences: Flow<UserPreferences>? = preferencesRepository?.preferencesFlow

    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            if (flashcardDao.getCount() == 0) {
                flashcardDao.insertAll(ScienceSeedData.defaultFlashcards())
            }
            if (studyNoteDao.getCount() == 0) {
                studyNoteDao.insertAll(ScienceSeedData.defaultNotes())
            }
            seeded = true
        }
    }

    suspend fun restoreMissingSamples(): Pair<Int, Int> {
        return seedMutex.withLock {
            val existingPrompts = flashcardDao.getDefaultPrompts().toSet()
            val missingCards = ScienceSeedData.defaultFlashcards()
                .filter { it.frontPrompt !in existingPrompts }
            if (missingCards.isNotEmpty()) {
                flashcardDao.insertAll(missingCards)
            }

            val existingTitles = studyNoteDao.getDefaultTitles().toSet()
            val missingNotes = ScienceSeedData.defaultNotes()
                .filter { it.title !in existingTitles }
            if (missingNotes.isNotEmpty()) {
                studyNoteDao.insertAll(missingNotes)
            }
            missingCards.size to missingNotes.size
        }
    }

    suspend fun getFlashcardById(id: Long): FlashcardEntity? = flashcardDao.getFlashcardById(id)

    suspend fun saveFlashcard(card: FlashcardEntity): Long {
        val now = System.currentTimeMillis()
        return if (card.id == 0L) {
            flashcardDao.insertFlashcard(
                card.copy(createdAt = now, updatedAt = now, isCustom = true)
            )
        } else {
            val updated = card.copy(updatedAt = now)
            flashcardDao.updateFlashcard(updated)
            updated.id
        }
    }

    suspend fun deleteFlashcard(card: FlashcardEntity) {
        flashcardDao.deleteFlashcard(card)
    }

    suspend fun deleteFlashcardById(id: Long) {
        flashcardDao.deleteById(id)
    }

    suspend fun setFlashcardFavorite(id: Long, isFavorite: Boolean) {
        flashcardDao.updateFavorite(id, isFavorite, System.currentTimeMillis())
    }

    suspend fun setFlashcardMastered(card: FlashcardEntity, mastered: Boolean) {
        val nextReviews = if (mastered) card.reviewCount + 1 else card.reviewCount
        flashcardDao.updateMastery(card.id, mastered, nextReviews, System.currentTimeMillis())
        if (mastered) {
            preferencesRepository?.recordCardStudied()
        }
    }

    suspend fun recordCardStudied() {
        preferencesRepository?.recordCardStudied()
    }

    fun observeNoteById(id: Long): Flow<StudyNoteEntity?> = studyNoteDao.observeNoteById(id)

    suspend fun getNoteById(id: Long): StudyNoteEntity? = studyNoteDao.getNoteById(id)

    suspend fun saveNote(note: StudyNoteEntity): Long {
        val now = System.currentTimeMillis()
        return if (note.id == 0L) {
            studyNoteDao.insertNote(
                note.copy(createdAt = now, updatedAt = now, isCustom = true)
            )
        } else {
            val updated = note.copy(updatedAt = now)
            studyNoteDao.updateNote(updated)
            updated.id
        }
    }

    suspend fun deleteNote(note: StudyNoteEntity) {
        studyNoteDao.deleteNote(note)
    }

    suspend fun deleteNoteById(id: Long) {
        studyNoteDao.deleteById(id)
    }

    suspend fun setNoteFavorite(id: Long, isFavorite: Boolean) {
        studyNoteDao.updateFavorite(id, isFavorite, System.currentTimeMillis())
    }

    suspend fun updateStudentName(name: String) {
        preferencesRepository?.updateStudentName(name)
    }

    suspend fun updatePreferredGrade(gradeKey: String) {
        preferencesRepository?.updatePreferredGrade(gradeKey)
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        preferencesRepository?.updateThemeMode(themeMode)
    }

    suspend fun updateDailyGoal(goal: Int) {
        preferencesRepository?.updateDailyGoal(goal)
    }
}
