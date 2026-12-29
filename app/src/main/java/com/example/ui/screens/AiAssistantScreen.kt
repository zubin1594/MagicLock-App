package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.state.AiLanguageOption
import com.example.ui.state.ChatMessage
import com.example.ui.state.MainUiState
import com.example.ui.state.SUPPORTED_AI_LANGUAGES
import com.example.ui.theme.AccentAqua
import com.example.ui.theme.BerryRose
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusUrgentBg
import com.example.ui.theme.StatusUrgentFg
import com.example.ui.theme.VibrantIndigo
import com.example.util.PlatformUtils

@Composable
fun AiAssistantScreen(
    uiState: MainUiState,
    onSendMessage: (String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit,
    onRetryMessage: (String, String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "How do I renew theft insurance?",
        "Claim process for burglary",
        "Warranty for Biometric Pro X9",
        "Hinglish me claim steps batao"
    )

    LaunchedEffect(uiState.chatMessages.size, uiState.chatMessages.lastOrNull()?.text?.length) {
        if (uiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .imePadding()
    ) {
        // Vibrant Electric Violet -> Royal Blue Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(ElectricViolet, VibrantIndigo, RoyalBlue)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onBackClick != null) {
                            IconButton(onClick = onBackClick) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Magic Lock AI", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text("Grounded in /knowledge.php", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, AccentAqua.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(AccentAqua)
                            )
                            Text("Gemini Live", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // 6-language pill selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SUPPORTED_AI_LANGUAGES.forEach { lang ->
                        val selected = uiState.selectedAiLanguage.code == lang.code
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onSelectLanguage(lang) }
                                .testTag("lang_chip_${lang.code}"),
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.28f))
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    lang.nativeName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) ElectricViolet else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.chatMessages.size <= 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Suggested Questions", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickPrompts.forEach { prompt ->
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { onSendMessage(prompt) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = ElectricVioletSoft,
                                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.25f))
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                        Text(prompt, style = MaterialTheme.typography.labelMedium, color = ElectricViolet)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(uiState.chatMessages, key = { it.id }) { msg ->
                ChatBubbleRow(
                    msg = msg,
                    onOpenSource = { url -> PlatformUtils.openUrl(context, url) },
                    onRetry = { q -> onRetryMessage(msg.id, q) }
                )
            }
        }

        // Bottom input bar
        Surface(
            color = CardWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (onBackClick != null) 0.dp else 78.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask in ${uiState.selectedAiLanguage.label}...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = CardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                Surface(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ElectricViolet, BerryRose)))
                        .clickable(enabled = !uiState.isAiThinking && input.isNotBlank()) {
                            val toSend = input.trim()
                            input = ""
                            onSendMessage(toSend)
                        }
                        .testTag("ai_send_button"),
                    color = Color.Transparent
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (uiState.isAiThinking) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send prompt", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(
    msg: ChatMessage,
    onOpenSource: (String) -> Unit,
    onRetry: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (msg.isUser) 20.dp else 6.dp,
                bottomEnd = if (msg.isUser) 6.dp else 20.dp
            ),
            color = when {
                msg.isUser -> VibrantIndigo
                msg.isError -> StatusUrgentBg
                else -> CardWhite
            },
            border = if (msg.isUser) null else BorderStroke(
                1.dp,
                if (msg.isError) StatusUrgentFg.copy(alpha = 0.35f) else CardBorder
            )
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (msg.isError) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = StatusUrgentFg, modifier = Modifier.size(18.dp))
                        Text("AI Error", style = MaterialTheme.typography.labelMedium, color = StatusUrgentFg, fontWeight = FontWeight.Bold)
                    }
                }
                if (msg.isStreaming && msg.text.isBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = ElectricViolet, modifier = Modifier.size(16.dp))
                        Text("Gemini is thinking...", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                } else {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            msg.isUser -> Color.White
                            msg.isError -> StatusUrgentFg
                            else -> InkPrimary
                        }
                    )
                }

                if (msg.isError && msg.retryQuery != null) {
                    TextButton(onClick = { onRetry(msg.retryQuery) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StatusUrgentFg, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Retry", color = StatusUrgentFg, fontWeight = FontWeight.Bold)
                    }
                }

                if (!msg.isUser && !msg.isError && msg.sources.isNotEmpty() && !msg.isStreaming) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        msg.sources.take(2).forEach { src ->
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { onOpenSource(src.sourceUrl) },
                                shape = RoundedCornerShape(12.dp),
                                color = ElectricVioletSoft,
                                border = BorderStroke(0.5.dp, ElectricViolet.copy(alpha = 0.28f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Link, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(14.dp))
                                    Text(src.category.ifBlank { "Source" }, style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
