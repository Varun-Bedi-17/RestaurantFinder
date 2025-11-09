package com.example.restrauntfinder.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


/**
 * Entity representing a user review for a restaurant
 * Foreign key ensures data integrity with users table
 */
@Entity(
    tableName = "reviews",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["restaurantFsqId"]),
        Index(value = ["userId"])
    ]
)
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val restaurantFsqId: String,
    val userId: Long,
    val rating: Float,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)
