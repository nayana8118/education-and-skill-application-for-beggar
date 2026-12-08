package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.VoiceAssistant
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.SakshamStrings
import com.example.ui.ChatTurn
import com.example.ui.components.FirebaseRequiredNoticeBanner
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.ReadAloudButton

@Composable
fun AiTeacherScreen(
    isChild: Boolean,
    childLevelLabel: String,
    language: AppLanguage,
    isOnline: Boolean,
    offlineModeEnabled: Boolean,
    firebaseNotice: String,
    messages: List<ChatTurn>,
    isLoading: Boolean,
    voiceAssistant: VoiceAssistant,
    onLanguageChange: (AppLanguage) -> Unit,
    onSendQuestion: (String) -> Unit,
    onClearConversation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var voiceStatus by remember { mutableStateOf<String?>(null) }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceStatus = "Listening in ${language.nativeName}..."
            voiceAssistant.startListening(
                language = language,
                onResult = { spoken ->
                    voiceStatus = null
                    input = spoken
                    onSendQuestion(spoken)
                },
                onError = { err -> voiceStatus = err }
            )
        } else {
            voiceStatus = "Microphone permission declined. You can type your question anytime below."
        }
    }

    val suggestedQuestions = remember(isChild, language) {
        if (isChild) {
            when (language) {
                AppLanguage.GUJARATI -> listOf("મને એક નાની વાર્તા કહો", "ગણિતની રમત રમીએ", "છોડ કેવી રીતે ઉગે છે?")
                AppLanguage.HINDI -> listOf("मुझे एक छोटी कहानी सुनाओ", "गणित का खेल खेलें", "पौधे कैसे बढ़ते हैं?")
                AppLanguage.ENGLISH -> listOf("Tell me a short story", "Let's do a fun math quiz", "How do plants grow?")
            }
        } else {
            when (language) {
                AppLanguage.GUJARATI -> listOf("પૈસા કેવી રીતે ગણવા?", "UPI સુરક્ષા નિયમો કહો", "સીવણકામ કે ઇલેક્ટ્રિકલ કૌશલ્ય?")
                AppLanguage.HINDI -> listOf("पैसे गिनने का अभ्यास कराओ", "UPI और OTP से सुरक्षा बताओ", "सिलाई या इलेक्ट्रिकल कौशल")
                AppLanguage.ENGLISH -> listOf("Help me count money & wages", "Explain UPI and OTP safety", "Which skill course fits me?")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tutor Identity & Child Safety Header
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isChild) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (isChild) Icons.Filled.Face else Icons.Filled.Psychology,
                            contentDescription = null
                        )
                        Column {
                            Text(
                                text = if (isChild) "SAKSHAM Kids Teacher" else "SAKSHAM Adult Teacher",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isChild) "Safe AI Study Helper • Level: $childLevelLabel • Transcripts not saved"
                                else "Patient, Respectful Voice & Text Tutor",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    Row {
                        IconButton(
                            onClick = { voiceAssistant.repeatLast() },
                            modifier = Modifier.size(48.dp).testTag("ai_repeat_button")
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = "Repeat last voice reply")
                        }
                        IconButton(
                            onClick = onClearConversation,
                            modifier = Modifier.size(48.dp).testTag("ai_clear_button")
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear conversation")
                        }
                    }
                }
                LanguagePillBar(current = language, onSelect = onLanguageChange)
            }
        }

        FirebaseRequiredNoticeBanner(notice = firebaseNotice)

        if (!isOnline || offlineModeEnabled) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Offline mode active: Live cloud AI requires internet connectivity + Firebase. Local sample guidance & voice playback remain available.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (voiceStatus != null) {
            Text(
                text = voiceStatus!!,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Suggested Questions
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(suggestedQuestions) { suggestion ->
                SuggestionChip(
                    onClick = { onSendQuestion(suggestion) },
                    label = { Text(suggestion) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }

        // Conversation List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isChild) "Hello! I am SAKSHAM Kids Teacher, an AI study helper (not a human teacher or parent). Ask me for a story, math puzzle, or science question!"
                                else "Namaste! I am SAKSHAM Adult Teacher. Ask me in Gujarati, Hindi, or English—tap the microphone to speak or choose a topic above.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            ReadAloudButton(
                                textToSpeak = if (isChild) "Hello! Ask me for a story or math puzzle!"
                                else "Namaste! Ask me anything about reading, math, money, or skills.",
                                language = language,
                                onSpeak = voiceAssistant::speak,
                                label = "Listen Welcome"
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            msg.isSafeguardingNotice -> MaterialTheme.colorScheme.errorContainer
                            msg.fromUser -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 340.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = when {
                                    msg.isSafeguardingNotice -> MaterialTheme.colorScheme.onErrorContainer
                                    msg.fromUser -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (!msg.fromUser) {
                                ReadAloudButton(
                                    textToSpeak = msg.text,
                                    language = language,
                                    onSpeak = voiceAssistant::speak,
                                    label = "Repeat"
                                )
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Thinking...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Input + Microphone Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(
                onClick = {
                    val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        voiceStatus = "Listening in ${language.nativeName}..."
                        voiceAssistant.startListening(
                            language = language,
                            onResult = { spoken ->
                                voiceStatus = null
                                input = spoken
                                onSendQuestion(spoken)
                            },
                            onError = { err -> voiceStatus = err }
                        )
                    } else {
                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .testTag("ai_mic_button")
            ) {
                Icon(Icons.Filled.Mic, contentDescription = "Speak in ${language.englishName}")
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(SakshamStrings.askAiHint(language, isChild)) },
                modifier = Modifier.weight(1f).testTag("ai_text_input"),
                singleLine = true
            )

            Button(
                onClick = {
                    val q = input
                    input = ""
                    onSendQuestion(q)
                },
                enabled = input.isNotBlank() && !isLoading,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("ai_send_button"),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question")
            }
        }
    }
}
