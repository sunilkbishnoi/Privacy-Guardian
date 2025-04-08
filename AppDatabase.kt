package com.example.privacyguardian.tracking.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.AppInfo

/**
 * Room Database for storing app information and resource access events
 */
@Database(
    entities = [AccessEvent::class, AppInfo::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accessEventDao(): AccessEventDao
    abstract fun appInfoDao(): AppInfoDao
    
    companion object {
        const val DATABASE_NAME = "privacy_guardian_db"
    }
}
