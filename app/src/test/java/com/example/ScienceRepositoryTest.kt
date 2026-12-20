package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FlashcardEntity
import com.example.data.local.ScienceDatabase
import com.example.data.local.StudyNoteEntity
import com.example.data.model.DiagramType
import com.example.data.model.GradeLevel
import com.example.data.model.Subject
import com.example.data.repository.ScienceRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScienceRepositoryTest {

    private lateinit var database: ScienceDatabase
    private lateinit var repository: ScienceRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ScienceDatabase.createInMemory(context)
        repository = ScienceRepository(database.flashcardDao(), database.studyNoteDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `ensureSeeded populates all three subjects with flashcards and notes`() = runTest {
        repository.ensureSeeded()

        val cards = repository.allFlashcards.first()
        val notes = repository.allNotes.first()

        assertTrue(cards.any { it.subjectEnum == Subject.BIOLOGY })
        assertTrue(cards.any { it.subjectEnum == Subject.CHEMISTRY })
        assertTrue(cards.any { it.subjectEnum == Subject.PHYSICS })

        assertTrue(notes.any { it.subjectEnum == Subject.BIOLOGY })
        assertTrue(notes.any { it.subjectEnum == Subject.CHEMISTRY })
        assertTrue(notes.any { it.subjectEnum == Subject.PHYSICS })
    }

    @Test
    fun `add edit favorite master and delete flashcard persists in Room`() = runTest {
        val newCard = FlashcardEntity(
            subject = Subject.PHYSICS.name,
            gradeLevel = GradeLevel.HIGH_SCHOOL.name,
            unit = "Work & Energy",
            topic = "Impulse Momentum",
            frontPrompt = "What is the Impulse-Momentum Theorem?",
            backAnswer = "Impulse equals change in momentum: J = FΔt = Δp",
            explanation = "Applying a net force over a time interval changes an object's momentum.",
            formulaAndUnits = "J = F·Δt = m·Δv [N·s = kg·m/s]",
        )
        val savedId = repository.saveFlashcard(newCard)
        assertTrue(savedId > 0L)

        val fetched = repository.getFlashcardById(savedId)
        assertNotNull(fetched)
        assertTrue(fetched!!.isCustom)
        assertEquals("What is the Impulse-Momentum Theorem?", fetched.frontPrompt)

        // Edit flashcard
        repository.saveFlashcard(fetched.copy(backAnswer = "J = F_net * Δt = m(v_f - v_i)"))
        val updated = repository.getFlashcardById(savedId)!!
        assertEquals("J = F_net * Δt = m(v_f - v_i)", updated.backAnswer)

        // Favorite & Master
        repository.setFlashcardFavorite(savedId, true)
        repository.setFlashcardMastered(updated, true)
        val favored = repository.getFlashcardById(savedId)!!
        assertTrue(favored.isFavorite)
        assertTrue(favored.isMastered)
        assertEquals(1, favored.reviewCount)

        // Delete
        repository.deleteFlashcardById(savedId)
        assertNull(repository.getFlashcardById(savedId))
    }

    @Test
    fun `add edit favorite and delete study note persists in Room`() = runTest {
        val note = StudyNoteEntity(
            subject = Subject.CHEMISTRY.name,
            gradeLevel = GradeLevel.AP_HONORS.name,
            unit = "Acids and Bases",
            topic = "Titration Curves",
            title = "Strong Acid-Base Titration Summary",
            definitions = "Equivalence point: moles of H+ equal moles of OH-.",
            contentBody = "pH rises sharply near the equivalence point at pH 7.00.",
            examples = "25 mL of 0.1 M HCl neutralized by 25 mL of 0.1 M NaOH.",
            formulas = "M₁V₁ = M₂V₂",
            diagramType = DiagramType.PH_SCALE.name,
        )
        val noteId = repository.saveNote(note)
        assertTrue(noteId > 0L)

        val loaded = repository.getNoteById(noteId)
        assertNotNull(loaded)
        assertEquals("Strong Acid-Base Titration Summary", loaded!!.title)

        // Edit & Favorite
        repository.saveNote(loaded.copy(title = "Updated Titration Guide"))
        repository.setNoteFavorite(noteId, true)

        val favorites = repository.favoriteNotes.first()
        assertEquals(1, favorites.size)
        assertEquals("Updated Titration Guide", favorites.first().title)
        assertFalse(favorites.first().formulas.isBlank())

        // Delete
        repository.deleteNoteById(noteId)
        assertNull(repository.getNoteById(noteId))
    }
}
