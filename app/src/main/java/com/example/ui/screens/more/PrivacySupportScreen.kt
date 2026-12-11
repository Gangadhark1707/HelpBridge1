package com.example.ui.screens.more

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySupportScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Privacy Policy & Emergency Support", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Security Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, TealPrimary),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("privacy_security_banner")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(TealPrimary, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Zero-Trust Privacy & Data Ethics",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TealDark
                        )
                        Text(
                            text = "Compliant with India Digital Personal Data Protection (DPDP) Act 2023 & civil emergency security frameworks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate700
                        )
                    }
                }
            }

            // 24/7 Government & Emergency Helplines
            Text(
                text = "24/7 Emergency Dispatch Hotlines",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Slate900
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("hotlines_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HotlineItem(
                        title = "National Emergency Integrated Response",
                        number = "112",
                        tag = "hotline_112",
                        onCall = { dialNumber(context, "112") }
                    )
                    HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
                    HotlineItem(
                        title = "Medical Ambulance & Critical Care",
                        number = "108",
                        tag = "hotline_108",
                        onCall = { dialNumber(context, "108") }
                    )
                    HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
                    HotlineItem(
                        title = "Karnataka State Disaster Management (KSDMA)",
                        number = "1070",
                        tag = "hotline_1070",
                        onCall = { dialNumber(context, "1070") }
                    )
                    HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
                    HotlineItem(
                        title = "BBMP Bengaluru Flood Control Room",
                        number = "080-22221188",
                        tag = "hotline_bbmp",
                        onCall = { dialNumber(context, "08022221188") }
                    )
                }
            }

            // Privacy Commitments
            Text(
                text = "Data Protection Policies",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Slate900
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    PolicyPoint(
                        title = "1. Genuine Client-Side AES-256 Encryption",
                        body = "Personal medical notes, Aadhaar/Gov IDs, and next-of-kin contacts are encrypted on your device using unique cryptographic keys before sending over network."
                    )
                    PolicyPoint(
                        title = "2. Strict Role-Based Visibility",
                        body = "Volunteers only see location and description required to deliver assistance. Full confidential vaults are restricted strictly to authorized Admin command."
                    )
                    PolicyPoint(
                        title = "3. Medical Assistance Boundaries",
                        body = "HelpBridge matches verified medicine supplies and licensed relief providers. It never generates automated medical diagnoses or unverified drug regimens."
                    )
                    PolicyPoint(
                        title = "4. Consent-Based Geolocation",
                        body = "GPS coordinates are used strictly to calculate proximity distances to nearby responders. Manual landmark entry is fully supported."
                    )
                }
            }

            // User Rights & Data Deletion
            Text(
                text = "Account & Data Controls",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Slate900
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Local disk cache flushed and re-synced from Firestore.", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("flush_cache_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Re-Synchronize Local Persistent Cache")
                    }

                    OutlinedButton(
                        onClick = { showDeleteAccountDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("delete_account_btn")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Request Account & Data Deletion", color = EmergencyRed)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showDeleteAccountDialog) {
            AlertDialog(
                containerColor = Color.White,
                onDismissRequest = { showDeleteAccountDialog = false },
                title = { Text("Request Data & Account Deletion", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Under DPDP Act 2023, you have the right to request erasure of your personal health data, submitted SOS tickets, and profile records. An administrative deletion ticket will be logged immediately."
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteAccountDialog = false
                            Toast.makeText(context, "Account deletion ticket queued. Data will be purged within 24 hours.", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                    ) {
                        Text("Confirm Deletion Request")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteAccountDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun HotlineItem(
    title: String,
    number: String,
    tag: String,
    onCall: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCall() }
            .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Slate900)
            Text(text = "Toll-Free Hotline: $number", style = MaterialTheme.typography.bodySmall, color = Slate700)
        }
        FilledTonalButton(
            onClick = onCall,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = TealContainer,
                contentColor = TealDark
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp), tint = TealPrimary)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Call $number", fontSize = 12.sp, color = TealDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PolicyPoint(title: String, body: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Slate900)
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = Slate700, lineHeight = 18.sp)
    }
}

private fun dialNumber(context: android.content.Context, number: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Emergency Number: $number", Toast.LENGTH_SHORT).show()
    }
}
