package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayFilterChip
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayInputShape
import com.example.ui.components.ClayTextField
import com.example.ui.components.ClayTopHeader
import com.example.ui.state.AiLanguageOption
import com.example.ui.state.ChatMessage
import com.example.ui.state.MainUiState
import com.example.ui.state.SUPPORTED_AI_LANGUAGES
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.ClayCardTop
import com.example.ui.theme.ClayInputSurface
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint

/**
 * Magic Lock AI Assistant powered by Direct Gemini 2.5 Flash REST API
 * grounded in live /knowledge.php (Zero Firebase SDK).
 */
@Composable
fun AiAssistantScreen(
    uiState: MainUiState,
    embeddedInGuest: Boolean = false,
    onOpenAlerts: (() -> Unit)? = null,
    onSendMessage: (String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.chatMessages.size) {
        if (uiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatMessages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        "How do I claim New India Assurance theft cover?",
        "How to register Magic Lock warranty?",
        "Shutter lock battery backup & alarm guide"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .imePadding()
                .padding(bottom = if (embeddedInGuest) 8.dp else 100.dp)
        ) {
            if (!embeddedInGuest) {
                ClayTopHeader(
                    title = "Magic Lock AI",
                    subtitle = "Gemini 2.5 Flash · Grounded in /knowledge.php",
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts
                )
            }

            // Multilingual Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SUPPORTED_AI_LANGUAGES.forEach { lang ->
                    ClayFilterChip(
                        label = lang.nativeName,
                        selected = uiState.selectedAiLanguage.code == lang.code,
                        onClick = { onSelectLanguage(lang) },
                        testTag = "ai_lang_${lang.code}"
                    )
                }
            }

            // Chat History
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.chatMessages, key = { it.id }) { msg ->
                    ChatBubbleClay(message = msg)
                }

                if (uiState.chatMessages.size <= 1) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Text(
                                text = "Quick Questions",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            quickPrompts.forEach { prompt ->
                                Surface(
                                    shape = ClayInputShape,
                                    color = SoftBlueTint.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(ClayInputShape)
                                        .clickable { onSendMessage(prompt) }
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoyalNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClayTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = "",
                    placeholder = "Ask in ${uiState.selectedAiLanguage.label}...",
                    modifier = Modifier.weight(1f),
                    testTag = "ai_chat_input"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            if (inputText.isNotBlank() && !uiState.isAiThinking) RoyalNavy else ClayInputSurface
                        )
                        .clickable(enabled = inputText.isNotBlank() && !uiState.isAiThinking) {
                            val q = inputText.trim()
                            inputText = ""
                            onSendMessage(q)
                        }
                        .testTag("ai_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isAiThinking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = RoyalNavy,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question",
                            tint = if (inputText.isNotBlank()) Color.White else InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleClay(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                color = BrandNavy,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            ClayCard(
                shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
                elevation = 8.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.widthIn(max = 330.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ClayIconBadge(icon = Icons.Rounded.AutoAwesome, backgroundColor = DeepTeal, size = 26.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Magic Lock AI",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (message.isLoading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = RoyalNavy)
                        Spacer(Modifier.width(10.dp))
                        Text("Searching /knowledge.php & thinking...", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                    if (message.sources.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = RoyalNavy, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Sources: ${message.sources.joinToString { it.title }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalNavy
                            )
                        }
                    }
                    if (!message.statusNote.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = message.statusNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }
    }
}
