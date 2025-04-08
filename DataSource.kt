package com.example.privacyguardian.tracking.repository

import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import java.util.Date

/**
 * Interface for data sources used by the repository
 */
interface DataSource {
    /**
     * Access Event operations
     */
    suspend fun insertAccessEvent(accessEvent: AccessEvent): Long
    suspend fun updateAccessEvent(accessEvent: AccessEvent)
    suspend fun deleteAccessEvent(accessEvent: AccessEvent)
    suspend fun getAccessEventById(id: Long): AccessEvent?
    suspend fun getAccessEventsByPackageName(packageName: String): List<AccessEvent>
    suspend fun getAccessEventsByResourceType(resourceType: ResourceType): List<AccessEvent>
    suspend fun getAccessEventsByDateRange(startDate: Date, endDate: Date): List<AccessEvent>
    suspend fun getAccessEventsSince(startDate: Date): List<AccessEvent>
    suspend fun getUnnotifiedAccessEvents(): List<AccessEvent>
    suspend fun markAccessEventAsNotified(id: Long)
    suspend fun deleteAccessEventsBefore(before: Date): Int
    
    /**
     * App Info operations
     */
    suspend fun insertAppInfo(appInfo: AppInfo)
    suspend fun updateAppInfo(appInfo: AppInfo)
    suspend fun deleteAppInfo(appInfo: AppInfo)
    suspend fun getAppInfoByPackageName(packageName: String): AppInfo?
    suspend fun getAllAppInfo(): List<AppInfo>
    suspend fun getAppsWithPermission(resourceType: ResourceType): List<AppInfo>
    suspend fun updateAppPermission(packageName: String, resourceType: ResourceType, hasPermission: Boolean)
    suspend fun updateAppLastUsed(packageName: String, lastUsed: Date)
    suspend fun deleteUninstalledApps(installedPackages: List<String>): Int
}
