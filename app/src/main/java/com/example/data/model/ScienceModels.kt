package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class Subject(
    val displayName: String,
    val subtitle: String,
    @DrawableRes val bannerRes: Int,
    val suggestedUnits: List<String>,
) {
    BIOLOGY(
        displayName = "Biology",
        subtitle = "Cells, Genetics, Anatomy & Ecology",
        bannerRes = R.drawable.img_subject_biology,
        suggestedUnits = listOf(
            "Cell Biology",
            "Genetics",
            "Human Anatomy",
            "Physiology",
            "Ecology",
            "Reproduction",
        ),
    ),
    CHEMISTRY(
        displayName = "Chemistry",
        subtitle = "Atoms, Bonds, Reactions & Organic",
        bannerRes = R.drawable.img_subject_chemistry,
        suggestedUnits = listOf(
            "Atomic Structure",
            "Periodic Table",
            "Chemical Bonding",
            "Chemical Reactions",
            "Acids and Bases",
            "Organic Chemistry",
        ),
    ),
    PHYSICS(
        displayName = "Physics",
        subtitle = "Mechanics, Energy, Waves & Electromagnetism",
        bannerRes = R.drawable.img_subject_physics,
        suggestedUnits = listOf(
            "Mechanics & Motion",
            "Newton's Laws",
            "Work & Energy",
            "Electricity & Magnetism",
            "Waves & Optics",
        ),
    );

    companion object {
        fun fromKey(key: String?): Subject =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: BIOLOGY
    }
}

enum class GradeLevel(
    val displayName: String,
    val shortLabel: String,
) {
    ELEMENTARY("Elementary (Grades 1–5)", "Elementary"),
    MIDDLE_SCHOOL("Middle School (Grades 6–8)", "Middle School"),
    HIGH_SCHOOL("High School (Grades 9–12)", "High School"),
    AP_HONORS("AP / Honors", "AP / Honors"),
    COLLEGE("University / College", "College");

    companion object {
        fun fromKey(key: String?): GradeLevel =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: HIGH_SCHOOL
    }
}

enum class DiagramType(
    val displayName: String,
    val caption: String,
) {
    NONE("No Diagram", ""),
    EUKARYOTIC_CELL("Eukaryotic Cell Structure", "Cross-section highlighting nucleus, mitochondria, and membrane"),
    DNA_HELIX("DNA Double Helix", "Complementary base pairing: Adenine-Thymine (A-T) & Guanine-Cytosine (G-C)"),
    BOHR_ATOM("Bohr Atomic Model", "Nucleus with protons/neutrons surrounded by quantized electron shells"),
    BONDING_COVALENT("Covalent Electron Sharing", "Water (H₂O) molecule showing shared electron pairs between O and H"),
    PH_SCALE("pH Acidity & Basicity Scale", "Logarithmic scale from 0 (strong acid) to 7 (neutral) to 14 (strong base)"),
    NEWTON_FORCES("Free-Body Force Diagram", "Vector forces acting on a sliding block: Normal, Gravity, Applied & Friction"),
    OHM_CIRCUIT("DC Ohm's Law Circuit", "Closed loop showing Voltage source (V), Current (I), and Resistor (R)"),
    WAVE_SPECTRUM("Transverse Wave Anatomy", "Crest, trough, amplitude (A), and wavelength (λ) relationships");

    companion object {
        fun fromKey(key: String?): DiagramType =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: NONE
    }
}

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}
