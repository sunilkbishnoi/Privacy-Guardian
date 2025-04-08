package com.example.privacyguardian.tracking.detection

import android.content.Context
import android.content.pm.PackageManager
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.DetectionMethod
import com.example.privacyguardian.tracking.models.ResourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date

/**
 * Detection strategy using Permission Manager
 * Monitors which apps have sensitive permissions granted
 */
class PermissionDetector(private val context: Context) : DetectionStrategy {
    
    private var isMonitoring = false
    private val packageManager = context.packageManager
    private val permissionMap = mapOf(
        android.Manifest.permission.CAMERA to ResourceType.CAMERA,
        android.Manifest.permission.RECORD_AUDIO to ResourceType.MICROPHONE,
        android.Manifest.permission.ACCESS_FINE_LOCATION to ResourceType.LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION to ResourceType.LOCATION,
        android.Manifest.permission.READ_EXTERNAL_STORAGE to ResourceType.STORAGE,
        android.Manifest.permission.WRITE_EXTERNAL_STORAGE to ResourceType.STORAGE
    )
    
    // Store previous permission state to detect changes
    private val appPermissionState = mutableMapOf<String, Set<ResourceType>>()
    
    override suspend fun startMonitoring(): Boolean {
        isMonitoring = true
        // Initialize current permission state
        updatePermissionState()
        return true
    }
    
    override suspend fun stopMonitoring() {
        isMonitoring = false
    }
    
    override suspend fun checkForAccessEvents(): List<AccessEvent> = withContext(Dispatchers.IO) {
        if (!isMonitoring) {
            return@withContext emptyList<AccessEvent>()
        }
        
        val accessEvents = mutableListOf<AccessEvent>()
        val currentState = getCurrentPermissionState()
        
        // Compare current state with previous state to detect changes
        for ((packageName, currentPermissions) in currentState) {
            val previousPermissions = appPermissionState[packageName] ?: emptySet()
            
            // Check for newly granted permissions
            val newPermissions = currentPermissions - previousPermissions
            if (newPermissions.isNotEmpty()) {
                val appInfo = getAppInfo(packageName)
                
                // Create access events for newly granted permissions
                for (resourceType in newPermissions) {
                    accessEvents.add(
                        AccessEvent(
                            packageName = packageName,
                            appName = appInfo.first,
                            resourceType = resourceType,
                            startTime = Date(),
                            detectionMethod = DetectionMethod.PERMISSION_CHECK
                        )
                    )
                }
            }
        }
        
        // Update stored permission state
        appPermissionState.clear()
        appPermissionState.putAll(currentState)
        
        return@withContext accessEvents
    }
    
    override fun getDetectableResourceTypes(): List<ResourceType> {
        return listOf(
            ResourceType.CAMERA,
            ResourceType.MICROPHONE,
            ResourceType.LOCATION,
            ResourceType.STORAGE
        )
    }
    
    override fun isAvailable(): Boolean {
        return true // Permission checking is available on all Android versions
    }
    
    /**
     * Update the stored permission state
     */
    private suspend fun updatePermissionState() = withContext(Dispatchers.IO) {
        val currentState = getCurrentPermissionState()
        appPermissionState.clear()
        appPermissionState.putAll(currentState)
    }
    
    /**
     * Get the current permission state for all installed apps
     */
    private fun getCurrentPermissionState(): Map<String, Set<ResourceType>> {
        val result = mutableMapOf<String, MutableSet<ResourceType>>()
        
        try {
            // Get all installed packages
            val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            
            for (packageInfo in packages) {
                val packageName = packageInfo.packageName
                val permissions = mutableSetOf<ResourceType>()
                
                // Check which permissions are granted
                packageInfo.requestedPermissions?.forEachIndexed { index, permission ->
                    val isGranted = packageInfo.requestedPermissionsFlags[index] and 
                                    PackageManager.PERMISSION_GRANTED != 0
                    
                    if (isGranted && permissionMap.containsKey(permission)) {
                        val resourceType = permissionMap[permission]
                        if (resourceType != null) {
                            permissions.add(resourceType)
                        }
                    }
                }
                
                if (permissions.isNotEmpty()) {
                    result[packageName] = permissions
                }
            }
        } catch (e: Exception) {
            // Handle exceptions
        }
        
        return result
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
        } catch (e: Exception) {
            Pair(packageName, null)
        }
    }
}
