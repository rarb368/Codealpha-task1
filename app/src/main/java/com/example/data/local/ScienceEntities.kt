package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.DiagramType
import com.example.data.model.GradeLevel
import com.example.data.model.Subject

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val gradeLevel: String,
    val unit: String,
    val topic: String,
    val frontPrompt: String,
    val backAnswer: String,
    val explanation: String,
    val formulaAndUnits: String = "",
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val isMastered: Boolean = false,
    val reviewCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val subjectEnum: Subject get() = Subject.fromKey(subject)
    val gradeLevelEnum: GradeLevel get() = GradeLevel.fromKey(gradeLevel)
}

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val gradeLevel: String,
    val unit: String,
    val topic: String,
    val title: String,
    val definitions: String = "",
    val contentBody: String = "",
    val examples: String = "",
    val formulas: String = "",
    val diagramType: String = DiagramType.NONE.name,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val subjectEnum: Subject get() = Subject.fromKey(subject)
    val gradeLevelEnum: GradeLevel get() = GradeLevel.fromKey(gradeLevel)
    val diagramTypeEnum: DiagramType get() = DiagramType.fromKey(diagramType)
}
