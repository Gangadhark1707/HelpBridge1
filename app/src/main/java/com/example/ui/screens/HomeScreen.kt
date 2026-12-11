package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.i18n.SupportedLanguage
import com.example.ui.components.NotificationCenterDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HelpBridgeViewModel,
    onNavigateToUserDashboard: () -> Unit,
    onNavigateToVolunteer: () -> Unit,
    onNavigateToNgo: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToRadar: () -> Unit,
    onNavigateToDeliverables: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCommunityRequests: () -> Unit = {},
    onNavigateToMessages: () -> Unit = {},
    onNavigateToComplaints: () -> Unit = {}
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isAdmin = viewModel.isUserAdmin()
    val currentLang by viewModel.currentLanguage.collectAsState()
    val requests by viewModel.helpRequests.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val analytics by viewModel.analytics.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val context = LocalContext.current
    var showSosConfirmDialog by remember { mutableStateOf(false) }
    var showNotificationCenter by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = viewModel.getLocaleString("app_title"),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Slate900
                            )
                            Text(
                                text = viewModel.getLocaleString("app_tagline"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500
                            )
                        }
                    },
                    actions = {
                        FilledTonalButton(
                            onClick = {
                                val nextLang = when (currentLang) {
                                    SupportedLanguage.ENGLISH -> SupportedLanguage.KANNADA
                                    SupportedLanguage.KANNADA -> SupportedLanguage.HINDI
                                    SupportedLanguage.HINDI -> SupportedLanguage.ENGLISH
                                }
                                viewModel.setLanguage(nextLang)
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = TealContainer,
                                contentColor = TealDark
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("lang_toggle_chip"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = currentLang.nativeName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        val unreadCount = notifications.count { !it.isRead }
                        IconButton(
                            onClick = { showNotificationCenter = true },
                            modifier = Modifier.testTag("home_notif_bell_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(
                                            containerColor = EmergencyRed,
                                            contentColor = Color.White
                                        ) {
                                            Text("$unreadCount", fontSize = 10.sp)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (unreadCount > 0) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                    contentDescription = "Emergency Alerts & Notifications",
                                    tint = Slate700,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    },
                    colors = modernTopBarColors()
                )
                HorizontalDivider(thickness = 1.dp, color = Slate200)
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAi,
                containerColor = HeroNavyStart,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Chatbot", tint = Color(0xFF2DD4BF)) },
                text = { Text(viewModel.getLocaleString("chatbot"), fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("home_ai_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 88.dp)
        ) {
            // 1. Modern Atmospheric Identity & Active Role Hero Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth().testTag("user_banner")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(HeroNavyStart, HeroSlateMid, TealDark)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(26.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hello, ${currentUser.name}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = when (currentUser.role.roleName) {
                                            "admin" -> EmergencyRed
                                            "ngo" -> ModernIndigo
                                            "volunteer" -> ModernBlue
                                            else -> TealPrimary
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = currentUser.role.roleName.uppercase(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = currentUser.location,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1.5. Firestore Offline Persistence & Sync Bar
            item {
                val statusAccent = if (syncState.isOfflineMode) AmberWarning else ModernGreen
                val statusBg = if (syncState.isOfflineMode) AmberLight else ModernGreenLight
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (syncState.isOfflineMode) AmberWarning.copy(alpha = 0.6f) else Slate200),
                    modifier = Modifier.fillMaxWidth().testTag("offline_persistence_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(statusBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (syncState.isOfflineMode) Icons.Default.CloudOff else Icons.Default.CloudDone,
                                        contentDescription = null,
                                        tint = statusAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (syncState.isOfflineMode) "Offline Cache Active" else "Firestore Online & Synced",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Slate900
                                    )
                                    Text(
                                        text = if (syncState.isOfflineMode) "Viewing local persistent disk cache" else "Live Cloud Sync + Disk Cache",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate500,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { viewModel.toggleOfflineMode() },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = statusBg,
                                    contentColor = statusAccent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("offline_toggle_btn"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (syncState.isOfflineMode) "Go Online" else "Go Offline",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = statusBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${requests.size} Requests Cached",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = statusAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "• User Profile Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500
                            )
                            if (syncState.hasPendingWrites) {
                                Surface(
                                    color = AmberLight,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Write Queued",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AmberWarning,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. 1-Tap Emergency SOS Card with Crimson Gradient
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSosConfirmDialog = true }
                        .testTag("sos_emergency_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmergencyRed, EmergencyRedDark)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = viewModel.getLocaleString("sos_button"),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp),
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Instant high-urgency GPS broadcast to nearest SDRF, Ambulances & Relief Units",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { showSosConfirmDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EmergencyRedDark),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("sos_trigger_btn")
                            ) {
                                Text("TRIGGER SOS ALERT NOW", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
                            }
                        }
                    }
                }
            }

            // 3. Clean Modern Platform KPI Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBadge("Beneficiaries", "${analytics.resolvedRequests}+", TealPrimary, Modifier.weight(1f))
                    StatBadge("Volunteers", "${analytics.activeVolunteers}", ModernBlue, Modifier.weight(1f))
                    StatBadge("NGO Units", "${analytics.registeredNgos}", ModernIndigo, Modifier.weight(1f))
                }
            }

            // 3.5. Community Assistance Board Hero Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, TealPrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToCommunityRequests() }
                        .testTag("home_community_requests_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(TealContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Community Aid Feed",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = TealPrimary,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${requests.size} ACTIVE",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Live Firestore feed • View details & offer immediate aid",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open", tint = TealPrimary)
                    }
                }
            }

            // 3.6. Supported Help Categories Strip
            item {
                val activeCategories = categories.filter { it.isActive }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Help Categories (${activeCategories.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeCategories, key = { it.id }) { cat ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Slate200),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .widthIn(min = 140.dp, max = 180.dp)
                                    .clickable { onNavigateToUserDashboard() }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = TealPrimary,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = cat.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate500,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Operational Portals Grid
            item {
                Text(
                    text = "Operational Portals",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeTile(
                        icon = Icons.Default.AddAlert,
                        title = "User Portal",
                        subtitle = "Submit & Track Help",
                        accentColor = EmergencyRed,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToUserDashboard
                    )
                    HomeTile(
                        icon = Icons.AutoMirrored.Filled.DirectionsRun,
                        title = "Volunteer Hub",
                        subtitle = "Skills & Accept Tasks",
                        accentColor = ModernBlue,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToVolunteer
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeTile(
                        icon = Icons.Default.CorporateFare,
                        title = "NGO Panel",
                        subtitle = "Services & Resources",
                        accentColor = TealPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToNgo
                    )
                    HomeTile(
                        icon = Icons.Default.Radar,
                        title = "Matching Radar",
                        subtitle = "Distance & AI Ranking",
                        accentColor = AmberWarning,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToRadar
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeTile(
                            icon = Icons.Default.AdminPanelSettings,
                            title = "Admin Panel",
                            subtitle = "Users, NGOs & Analytics",
                            accentColor = ModernIndigo,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToAdmin
                        )

                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeTile(
                            icon = Icons.Default.VolunteerActivism,
                            title = "Community Aid",
                            subtitle = "Active Help Requests",
                            accentColor = ModernGreen,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToCommunityRequests
                        )
                        HomeTile(
                            icon = Icons.Default.AutoAwesome,
                            title = "AI Relief Copilot",
                            subtitle = "Multilingual Assistance",
                            accentColor = TealPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToAi
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeTile(
                        icon = Icons.Default.Forum,
                        title = "Messages",
                        subtitle = "Seeker & Volunteer Chat",
                        accentColor = ModernBlue,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToMessages
                    )
                    HomeTile(
                        icon = Icons.Default.ReportProblem,
                        title = "Complaints Desk",
                        subtitle = "Grievances & Status",
                        accentColor = AmberWarning,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToComplaints
                    )
                }
            }

            // 5. Active Help Requests Stream
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Distress Stream (${requests.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900
                    )
                    TextButton(onClick = onNavigateToUserDashboard) {
                        Text("View All", color = TealPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(requests.take(3)) { req ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.dp, Slate200),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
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
                                    text = "${req.urgency.label} Urgency",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = req.status,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (req.status == "Resolved") ModernGreen else TealPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${req.category.displayName}: ${req.description}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Slate900
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Slate400, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = req.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSosConfirmDialog) {
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showSosConfirmDialog = false },
            title = { Text("TRIGGER EMERGENCY SOS BROADCAST", color = EmergencyRed, fontWeight = FontWeight.Bold) },
            text = { Text("This triggers an immediate high-urgency rescue call with your coordinates to SDRF boat rescue units, ambulances, and Akshaya Patra disaster units.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitHelpRequest(
                            description = "CRITICAL EMERGENCY SOS: Immediate evacuation, life-saving medical aid & rations required immediately.",
                            address = currentUser.location
                        )
                        showSosConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) {
                    Text("DISPATCH SOS ALERT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSosConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showNotificationCenter) {
        NotificationCenterDialog(
            notifications = notifications,
            onDismiss = { showNotificationCenter = false },
            onMarkAsRead = { id -> viewModel.markNotificationAsRead(id) },
            onMarkAllAsRead = { viewModel.markAllNotificationsAsRead() },
            onOpenRequest = { _ ->
                showNotificationCenter = false
                onNavigateToUserDashboard()
            }
        )
    }
}

@Composable
private fun StatBadge(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(70.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = color)
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = Slate500, maxLines = 1)
        }
    }
}

@Composable
private fun HomeTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(98.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Slate900, maxLines = 1)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = Slate500, maxLines = 1)
            }
        }
    }
}
