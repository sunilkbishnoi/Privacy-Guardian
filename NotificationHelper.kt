package com.example.privacyguardian.tracking.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.ResourceType

/**
 * Helper class for creating and managing notifications
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID_MONITORING = "privacy_guardian_monitoring"
        const val CHANNEL_ID_ACCESS_ALERTS = "privacy_guardian_access_alerts"
        const val NOTIFICATION_ID_MONITORING = 1001
        private var notificationIdCounter = 2000
    }

    init {
        createNotificationChannels()
    }

    /**
     * Create notification channels for Android O and above
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Monitoring service channel
            val monitoringChannel = NotificationChannel(
                CHANNEL_ID_MONITORING,
                "Privacy Monitoring Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing notification for privacy monitoring service"
                setShowBadge(false)
            }

            // Access alerts channel
            val alertsChannel = NotificationChannel(
                CHANNEL_ID_ACCESS_ALERTS,
                "Resource Access Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when apps access sensitive resources"
                enableVibration(true)
                enableLights(true)
            }

            // Register channels
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(monitoringChannel)
            notificationManager.createNotificationChannel(alertsChannel)
        }
    }

    /**
     * Create notification for foreground service
     */
    fun createMonitoringNotification(): Notification {
        // Intent to open app when notification is tapped
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, "com.example.privacyguardian.MainActivity::class.java"),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ID_MONITORING)
            .setContentTitle("Privacy Guardian Active")
            .setContentText("Monitoring for resource access")
            .setSmallIcon(android.R.drawable.ic_menu_compass) // Placeholder icon
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    /**
     * Create notification for resource access event
     */
    fun createAccessEventNotification(accessEvent: AccessEvent): Notification {
        // Intent to open app details when notification is tapped
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, "com.example.privacyguardian.MainActivity::class.java").apply {
                putExtra("PACKAGE_NAME", accessEvent.packageName)
            },
            PendingIntent.FLAG_IMMUTABLE
        )

        // Create notification based on resource type
        val title = "${accessEvent.appName} is using your ${getResourceName(accessEvent.resourceType)}"
        val text = "Tap for details"

        return NotificationCompat.Builder(context, CHANNEL_ID_ACCESS_ALERTS)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(getIconForResourceType(accessEvent.resourceType))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
    }

    /**
     * Show notification for resource access event
     */
    fun showAccessEventNotification(accessEvent: AccessEvent): Int {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationId = getNextNotificationId()
        notificationManager.notify(notificationId, createAccessEventNotification(accessEvent))
        return notificationId
    }

    /**
     * Get resource name for display
     */
    private fun getResourceName(resourceType: ResourceType): String {
        return when (resourceType) {
            ResourceType.CAMERA -> "Camera"
            ResourceType.MICROPHONE -> "Microphone"
            ResourceType.LOCATION -> "Location"
            ResourceType.STORAGE -> "Storage"
        }
    }

    /**
     * Get icon for resource type
     */
    private fun getIconForResourceType(resourceType: ResourceType): Int {
        return when (resourceType) {
            ResourceType.CAMERA -> android.R.drawable.ic_menu_camera
            ResourceType.MICROPHONE -> android.R.drawable.ic_btn_speak_now
            ResourceType.LOCATION -> android.R.drawable.ic_menu_mylocation
            ResourceType.STORAGE -> android.R.drawable.ic_menu_save
        }
    }

    /**
     * Get next notification ID
     */
    private fun getNextNotificationId(): Int {
        return notificationIdCounter++
    }
}
