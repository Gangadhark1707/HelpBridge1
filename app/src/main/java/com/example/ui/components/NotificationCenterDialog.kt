package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppNotification
import com.example.data.model.NotificationType
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterDialog(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onMarkAsRead: (String) -> Unit,
    onMarkAllAsRead: () -> Unit,
    onOpenRequest: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL" or "UNREAD"

    val filteredList = remember(notifications, selectedFilter) {
        if (selectedFilter == "UNREAD") {
            notifications.filter { !it.isRead }
        } else {
            notifications
        }
    }

    val unreadCount = remember(notifications) {
        notifications.count { !it.isRead }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .padding(vertical = 16.dp)
                .testTag("notification_center_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Slate200),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(TealPrimary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Emergency Dispatch Alerts",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                            Text(
                                text = "$unreadCount unread notifications",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate700
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("notif_close_btn")) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Slate700)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Filters and Mark All Read
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedFilter == "ALL",
                            onClick = { selectedFilter = "ALL" },
                            colors = modernFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == "ALL",
                                borderColor = Slate200,
                                selectedBorderColor = TealPrimary
                            ),
                            label = { Text("All (${notifications.size})", fontSize = 12.sp) },
                            modifier = Modifier.testTag("filter_all_notifs")
                        )
                        FilterChip(
                            selected = selectedFilter == "UNREAD",
                            onClick = { selectedFilter = "UNREAD" },
                            colors = modernFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == "UNREAD",
                                borderColor = Slate200,
                                selectedBorderColor = TealPrimary
                            ),
                            label = { Text("Unread ($unreadCount)", fontSize = 12.sp) },
                            modifier = Modifier.testTag("filter_unread_notifs")
                        )
                    }

                    if (unreadCount > 0) {
                        TextButton(
                            onClick = onMarkAllAsRead,
                            modifier = Modifier.testTag("mark_all_read_btn")
                        ) {
                            Text("Mark read", fontSize = 12.sp, color = TealPrimary)
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Slate200)

                // List
                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.NotificationsNone,
                                contentDescription = null,
                                modifier = Modifier.size(52.dp),
                                tint = Slate400
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (selectedFilter == "UNREAD") "No unread alerts" else "No notifications received yet",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate700
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredList, key = { it.id }) { notif ->
                            NotificationItemCard(
                                notification = notif,
                                onMarkAsRead = { onMarkAsRead(notif.id) },
                                onOpenRequest = {
                                    onMarkAsRead(notif.id)
                                    notif.requestId?.let(onOpenRequest)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItemCard(
    notification: AppNotification,
    onMarkAsRead: () -> Unit,
    onOpenRequest: () -> Unit
) {
    val iconColor = when (notification.type) {
        NotificationType.EMERGENCY_ALERT -> EmergencyRed
        NotificationType.STATUS_UPDATE -> BlueInfo
        NotificationType.VOLUNTEER_ASSIGNMENT -> Color(0xFF16A34A)
        NotificationType.RELIEF_DISPATCH -> TealPrimary
        NotificationType.SYSTEM_INFO -> Slate700
        NotificationType.NEW_MESSAGE -> ModernBlue
        NotificationType.FEEDBACK_RECEIVED -> AmberWarning
        NotificationType.COMPLAINT_UPDATE -> EmergencyRed
    }

    val icon = when (notification.type) {
        NotificationType.EMERGENCY_ALERT -> Icons.Default.Warning
        NotificationType.STATUS_UPDATE -> Icons.Default.Update
        NotificationType.VOLUNTEER_ASSIGNMENT -> Icons.Default.Person
        NotificationType.RELIEF_DISPATCH -> Icons.Default.LocalShipping
        NotificationType.SYSTEM_INFO -> Icons.Default.Info
        NotificationType.NEW_MESSAGE -> Icons.Default.Forum
        NotificationType.FEEDBACK_RECEIVED -> Icons.Default.Star
        NotificationType.COMPLAINT_UPDATE -> Icons.Default.ReportProblem
    }

    val timeFormatted = remember(notification.timestamp) {
        val diffMs = System.currentTimeMillis() - notification.timestamp
        when {
            diffMs < 60_000L -> "Just now"
            diffMs < 3600_000L -> "${diffMs / 60_000L}m ago"
            diffMs < 86400_000L -> "${diffMs / 3600_000L}h ago"
            else -> SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(notification.timestamp))
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) Color.White else TealContainer
        ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (notification.isRead) Slate200 else TealPrimary.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onMarkAsRead() }
            .testTag("notif_card_${notification.id}")
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Slate900,
                        maxLines = 1
                    )
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate700
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700
                )

                if (notification.requestId != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenRequest,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("View SOS #${notification.requestId}", fontSize = 11.sp, color = TealPrimary)
                    }
                }
            }

            if (!notification.isRead) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TealPrimary)
                )
            }
        }
    }
}
