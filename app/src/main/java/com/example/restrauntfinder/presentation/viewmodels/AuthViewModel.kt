package com.example.restrauntfinder.presentation.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restrauntfinder.data.repositories.AuthRepository
import com.example.restrauntfinder.domain.models.User
import com.example.restrauntfinder.utils.UiErrorState
import com.example.restrauntfinder.utils.UiState
import kotlinx.coroutines.launch

/**
 * ViewModel for authentication operations
 * Manages user registration, login, and session state
 */
class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _authState = MutableLiveData<UiState<User>?>()
    val authState: LiveData<UiState<User>?> = _authState

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    init {
        checkCurrentUser()
    }

    /**
     * Check if user is already logged in
     */
    private fun checkCurrentUser() {
        _currentUser.value = authRepository.getCurrentUser()
    }

    /**
     * Register new user
     */
    fun register(email: String, password: String, name: String) {
        if (!validateInput(email, password, name)) {
            return
        }
        viewModelScope.launch {
            _authState.value = UiState.Loading
            val result = authRepository.register(email, password, name)
            _authState.value = result

            if (result is UiState.Success) {
                _currentUser.value = result.data
            }
        }
    }

    /**
     * Login existing user
     */
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message = "Email and password cannot be empty")))
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading
            val result = authRepository.login(email, password)
            _authState.value = result

            if (result is UiState.Success) {
                _currentUser.value = result.data
            }
        }
    }

    /**
     * Logout current user
     */
    fun logout() {
        authRepository.logout()
        _currentUser.value = null
    }

    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return authRepository.isLoggedIn()
    }

    /**
     * Validate registration input
     */
    private fun validateInput(email: String, password: String, name: String): Boolean {
        when {
            name.isBlank() -> {
                _authState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message = "Name cannot be empty")))
                return false
            }
            email.isBlank() -> {
                _authState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message = "Email cannot be empty")))
                return false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _authState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message = "Invalid email format")))
                return false
            }
            password.isBlank() -> {
                _authState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message = "Password cannot be empty")))
                return false
            }
            password.length < 6 -> {
                _authState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message = "Password must be at least 6 characters")))
                return false
            }
        }
        return true
    }

    /**
     * Reset auth state
     */
    fun resetAuthState() {
        _authState.value = null
    }
}