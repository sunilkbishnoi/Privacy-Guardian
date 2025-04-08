package com.example.privacyguardian.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.privacyguardian.auth.models.User
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.lang.Exception

/**
 * ViewModel for authentication operations
 * Handles business logic for login, registration, and password reset
 */
class AuthViewModel(private val repository: FirebaseAuthRepository) : ViewModel() {

    // Authentication state
    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    // Current user
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    init {
        // Check if user is already signed in
        checkAuthState()
    }

    /**
     * Check current authentication state
     */
    private fun checkAuthState() {
        val firebaseUser = repository.getCurrentUser()
        if (firebaseUser != null) {
            _currentUser.value = mapFirebaseUserToUser(firebaseUser)
            _authState.value = AuthState.AUTHENTICATED
        } else {
            _currentUser.value = null
            _authState.value = AuthState.UNAUTHENTICATED
        }
    }

    /**
     * Sign in with email and password
     */
    fun signInWithEmailPassword(email: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.LOADING
                val result = repository.signInWithEmailPassword(email, password)
                _currentUser.value = mapFirebaseUserToUser(result)
                _authState.value = AuthState.AUTHENTICATED
            } catch (e: Exception) {
                _authState.value = AuthState.ERROR
                _authState.value = AuthState.UNAUTHENTICATED
            }
        }
    }

    /**
     * Sign in with Google
     */
    fun signInWithGoogle(credential: AuthCredential) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.LOADING
                val result = repository.signInWithCredential(credential)
                _currentUser.value = mapFirebaseUserToUser(result)
                _authState.value = AuthState.AUTHENTICATED
            } catch (e: Exception) {
                _authState.value = AuthState.ERROR
                _authState.value = AuthState.UNAUTHENTICATED
            }
        }
    }

    /**
     * Register new user with email and password
     */
    fun registerWithEmailPassword(email: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.LOADING
                val result = repository.registerWithEmailPassword(email, password)
                _currentUser.value = mapFirebaseUserToUser(result)
                _authState.value = AuthState.AUTHENTICATED
            } catch (e: Exception) {
                _authState.value = AuthState.ERROR
                _authState.value = AuthState.UNAUTHENTICATED
            }
        }
    }

    /**
     * Send password reset email
     */
    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.LOADING
                repository.sendPasswordResetEmail(email)
                _authState.value = AuthState.PASSWORD_RESET_EMAIL_SENT
            } catch (e: Exception) {
                _authState.value = AuthState.ERROR
            }
        }
    }

    /**
     * Sign out current user
     */
    fun signOut() {
        repository.signOut()
        _currentUser.value = null
        _authState.value = AuthState.UNAUTHENTICATED
    }

    /**
     * Map Firebase user to app User model
     */
    private fun mapFirebaseUserToUser(firebaseUser: FirebaseUser): User {
        return User(
            uid = firebaseUser.uid,
            email = firebaseUser.email ?: "",
            displayName = firebaseUser.displayName,
            photoUrl = firebaseUser.photoUrl?.toString(),
            isEmailVerified = firebaseUser.isEmailVerified,
            lastSignInTimestamp = firebaseUser.metadata?.lastSignInTimestamp ?: 0
        )
    }
}

/**
 * Authentication states
 */
enum class AuthState {
    LOADING,
    AUTHENTICATED,
    UNAUTHENTICATED,
    PASSWORD_RESET_EMAIL_SENT,
    ERROR
}
