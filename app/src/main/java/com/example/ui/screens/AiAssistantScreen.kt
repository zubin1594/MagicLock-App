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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.QuickPromptDarkRed
import com.example.ui.theme.QuickPromptDarkRedBorder
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class AmbientParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
    val speed: Float,
    val phaseOffset: Float,
    val isNeon: Boolean
)

/**
 * Ask Suraksha!!! AI Assistant with Voice Talking Mode (SpeechRecognizer + TextToSpeech),
 * live graphical voice waveform visualizer, subtle background particles, and Dark Red Quick Questions
 * powered by live backend `POST ${BASE_URL}/ai_chat.php`.
 */
@Composable
fun AiAssistantScreen(
    uiState: MainUiState,
    embeddedInGuest: Boolean = false,
    isPopup: Boolean = false,
    onClose: (() -> Unit)? = null,
    onOpenAlerts: (() -> Unit)? = null,
    onSendMessage: (query: String, viaVoice: Boolean) -> Unit,
    onConsumeAutoSpeak: (messageId: String) -> Unit,
    onSelectLanguage: (AiLanguageOption) -> Unit,
    onToast: (String) -> Unit = {}
) {
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    val context = LocalContext.current
    val palette = ClayTheme.colors
    var inputText by remember { mutableStateOf("") }
    var isVoiceMuted by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var partialTranscript by remember { mutableStateOf("") }
    var rawRmsLevel by remember { mutableFloatStateOf(0.18f) }
    var speakingMessageId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val smoothRms by animateFloatAsState(
        targetValue = if (isListening) rawRmsLevel else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 320f),
        label = "voiceRmsLevel"
    )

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
            latestOnToast(
                if (isHi) "इस डिवाइस पर वॉइस पहचान उपलब्ध नहीं है।"
                else "Voice recognition is not available on this device."
            )
            return
        }
        stopSpeaking()
        partialTranscript = ""
        rawRmsLevel = 0.25f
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
            latestOnToast(
                if (isHi) "माइक्रोफ़ोन शुरू नहीं हो सका। कृपया पुनः प्रयास करें।"
                else "Could not start microphone. Please try again."
            )
        }
    }

    fun stopListening() {
        isListening = false
        rawRmsLevel = 0f
        runCatching { speechRecognizer?.stopListening() }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListening()
        } else {
            latestOnToast(
                if (isHi) "सुरक्षा AI से बात करने के लिए माइक्रोफ़ोन अनुमति आवश्यक है।"
                else "Microphone permission is needed to talk to Ask Suraksha!!!"
            )
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.15f, 1f)
                rawRmsLevel = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
                rawRmsLevel = 0f
            }

            override fun onError(error: Int) {
                isListening = false
                rawRmsLevel = 0f
                partialTranscript = ""
                if (error != SpeechRecognizer.ERROR_CLIENT && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    latestOnToast(
                        if (isHi) "समझ नहीं आया। माइक दबाएं और स्पष्ट बोलें।"
                        else "Didn't catch that. Tap the mic and speak clearly."
                    )
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                rawRmsLevel = 0f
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

    // Auto-speak Ask Suraksha!!! replies when user spoke via voice and speaker is unmuted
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

    val quickPrompts = if (isHi) {
        listOf(
            "न्यू इंडिया एश्योरेंस चोरी बीमा क्लेम कैसे करें?",
            "मैजिक लॉक वारंटी कैसे पंजीकृत करें?",
            "शटर लॉक बैटरी बैकअप और अलार्म गाइड"
        )
    } else {
        listOf(
            "How do I claim New India Assurance theft cover?",
            "How to register Magic Lock warranty?",
            "Shutter lock battery backup & alarm guide"
        )
    }

    // Subtle animated tech particles specifically on the AI screen
    val particles = remember {
        listOf(
            AmbientParticle(0.12f, 0.14f, 4.5f, 0.8f, 0.1f, true),
            AmbientParticle(0.84f, 0.18f, 6.0f, 0.6f, 1.3f, false),
            AmbientParticle(0.28f, 0.34f, 3.2f, 1.0f, 2.5f, true),
            AmbientParticle(0.72f, 0.42f, 5.2f, 0.7f, 3.8f, true),
            AmbientParticle(0.15f, 0.62f, 6.4f, 0.55f, 0.9f, false),
            AmbientParticle(0.88f, 0.66f, 3.8f, 0.9f, 4.2f, true),
            AmbientParticle(0.46f, 0.22f, 3.0f, 1.1f, 5.1f, false),
            AmbientParticle(0.58f, 0.78f, 5.5f, 0.65f, 2.0f, true),
            AmbientParticle(0.32f, 0.84f, 4.2f, 0.75f, 3.1f, false),
            AmbientParticle(0.76f, 0.88f, 3.6f, 0.95f, 1.7f, true),
            AmbientParticle(0.08f, 0.44f, 3.4f, 0.85f, 4.9f, true),
            AmbientParticle(0.92f, 0.36f, 4.0f, 0.7f, 2.8f, false)
        )
    }
    val particleTransition = rememberInfiniteTransition(label = "aiParticleTransition")
    val particlePhase by particleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aiParticlePhase"
    )
    val wavePhase by particleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voiceWavePhase"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Subtle Animated Background Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseAlpha = if (palette.isDark) 0.24f else 0.16f
            particles.forEach { p ->
                val angle = particlePhase * 2f * PI.toFloat() * p.speed + p.phaseOffset
                val cx = w * p.xFraction + cos(angle) * 24f
                val cy = h * p.yFraction + sin(angle * 0.85f) * 32f
                val pulse = 0.65f + 0.35f * sin(angle * 1.6f)
                val color = if (p.isNeon) AccentOrange else AccentCrimson
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = baseAlpha * pulse), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = p.radius * 6.5f
                    ),
                    radius = p.radius * 6.5f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = color.copy(alpha = (baseAlpha * 1.6f * pulse).coerceAtMost(0.55f)),
                    radius = p.radius,
                    center = Offset(cx, cy)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .imePadding()
                .padding(bottom = if (embeddedInGuest || isPopup) 8.dp else 112.dp)
        ) {
            if (!embeddedInGuest) {
                ClayTopHeader(
                    title = s.askSurakshaTitle,
                    subtitle = s.askSurakshaSubtitle,
                    unreadCount = uiState.unreadBroadcastCount,
                    onBellClick = if (isPopup) null else onOpenAlerts,
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ClayCircleIconButton(
                                icon = if (isVoiceMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isVoiceMuted) "Unmute Ask Suraksha!!! voice" else "Mute Ask Suraksha!!! voice",
                                containerColor = if (isVoiceMuted) palette.inputSurface else palette.accentSoftBg,
                                iconTint = if (isVoiceMuted) palette.inkMuted else palette.accentPrimary,
                                onClick = {
                                    isVoiceMuted = !isVoiceMuted
                                    if (isVoiceMuted) stopSpeaking()
                                },
                                testTag = "suraksha_voice_mute_toggle"
                            )
                            if (onClose != null) {
                                ClayCircleIconButton(
                                    icon = Icons.Rounded.Close,
                                    contentDescription = s.close,
                                    containerColor = palette.inputSurface,
                                    iconTint = palette.inkPrimary,
                                    onClick = {
                                        stopSpeaking()
                                        stopListening()
                                        onClose()
                                    },
                                    testTag = "suraksha_popup_close_button"
                                )
                            }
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
                        contentDescription = if (isVoiceMuted) "Unmute Ask Suraksha!!! voice" else "Mute Ask Suraksha!!! voice",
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

            // Animated Graphical Voice Waveform / Note Visualizer Banner
            AnimatedVisibility(visible = isListening) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.accentSoftBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .border(1.2.dp, palette.accentRing, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { stopListening() }
                        .testTag("voice_waveform_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = if (isHi) "वॉइस वेवफ़ॉर्म सक्रिय" else "Voice waveform active",
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (partialTranscript.isNotBlank()) partialTranscript
                                else if (isHi) {
                                    "${s.askSurakshaTitle} सुन रहा है (${uiState.selectedAiLanguage.nativeName})... रोकने के लिए टैप करें"
                                } else {
                                    "Ask Suraksha!!! is listening (${uiState.selectedAiLanguage.label})... Tap to stop"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.accentPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // Live Animated Waveform Bars driven by RMS dB
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        ) {
                            val barCount = 18
                            val gap = 6.dp.toPx()
                            val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3f)
                            val centerY = size.height / 2f
                            for (i in 0 until barCount) {
                                val phase = wavePhase * 2f * PI.toFloat() + i * 0.52f
                                val centerWeight = 1f - (abs(i - (barCount - 1) / 2f) / (barCount / 2f)) * 0.55f
                                val amp = (0.20f + smoothRms * 0.80f) * (0.45f + 0.55f * abs(sin(phase))) * centerWeight
                                val barHeight = (size.height * amp).coerceIn(4f, size.height)
                                val x = i * (barWidth + gap)
                                val barColor = when {
                                    i % 3 == 0 -> AccentOrange
                                    i % 3 == 1 -> AccentCrimson
                                    else -> AccentDeepRed
                                }
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(x, centerY - barHeight / 2f),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                                )
                            }
                        }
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

                // Quick Questions — White text (#FFFFFF) on Dark Red background
                if (uiState.chatMessages.size <= 1) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Text(
                                text = s.aiQuickQuestions,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.inkSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            quickPrompts.forEachIndexed { idx, prompt ->
                                Surface(
                                    shape = ClayInputShape,
                                    color = QuickPromptDarkRed,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, QuickPromptDarkRedBorder, ClayInputShape)
                                        .clip(ClayInputShape)
                                        .clickable { onSendMessage(prompt, false) }
                                        .testTag("ai_quick_prompt_$idx")
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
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
                        contentDescription = if (isListening) {
                            if (isHi) "सुनना बंद करें" else "Stop listening"
                        } else {
                            if (isHi) "सुरक्षा AI से बोलें" else "Speak to Ask Suraksha!!!"
                        },
                        tint = if (isListening) Color.White else palette.accentPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                ClayTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = "",
                    placeholder = if (isHi) {
                        "${uiState.selectedAiLanguage.nativeName} में पूछें..."
                    } else {
                        "Ask Suraksha!!! in ${uiState.selectedAiLanguage.label}..."
                    },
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
                            brush = if (sendActive) {
                                Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed))
                            } else {
                                Brush.linearGradient(listOf(palette.inputSurface, palette.inputSurface))
                            }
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
                            contentDescription = if (isHi) "संदेश भेजें" else "Send to Ask Suraksha!!!",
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
    val s = AppLocale.strings
    val isHi = s.langCode == "hi"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Box(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                    .background(
                        Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed))
                    )
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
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
                        ClayIconBadge(
                            icon = Icons.Rounded.AutoAwesome,
                            backgroundColor = AccentCrimson,
                            iconTint = Color.White,
                            size = 26.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = s.askSurakshaTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentPrimary,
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
                                contentDescription = if (isSpeaking) {
                                    if (isHi) "पढ़ना बंद करें" else "Stop reading"
                                } else {
                                    if (isHi) "उत्तर ज़ोर से पढ़ें" else "Read reply aloud"
                                },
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
                            text = if (isHi) "${s.askSurakshaTitle} सोच रहा है..." else "Ask Suraksha!!! is thinking...",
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
                    if (!message.statusNote.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = message.statusNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
