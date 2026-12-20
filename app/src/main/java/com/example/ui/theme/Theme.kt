package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.Subject

@Immutable
data class SubjectVisualPalette(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
)

@Immutable
data class ScienceExtendedColors(
    val biology: SubjectVisualPalette,
    val chemistry: SubjectVisualPalette,
    val physics: SubjectVisualPalette,
    val formulaBackground: Color,
    val favoriteRose: Color,
    val masteredGreen: Color,
) {
    fun forSubject(subject: Subject): SubjectVisualPalette = when (subject) {
        Subject.BIOLOGY -> biology
        Subject.CHEMISTRY -> chemistry
        Subject.PHYSICS -> physics
    }
}

private val LightScienceExtendedColors = ScienceExtendedColors(
    biology = SubjectVisualPalette(BiologyAccentLight, BiologyContainerLight, BiologyOnContainerLight),
    chemistry = SubjectVisualPalette(ChemistryAccentLight, ChemistryContainerLight, ChemistryOnContainerLight),
    physics = SubjectVisualPalette(PhysicsAccentLight, PhysicsContainerLight, PhysicsOnContainerLight),
    formulaBackground = FormulaBgLight,
    favoriteRose = FavoriteRoseLight,
    masteredGreen = MasteredGreenLight,
)

private val DarkScienceExtendedColors = ScienceExtendedColors(
    biology = SubjectVisualPalette(BiologyAccentDark, BiologyContainerDark, BiologyOnContainerDark),
    chemistry = SubjectVisualPalette(ChemistryAccentDark, ChemistryContainerDark, ChemistryOnContainerDark),
    physics = SubjectVisualPalette(PhysicsAccentDark, PhysicsContainerDark, PhysicsOnContainerDark),
    formulaBackground = FormulaBgDark,
    favoriteRose = FavoriteRoseDark,
    masteredGreen = MasteredGreenDark,
)

val LocalScienceColors = staticCompositionLocalOf { LightScienceExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = LabPrimaryDark,
    onPrimary = LabOnPrimaryDark,
    primaryContainer = LabPrimaryContainerDark,
    onPrimaryContainer = LabOnPrimaryContainerDark,
    secondary = LabSecondaryDark,
    onSecondary = LabOnSecondaryDark,
    secondaryContainer = LabSecondaryContainerDark,
    onSecondaryContainer = LabOnSecondaryContainerDark,
    tertiary = LabTertiaryDark,
    onTertiary = LabOnTertiaryDark,
    tertiaryContainer = LabTertiaryContainerDark,
    onTertiaryContainer = LabOnTertiaryContainerDark,
    background = LabBackgroundDark,
    onBackground = LabOnBackgroundDark,
    surface = LabSurfaceDark,
    onSurface = LabOnSurfaceDark,
    surfaceVariant = LabSurfaceVariantDark,
    onSurfaceVariant = LabOnSurfaceVariantDark,
    outline = LabOutlineDark,
    outlineVariant = LabOutlineVariantDark,
    error = LabErrorDark,
    onError = LabOnErrorDark,
)

private val LightColorScheme = lightColorScheme(
    primary = LabPrimaryLight,
    onPrimary = LabOnPrimaryLight,
    primaryContainer = LabPrimaryContainerLight,
    onPrimaryContainer = LabOnPrimaryContainerLight,
    secondary = LabSecondaryLight,
    onSecondary = LabOnSecondaryLight,
    secondaryContainer = LabSecondaryContainerLight,
    onSecondaryContainer = LabOnSecondaryContainerLight,
    tertiary = LabTertiaryLight,
    onTertiary = LabOnTertiaryLight,
    tertiaryContainer = LabTertiaryContainerLight,
    onTertiaryContainer = LabOnTertiaryContainerLight,
    background = LabBackgroundLight,
    onBackground = LabOnBackgroundLight,
    surface = LabSurfaceLight,
    onSurface = LabOnSurfaceLight,
    surfaceVariant = LabSurfaceVariantLight,
    onSurfaceVariant = LabOnSurfaceVariantLight,
    outline = LabOutlineLight,
    outlineVariant = LabOutlineVariantLight,
    error = LabErrorLight,
    onError = LabOnErrorLight,
)

val ScienceShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ScienceStudyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkScienceExtendedColors else LightScienceExtendedColors

    CompositionLocalProvider(LocalScienceColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ScienceShapes,
            content = content,
        )
    }
}
