package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintsScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allComplaints by viewModel.complaints.collectAsState()
    val requests by viewModel.helpRequests.collectAsState()

    val isAdmin = viewModel.isUserAdmin()
    val visibleComplaints = remember(allComplaints, currentUser.id, isAdmin) {
        if (isAdmin) allComplaints else allComplaints.filter { it.userId == currentUser.id }
    }

    var subject by remember { mutableStateOf("") }
    var relatedRequestId by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Complaints & Grievance Desk", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("complaints_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ReportProblem, contentDescription = null, tint = EmergencyRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Submit a Formal Complaint",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                        }

                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it; feedbackBanner = null },
                            label = { Text("Complaint Subject*") },
                            placeholder = { Text("e.g. Delayed response or incorrect delivery") },
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("complaint_subject_input")
                        )

                        OutlinedTextField(
                            value = relatedRequestId,
                            onValueChange = { relatedRequestId = it },
                            label = { Text("Related Request ID (Optional)") },
                            placeholder = { Text(requests.firstOrNull()?.id ?: "e.g. REQ-101") },
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it; feedbackBanner = null },
                            label = { Text("Detailed Description*") },
                            placeholder = { Text("Explain what happened so Administrators can review...") },
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("complaint_desc_input")
                        )

                        Button(
                            onClick = {
                                if (subject.isBlank() || description.isBlank()) {
                                    feedbackBanner = "Please fill in both subject and description."
                                    return@Button
                                }
                                val cmp = viewModel.submitComplaint(subject, description, relatedRequestId)
                                feedbackBanner = "Complaint ${cmp.id} submitted to Admin review queue."
                                subject = ""
                                relatedRequestId = ""
                                description = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("complaint_submit_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SUBMIT COMPLAINT", fontWeight = FontWeight.Bold)
                        }

                        feedbackBanner?.let { msg ->
                            Text(
                                text = msg,
                                color = if (msg.startsWith("Please")) EmergencyRed else ModernGreen,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Submitted Complaints (${visibleComplaints.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Slate900
                )
            }

            if (visibleComplaints.isEmpty()) {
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
                            Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = Slate400, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("No complaints filed.", style = MaterialTheme.typography.bodyMedium, color = Slate600)
                        }
                    }
                }
            } else {
                items(visibleComplaints, key = { it.id }) { cmp ->
                    val statusBg = when (cmp.status) {
                        "Resolved" -> ModernGreenLight
                        "Under Review" -> ModernBlueLight
                        else -> AmberLight
                    }
                    val statusColor = when (cmp.status) {
                        "Resolved" -> ModernGreen
                        "Under Review" -> ModernBlue
                        else -> AmberWarning
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("complaint_card_${cmp.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${cmp.id} • ${cmp.subject}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Slate900, modifier = Modifier.weight(1f))
                                Surface(color = statusBg, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = cmp.status.uppercase(),
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(cmp.description, style = MaterialTheme.typography.bodySmall, color = Slate700)
                            if (cmp.relatedRequestId.isNotBlank()) {
                                Text("Related Request: ${cmp.relatedRequestId}", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                            }
                            if (cmp.adminResponse.isNotBlank()) {
                                Surface(color = Slate50, border = BorderStroke(1.dp, Slate200), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Admin Response: ${cmp.adminResponse}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate900,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
