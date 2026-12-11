package com.example.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@Composable
fun AdminAnalyticsSection(
    analytics: PlatformAnalytics,
    auditLogs: List<AdminAuditLog>
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Live Platform Statistics",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Slate900
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AdminStatTile("Total Users", "${analytics.totalUsers}", TealPrimary, Modifier.weight(1f))
            AdminStatTile("Volunteers", "${analytics.activeVolunteers}", ModernBlue, Modifier.weight(1f))
            AdminStatTile("NGOs", "${analytics.registeredNgos}", ModernIndigo, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AdminStatTile("Total Req", "${analytics.totalRequests}", Slate900, Modifier.weight(1f))
            AdminStatTile("Pending", "${analytics.pendingRequests}", AmberWarning, Modifier.weight(1f))
            AdminStatTile("Available", "${analytics.availableRequests}", TealDark, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AdminStatTile("Active", "${analytics.activeRequests}", ModernBlue, Modifier.weight(1f))
            AdminStatTile("Completed", "${analytics.resolvedRequests}", ModernGreen, Modifier.weight(1f))
            AdminStatTile("Cancelled", "${analytics.cancelledRequests}", EmergencyRed, Modifier.weight(1f))
        }

        // Request Status Distribution Chart (Canvas Bar Chart)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Slate200),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("admin_analytics_chart")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Help Requests Distribution Chart",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(12.dp))

                val bars = listOf(
                    Triple("Pending", analytics.pendingRequests, AmberWarning),
                    Triple("Available", analytics.availableRequests, TealPrimary),
                    Triple("Active", analytics.activeRequests, ModernBlue),
                    Triple("Done", analytics.resolvedRequests, ModernGreen),
                    Triple("Closed", analytics.cancelledRequests, EmergencyRed)
                )
                val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val count = bars.size
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.48f).coerceAtMost(44.dp.toPx())
                    val maxBarHeight = size.height - 10.dp.toPx()

                    bars.forEachIndexed { idx, (_, value, color) ->
                        val ratio = value.toFloat() / maxVal.toFloat()
                        val barHeight = (maxBarHeight * ratio).coerceAtLeast(6.dp.toPx())
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val top = size.height - barHeight
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    bars.forEach { (label, count, color) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$count", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color)
                            Text(label, fontSize = 10.sp, color = Slate600)
                        }
                    }
                }
            }
        }

        Text(
            text = "Recent Admin & System Activities (${auditLogs.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Slate900
        )
        auditLogs.take(6).forEach { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${log.action}: ${log.target}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Slate900)
                        Text("${log.actor} • ${log.timestamp}", fontSize = 11.sp, color = Slate500)
                    }
                    Surface(color = TealContainer, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = log.outcome,
                            color = TealDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(72.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Slate600, maxLines = 1)
        }
    }
}

@Composable
fun AdminRequestManagementCard(
    req: HelpRequest,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_req_card_${req.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${req.id} • ${req.urgency.label}", fontWeight = FontWeight.Bold, color = TealPrimary)
                Surface(
                    color = when (req.status) {
                        "Completed", "Resolved" -> ModernGreenLight
                        "Rejected", "Cancelled" -> EmergencyRedLight
                        "Pending" -> AmberLight
                        else -> ModernBlueLight
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = req.status.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = when (req.status) {
                            "Completed", "Resolved" -> ModernGreen
                            "Rejected", "Cancelled" -> EmergencyRed
                            "Pending" -> AmberWarning
                            else -> ModernBlue
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (req.title.isNotBlank()) {
                Text(req.title, fontWeight = FontWeight.Bold, color = Slate900, fontSize = 14.sp)
            }
            Text(text = req.description, style = MaterialTheme.typography.bodySmall, color = Slate700)
            Text(
                text = "By: ${req.requesterName} • ${req.category.displayName} • ${req.address}",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (req.status == "Pending") {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = ModernGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(34.dp).testTag("admin_approve_${req.id}"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.dp, AmberWarning),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(34.dp).testTag("admin_reject_${req.id}"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Reject", fontSize = 11.sp, color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onDelete,
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp).testTag("admin_delete_${req.id}"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = EmergencyRed, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remove", fontSize = 11.sp, color = EmergencyRed)
                }
            }
        }
    }
}

@Composable
fun AdminCategoryManagementCard(
    cat: CategoryItem,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_cat_${cat.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(cat.name, fontWeight = FontWeight.Bold, color = Slate900, modifier = Modifier.weight(1f))
                Surface(
                    color = if (cat.isActive) ModernGreenLight else Slate100,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (cat.isActive) "ACTIVE" else "DISABLED",
                        color = if (cat.isActive) ModernGreen else Slate600,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(cat.description, style = MaterialTheme.typography.bodySmall, color = Slate600)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onEdit,
                    border = BorderStroke(1.dp, Slate300),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("Edit", fontSize = 11.sp, color = Slate700)
                }
                OutlinedButton(
                    onClick = onToggleActive,
                    border = BorderStroke(1.dp, TealPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(if (cat.isActive) "Disable" else "Enable", fontSize = 11.sp, color = TealPrimary)
                }
                OutlinedButton(
                    onClick = onDelete,
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("Delete", fontSize = 11.sp, color = EmergencyRed)
                }
            }
        }
    }
}

@Composable
fun AdminComplaintGovernanceCard(
    cmp: Complaint,
    onUpdateStatus: (newStatus: String, response: String) -> Unit
) {
    val context = LocalContext.current
    var responseText by remember(cmp.id) { mutableStateOf(cmp.adminResponse) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_cmp_${cmp.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${cmp.id} • ${cmp.subject}", fontWeight = FontWeight.Bold, color = Slate900, modifier = Modifier.weight(1f))
                Surface(
                    color = when (cmp.status) {
                        "Resolved" -> ModernGreenLight
                        "Under Review" -> ModernBlueLight
                        else -> AmberLight
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = cmp.status.uppercase(),
                        color = when (cmp.status) {
                            "Resolved" -> ModernGreen
                            "Under Review" -> ModernBlue
                            else -> AmberWarning
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text("By ${cmp.userName} (${cmp.userRole}) • Req: ${cmp.relatedRequestId.ifBlank { "N/A" }}", fontSize = 11.sp, color = Slate500)
            Text(cmp.description, style = MaterialTheme.typography.bodySmall, color = Slate700)
            OutlinedTextField(
                value = responseText,
                onValueChange = { responseText = it },
                label = { Text("Admin Resolution Note") },
                colors = modernOutlinedTextFieldColors(),
                shape = RoundedCornerShape(10.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Under Review", "Resolved")) { st ->
                    Button(
                        onClick = {
                            onUpdateStatus(st, responseText)
                            Toast.makeText(context, "Complaint ${cmp.id} marked $st", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (st == "Resolved") ModernGreen else ModernBlue
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text("Mark $st", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
