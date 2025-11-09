package com.example.restrauntfinder.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurant_remote_keys")
data class RestaurantRemoteKeys(
    @PrimaryKey val searchLocation: String,
    val nextKey: String?
)
