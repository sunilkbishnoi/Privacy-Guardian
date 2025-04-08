package com.example.privacyguardian.tracking.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.RiskLevel
import java.util.Date

/**
 * Data Access Object for AppInfo entities
 * Provides methods to query and manipulate app information data
 */
@Dao
interface AppInfoDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppInfo(appInfo: AppInfo)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAppInfo(appInfoList: List<AppInfo>)
    
    @Update
    suspend fun updateAppInfo(appInfo: AppInfo)
    
    @Delete
    suspend fun deleteAppInfo(appInfo: AppInfo)
    
    @Query("SELECT * FROM app_info ORDER BY appName ASC")
    fun getAllAppInfo(): LiveData<List<AppInfo>>
    
    @Query("SELECT * FROM app_info WHERE packageName = :packageName")
    suspend fun getAppInfoByPackageName(packageName: String): AppInfo?
    
    @Query("SELECT * FROM app_info WHERE packageName = :packageName")
    fun observeAppInfoByPackageName(packageName: String): LiveData<AppInfo>
    
    @Query("SELECT * FROM app_info WHERE hasCameraPermission = 1")
    fun getAppsWithCameraPermission(): LiveData<List<AppInfo>>
    
    @Query("SELECT * FROM app_info WHERE hasMicrophonePermission = 1")
    fun getAppsWithMicrophonePermission(): LiveData<List<AppInfo>>
    
    @Query("SELECT * FROM app_info WHERE hasLocationPermission = 1")
    fun getAppsWithLocationPermission(): LiveData<List<AppInfo>>
    
    @Query("SELECT * FROM app_info WHERE hasStoragePermission = 1")
    fun getAppsWithStoragePermission(): LiveData<List<AppInfo>>
    
    @Query("SELECT * FROM app_info WHERE riskLevel = :riskLevel ORDER BY appName ASC")
    fun getAppsByRiskLevel(riskLevel: RiskLevel): LiveData<List<AppInfo>>
    
    @Query("SELECT * FROM app_info WHERE lastUsed >= :since ORDER BY lastUsed DESC")
    fun getRecentlyUsedApps(since: Date): LiveData<List<AppInfo>>
    
    @Query("SELECT COUNT(*) FROM app_info WHERE riskLevel = :riskLevel")
    suspend fun getCountByRiskLevel(riskLevel: RiskLevel): Int
    
    @Query("UPDATE app_info SET hasCameraPermission = :hasPermission WHERE packageName = :packageName")
    suspend fun updateCameraPermission(packageName: String, hasPermission: Boolean)
    
    @Query("UPDATE app_info SET hasMicrophonePermission = :hasPermission WHERE packageName = :packageName")
    suspend fun updateMicrophonePermission(packageName: String, hasPermission: Boolean)
    
    @Query("UPDATE app_info SET hasLocationPermission = :hasPermission WHERE packageName = :packageName")
    suspend fun updateLocationPermission(packageName: String, hasPermission: Boolean)
    
    @Query("UPDATE app_info SET hasStoragePermission = :hasPermission WHERE packageName = :packageName")
    suspend fun updateStoragePermission(packageName: String, hasPermission: Boolean)
    
    @Query("UPDATE app_info SET lastUsed = :lastUsed WHERE packageName = :packageName")
    suspend fun updateLastUsed(packageName: String, lastUsed: Date)
    
    @Query("UPDATE app_info SET riskLevel = :riskLevel WHERE packageName = :packageName")
    suspend fun updateRiskLevel(packageName: String, riskLevel: RiskLevel)
    
    @Query("DELETE FROM app_info WHERE packageName NOT IN (:installedPackages)")
    suspend fun deleteUninstalledApps(installedPackages: List<String>): Int
}
