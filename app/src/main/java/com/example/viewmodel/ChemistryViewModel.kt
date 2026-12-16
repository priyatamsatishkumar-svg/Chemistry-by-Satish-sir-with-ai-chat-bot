package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ChemistryAiRepository
import com.example.data.ChemistryPresets
import com.example.data.UserPreferencesRepository
import com.example.model.ChatMessage
import com.example.model.ClassLevel
import com.example.model.InorganicAnalysisResult
import com.example.model.LanguageMode
import com.example.model.NcertSyllabus
import com.example.model.OrganicAnalysisResult
import com.example.model.PhysicalAnalysisResult
import com.example.model.PortalTab
import com.example.model.StructuredExplanation
import com.example.util.ChemistryFormatter
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.log10

private const val TAG = "ChemistryViewModel"

sealed interface LabUiState<out T> {
    data object Idle : LabUiState<Nothing>
    data class Loading(val charsReceived: Int = 0) : LabUiState<Nothing>
    data class Success<T>(val data: T, val isPreset: Boolean = false) : LabUiState<T>
    data class Error(val message: String) : LabUiState<Nothing>
}

enum class PhysicalCalculatorMode(val label: String) {
    KINETICS("First-Order Kinetics"),
    MOLARITY("Molarity & Dilution"),
    PH_SCALE("pH & pOH")
}

data class MentorUiState(
    val selectedClass: ClassLevel = ClassLevel.CLASS_12,
    val selectedChapter: String = NcertSyllabus.class12Chapters.first(),
    val messages: List<ChatMessage> = emptyList(),
    val isSending: Boolean = false,
    val streamingChars: Int = 0,
    val errorMessage: String? = null
)

class ChemistryViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application.applicationContext)
    private val aiRepo = ChemistryAiRepository()

    val isDarkMode: StateFlow<Boolean> = prefsRepo.isDarkMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val languageMode: StateFlow<LanguageMode> = prefsRepo.languageMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, LanguageMode.ENGLISH)

    private val _selectedTab = MutableStateFlow(PortalTab.AI_MENTOR)
    val selectedTab: StateFlow<PortalTab> = _selectedTab.asStateFlow()

    private val _mentorState = MutableStateFlow(
        MentorUiState(
            messages = listOf(buildWelcomeMessage(LanguageMode.ENGLISH, ClassLevel.CLASS_12, NcertSyllabus.class12Chapters.first()))
        )
    )
    val mentorState: StateFlow<MentorUiState> = _mentorState.asStateFlow()

    private val chatHistory = mutableListOf<Content>()

    private val _organicState = MutableStateFlow<LabUiState<OrganicAnalysisResult>>(
        LabUiState.Success(ChemistryPresets.organicPresets.first().english, isPreset = true)
    )
    val organicState: StateFlow<LabUiState<OrganicAnalysisResult>> = _organicState.asStateFlow()
    private var activeOrganicPresetId: String? = ChemistryPresets.organicPresets.first().id

    private val _inorganicState = MutableStateFlow<LabUiState<InorganicAnalysisResult>>(
        LabUiState.Success(ChemistryPresets.inorganicPresets.first().english, isPreset = true)
    )
    val inorganicState: StateFlow<LabUiState<InorganicAnalysisResult>> = _inorganicState.asStateFlow()
    private var activeInorganicPresetId: String? = ChemistryPresets.inorganicPresets.first().id

    private val _physicalState = MutableStateFlow<LabUiState<PhysicalAnalysisResult>>(
        LabUiState.Success(ChemistryPresets.physicalPresets.first().english, isPreset = true)
    )
    val physicalState: StateFlow<LabUiState<PhysicalAnalysisResult>> = _physicalState.asStateFlow()
    private var activePhysicalPresetId: String? = ChemistryPresets.physicalPresets.first().id

    fun selectTab(tab: PortalTab) {
        _selectedTab.value = tab
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            prefsRepo.setDarkMode(!isDarkMode.value)
        }
    }

    fun toggleLanguageMode() {
        val next = if (languageMode.value == LanguageMode.ENGLISH) {
            LanguageMode.HINGLISH_DEVANAGARI
        } else {
            LanguageMode.ENGLISH
        }
        viewModelScope.launch {
            prefsRepo.setLanguageMode(next)
            // Refresh active preset cards cleanly in the newly selected language
            activeOrganicPresetId?.let { id ->
                ChemistryPresets.organicPresets.find { it.id == id }?.let { preset ->
                    _organicState.value = LabUiState.Success(preset.forMode(next), isPreset = true)
                }
            }
            activeInorganicPresetId?.let { id ->
                ChemistryPresets.inorganicPresets.find { it.id == id }?.let { preset ->
                    _inorganicState.value = LabUiState.Success(preset.forMode(next), isPreset = true)
                }
            }
            activePhysicalPresetId?.let { id ->
                ChemistryPresets.physicalPresets.find { it.id == id }?.let { preset ->
                    _physicalState.value = LabUiState.Success(preset.forMode(next), isPreset = true)
                }
            }
            // Refresh welcome message if only welcome message is present
            _mentorState.update { state ->
                if (state.messages.size == 1 && !state.messages.first().isUser) {
                    state.copy(
                        messages = listOf(
                            buildWelcomeMessage(next, state.selectedClass, state.selectedChapter)
                        )
                    )
                } else {
                    state
                }
            }
        }
    }

    fun selectClassLevel(level: ClassLevel) {
        val firstChapter = NcertSyllabus.chaptersFor(level).first()
        _mentorState.update {
            it.copy(
                selectedClass = level,
                selectedChapter = firstChapter
            )
        }
    }

    fun selectChapter(chapter: String) {
        _mentorState.update { it.copy(selectedChapter = chapter) }
    }

    fun clearMentorError() {
        _mentorState.update { it.copy(errorMessage = null) }
    }

    fun clearChat() {
        chatHistory.clear()
        val state = _mentorState.value
        _mentorState.update {
            it.copy(
                messages = listOf(
                    buildWelcomeMessage(languageMode.value, state.selectedClass, state.selectedChapter)
                ),
                errorMessage = null,
                isSending = false
            )
        }
    }

    fun sendMentorMessage(promptText: String) {
        val clean = promptText.trim()
        if (clean.isEmpty() || _mentorState.value.isSending) return

        val currentMode = languageMode.value
        val currentClass = _mentorState.value.selectedClass
        val currentChapter = _mentorState.value.selectedChapter

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            rawText = ChemistryFormatter.format(clean),
            classLevel = currentClass,
            chapter = currentChapter,
            languageMode = currentMode
        )

        _mentorState.update {
            it.copy(
                messages = it.messages + userMsg,
                isSending = true,
                streamingChars = 0,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val (structured, rawJson) = aiRepo.askMentor(
                    question = clean,
                    classLevel = currentClass,
                    chapter = currentChapter,
                    languageMode = currentMode,
                    history = chatHistory.toList(),
                    onStreamProgress = { chars ->
                        _mentorState.update { it.copy(streamingChars = chars) }
                    }
                )
                chatHistory.add(content("user") { text(clean) })
                chatHistory.add(content("model") { text(rawJson) })

                val botMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    rawText = structured.toCopyableText(),
                    structured = structured,
                    classLevel = currentClass,
                    chapter = currentChapter,
                    languageMode = currentMode
                )
                _mentorState.update {
                    it.copy(
                        messages = it.messages + botMsg,
                        isSending = false,
                        streamingChars = 0
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mentor request timed out", e)
                _mentorState.update {
                    it.copy(
                        isSending = false,
                        errorMessage = "Request timed out while waiting for Gemini. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mentor request failed", e)
                _mentorState.update {
                    it.copy(
                        isSending = false,
                        errorMessage = e.localizedMessage ?: "Failed to reach Satish Sir AI Mentor."
                    )
                }
            }
        }
    }

    fun selectOrganicPreset(presetId: String) {
        val preset = ChemistryPresets.organicPresets.find { it.id == presetId } ?: return
        activeOrganicPresetId = presetId
        _organicState.value = LabUiState.Success(preset.forMode(languageMode.value), isPreset = true)
    }

    fun predictCustomOrganicReaction(reactant: String, reagent: String) {
        val r1 = reactant.trim()
        val r2 = reagent.trim()
        if (r1.isEmpty() || r2.isEmpty()) {
            _organicState.value = LabUiState.Error("Please enter both a reactant and a reagent.")
            return
        }
        activeOrganicPresetId = null
        _organicState.value = LabUiState.Loading()
        viewModelScope.launch {
            try {
                val result = aiRepo.predictOrganicReaction(
                    reactant = r1,
                    reagent = r2,
                    languageMode = languageMode.value,
                    onStreamProgress = { chars ->
                        _organicState.value = LabUiState.Loading(chars)
                    }
                )
                _organicState.value = LabUiState.Success(result, isPreset = false)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Organic prediction timed out", e)
                _organicState.value = LabUiState.Error("Prediction timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Organic prediction failed", e)
                _organicState.value = LabUiState.Error(e.localizedMessage ?: "Reaction prediction failed.")
            }
        }
    }

    fun selectInorganicPreset(presetId: String) {
        val preset = ChemistryPresets.inorganicPresets.find { it.id == presetId } ?: return
        activeInorganicPresetId = presetId
        _inorganicState.value = LabUiState.Success(preset.forMode(languageMode.value), isPreset = true)
    }

    fun analyzeCustomInorganicSpecies(species: String) {
        val clean = species.trim()
        if (clean.isEmpty()) {
            _inorganicState.value = LabUiState.Error("Please enter a molecule or coordination complex (e.g., SF₆ or [Co(NH₃)₆]³⁺).")
            return
        }
        activeInorganicPresetId = null
        _inorganicState.value = LabUiState.Loading()
        viewModelScope.launch {
            try {
                val result = aiRepo.analyzeInorganicSpecies(
                    species = clean,
                    languageMode = languageMode.value,
                    onStreamProgress = { chars ->
                        _inorganicState.value = LabUiState.Loading(chars)
                    }
                )
                _inorganicState.value = LabUiState.Success(result, isPreset = false)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Inorganic analysis timed out", e)
                _inorganicState.value = LabUiState.Error("Analysis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Inorganic analysis failed", e)
                _inorganicState.value = LabUiState.Error(e.localizedMessage ?: "Species analysis failed.")
            }
        }
    }

    fun selectPhysicalPreset(presetId: String) {
        val preset = ChemistryPresets.physicalPresets.find { it.id == presetId } ?: return
        activePhysicalPresetId = presetId
        _physicalState.value = LabUiState.Success(preset.forMode(languageMode.value), isPreset = true)
    }

    fun solveCustomPhysicalNumerical(problemText: String) {
        val clean = problemText.trim()
        if (clean.isEmpty()) {
            _physicalState.value = LabUiState.Error("Please enter a Physical Chemistry numerical to solve.")
            return
        }
        activePhysicalPresetId = null
        _physicalState.value = LabUiState.Loading()
        viewModelScope.launch {
            try {
                val result = aiRepo.solvePhysicalNumerical(
                    problemText = clean,
                    languageMode = languageMode.value,
                    onStreamProgress = { chars ->
                        _physicalState.value = LabUiState.Loading(chars)
                    }
                )
                _physicalState.value = LabUiState.Success(result, isPreset = false)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Physical numerical timed out", e)
                _physicalState.value = LabUiState.Error("Solver timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Physical numerical failed", e)
                _physicalState.value = LabUiState.Error(e.localizedMessage ?: "Numerical solver failed.")
            }
        }
    }

    fun solveKineticsLocally(rateConstantStr: String, r0Str: String, rtStr: String) {
        val k = rateConstantStr.toDoubleOrNull()
        val r0 = r0Str.toDoubleOrNull()
        val rt = rtStr.toDoubleOrNull()
        if (k == null || k <= 0.0 || r0 == null || r0 <= 0.0 || rt == null || rt <= 0.0 || rt > r0) {
            _physicalState.value = LabUiState.Error("Enter valid positive numbers with [R]₀ ≥ [R]ₜ > 0 and k > 0.")
            return
        }
        activePhysicalPresetId = null
        val tHalf = 0.693 / k
        val ratio = r0 / rt
        val logRatio = log10(ratio)
        val time = (2.303 / k) * logRatio
        val isHinglish = languageMode.value == LanguageMode.HINGLISH_DEVANAGARI

        val result = PhysicalAnalysisResult(
            topic = "First-Order Kinetics Calculator",
            formulaUsed = "t₁/₂ = 0.693 / k   &   t = (2.303 / k) × log₁₀([R]₀ / [R]ₜ)",
            stepByStepSolution = listOf(
                "Step 1: t₁/₂ = 0.693 / ${formatNum(k)} = ${formatNum(tHalf)} time units",
                "Step 2: [R]₀ / [R]ₜ = ${formatNum(r0)} / ${formatNum(rt)} = ${formatNum(ratio)}",
                "Step 3: log₁₀(${formatNum(ratio)}) = ${formatNum(logRatio)}",
                "Step 4: t = (2.303 / ${formatNum(k)}) × ${formatNum(logRatio)} = ${formatNum(time)} time units"
            ),
            finalResult = "t = ${formatNum(time)} s⁻¹-units | t₁/₂ = ${formatNum(tHalf)}",
            explanation = StructuredExplanation(
                goldenTrick = if (isHinglish) {
                    "सतीश सर की Golden Trick: log₁₀(2) = 0.3010 और log₁₀(3) = 0.4771 हमेशा याद रखो; t₇₅% = 2 × t₁/₂ और t₉₉.₉% ≈ 10 × t₁/₂!"
                } else {
                    "Memorize log₁₀(2) = 0.3010 and log₁₀(3) = 0.4771. For quick checks: t₇₅% = 2 × t₁/₂ and t₉₉.₉% ≈ 10 × t₁/₂."
                },
                conceptAndLogic = if (isHinglish) {
                    "First-order reaction में half-life (t₁/₂) प्रारंभिक concentration [R]₀ से independent होती है और rate constant k की unit केवल time⁻¹ होती है।"
                } else {
                    "For a first-order reaction, half-life is independent of [R]₀, and the rate constant k carries units of time⁻¹."
                },
                examExample = "t₁/₂ = ${formatNum(tHalf)} ➔ t₇₅% = ${formatNum(2 * tHalf)} | t₉₉.₉% ≈ ${formatNum(10 * tHalf)}",
                practiceQuestion = if (isHinglish) {
                    "यदि k = 0.0693 min⁻¹ हो, तो reaction के 75% पूरा होने में कितना समय लगेगा?"
                } else {
                    "If k = 0.0693 min⁻¹, how long does 75% completion take?"
                },
                practiceAnswerHint = "t₁/₂ = 10 min ➔ t₇₅% = 2 × 10 = 20 minutes."
            )
        )
        _physicalState.value = LabUiState.Success(result, isPreset = false)
    }

    fun solveMolarityLocally(massGStr: String, molarMassStr: String, volumeMlStr: String) {
        val w = massGStr.toDoubleOrNull()
        val mm = molarMassStr.toDoubleOrNull()
        val vol = volumeMlStr.toDoubleOrNull()
        if (w == null || w < 0.0 || mm == null || mm <= 0.0 || vol == null || vol <= 0.0) {
            _physicalState.value = LabUiState.Error("Enter valid positive values for mass (g), molar mass (g/mol), and volume (mL).")
            return
        }
        activePhysicalPresetId = null
        val moles = w / mm
        val molarity = (moles * 1000.0) / vol
        val isHinglish = languageMode.value == LanguageMode.HINGLISH_DEVANAGARI

        val result = PhysicalAnalysisResult(
            topic = "Molarity Calculator",
            formulaUsed = "M = (w × 1000) / (M_solute × V_mL)",
            stepByStepSolution = listOf(
                "Step 1: Moles of solute n = ${formatNum(w)} / ${formatNum(mm)} = ${formatNum(moles)} mol",
                "Step 2: Volume in Litres = ${formatNum(vol)} / 1000 = ${formatNum(vol / 1000.0)} L",
                "Step 3: Molarity M = ${formatNum(moles)} / ${formatNum(vol / 1000.0)} = ${formatNum(molarity)} M"
            ),
            finalResult = "Molarity = ${formatNum(molarity)} mol L⁻¹ (M)",
            explanation = StructuredExplanation(
                goldenTrick = if (isHinglish) {
                    "सतीश सर की Dilution Trick: पानी मिलाने पर moles नहीं बदलते, इसलिए सीधे M₁V₁ = M₂V₂ लगाओ! Density दी हो तो M = (10 × %w/w × d) / M_solute।"
                } else {
                    "Dilution Shortcut: Moles stay constant on adding water, so use M₁V₁ = M₂V₂! For %w/w & density d, use M = (10 × %w/w × d) / M_solute."
                },
                conceptAndLogic = if (isHinglish) {
                    "Molarity volume-dependent है, इसलिए temperature बढ़ाने पर volume बढ़ने से Molarity घटती है।"
                } else {
                    "Molarity depends on solution volume, so it decreases slightly as temperature rises due to thermal expansion."
                },
                examExample = "Diluting 100 mL of ${formatNum(molarity)} M solution to 500 mL gives M₂ = ${formatNum(molarity / 5.0)} M.",
                practiceQuestion = if (isHinglish) {
                    "इस solution को 4× dilute करने के लिए 100 mL में कितना पानी मिलाना होगा?"
                } else {
                    "How much water must be added to 100 mL of this solution to dilute it 4×?"
                },
                practiceAnswerHint = "Final volume = 400 mL ➔ Add 300 mL water."
            )
        )
        _physicalState.value = LabUiState.Success(result, isPreset = false)
    }

    fun solvePhLocally(hPlusConcStr: String, isOhInput: Boolean) {
        val c = hPlusConcStr.toDoubleOrNull()
        if (c == null || c <= 0.0) {
            _physicalState.value = LabUiState.Error("Enter a valid positive molarity (e.g., 0.001 or 1e-4).")
            return
        }
        activePhysicalPresetId = null
        val isExtremeAcidTrap = !isOhInput && c < 1e-6
        val isExtremeBaseTrap = isOhInput && c < 1e-6
        val effectiveC = when {
            isExtremeAcidTrap -> {
                val x = (-c + kotlin.math.sqrt(c * c + 4e-14)) / 2.0
                c + x
            }
            isExtremeBaseTrap -> {
                val x = (-c + kotlin.math.sqrt(c * c + 4e-14)) / 2.0
                c + x
            }
            else -> c
        }
        val pH = if (!isOhInput) -log10(effectiveC) else 14.0 + log10(effectiveC)
        val pOH = 14.0 - pH
        val isHinglish = languageMode.value == LanguageMode.HINGLISH_DEVANAGARI

        val result = PhysicalAnalysisResult(
            topic = "pH & pOH Calculator (298 K)",
            formulaUsed = "pH = -log₁₀[H⁺],  pOH = -log₁₀[OH⁻],  pH + pOH = 14",
            stepByStepSolution = listOf(
                if (isOhInput) "Step 1: Input [OH⁻] = $hPlusConcStr M" else "Step 1: Input [H⁺] = $hPlusConcStr M",
                if (isExtremeAcidTrap || isExtremeBaseTrap) {
                    "Step 2: Concentration ≤ 10⁻⁶ M — included water auto-ionization (Kw = 10⁻¹⁴)!"
                } else {
                    "Step 2: Direct log evaluation at 298 K (Kw = 10⁻¹⁴)."
                },
                "Step 3: pH = ${formatNum(pH)}  |  pOH = ${formatNum(pOH)}"
            ),
            finalResult = "pH = ${formatNum(pH)} | pOH = ${formatNum(pOH)}",
            explanation = StructuredExplanation(
                goldenTrick = if (isHinglish) {
                    "सतीश सर की Fast Log Trick: यदि [H⁺] = a × 10⁻ᵇ हो, तो pH = b - log₁₀(a)! जैसे 2 × 10⁻⁴ M के लिए pH = 4 - 0.30 = 3.70!"
                } else {
                    "Fast Log Trick: For [H⁺] = a × 10⁻ᵇ, pH = b - log₁₀(a)! E.g., 2 × 10⁻⁴ M gives pH = 4 - 0.30 = 3.70."
                },
                conceptAndLogic = if (isHinglish) {
                    "298 K पर शुद्ध पानी में [H⁺] = 10⁻⁷ M होता है। यदि acid की concentration बहुत कम (≤ 10⁻⁶ M) हो, तो पानी के H⁺ जोड़ने पर ही सही pH (< 7) मिलता है।"
                } else {
                    "At 298 K, Kw = 10⁻¹⁴. For very dilute strong acids/bases (≤ 10⁻⁶ M), water auto-ionization keeps acids below pH 7 and bases above pH 7."
                },
                examExample = "10⁻³ M H₂SO₄ (dibasic!) gives [H⁺] = 2 × 10⁻³ M ➔ pH = 3 - log₁₀(2) = 2.70.",
                practiceQuestion = if (isHinglish) {
                    "0.005 M Ba(OH)₂ solution (298 K) का pH कितना होगा?"
                } else {
                    "What is the pH of a 0.005 M Ba(OH)₂ solution at 298 K?"
                },
                practiceAnswerHint = "[OH⁻] = 2 × 0.005 = 10⁻² M ➔ pOH = 2 ➔ pH = 12."
            )
        )
        _physicalState.value = LabUiState.Success(result, isPreset = false)
    }

    private fun formatNum(value: Double): String {
        return String.format(java.util.Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
    }

    private fun buildWelcomeMessage(
        mode: LanguageMode,
        classLevel: ClassLevel,
        chapter: String
    ): ChatMessage {
        val structured = if (mode == LanguageMode.HINGLISH_DEVANAGARI) {
            StructuredExplanation(
                goldenTrick = "नमस्ते बच्चों! मैं हूँ सतीश सर। ऊपर Class और Chapter चुनें या नीचे Quick Chips दबाएँ — हर concept मिलेगा मेरी Golden Trick के साथ!",
                conceptAndLogic = "आप मुझसे कोई भी NCERT concept, Organic mechanism, Inorganic exception या Physical numerical पूछ सकते हैं।",
                examExample = "उदाहरण के लिए पूछें: 'alc. KOH और aq. KOH में क्या अंतर है?' या '[Fe(CN)₆]³⁻ का hybridization और magnetic moment निकालें'।",
                practiceQuestion = "तैयार हैं? अपनी तैयारी चेक करने के लिए ऊपर '⚡ Golden Tricks' या '🎯 Top 5 VVI Questions' पर टैप करें!",
                practiceAnswerHint = "देवनागरी Hinglish और English के बीच कभी भी header के pill button से switch करें।"
            )
        } else {
            StructuredExplanation(
                goldenTrick = "Welcome! Select your Class (11th / 12th) and NCERT Chapter above, or tap a Quick Chip below to unlock Satish Sir's Golden Tricks!",
                conceptAndLogic = "Ask any Board, NEET, or JEE chemistry doubt—every reply is organized into 4 exam-ready cards: Golden Trick, Concept & Logic, Exam Example, and Practice Check.",
                examExample = "Try asking: 'Explain SN1 vs SN2 stereochemistry' or 'Compare [Fe(CN)₆]³⁻ and [FeF₆]³⁻ magnetic moments'.",
                practiceQuestion = "Ready to boost your score? Tap '⚡ Golden Tricks' or '🎯 Top 5 VVI Questions' to start!",
                practiceAnswerHint = "Switch between English and देवनागरी Hinglish anytime from the top header."
            )
        }
        return ChatMessage(
            id = "welcome",
            isUser = false,
            rawText = structured.toCopyableText(),
            structured = structured,
            classLevel = classLevel,
            chapter = chapter,
            languageMode = mode
        )
    }
}
