package com.example.privacyguardian.tracking.database

import androidx.room.TypeConverter
import com.example.privacyguardian.tracking.models.DetectionMethod
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.models.RiskLevel
import java.util.Date

/**
 * Type converters for Room Database
 * Handles conversion between complex types and types that Room can persist
 */
class Converters {
    // Date converters
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    
    // ResourceType converters
    @TypeConverter
    fun fromResourceType(resourceType: ResourceType): String {
        return resourceType.name
    }
    
    @TypeConverter
    fun toResourceType(value: String): ResourceType {
        return ResourceType.valueOf(value)
    }
    
    // DetectionMethod converters
    @TypeConverter
    fun fromDetectionMethod(detectionMethod: DetectionMethod): String {
        return detectionMethod.name
    }
    
    @TypeConverter
    fun toDetectionMethod(value: String): DetectionMethod {
        return DetectionMethod.valueOf(value)
    }
    
    // RiskLevel converters
    @TypeConverter
    fun fromRiskLevel(riskLevel: RiskLevel): String {
        return riskLevel.name
    }
    
    @TypeConverter
    fun toRiskLevel(value: String): RiskLevel {
        return RiskLevel.valueOf(value)
    }
}
