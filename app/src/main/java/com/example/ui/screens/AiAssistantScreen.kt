package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayCircleIconButton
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
import com.example.ui.theme.BrightNavyAccent
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RoyalNavy
import java.util.Locale

/**
 * Suraksha AI Assistant with Voice Talking Mode (SpeechRecognizer + TextToSpeech)
 * powered by live backend `POST ${BASE_URL}/ai_chat.php`.
 */
@Composable
fun AiAssistantScreen(
    uiState: MainUiState,
    embeddedInGuest: Boolean = false,
    onOpenAlerts: (() -> Unit)? = null,
    onSendMessage: (query: String, viaVoice: Boolean) -> Unit,
    onConsumeAutoSpeak: (messageId: String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit,
    onToast: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val palette = ClayTheme.colors
    var inputText by remember { mutableStateOf("") }
    var isVoiceMuted by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var partialTranscript by remember { mutableStateOf("") }
    var speakingMessageId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val latestSendMessage by rememberUpdatedState(onSendMessage)
    val latestSelectedLang by rememberUpdatedState(uiState.selectedAiLanguage)
    val latestOnToast by rememberUpdatedState(onToast)

    // TextToSpeech Engine (Voice Replies)
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (status == TextToSpeech.SUCCESS) {
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        speakingMessageId = utteranceId
                    }

                    override fun onDone(utteranceId: String?) {
                        if (speakingMessageId == utteranceId) speakingMessageId = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (speakingMessageId == utteranceId) speakingMessageId = null
                    }
                })
            }
        }
        engine
    }

    fun speakReply(messageId: String, text: String) {
        if (!ttsReady || text.isBlank()) return
        val locale = Locale.forLanguageTag(latestSelectedLang.bcp47Locale)
        val res = tts.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale("en", "IN"))
        }
        speakingMessageId = messageId
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, messageId)
    }

    fun stopSpeaking() {
        runCatching { tts.stop() }
        speakingMessageId = null
    }

    // SpeechRecognizer (Voice Input)
    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    fun startListening() {
        val sr = speechRecognizer
        if (sr == null) {
            latestOnToast("Voice recognition is not available on this device.")
            return
        }
        stopSpeaking()
        partialTranscript = ""
        isListening = true
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, latestSelectedLang.bcp47Locale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, latestSelectedLang.bcp47Locale)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching { sr.startListening(intent) }.onFailure {
            isListening = false
            latestOnToast("Could not start microphone. Please try again.")
        }
    }

    fun stopListening() {
        isListening = false
        runCatching { speechRecognizer?.stopListening() }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListening()
        } else {
            latestOnToast("Microphone permission is needed to talk to Suraksha.")
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                partialTranscript = ""
                if (error != SpeechRecognizer.ERROR_CLIENT && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    latestOnToast("Didn't catch that. Tap the mic and speak clearly.")
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                partialTranscript = ""
                if (spoken.isNotBlank()) {
                    latestSendMessage(spoken, true)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (partial.isNotBlank()) partialTranscript = partial
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        onDispose {
            runCatching { speechRecognizer?.destroy() }
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }

    // Auto-speak Suraksha replies when user spoke via voice and speaker is unmuted
    val lastMsg = uiState.chatMessages.lastOrNull()
    LaunchedEffect(lastMsg?.id, lastMsg?.isLoading, lastMsg?.autoSpeak, isVoiceMuted, ttsReady) {
        if (lastMsg != null && !lastMsg.isUser && !lastMsg.isLoading && lastMsg.autoSpeak) {
            if (!isVoiceMuted && ttsReady) {
                speakReply(lastMsg.id, lastMsg.text)
            }
            onConsumeAutoSpeak(lastMsg.id)
        }
    }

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
                .padding(bottom = if (embeddedInGuest) 8.dp else 112.dp)
        ) {
            if (!embeddedInGuest) {
                ClayTopHeader(
                    title = "Suraksha",
                    subtitle = "Magic Lock Voice & Chat AI Assistant",
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = onOpenAlerts,
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ClayCircleIconButton(
                                icon = if (isVoiceMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isVoiceMuted) "Unmute Suraksha voice" else "Mute Suraksha voice",
                                containerColor = if (isVoiceMuted) palette.inputSurface else palette.accentSoftBg,
                                iconTint = if (isVoiceMuted) palette.inkMuted else palette.accentPrimary,
                                onClick = {
                                    isVoiceMuted = !isVoiceMuted
                                    if (isVoiceMuted) stopSpeaking()
                                },
                                testTag = "suraksha_voice_mute_toggle"
                            )
                        }
                    }
                )
            }

            // Multilingual Selector + Voice Toggle (when embedded in Guest)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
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
                if (embeddedInGuest) {
                    ClayCircleIconButton(
                        icon = if (isVoiceMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isVoiceMuted) "Unmute Suraksha voice" else "Mute Suraksha voice",
                        containerColor = if (isVoiceMuted) palette.inputSurface else palette.accentSoftBg,
                        iconTint = if (isVoiceMuted) palette.inkMuted else palette.accentPrimary,
                        onClick = {
                            isVoiceMuted = !isVoiceMuted
                            if (isVoiceMuted) stopSpeaking()
                        },
                        testTag = "suraksha_guest_mute_toggle"
                    )
                }
            }

            // Live Voice Listening Banner
            AnimatedVisibility(visible = isListening) {
                Surface(
                    shape = ClayInputShape,
                    color = palette.accentSoftBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .clickable { stopListening() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Listening",
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (partialTranscript.isNotBlank()) partialTranscript
                            else "Suraksha is listening (${uiState.selectedAiLanguage.label})... Tap to stop",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.accentPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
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
                    SurakshaChatBubble(
                        message = msg,
                        isSpeaking = speakingMessageId == msg.id,
                        onToggleSpeak = {
                            if (speakingMessageId == msg.id) {
                                stopSpeaking()
                            } else {
                                isVoiceMuted = false
                                speakReply(msg.id, msg.text)
                            }
                        }
                    )
                }

                if (uiState.chatMessages.size <= 1) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Text(
                                text = "Quick Questions for Suraksha",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.inkSecondary
                            )
                            quickPrompts.forEach { prompt ->
                                Surface(
                                    shape = ClayInputShape,
                                    color = palette.accentSoftBg.copy(alpha = 0.78f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(ClayInputShape)
                                        .clickable { onSendMessage(prompt, false) }
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.accentPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Chat + Voice Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Microphone Button (SpeechRecognizer)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (isListening) ErrorCrimson else palette.accentSoftBg)
                        .clickable {
                            if (isListening) {
                                stopListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) startListening()
                                else audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        .testTag("suraksha_mic_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Speak to Suraksha",
                        tint = if (isListening) Color.White else palette.accentPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                ClayTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = "",
                    placeholder = "Ask Suraksha in ${uiState.selectedAiLanguage.label}...",
                    modifier = Modifier.weight(1f),
                    testTag = "ai_chat_input"
                )

                val sendActive = inputText.isNotBlank() && !uiState.isAiThinking
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (sendActive) {
                                if (palette.isDark) BrightNavyAccent else RoyalNavy
                            } else palette.inputSurface
                        )
                        .clickable(enabled = sendActive) {
                            val q = inputText.trim()
                            inputText = ""
                            onSendMessage(q, false)
                        }
                        .testTag("ai_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isAiThinking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = palette.accentPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send to Suraksha",
                            tint = if (sendActive) Color.White else palette.inkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurakshaChatBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit
) {
    val palette = ClayTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                color = if (palette.isDark) BrightNavyAccent else BrandNavy,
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
                modifier = Modifier.widthIn(max = 335.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ClayIconBadge(icon = Icons.Rounded.AutoAwesome, backgroundColor = DeepTeal, size = 26.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Suraksha",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentTeal,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!message.isLoading && message.text.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSpeaking) palette.accentSoftBg else Color.Transparent)
                                .clickable(onClick = onToggleSpeak)
                                .testTag("suraksha_speak_${message.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) "Stop reading" else "Read reply aloud",
                                tint = if (isSpeaking) palette.accentPrimary else palette.inkSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (message.isLoading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = palette.accentPrimary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Suraksha is thinking...",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkPrimary
                    )
                }
            }
        }
    }
}
