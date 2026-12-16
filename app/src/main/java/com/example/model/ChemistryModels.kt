package com.example.model

enum class PortalTab(val title: String) {
    AI_MENTOR("AI Mentor"),
    ORGANIC_LAB("Organic Lab"),
    INORGANIC_LAB("Inorganic Lab"),
    PHYSICAL_LAB("Physical Lab")
}

enum class LanguageMode(val displayName: String, val toggleTargetLabel: String) {
    ENGLISH(
        displayName = "English",
        toggleTargetLabel = "देवनागरी Hinglish"
    ),
    HINGLISH_DEVANAGARI(
        displayName = "देवनागरी Hinglish",
        toggleTargetLabel = "Switch to English"
    )
}

enum class ClassLevel(val label: String) {
    CLASS_11("Class 11th"),
    CLASS_12("Class 12th")
}

object NcertSyllabus {
    val class11Chapters = listOf(
        "Some Basic Concepts of Chemistry",
        "Structure of Atom",
        "Classification of Elements & Periodicity",
        "Chemical Bonding & Molecular Structure",
        "Chemical Thermodynamics",
        "Equilibrium",
        "Redox Reactions",
        "Organic Chemistry: Basic Principles (GOC)",
        "Hydrocarbons"
    )

    val class12Chapters = listOf(
        "Solutions",
        "Electrochemistry",
        "Chemical Kinetics",
        "The d- and f-Block Elements",
        "Coordination Compounds",
        "Haloalkanes and Haloarenes",
        "Alcohols, Phenols and Ethers",
        "Aldehydes, Ketones and Carboxylic Acids",
        "Amines",
        "Biomolecules"
    )

    fun chaptersFor(level: ClassLevel): List<String> = when (level) {
        ClassLevel.CLASS_11 -> class11Chapters
        ClassLevel.CLASS_12 -> class12Chapters
    }
}

data class StructuredExplanation(
    val goldenTrick: String,
    val conceptAndLogic: String,
    val examExample: String,
    val practiceQuestion: String,
    val practiceAnswerHint: String = ""
) {
    fun toCopyableText(): String = buildString {
        appendLine("⚡ Satish Sir's Golden Trick:")
        appendLine(goldenTrick)
        appendLine()
        appendLine("📘 Concept & Logic:")
        appendLine(conceptAndLogic)
        appendLine()
        appendLine("🎯 Board / NEET / JEE Example:")
        appendLine(examExample)
        appendLine()
        appendLine("✍️ Quick Practice Check:")
        appendLine(practiceQuestion)
        if (practiceAnswerHint.isNotBlank()) {
            appendLine("Answer Hint: $practiceAnswerHint")
        }
    }.trim()
}

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val rawText: String,
    val structured: StructuredExplanation? = null,
    val classLevel: ClassLevel,
    val chapter: String,
    val languageMode: LanguageMode
)

data class OrganicAnalysisResult(
    val majorProduct: String,
    val reactionType: String,
    val balancedEquation: String,
    val explanation: StructuredExplanation
)

data class InorganicAnalysisResult(
    val species: String,
    val hybridization: String,
    val geometry: String,
    val bondAngle: String,
    val magneticBehavior: String,
    val unpairedElectrons: Int,
    val magneticMomentBm: String,
    val explanation: StructuredExplanation
)

data class PhysicalAnalysisResult(
    val topic: String,
    val formulaUsed: String,
    val stepByStepSolution: List<String>,
    val finalResult: String,
    val explanation: StructuredExplanation
)
