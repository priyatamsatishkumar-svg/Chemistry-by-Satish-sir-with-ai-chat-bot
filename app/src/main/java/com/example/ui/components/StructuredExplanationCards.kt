package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LanguageMode
import com.example.model.StructuredExplanation
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.AmberGoldDarkBg
import com.example.ui.theme.AmberGoldLight
import com.example.ui.theme.EmeraldLab
import com.example.ui.theme.EmeraldLabDarkBg
import com.example.ui.theme.EmeraldLabSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueContainerDark
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.VioletLab
import com.example.ui.theme.VioletLabDarkBg
import com.example.ui.theme.VioletLabSoft
import com.example.util.ChemistryFormatter

@Composable
fun StructuredExplanationCards(
    explanation: StructuredExplanation,
    languageMode: LanguageMode,
    isDarkMode: Boolean,
    onCopyClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showAnswer by remember(explanation.practiceQuestion) { mutableStateOf(false) }
    val isHinglish = languageMode == LanguageMode.HINGLISH_DEVANAGARI

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Satish Sir's Golden Trick
        ExplanationSectionCard(
            badgeLabel = if (isHinglish) "⚡ सतीश सर की Golden Trick" else "⚡ Satish Sir's Golden Trick",
            icon = Icons.Filled.Bolt,
            bodyText = explanation.goldenTrick,
            containerColor = if (isDarkMode) AmberGoldDarkBg.copy(alpha = 0.55f) else AmberGoldLight.copy(alpha = 0.65f),
            borderColor = AmberGold.copy(alpha = 0.7f),
            badgeBg = AmberGold,
            badgeTextColor = Color(0xFF0F172A),
            bodyTextColor = if (isDarkMode) Color(0xFFFEF3C7) else AmberGoldDark,
            trailingAction = onCopyClick?.let { copy ->
                {
                    IconButton(
                        onClick = copy,
                        modifier = Modifier.testTag("copy_explanation_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_reply),
                            tint = if (isDarkMode) Color(0xFFFDE68A) else AmberGoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        // 2. Concept & Logic
        ExplanationSectionCard(
            badgeLabel = if (isHinglish) "📘 Concept & Logic (मुख्य सिद्धांत)" else "📘 Concept & Logic",
            icon = Icons.Filled.MenuBook,
            bodyText = explanation.conceptAndLogic,
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = if (isDarkMode) RoyalBlueBright.copy(alpha = 0.45f) else RoyalBlue.copy(alpha = 0.25f),
            badgeBg = if (isDarkMode) RoyalBlueContainerDark else RoyalBlueSoft,
            badgeTextColor = if (isDarkMode) RoyalBlueSoft else RoyalBlue,
            bodyTextColor = MaterialTheme.colorScheme.onSurface
        )

        // 3. Board / NEET Exam Example
        ExplanationSectionCard(
            badgeLabel = if (isHinglish) "🎯 Board / NEET Exam Example" else "🎯 Board / NEET Exam Example",
            icon = Icons.Filled.Lightbulb,
            bodyText = explanation.examExample,
            containerColor = if (isDarkMode) EmeraldLabDarkBg.copy(alpha = 0.35f) else EmeraldLabSoft.copy(alpha = 0.45f),
            borderColor = EmeraldLab.copy(alpha = 0.4f),
            badgeBg = if (isDarkMode) EmeraldLabDarkBg else EmeraldLabSoft,
            badgeTextColor = if (isDarkMode) EmeraldLabSoft else EmeraldLab,
            bodyTextColor = MaterialTheme.colorScheme.onSurface
        )

        // 4. Quick Practice Check Question
        OutlinedCard(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = if (isDarkMode) VioletLabDarkBg.copy(alpha = 0.3f) else VioletLabSoft.copy(alpha = 0.4f)
            ),
            border = BorderStroke(1.dp, VioletLab.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDarkMode) VioletLabDarkBg else VioletLabSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Quiz,
                            contentDescription = null,
                            tint = if (isDarkMode) VioletLabSoft else VioletLab,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isHinglish) "✍️ Quick Practice Check (अभ्यास प्रश्न)" else "✍️ Quick Practice Check",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isDarkMode) VioletLabSoft else VioletLab
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ChemistryFormatter.toAnnotatedFormula(explanation.practiceQuestion),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (explanation.practiceAnswerHint.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = { showAnswer = !showAnswer },
                        modifier = Modifier.testTag("toggle_practice_answer_button")
                    ) {
                        Icon(
                            imageVector = if (showAnswer) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showAnswer) {
                                if (isHinglish) "उत्तर छिपाएँ" else "Hide Answer Hint"
                            } else {
                                if (isHinglish) "उत्तर देखें (Check Answer)" else "Check Answer Hint"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    AnimatedVisibility(visible = showAnswer) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, EmeraldLab.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldLab,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = ChemistryFormatter.toAnnotatedFormula(explanation.practiceAnswerHint),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplanationSectionCard(
    badgeLabel: String,
    icon: ImageVector,
    bodyText: String,
    containerColor: Color,
    borderColor: Color,
    badgeBg: Color,
    badgeTextColor: Color,
    bodyTextColor: Color,
    trailingAction: (@Composable () -> Unit)? = null
) {
    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = badgeTextColor
                        )
                    }
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = ChemistryFormatter.toAnnotatedFormula(bodyText),
                style = MaterialTheme.typography.bodyMedium,
                color = bodyTextColor
            )
        }
    }
}
