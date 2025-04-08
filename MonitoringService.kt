package com.example.privacyguardian.tracking.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Foreground service for continuous monitoring of resource access
 */
class MonitoringService : LifecycleService() {

    private lateinit var repository: ResourceTrackingRepository
    private lateinit var notificationHelper: NotificationHelper
    private var isRunning = false
    
    companion object {
        private const val CHECK_INTERVAL_MS = 10000L // 10 seconds
    }
    
    override fun onCreate() {
        super.onCreate()
        repository = ResourceTrackingRepository(applicationContext)
        notificationHelper = NotificationHelper(applicationContext)
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        
        if (!isRunning) {
            startMonitoring()
        }
        
        return START_STICKY
    }
    
    private fun startMonitoring() {
        // Start as foreground service with notification
        val notification = notificationHelper.createMonitoringNotification()
        startForeground(NotificationHelper.NOTIFICATION_ID_MONITORING, notification)
        
        isRunning = true
        
        // Start monitoring in repository
        lifecycleScope.launch {
            repository.startMonitoring()
            
            // Periodic check for access events
            while (isRunning) {
                checkForAccessEvents()
                delay(CHECK_INTERVAL_MS)
            }
        }
    }
    
    private suspend fun checkForAccessEvents() = withContext(Dispatchers.IO) {
        try {
            // Check for new access events
            val newEvents = repository.checkForAccessEvents()
            
            // Get unnotified events
            val unnotifiedEvents = repository.getUnnotifiedAccessEvents()
            
            // Show notifications for unnotified events
            for (event in unnotifiedEvents) {
                notificationHelper.showAccessEventNotification(event)
                repository.markAccessEventAsNotified(event.id)
            }
            
            // Periodically refresh app info (once per hour)
            val currentTimeMillis = System.currentTimeMillis()
            val oneHourMillis = TimeUnit.HOURS.toMillis(1)
            if (currentTimeMillis % oneHourMillis < CHECK_INTERVAL_MS) {
                repository.refreshAppInfo()
            }
            
            // Periodically clean up old events (once per day)
            val oneDayMillis = TimeUnit.DAYS.toMillis(1)
            if (currentTimeMillis % oneDayMillis < CHECK_INTERVAL_MS) {
                repository.cleanupOldEvents()
            }
            
        } catch (e: Exception) {
            // Handle exceptions
        }
    }
    
    override fun onDestroy() {
        isRunning = false
        lifecycleScope.launch {
            repository.stopMonitoring()
        }
        super.onDestroy()
    }
}
