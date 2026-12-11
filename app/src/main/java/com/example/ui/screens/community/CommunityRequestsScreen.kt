package com.example.ui.screens.community

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
fun CommunityRequestsScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val allRequests by viewModel.helpRequests.collectAsState()
    val syncState by viewModel.syncState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<HelpCategory?>(null) }
    var selectedUrgency by remember { mutableStateOf<UrgencyLevel?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: All Requests, 1: My Aid Offers

    var requestToViewDetails by remember { mutableStateOf<HelpRequest?>(null) }
    var requestToOfferHelp by remember { mutableStateOf<HelpRequest?>(null) }
    var successOfferMessage by remember { mutableStateOf<String?>(null) }

    // Filter requests
    val filteredRequests = remember(allRequests, searchQuery, selectedCategory, selectedUrgency, selectedTab, currentUser.id) {
        allRequests.filter { req ->
            val matchesTab = if (selectedTab == 1) {
                req.assignedVolunteerId == currentUser.id
            } else {
                true
            }
            val matchesSearch = searchQuery.isBlank() ||
                    req.description.contains(searchQuery, ignoreCase = true) ||
                    req.address.contains(searchQuery, ignoreCase = true) ||
                    req.requesterName.contains(searchQuery, ignoreCase = true) ||
                    req.id.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategory == null || req.category == selectedCategory
            val matchesUrg = selectedUrgency == null || req.urgency == selectedUrgency
            matchesTab && matchesSearch && matchesCat && matchesUrg
        }
    }

    val myOffersCount = remember(allRequests, currentUser.id) {
        allRequests.count { it.assignedVolunteerId == currentUser.id }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Community Assistance Hub",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                            Text(
                                text = if (syncState.isOfflineMode) "Operating from Local Persistent Cache" else "Live Real-time Firestore Sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (syncState.isOfflineMode) AmberWarning else TealPrimary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("community_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        FilledTonalButton(
                            onClick = { viewModel.toggleOfflineMode() },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (syncState.isOfflineMode) AmberLight else TealContainer,
                                contentColor = if (syncState.isOfflineMode) AmberWarning else TealDark
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp).testTag("community_offline_toggle"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (syncState.isOfflineMode) "Go Online" else "Offline Mode",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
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
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // Success alert if aid was offered
            successOfferMessage?.let { msg ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ModernGreenLight),
                        border = BorderStroke(1.dp, ModernGreen.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("offer_success_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ModernGreen)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Aid Offer Registered!",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = msg,
                                    color = Color(0xFF166534),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = { successOfferMessage = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF15803D))
                            }
                        }
                    }
                }
            }

            // Tabs: All Requests vs My Aid Commitments
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = TealPrimary,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                height = 3.dp,
                                color = TealPrimary
                            )
                        }
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                        .testTag("community_tabs")
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "All Requests (${allRequests.size})",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 0) TealPrimary else Slate600
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "My Offers (${myOffersCount})",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 1) TealPrimary else Slate600
                            )
                        }
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by description, address, requester...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TealPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    colors = modernOutlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("community_search_bar"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // Category Filter Row
            item {
                Column {
                    Text(
                        text = "Filter by Need Category",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("category_filter_row")
                    ) {
                        item {
                            val isSelected = selectedCategory == null
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = null },
                                colors = modernFilterChipColors(),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Slate200,
                                    selectedBorderColor = TealPrimary
                                ),
                                label = { Text("All Needs") }
                            )
                        }
                        items(HelpCategory.entries) { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                colors = modernFilterChipColors(),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Slate200,
                                    selectedBorderColor = TealPrimary
                                ),
                                label = { Text(cat.displayName) }
                            )
                        }
                    }
                }
            }

            // Urgency Filter Row
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text(
                            text = "Urgency:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Slate600
                        )
                    }
                    items(UrgencyLevel.entries) { urg ->
                        val isSelected = selectedUrgency == urg
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedUrgency = if (selectedUrgency == urg) null else urg },
                            colors = modernFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = Slate200,
                                selectedBorderColor = TealPrimary
                            ),
                            label = { Text(urg.label, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Results count banner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Displaying ${filteredRequests.size} Active Requests",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Slate700
                    )
                    Surface(
                        color = if (syncState.isFromCache) AmberLight else ModernGreenLight,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (syncState.isFromCache) "Local Cache" else "Cloud Synced",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (syncState.isFromCache) Color(0xFF92400E) else Color(0xFF15803D),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (filteredRequests.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (selectedTab == 1) "No Aid Commitments Yet" else "No Requests Match Your Filter",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900
                            )
                            Text(
                                text = if (selectedTab == 1) "Select any active distress request and click 'Offer Help' to assist your community!" else "Try adjusting your search terms or filter selections.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                items(filteredRequests, key = { it.id }) { req ->
                    val distance = remember(req.latitude, req.longitude) {
                        AiTriageEngine.calculateDistanceKm(
                            currentUser.latitude,
                            currentUser.longitude,
                            req.latitude,
                            req.longitude
                        )
                    }

                    CommunityRequestCard(
                        request = req,
                        distanceKm = distance,
                        isOfferedByMe = req.assignedVolunteerId == currentUser.id,
                        onViewDetails = { requestToViewDetails = req },
                        onOfferHelp = { requestToOfferHelp = req }
                    )
                }
            }
        }
    }

    // View Details Dialog
    requestToViewDetails?.let { req ->
        val distance = remember(req.latitude, req.longitude) {
            AiTriageEngine.calculateDistanceKm(currentUser.latitude, currentUser.longitude, req.latitude, req.longitude)
        }

        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { requestToViewDetails = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(req.urgency.colorHex),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${req.urgency.label} Priority",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${req.id} • ${req.category.displayName}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = req.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate900
                    )

                    HorizontalDivider()

                    DetailRow(icon = Icons.Default.Person, label = "Requester", value = "${req.requesterName} (${req.requesterPhone.ifBlank { "Unlisted" }})")
                    DetailRow(icon = Icons.Default.LocationOn, label = "Landmark", value = "${req.address} (~${"%.1f".format(distance)} km away)")
                    DetailRow(icon = Icons.Default.GpsFixed, label = "GPS Coords", value = "${"%.4f".format(req.latitude)}, ${"%.4f".format(req.longitude)}")
                    DetailRow(icon = Icons.Default.Info, label = "Status", value = req.status)

                    if (!req.assignedVolunteerName.isNullOrBlank()) {
                        DetailRow(
                            icon = Icons.Default.VolunteerActivism,
                            label = "Volunteer Assigned",
                            value = "${req.assignedVolunteerName} (${req.volunteerOfferType ?: "General Relief"} - ETA: ${req.volunteerEta ?: "En route"})"
                        )
                    }
                    if (!req.volunteerNotes.isNullOrBlank()) {
                        DetailRow(icon = Icons.AutoMirrored.Filled.Notes, label = "Volunteer Notes", value = req.volunteerNotes)
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (req.requesterPhone.isNotBlank()) {
                        FilledTonalButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${req.requesterPhone}"))
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call", fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = {
                            val target = requestToViewDetails
                            requestToViewDetails = null
                            requestToOfferHelp = target
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                    ) {
                        Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (req.assignedVolunteerId == currentUser.id) "Update Offer" else "Offer Help")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { requestToViewDetails = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Offer Help Modal Dialog
    requestToOfferHelp?.let { req ->
        var selectedOfferType by remember { mutableStateOf("Food & Water Support") }
        var arrivalEta by remember { mutableStateOf("20-30 mins") }
        var volunteerNotes by remember { mutableStateOf("") }

        val offerOptions = listOf(
            "Food & Water Support",
            "Medical / First Aid",
            "Transportation / Rescue",
            "Shelter Supplies",
            "On-Site Volunteer Hands"
        )

        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { requestToOfferHelp = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Handshake, contentDescription = null, tint = TealPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Offer Help: ${req.id}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Beneficiary: ${req.requesterName} • ${req.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )

                    Text(
                        text = "Select Support You Can Provide:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(offerOptions) { opt ->
                            val isSelected = selectedOfferType == opt
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedOfferType = opt },
                                colors = modernFilterChipColors(),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Slate200,
                                    selectedBorderColor = TealPrimary
                                ),
                                label = { Text(opt, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = arrivalEta,
                        onValueChange = { arrivalEta = it },
                        label = { Text("Estimated Arrival Time (ETA)") },
                        placeholder = { Text("e.g. 15 mins, 1 hour, Immediate") },
                        colors = modernOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("offer_eta_field"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = volunteerNotes,
                        onValueChange = { volunteerNotes = it },
                        label = { Text("Message to Beneficiary / Resources Brought") },
                        placeholder = { Text("e.g., 'Bringing 10 dry meal packets & bottled water in my car.'") },
                        colors = modernOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().height(90.dp).testTag("offer_notes_field")
                    )

                    Surface(
                        color = TealContainer,
                        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = TealDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Your contact (${currentUser.phone}) will be shared for coordination.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TealDark
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.offerHelpToRequest(
                            requestId = req.id,
                            offerType = selectedOfferType,
                            eta = arrivalEta,
                            notes = volunteerNotes
                        )
                        successOfferMessage = "You successfully offered $selectedOfferType for request ${req.id}!"
                        requestToOfferHelp = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier.testTag("confirm_offer_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("COMMIT AID OFFER", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { requestToOfferHelp = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CommunityRequestCard(
    request: HelpRequest,
    distanceKm: Double,
    isOfferedByMe: Boolean,
    onViewDetails: () -> Unit,
    onOfferHelp: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isOfferedByMe) 1.5.dp else 1.dp, if (isOfferedByMe) TealPrimary else Slate200),
        modifier = Modifier.fillMaxWidth().testTag("community_request_card_${request.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Category, Urgency, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val catAccent = when (request.category) {
                        HelpCategory.FOOD -> AmberWarning
                        HelpCategory.TRANSPORTATION -> ModernIndigo
                        HelpCategory.SHELTER -> ModernPurple
                        HelpCategory.ELDERLY_CARE -> TealPrimary
                        HelpCategory.DISABILITY_SUPPORT -> ModernIndigo
                        HelpCategory.OTHER -> Slate600
                        HelpCategory.EMERGENCY -> EmergencyRed
                    }
                    Surface(
                        color = catAccent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (request.category) {
                                    HelpCategory.FOOD -> Icons.Default.Restaurant
                                    HelpCategory.TRANSPORTATION -> Icons.Default.DirectionsCar
                                    HelpCategory.SHELTER -> Icons.Default.Home
                                    HelpCategory.ELDERLY_CARE -> Icons.Default.Elderly
                                    HelpCategory.DISABILITY_SUPPORT -> Icons.Default.Accessible
                                    HelpCategory.OTHER -> Icons.Default.VolunteerActivism
                                    HelpCategory.EMERGENCY -> Icons.Default.Warning
                                },
                                contentDescription = null,
                                tint = catAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = request.category.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = catAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        color = Color(request.urgency.colorHex),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = request.urgency.label,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    color = when (request.status) {
                        "Resolved", "Completed" -> Color(0xFFDCFCE7)
                        "Accepted" -> Color(0xFFE0F2FE)
                        "In Progress" -> Color(0xFFEFF6FF)
                        "Rejected", "Cancelled" -> Slate100
                        else -> Color(0xFFFEF3C7)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isOfferedByMe) "Assigned to You" else request.status,
                        color = when (request.status) {
                            "Resolved", "Completed" -> Color(0xFF15803D)
                            "Accepted" -> TealPrimary
                            "In Progress" -> BlueInfo
                            "Rejected", "Cancelled" -> Slate600
                            else -> AmberWarning
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title & Description
            if (request.title.isNotBlank()) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TealDark
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = request.description,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Slate900,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Location & Requester
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Slate700, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${request.address} • ~${"%.1f".format(distanceKm)} km away",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700
                )
            }

            if (!request.assignedVolunteerName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Handshake, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Helper: ${request.assignedVolunteerName} (${request.volunteerOfferType ?: "Aid"} • ETA: ${request.volunteerEta ?: "En Route"})",
                        style = MaterialTheme.typography.labelSmall,
                        color = TealDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val isClaimedByOther = !request.assignedVolunteerId.isNullOrBlank() && !isOfferedByMe
            val isClosed = request.status in listOf("Resolved", "Completed", "Cancelled", "Rejected")

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f).height(40.dp).testTag("view_details_${request.id}"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Details", fontSize = 12.sp)
                }

                Button(
                    onClick = onOfferHelp,
                    enabled = !isClaimedByOther && !isClosed,
                    modifier = Modifier.weight(1.2f).height(40.dp).testTag("offer_help_${request.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOfferedByMe) TealDark else TealPrimary,
                        disabledContainerColor = Slate200,
                        disabledContentColor = Slate600
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = if (isClaimedByOther) Icons.Default.Lock else Icons.Default.Handshake,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isOfferedByMe -> "Update Aid"
                            isClaimedByOther -> "Claimed"
                            isClosed -> request.status
                            else -> "Offer Help"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp).padding(top = 2.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Slate700)
            Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = Slate900)
        }
    }
}
