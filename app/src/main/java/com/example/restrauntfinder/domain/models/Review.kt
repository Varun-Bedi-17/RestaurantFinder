package com.example.restrauntfinder.domain.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Domain model for Review
 */
@Parcelize
data class Review(
    val id: Long = 0,
    val restaurantFsqId: String,
    val userId: Long,
    val userName: String,
    val rating: Float,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable
