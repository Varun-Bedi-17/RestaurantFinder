package com.example.restrauntfinder.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing blacklisted (thumbs down) restaurants
 * Users can mark restaurants to never show again
 */
@Entity(
    tableName = "blacklisted_restaurants",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId", "restaurantFsqId"], unique = true)
    ]
)
data class BlockedEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val restaurantFsqId: String,
    val blacklistedAt: Long = System.currentTimeMillis()
)