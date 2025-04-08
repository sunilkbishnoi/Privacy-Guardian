package com.example.privacyguardian.tracking.models

/**
 * Enum representing types of sensitive resources that can be accessed by apps
 */
enum class ResourceType {
    CAMERA,
    MICROPHONE,
    LOCATION,
    STORAGE;
    
    companion object {
        fun fromPermission(permission: String): ResourceType? {
            return when {
                permission.contains("CAMERA") -> CAMERA
                permission.contains("RECORD_AUDIO") || permission.contains("MICROPHONE") -> MICROPHONE
                permission.contains("LOCATION") -> LOCATION
                permission.contains("STORAGE") || permission.contains("FILES") || 
                permission.contains("MEDIA") -> STORAGE
                else -> null
            }
        }
    }
}
