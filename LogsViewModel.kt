package com.example.privacyguardian.dashboard.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

/**
 * ViewModel for the logs screen
 * Provides data and business logic for displaying and filtering access logs
 */
class LogsViewModel(private val repository: ResourceTrackingRepository) : ViewModel() {

    // All access events
    private val _accessEvents = MediatorLiveData<List<AccessEvent>>()
    val accessEvents: LiveData<List<AccessEvent>> = _accessEvents
    
    // Filtered access events
    private val _filteredEvents = MutableLiveData<List<AccessEvent>>()
    val filteredEvents: LiveData<List<AccessEvent>> = _filteredEvents
    
    // Current filter settings
    private val _currentResourceTypeFilter = MutableLiveData<ResourceType?>()
    val currentResourceTypeFilter: LiveData<ResourceType?> = _currentResourceTypeFilter
    
    private val _currentAppFilter = MutableLiveData<String?>()
    val currentAppFilter: LiveData<String?> = _currentAppFilter
    
    private val _currentDateRangeFilter = MutableLiveData<Pair<Date, Date>?>()
    val currentDateRangeFilter: LiveData<Pair<Date, Date>?> = _currentDateRangeFilter
    
    // Search query
    private val _searchQuery = MutableLiveData<String>()
    val searchQuery: LiveData<String> = _searchQuery
    
    init {
        // Load all access events
        loadAccessEvents()
        
        // Initialize with no filters
        clearFilters()
    }
    
    /**
     * Load all access events
     */
    private fun loadAccessEvents() {
        val eventsSource = repository.getAllAccessEvents()
        _accessEvents.addSource(eventsSource) { events ->
            _accessEvents.value = events
            applyFilters()
        }
    }
    
    /**
     * Set resource type filter
     */
    fun setResourceTypeFilter(resourceType: ResourceType?) {
        _currentResourceTypeFilter.value = resourceType
        applyFilters()
    }
    
    /**
     * Set app filter
     */
    fun setAppFilter(packageName: String?) {
        _currentAppFilter.value = packageName
        applyFilters()
    }
    
    /**
     * Set date range filter
     */
    fun setDateRangeFilter(startDate: Date?, endDate: Date?) {
        if (startDate != null && endDate != null) {
            _currentDateRangeFilter.value = Pair(startDate, endDate)
        } else {
            _currentDateRangeFilter.value = null
        }
        applyFilters()
    }
    
    /**
     * Set predefined date range filter
     */
    fun setDateRangeFilter(range: DateRange) {
        val calendar = Calendar.getInstance()
        val endDate = calendar.time
        
        calendar.add(when (range) {
            DateRange.TODAY -> Calendar.DAY_OF_YEAR
            DateRange.YESTERDAY -> Calendar.DAY_OF_YEAR
            DateRange.LAST_7_DAYS -> Calendar.DAY_OF_YEAR
            DateRange.LAST_30_DAYS -> Calendar.DAY_OF_YEAR
            DateRange.ALL_TIME -> Calendar.YEAR
        }, when (range) {
            DateRange.TODAY -> 0
            DateRange.YESTERDAY -> -1
            DateRange.LAST_7_DAYS -> -7
            DateRange.LAST_30_DAYS -> -30
            DateRange.ALL_TIME -> -100
        })
        
        val startDate = if (range == DateRange.YESTERDAY) {
            val yesterdayStart = Calendar.getInstance()
            yesterdayStart.add(Calendar.DAY_OF_YEAR, -1)
            yesterdayStart.set(Calendar.HOUR_OF_DAY, 0)
            yesterdayStart.set(Calendar.MINUTE, 0)
            yesterdayStart.set(Calendar.SECOND, 0)
            yesterdayStart.time
        } else if (range == DateRange.TODAY) {
            val todayStart = Calendar.getInstance()
            todayStart.set(Calendar.HOUR_OF_DAY, 0)
            todayStart.set(Calendar.MINUTE, 0)
            todayStart.set(Calendar.SECOND, 0)
            todayStart.time
        } else {
            calendar.time
        }
        
        setDateRangeFilter(startDate, endDate)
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
        _currentResourceTypeFilter.value = null
        _currentAppFilter.value = null
        _currentDateRangeFilter.value = null
        _searchQuery.value = ""
        applyFilters()
    }
    
    /**
     * Apply current filters to access events
     */
    private fun applyFilters() {
        val events = _accessEvents.value ?: emptyList()
        var filtered = events
        
        // Apply resource type filter
        _currentResourceTypeFilter.value?.let { resourceType ->
            filtered = filtered.filter { it.resourceType == resourceType }
        }
        
        // Apply app filter
        _currentAppFilter.value?.let { packageName ->
            filtered = filtered.filter { it.packageName == packageName }
        }
        
        // Apply date range filter
        _currentDateRangeFilter.value?.let { (startDate, endDate) ->
            filtered = filtered.filter { 
                it.startTime.time >= startDate.time && 
                (it.endTime?.time ?: Long.MAX_VALUE) <= endDate.time 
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
        
        _filteredEvents.value = filtered
    }
    
    /**
     * Delete an access event
     */
    fun deleteAccessEvent(accessEvent: AccessEvent) {
        viewModelScope.launch {
            repository.deleteAccessEvent(accessEvent)
        }
    }
    
    /**
     * Refresh logs data
     */
    fun refreshData() {
        loadAccessEvents()
    }
    
    /**
     * Predefined date ranges for filtering
     */
    enum class DateRange {
        TODAY,
        YESTERDAY,
        LAST_7_DAYS,
        LAST_30_DAYS,
        ALL_TIME
    }
}
