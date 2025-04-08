package com.example.privacyguardian.dashboard.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the settings screen
 * Provides data and business logic for app settings
 */
class SettingsViewModel(private val repository: ResourceTrackingRepository) : ViewModel() {

    // Notification settings
    private val _notifyOnCameraAccess = MutableLiveData(true)
    val notifyOnCameraAccess: LiveData<Boolean> = _notifyOnCameraAccess
    
    private val _notifyOnMicrophoneAccess = MutableLiveData(true)
    val notifyOnMicrophoneAccess: LiveData<Boolean> = _notifyOnMicrophoneAccess
    
    private val _notifyOnLocationAccess = MutableLiveData(true)
    val notifyOnLocationAccess: LiveData<Boolean> = _notifyOnLocationAccess
    
    private val _notifyOnStorageAccess = MutableLiveData(true)
    val notifyOnStorageAccess: LiveData<Boolean> = _notifyOnStorageAccess
    
    // Theme settings
    private val _useDarkTheme = MutableLiveData(false)
    val useDarkTheme: LiveData<Boolean> = _useDarkTheme
    
    // Data retention settings
    private val _dataRetentionPeriodDays = MutableLiveData(30)
    val dataRetentionPeriodDays: LiveData<Int> = _dataRetentionPeriodDays
    
    // Monitoring state
    val monitoringState: LiveData<Boolean> = repository.monitoringState
    
    /**
     * Set notification setting for camera access
     */
    fun setNotifyOnCameraAccess(enabled: Boolean) {
        _notifyOnCameraAccess.value = enabled
        saveSettings()
    }
    
    /**
     * Set notification setting for microphone access
     */
    fun setNotifyOnMicrophoneAccess(enabled: Boolean) {
        _notifyOnMicrophoneAccess.value = enabled
        saveSettings()
    }
    
    /**
     * Set notification setting for location access
     */
    fun setNotifyOnLocationAccess(enabled: Boolean) {
        _notifyOnLocationAccess.value = enabled
        saveSettings()
    }
    
    /**
     * Set notification setting for storage access
     */
    fun setNotifyOnStorageAccess(enabled: Boolean) {
        _notifyOnStorageAccess.value = enabled
        saveSettings()
    }
    
    /**
     * Set theme setting
     */
    fun setUseDarkTheme(useDark: Boolean) {
        _useDarkTheme.value = useDark
        saveSettings()
    }
    
    /**
     * Set data retention period
     */
    fun setDataRetentionPeriodDays(days: Int) {
        _dataRetentionPeriodDays.value = days
        saveSettings()
        
        // Clean up old events based on new retention period
        viewModelScope.launch {
            repository.cleanupOldEvents(days)
        }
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
     * Save settings to persistent storage
     * In a real implementation, this would use SharedPreferences or DataStore
     */
    private fun saveSettings() {
        // This is a placeholder for actual settings persistence
        // In a real app, we would save to SharedPreferences or DataStore
    }
    
    /**
     * Load settings from persistent storage
     * In a real implementation, this would use SharedPreferences or DataStore
     */
    private fun loadSettings() {
        // This is a placeholder for actual settings loading
        // In a real app, we would load from SharedPreferences or DataStore
    }
}
