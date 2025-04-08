package com.example.privacyguardian.tracking.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entity representing information about an installed app
 * Stores app details and permission information
 */
@Entity(tableName = "app_info")
data class AppInfo(
    @PrimaryKey
    val packageName: String,
    
    // App name for display purposes
    val appName: String,
    
    // App icon (stored as a resource ID or path)
    val iconPath: String? = null,
    
    // When the app was installed
    val installDate: Date,
    
    // When the app was last updated
    val lastUpdated: Date,
    
    // Permission flags
    val hasCameraPermission: Boolean = false,
    val hasMicrophonePermission: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val hasStoragePermission: Boolean = false,
    
    // Usage statistics
    val lastUsed: Date? = null,
    
    // Risk level calculated based on permissions and behavior
    val riskLevel: RiskLevel = RiskLevel.UNKNOWN
)

/**
 * Enum representing risk levels for apps
 */
enum class RiskLevel {
    LOW,      // Few sensitive permissions, rarely used
    MEDIUM,   // Some sensitive permissions, moderate usage
    HIGH,     // Many sensitive permissions, frequent usage
    UNKNOWN   // Not enough data to determine risk
}
