package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.data.model.HelpRequest
import java.util.concurrent.atomic.AtomicInteger

object NotificationHelper {
    private const val TAG = "HelpBridgeNotif"

    const val CHANNEL_EMERGENCY_ALERTS = "helpbridge_emergency_alerts"
    const val CHANNEL_STATUS_UPDATES = "helpbridge_status_updates"

    private val notificationIdCounter = AtomicInteger(1000)

    /**
     * Initializes notification channels for Android 8.0 (API 26) and above.
     * Called once in HelpBridgeApp.onCreate().
     */
    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            // Channel 1: High-Priority Emergency Distress Alerts
            val emergencyChannel = NotificationChannel(
                CHANNEL_EMERGENCY_ALERTS,
                "Emergency Distress Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent community distress calls, food/medical assistance requests"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }

            // Channel 2: Status & Volunteer Dispatch Updates
            val statusChannel = NotificationChannel(
                CHANNEL_STATUS_UPDATES,
                "Request Status & Dispatches",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Updates on volunteer dispatch, delivery in-progress, and assistance resolution"
                setShowBadge(true)
            }

            notificationManager.createNotificationChannel(emergencyChannel)
            notificationManager.createNotificationChannel(statusChannel)
            Log.d(TAG, "Notification channels registered successfully.")
        }
    }

    /**
     * Posts a high-priority system notification for newly created or escalated emergency requests.
     */
    fun showEmergencyNotification(context: Context, request: HelpRequest) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "POST_NOTIFICATIONS permission not granted; notification skipped.")
                return
            }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_REQUEST_ID", request.id)
            putExtra("EXTRA_NAV_ROUTE", "user_dashboard")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            request.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val urgencyEmoji = when (request.urgency.name) {
            "CRITICAL" -> "🚨"
            "HIGH" -> "⚠️"
            "MEDIUM" -> "📢"
            else -> "ℹ️"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_EMERGENCY_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("$urgencyEmoji [${request.urgency.label}] ${request.category.displayName}")
            .setContentText("${request.description} (${request.address})")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Request #${request.id}\nCategory: ${request.category.displayName}\nLocation: ${request.address}\n\n${request.description}\nRequester: ${request.requesterName}"
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(notificationIdCounter.incrementAndGet(), builder.build())
            Log.d(TAG, "Emergency notification shown for ${request.id}")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException posting emergency notification: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to post emergency notification: ${e.message}")
        }
    }

    /**
     * Posts a status update notification (e.g. volunteer accepted, in progress, resolved).
     */
    fun showStatusNotification(
        context: Context,
        requestId: String,
        title: String,
        message: String,
        status: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "POST_NOTIFICATIONS permission not granted; notification skipped.")
                return
            }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_REQUEST_ID", requestId)
            putExtra("EXTRA_NAV_ROUTE", "user_dashboard")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            requestId.hashCode() + status.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_STATUS_UPDATES)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(notificationIdCounter.incrementAndGet(), builder.build())
            Log.d(TAG, "Status notification shown for $requestId: $status")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException posting status notification: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to post status notification: ${e.message}")
        }
    }
}
