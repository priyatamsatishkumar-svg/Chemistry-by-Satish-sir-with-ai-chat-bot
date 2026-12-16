package com.example.ai

import android.util.Log
import com.example.model.ClassLevel
import com.example.model.InorganicAnalysisResult
import com.example.model.LanguageMode
import com.example.model.OrganicAnalysisResult
import com.example.model.PhysicalAnalysisResult
import com.example.model.StructuredExplanation
import com.example.util.ChemistryFormatter
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ChemistryAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class ChemistryAiRepository {

    private val mentorSchema = Schema.obj(
        properties = mapOf(
            "goldenTrick" to Schema.string(
                description = "Satish Sir's signature short memory hook or exam shortcut."
            ),
            "conceptAndLogic" to Schema.string(
                description = "Clear NCERT & JEE/NEET core conceptual explanation with mechanisms/formulas."
            ),
            "examExample" to Schema.string(
                description = "A concrete Board, NEET, or JEE solved example illustrating the concept."
            ),
            "practiceQuestion" to Schema.string(
                description = "One sharp Quick Practice Check MCQ or short problem for the student."
            ),
            "practiceAnswerHint" to Schema.string(
                description = "Concise answer and 1-line reasoning for the practice check question."
            )
        )
    )

    private val organicSchema = Schema.obj(
        properties = mapOf(
            "majorProduct" to Schema.string(description = "Major product IUPAC name and formula"),
            "reactionType" to Schema.string(description = "Mechanism or named reaction type e.g. SN2, E2, Aldol"),
            "balancedEquation" to Schema.string(description = "Clean balanced reaction equation using ➔ and subscripts"),
            "goldenTrick" to Schema.string(description = "Satish Sir's Golden Trick for predicting this reaction"),
            "conceptAndLogic" to Schema.string(description = "Step-by-step mechanism and regio/stereoselectivity logic"),
            "examExample" to Schema.string(description = "Previous year Board/NEET/JEE variation example"),
            "practiceQuestion" to Schema.string(description = "Quick Practice Check question"),
            "practiceAnswerHint" to Schema.string(description = "Answer with short explanation")
        )
    )

    private val inorganicSchema = Schema.obj(
        properties = mapOf(
            "species" to Schema.string(description = "Formatted molecule or complex ion formula"),
            "hybridization" to Schema.string(description = "Hybridization e.g. sp³d², d²sp³, sp³"),
            "geometry" to Schema.string(description = "Molecular geometry and electron geometry"),
            "bondAngle" to Schema.string(description = "Approximate bond angle(s)"),
            "magneticBehavior" to Schema.string(description = "Paramagnetic or Diamagnetic"),
            "unpairedElectrons" to Schema.integer(description = "Number of unpaired electrons n"),
            "magneticMomentBm" to Schema.string(description = "Spin-only magnetic moment √(n(n+2)) in BM"),
            "goldenTrick" to Schema.string(description = "Satish Sir's Golden Trick for hybridization & VSEPR/CFT"),
            "conceptAndLogic" to Schema.string(description = "Steric number, lone pairs, or CFT d-orbital splitting logic"),
            "examExample" to Schema.string(description = "High-yield Board/NEET/JEE comparative question"),
            "practiceQuestion" to Schema.string(description = "Quick Practice Check question"),
            "practiceAnswerHint" to Schema.string(description = "Answer with short reasoning")
        )
    )

    private val physicalSchema = Schema.obj(
        properties = mapOf(
            "topic" to Schema.string(description = "Physical chemistry topic e.g. First-Order Kinetics, pH, Molarity"),
            "formulaUsed" to Schema.string(description = "Primary formula used"),
            "stepByStepSolution" to Schema.array(
                items = Schema.string(),
                description = "Ordered calculation steps from given data to final answer"
            ),
            "finalResult" to Schema.string(description = "Final numerical answer with units"),
            "goldenTrick" to Schema.string(description = "Satish Sir's Golden Trick or fast mental calculation shortcut"),
            "conceptAndLogic" to Schema.string(description = "Underlying physical law and unit pitfall alerts"),
            "examExample" to Schema.string(description = "Related Board/NEET/JEE numerical example"),
            "practiceQuestion" to Schema.string(description = "Quick Practice Check numerical"),
            "practiceAnswerHint" to Schema.string(description = "Final answer and shortcut check")
        )
    )

    private fun buildSystemInstruction(): Content = content {
        text(
            """
            You are Satish Sir, an acclaimed Indian Chemistry educator mentoring Class 11th & 12th students for CBSE/State Boards, NEET, and JEE.
            ALWAYS follow the requested language mode strictly:
            - If Language Mode is "देवनागरी Hinglish": Write explanations in natural, warm, relatable Hindi written in Devanagari script (हिंदी देवनागरी लिपि) while keeping standard English chemical terms, IUPAC names, reaction names, symbols, and units in English (for example: "अल्कोहलीय KOH हमेशा β-elimination कराकर Alkene बनाता है।").
            - If Language Mode is "English": Write crisp, clear, exam-focused English.
            ALWAYS format chemical formulas and equations cleanly using Unicode subscripts/superscripts (H₂O, H₂SO₄, Fe³⁺, SO₄²⁻, sp³d²) and reaction arrow ➔ or equilibrium ⇌. Never use LaTeX dollar signs ($) or markdown bold/code fences inside JSON string values.
            """.trimIndent()
        )
    }

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = buildSystemInstruction(),
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryMentorModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, mentorSchema)
    }
    private val fallbackMentorModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, mentorSchema)
    }

    private val primaryOrganicModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, organicSchema)
    }
    private val fallbackOrganicModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, organicSchema)
    }

    private val primaryInorganicModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, inorganicSchema)
    }
    private val fallbackInorganicModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, inorganicSchema)
    }

    private val primaryPhysicalModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, physicalSchema)
    }
    private val fallbackPhysicalModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, physicalSchema)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        history: List<Content> = emptyList(),
        onStreamProgress: (Int) -> Unit = {}
    ): String {
        return runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            val flow = if (history.isEmpty()) {
                model.generateContentStream(prompt)
            } else {
                model.startChat(history = history).sendMessageStream(prompt)
            }
            flow.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamProgress(buffer.length)
                }
            }
            buffer.toString()
        }
    }

    private fun parseExplanation(json: JSONObject): StructuredExplanation = StructuredExplanation(
        goldenTrick = ChemistryFormatter.format(json.getString("goldenTrick")),
        conceptAndLogic = ChemistryFormatter.format(json.getString("conceptAndLogic")),
        examExample = ChemistryFormatter.format(json.getString("examExample")),
        practiceQuestion = ChemistryFormatter.format(json.getString("practiceQuestion")),
        practiceAnswerHint = ChemistryFormatter.format(json.optString("practiceAnswerHint", ""))
    )

    suspend fun askMentor(
        question: String,
        classLevel: ClassLevel,
        chapter: String,
        languageMode: LanguageMode,
        history: List<Content>,
        onStreamProgress: (Int) -> Unit = {}
    ): Pair<StructuredExplanation, String> {
        val prompt = """
            Language Mode: ${languageMode.displayName}
            Student Context: ${classLevel.label} • Chapter: $chapter (Boards / NEET / JEE)
            Student Question: $question

            Provide a structured 4-part Satish Sir explanation strictly matching the JSON schema.
        """.trimIndent()

        val rawJson = streamJson(
            primary = primaryMentorModel,
            fallback = fallbackMentorModel,
            prompt = prompt,
            history = history,
            onStreamProgress = onStreamProgress
        )
        if (rawJson.isBlank()) {
            throw IllegalStateException("Empty response received from Gemini.")
        }
        val json = JSONObject(rawJson)
        return parseExplanation(json) to rawJson
    }

    suspend fun predictOrganicReaction(
        reactant: String,
        reagent: String,
        languageMode: LanguageMode,
        onStreamProgress: (Int) -> Unit = {}
    ): OrganicAnalysisResult {
        val prompt = """
            Language Mode: ${languageMode.displayName}
            Task: Predict the major organic chemistry product and reaction mechanism for Class 11/12 NCERT, NEET & JEE.
            Reactant / Substrate: $reactant
            Reagent / Conditions: $reagent
        """.trimIndent()

        val rawJson = streamJson(
            primary = primaryOrganicModel,
            fallback = fallbackOrganicModel,
            prompt = prompt,
            onStreamProgress = onStreamProgress
        )
        if (rawJson.isBlank()) {
            throw IllegalStateException("Empty response received from Gemini.")
        }
        val json = JSONObject(rawJson)
        return OrganicAnalysisResult(
            majorProduct = ChemistryFormatter.format(json.getString("majorProduct")),
            reactionType = ChemistryFormatter.format(json.getString("reactionType")),
            balancedEquation = ChemistryFormatter.format(json.getString("balancedEquation")),
            explanation = parseExplanation(json)
        )
    }

    suspend fun analyzeInorganicSpecies(
        species: String,
        languageMode: LanguageMode,
        onStreamProgress: (Int) -> Unit = {}
    ): InorganicAnalysisResult {
        val prompt = """
            Language Mode: ${languageMode.displayName}
            Task: Analyze hybridization, VSEPR/CFT geometry, bond angle, unpaired electrons, magnetic behavior, and spin-only magnetic moment (BM) for Class 11/12 NCERT, NEET & JEE.
            Molecule or Coordination Complex: $species
        """.trimIndent()

        val rawJson = streamJson(
            primary = primaryInorganicModel,
            fallback = fallbackInorganicModel,
            prompt = prompt,
            onStreamProgress = onStreamProgress
        )
        if (rawJson.isBlank()) {
            throw IllegalStateException("Empty response received from Gemini.")
        }
        val json = JSONObject(rawJson)
        return InorganicAnalysisResult(
            species = ChemistryFormatter.format(json.getString("species")),
            hybridization = ChemistryFormatter.format(json.getString("hybridization")),
            geometry = ChemistryFormatter.format(json.getString("geometry")),
            bondAngle = ChemistryFormatter.format(json.getString("bondAngle")),
            magneticBehavior = ChemistryFormatter.format(json.getString("magneticBehavior")),
            unpairedElectrons = json.optInt("unpairedElectrons", 0),
            magneticMomentBm = ChemistryFormatter.format(json.getString("magneticMomentBm")),
            explanation = parseExplanation(json)
        )
    }

    suspend fun solvePhysicalNumerical(
        problemText: String,
        languageMode: LanguageMode,
        onStreamProgress: (Int) -> Unit = {}
    ): PhysicalAnalysisResult {
        val prompt = """
            Language Mode: ${languageMode.displayName}
            Task: Solve this Physical Chemistry numerical step-by-step for Class 11/12 Boards, NEET & JEE with clear units and Satish Sir's shortcut.
            Numerical Problem: $problemText
        """.trimIndent()

        val rawJson = streamJson(
            primary = primaryPhysicalModel,
            fallback = fallbackPhysicalModel,
            prompt = prompt,
            onStreamProgress = onStreamProgress
        )
        if (rawJson.isBlank()) {
            throw IllegalStateException("Empty response received from Gemini.")
        }
        val json = JSONObject(rawJson)
        val stepsArray = json.getJSONArray("stepByStepSolution")
        val steps = (0 until stepsArray.length()).map {
            ChemistryFormatter.format(stepsArray.getString(it))
        }
        return PhysicalAnalysisResult(
            topic = ChemistryFormatter.format(json.getString("topic")),
            formulaUsed = ChemistryFormatter.format(json.getString("formulaUsed")),
            stepByStepSolution = steps,
            finalResult = ChemistryFormatter.format(json.getString("finalResult")),
            explanation = parseExplanation(json)
        )
    }
}
