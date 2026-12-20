package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ScienceDatabase
import com.example.data.repository.ScienceRepository
import com.example.ui.ScienceStudyApp
import com.example.ui.viewmodel.ScienceViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ScienceStudyUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: ScienceDatabase
    private lateinit var viewModel: ScienceViewModel

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ScienceDatabase.createInMemory(context)
        val repository = ScienceRepository(database.flashcardDao(), database.studyNoteDao(), null)
        viewModel = ScienceViewModel(repository)

        composeTestRule.setContent {
            ScienceStudyApp(viewModel = viewModel)
        }
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithTag("dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `dashboard shows all three subjects and bottom navigation works`() {
        composeTestRule.onNodeWithTag("dashboard_list")
            .performScrollToNode(hasTestTag("subject_card_biology"))
        composeTestRule.onNodeWithTag("subject_card_biology").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dashboard_list")
            .performScrollToNode(hasTestTag("subject_card_chemistry"))
        composeTestRule.onNodeWithTag("subject_card_chemistry").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dashboard_list")
            .performScrollToNode(hasTestTag("subject_card_physics"))
        composeTestRule.onNodeWithTag("subject_card_physics").assertIsDisplayed()

        // Navigate across all 5 tabs
        composeTestRule.onNodeWithTag("nav_flashcards").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("show_answer_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_notes").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notes_search_input").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_favorites").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("favorites_screen_title").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Student Profile & Settings").assertIsDisplayed()
    }

    @Test
    fun `flashcard flip next previous shuffle add edit and delete flow`() {
        composeTestRule.onNodeWithTag("nav_flashcards").performClick()
        composeTestRule.waitForIdle()

        // Verify initial card counter & flip to reveal answer
        composeTestRule.onNodeWithTag("card_counter_text").assertTextContains("Card 1 of", substring = true)
        composeTestRule.onNodeWithTag("show_answer_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("flashcard_back_answer").assertIsDisplayed()

        // Next and Previous navigation
        composeTestRule.onNodeWithTag("next_card_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("card_counter_text").assertTextContains("Card 2 of", substring = true)

        composeTestRule.onNodeWithTag("prev_card_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("card_counter_text").assertTextContains("Card 1 of", substring = true)

        // Shuffle
        composeTestRule.onNodeWithTag("shuffle_cards_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reset_shuffle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reset_shuffle_button").performClick()
        composeTestRule.waitForIdle()

        // Add custom flashcard
        composeTestRule.onNodeWithTag("add_flashcard_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("flashcard_front_input").performTextInput("What is Avogadro's constant?")
        composeTestRule.onNodeWithTag("flashcard_back_input").performTextInput("6.022 × 10²³ particles/mol")
        composeTestRule.onNodeWithTag("flashcard_explanation_input").performTextInput("Number of entities in one mole.")
        composeTestRule.onNodeWithTag("flashcard_formula_input").performTextInput("N_A = 6.022 × 10²³ mol⁻¹")
        composeTestRule.onNodeWithTag("save_flashcard_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Search for our custom card so it's active
        composeTestRule.onNodeWithTag("flashcard_search_input").performTextInput("Avogadro")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("flashcard_front_prompt").assertTextContains("Avogadro", substring = true)

        // Edit the custom card
        composeTestRule.onNodeWithTag("edit_flashcard_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("flashcard_front_input").performTextClearance()
        composeTestRule.onNodeWithTag("flashcard_front_input").performTextInput("Define Avogadro constant N_A")
        composeTestRule.onNodeWithTag("save_flashcard_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("flashcard_front_prompt").assertTextContains("Define Avogadro constant N_A")

        // Delete the custom card
        composeTestRule.onNodeWithTag("delete_flashcard_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("No matching flashcards").assertIsDisplayed()
    }

    @Test
    fun `notes create autosave search favorite edit and delete flow`() {
        composeTestRule.onNodeWithTag("nav_notes").performClick()
        composeTestRule.waitForIdle()

        // Create a new note
        composeTestRule.onNodeWithTag("add_note_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("note_title_input").performTextInput("Thermodynamics First Law")
        composeTestRule.onNodeWithTag("note_definitions_input").performTextInput("Energy cannot be created or destroyed.")
        composeTestRule.onNodeWithTag("note_body_input").performTextInput("Internal energy change equals heat added minus work done by system.")
        composeTestRule.onNodeWithTag("note_formulas_input").performTextInput("ΔU = Q - W [Joules]")
        composeTestRule.onNodeWithTag("save_note_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("notes_search_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()

        // Search for created note
        composeTestRule.onNodeWithTag("notes_search_input").performTextInput("Thermodynamics")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Thermodynamics First Law").assertIsDisplayed()

        // Open Note Detail, favorite it, and edit it
        composeTestRule.onNodeWithText("Thermodynamics First Law").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("note_detail_title").assertTextContains("Thermodynamics First Law")

        composeTestRule.onNodeWithTag("note_detail_favorite").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("edit_note_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("note_title_input").performTextClearance()
        composeTestRule.onNodeWithTag("note_title_input").performTextInput("First Law of Thermodynamics")
        composeTestRule.onNodeWithTag("save_note_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("note_detail_title").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("note_detail_title").assertTextContains("First Law of Thermodynamics")

        // Delete the note
        composeTestRule.onNodeWithTag("delete_note_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("notes_search_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("No matching notes").assertIsDisplayed()
    }
}
