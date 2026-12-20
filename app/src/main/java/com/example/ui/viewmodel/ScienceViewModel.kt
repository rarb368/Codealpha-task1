package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.FlashcardEntity
import com.example.data.local.ScienceDatabase
import com.example.data.local.StudyNoteEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.DiagramType
import com.example.data.model.GradeLevel
import com.example.data.model.Subject
import com.example.data.model.ThemeMode
import com.example.data.repository.ScienceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class NoteSaveStatus {
    IDLE,
    SAVING,
    SAVED,
    ERROR,
}

data class NoteEditorState(
    val noteId: Long = 0L,
    val subject: Subject = Subject.BIOLOGY,
    val gradeLevel: GradeLevel = GradeLevel.HIGH_SCHOOL,
    val unit: String = "",
    val topic: String = "",
    val title: String = "",
    val definitions: String = "",
    val contentBody: String = "",
    val examples: String = "",
    val formulas: String = "",
    val diagramType: DiagramType = DiagramType.NONE,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val saveStatus: NoteSaveStatus = NoteSaveStatus.IDLE,
    val hasUnsavedChanges: Boolean = false,
    val validationError: String? = null,
)

data class FlashcardFilterState(
    val subject: Subject? = null,
    val gradeLevel: GradeLevel? = null,
    val unit: String? = null,
    val searchQuery: String = "",
    val favoritesOnly: Boolean = false,
    val isShuffled: Boolean = false,
    val shuffledOrderIds: List<Long> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerVisible: Boolean = false,
)

data class NoteFilterState(
    val subject: Subject? = null,
    val gradeLevel: GradeLevel? = null,
    val unit: String? = null,
    val searchQuery: String = "",
)

data class SubjectStats(
    val subject: Subject,
    val totalFlashcards: Int,
    val masteredFlashcards: Int,
    val totalNotes: Int,
    val units: List<String>,
)

data class ScienceUiState(
    val isLoading: Boolean = true,
    val allFlashcards: List<FlashcardEntity> = emptyList(),
    val allNotes: List<StudyNoteEntity> = emptyList(),
    val filteredFlashcards: List<FlashcardEntity> = emptyList(),
    val filteredNotes: List<StudyNoteEntity> = emptyList(),
    val favoriteFlashcards: List<FlashcardEntity> = emptyList(),
    val favoriteNotes: List<StudyNoteEntity> = emptyList(),
    val flashcardFilter: FlashcardFilterState = FlashcardFilterState(),
    val noteFilter: NoteFilterState = NoteFilterState(),
    val dashboardGradeFilter: GradeLevel? = null,
    val subjectStats: Map<Subject, SubjectStats> = emptyMap(),
    val preferences: UserPreferences = UserPreferences(),
    val snackbarMessage: String? = null,
    val errorMessage: String? = null,
)

class ScienceViewModel(
    private val repository: ScienceRepository,
) : ViewModel() {

    private val _flashcardFilter = MutableStateFlow(FlashcardFilterState())
    private val _noteFilter = MutableStateFlow(NoteFilterState())
    private val _dashboardGradeFilter = MutableStateFlow<GradeLevel?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val _noteEditorState = MutableStateFlow(NoteEditorState())
    val noteEditorState: StateFlow<NoteEditorState> = _noteEditorState.asStateFlow()

    private val noteSaveMutex = Mutex()
    private var autoSaveJob: Job? = null

    private val preferencesFlow: StateFlow<UserPreferences> =
        (repository.userPreferences ?: MutableStateFlow(UserPreferences()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    private val filterBundleFlow = combine(
        _flashcardFilter,
        _noteFilter,
        _dashboardGradeFilter,
        _isLoading,
        _snackbarMessage,
    ) { fcFilter, noteFilter, dashGrade, loading, snackbar ->
        FilterBundle(fcFilter, noteFilter, dashGrade, loading, snackbar)
    }

    val uiState: StateFlow<ScienceUiState> = combine(
        repository.allFlashcards,
        repository.allNotes,
        preferencesFlow,
        filterBundleFlow,
        _errorMessage,
    ) { flashcards, notes, prefs, bundle, error ->
        val filteredCards = applyFlashcardFilters(flashcards, bundle.flashcardFilter)
        val clampedIndex = if (filteredCards.isEmpty()) 0 else {
            bundle.flashcardFilter.currentIndex.coerceIn(0, filteredCards.lastIndex)
        }
        val effectiveFilter = if (clampedIndex != bundle.flashcardFilter.currentIndex) {
            bundle.flashcardFilter.copy(currentIndex = clampedIndex)
        } else {
            bundle.flashcardFilter
        }

        val filteredNotes = applyNoteFilters(notes, bundle.noteFilter)
        val stats = buildSubjectStats(flashcards, notes, bundle.dashboardGradeFilter)

        ScienceUiState(
            isLoading = bundle.isLoading,
            allFlashcards = flashcards,
            allNotes = notes,
            filteredFlashcards = filteredCards,
            filteredNotes = filteredNotes,
            favoriteFlashcards = flashcards.filter { it.isFavorite },
            favoriteNotes = notes.filter { it.isFavorite },
            flashcardFilter = effectiveFilter,
            noteFilter = bundle.noteFilter,
            dashboardGradeFilter = bundle.dashboardGradeFilter,
            subjectStats = stats,
            preferences = prefs,
            snackbarMessage = bundle.snackbarMessage,
            errorMessage = error,
        )
    }.catch { throwable ->
        emit(
            ScienceUiState(
                isLoading = false,
                errorMessage = throwable.localizedMessage ?: "Unable to load study materials.",
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScienceUiState(),
    )

    init {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to initialize local science library: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun applyFlashcardFilters(
        cards: List<FlashcardEntity>,
        filter: FlashcardFilterState,
    ): List<FlashcardEntity> {
        val query = filter.searchQuery.trim().lowercase()
        val matched = cards.filter { card ->
            (filter.subject == null || card.subjectEnum == filter.subject) &&
                (filter.gradeLevel == null || card.gradeLevelEnum == filter.gradeLevel) &&
                (filter.unit == null || card.unit.equals(filter.unit, ignoreCase = true)) &&
                (!filter.favoritesOnly || card.isFavorite) &&
                (query.isEmpty() ||
                    card.frontPrompt.lowercase().contains(query) ||
                    card.backAnswer.lowercase().contains(query) ||
                    card.topic.lowercase().contains(query) ||
                    card.unit.lowercase().contains(query) ||
                    card.formulaAndUnits.lowercase().contains(query))
        }
        return if (filter.isShuffled && filter.shuffledOrderIds.isNotEmpty()) {
            val rank = filter.shuffledOrderIds.withIndex().associate { it.value to it.index }
            matched.sortedBy { rank[it.id] ?: Int.MAX_VALUE }
        } else {
            matched
        }
    }

    private fun applyNoteFilters(
        notes: List<StudyNoteEntity>,
        filter: NoteFilterState,
    ): List<StudyNoteEntity> {
        val query = filter.searchQuery.trim().lowercase()
        return notes.filter { note ->
            (filter.subject == null || note.subjectEnum == filter.subject) &&
                (filter.gradeLevel == null || note.gradeLevelEnum == filter.gradeLevel) &&
                (filter.unit == null || note.unit.equals(filter.unit, ignoreCase = true)) &&
                (query.isEmpty() ||
                    note.title.lowercase().contains(query) ||
                    note.topic.lowercase().contains(query) ||
                    note.unit.lowercase().contains(query) ||
                    note.definitions.lowercase().contains(query) ||
                    note.contentBody.lowercase().contains(query) ||
                    note.examples.lowercase().contains(query) ||
                    note.formulas.lowercase().contains(query))
        }
    }

    private fun buildSubjectStats(
        cards: List<FlashcardEntity>,
        notes: List<StudyNoteEntity>,
        gradeFilter: GradeLevel?,
    ): Map<Subject, SubjectStats> {
        return Subject.entries.associateWith { subject ->
            val subCards = cards.filter {
                it.subjectEnum == subject && (gradeFilter == null || it.gradeLevelEnum == gradeFilter)
            }
            val subNotes = notes.filter {
                it.subjectEnum == subject && (gradeFilter == null || it.gradeLevelEnum == gradeFilter)
            }
            val units = (subCards.map { it.unit } + subNotes.map { it.unit } + subject.suggestedUnits)
                .distinct()
            SubjectStats(
                subject = subject,
                totalFlashcards = subCards.size,
                masteredFlashcards = subCards.count { it.isMastered },
                totalNotes = subNotes.size,
                units = units,
            )
        }
    }

    // ==================== DASHBOARD ACTIONS ====================

    fun setDashboardGradeFilter(grade: GradeLevel?) {
        _dashboardGradeFilter.value = grade
    }

    fun openSubjectFlashcards(subject: Subject, unit: String? = null) {
        _flashcardFilter.update {
            it.copy(
                subject = subject,
                unit = unit,
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
    }

    fun openSubjectNotes(subject: Subject, unit: String? = null) {
        _noteFilter.update {
            it.copy(
                subject = subject,
                unit = unit,
            )
        }
    }

    // ==================== FLASHCARD DECK ACTIONS ====================

    fun selectFlashcardSubject(subject: Subject?) {
        _flashcardFilter.update {
            it.copy(
                subject = subject,
                unit = null,
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
    }

    fun selectFlashcardGrade(grade: GradeLevel?) {
        _flashcardFilter.update {
            it.copy(
                gradeLevel = grade,
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
    }

    fun selectFlashcardUnit(unit: String?) {
        _flashcardFilter.update {
            it.copy(
                unit = unit,
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
    }

    fun updateFlashcardSearch(query: String) {
        _flashcardFilter.update {
            it.copy(
                searchQuery = query,
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
    }

    fun toggleFlashcardsFavoritesOnly() {
        _flashcardFilter.update {
            it.copy(
                favoritesOnly = !it.favoritesOnly,
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
    }

    fun toggleAnswerVisible() {
        val currentState = uiState.value
        val nextVisible = !_flashcardFilter.value.isAnswerVisible
        _flashcardFilter.update { it.copy(isAnswerVisible = nextVisible) }
        if (nextVisible && currentState.filteredFlashcards.isNotEmpty()) {
            viewModelScope.launch {
                runCatching { repository.recordCardStudied() }
            }
        }
    }

    fun nextCard() {
        val total = uiState.value.filteredFlashcards.size
        if (total <= 1) return
        _flashcardFilter.update {
            val next = (it.currentIndex + 1) % total
            it.copy(currentIndex = next, isAnswerVisible = false)
        }
    }

    fun previousCard() {
        val total = uiState.value.filteredFlashcards.size
        if (total <= 1) return
        _flashcardFilter.update {
            val prev = if (it.currentIndex - 1 < 0) total - 1 else it.currentIndex - 1
            it.copy(currentIndex = prev, isAnswerVisible = false)
        }
    }

    fun jumpToCard(index: Int) {
        val total = uiState.value.filteredFlashcards.size
        if (total == 0) return
        _flashcardFilter.update {
            it.copy(currentIndex = index.coerceIn(0, total - 1), isAnswerVisible = false)
        }
    }

    fun jumpToFlashcardById(cardId: Long) {
        _flashcardFilter.update {
            it.copy(
                subject = null,
                gradeLevel = null,
                unit = null,
                searchQuery = "",
                favoritesOnly = false,
                isShuffled = false,
                isAnswerVisible = false,
            )
        }
        val idx = uiState.value.allFlashcards.indexOfFirst { it.id == cardId }
        if (idx >= 0) {
            _flashcardFilter.update { it.copy(currentIndex = idx) }
        }
    }

    fun shuffleDeck() {
        val allIds = uiState.value.allFlashcards.map { it.id }.shuffled()
        _flashcardFilter.update {
            it.copy(
                isShuffled = true,
                shuffledOrderIds = allIds,
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
        showSnackbar("Flashcards shuffled")
    }

    fun resetDeckOrder() {
        _flashcardFilter.update {
            it.copy(
                isShuffled = false,
                shuffledOrderIds = emptyList(),
                currentIndex = 0,
                isAnswerVisible = false,
            )
        }
        showSnackbar("Original card order restored")
    }

    fun saveFlashcard(
        existingCard: FlashcardEntity?,
        subject: Subject,
        gradeLevel: GradeLevel,
        unit: String,
        topic: String,
        frontPrompt: String,
        backAnswer: String,
        explanation: String,
        formulaAndUnits: String,
        isFavorite: Boolean,
        onComplete: () -> Unit = {},
    ) {
        val cleanFront = frontPrompt.trim()
        val cleanBack = backAnswer.trim()
        if (cleanFront.isEmpty() || cleanBack.isEmpty()) {
            _errorMessage.value = "Question/Concept and Answer are required."
            return
        }

        viewModelScope.launch {
            try {
                val entity = (existingCard ?: FlashcardEntity(
                    subject = subject.name,
                    gradeLevel = gradeLevel.name,
                    unit = unit.trim().ifEmpty { subject.suggestedUnits.first() },
                    topic = topic.trim().ifEmpty { "General Concept" },
                    frontPrompt = cleanFront,
                    backAnswer = cleanBack,
                    explanation = explanation.trim(),
                    formulaAndUnits = formulaAndUnits.trim(),
                    isFavorite = isFavorite,
                    isCustom = true,
                )).copy(
                    subject = subject.name,
                    gradeLevel = gradeLevel.name,
                    unit = unit.trim().ifEmpty { subject.suggestedUnits.first() },
                    topic = topic.trim().ifEmpty { "General Concept" },
                    frontPrompt = cleanFront,
                    backAnswer = cleanBack,
                    explanation = explanation.trim().ifEmpty { "Review the core concept and formula." },
                    formulaAndUnits = formulaAndUnits.trim(),
                    isFavorite = isFavorite,
                )
                val savedId = repository.saveFlashcard(entity)
                if (existingCard == null && _flashcardFilter.value.isShuffled) {
                    _flashcardFilter.update {
                        it.copy(shuffledOrderIds = listOf(savedId) + it.shuffledOrderIds)
                    }
                }
                showSnackbar(if (existingCard == null) "Custom flashcard saved" else "Flashcard updated")
                onComplete()
            } catch (e: Exception) {
                _errorMessage.value = "Could not save flashcard: ${e.localizedMessage}"
            }
        }
    }

    fun deleteFlashcard(card: FlashcardEntity) {
        viewModelScope.launch {
            try {
                repository.deleteFlashcard(card)
                _flashcardFilter.update { it.copy(isAnswerVisible = false) }
                showSnackbar("Flashcard deleted")
            } catch (e: Exception) {
                _errorMessage.value = "Could not delete flashcard: ${e.localizedMessage}"
            }
        }
    }

    fun toggleFlashcardFavorite(card: FlashcardEntity) {
        viewModelScope.launch {
            try {
                val next = !card.isFavorite
                repository.setFlashcardFavorite(card.id, next)
            } catch (e: Exception) {
                _errorMessage.value = "Could not update favorite: ${e.localizedMessage}"
            }
        }
    }

    fun toggleFlashcardMastered(card: FlashcardEntity) {
        viewModelScope.launch {
            try {
                repository.setFlashcardMastered(card, !card.isMastered)
            } catch (e: Exception) {
                _errorMessage.value = "Could not update progress: ${e.localizedMessage}"
            }
        }
    }

    // ==================== STUDY NOTES & AUTO-SAVE ====================

    fun selectNoteSubject(subject: Subject?) {
        _noteFilter.update { it.copy(subject = subject, unit = null) }
    }

    fun selectNoteGrade(grade: GradeLevel?) {
        _noteFilter.update { it.copy(gradeLevel = grade) }
    }

    fun selectNoteUnit(unit: String?) {
        _noteFilter.update { it.copy(unit = unit) }
    }

    fun updateNoteSearch(query: String) {
        _noteFilter.update { it.copy(searchQuery = query) }
    }

    fun toggleNoteFavorite(note: StudyNoteEntity) {
        viewModelScope.launch {
            try {
                repository.setNoteFavorite(note.id, !note.isFavorite)
            } catch (e: Exception) {
                _errorMessage.value = "Could not update favorite note: ${e.localizedMessage}"
            }
        }
    }

    fun deleteNote(note: StudyNoteEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                autoSaveJob?.cancel()
                repository.deleteNote(note)
                showSnackbar("Study note deleted")
                onDeleted()
            } catch (e: Exception) {
                _errorMessage.value = "Could not delete note: ${e.localizedMessage}"
            }
        }
    }

    fun startNewNoteEditor(defaultSubject: Subject = _noteFilter.value.subject ?: Subject.BIOLOGY) {
        autoSaveJob?.cancel()
        val preferredGrade = GradeLevel.entries.firstOrNull {
            it.name == preferencesFlow.value.preferredGradeKey
        } ?: GradeLevel.HIGH_SCHOOL
        _noteEditorState.value = NoteEditorState(
            noteId = 0L,
            subject = defaultSubject,
            gradeLevel = preferredGrade,
            unit = defaultSubject.suggestedUnits.first(),
            topic = "",
            title = "",
            definitions = "",
            contentBody = "",
            examples = "",
            formulas = "",
            diagramType = DiagramType.NONE,
            isFavorite = false,
            isCustom = true,
            createdAt = System.currentTimeMillis(),
            saveStatus = NoteSaveStatus.IDLE,
            hasUnsavedChanges = false,
            validationError = null,
        )
    }

    fun loadNoteForEditing(noteId: Long) {
        autoSaveJob?.cancel()
        viewModelScope.launch {
            val note = repository.getNoteById(noteId)
            if (note != null) {
                _noteEditorState.value = NoteEditorState(
                    noteId = note.id,
                    subject = note.subjectEnum,
                    gradeLevel = note.gradeLevelEnum,
                    unit = note.unit,
                    topic = note.topic,
                    title = note.title,
                    definitions = note.definitions,
                    contentBody = note.contentBody,
                    examples = note.examples,
                    formulas = note.formulas,
                    diagramType = note.diagramTypeEnum,
                    isFavorite = note.isFavorite,
                    isCustom = note.isCustom,
                    createdAt = note.createdAt,
                    saveStatus = NoteSaveStatus.SAVED,
                    hasUnsavedChanges = false,
                    validationError = null,
                )
            } else {
                _errorMessage.value = "Note not found."
            }
        }
    }

    fun updateNoteEditor(transform: (NoteEditorState) -> NoteEditorState) {
        _noteEditorState.update { current ->
            transform(current).copy(
                hasUnsavedChanges = true,
                saveStatus = NoteSaveStatus.SAVING,
                validationError = null,
            )
        }
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(650L)
            performNoteSave(explicit = false)
        }
    }

    fun saveNoteExplicitly(onSuccess: (Long) -> Unit = {}) {
        autoSaveJob?.cancel()
        viewModelScope.launch {
            val savedId = performNoteSave(explicit = true)
            if (savedId != null) {
                showSnackbar("Note saved")
                onSuccess(savedId)
            }
        }
    }

    fun flushAutoSaveOnExit() {
        autoSaveJob?.cancel()
        val state = _noteEditorState.value
        if (!state.hasUnsavedChanges) return
        val hasContent = state.title.isNotBlank() ||
            state.contentBody.isNotBlank() ||
            state.definitions.isNotBlank() ||
            state.formulas.isNotBlank()
        if (hasContent) {
            viewModelScope.launch {
                performNoteSave(explicit = false)
            }
        }
    }

    private suspend fun performNoteSave(explicit: Boolean): Long? {
        return noteSaveMutex.withLock {
            val state = _noteEditorState.value
            val hasAnyText = state.title.isNotBlank() ||
                state.contentBody.isNotBlank() ||
                state.definitions.isNotBlank() ||
                state.examples.isNotBlank() ||
                state.formulas.isNotBlank()

            if (!hasAnyText) {
                if (explicit) {
                    _noteEditorState.update {
                        it.copy(
                            saveStatus = NoteSaveStatus.ERROR,
                            validationError = "Please enter a title or study content before saving.",
                        )
                    }
                } else {
                    _noteEditorState.update { it.copy(saveStatus = NoteSaveStatus.IDLE) }
                }
                return@withLock null
            }

            if (explicit && state.title.isBlank()) {
                _noteEditorState.update {
                    it.copy(
                        saveStatus = NoteSaveStatus.ERROR,
                        validationError = "Note title is required.",
                    )
                }
                return@withLock null
            }

            val resolvedTitle = state.title.trim().ifEmpty {
                state.topic.trim().ifEmpty { "Untitled ${state.subject.displayName} Note" }
            }
            val resolvedUnit = state.unit.trim().ifEmpty { state.subject.suggestedUnits.first() }
            val resolvedTopic = state.topic.trim().ifEmpty { resolvedUnit }

            try {
                val entity = StudyNoteEntity(
                    id = state.noteId,
                    subject = state.subject.name,
                    gradeLevel = state.gradeLevel.name,
                    unit = resolvedUnit,
                    topic = resolvedTopic,
                    title = resolvedTitle,
                    definitions = state.definitions.trim(),
                    contentBody = state.contentBody.trim(),
                    examples = state.examples.trim(),
                    formulas = state.formulas.trim(),
                    diagramType = state.diagramType.name,
                    isFavorite = state.isFavorite,
                    isCustom = state.isCustom,
                    createdAt = state.createdAt,
                )
                val savedId = repository.saveNote(entity)
                _noteEditorState.update {
                    it.copy(
                        noteId = savedId,
                        saveStatus = NoteSaveStatus.SAVED,
                        hasUnsavedChanges = false,
                        validationError = null,
                    )
                }
                savedId
            } catch (e: Exception) {
                _noteEditorState.update {
                    it.copy(
                        saveStatus = NoteSaveStatus.ERROR,
                        validationError = "Auto-save failed: ${e.localizedMessage}",
                    )
                }
                null
            }
        }
    }

    // ==================== PROFILE & PREFERENCES ====================

    fun updateStudentName(name: String) {
        viewModelScope.launch {
            try {
                repository.updateStudentName(name)
                showSnackbar("Profile name updated")
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save name: ${e.localizedMessage}"
            }
        }
    }

    fun updatePreferredGrade(gradeKey: String) {
        viewModelScope.launch {
            try {
                repository.updatePreferredGrade(gradeKey)
                val gradeLabel = if (gradeKey == "ALL") "All Levels" else GradeLevel.fromKey(gradeKey).shortLabel
                _dashboardGradeFilter.value = if (gradeKey == "ALL") null else GradeLevel.fromKey(gradeKey)
                showSnackbar("Preferred level set to $gradeLabel")
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update grade level: ${e.localizedMessage}"
            }
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            try {
                repository.updateThemeMode(mode)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update theme: ${e.localizedMessage}"
            }
        }
    }

    fun updateDailyGoal(goal: Int) {
        viewModelScope.launch {
            try {
                repository.updateDailyGoal(goal)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update study goal: ${e.localizedMessage}"
            }
        }
    }

    fun restoreSampleContent() {
        viewModelScope.launch {
            try {
                val (addedCards, addedNotes) = repository.restoreMissingSamples()
                showSnackbar(
                    if (addedCards == 0 && addedNotes == 0) {
                        "All sample flashcards and notes are already present."
                    } else {
                        "Restored $addedCards flashcards and $addedNotes notes."
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Could not restore sample content: ${e.localizedMessage}"
            }
        }
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private data class FilterBundle(
        val flashcardFilter: FlashcardFilterState,
        val noteFilter: NoteFilterState,
        val dashboardGradeFilter: GradeLevel?,
        val isLoading: Boolean,
        val snackbarMessage: String?,
    )

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = ScienceDatabase.getInstance(application)
                    val prefs = UserPreferencesRepository(application)
                    val repo = ScienceRepository(db.flashcardDao(), db.studyNoteDao(), prefs)
                    return ScienceViewModel(repo) as T
                }
            }
    }
}
