package com.anas.sunbatteries.ui.auth

import com.google.firebase.auth.FirebaseUser

sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
    data object Guest : AuthState
    data class Success(val user: FirebaseUser) : AuthState
    data class Error(val message: String) : AuthState
}

data class ValidationError(
    val emailError: String? = null,
    val passwordError: String? = null,
    val nameError: String? = null,
    val confirmPasswordError: String? = null,
    val phoneError: String? = null,
    val addressError: String? = null
) {
    val hasError: Boolean
        get() = emailError != null || 
                passwordError != null || 
                nameError != null || 
                confirmPasswordError != null || 
                phoneError != null || 
                addressError != null
}
