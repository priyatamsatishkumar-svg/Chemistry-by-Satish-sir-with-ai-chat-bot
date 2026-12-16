package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChatMessage
import com.example.model.ClassLevel
import com.example.model.LanguageMode
import com.example.model.NcertSyllabus
import com.example.ui.components.StructuredExplanationCards
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.AmberGoldLight
import com.example.ui.theme.RoseError
import com.example.ui.theme.RoseErrorSoft
import com.example.ui.theme.RoyalBlue
import com.example.util.ChemistryFormatter
import com.example.viewmodel.MentorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiMentorScreen(
    state: MentorUiState,
    languageMode: LanguageMode,
    isDarkMode: Boolean,
    onSelectClass: (ClassLevel) -> Unit,
    onSelectChapter: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by rememberSaveable { mutableStateOf("") }
    var classDropdownExpanded by remember { mutableStateOf(false) }
    var chapterDropdownExpanded by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isHinglish = languageMode == LanguageMode.HINGLISH_DEVANAGARI

    val chapters = remember(state.selectedClass) {
        NcertSyllabus.chaptersFor(state.selectedClass)
    }

    LaunchedEffect(state.messages.size, state.isSending) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Selectors + Quick Prompt Chips
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Class Selector Dropdown
                    ExposedDropdownMenuBox(
                        expanded = classDropdownExpanded,
                        onExpandedChange = { classDropdownExpanded = !classDropdownExpanded },
                        modifier = Modifier.weight(0.42f)
                    ) {
                        OutlinedTextField(
                            value = state.selectedClass.label,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = { Text("Class", style = MaterialTheme.typography.labelSmall) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded)
                            },
                            textStyle = MaterialTheme.typography.labelLarge,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("class_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = classDropdownExpanded,
                            onDismissRequest = { classDropdownExpanded = false }
                        ) {
                            ClassLevel.entries.forEach { level ->
                                DropdownMenuItem(
                                    text = { Text(level.label) },
                                    onClick = {
                                        onSelectClass(level)
                                        classDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Chapter Selector Dropdown
                    ExposedDropdownMenuBox(
                        expanded = chapterDropdownExpanded,
                        onExpandedChange = { chapterDropdownExpanded = !chapterDropdownExpanded },
                        modifier = Modifier.weight(0.58f)
                    ) {
                        OutlinedTextField(
                            value = state.selectedChapter,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = { Text("NCERT Chapter", style = MaterialTheme.typography.labelSmall) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = chapterDropdownExpanded)
                            },
                            textStyle = MaterialTheme.typography.labelLarge,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("chapter_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = chapterDropdownExpanded,
                            onDismissRequest = { chapterDropdownExpanded = false }
                        ) {
                            chapters.forEach { chapter ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = chapter,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    onClick = {
                                        onSelectChapter(chapter)
                                        chapterDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Quick-prompt chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        SuggestionChip(
                            onClick = {
                                onSendMessage(
                                    "Share Satish Sir's top ⚡ Golden Tricks and memory shortcuts for ${state.selectedChapter} (${state.selectedClass.label})."
                                )
                            },
                            enabled = !state.isSending,
                            label = {
                                Text(
                                    text = "⚡ Golden Tricks",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (isDarkMode) AmberGold.copy(alpha = 0.2f) else AmberGoldLight,
                                labelColor = if (isDarkMode) AmberGold else AmberGoldDark
                            ),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("chip_golden_tricks")
                        )
                    }
                    item {
                        SuggestionChip(
                            onClick = {
                                onSendMessage(
                                    "List the most important 📜 Formulas & Named Reactions from ${state.selectedChapter} (${state.selectedClass.label}) with units and conditions."
                                )
                            },
                            enabled = !state.isSending,
                            label = {
                                Text(
                                    text = "📜 Formulas/Reactions",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            },
                            modifier = Modifier.testTag("chip_formulas_reactions")
                        )
                    }
                    item {
                        SuggestionChip(
                            onClick = {
                                onSendMessage(
                                    "Give 🎯 Top 5 VVI Board, NEET & JEE Questions with crisp answers from ${state.selectedChapter} (${state.selectedClass.label})."
                                )
                            },
                            enabled = !state.isSending,
                            label = {
                                Text(
                                    text = "🎯 Top 5 VVI Questions",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            },
                            modifier = Modifier.testTag("chip_vvi_questions")
                        )
                    }
                }
            }
        }

        // Error banner
        AnimatedVisibility(visible = state.errorMessage != null) {
            Surface(
                color = if (isDarkMode) RoseError.copy(alpha = 0.2f) else RoseErrorSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, RoseError.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = RoseError,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissError) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss error",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Chat Message Area
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("mentor_chat_list")
        ) {
            items(state.messages, key = { it.id }) { message ->
                if (message.isUser) {
                    UserChatBubble(message = message)
                } else {
                    MentorReplyBubble(
                        message = message,
                        isDarkMode = isDarkMode,
                        onCopy = {
                            copyToClipboard(context, message.rawText)
                            onShowToast(
                                if (isHinglish) "सतीश सर का उत्तर कॉपी हो गया!" else "Copied Satish Sir's explanation!"
                            )
                        }
                    )
                }
            }

            if (state.isSending) {
                item(key = "streaming_indicator") {
                    MentorTypingIndicator(
                        isHinglish = isHinglish,
                        charsReceived = state.streamingChars
                    )
                }
            }
        }

        // Bottom Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onClearChat,
                    enabled = !state.isSending,
                    modifier = Modifier.testTag("clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = stringResource(R.string.cd_clear_chat),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = if (isHinglish) {
                                "सतीश सर से कोई भी Chemistry doubt पूछें..."
                            } else {
                                "Ask Satish Sir any Boards / NEET / JEE doubt..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank() && !state.isSending) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mentor_input_field")
                )

                FilledIconButton(
                    onClick = {
                        if (inputText.isNotBlank() && !state.isSending) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !state.isSending,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = RoyalBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("send_mentor_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_message)
                    )
                }
            }
        }
    }
}

@Composable
private fun UserChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            color = RoyalBlue,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 4.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp
            ),
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = "${message.classLevel.label} • ${message.chapter}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBFDBFE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = ChemistryFormatter.toAnnotatedFormula(message.rawText),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun MentorReplyBubble(
    message: ChatMessage,
    isDarkMode: Boolean,
    onCopy: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_satish_avatar),
                contentDescription = stringResource(R.string.cd_satish_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, AmberGold, CircleShape)
            )
            Text(
                text = "Satish Sir • ${message.languageMode.displayName}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = message.classLevel.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        val structured = message.structured
        if (structured != null) {
            StructuredExplanationCards(
                explanation = structured,
                languageMode = message.languageMode,
                isDarkMode = isDarkMode,
                onCopyClick = onCopy
            )
        } else {
            OutlinedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = ChemistryFormatter.toAnnotatedFormula(message.rawText),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun MentorTypingIndicator(
    isHinglish: Boolean,
    charsReceived: Int
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                strokeWidth = 2.5.dp,
                color = RoyalBlue,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = if (isHinglish) {
                        "सतीश सर आपके लिए Golden Trick लिख रहे हैं..."
                    } else {
                        "Satish Sir is crafting your 4-part exam breakdown..."
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (charsReceived > 0) {
                    Text(
                        text = "Streaming response ($charsReceived chars)...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Satish Sir Explanation", text))
}
