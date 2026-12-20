package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FlashcardEntity
import com.example.data.model.GradeLevel
import com.example.data.model.Subject
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.FlashcardEditorDialog
import com.example.ui.components.FormulaCalloutBox
import com.example.ui.components.GradeFilterRow
import com.example.ui.components.MetadataChip
import com.example.ui.components.SubjectBadge
import com.example.ui.components.SubjectFilterRow
import com.example.ui.theme.LocalScienceColors
import com.example.ui.viewmodel.ScienceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    uiState: ScienceUiState,
    openEditorTrigger: Boolean,
    onConsumeEditorTrigger: () -> Unit,
    onSelectSubject: (Subject?) -> Unit,
    onSelectGrade: (GradeLevel?) -> Unit,
    onSelectUnit: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleAnswer: () -> Unit,
    onNextCard: () -> Unit,
    onPreviousCard: () -> Unit,
    onJumpToCard: (Int) -> Unit,
    onShuffleDeck: () -> Unit,
    onResetOrder: () -> Unit,
    onToggleFavorite: (FlashcardEntity) -> Unit,
    onToggleMastered: (FlashcardEntity) -> Unit,
    onSaveFlashcard: (
        existing: FlashcardEntity?,
        subject: Subject,
        grade: GradeLevel,
        unit: String,
        topic: String,
        front: String,
        back: String,
        explanation: String,
        formula: String,
        isFavorite: Boolean,
    ) -> Unit,
    onDeleteFlashcard: (FlashcardEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditor by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<FlashcardEntity?>(null) }
    var pendingDeleteCard by remember { mutableStateOf<FlashcardEntity?>(null) }
    var showDeckSheet by remember { mutableStateOf(false) }

    if (openEditorTrigger) {
        editingCard = null
        showEditor = true
        onConsumeEditorTrigger()
    }

    val filter = uiState.flashcardFilter
    val cards = uiState.filteredFlashcards
    val currentCard = cards.getOrNull(filter.currentIndex)
    val availableUnits = remember(uiState.allFlashcards, filter.subject) {
        uiState.allFlashcards
            .filter { filter.subject == null || it.subjectEnum == filter.subject }
            .map { it.unit }
            .distinct()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCard = null
                    showEditor = true
                },
                modifier = Modifier.testTag("add_flashcard_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create new flashcard")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header + Shuffle / Deck Overview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Flashcard Deck",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = filter.favoritesOnly,
                            onClick = onToggleFavoritesOnly,
                            label = { Text("Favorites") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (filter.favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            modifier = Modifier.testTag("flashcard_favorites_filter"),
                        )
                        FilledTonalButton(
                            onClick = onShuffleDeck,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("shuffle_cards_button"),
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Shuffle")
                        }
                        if (filter.isShuffled) {
                            IconButton(
                                onClick = onResetOrder,
                                modifier = Modifier.testTag("reset_shuffle_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Restore original order")
                            }
                        }
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = filter.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search cards, concepts, formulas...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filter.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_search_input"),
                )

                SubjectFilterRow(
                    selectedSubject = filter.subject,
                    onSelectSubject = onSelectSubject,
                )

                GradeFilterRow(
                    selectedGrade = filter.gradeLevel,
                    onSelectGrade = onSelectGrade,
                )

                if (availableUnits.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = filter.unit == null,
                            onClick = { onSelectUnit(null) },
                            label = { Text("All Units") },
                        )
                        availableUnits.forEach { unitName ->
                            val selected = filter.unit.equals(unitName, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectUnit(if (selected) null else unitName) },
                                label = { Text(unitName) },
                            )
                        }
                    }
                }

                if (currentCard == null) {
                    EmptyStudyState(
                        icon = Icons.Rounded.Style,
                        title = "No matching flashcards",
                        subtitle = "Try clearing a filter or create your own custom science flashcard.",
                        actionLabel = "Create Flashcard",
                        onAction = {
                            editingCard = null
                            showEditor = true
                        },
                    )
                } else {
                    // Study Progress Indicator
                    val progress = (filter.currentIndex + 1).toFloat() / cards.size.coerceAtLeast(1)
                    val masteredInDeck = cards.count { it.isMastered }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Card ${filter.currentIndex + 1} of ${cards.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("card_counter_text"),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "$masteredInDeck/${cards.size} mastered",
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalScienceColors.current.masteredGreen,
                            )
                            TextButton(
                                onClick = { showDeckSheet = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ViewList,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Deck List")
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = LocalScienceColors.current.forSubject(currentCard.subjectEnum).accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )

                    // Interactive 3D Flippable Flashcard
                    FlippableStudyCard(
                        card = currentCard,
                        isAnswerVisible = filter.isAnswerVisible,
                        onFlip = onToggleAnswer,
                        onToggleFavorite = { onToggleFavorite(currentCard) },
                        onToggleMastered = { onToggleMastered(currentCard) },
                        onEdit = {
                            editingCard = currentCard
                            showEditor = true
                        },
                        onDelete = { pendingDeleteCard = currentCard },
                    )

                    // Previous / Next Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPreviousCard,
                            enabled = cards.size > 1,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("prev_card_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Previous")
                        }
                        Button(
                            onClick = onNextCard,
                            enabled = cards.size > 1,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("next_card_button"),
                        ) {
                            Text("Next")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(64.dp))
                }
            }
        }
    }

    if (showEditor) {
        FlashcardEditorDialog(
            existingCard = editingCard,
            initialSubject = filter.subject ?: Subject.BIOLOGY,
            onDismiss = { showEditor = false },
            onSave = { subject, grade, unit, topic, front, back, explanation, formula, fav ->
                onSaveFlashcard(editingCard, subject, grade, unit, topic, front, back, explanation, formula, fav)
                showEditor = false
            },
        )
    }

    pendingDeleteCard?.let { cardToDelete ->
        ConfirmDeleteDialog(
            title = "Delete Flashcard?",
            message = "Remove \"${cardToDelete.frontPrompt.take(65)}...\" from your study deck?",
            onConfirm = {
                onDeleteFlashcard(cardToDelete)
                pendingDeleteCard = null
            },
            onDismiss = { pendingDeleteCard = null },
        )
    }

    if (showDeckSheet) {
        ModalBottomSheet(onDismissRequest = { showDeckSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = "Deck Overview (${cards.size} cards)",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                ) {
                    itemsIndexed(cards, key = { _, c -> c.id }) { idx, item ->
                        val isCurrent = idx == filter.currentIndex
                        val palette = LocalScienceColors.current.forSubject(item.subjectEnum)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) palette.container else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onJumpToCard(idx)
                                    showDeckSheet = false
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accent,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.frontPrompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${item.subjectEnum.displayName} • ${item.unit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (item.isMastered) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Mastered",
                                        tint = LocalScienceColors.current.masteredGreen,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlippableStudyCard(
    card: FlashcardEntity,
    isAnswerVisible: Boolean,
    onFlip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleMastered: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isAnswerVisible) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "flashcard_flip_rotation",
    )
    val density = LocalDensity.current.density
    val palette = LocalScienceColors.current.forSubject(card.subjectEnum)
    val extended = LocalScienceColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .testTag("flashcard_container"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, palette.accent.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        if (rotation <= 90f) {
            // FRONT SIDE
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CardTopMetadataBar(
                    card = card,
                    sideLabel = "QUESTION / CONCEPT",
                    accentColor = palette.accent,
                    onToggleFavorite = onToggleFavorite,
                    onEdit = onEdit,
                    onDelete = onDelete,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    MetadataChip(text = card.gradeLevelEnum.shortLabel)
                    MetadataChip(text = card.unit)
                    if (card.topic.isNotBlank()) {
                        MetadataChip(text = card.topic)
                    }
                    if (card.isCustom) {
                        MetadataChip(
                            text = "Custom",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp),
                ) {
                    Text(
                        text = card.frontPrompt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("flashcard_front_prompt"),
                    )
                }

                Button(
                    onClick = onFlip,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("show_answer_button"),
                ) {
                    Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Show Answer", style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            // BACK SIDE (rotated 180° back so text is upright)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationY = 180f }
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CardTopMetadataBar(
                    card = card,
                    sideLabel = "ANSWER & EXPLANATION",
                    accentColor = palette.accent,
                    onToggleFavorite = onToggleFavorite,
                    onEdit = onEdit,
                    onDelete = onDelete,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.container.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Answer",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accent,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = card.backAnswer,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("flashcard_back_answer"),
                        )
                    }
                }

                if (card.explanation.isNotBlank()) {
                    Column {
                        Text(
                            text = "Explanation",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = card.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                if (card.formulaAndUnits.isNotBlank()) {
                    FormulaCalloutBox(
                        formulaText = card.formulaAndUnits,
                        accentColor = palette.accent,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = onToggleMastered,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (card.isMastered) {
                                extended.masteredGreen.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mark_mastered_button"),
                    ) {
                        Icon(
                            imageVector = if (card.isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (card.isMastered) extended.masteredGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (card.isMastered) "Mastered" else "Mark Mastered", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onFlip,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hide_answer_button"),
                    ) {
                        Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Show Question", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardTopMetadataBar(
    card: FlashcardEntity,
    sideLabel: String,
    accentColor: Color,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SubjectBadge(subject = card.subjectEnum)
            Text(
                text = sideLabel,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("flashcard_favorite_button"),
            ) {
                Icon(
                    imageVector = if (card.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (card.isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (card.isFavorite) LocalScienceColors.current.favoriteRose else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("edit_flashcard_button"),
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit flashcard")
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_flashcard_button"),
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete flashcard",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
