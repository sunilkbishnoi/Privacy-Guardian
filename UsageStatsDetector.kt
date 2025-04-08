package com.example.privacyguardian.tracking.detection

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.DetectionMethod
import com.example.privacyguardian.tracking.models.ResourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * Detection strategy using UsageStatsManager
 * Monitors app usage to infer resource access
 */
class UsageStatsDetector(private val context: Context) : DetectionStrategy {
    
    private val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val packageManager = context.packageManager
    private var isMonitoring = false
    private var lastQueryTime = 0L
    
    override suspend fun startMonitoring(): Boolean {
        if (!hasUsageStatsPermission()) {
            return false
        }
        
        isMonitoring = true
        lastQueryTime = System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5) // Start with last 5 minutes
        return true
    }
    
    override suspend fun stopMonitoring() {
        isMonitoring = false
    }
    
    override suspend fun checkForAccessEvents(): List<AccessEvent> = withContext(Dispatchers.IO) {
        if (!isMonitoring || !hasUsageStatsPermission()) {
            return@withContext emptyList<AccessEvent>()
        }
        
        val now = System.currentTimeMillis()
        val events = usageStatsManager.queryEvents(lastQueryTime, now)
        lastQueryTime = now
        
        val accessEvents = mutableListOf<AccessEvent>()
        val usageEvent = UsageEvents.Event()
        
        // Track app foreground/background transitions
        val appStates = mutableMapOf<String, AppState>()
        
        while (events.hasNextEvent()) {
            events.getNextEvent(usageEvent)
            
            val packageName = usageEvent.packageName
            val timestamp = usageEvent.timeStamp
            
            when (usageEvent.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    // App came to foreground
                    val appState = appStates.getOrPut(packageName) { AppState(packageName) }
                    appState.foregroundStartTime = timestamp
                    
                    // Check if this app has sensitive permissions
                    val resourceTypes = getAppResourcePermissions(packageName)
                    if (resourceTypes.isNotEmpty()) {
                        // Create potential access events for each resource type
                        for (resourceType in resourceTypes) {
                            // For camera and microphone, we only infer usage when app is in foreground
                            if (resourceType == ResourceType.CAMERA || resourceType == ResourceType.MICROPHONE) {
                                val appInfo = getAppInfo(packageName)
                                accessEvents.add(
                                    AccessEvent(
                                        packageName = packageName,
                                        appName = appInfo.first,
                                        resourceType = resourceType,
                                        startTime = Date(timestamp),
                                        endTime = null, // Will be updated when app goes to background
                                        durationMs = null,
                                        detectionMethod = DetectionMethod.USAGE_STATS
                                    )
                                )
                            }
                        }
                    }
                }
                
                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    // App went to background
                    val appState = appStates[packageName]
                    if (appState != null && appState.foregroundStartTime > 0) {
                        val duration = timestamp - appState.foregroundStartTime
                        appState.foregroundStartTime = 0
                        
                        // Update any open access events for this package
                        accessEvents.forEach { event ->
                            if (event.packageName == packageName && event.endTime == null) {
                                event.copy(
                                    endTime = Date(timestamp),
                                    durationMs = duration
                                )
                            }
                        }
                    }
                }
            }
        }
        
        return@withContext accessEvents
    }
    
    override fun getDetectableResourceTypes(): List<ResourceType> {
        return listOf(ResourceType.CAMERA, ResourceType.MICROPHONE)
    }
    
    override fun isAvailable(): Boolean {
        return hasUsageStatsPermission()
    }
    
    /**
     * Check if the app has permission to access usage stats
     */
    private fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
    
    /**
     * Get resource permissions for a specific app
     */
    private fun getAppResourcePermissions(packageName: String): List<ResourceType> {
        val resourceTypes = mutableListOf<ResourceType>()
        
        try {
            val packageInfo = packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            val requestedPermissions = packageInfo.requestedPermissions ?: return emptyList()
            val permissionFlags = packageInfo.requestedPermissionsFlags
            
            for (i in requestedPermissions.indices) {
                val permission = requestedPermissions[i]
                val isGranted = permissionFlags[i] and PackageManager.PERMISSION_GRANTED != 0
                
                if (isGranted) {
                    val resourceType = ResourceType.fromPermission(permission)
                    if (resourceType != null && !resourceTypes.contains(resourceType)) {
                        resourceTypes.add(resourceType)
                    }
                }
            }
        } catch (e: PackageManager.NameNotFoundException) {
            // Package not found, return empty list
        }
        
        return resourceTypes
    }
    
    /**
     * Get app name and icon for a package
     */
    private fun getAppInfo(packageName: String): Pair<String, String?> {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            val appName = packageManager.getApplicationLabel(appInfo).toString()
            val iconPath = null // Would need to save icon to storage and return path
            Pair(appName, iconPath)
        } catch (e: PackageManager.NameNotFoundException) {
            Pair(packageName, null)
        }
    }
    
    /**
     * Helper class to track app state
     */
    private data class AppState(
        val packageName: String,
        var foregroundStartTime: Long = 0
    )
}
