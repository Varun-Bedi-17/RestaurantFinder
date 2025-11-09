package com.example.restrauntfinder.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.restrauntfinder.data.local.entities.BlockedEntity


/**
 * Data Access Object to block restaurants
 * Provides method for  block, unblock, and check if restaurant is blacklisted
 */
@Dao
interface BlockedDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlacklistedRestaurant(blacklisted: BlockedEntity)
}