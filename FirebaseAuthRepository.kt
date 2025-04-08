package com.example.privacyguardian.auth

import com.example.privacyguardian.auth.models.User
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

/**
 * Repository for Firebase Authentication operations
 * Handles direct interaction with Firebase Auth APIs
 */
class FirebaseAuthRepository {
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * Get current authenticated user
     */
    fun getCurrentUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    /**
     * Sign in with email and password
     */
    suspend fun signInWithEmailPassword(email: String, password: String): FirebaseUser {
        val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        return authResult.user ?: throw IllegalStateException("Authentication succeeded but user is null")
    }

    /**
     * Sign in with credential (Google, Facebook, etc.)
     */
    suspend fun signInWithCredential(credential: AuthCredential): FirebaseUser {
        val authResult = firebaseAuth.signInWithCredential(credential).await()
        return authResult.user ?: throw IllegalStateException("Authentication succeeded but user is null")
    }

    /**
     * Register new user with email and password
     */
    suspend fun registerWithEmailPassword(email: String, password: String): FirebaseUser {
        val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        return authResult.user ?: throw IllegalStateException("Registration succeeded but user is null")
    }

    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(email: String) {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    /**
     * Sign out current user
     */
    fun signOut() {
        firebaseAuth.signOut()
    }
}
