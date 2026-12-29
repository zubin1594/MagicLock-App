package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SquareShape0
import com.example.ui.components.SquareShape2
import com.example.ui.components.brutalTextFieldColors
import com.example.ui.components.neoBrutalShadow
import com.example.ui.state.AiLanguageOption
import com.example.ui.state.ChatMessage
import com.example.ui.state.MainUiState
import com.example.ui.state.SUPPORTED_AI_LANGUAGES
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrutalBorder
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.GlossyRedBottom
import com.example.ui.theme.GlossyRedTop
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaBright
import com.example.ui.theme.NeonAquaSoft
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.util.PlatformUtils
import java.util.Locale

@Composable
fun AiAssistantScreen(
    uiState: MainUiState,
    onSendMessage: (String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val navBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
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
            .background(ObsidianBg)
            .imePadding()
    ) {
        // Dark Mode Neo-Brutalist AI Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (onBackClick != null) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .border(2.dp, BrutalBorderStrong, SquareShape2)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = PureWhite
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(BrandTeal, SquareShape2)
                                .border(2.dp, NeonAqua, SquareShape2),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PureWhite)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "MAGIC LOCK AI",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                "GEMINI 2.5 FLASH • /knowledge.php",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolGrey
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .background(NeonAquaSoft, SquareShape2)
                            .border(1.dp, NeonAqua, SquareShape2)
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(NeonAquaBright, SquareShape0)
                        )
                        Text(
                            "KB LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAquaBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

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
                            shape = SquareShape2,
                            color = if (selected) NeonAqua else CharcoalHigh,
                            border = BorderStroke(2.dp, if (selected) PureWhite.copy(alpha = 0.5f) else BrutalBorderStrong)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    lang.nativeName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.Black else PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
            // Crisp neon bottom rule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(listOf(NeonAqua, BrandTeal, GlossyRed)))
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.chatMessages.size <= 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "SUGGESTED PROMPTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = CoolGrey,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickPrompts.forEach { prompt ->
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .neoBrutalShadow(2.dp, 2.dp, Color.Black)
                                        .clickable { onSendMessage(prompt) },
                                    shape = SquareShape2,
                                    color = CharcoalSurface,
                                    border = BorderStroke(2.dp, NeonAqua.copy(alpha = 0.65f))
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            prompt.uppercase(Locale.US),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonAqua,
                                            fontWeight = FontWeight.Bold
                                        )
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
                    onOpenSource = { url -> PlatformUtils.openUrl(context, url) }
                )
            }
        }

        // Sharp Neo-Brutalist Square Input Dock clearing the bottom dock cleanly
        Surface(
            color = CharcoalSurface,
            shape = SquareShape2,
            border = BorderStroke(2.dp, NeonAqua),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = if (onBackClick != null) navBottomPad + 12.dp else navBottomPad + 98.dp)
                .neoBrutalShadow(3.dp, 3.dp, Color.Black)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = {
                        Text(
                            "Ask in ${uiState.selectedAiLanguage.label}...",
                            color = CoolGrey
                        )
                    },
                    maxLines = 3,
                    shape = SquareShape2,
                    colors = brutalTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                val canSend = !uiState.isAiThinking && input.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(2.dp, if (canSend) PureWhite.copy(alpha = 0.35f) else BrutalBorder, SquareShape2)
                        .background(
                            if (canSend) Brush.verticalGradient(listOf(GlossyRedTop, GlossyRedBottom))
                            else Brush.verticalGradient(listOf(CharcoalHigh, CharcoalHigh)),
                            SquareShape2
                        )
                        .clickable(enabled = canSend) {
                            val toSend = input.trim()
                            input = ""
                            onSendMessage(toSend)
                        }
                        .testTag("ai_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isAiThinking) {
                        CircularProgressIndicator(
                            color = NeonAqua,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send prompt",
                            tint = if (canSend) PureWhite else CoolGrey
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(
    msg: ChatMessage,
    onOpenSource: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 315.dp)
                .neoBrutalShadow(3.dp, 3.dp, Color.Black),
            shape = SquareShape2,
            color = if (msg.isUser) BrandTeal else CharcoalSurface,
            border = BorderStroke(2.dp, if (msg.isUser) NeonAqua else BrutalBorderStrong)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (msg.isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = NeonAqua,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "SEARCHING MAGIC LOCK KB...",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAqua
                        )
                    }
                } else {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )
                }

                if (!msg.statusNote.isNullOrBlank()) {
                    Text(
                        text = msg.statusNote.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolGrey
                    )
                }

                if (!msg.isUser && msg.sources.isNotEmpty() && !msg.isLoading) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        msg.sources.take(2).forEach { src ->
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { onOpenSource(src.sourceUrl) },
                                shape = SquareShape2,
                                color = NeonAquaSoft,
                                border = BorderStroke(1.dp, NeonAqua)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = NeonAquaBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        src.category.ifBlank { "SOURCE" }.uppercase(Locale.US),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonAquaBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
