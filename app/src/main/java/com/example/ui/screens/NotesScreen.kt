package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StudyNoteEntity
import com.example.data.model.DiagramType
import com.example.data.model.GradeLevel
import com.example.data.model.Subject
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.GradeFilterRow
import com.example.ui.components.MetadataChip
import com.example.ui.components.SubjectBadge
import com.example.ui.components.SubjectFilterRow
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.LocalScienceColors
import com.example.ui.viewmodel.ScienceUiState

@Composable
fun NotesScreen(
    uiState: ScienceUiState,
    onSelectSubject: (Subject?) -> Unit,
    onSelectGrade: (GradeLevel?) -> Unit,
    onSelectUnit: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenNote: (Long) -> Unit,
    onCreateNote: () -> Unit,
    onToggleFavorite: (StudyNoteEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filter = uiState.noteFilter
    val notes = uiState.filteredNotes
    val availableUnits = remember(uiState.allNotes, filter.subject) {
        uiState.allNotes
            .filter { filter.subject == null || it.subjectEnum == filter.subject }
            .map { it.unit }
            .distinct()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateNote,
                modifier = Modifier.testTag("add_note_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create new study note")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Study Notes",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "${notes.size} notes",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            OutlinedTextField(
                value = filter.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search notes, definitions, formulas...") },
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
                    .testTag("notes_search_input"),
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

            if (notes.isEmpty()) {
                EmptyStudyState(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = "No matching notes",
                    subtitle = "Adjust your search or create a personal study note with definitions, examples, and formulas.",
                    actionLabel = "Create Note",
                    onAction = onCreateNote,
                )
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWide = maxWidth >= 680.dp
                    if (isWide) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(bottom = 80.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(notes, key = { it.id }) { note ->
                                StudyNoteCard(
                                    note = note,
                                    onClick = { onOpenNote(note.id) },
                                    onToggleFavorite = { onToggleFavorite(note) },
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(notes, key = { it.id }) { note ->
                                StudyNoteCard(
                                    note = note,
                                    onClick = { onOpenNote(note.id) },
                                    onToggleFavorite = { onToggleFavorite(note) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyNoteCard(
    note: StudyNoteEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalScienceColors.current.forSubject(note.subjectEnum)
    val extended = LocalScienceColors.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    SubjectBadge(subject = note.subjectEnum)
                    MetadataChip(text = note.gradeLevelEnum.shortLabel)
                    if (note.isCustom) {
                        MetadataChip(
                            text = "Personal",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("note_favorite_button_${note.id}"),
                ) {
                    Icon(
                        imageVector = if (note.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (note.isFavorite) "Remove note from favorites" else "Favorite note",
                        tint = if (note.isFavorite) extended.favoriteRose else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = note.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = "${note.unit} • ${note.topic}",
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            val previewText = note.definitions.ifBlank { note.contentBody }.ifBlank { note.examples }
            if (previewText.isNotBlank()) {
                Text(
                    text = previewText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (note.formulas.isNotBlank() || note.diagramTypeEnum != DiagramType.NONE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (note.formulas.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extended.formulaBackground,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Functions,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = note.formulas.lineSequence().firstOrNull().orEmpty(),
                                    style = FormulaTextStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (note.diagramTypeEnum != DiagramType.NONE) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.container,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoGraph,
                                    contentDescription = "Includes diagram",
                                    tint = palette.accent,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Diagram",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.onContainer,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
