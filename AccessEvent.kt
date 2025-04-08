package com.example.privacyguardian.tracking.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.privacyguardian.tracking.database.Converters
import java.util.Date

/**
 * Entity representing a resource access event
 * Stores information about when an app accessed a sensitive resource
 */
@Entity(tableName = "access_events")
@TypeConverters(Converters::class)
data class AccessEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // Package name of the app that accessed the resource
    val packageName: String,
    
    // App name for display purposes
    val appName: String,
    
    // Type of resource that was accessed
    val resourceType: ResourceType,
    
    // When the access started
    val startTime: Date,
    
    // When the access ended (null if ongoing or unknown)
    val endTime: Date? = null,
    
    // Duration in milliseconds (calculated or estimated)
    val durationMs: Long? = null,
    
    // How this access was detected
    val detectionMethod: DetectionMethod,
    
    // Whether the user was notified about this access
    val wasUserNotified: Boolean = false
)

/**
 * Enum representing methods used to detect resource access
 */
enum class DetectionMethod {
    USAGE_STATS,      // Detected via UsageStatsManager
    INDICATOR,        // Detected via privacy indicators (Android 12+)
    PERMISSION_CHECK, // Detected via permission monitoring
    USER_REPORTED     // Manually reported by user
}
