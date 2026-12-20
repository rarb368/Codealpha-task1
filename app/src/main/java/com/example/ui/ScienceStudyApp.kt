package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.Subject
import com.example.data.model.ThemeMode
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.NoteDetailScreen
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SubjectSpaceScreen
import com.example.ui.theme.ScienceStudyTheme
import com.example.ui.viewmodel.ScienceViewModel

object Routes {
    const val HOME = "home"
    const val FLASHCARDS = "flashcards"
    const val NOTES = "notes"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val SUBJECT_SPACE = "subject_space/{subject}"
    const val NOTE_DETAIL = "note_detail/{noteId}"
    const val NOTE_EDITOR = "note_editor"

    fun subjectSpace(subject: Subject) = "subject_space/${subject.name}"
    fun noteDetail(noteId: Long) = "note_detail/$noteId"
}

private enum class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    FLASHCARDS(Routes.FLASHCARDS, "Flashcards", Icons.Filled.Style, Icons.Outlined.Style),
    NOTES(Routes.NOTES, "Notes", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    FAVORITES(Routes.FAVORITES, "Favorites", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    PROFILE(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
}

@Composable
fun ScienceStudyApp(
    viewModel: ScienceViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val noteEditorState by viewModel.noteEditorState.collectAsStateWithLifecycle()

    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (uiState.preferences.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    ScienceStudyTheme(darkTheme = useDarkTheme) {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        var openFlashcardEditorTrigger by remember { mutableStateOf(false) }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination
        val isTopLevelRoute = TopLevelTab.entries.any { tab ->
            currentDestination?.hierarchy?.any { it.route == tab.route } == true
        }

        LaunchedEffect(uiState.snackbarMessage) {
            val msg = uiState.snackbarMessage
            if (msg != null) {
                snackbarHostState.showSnackbar(msg)
                viewModel.clearSnackbar()
            }
        }

        val navigateToTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = 76.dp),
                    )
                },
                bottomBar = {
                    if (!useRail && isTopLevelRoute) {
                        NavigationBar {
                            TopLevelTab.entries.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail && isTopLevelRoute) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets(0.dp)),
                        ) {
                            TopLevelTab.entries.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.route}"),
                                )
                            }
                        }
                    }

                    if (uiState.isLoading && uiState.allFlashcards.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable(Routes.HOME) {
                                DashboardScreen(
                                    uiState = uiState,
                                    onSelectGradeFilter = viewModel::setDashboardGradeFilter,
                                    onOpenSubjectSpace = { subject ->
                                        navController.navigate(Routes.subjectSpace(subject))
                                    },
                                    onStudySubjectFlashcards = { subject ->
                                        viewModel.openSubjectFlashcards(subject)
                                        navigateToTab(Routes.FLASHCARDS)
                                    },
                                    onOpenSubjectNotes = { subject ->
                                        viewModel.openSubjectNotes(subject)
                                        navigateToTab(Routes.NOTES)
                                    },
                                    onQuickAddFlashcard = {
                                        openFlashcardEditorTrigger = true
                                        navigateToTab(Routes.FLASHCARDS)
                                    },
                                    onQuickAddNote = {
                                        viewModel.startNewNoteEditor()
                                        navController.navigate(Routes.NOTE_EDITOR)
                                    },
                                )
                            }

                            composable(Routes.FLASHCARDS) {
                                FlashcardsScreen(
                                    uiState = uiState,
                                    openEditorTrigger = openFlashcardEditorTrigger,
                                    onConsumeEditorTrigger = { openFlashcardEditorTrigger = false },
                                    onSelectSubject = viewModel::selectFlashcardSubject,
                                    onSelectGrade = viewModel::selectFlashcardGrade,
                                    onSelectUnit = viewModel::selectFlashcardUnit,
                                    onSearchChange = viewModel::updateFlashcardSearch,
                                    onToggleFavoritesOnly = viewModel::toggleFlashcardsFavoritesOnly,
                                    onToggleAnswer = viewModel::toggleAnswerVisible,
                                    onNextCard = viewModel::nextCard,
                                    onPreviousCard = viewModel::previousCard,
                                    onJumpToCard = viewModel::jumpToCard,
                                    onShuffleDeck = viewModel::shuffleDeck,
                                    onResetOrder = viewModel::resetDeckOrder,
                                    onToggleFavorite = viewModel::toggleFlashcardFavorite,
                                    onToggleMastered = viewModel::toggleFlashcardMastered,
                                    onSaveFlashcard = { existing, subject, grade, unit, topic, front, back, exp, formula, fav ->
                                        viewModel.saveFlashcard(
                                            existingCard = existing,
                                            subject = subject,
                                            gradeLevel = grade,
                                            unit = unit,
                                            topic = topic,
                                            frontPrompt = front,
                                            backAnswer = back,
                                            explanation = exp,
                                            formulaAndUnits = formula,
                                            isFavorite = fav,
                                        )
                                    },
                                    onDeleteFlashcard = viewModel::deleteFlashcard,
                                )
                            }

                            composable(Routes.NOTES) {
                                NotesScreen(
                                    uiState = uiState,
                                    onSelectSubject = viewModel::selectNoteSubject,
                                    onSelectGrade = viewModel::selectNoteGrade,
                                    onSelectUnit = viewModel::selectNoteUnit,
                                    onSearchChange = viewModel::updateNoteSearch,
                                    onOpenNote = { noteId ->
                                        navController.navigate(Routes.noteDetail(noteId))
                                    },
                                    onCreateNote = {
                                        viewModel.startNewNoteEditor()
                                        navController.navigate(Routes.NOTE_EDITOR)
                                    },
                                    onToggleFavorite = viewModel::toggleNoteFavorite,
                                )
                            }

                            composable(Routes.FAVORITES) {
                                FavoritesScreen(
                                    uiState = uiState,
                                    onStudyFlashcard = { card ->
                                        viewModel.jumpToFlashcardById(card.id)
                                        navigateToTab(Routes.FLASHCARDS)
                                    },
                                    onOpenNote = { noteId ->
                                        navController.navigate(Routes.noteDetail(noteId))
                                    },
                                    onToggleFlashcardFavorite = viewModel::toggleFlashcardFavorite,
                                    onToggleNoteFavorite = viewModel::toggleNoteFavorite,
                                    onBrowseFlashcards = { navigateToTab(Routes.FLASHCARDS) },
                                )
                            }

                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    uiState = uiState,
                                    onUpdateName = viewModel::updateStudentName,
                                    onUpdatePreferredGrade = viewModel::updatePreferredGrade,
                                    onUpdateThemeMode = viewModel::updateThemeMode,
                                    onUpdateDailyGoal = viewModel::updateDailyGoal,
                                    onRestoreSampleContent = viewModel::restoreSampleContent,
                                )
                            }

                            composable(
                                route = Routes.SUBJECT_SPACE,
                                arguments = listOf(navArgument("subject") { type = NavType.StringType }),
                            ) { entry ->
                                val subjectArg = entry.arguments?.getString("subject")
                                val subject = Subject.fromKey(subjectArg)
                                SubjectSpaceScreen(
                                    subject = subject,
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onStudyUnitFlashcards = { sub, unit ->
                                        viewModel.openSubjectFlashcards(sub, unit)
                                        navigateToTab(Routes.FLASHCARDS)
                                    },
                                    onOpenUnitNotes = { sub, unit ->
                                        viewModel.openSubjectNotes(sub, unit)
                                        navigateToTab(Routes.NOTES)
                                    },
                                    onAddFlashcardForSubject = { sub ->
                                        viewModel.openSubjectFlashcards(sub)
                                        openFlashcardEditorTrigger = true
                                        navigateToTab(Routes.FLASHCARDS)
                                    },
                                    onAddNoteForSubject = { sub ->
                                        viewModel.startNewNoteEditor(sub)
                                        navController.navigate(Routes.NOTE_EDITOR)
                                    },
                                )
                            }

                            composable(
                                route = Routes.NOTE_DETAIL,
                                arguments = listOf(navArgument("noteId") { type = NavType.LongType }),
                            ) { entry ->
                                val noteId = entry.arguments?.getLong("noteId") ?: -1L
                                val note = uiState.allNotes.firstOrNull { it.id == noteId }
                                NoteDetailScreen(
                                    note = note,
                                    onBack = { navController.popBackStack() },
                                    onEdit = { id ->
                                        viewModel.loadNoteForEditing(id)
                                        navController.navigate(Routes.NOTE_EDITOR)
                                    },
                                    onDelete = { target ->
                                        viewModel.deleteNote(target) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onToggleFavorite = viewModel::toggleNoteFavorite,
                                )
                            }

                            composable(Routes.NOTE_EDITOR) {
                                NoteEditorScreen(
                                    editorState = noteEditorState,
                                    onUpdate = viewModel::updateNoteEditor,
                                    onSaveExplicitly = {
                                        viewModel.saveNoteExplicitly {
                                            navController.popBackStack()
                                        }
                                    },
                                    onBack = {
                                        viewModel.flushAutoSaveOnExit()
                                        navController.popBackStack()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        uiState.errorMessage?.let { errorMsg ->
            AlertDialog(
                onDismissRequest = viewModel::clearError,
                title = { Text("Attention", style = MaterialTheme.typography.titleLarge) },
                text = { Text(errorMsg, style = MaterialTheme.typography.bodyMedium) },
                confirmButton = {
                    TextButton(onClick = viewModel::clearError) {
                        Text("OK")
                    }
                },
            )
        }
    }
}
