package com.example.ui.screens.dashboard

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiTriageEngine
import com.example.data.model.HelpCategory
import com.example.data.model.HelpRequest
import com.example.data.model.UrgencyLevel
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDashboardScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit,
    onOpenRadar: () -> Unit,
    onNavigateToTracking: (String) -> Unit = {},
    onNavigateToMessages: (String) -> Unit = {},
    onNavigateToComplaints: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val requests by viewModel.helpRequests.collectAsState()
    val feedbackList by viewModel.feedbackList.collectAsState()
    val syncState by viewModel.syncState.collectAsState()

    var titleText by remember { mutableStateOf("") }
    var requestText by remember { mutableStateOf("") }
    var addressText by remember { mutableStateOf(currentUser.location) }
    var requiredDateText by remember { mutableStateOf("Immediate") }
    var contactPref by remember { mutableStateOf("In-App & Phone") }
    var selectedCategoryOverride by remember { mutableStateOf<HelpCategory?>(null) }
    var selectedUrgencyOverride by remember { mutableStateOf<UrgencyLevel?>(null) }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    var submittedMessage by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") }

    var requestToCancel by remember { mutableStateOf<HelpRequest?>(null) }
    var requestToEdit by remember { mutableStateOf<HelpRequest?>(null) }
    var requestToDelete by remember { mutableStateOf<HelpRequest?>(null) }
    var requestToRate by remember { mutableStateOf<HelpRequest?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri.toString()
        }
    }

    val liveAiClassification = remember(requestText) {
        if (requestText.isNotBlank()) AiTriageEngine.classifyNeed(requestText) else null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("User Dashboard & Requests", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("user_dash_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        FilledTonalButton(
                            onClick = onOpenRadar,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = ModernBlueLight,
                                contentColor = ModernBlue
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp).testTag("dash_radar_btn")
                        ) {
                            Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Radar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    colors = modernTopBarColors()
                )
                HorizontalDivider(thickness = 1.dp, color = Slate200)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Modern Gradient Profile Summary Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("user_profile_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(HeroNavyStart, HeroSlateMid, TealDark)))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF2DD4BF))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${currentUser.email} • ${currentUser.phone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "Location: ${currentUser.location}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            Surface(
                                color = TealPrimary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = currentUser.role.roleName.uppercase(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Submit Help Request Card with Real-time AI NLP Classification
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("submit_request_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Submit Distress Request (AI Triage)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = titleText,
                            onValueChange = { titleText = it },
                            label = { Text("Request Title (e.g., Need Baby Milk & Water)") },
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("req_title_field")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = requestText,
                            onValueChange = { requestText = it },
                            label = { Text("Describe your need in natural language*") },
                            placeholder = { Text("e.g. 'I need medicine for my father' or 'Accident near silk board'") },
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("req_desc_field")
                        )

                        liveAiClassification?.let { nlp ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = TealContainer,
                                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "AI Detected: ${nlp.category.displayName}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TealDark
                                        )
                                        Text(
                                            text = "${(nlp.confidence * 100).toInt()}% confidence • ${nlp.reasoning}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate700,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Surface(
                                        color = Color(nlp.urgency.colorHex),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${nlp.urgency.label} Urgency",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Category (Optional override — Auto AI by default)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Slate700
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategoryOverride == null,
                                    onClick = { selectedCategoryOverride = null },
                                    colors = modernFilterChipColors(),
                                    label = { Text("Auto (AI)", fontSize = 11.sp) }
                                )
                            }
                            items(HelpCategory.entries.filter { it != HelpCategory.SHELTER }) { cat ->
                                FilterChip(
                                    selected = selectedCategoryOverride == cat,
                                    onClick = { selectedCategoryOverride = cat },
                                    colors = modernFilterChipColors(),
                                    label = { Text(cat.displayName, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Priority Level",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Slate700
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedUrgencyOverride == null,
                                    onClick = { selectedUrgencyOverride = null },
                                    colors = modernFilterChipColors(),
                                    label = { Text("Auto (AI)", fontSize = 11.sp) }
                                )
                            }
                            items(UrgencyLevel.entries) { urg ->
                                FilterChip(
                                    selected = selectedUrgencyOverride == urg,
                                    onClick = { selectedUrgencyOverride = urg },
                                    colors = modernFilterChipColors(),
                                    label = { Text(urg.label, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = addressText,
                            onValueChange = { addressText = it },
                            label = { Text("Location Landmark / Address*") },
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("req_address_field"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = requiredDateText,
                                onValueChange = { requiredDateText = it },
                                label = { Text("Needed By") },
                                colors = modernOutlinedTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("req_date_field")
                            )
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                border = BorderStroke(1.dp, if (selectedImageUri != null) TealPrimary else Slate300),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(54.dp).testTag("req_attach_photo_btn")
                            ) {
                                Icon(
                                    imageVector = if (selectedImageUri != null) Icons.Default.CheckCircle else Icons.Default.AddAPhoto,
                                    contentDescription = "Attach optional photo",
                                    tint = if (selectedImageUri != null) TealPrimary else Slate700,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selectedImageUri != null) "Photo Added" else "Photo",
                                    fontSize = 12.sp,
                                    color = if (selectedImageUri != null) TealPrimary else Slate700
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("In-App & Phone", "Phone Call", "In-App Chat").forEach { pref ->
                                FilterChip(
                                    selected = contactPref == pref,
                                    onClick = { contactPref = pref },
                                    colors = modernFilterChipColors(),
                                    label = { Text(pref, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (requestText.isNotBlank()) {
                                    val req = viewModel.submitHelpRequest(
                                        description = requestText,
                                        address = addressText,
                                        title = titleText,
                                        categoryOverride = selectedCategoryOverride,
                                        urgencyOverride = selectedUrgencyOverride,
                                        requiredDate = requiredDateText,
                                        contactPreference = contactPref,
                                        imageUri = selectedImageUri
                                    )
                                    submittedMessage = "Request ${req.id} Logged! Priority: ${req.urgency.label}"
                                    titleText = ""
                                    requestText = ""
                                    selectedCategoryOverride = null
                                    selectedUrgencyOverride = null
                                    selectedImageUri = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("req_submit_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SUBMIT REQUEST & RUN MATCHING ENGINE", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        if (submittedMessage.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = submittedMessage,
                                color = ModernGreen,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Persistent Offline Cache Status Bar
            item {
                val cacheAccent = if (syncState.isOfflineMode) AmberWarning else ModernGreen
                val cacheBg = if (syncState.isOfflineMode) AmberLight else ModernGreenLight
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (syncState.isOfflineMode) AmberWarning.copy(alpha = 0.5f) else Slate200),
                    modifier = Modifier.fillMaxWidth().testTag("dashboard_cache_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cacheBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (syncState.isOfflineMode) Icons.Default.CloudOff else Icons.Default.Storage,
                                    contentDescription = null,
                                    tint = cacheAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (syncState.isOfflineMode) "Offline Cache Active" else "Firestore Persistent Storage",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Slate900
                                )
                                Text(
                                    text = "${requests.size} requests cached • Zero-latency offline read",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = { viewModel.toggleOfflineMode() },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = cacheBg,
                                contentColor = cacheAccent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (syncState.isOfflineMode) "Go Online" else "Go Offline",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // My Request History & Status Tracking
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Help Requests (${requests.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate900
                        )
                        Surface(
                            color = TealContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Cached Offline",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by ID, category, or location...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TealPrimary) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Slate500)
                                }
                            }
                        },
                        colors = modernOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("user_search_requests"),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    val statuses = listOf("ALL", "Pending", "Available", "Accepted", "In Progress", "Completed", "Resolved", "Rejected", "Cancelled")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(statuses) { st ->
                            val isSelected = selectedStatusFilter == st
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStatusFilter = st },
                                colors = modernFilterChipColors(),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Slate200,
                                    selectedBorderColor = TealPrimary
                                ),
                                label = { Text(st, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                modifier = Modifier.testTag("filter_status_$st")
                            )
                        }
                    }
                }
            }

            val filteredList = requests.filter { req ->
                val matchesSearch = searchQuery.isBlank() ||
                        req.id.contains(searchQuery, ignoreCase = true) ||
                        req.title.contains(searchQuery, ignoreCase = true) ||
                        req.category.displayName.contains(searchQuery, ignoreCase = true) ||
                        req.description.contains(searchQuery, ignoreCase = true) ||
                        req.address.contains(searchQuery, ignoreCase = true)

                val matchesStatus = selectedStatusFilter == "ALL" || req.status.equals(selectedStatusFilter, ignoreCase = true)
                matchesSearch && matchesStatus
            }

            if (filteredList.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Inbox, contentDescription = null, tint = Slate400, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No matching requests found", style = MaterialTheme.typography.bodyMedium, color = Slate600)
                        }
                    }
                }
            }

            items(filteredList) { req ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("user_request_card_${req.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(req.urgency.colorHex),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${req.urgency.label} Priority",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = when (req.status) {
                                    "Resolved", "Completed" -> ModernGreenLight
                                    "In Progress", "Dispatched", "Accepted" -> ModernBlueLight
                                    "Cancelled", "Rejected" -> Slate100
                                    else -> AmberLight
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = req.status.uppercase(),
                                    color = when (req.status) {
                                        "Resolved", "Completed" -> ModernGreen
                                        "In Progress", "Dispatched", "Accepted" -> ModernBlue
                                        "Cancelled", "Rejected" -> Slate600
                                        else -> AmberWarning
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${req.id} • ${req.category.displayName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TealPrimary
                        )

                        if (req.title.isNotBlank()) {
                            Text(
                                text = req.title,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                        }

                        Text(
                            text = req.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate900
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Slate400, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${req.address} • Needed: ${req.requiredDate} • ${req.contactPreference}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                        }

                        if (!req.imageUri.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = ModernBlueLight,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = ModernBlue, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Photo Attachment Linked", fontSize = 11.sp, color = ModernBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        if (!req.assignedVolunteerName.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = Slate50,
                                border = BorderStroke(1.dp, Slate200),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Assigned Responder: ${req.assignedVolunteerName} (${req.volunteerOfferType ?: "Field Dispatch"})",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                        color = Slate900
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.evaluateMatchingForRequest(req)
                                    onOpenRadar()
                                },
                                border = BorderStroke(1.dp, Slate300),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700),
                                modifier = Modifier.weight(1f).height(38.dp).testTag("view_matched_${req.id}"),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(14.dp), tint = ModernBlue)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Radar", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = { onNavigateToTracking(req.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier.weight(1f).height(38.dp).testTag("track_lifecycle_${req.id}"),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tracking", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            if (req.status !in listOf("Resolved", "Completed", "Cancelled", "Rejected")) {
                                OutlinedButton(
                                    onClick = { requestToCancel = req },
                                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                    modifier = Modifier.height(38.dp).testTag("cancel_btn_${req.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(14.dp), tint = EmergencyRed)
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Cancel", fontSize = 11.sp, color = EmergencyRed, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        // Secondary Actions Row: Edit, Delete, Message Volunteer, Rate Volunteer
                        val existingFeedback = feedbackList.firstOrNull { it.requestId == req.id }
                        val canEdit = req.status in listOf("Pending", "Approved", "Available")
                        val canDelete = req.status in listOf("Pending", "Available", "Cancelled", "Rejected") || viewModel.isUserAdmin()
                        val hasVolunteer = !req.assignedVolunteerId.isNullOrBlank()
                        val canRate = (req.status == "Completed" || req.status == "Resolved") && hasVolunteer && existingFeedback == null

                        if (canEdit || canDelete || hasVolunteer || canRate || existingFeedback != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (canEdit) {
                                    OutlinedButton(
                                        onClick = { requestToEdit = req },
                                        border = BorderStroke(1.dp, Slate300),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(34.dp).testTag("edit_req_btn_${req.id}"),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = Slate700)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", fontSize = 11.sp, color = Slate700)
                                    }
                                }
                                if (canDelete) {
                                    OutlinedButton(
                                        onClick = { requestToDelete = req },
                                        border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(34.dp).testTag("delete_req_btn_${req.id}"),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(13.dp), tint = EmergencyRed)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Delete", fontSize = 11.sp, color = EmergencyRed)
                                    }
                                }
                                if (hasVolunteer) {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.openOrCreateConversation(req.id)
                                            onNavigateToMessages(req.id)
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = ModernBlueLight,
                                            contentColor = ModernBlue
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(34.dp).testTag("msg_vol_btn_${req.id}"),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Message", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (canRate) {
                                    Button(
                                        onClick = { requestToRate = req },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberWarning),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(34.dp).testTag("rate_vol_btn_${req.id}"),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Rate Helper", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                } else if (existingFeedback != null) {
                                    Surface(
                                        color = AmberLight,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Rated ★ ${existingFeedback.rating}/5",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (requestToCancel != null) {
            AlertDialog(
                containerColor = Color.White,
                onDismissRequest = { requestToCancel = null },
                title = { Text("Cancel Distress Request?") },
                text = {
                    Text(
                        "Are you sure you want to cancel request #${requestToCancel?.id}? Dispatched responders and volunteers will be notified to halt assistance."
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            requestToCancel?.id?.let { id ->
                                viewModel.cancelHelpRequest(id, "Requester cancelled assistance ticket.")
                            }
                            requestToCancel = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                    ) {
                        Text("Confirm Cancellation")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { requestToCancel = null }) {
                        Text("Keep Active")
                    }
                }
            )
        }

        requestToEdit?.let { target ->
            var editTitle by remember(target.id) { mutableStateOf(target.title) }
            var editDesc by remember(target.id) { mutableStateOf(target.description) }
            var editAddress by remember(target.id) { mutableStateOf(target.address) }
            var editDate by remember(target.id) { mutableStateOf(target.requiredDate) }
            var editCategory by remember(target.id) { mutableStateOf(target.category) }
            var editUrgency by remember(target.id) { mutableStateOf(target.urgency) }

            AlertDialog(
                containerColor = Color.White,
                onDismissRequest = { requestToEdit = null },
                title = { Text("Edit Request #${target.id}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            label = { Text("Title") },
                            colors = modernOutlinedTextFieldColors(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editDesc,
                            onValueChange = { editDesc = it },
                            label = { Text("Description") },
                            colors = modernOutlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().height(90.dp)
                        )
                        OutlinedTextField(
                            value = editAddress,
                            onValueChange = { editAddress = it },
                            label = { Text("Location / Address") },
                            colors = modernOutlinedTextFieldColors(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editDate,
                            onValueChange = { editDate = it },
                            label = { Text("Needed By") },
                            colors = modernOutlinedTextFieldColors(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Category", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(HelpCategory.entries.filter { it != HelpCategory.SHELTER }) { cat ->
                                FilterChip(
                                    selected = editCategory == cat,
                                    onClick = { editCategory = cat },
                                    colors = modernFilterChipColors(),
                                    label = { Text(cat.displayName, fontSize = 11.sp) }
                                )
                            }
                        }
                        Text("Priority", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(UrgencyLevel.entries) { urg ->
                                FilterChip(
                                    selected = editUrgency == urg,
                                    onClick = { editUrgency = urg },
                                    colors = modernFilterChipColors(),
                                    label = { Text(urg.label, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val (ok, msg) = viewModel.editHelpRequest(
                                requestId = target.id,
                                title = editTitle,
                                description = editDesc,
                                category = editCategory,
                                urgency = editUrgency,
                                address = editAddress,
                                requiredDate = editDate,
                                contactPreference = target.contactPreference
                            )
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (ok) requestToEdit = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                    ) {
                        Text("Save Updates")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { requestToEdit = null }) { Text("Cancel") }
                }
            )
        }

        requestToDelete?.let { target ->
            AlertDialog(
                containerColor = Color.White,
                onDismissRequest = { requestToDelete = null },
                title = { Text("Delete Request #${target.id}?", fontWeight = FontWeight.Bold) },
                text = { Text("This permanently removes eligible request #${target.id} from the platform.") },
                confirmButton = {
                    Button(
                        onClick = {
                            val (_, msg) = viewModel.deleteHelpRequest(target.id)
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            requestToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { requestToDelete = null }) { Text("Keep") }
                }
            )
        }

        requestToRate?.let { target ->
            var stars by remember(target.id) { mutableStateOf(5) }
            var comment by remember(target.id) { mutableStateOf("") }

            AlertDialog(
                containerColor = Color.White,
                onDismissRequest = { requestToRate = null },
                title = { Text("Rate ${target.assignedVolunteerName ?: "Volunteer"}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Share feedback for #${target.id} (${target.title.ifBlank { target.category.displayName }}):",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate700
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            (1..5).forEach { value ->
                                IconButton(
                                    onClick = { stars = value },
                                    modifier = Modifier.testTag("rate_star_$value")
                                ) {
                                    Icon(
                                        imageVector = if (value <= stars) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "$value stars",
                                        tint = AmberWarning,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            label = { Text("Feedback Comment") },
                            placeholder = { Text("Describe the volunteer's help...") },
                            colors = modernOutlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().height(90.dp).testTag("rate_comment_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val (ok, msg) = viewModel.submitVolunteerFeedback(target.id, stars, comment)
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (ok) requestToRate = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier.testTag("submit_feedback_btn")
                    ) {
                        Text("Submit Feedback")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { requestToRate = null }) { Text("Cancel") }
                }
            )
        }
    }
}
