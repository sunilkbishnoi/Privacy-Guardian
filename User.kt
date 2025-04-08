package com.example.privacyguardian.auth.models

/**
 * User data model for authentication
 */
data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String? = null,
    val photoUrl: String? = null,
    val isEmailVerified: Boolean = false,
    val lastSignInTimestamp: Long = 0
)
