package com.example.restrauntfinder.data.repositories

import com.example.restrauntfinder.data.local.dao.UserDao
import com.example.restrauntfinder.data.local.entities.UserEntity
import com.example.restrauntfinder.domain.models.User
import com.example.restrauntfinder.utils.PreferencesManager
import com.example.restrauntfinder.utils.UiErrorState
import com.example.restrauntfinder.utils.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository handling authentication operations
 * Manages user registration, login, and session
 */
class AuthRepository(
    private val userDao: UserDao,
    private val preferencesManager: PreferencesManager
) {

    /**
     * Register a new user
     * @return Resource with user data or error
     */
    suspend fun register(
        email: String,
        password: String,
        name: String
    ): UiState<User> = withContext(Dispatchers.IO) {
        try {
            // Check if user already exists
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                return@withContext UiState.Error(UiErrorState.ValidationError(Throwable(message = "User already exists")))
            }

            // Create new user
            val userEntity = UserEntity(
                email = email,
                password = password,
                name = name
            )

            val userId = userDao.insertUser(userEntity)
            val user = User(
                id = userId,
                email = email,
                name = name,
                createdAt = System.currentTimeMillis()
            )

            // Save session
            preferencesManager.saveUser(user)

            UiState.Success(user)
        } catch (e: Exception) {
            UiState.Error(UiErrorState.UnknownError(Throwable(message = "Registration failed: ${e.message}")))
        }
    }

    /**
     * Login existing user
     * @return Resource with user data or error
     */
    suspend fun login(
        email: String,
        password: String
    ): UiState<User> = withContext(Dispatchers.IO) {
        try {
            val userEntity = userDao.getUserByEmailAndPassword(email, password)
                ?: return@withContext UiState.Error(UiErrorState.ValidationError(Throwable(message = "Invalid email or password")))

            val user = User(
                id = userEntity.id,
                email = userEntity.email,
                name = userEntity.name,
                createdAt = userEntity.createdAt
            )

            // Save session
            preferencesManager.saveUser(user)

            UiState.Success(user)
        } catch (e: Exception) {
            UiState.Error(UiErrorState.UnknownError(Throwable(message = "Login failed")))
        }
    }

    /**
     * Get currently logged in user
     */
    fun getCurrentUser(): User? {
        return preferencesManager.getUser()
    }

    /**
     * Logout current user
     */
    fun logout() {
        preferencesManager.clearUser()
    }

    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return preferencesManager.getUser() != null
    }
}
