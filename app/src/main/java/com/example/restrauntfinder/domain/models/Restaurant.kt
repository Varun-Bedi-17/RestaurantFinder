package com.example.restrauntfinder.domain.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Domain model for Restaurant
 * Used throughout the app, independent of data source
 */
@Parcelize
data class Restaurant(
    val fsqId: String,
    val name: String,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
    val categories: List<String>,
    val distance: Int?,
    val photoUrl: String?,
    val rating: Double?,
    val priceLevel: Int?,
    var averageReview: Float? = null,
    var reviewCount: Int = 0,
    var isBlacklisted: Boolean = false
) : Parcelable
