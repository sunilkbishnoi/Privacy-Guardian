package com.example.privacyguardian.permission_management

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.models.RiskLevel
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Manager class for handling app permissions and providing recommendations
 */
class PermissionManager(
    private val context: Context,
    private val repository: ResourceTrackingRepository
) {
    /**
     * Get intent to open app settings for a specific app
     */
    fun getAppSettingsIntent(packageName: String): Intent {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", packageName, null)
        return intent
    }
    
    /**
     * Get intent to open system permission settings
     */
    fun getPermissionSettingsIntent(resourceType: ResourceType): Intent {
        return when (resourceType) {
            ResourceType.CAMERA -> Intent(Settings.ACTION_PRIVACY_SETTINGS)
            ResourceType.MICROPHONE -> Intent(Settings.ACTION_PRIVACY_SETTINGS)
            ResourceType.LOCATION -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            ResourceType.STORAGE -> Intent(Settings.ACTION_PRIVACY_SETTINGS)
        }
    }
    
    /**
     * Generate permission recommendations based on app usage and risk level
     */
    suspend fun generatePermissionRecommendations(): List<PermissionRecommendation> = withContext(Dispatchers.IO) {
        val recommendations = mutableListOf<PermissionRecommendation>()
        val apps = repository.getAllAppInfo().value ?: emptyList()
        
        // Get unused apps with sensitive permissions
        val unusedApps = findUnusedAppsWithPermissions(apps)
        for (app in unusedApps) {
            recommendations.add(
                PermissionRecommendation(
                    app = app,
                    recommendationType = RecommendationType.UNUSED_APP,
                    resourceTypes = getAppResourceTypes(app),
                    reason = "This app hasn't been used in over 30 days but has sensitive permissions"
                )
            )
        }
        
        // Get high-risk apps
        val highRiskApps = apps.filter { it.riskLevel == RiskLevel.HIGH }
        for (app in highRiskApps) {
            recommendations.add(
                PermissionRecommendation(
                    app = app,
                    recommendationType = RecommendationType.HIGH_RISK_APP,
                    resourceTypes = getAppResourceTypes(app),
                    reason = "This app has a high risk level and sensitive permissions"
                )
            )
        }
        
        // Get apps with excessive permissions
        val excessivePermissionApps = findAppsWithExcessivePermissions(apps)
        for (app in excessivePermissionApps) {
            recommendations.add(
                PermissionRecommendation(
                    app = app,
                    recommendationType = RecommendationType.EXCESSIVE_PERMISSIONS,
                    resourceTypes = getAppResourceTypes(app),
                    reason = "This app has multiple sensitive permissions that may not be necessary"
                )
            )
        }
        
        return@withContext recommendations
    }
    
    /**
     * Find apps that haven't been used in over 30 days but have sensitive permissions
     */
    private fun findUnusedAppsWithPermissions(apps: List<AppInfo>): List<AppInfo> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        val thirtyDaysAgo = calendar.timeInMillis
        
        return apps.filter { app ->
            val hasPermissions = app.hasCameraPermission || 
                                app.hasMicrophonePermission || 
                                app.hasLocationPermission || 
                                app.hasStoragePermission
            
            val isUnused = app.lastUsed?.time ?: Long.MAX_VALUE < thirtyDaysAgo
            
            hasPermissions && isUnused
        }
    }
    
    /**
     * Find apps with excessive permissions (3 or more sensitive permissions)
     */
    private fun findAppsWithExcessivePermissions(apps: List<AppInfo>): List<AppInfo> {
        return apps.filter { app ->
            var permissionCount = 0
            if (app.hasCameraPermission) permissionCount++
            if (app.hasMicrophonePermission) permissionCount++
            if (app.hasLocationPermission) permissionCount++
            if (app.hasStoragePermission) permissionCount++
            
            permissionCount >= 3
        }
    }
    
    /**
     * Get list of resource types that an app has permission for
     */
    private fun getAppResourceTypes(app: AppInfo): List<ResourceType> {
        val resourceTypes = mutableListOf<ResourceType>()
        
        if (app.hasCameraPermission) resourceTypes.add(ResourceType.CAMERA)
        if (app.hasMicrophonePermission) resourceTypes.add(ResourceType.MICROPHONE)
        if (app.hasLocationPermission) resourceTypes.add(ResourceType.LOCATION)
        if (app.hasStoragePermission) resourceTypes.add(ResourceType.STORAGE)
        
        return resourceTypes
    }
    
    /**
     * Schedule a permission audit for a future date
     */
    suspend fun schedulePermissionAudit(daysFromNow: Int) {
        // In a real implementation, this would use WorkManager to schedule a background task
        // For this implementation, we'll just store the next audit date
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, daysFromNow)
        val nextAuditDate = calendar.time
        
        // Store next audit date in preferences
        // This is a placeholder for actual implementation
    }
}

/**
 * Data class representing a permission recommendation
 */
data class PermissionRecommendation(
    val app: AppInfo,
    val recommendationType: RecommendationType,
    val resourceTypes: List<ResourceType>,
    val reason: String
)

/**
 * Enum representing types of permission recommendations
 */
enum class RecommendationType {
    UNUSED_APP,
    HIGH_RISK_APP,
    EXCESSIVE_PERMISSIONS
}
