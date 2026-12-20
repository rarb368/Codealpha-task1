package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sciencePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "science_user_preferences"
)

data class UserPreferences(
    val studentName: String = "Science Scholar",
    val preferredGradeKey: String = "ALL",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dailyGoalCards: Int = 12,
    val cardsStudiedToday: Int = 0,
    val studyStreakDays: Int = 1,
    val lastStudyEpochDay: Long = 0L,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val PREFERRED_GRADE = stringPreferencesKey("preferred_grade")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DAILY_GOAL_CARDS = intPreferencesKey("daily_goal_cards")
        val CARDS_STUDIED_TODAY = intPreferencesKey("cards_studied_today")
        val STUDY_STREAK_DAYS = intPreferencesKey("study_streak_days")
        val LAST_STUDY_EPOCH_DAY = longPreferencesKey("last_study_epoch_day")
    }

    val preferencesFlow: Flow<UserPreferences> = context.sciencePrefsDataStore.data.map { prefs ->
        val today = currentEpochDay()
        val lastDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: 0L
        val studiedToday = if (lastDay == today) (prefs[Keys.CARDS_STUDIED_TODAY] ?: 0) else 0
        UserPreferences(
            studentName = prefs[Keys.STUDENT_NAME] ?: "Science Scholar",
            preferredGradeKey = prefs[Keys.PREFERRED_GRADE] ?: "ALL",
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            dailyGoalCards = prefs[Keys.DAILY_GOAL_CARDS] ?: 12,
            cardsStudiedToday = studiedToday,
            studyStreakDays = prefs[Keys.STUDY_STREAK_DAYS] ?: 1,
            lastStudyEpochDay = lastDay,
        )
    }

    suspend fun updateStudentName(name: String) {
        val trimmed = name.trim().ifEmpty { "Science Scholar" }
        context.sciencePrefsDataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = trimmed
        }
    }

    suspend fun updatePreferredGrade(gradeKey: String) {
        context.sciencePrefsDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_GRADE] = gradeKey
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.sciencePrefsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateDailyGoal(goal: Int) {
        val clamped = goal.coerceIn(5, 100)
        context.sciencePrefsDataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL_CARDS] = clamped
        }
    }

    suspend fun recordCardStudied() {
        val today = currentEpochDay()
        context.sciencePrefsDataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: 0L
            val prevCount = if (lastDay == today) (prefs[Keys.CARDS_STUDIED_TODAY] ?: 0) else 0
            val currentStreak = prefs[Keys.STUDY_STREAK_DAYS] ?: 1
            val nextStreak = when {
                lastDay == 0L -> 1
                lastDay == today -> currentStreak
                lastDay == today - 1L -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.CARDS_STUDIED_TODAY] = prevCount + 1
            prefs[Keys.LAST_STUDY_EPOCH_DAY] = today
            prefs[Keys.STUDY_STREAK_DAYS] = nextStreak
        }
    }

    private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
}
