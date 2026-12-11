package com.example.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiTriageEngine
import com.example.data.model.HelpCategory
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolunteerDashboardScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit,
    onNavigateToMessages: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val requests by viewModel.helpRequests.collectAsState()
    val volunteers by viewModel.volunteers.collectAsState()
    val feedbackList by viewModel.feedbackList.collectAsState()

    val volunteerProfile = remember(volunteers, currentUser) {
        viewModel.getCurrentVolunteerProfile()
    }

    var availabilityStatus by remember(volunteerProfile?.id) {
        mutableStateOf(volunteerProfile?.availability ?: "Available 24/7")
    }
    val allSkills = listOf(
        "First Aid",
        "Vehicle Driving",
        "Boat Rescue",
        "Food Distribution",
        "Trauma Triage",
        "Heavy Lifter",
        "Kannada Interpreter",
        "Elderly Care"
    )
    var selectedSkills by remember(volunteerProfile?.id) {
        mutableStateOf(volunteerProfile?.skills?.toSet() ?: setOf("First Aid", "Vehicle Driving", "Food Distribution"))
    }

    var selectedTab by remember { mutableStateOf(0) } // 0=Available, 1=My Active, 2=Completed, 3=Ratings
    var searchQuery by remember { mutableStateOf("") }
    var locationFilter by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<HelpCategory?>(null) }

    val availableRequests = requests.filter { it.status in listOf("Pending", "Approved", "Available") }
    val activeTasks = requests.filter {
        it.status in listOf("Accepted", "Dispatched", "In Progress") &&
                (it.assignedVolunteerId == currentUser.id || it.assignedVolunteerId == volunteerProfile?.id)
    }
    val completedTasks = requests.filter {
        it.status in listOf("Completed", "Resolved") &&
                (it.assignedVolunteerId == currentUser.id || it.assignedVolunteerId == volunteerProfile?.id || viewModel.isUserAdmin())
    }
    val myFeedback = feedbackList.filter {
        it.volunteerId == currentUser.id || it.volunteerId == volunteerProfile?.id || viewModel.isUserAdmin()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Volunteer Hub", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("vol_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToMessages, modifier = Modifier.testTag("vol_messages_icon")) {
                            Icon(Icons.Default.Forum, contentDescription = "Messages", tint = ModernBlue)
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
            // Volunteer Profile & Persistent Availability/Skills Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, ModernBlue),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("vol_status_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ModernBlueLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = ModernBlue)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Volunteer: ${currentUser.name}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Slate900
                                    )
                                    Text(
                                        text = "${volunteerProfile?.location ?: currentUser.location} • Rating: ${volunteerProfile?.rating ?: 4.9} ★ • ${volunteerProfile?.completedTasksCount ?: completedTasks.size} completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500
                                    )
                                }
                            }
                            Surface(
                                color = if (availabilityStatus.contains("Available")) ModernGreen else AmberWarning,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = availabilityStatus,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Set Operational Availability",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate700
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Available 24/7", "On Call", "Busy").forEach { st ->
                                val selected = availabilityStatus == st
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        availabilityStatus = st
                                        viewModel.updateVolunteerProfile(selectedSkills.toList(), st, currentUser.location)
                                    },
                                    colors = modernFilterChipColors(ModernBlue, ModernBlueLight, ModernBlueDark),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = Slate200,
                                        selectedBorderColor = ModernBlue
                                    ),
                                    label = { Text(st, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "My Verified Skills (Synced to Profile)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate700
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allSkills) { skill ->
                                val selected = selectedSkills.contains(skill)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedSkills = if (selected) selectedSkills - skill else selectedSkills + skill
                                        viewModel.updateVolunteerProfile(selectedSkills.toList(), availabilityStatus, currentUser.location)
                                    },
                                    colors = modernFilterChipColors(ModernBlue, ModernBlueLight, ModernBlueDark),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = Slate200,
                                        selectedBorderColor = ModernBlue
                                    ),
                                    label = { Text(skill, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // Tab Bar: Available, My Active, Completed, Ratings
            item {
                val tabs = listOf(
                    "Available (${availableRequests.size})",
                    "Active (${activeTasks.size})",
                    "Done (${completedTasks.size})",
                    "Ratings (${myFeedback.size})"
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = ModernBlue,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                height = 3.dp,
                                color = ModernBlue
                            )
                        }
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedTab == idx) ModernBlue else Slate600,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }

            // Search & Filters (shown for task tabs 0..2)
            if (selectedTab in 0..2) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search tasks...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ModernBlue) },
                                colors = modernOutlinedTextFieldColors(ModernBlue),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                modifier = Modifier.weight(1.2f).testTag("vol_search_input")
                            )
                            OutlinedTextField(
                                value = locationFilter,
                                onValueChange = { locationFilter = it },
                                placeholder = { Text("Location...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = TealPrimary) },
                                colors = modernOutlinedTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("vol_location_filter")
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null },
                                    colors = modernFilterChipColors(ModernBlue, ModernBlueLight, ModernBlueDark),
                                    label = { Text("All Categories", fontSize = 11.sp) }
                                )
                            }
                            items(HelpCategory.entries.filter { it != HelpCategory.SHELTER }) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                    colors = modernFilterChipColors(ModernBlue, ModernBlueLight, ModernBlueDark),
                                    label = { Text(cat.displayName, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }

            if (selectedTab == 3) {
                if (myFeedback.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.StarOutline, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("No volunteer ratings yet", style = MaterialTheme.typography.bodyMedium, color = Slate600)
                            }
                        }
                    }
                } else {
                    items(myFeedback, key = { it.id }) { fb ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${fb.requestId} • ${fb.requestSummary}", fontWeight = FontWeight.Bold, color = Slate900)
                                    Surface(color = AmberLight, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "★ ${fb.rating}/5",
                                            color = Color(0xFF92400E),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text("\"${fb.comment}\"", style = MaterialTheme.typography.bodySmall, color = Slate700)
                                Text("From: ${fb.seekerName}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                            }
                        }
                    }
                }
            } else {
                val baseList = when (selectedTab) {
                    0 -> availableRequests
                    1 -> activeTasks
                    else -> completedTasks
                }
                val filteredList = baseList.filter { req ->
                    val matchesSearch = searchQuery.isBlank() ||
                            req.id.contains(searchQuery, true) ||
                            req.title.contains(searchQuery, true) ||
                            req.description.contains(searchQuery, true) ||
                            req.requesterName.contains(searchQuery, true)
                    val matchesLoc = locationFilter.isBlank() || req.address.contains(locationFilter, true)
                    val matchesCat = selectedCategory == null || req.category == selectedCategory
                    matchesSearch && matchesLoc && matchesCat
                }

                if (filteredList.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Inbox, contentDescription = null, tint = Slate400, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("No requests in this view.", style = MaterialTheme.typography.bodyMedium, color = Slate600)
                            }
                        }
                    }
                } else {
                    items(filteredList, key = { it.id }) { req ->
                        val distance = AiTriageEngine.calculateDistanceKm(12.9784, 77.6408, req.latitude, req.longitude)
                        val isAssignedToMe = req.assignedVolunteerId == currentUser.id || req.assignedVolunteerId == volunteerProfile?.id
                        val isClaimedByOther = !req.assignedVolunteerId.isNullOrBlank() && !isAssignedToMe

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("vol_req_card_${req.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = Color(req.urgency.colorHex), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "${req.urgency.label} Urgency • ${req.status}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(color = ModernBlueLight, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "$distance km away",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ModernBlue,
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

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Requester: ${req.requesterName} • ${req.address} • Needed: ${req.requiredDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                if (isClaimedByOther) {
                                    Surface(
                                        color = Slate50,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Slate200),
                                        modifier = Modifier.fillMaxWidth().testTag("req_claimed_other_${req.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = Slate600, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Claimed by Responder: ${req.assignedVolunteerName?.ifBlank { "Another Volunteer" } ?: "Another Volunteer"} (${req.status})",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                                color = Slate600
                                            )
                                        }
                                    }
                                } else if (req.status in listOf("Pending", "Approved", "Available")) {
                                    Button(
                                        onClick = {
                                            val ok = viewModel.offerHelpToRequest(
                                                requestId = req.id,
                                                offerType = "Field Responder Dispatch",
                                                eta = "15-20 mins",
                                                notes = "Volunteer dispatched from ${volunteerProfile?.location ?: currentUser.location}"
                                            )
                                            if (!ok) {
                                                Toast.makeText(context, "Request was already claimed by another responder.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ModernGreen),
                                        modifier = Modifier.fillMaxWidth().testTag("accept_btn_${req.id}"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Accept Task", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else if (req.status !in listOf("Completed", "Resolved", "Cancelled", "Rejected")) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { viewModel.updateRequestStatus(req.id, "Completed") },
                                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                                modifier = Modifier.weight(1f).testTag("resolve_btn_${req.id}"),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(Icons.Default.TaskAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Mark Completed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }

                                            OutlinedButton(
                                                onClick = { viewModel.updateRequestStatus(req.id, "In Progress") },
                                                border = BorderStroke(1.dp, Slate300),
                                                modifier = Modifier.weight(1f).testTag("progress_btn_${req.id}"),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text("In Progress", fontSize = 12.sp, color = Slate700)
                                            }
                                        }
                                        FilledTonalButton(
                                            onClick = {
                                                viewModel.openOrCreateConversation(req.id)
                                                onNavigateToMessages()
                                            },
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = ModernBlueLight,
                                                contentColor = ModernBlue
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("vol_msg_seeker_${req.id}")
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Message Help Seeker", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
