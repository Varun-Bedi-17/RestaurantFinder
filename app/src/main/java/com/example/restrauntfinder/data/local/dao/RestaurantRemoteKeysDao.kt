package com.example.restrauntfinder.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.restrauntfinder.data.local.entities.RestaurantRemoteKeys

@Dao
interface RestaurantRemoteKeysDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKey(remoteKey: RestaurantRemoteKeys)

    @Query("SELECT * FROM restaurant_remote_keys WHERE searchLocation = :searchLocation")
    suspend fun getKey(searchLocation: String): RestaurantRemoteKeys?

    @Query("DELETE FROM restaurant_remote_keys WHERE searchLocation = :searchLocation")
    suspend fun clearKeys(searchLocation: String)

}