package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.SupportedLanguage
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentLang by viewModel.currentLanguage.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var inputPrompt by remember { mutableStateOf("") }
    var requestConvertDialogForText by remember { mutableStateOf<String?>(null) }
    var convertedSuccessBanner by remember { mutableStateOf<String?>(null) }

    // Text To Speech engine
    var isTtsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var ttsInstance: TextToSpeech? = null
        ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
                ttsInstance?.language = when (currentLang) {
                    SupportedLanguage.KANNADA -> Locale("kn", "IN")
                    SupportedLanguage.HINDI -> Locale("hi", "IN")
                    SupportedLanguage.ENGLISH -> Locale.US
                }
            }
        }
        ttsInstance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    // Speech-to-Text Voice Recognizer
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.getOrNull(0)
            if (!spokenText.isNullOrBlank()) {
                inputPrompt = spokenText
            }
        }
    }

    fun launchVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    when (currentLang) {
                        SupportedLanguage.KANNADA -> "kn-IN"
                        SupportedLanguage.HINDI -> "hi-IN"
                        SupportedLanguage.ENGLISH -> "en-US"
                    }
                )
                putExtra(RecognizerIntent.EXTRA_PROMPT, if (currentLang == SupportedLanguage.KANNADA) "ನಿಮ್ಮ ಅಗತ್ಯವನ್ನು ಮಾತನಾಡಿ..." else "Speak your emergency need...")
            }
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Voice input not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    fun speakText(text: String) {
        if (isTtsReady && tts != null) {
            // Clean text from prefixes
            val cleaned = text.replace(Regex("^\\[.*?\\]\\s*"), "")
            tts.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "UTTERANCE_AI_REPLY")
        } else {
            Toast.makeText(context, "Voice synthesis initializing...", Toast.LENGTH_SHORT).show()
        }
    }

    val quickQuestions = when (currentLang) {
        SupportedLanguage.KANNADA -> listOf(
            "ಹತ್ತಿರದ ಆಹಾರ ವಿತರಣಾ ಕೇಂದ್ರಗಳು ಎಲ್ಲಿವೆ?",
            "ತುರ್ತು ವೈದ್ಯಕೀಯ ನೆರವು ಮತ್ತು ಅಂಬ್ಯುಲೆನ್ಸ್ ಬೇಕು",
            "ಪ್ರವಾಹ ರಕ್ಷಣಾ ದೋಣಿ ಸಹಾಯ ಕೋರಿ",
            "ಶುದ್ಧ ಕುಡಿಯುವ ನೀರು ಮತ್ತು ಒಣ ಆಹಾರ ಎಲ್ಲಿ ಲಭ್ಯ?"
        )
        SupportedLanguage.HINDI -> listOf(
            "निकटतम भोजन शिविर कहाँ है?",
            "आपातकालीन चिकित्सा सहायता और एम्बुलेंस चाहिए",
            "बाढ़ में नाव बचाव सहायता का अनुरोध",
            "पीने का पानी और राशन कहाँ उपलब्ध है?"
        )
        SupportedLanguage.ENGLISH -> listOf(
            "Where are active food distribution centers?",
            "Emergency medical kit and ambulance request",
            "Need immediate shelter tents for 4 people",
            "How do I volunteer for flood relief?"
        )
    }

    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0
    val lastMessageText = chatMessages.lastOrNull()?.text ?: ""

    LaunchedEffect(chatMessages.size, isAiLoading, lastMessageText) {
        val totalItems = chatMessages.size + if (isAiLoading) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = when (currentLang) {
                                        SupportedLanguage.KANNADA -> "AI ವಿಪತ್ತು ಸಹಾಯಕ"
                                        SupportedLanguage.HINDI -> "AI आपदा सहायक"
                                        SupportedLanguage.ENGLISH -> "HelpBridge AI Assistant"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Multilingual Emergency AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.regenerateLastMessage() },
                            modifier = Modifier.testTag("ai_regenerate_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Regenerate", tint = TealPrimary)
                        }
                        IconButton(
                            onClick = { viewModel.clearChat() },
                            modifier = Modifier.testTag("ai_new_chat_button")
                        ) {
                            Icon(Icons.Default.AddComment, contentDescription = "New Chat", tint = TealPrimary)
                        }
                        IconButton(
                            onClick = {
                                val nextLang = when (currentLang) {
                                    SupportedLanguage.ENGLISH -> SupportedLanguage.KANNADA
                                    SupportedLanguage.KANNADA -> SupportedLanguage.HINDI
                                    SupportedLanguage.HINDI -> SupportedLanguage.ENGLISH
                                }
                                viewModel.setLanguage(nextLang)
                            },
                            modifier = Modifier.testTag("ai_lang_toggle")
                        ) {
                            Surface(
                                color = TealContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = currentLang.code.uppercase(),
                                    color = TealDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    colors = modernTopBarColors()
                )
                HorizontalDivider(thickness = 1.dp, color = Slate200)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            // Conversion notification banner
            if (convertedSuccessBanner != null) {
                Surface(
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.fillMaxWidth().testTag("ai_req_converted_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = convertedSuccessBanner ?: "",
                                color = Color(0xFF15803D),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        IconButton(onClick = { convertedSuccessBanner = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Quick Suggestion Chips (collapsed when keyboard is open)
            if (!isKeyboardOpen) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickQuestions) { q ->
                        SuggestionChip(
                            onClick = { viewModel.sendChatbotMessage(q) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Color.White,
                                labelColor = Slate800
                            ),
                            border = BorderStroke(1.dp, Slate200),
                            label = { Text(q, maxLines = 1, fontSize = 12.sp) },
                            modifier = Modifier.testTag("chip_prompt")
                        )
                    }
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(chatMessages) { msg ->
                    val isUser = msg.sender == "user"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isUser) 16.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 16.dp
                            ),
                            color = if (isUser) HeroNavyStart else Color.White,
                            border = if (isUser) null else BorderStroke(1.dp, Slate200),
                            shadowElevation = if (isUser) 1.dp else 1.dp,
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (isUser) Color.White else Slate900,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                // Action buttons for AI messages (Read aloud & Convert to Help Request)
                                if (!isUser) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { speakText(msg.text) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = "Read Aloud", modifier = Modifier.size(16.dp), tint = TealPrimary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Read Aloud", fontSize = 11.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                                        }

                                        FilledTonalButton(
                                            onClick = { requestConvertDialogForText = msg.text },
                                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmergencyRedLight, contentColor = EmergencyRed),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.testTag("convert_ai_to_request_btn")
                                        ) {
                                            Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Log as Request", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isAiLoading) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = TealPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "HelpBridge AI is generating triage guidance...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate700
                            )
                        }
                    }
                }
            }

            // Input Bar with Voice Input & Send
            Surface(
                shadowElevation = 2.dp,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
            ) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = Slate200)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { launchVoiceInput() },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Slate100),
                            modifier = Modifier.testTag("ai_voice_button")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = TealPrimary)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedTextField(
                            value = inputPrompt,
                            onValueChange = { inputPrompt = it },
                            placeholder = { Text("Ask for food, shelter, medicine...") },
                            colors = modernOutlinedTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_input_field"),
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (inputPrompt.isNotBlank()) {
                                    viewModel.sendChatbotMessage(inputPrompt)
                                    inputPrompt = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = TealPrimary),
                            modifier = Modifier.testTag("ai_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog to Convert AI Advice into an Official Help Request
    if (requestConvertDialogForText != null) {
        val rawText = requestConvertDialogForText ?: ""
        var userNotes by remember { mutableStateOf("") }
        var addressLocation by remember { mutableStateOf(currentUser.location) }

        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { requestConvertDialogForText = null },
            icon = { Icon(Icons.Default.AddAlert, contentDescription = null, tint = EmergencyRed) },
            title = { Text("Convert to Official Emergency Request", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "HelpBridge AI will categorize this need, compute urgency, and broadcast it to nearest volunteers and relief units.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    OutlinedTextField(
                        value = addressLocation,
                        onValueChange = { addressLocation = it },
                        label = { Text("Delivery Location / Landmark") },
                        colors = modernOutlinedTextFieldColors(EmergencyRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = userNotes,
                        onValueChange = { userNotes = it },
                        label = { Text("Additional notes (e.g., number of people)") },
                        placeholder = { Text("3 elders stranded, urgent insulin required") },
                        colors = modernOutlinedTextFieldColors(EmergencyRed),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val fullDescription = if (userNotes.isNotBlank()) "$userNotes (${rawText.take(120)}...)" else rawText
                        val req = viewModel.submitHelpRequest(
                            description = fullDescription,
                            address = addressLocation
                        )
                        convertedSuccessBanner = "Help Request ${req.id} Created! Matched to closest relief units."
                        requestConvertDialogForText = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) {
                    Text("Confirm & Submit SOS", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { requestConvertDialogForText = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
