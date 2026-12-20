package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FlashcardEntity
import com.example.data.local.StudyNoteEntity
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.MetadataChip
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.LocalScienceColors
import com.example.ui.viewmodel.ScienceUiState

private enum class FavoriteTabFilter(val label: String) {
    ALL("All"),
    FLASHCARDS("Flashcards"),
    NOTES("Notes"),
}

@Composable
fun FavoritesScreen(
    uiState: ScienceUiState,
    onStudyFlashcard: (FlashcardEntity) -> Unit,
    onOpenNote: (Long) -> Unit,
    onToggleFlashcardFavorite: (FlashcardEntity) -> Unit,
    onToggleNoteFavorite: (StudyNoteEntity) -> Unit,
    onBrowseFlashcards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(FavoriteTabFilter.ALL) }
    val favCards = uiState.favoriteFlashcards
    val favNotes = uiState.favoriteNotes
    val showCards = selectedTab == FavoriteTabFilter.ALL || selectedTab == FavoriteTabFilter.FLASHCARDS
    val showNotes = selectedTab == FavoriteTabFilter.ALL || selectedTab == FavoriteTabFilter.NOTES

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Favorites",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.testTag("favorites_screen_title"),
                )
                Text(
                    text = "${favCards.size + favNotes.size} saved",
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalScienceColors.current.favoriteRose,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FavoriteTabFilter.entries.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label) },
                    )
                }
            }

            val isEmpty = (if (showCards) favCards.size else 0) + (if (showNotes) favNotes.size else 0) == 0

            if (isEmpty) {
                EmptyStudyState(
                    icon = Icons.Rounded.FavoriteBorder,
                    title = "No favorites saved yet",
                    subtitle = "Tap the heart icon on any flashcard or study note to keep high-yield exam materials here.",
                    actionLabel = "Browse Flashcards",
                    onAction = onBrowseFlashcards,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (showCards && favCards.isNotEmpty()) {
                        item {
                            Text(
                                text = "Favorite Flashcards (${favCards.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        items(favCards, key = { "fc_${it.id}" }) { card ->
                            FavoriteFlashcardRow(
                                card = card,
                                onClick = { onStudyFlashcard(card) },
                                onUnfavorite = { onToggleFlashcardFavorite(card) },
                            )
                        }
                    }

                    if (showNotes && favNotes.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Favorite Study Notes (${favNotes.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        items(favNotes, key = { "note_${it.id}" }) { note ->
                            StudyNoteCard(
                                note = note,
                                onClick = { onOpenNote(note.id) },
                                onToggleFavorite = { onToggleNoteFavorite(note) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteFlashcardRow(
    card: FlashcardEntity,
    onClick: () -> Unit,
    onUnfavorite: () -> Unit,
) {
    val palette = LocalScienceColors.current.forSubject(card.subjectEnum)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("favorite_flashcard_${card.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SubjectBadge(subject = card.subjectEnum)
                    MetadataChip(text = card.unit)
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onUnfavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Remove from favorites",
                        tint = LocalScienceColors.current.favoriteRose,
                    )
                }
            }
            Text(
                text = card.frontPrompt,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Answer: ${card.backAnswer}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
