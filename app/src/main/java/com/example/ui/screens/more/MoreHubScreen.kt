package com.example.ui.screens.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreHubScreen(
    viewModel: HelpBridgeViewModel,
    onNavigateToPersonalData: () -> Unit,
    onNavigateToAdminFraud: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCommunityRequests: () -> Unit = {},
    onNavigateToPrivacySupport: () -> Unit = {},
    onNavigateToTracking: () -> Unit = {},
    onNavigateToResourceMap: () -> Unit = {},
    onNavigateToMessages: () -> Unit = {},
    onNavigateToComplaints: () -> Unit = {}
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isAdmin = viewModel.isUserAdmin()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "More Options & Governance",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Slate900
                        )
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
            contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp)
        ) {
            // Identity Summary Strip
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, TealPrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToProfile() }
                        .testTag("more_profile_strip")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(TealPrimary)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(TealPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                            Text(
                                text = "${currentUser.email} • ${currentUser.role.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate700
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = TealPrimary
                        )
                    }
                }
            }

            // 0. Community Assistance Board
            item {
                MoreMenuTile(
                    icon = Icons.Default.VolunteerActivism,
                    title = "Community Assistance Requests & Offers",
                    subtitle = "Real-time active disaster and relief requests fetched from Firestore. View situation details and offer direct community aid.",
                    iconBgColor = ModernGreenLight,
                    iconTint = ModernGreen,
                    tag = "tile_community_requests",
                    onClick = onNavigateToCommunityRequests
                )
            }

            // 0.5 Private Messages & Complaints
            item {
                MoreMenuTile(
                    icon = Icons.Default.Forum,
                    title = "Private Messages (Seeker ↔ Volunteer)",
                    subtitle = "Participant-only direct messaging for active and accepted help requests.",
                    iconBgColor = ModernBlueLight,
                    iconTint = ModernBlue,
                    tag = "tile_messages",
                    onClick = onNavigateToMessages
                )
            }

            item {
                MoreMenuTile(
                    icon = Icons.Default.ReportProblem,
                    title = "Complaints & Grievance Desk",
                    subtitle = "Submit service complaints, associate request IDs, and track Administrator resolutions.",
                    iconBgColor = AmberLight,
                    iconTint = AmberWarning,
                    tag = "tile_complaints",
                    onClick = onNavigateToComplaints
                )
            }



            // 1. Personal Data & Health Vault
            item {
                MoreMenuTile(
                    icon = Icons.Default.Security,
                    title = "Personal Data & Health Vault",
                    subtitle = "Store medical allergies, blood group, next-of-kin contacts, address & masked ID encrypted with AES-256.",
                    iconBgColor = TealLight,
                    iconTint = TealDark,
                    tag = "tile_personal_data",
                    onClick = onNavigateToPersonalData
                )
            }

            // 2. Tracking Lifecycle (Distinct Vivid Modern Blue accent line & high-contrast border)
            item {
                MoreMenuTile(
                    icon = Icons.Default.Timeline,
                    title = "8-Stage Relief Lifecycle Tracking",
                    subtitle = "Monitor closed-loop request state transitions from dispatch to volunteer verification.",
                    iconBgColor = ModernBlueLight,
                    iconTint = ModernBlue,
                    tag = "tile_tracking",
                    onClick = onNavigateToTracking
                )
            }

            // 3. Supplies Directory
            item {
                MoreMenuTile(
                    icon = Icons.Default.Inventory,
                    title = "Relief Supplies & Hubs Directory",
                    subtitle = "Verified inventory of meal packets, emergency medicines, shelters, and clean water points.",
                    iconBgColor = ModernGreenLight,
                    iconTint = ModernGreen,
                    tag = "tile_resource_map",
                    onClick = onNavigateToResourceMap
                )
            }

            // 4. Privacy Policy & 24/7 Helplines
            item {
                MoreMenuTile(
                    icon = Icons.Default.Policy,
                    title = "Privacy Policy & 24/7 Helplines",
                    subtitle = "Client-side AES-256 data rights, DPDP Act 2023 disclosures, emergency hotlines (112, 108, 1070).",
                    iconBgColor = AmberLight,
                    iconTint = AmberWarning,
                    tag = "tile_privacy_support",
                    onClick = onNavigateToPrivacySupport
                )
            }



            // 7. Admin & Fraud Console (Restricted to Admin Only)
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isAdmin) Color(0xFFFFF1F2) else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (isAdmin) EmergencyRed else Slate300),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToAdminFraud() }
                        .testTag("tile_admin_fraud")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (isAdmin) EmergencyRed else Slate700)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isAdmin) EmergencyRed else Slate100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isAdmin) Color.White else Slate700,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Admin & Fraud Console",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isAdmin) EmergencyRed else Slate900
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = if (isAdmin) EmergencyRed else Slate700,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (isAdmin) "ADMIN ONLY" else "RESTRICTED",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Duplicate SOS flood attack detection, GPS spoof anomaly flags, hoarding monitors, and immutable audit logs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate700
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (isAdmin) EmergencyRed else Slate700
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreMenuTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconBgColor: Color,
    iconTint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, iconTint.copy(alpha = 0.85f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // High-contrast, bold vertical accent line - completely distinct and visible!
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(iconTint)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = iconTint
            )
        }
    }
}
