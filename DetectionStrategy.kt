package com.example.privacyguardian.tracking.detection

import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.ResourceType

/**
 * Interface for detection strategies
 * Implements the Strategy pattern for different detection mechanisms
 */
interface DetectionStrategy {
    /**
     * Start monitoring for resource access
     * @return true if monitoring started successfully
     */
    suspend fun startMonitoring(): Boolean
    
    /**
     * Stop monitoring for resource access
     */
    suspend fun stopMonitoring()
    
    /**
     * Check for resource access events
     * @return list of detected access events
     */
    suspend fun checkForAccessEvents(): List<AccessEvent>
    
    /**
     * Get the resource types this strategy can detect
     * @return list of detectable resource types
     */
    fun getDetectableResourceTypes(): List<ResourceType>
    
    /**
     * Check if this strategy is available on the current device
     * @return true if the strategy can be used
     */
    fun isAvailable(): Boolean
}
