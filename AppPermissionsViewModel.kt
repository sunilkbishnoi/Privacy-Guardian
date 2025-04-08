package com.example.privacyguardian.dashboard.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.models.RiskLevel
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the app permissions screen
 * Provides data and business logic for displaying and managing app permissions
 */
class AppPermissionsViewModel(private val repository: ResourceTrackingRepository) : ViewModel() {

    // All apps
    private val _allApps = MediatorLiveData<List<AppInfo>>()
    val allApps: LiveData<List<AppInfo>> = _allApps
    
    // Filtered apps
    private val _filteredApps = MutableLiveData<List<AppInfo>>()
    val filteredApps: LiveData<List<AppInfo>> = _filteredApps
    
    // Current filter settings
    private val _currentRiskLevelFilter = MutableLiveData<RiskLevel?>()
    val currentRiskLevelFilter: LiveData<RiskLevel?> = _currentRiskLevelFilter
    
    private val _currentResourceTypeFilter = MutableLiveData<ResourceType?>()
    val currentResourceTypeFilter: LiveData<ResourceType?> = _currentResourceTypeFilter
    
    // Search query
    private val _searchQuery = MutableLiveData<String>()
    val searchQuery: LiveData<String> = _searchQuery
    
    // Permission counts
    private val _permissionCounts = MutableLiveData<Map<ResourceType, Int>>()
    val permissionCounts: LiveData<Map<ResourceType, Int>> = _permissionCounts
    
    init {
        // Load all apps
        loadAllApps()
        
        // Initialize with no filters
        clearFilters()
    }
    
    /**
     * Load all apps
     */
    private fun loadAllApps() {
        val appsSource = repository.getAllAppInfo()
        _allApps.addSource(appsSource) { apps ->
            _allApps.value = apps
            calculatePermissionCounts(apps)
            applyFilters()
        }
    }
    
    /**
     * Calculate permission counts
     */
    private fun calculatePermissionCounts(apps: List<AppInfo>) {
        val counts = mutableMapOf<ResourceType, Int>()
        
        // Initialize counts for all resource types
        ResourceType.values().forEach { resourceType ->
            counts[resourceType] = 0
        }
        
        // Count apps by permission
        apps.forEach { app ->
            if (app.hasCameraPermission) counts[ResourceType.CAMERA] = counts[ResourceType.CAMERA]!! + 1
            if (app.hasMicrophonePermission) counts[ResourceType.MICROPHONE] = counts[ResourceType.MICROPHONE]!! + 1
            if (app.hasLocationPermission) counts[ResourceType.LOCATION] = counts[ResourceType.LOCATION]!! + 1
            if (app.hasStoragePermission) counts[ResourceType.STORAGE] = counts[ResourceType.STORAGE]!! + 1
        }
        
        _permissionCounts.value = counts
    }
    
    /**
     * Set risk level filter
     */
    fun setRiskLevelFilter(riskLevel: RiskLevel?) {
        _currentRiskLevelFilter.value = riskLevel
        applyFilters()
    }
    
    /**
     * Set resource type filter
     */
    fun setResourceTypeFilter(resourceType: ResourceType?) {
        _currentResourceTypeFilter.value = resourceType
        applyFilters()
    }
    
    /**
     * Set search query
     */
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }
    
    /**
     * Clear all filters
     */
    fun clearFilters() {
        _currentRiskLevelFilter.value = null
        _currentResourceTypeFilter.value = null
        _searchQuery.value = ""
        applyFilters()
    }
    
    /**
     * Apply current filters to apps
     */
    private fun applyFilters() {
        val apps = _allApps.value ?: emptyList()
        var filtered = apps
        
        // Apply risk level filter
        _currentRiskLevelFilter.value?.let { riskLevel ->
            filtered = filtered.filter { it.riskLevel == riskLevel }
        }
        
        // Apply resource type filter
        _currentResourceTypeFilter.value?.let { resourceType ->
            filtered = filtered.filter { 
                when (resourceType) {
                    ResourceType.CAMERA -> it.hasCameraPermission
                    ResourceType.MICROPHONE -> it.hasMicrophonePermission
                    ResourceType.LOCATION -> it.hasLocationPermission
                    ResourceType.STORAGE -> it.hasStoragePermission
                }
            }
        }
        
        // Apply search query
        _searchQuery.value?.let { query ->
            if (query.isNotEmpty()) {
                filtered = filtered.filter { 
                    it.appName.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
                }
            }
        }
        
        _filteredApps.value = filtered
    }
    
    /**
     * Refresh app data
     */
    fun refreshData() {
        viewModelScope.launch {
            repository.refreshAppInfo()
        }
    }
    
    /**
     * Get access events for a specific app
     */
    fun getAppAccessEvents(packageName: String) = 
        repository.getAccessEventsByPackageName(packageName)
}
