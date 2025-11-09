package com.example.restrauntfinder.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.restrauntfinder.data.local.entities.ReviewEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Review operations
 * Uses Flow for reactive data updates
 */
@Dao
interface ReviewDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity): Long

    @Query("SELECT * FROM reviews WHERE restaurantFsqId = :fsqId ORDER BY createdAt DESC")
    fun getReviewsForRestaurant(fsqId: String): Flow<List<ReviewEntity>>
}