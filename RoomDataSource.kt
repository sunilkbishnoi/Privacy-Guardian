package com.example.privacyguardian.tracking.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.example.privacyguardian.tracking.database.AccessEventDao
import com.example.privacyguardian.tracking.database.AppInfoDao
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date

/**
 * Room Database implementation of DataSource
 * Provides access to local database for storing and retrieving data
 */
class RoomDataSource(
    private val accessEventDao: AccessEventDao,
    private val appInfoDao: AppInfoDao
) : DataSource {
    
    // Access Event operations
    override suspend fun insertAccessEvent(accessEvent: AccessEvent): Long {
        return accessEventDao.insertAccessEvent(accessEvent)
    }
    
    override suspend fun updateAccessEvent(accessEvent: AccessEvent) {
        accessEventDao.updateAccessEvent(accessEvent)
    }
    
    override suspend fun deleteAccessEvent(accessEvent: AccessEvent) {
        accessEventDao.deleteAccessEvent(accessEvent)
    }
    
    override suspend fun getAccessEventById(id: Long): AccessEvent? {
        return accessEventDao.getAccessEventById(id)
    }
    
    override suspend fun getAccessEventsByPackageName(packageName: String): List<AccessEvent> {
        return withContext(Dispatchers.IO) {
            accessEventDao.getAccessEventsByPackageName(packageName).value ?: emptyList()
        }
    }
    
    override suspend fun getAccessEventsByResourceType(resourceType: ResourceType): List<AccessEvent> {
        return withContext(Dispatchers.IO) {
            accessEventDao.getAccessEventsByResourceType(resourceType).value ?: emptyList()
        }
    }
    
    override suspend fun getAccessEventsByDateRange(startDate: Date, endDate: Date): List<AccessEvent> {
        return withContext(Dispatchers.IO) {
            accessEventDao.getAccessEventsByDateRange(startDate, endDate).value ?: emptyList()
        }
    }
    
    override suspend fun getAccessEventsSince(startDate: Date): List<AccessEvent> {
        return withContext(Dispatchers.IO) {
            accessEventDao.getAccessEventsSince(startDate).value ?: emptyList()
        }
    }
    
    override suspend fun getUnnotifiedAccessEvents(): List<AccessEvent> {
        return accessEventDao.getUnnotifiedAccessEvents()
    }
    
    override suspend fun markAccessEventAsNotified(id: Long) {
        accessEventDao.markAsNotified(id)
    }
    
    override suspend fun deleteAccessEventsBefore(before: Date): Int {
        return accessEventDao.deleteAccessEventsBefore(before)
    }
    
    // App Info operations
    override suspend fun insertAppInfo(appInfo: AppInfo) {
        appInfoDao.insertAppInfo(appInfo)
    }
    
    override suspend fun updateAppInfo(appInfo: AppInfo) {
        appInfoDao.updateAppInfo(appInfo)
    }
    
    override suspend fun deleteAppInfo(appInfo: AppInfo) {
        appInfoDao.deleteAppInfo(appInfo)
    }
    
    override suspend fun getAppInfoByPackageName(packageName: String): AppInfo? {
        return appInfoDao.getAppInfoByPackageName(packageName)
    }
    
    override suspend fun getAllAppInfo(): List<AppInfo> {
        return withContext(Dispatchers.IO) {
            appInfoDao.getAllAppInfo().value ?: emptyList()
        }
    }
    
    override suspend fun getAppsWithPermission(resourceType: ResourceType): List<AppInfo> {
        return withContext(Dispatchers.IO) {
            when (resourceType) {
                ResourceType.CAMERA -> appInfoDao.getAppsWithCameraPermission()
                ResourceType.MICROPHONE -> appInfoDao.getAppsWithMicrophonePermission()
                ResourceType.LOCATION -> appInfoDao.getAppsWithLocationPermission()
                ResourceType.STORAGE -> appInfoDao.getAppsWithStoragePermission()
            }.value ?: emptyList()
        }
    }
    
    override suspend fun updateAppPermission(packageName: String, resourceType: ResourceType, hasPermission: Boolean) {
        when (resourceType) {
            ResourceType.CAMERA -> appInfoDao.updateCameraPermission(packageName, hasPermission)
            ResourceType.MICROPHONE -> appInfoDao.updateMicrophonePermission(packageName, hasPermission)
            ResourceType.LOCATION -> appInfoDao.updateLocationPermission(packageName, hasPermission)
            ResourceType.STORAGE -> appInfoDao.updateStoragePermission(packageName, hasPermission)
        }
    }
    
    override suspend fun updateAppLastUsed(packageName: String, lastUsed: Date) {
        appInfoDao.updateLastUsed(packageName, lastUsed)
    }
    
    override suspend fun deleteUninstalledApps(installedPackages: List<String>): Int {
        return appInfoDao.deleteUninstalledApps(installedPackages)
    }
}
