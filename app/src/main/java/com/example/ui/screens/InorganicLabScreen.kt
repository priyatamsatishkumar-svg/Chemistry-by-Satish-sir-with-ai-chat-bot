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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Hub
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
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.unit.dp
import com.example.data.ChemistryPresets
import com.example.model.InorganicAnalysisResult
import com.example.model.LanguageMode
import com.example.ui.components.StructuredExplanationCards
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldLab
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.RoseErrorSoft
import com.example.ui.theme.RoyalBlue
import com.example.util.ChemistryFormatter
import com.example.viewmodel.LabUiState

@Composable
fun InorganicLabScreen(
    uiState: LabUiState<InorganicAnalysisResult>,
    languageMode: LanguageMode,
    isDarkMode: Boolean,
    onSelectPreset: (String) -> Unit,
    onAnalyzeCustom: (String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var speciesInput by rememberSaveable { mutableStateOf("[Co(NH₃)₆]³⁺") }
    var selectedPresetId by rememberSaveable { mutableStateOf(ChemistryPresets.inorganicPresets.first().id) }
    val isHinglish = languageMode == LanguageMode.HINGLISH_DEVANAGARI

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Section Header Card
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
                            imageVector = Icons.Filled.Hub,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Inorganic Structure & CFT Lab",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHinglish) {
                                "Hybridization, VSEPR Geometry और Spin-Only Magnetic Moment (μ)"
                            } else {
                                "Hybridization, Geometry, Bond Angle & Magnetic Moment (μ)"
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
                    text = if (isHinglish) "महत्वपूर्ण NCERT Presets" else "High-Yield NCERT Presets",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ChemistryPresets.inorganicPresets, key = { it.id }) { preset ->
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
                            modifier = Modifier.testTag("inorganic_preset_${preset.id}")
                        )
                    }
                }
            }
        }

        // Custom Analyzer Input Card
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
                        text = if (isHinglish) "कोई भी Molecule या Complex जाँचें" else "Custom Species Analyzer",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = speciesInput,
                        onValueChange = { speciesInput = it },
                        label = { Text("Molecule or Complex Ion (e.g., ClF₃, XeOF₄, [Fe(H₂O)₆]²⁺)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inorganic_species_input")
                    )
                    // Quick Symbol Helper Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val samples = listOf("ClF₃", "BrF₅", "IF₇", "[FeF₆]³⁻", "[CoF₆]³⁻", "XeOF₄")
                        items(samples) { sample ->
                            SuggestionChip(
                                onClick = { speciesInput = sample },
                                label = { Text(sample, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Button(
                        onClick = { onAnalyzeCustom(speciesInput) },
                        enabled = uiState !is LabUiState.Loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("inorganic_analyze_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHinglish) "Geometry & μ Analyze करें" else "Analyze Hybridization & μ",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Result Display
        when (uiState) {
            is LabUiState.Idle -> Unit
            is LabUiState.Loading -> {
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                            Column {
                                Text(
                                    text = if (isHinglish) "Hybridization और Magnetic Moment निकाल रहे हैं..." else "Computing VSEPR / CFT & magnetic moment...",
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
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ChemistryFormatter.toAnnotatedFormula(data.species),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RoyalBlue
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (data.magneticBehavior.contains("Para", ignoreCase = true)) {
                                        AmberGold.copy(alpha = 0.2f)
                                    } else {
                                        EmeraldLab.copy(alpha = 0.18f)
                                    }
                                ) {
                                    Text(
                                        text = data.magneticBehavior,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (data.magneticBehavior.contains("Para", ignoreCase = true)) {
                                            AmberGold
                                        } else {
                                            EmeraldLab
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // 2-Row Metrics Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricTile(
                                    label = "Hybridization",
                                    value = data.hybridization,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricTile(
                                    label = "Geometry",
                                    value = data.geometry,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricTile(
                                    label = "Bond Angle",
                                    value = data.bondAngle,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricTile(
                                    label = "Spin-Only μ (n=${data.unpairedElectrons})",
                                    value = data.magneticMomentBm,
                                    modifier = Modifier.weight(1f)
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
                            val text = "${data.species} | ${data.hybridization} | ${data.geometry} | μ = ${data.magneticMomentBm}\n\n${data.explanation.toCopyableText()}"
                            clipboard.setPrimaryClip(ClipData.newPlainText("Inorganic Analysis", text))
                            onShowToast(if (isHinglish) "Analysis कॉपी हो गया!" else "Analysis copied!")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = ChemistryFormatter.toAnnotatedFormula(value),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
