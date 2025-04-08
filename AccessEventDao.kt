package com.example.privacyguardian.tracking.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.ResourceType
import java.util.Date

/**
 * Data Access Object for AccessEvent entities
 * Provides methods to query and manipulate access event data
 */
@Dao
interface AccessEventDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccessEvent(accessEvent: AccessEvent): Long
    
    @Update
    suspend fun updateAccessEvent(accessEvent: AccessEvent)
    
    @Delete
    suspend fun deleteAccessEvent(accessEvent: AccessEvent)
    
    @Query("SELECT * FROM access_events ORDER BY startTime DESC")
    fun getAllAccessEvents(): LiveData<List<AccessEvent>>
    
    @Query("SELECT * FROM access_events WHERE id = :id")
    suspend fun getAccessEventById(id: Long): AccessEvent?
    
    @Query("SELECT * FROM access_events WHERE packageName = :packageName ORDER BY startTime DESC")
    fun getAccessEventsByPackageName(packageName: String): LiveData<List<AccessEvent>>
    
    @Query("SELECT * FROM access_events WHERE resourceType = :resourceType ORDER BY startTime DESC")
    fun getAccessEventsByResourceType(resourceType: ResourceType): LiveData<List<AccessEvent>>
    
    @Query("SELECT * FROM access_events WHERE startTime BETWEEN :startDate AND :endDate ORDER BY startTime DESC")
    fun getAccessEventsByDateRange(startDate: Date, endDate: Date): LiveData<List<AccessEvent>>
    
    @Query("SELECT * FROM access_events WHERE startTime >= :startDate ORDER BY startTime DESC")
    fun getAccessEventsSince(startDate: Date): LiveData<List<AccessEvent>>
    
    @Query("SELECT * FROM access_events WHERE startTime >= :startDate AND resourceType = :resourceType ORDER BY startTime DESC")
    fun getAccessEventsByDateAndType(startDate: Date, resourceType: ResourceType): LiveData<List<AccessEvent>>
    
    @Query("SELECT COUNT(*) FROM access_events WHERE packageName = :packageName AND resourceType = :resourceType AND startTime >= :since")
    suspend fun getAccessCountByPackageAndType(packageName: String, resourceType: ResourceType, since: Date): Int
    
    @Query("SELECT * FROM access_events WHERE wasUserNotified = 0")
    suspend fun getUnnotifiedAccessEvents(): List<AccessEvent>
    
    @Query("UPDATE access_events SET wasUserNotified = 1 WHERE id = :id")
    suspend fun markAsNotified(id: Long)
    
    @Query("DELETE FROM access_events WHERE startTime < :before")
    suspend fun deleteAccessEventsBefore(before: Date): Int
}
