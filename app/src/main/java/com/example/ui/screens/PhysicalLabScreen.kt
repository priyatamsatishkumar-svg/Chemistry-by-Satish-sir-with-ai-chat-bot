package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ChemistryPresets
import com.example.model.LanguageMode
import com.example.model.PhysicalAnalysisResult
import com.example.ui.components.StructuredExplanationCards
import com.example.ui.theme.EmeraldLab
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.RoseErrorSoft
import com.example.ui.theme.RoyalBlue
import com.example.util.ChemistryFormatter
import com.example.viewmodel.LabUiState
import com.example.viewmodel.PhysicalCalculatorMode

@Composable
fun PhysicalLabScreen(
    uiState: LabUiState<PhysicalAnalysisResult>,
    languageMode: LanguageMode,
    isDarkMode: Boolean,
    onSelectPreset: (String) -> Unit,
    onSolveCustomNumerical: (String) -> Unit,
    onComputeKinetics: (String, String, String) -> Unit,
    onComputeMolarity: (String, String, String) -> Unit,
    onComputePh: (String, Boolean) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var calcMode by rememberSaveable { mutableStateOf(PhysicalCalculatorMode.KINETICS) }
    var selectedPresetId by rememberSaveable { mutableStateOf(ChemistryPresets.physicalPresets.first().id) }

    // Kinetics inputs
    var rateK by rememberSaveable { mutableStateOf("0.0693") }
    var initialR0 by rememberSaveable { mutableStateOf("100") }
    var finalRt by rememberSaveable { mutableStateOf("25") }

    // Molarity inputs
    var soluteMass by rememberSaveable { mutableStateOf("4.0") }
    var molarMass by rememberSaveable { mutableStateOf("40.0") }
    var volumeMl by rememberSaveable { mutableStateOf("250") }

    // pH inputs
    var ionConc by rememberSaveable { mutableStateOf("1e-3") }
    var isOhBase by rememberSaveable { mutableStateOf(false) }

    // Custom AI numerical input
    var customProblem by rememberSaveable {
        mutableStateOf("Calculate the EMF of a Zn | Zn²⁺ (0.1 M) || Cu²⁺ (0.01 M) | Cu cell at 298 K given E°cell = 1.10 V.")
    }

    val isHinglish = languageMode == LanguageMode.HINGLISH_DEVANAGARI

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Physical Chemistry Lab",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHinglish) {
                                "Kinetics, Molarity/pH Calculators और Step-by-Step Numerical Solver"
                            } else {
                                "Kinetics, Molarity & pH Calculators + AI Numerical Solver"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // NCERT Presets
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isHinglish) "NCERT Numerical Presets" else "Popular NCERT Numericals",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ChemistryPresets.physicalPresets, key = { it.id }) { preset ->
                        FilterChip(
                            selected = selectedPresetId == preset.id && uiState is LabUiState.Success && uiState.isPreset,
                            onClick = {
                                selectedPresetId = preset.id
                                onSelectPreset(preset.id)
                            },
                            label = {
                                Column {
                                    Text(
                                        text = preset.badgeTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            modifier = Modifier.testTag("physical_preset_${preset.id}")
                        )
                    }
                }
            }
        }

        // Interactive Quick Calculators Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHinglish) "Interactive Formula Calculators" else "Interactive Quick Calculators",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PhysicalCalculatorMode.entries) { mode ->
                            FilterChip(
                                selected = calcMode == mode,
                                onClick = { calcMode = mode },
                                label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("calc_mode_${mode.name}")
                            )
                        }
                    }

                    when (calcMode) {
                        PhysicalCalculatorMode.KINETICS -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = rateK,
                                    onValueChange = { rateK = it },
                                    label = { Text("k (time⁻¹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = initialR0,
                                    onValueChange = { initialR0 = it },
                                    label = { Text("[R]₀") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = finalRt,
                                    onValueChange = { finalRt = it },
                                    label = { Text("[R]ₜ") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Button(
                                onClick = { onComputeKinetics(rateK, initialR0, finalRt) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLab, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("compute_kinetics_button")
                            ) {
                                Text("Calculate t & t₁/₂", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        PhysicalCalculatorMode.MOLARITY -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = soluteMass,
                                    onValueChange = { soluteMass = it },
                                    label = { Text("Mass w (g)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = molarMass,
                                    onValueChange = { molarMass = it },
                                    label = { Text("M (g/mol)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = volumeMl,
                                    onValueChange = { volumeMl = it },
                                    label = { Text("Vol (mL)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Button(
                                onClick = { onComputeMolarity(soluteMass, molarMass, volumeMl) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLab, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("compute_molarity_button")
                            ) {
                                Text("Calculate Molarity", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        PhysicalCalculatorMode.PH_SCALE -> {
                            OutlinedTextField(
                                value = ionConc,
                                onValueChange = { ionConc = it },
                                label = {
                                    Text(if (isOhBase) "[OH⁻] Concentration (mol/L, e.g. 1e-4)" else "[H⁺] Concentration (mol/L, e.g. 1e-8)")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isOhBase) "Input is Base [OH⁻]" else "Input is Acid [H⁺]",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Switch(
                                    checked = isOhBase,
                                    onCheckedChange = { isOhBase = it }
                                )
                            }
                            Button(
                                onClick = { onComputePh(ionConc, isOhBase) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLab, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("compute_ph_button")
                            ) {
                                Text("Calculate pH & pOH", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Custom AI Step-by-Step Numerical Solver
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHinglish) "Custom AI Numerical Solver (कोई भी सवाल लिखें)" else "Custom AI Step-by-Step Numerical Solver",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = customProblem,
                        onValueChange = { customProblem = it },
                        label = { Text("Paste any Electrochemistry, Solutions, Equilibrium or Kinetics problem") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("physical_numerical_input")
                    )
                    Button(
                        onClick = { onSolveCustomNumerical(customProblem) },
                        enabled = uiState !is LabUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("physical_solve_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHinglish) "Step-by-Step Solve करें (Gemini AI)" else "Solve Step-by-Step",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Output Section
        when (uiState) {
            is LabUiState.Idle -> Unit
            is LabUiState.Loading -> {
                item {
                    OutlinedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                            Column {
                                Text(
                                    text = if (isHinglish) "सतीश सर Numerical Step-by-Step हल कर रहे हैं..." else "Solving numerical step-by-step...",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (uiState.charsReceived > 0) {
                                    Text(
                                        text = "Streaming (${uiState.charsReceived} chars)...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            is LabUiState.Error -> {
                item {
                    Surface(
                        color = if (isDarkMode) RoseError.copy(alpha = 0.2f) else RoseErrorSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, RoseError.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = RoseError)
                            Text(uiState.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            is LabUiState.Success -> {
                val data = uiState.data
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = data.topic,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Formula Used",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = ChemistryFormatter.toAnnotatedFormula(data.formulaUsed),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RoyalBlue
                                    )
                                }
                            }
                            data.stepByStepSolution.forEach { step ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = ChemistryFormatter.toAnnotatedFormula(step),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldLab.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, EmeraldLab.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = ChemistryFormatter.toAnnotatedFormula("Final Answer: ${data.finalResult}"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldLab,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    StructuredExplanationCards(
                        explanation = data.explanation,
                        languageMode = languageMode,
                        isDarkMode = isDarkMode,
                        onCopyClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val text = "${data.topic}\nFormula: ${data.formulaUsed}\n${data.stepByStepSolution.joinToString("\n")}\nFinal Answer: ${data.finalResult}\n\n${data.explanation.toCopyableText()}"
                            clipboard.setPrimaryClip(ClipData.newPlainText("Physical Solution", text))
                            onShowToast(if (isHinglish) "Solution कॉपी हो गया!" else "Solution copied!")
                        }
                    )
                }
            }
        }
    }
}
