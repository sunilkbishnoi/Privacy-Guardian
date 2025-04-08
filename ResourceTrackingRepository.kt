package com.example.privacyguardian.tracking.repository

import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.room.Room
import com.example.privacyguardian.tracking.database.AppDatabase
import com.example.privacyguardian.tracking.detection.DetectionStrategy
import com.example.privacyguardian.tracking.detection.IndicatorDetector
import com.example.privacyguardian.tracking.detection.PermissionDetector
import com.example.privacyguardian.tracking.detection.UsageStatsDetector
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.models.RiskLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * Repository for resource tracking functionality
 * Coordinates between detection strategies and data sources
 */
class ResourceTrackingRepository(private val context: Context) {
    
    // Database and data source
    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    ).build()
    
    private val dataSource: DataSource = RoomDataSource(
        database.accessEventDao(),
        database.appInfoDao()
    )
    
    // Detection strategies
    private val detectionStrategies = mutableListOf<DetectionStrategy>()
    
    // Monitoring state
    private val _monitoringState = MutableLiveData(false)
    val monitoringState: LiveData<Boolean> = _monitoringState
    
    init {
        // Initialize detection strategies
        initializeDetectionStrategies()
    }
    
    /**
     * Initialize detection strategies based on device capabilities
     */
    private fun initializeDetectionStrategies() {
        // Add UsageStatsDetector
        val usageStatsDetector = UsageStatsDetector(context)
        if (usageStatsDetector.isAvailable()) {
            detectionStrategies.add(usageStatsDetector)
        }
        
        // Add IndicatorDetector (Android 12+)
        val indicatorDetector = IndicatorDetector(context)
        if (indicatorDetector.isAvailable()) {
            detectionStrategies.add(indicatorDetector)
        }
        
        // Add PermissionDetector (always available)
        detectionStrategies.add(PermissionDetector(context))
    }
    
    /**
     * Start monitoring for resource access
     */
    suspend fun startMonitoring(): Boolean {
        var success = false
        
        // Start each detection strategy
        for (strategy in detectionStrategies) {
            val result = strategy.startMonitoring()
            success = success || result
        }
        
        // Update monitoring state
        _monitoringState.postValue(success)
        
        // Refresh app information
        refreshAppInfo()
        
        return success
    }
    
    /**
     * Stop monitoring for resource access
     */
    suspend fun stopMonitoring() {
        // Stop each detection strategy
        for (strategy in detectionStrategies) {
            strategy.stopMonitoring()
        }
        
        // Update monitoring state
        _monitoringState.postValue(false)
    }
    
    /**
     * Check for new resource access events
     * @return list of new access events
     */
    suspend fun checkForAccessEvents(): List<AccessEvent> {
        val allEvents = mutableListOf<AccessEvent>()
        
        // Check each detection strategy
        for (strategy in detectionStrategies) {
            val events = strategy.checkForAccessEvents()
            allEvents.addAll(events)
        }
        
        // Save events to database
        for (event in allEvents) {
            dataSource.insertAccessEvent(event)
        }
        
        return allEvents
    }
    
    /**
     * Get all access events
     */
    fun getAllAccessEvents(): LiveData<List<AccessEvent>> {
        return database.accessEventDao().getAllAccessEvents()
    }
    
    /**
     * Get access events by resource type
     */
    fun getAccessEventsByResourceType(resourceType: ResourceType): LiveData<List<AccessEvent>> {
        return database.accessEventDao().getAccessEventsByResourceType(resourceType)
    }
    
    /**
     * Get access events by date range
     */
    fun getAccessEventsByDateRange(startDate: Date, endDate: Date): LiveData<List<AccessEvent>> {
        return database.accessEventDao().getAccessEventsByDateRange(startDate, endDate)
    }
    
    /**
     * Get access events for a specific app
     */
    fun getAccessEventsByPackageName(packageName: String): LiveData<List<AccessEvent>> {
        return database.accessEventDao().getAccessEventsByPackageName(packageName)
    }
    
    /**
     * Get unnotified access events
     */
    suspend fun getUnnotifiedAccessEvents(): List<AccessEvent> {
        return dataSource.getUnnotifiedAccessEvents()
    }
    
    /**
     * Mark access event as notified
     */
    suspend fun markAccessEventAsNotified(id: Long) {
        dataSource.markAccessEventAsNotified(id)
    }
    
    /**
     * Get all app information
     */
    fun getAllAppInfo(): LiveData<List<AppInfo>> {
        return database.appInfoDao().getAllAppInfo()
    }
    
    /**
     * Get apps with specific permission
     */
    fun getAppsWithPermission(resourceType: ResourceType): LiveData<List<AppInfo>> {
        return when (resourceType) {
            ResourceType.CAMERA -> database.appInfoDao().getAppsWithCameraPermission()
            ResourceType.MICROPHONE -> database.appInfoDao().getAppsWithMicrophonePermission()
            ResourceType.LOCATION -> database.appInfoDao().getAppsWithLocationPermission()
            ResourceType.STORAGE -> database.appInfoDao().getAppsWithStoragePermission()
        }
    }
    
    /**
     * Get apps by risk level
     */
    fun getAppsByRiskLevel(riskLevel: RiskLevel): LiveData<List<AppInfo>> {
        return database.appInfoDao().getAppsByRiskLevel(riskLevel)
    }
    
    /**
     * Get recently used apps
     */
    fun getRecentlyUsedApps(hours: Int = 24): LiveData<List<AppInfo>> {
        val since = Date(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(hours.toLong()))
        return database.appInfoDao().getRecentlyUsedApps(since)
    }
    
    /**
     * Refresh app information by scanning installed apps
     */
    suspend fun refreshAppInfo() = withContext(Dispatchers.IO) {
        try {
            val packageManager = context.packageManager
            val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            val installedPackages = mutableListOf<String>()
            
            for (packageInfo in packages) {
                val packageName = packageInfo.packageName
                installedPackages.add(packageName)
                
                // Get existing app info or create new one
                val existingAppInfo = dataSource.getAppInfoByPackageName(packageName)
                val appInfo = existingAppInfo ?: createNewAppInfo(packageInfo)
                
                // Update permissions
                updateAppPermissions(packageName, packageInfo)
                
                // Update app info
                dataSource.insertAppInfo(appInfo)
            }
            
            // Remove uninstalled apps
            dataSource.deleteUninstalledApps(installedPackages)
            
        } catch (e: Exception) {
            // Handle exceptions
        }
    }
    
    /**
     * Create new AppInfo object for a package
     */
    private fun createNewAppInfo(packageInfo: PackageManager.PackageInfo): AppInfo {
        val packageName = packageInfo.packageName
        val packageManager = context.packageManager
        
        val appName = try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName
        }
        
        val installDate = Date(packageInfo.firstInstallTime)
        val lastUpdated = Date(packageInfo.lastUpdateTime)
        
        return AppInfo(
            packageName = packageName,
            appName = appName,
            installDate = installDate,
            lastUpdated = lastUpdated
        )
    }
    
    /**
     * Update app permissions
     */
    private suspend fun updateAppPermissions(packageName: String, packageInfo: PackageManager.PackageInfo) {
        val requestedPermissions = packageInfo.requestedPermissions ?: return
        val permissionFlags = packageInfo.requestedPermissionsFlags
        
        // Check camera permission
        val hasCameraPermission = hasPermission(
            requestedPermissions,
            permissionFlags,
            android.Manifest.permission.CAMERA
        )
        dataSource.updateAppPermission(packageName, ResourceType.CAMERA, hasCameraPermission)
        
        // Check microphone permission
        val hasMicrophonePermission = hasPermission(
            requestedPermissions,
            permissionFlags,
            android.Manifest.permission.RECORD_AUDIO
        )
        dataSource.updateAppPermission(packageName, ResourceType.MICROPHONE, hasMicrophonePermission)
        
        // Check location permissions
        val hasLocationPermission = hasPermission(
            requestedPermissions,
            permissionFlags,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) || hasPermission(
            requestedPermissions,
            permissionFlags,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
        dataSource.updateAppPermission(packageName, ResourceType.LOCATION, hasLocationPermission)
        
        // Check storage permissions
        val hasStoragePermission = hasPermission(
            requestedPermissions,
            permissionFlags,
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        ) || hasPermission(
            requestedPermissions,
            permissionFlags,
            android.Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        dataSource.updateAppPermission(packageName, ResourceType.STORAGE, hasStoragePermission)
        
        // Update risk level based on permissions
        updateAppRiskLevel(packageName)
    }
    
    /**
     * Check if a specific permission is granted
     */
    private fun hasPermission(
        permissions: Array<String>,
        flags: IntArray,
        targetPermission: String
    ): Boolean {
        for (i in permissions.indices) {
            if (permissions[i] == targetPermission) {
                return flags[i] and PackageManager.PERMISSION_GRANTED != 0
            }
        }
        return false
    }
    
    /**
     * Update app risk level based on permissions and usage
     */
    private suspend fun updateAppRiskLevel(packageName: String) {
        val appInfo = dataSource.getAppInfoByPackageName(packageName) ?: return
        
        // Count sensitive permissions
        var sensitivePermissionCount = 0
        if (appInfo.hasCameraPermission) sensitivePermissionCount++
        if (appInfo.hasMicrophonePermission) sensitivePermissionCount++
        if (appInfo.hasLocationPermission) sensitivePermissionCount++
        if (appInfo.hasStoragePermission) sensitivePermissionCount++
        
        // Determine risk level based on permissions
        val riskLevel = when {
            sensitivePermissionCount >= 3 -> RiskLevel.HIGH
            sensitivePermissionCount >= 1 -> RiskLevel.MEDIUM
            sensitivePermissionCount == 0 -> RiskLevel.LOW
            else -> RiskLevel.UNKNOWN
        }
        
        // Update risk level
        database.appInfoDao().updateRiskLevel(packageName, riskLevel)
    }
    
    /**
     * Clean up old access events
     */
    suspend fun cleanupOldEvents(days: Int = 30) {
        val cutoffDate = Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong()))
        dataSource.deleteAccessEventsBefore(cutoffDate)
    }
}
