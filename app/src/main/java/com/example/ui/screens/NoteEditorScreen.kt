package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.DiagramType
import com.example.data.model.GradeLevel
import com.example.data.model.Subject
import com.example.ui.components.ScientificDiagramCard
import com.example.ui.theme.LocalScienceColors
import com.example.ui.viewmodel.NoteEditorState
import com.example.ui.viewmodel.NoteSaveStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    editorState: NoteEditorState,
    onUpdate: ((NoteEditorState) -> NoteEditorState) -> Unit,
    onSaveExplicitly: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val palette = LocalScienceColors.current.forSubject(editorState.subject)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (editorState.noteId == 0L) "New Study Note" else "Edit Note",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        val statusLabel = when (editorState.saveStatus) {
                            NoteSaveStatus.SAVING -> "Saving automatically..."
                            NoteSaveStatus.SAVED -> "Saved automatically"
                            NoteSaveStatus.ERROR -> "Save error"
                            NoteSaveStatus.IDLE -> "Auto-save enabled"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (editorState.saveStatus == NoteSaveStatus.SAVING) Icons.Rounded.Sync else Icons.Rounded.CloudDone,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = palette.accent,
                            )
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                                modifier = Modifier.testTag("note_autosave_status"),
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("note_editor_back"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconToggleButton(
                        checked = editorState.isFavorite,
                        onCheckedChange = { fav -> onUpdate { it.copy(isFavorite = fav) } },
                    ) {
                        Icon(
                            imageVector = if (editorState.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite note",
                            tint = if (editorState.isFavorite) LocalScienceColors.current.favoriteRose else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onSaveExplicitly,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_note_button"),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(" Save")
                    }
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (editorState.validationError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = editorState.validationError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Text("Subject", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Subject.entries.forEach { subject ->
                        FilterChip(
                            selected = editorState.subject == subject,
                            onClick = {
                                onUpdate { state ->
                                    val updatedUnit = if (state.unit.isBlank() || Subject.entries.any { it.suggestedUnits.contains(state.unit) }) {
                                        subject.suggestedUnits.first()
                                    } else {
                                        state.unit
                                    }
                                    state.copy(subject = subject, unit = updatedUnit)
                                }
                            },
                            label = { Text(subject.displayName) },
                        )
                    }
                }

                Text("Grade Level", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GradeLevel.entries.forEach { grade ->
                        FilterChip(
                            selected = editorState.gradeLevel == grade,
                            onClick = { onUpdate { it.copy(gradeLevel = grade) } },
                            label = { Text(grade.shortLabel) },
                        )
                    }
                }

                OutlinedTextField(
                    value = editorState.title,
                    onValueChange = { value -> onUpdate { it.copy(title = value) } },
                    label = { Text("Note Heading / Title *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = editorState.unit,
                        onValueChange = { value -> onUpdate { it.copy(unit = value) } },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_unit_input"),
                    )
                    OutlinedTextField(
                        value = editorState.topic,
                        onValueChange = { value -> onUpdate { it.copy(topic = value) } },
                        label = { Text("Topic") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_topic_input"),
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    editorState.subject.suggestedUnits.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { onUpdate { it.copy(unit = suggestion) } },
                            label = { Text(suggestion) },
                        )
                    }
                }

                OutlinedTextField(
                    value = editorState.definitions,
                    onValueChange = { value -> onUpdate { it.copy(definitions = value) } },
                    label = { Text("Key Definitions") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_definitions_input"),
                )

                OutlinedTextField(
                    value = editorState.contentBody,
                    onValueChange = { value -> onUpdate { it.copy(contentBody = value) } },
                    label = { Text("Study Notes, Subheadings & Explanations") },
                    minLines = 5,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_body_input"),
                )

                OutlinedTextField(
                    value = editorState.examples,
                    onValueChange = { value -> onUpdate { it.copy(examples = value) } },
                    label = { Text("Worked Examples & Applications") },
                    minLines = 2,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_examples_input"),
                )

                OutlinedTextField(
                    value = editorState.formulas,
                    onValueChange = { value -> onUpdate { it.copy(formulas = value) } },
                    label = { Text("Formulas, Equations & Units") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_formulas_input"),
                )

                Text("Visual Scientific Diagram", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DiagramType.entries.forEach { diagram ->
                        FilterChip(
                            selected = editorState.diagramType == diagram,
                            onClick = { onUpdate { it.copy(diagramType = diagram) } },
                            label = { Text(diagram.displayName) },
                        )
                    }
                }

                if (editorState.diagramType != DiagramType.NONE) {
                    ScientificDiagramCard(
                        diagramType = editorState.diagramType,
                        accentColor = palette.accent,
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
