package com.example.restrauntfinder.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing a restaurant cached from API
 * Includes location-based indexing for efficient queries
 */
@Entity(
    tableName = "restaurants",
    indices = [
        Index(value = ["fsqId"], unique = true),
        Index(value = ["latitude", "longitude"])
    ]
)
data class RestaurantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fsqId: String, // Foursquare ID
    val name: String,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
    val categories: List<String>,
    val distance: Int?, // Distance in meters
    val photoUrl: String?,
    val rating: Double?,
    val cachedAt: Long = System.currentTimeMillis(),
    val searchLocation: String // e.g., "lat,lng" for cache lookup
)
