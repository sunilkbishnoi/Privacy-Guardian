package com.example.privacyguardian.dashboard.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.models.RiskLevel
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * ViewModel for the main dashboard screen
 * Provides data and business logic for the dashboard UI
 */
class DashboardViewModel(private val repository: ResourceTrackingRepository) : ViewModel() {

    // Privacy score (0-100)
    private val _privacyScore = MutableLiveData<Int>()
    val privacyScore: LiveData<Int> = _privacyScore
    
    // Recent access events
    private val _recentEvents = MediatorLiveData<List<AccessEvent>>()
    val recentEvents: LiveData<List<AccessEvent>> = _recentEvents
    
    // High-risk apps
    private val _highRiskApps = MediatorLiveData<List<AppInfo>>()
    val highRiskApps: LiveData<List<AppInfo>> = _highRiskApps
    
    // Resource access counts
    private val _resourceAccessCounts = MutableLiveData<Map<ResourceType, Int>>()
    val resourceAccessCounts: LiveData<Map<ResourceType, Int>> = _resourceAccessCounts
    
    // Monitoring state
    val monitoringState: LiveData<Boolean> = repository.monitoringState
    
    init {
        // Load recent events (last 24 hours)
        loadRecentEvents()
        
        // Load high-risk apps
        loadHighRiskApps()
        
        // Calculate privacy score
        calculatePrivacyScore()
    }
    
    /**
     * Start monitoring for resource access
     */
    fun startMonitoring() {
        viewModelScope.launch {
            repository.startMonitoring()
        }
    }
    
    /**
     * Stop monitoring for resource access
     */
    fun stopMonitoring() {
        viewModelScope.launch {
            repository.stopMonitoring()
        }
    }
    
    /**
     * Load recent access events (last 24 hours)
     */
    private fun loadRecentEvents() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.HOUR, -24)
        val oneDayAgo = calendar.time
        
        val eventsSource = repository.getAccessEventsByDateRange(oneDayAgo, Date())
        _recentEvents.addSource(eventsSource) { events ->
            _recentEvents.value = events.take(10) // Show only the 10 most recent events
            calculateResourceAccessCounts(events)
        }
    }
    
    /**
     * Load high-risk apps
     */
    private fun loadHighRiskApps() {
        val appsSource = repository.getAppsByRiskLevel(RiskLevel.HIGH)
        _highRiskApps.addSource(appsSource) { apps ->
            _highRiskApps.value = apps.take(5) // Show only the top 5 high-risk apps
        }
    }
    
    /**
     * Calculate resource access counts
     */
    private fun calculateResourceAccessCounts(events: List<AccessEvent>) {
        val counts = mutableMapOf<ResourceType, Int>()
        
        // Initialize counts for all resource types
        ResourceType.values().forEach { resourceType ->
            counts[resourceType] = 0
        }
        
        // Count events by resource type
        events.forEach { event ->
            val count = counts[event.resourceType] ?: 0
            counts[event.resourceType] = count + 1
        }
        
        _resourceAccessCounts.value = counts
    }
    
    /**
     * Calculate privacy score based on app permissions and access events
     * Score ranges from 0 (poor) to 100 (excellent)
     */
    private fun calculatePrivacyScore() {
        viewModelScope.launch {
            try {
                // Get counts of apps by risk level
                val highRiskCount = repository.getAppsByRiskLevel(RiskLevel.HIGH).value?.size ?: 0
                val mediumRiskCount = repository.getAppsByRiskLevel(RiskLevel.MEDIUM).value?.size ?: 0
                
                // Get recent access events (last 7 days)
                val calendar = Calendar.getInstance()
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                val sevenDaysAgo = calendar.time
                val recentEvents = repository.getAccessEventsByDateRange(sevenDaysAgo, Date()).value ?: emptyList()
                
                // Calculate base score (100 points)
                var score = 100
                
                // Deduct points for high-risk apps (up to -30 points)
                score -= minOf(highRiskCount * 5, 30)
                
                // Deduct points for medium-risk apps (up to -20 points)
                score -= minOf(mediumRiskCount * 2, 20)
                
                // Deduct points for frequent resource access (up to -30 points)
                val accessFrequency = recentEvents.size
                score -= minOf(accessFrequency / 5, 30)
                
                // Ensure score is between 0 and 100
                score = score.coerceIn(0, 100)
                
                _privacyScore.value = score
                
            } catch (e: Exception) {
                // Default score if calculation fails
                _privacyScore.value = 50
            }
        }
    }
    
    /**
     * Refresh dashboard data
     */
    fun refreshData() {
        viewModelScope.launch {
            repository.refreshAppInfo()
            loadRecentEvents()
            loadHighRiskApps()
            calculatePrivacyScore()
        }
    }
}
