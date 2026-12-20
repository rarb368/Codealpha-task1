package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.FlashcardEntity
import com.example.data.model.GradeLevel
import com.example.data.model.Subject
import com.example.ui.theme.LocalScienceColors

@Composable
fun FlashcardEditorDialog(
    existingCard: FlashcardEntity?,
    initialSubject: Subject = Subject.BIOLOGY,
    onDismiss: () -> Unit,
    onSave: (
        subject: Subject,
        gradeLevel: GradeLevel,
        unit: String,
        topic: String,
        frontPrompt: String,
        backAnswer: String,
        explanation: String,
        formulaAndUnits: String,
        isFavorite: Boolean,
    ) -> Unit,
) {
    var subject by remember(existingCard) {
        mutableStateOf(existingCard?.subjectEnum ?: initialSubject)
    }
    var gradeLevel by remember(existingCard) {
        mutableStateOf(existingCard?.gradeLevelEnum ?: GradeLevel.HIGH_SCHOOL)
    }
    var unit by remember(existingCard) {
        mutableStateOf(existingCard?.unit ?: subject.suggestedUnits.first())
    }
    var topic by remember(existingCard) {
        mutableStateOf(existingCard?.topic ?: "")
    }
    var frontPrompt by remember(existingCard) {
        mutableStateOf(existingCard?.frontPrompt ?: "")
    }
    var backAnswer by remember(existingCard) {
        mutableStateOf(existingCard?.backAnswer ?: "")
    }
    var explanation by remember(existingCard) {
        mutableStateOf(existingCard?.explanation ?: "")
    }
    var formulaAndUnits by remember(existingCard) {
        mutableStateOf(existingCard?.formulaAndUnits ?: "")
    }
    var isFavorite by remember(existingCard) {
        mutableStateOf(existingCard?.isFavorite ?: false)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (existingCard == null) "Create Flashcard" else "Edit Flashcard",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    IconToggleButton(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Mark as favorite",
                            tint = if (isFavorite) LocalScienceColors.current.favoriteRose else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Subject Selector
                Text("Subject", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Subject.entries.forEach { item ->
                        FilterChip(
                            selected = subject == item,
                            onClick = {
                                subject = item
                                if (unit.isBlank() || Subject.entries.any { it.suggestedUnits.contains(unit) }) {
                                    unit = item.suggestedUnits.first()
                                }
                            },
                            label = { Text(item.displayName) },
                        )
                    }
                }

                // Grade Selector
                Text("Grade Level", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GradeLevel.entries.forEach { grade ->
                        FilterChip(
                            selected = gradeLevel == grade,
                            onClick = { gradeLevel = grade },
                            label = { Text(grade.shortLabel) },
                        )
                    }
                }

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit / Chapter") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    subject.suggestedUnits.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { unit = suggestion },
                            label = { Text(suggestion) },
                        )
                    }
                }

                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic (e.g., Mitosis, Stoichiometry, Kinematics)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_topic_input"),
                )

                OutlinedTextField(
                    value = frontPrompt,
                    onValueChange = {
                        frontPrompt = it
                        validationError = null
                    },
                    label = { Text("Front: Question, Concept, Definition or Equation *") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_front_input"),
                )

                OutlinedTextField(
                    value = backAnswer,
                    onValueChange = {
                        backAnswer = it
                        validationError = null
                    },
                    label = { Text("Back: Correct Answer *") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_back_input"),
                )

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Clear Explanation") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_explanation_input"),
                )

                OutlinedTextField(
                    value = formulaAndUnits,
                    onValueChange = { formulaAndUnits = it },
                    label = { Text("Formulas, Equations & SI Units (Optional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_formula_input"),
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            if (frontPrompt.trim().isEmpty() || backAnswer.trim().isEmpty()) {
                                validationError = "Please enter both the Front prompt and Back answer."
                            } else {
                                onSave(
                                    subject,
                                    gradeLevel,
                                    unit,
                                    topic,
                                    frontPrompt,
                                    backAnswer,
                                    explanation,
                                    formulaAndUnits,
                                    isFavorite,
                                )
                            }
                        },
                        modifier = Modifier.testTag("save_flashcard_button"),
                    ) {
                        Text(if (existingCard == null) "Save Card" else "Update Card")
                    }
                }
            }
        }
    }
}
