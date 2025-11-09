package com.example.restrauntfinder.utils

import android.content.SharedPreferences
import com.google.gson.Gson
import androidx.core.content.edit
import com.example.restrauntfinder.domain.models.User

/**
 * Manager shared preferences
 * Handles user session persistence
 */
class PreferencesManager(
    private val sharedPreferences: SharedPreferences
) {
    private val gson = Gson()

    companion object {
        private const val KEY_USER = "current_user"
        private const val KEY_LOCATION = "last_location"
    }

    /**
     * Save current user session
     */
    fun saveUser(user: User) {
        val userJson = gson.toJson(user)
        sharedPreferences.edit {
            putString(KEY_USER, userJson)
        }
    }

    /**
     * Get current user session
     */
    fun getUser(): User? {
        val userJson = sharedPreferences.getString(KEY_USER, null) ?: return null
        return try {
            gson.fromJson(userJson, User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Clear user session (logout)
     */
    fun clearUser() {
        sharedPreferences.edit {
            remove(KEY_USER)
        }
    }

    /**
     * Save last searched location
     */
    fun saveLastLocation(latitude: Double, longitude: Double) {
        sharedPreferences.edit {
            putString(KEY_LOCATION, "$latitude,$longitude")
        }
    }

    /**
     * Get last searched location
     */
    fun getLastLocation(): Pair<Double, Double>? {
        val location = sharedPreferences.getString(KEY_LOCATION, null) ?: return null
        return try {
            val parts = location.split(",")
            Pair(parts[0].toDouble(), parts[1].toDouble())
        } catch (e: Exception) {
            null
        }
    }
}