package com.example.restrauntfinder.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.restrauntfinder.data.local.entities.RestaurantEntity

/**
 * Data Access Object for Restaurant operations
 * Supports pagination and blacklist filtering
 */
@Dao
interface RestaurantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurants(restaurants: List<RestaurantEntity>)

    @Query(
        """
        SELECT * FROM restaurants 
        WHERE searchLocation = :searchLocation 
        AND fsqId NOT IN (
            SELECT restaurantFsqId FROM blacklisted_restaurants WHERE userId = :userId
        )
        ORDER BY distance ASC
    """
    )
    fun getRestaurantsPagingSource(
        searchLocation: String,
        userId: Long
    ): PagingSource<Int, RestaurantEntity>

    @Query(
        """
    SELECT COUNT(*) FROM restaurants 
    WHERE searchLocation = :searchLocation 
    AND fsqId NOT IN (
        SELECT restaurantFsqId 
        FROM blacklisted_restaurants 
        WHERE userId = :userId
    )
    """
    )

    suspend fun getRestaurantsCount(
        searchLocation: String,
        userId: Long
    ): Int

    @Query("DELETE FROM restaurants WHERE searchLocation = :searchLocation")
    suspend fun deleteRestaurantsByLocation(searchLocation: String)

    @Query("DELETE FROM restaurants WHERE cachedAt < :timestamp")
    suspend fun deleteOldRestaurants(timestamp: Long)
}