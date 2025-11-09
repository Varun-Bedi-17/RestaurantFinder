package com.example.restrauntfinder.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.restrauntfinder.data.local.dao.BlockedDao
import com.example.restrauntfinder.data.local.dao.RestaurantDao
import com.example.restrauntfinder.data.local.dao.RestaurantRemoteKeysDao
import com.example.restrauntfinder.data.local.dao.ReviewDao
import com.example.restrauntfinder.data.local.dao.UserDao
import com.example.restrauntfinder.data.local.entities.BlockedEntity
import com.example.restrauntfinder.data.local.entities.RestaurantEntity
import com.example.restrauntfinder.data.local.entities.RestaurantRemoteKeys
import com.example.restrauntfinder.data.local.entities.ReviewEntity
import com.example.restrauntfinder.data.local.entities.UserEntity

@Database(entities = [UserEntity::class,RestaurantEntity::class, ReviewEntity::class, BlockedEntity::class, RestaurantRemoteKeys::class],
    version = 1,
    exportSchema = false)
@TypeConverters(Converters::class)
abstract class MyDatabase : RoomDatabase() {
    abstract fun restaurantDao(): RestaurantDao
    abstract fun reviewDao(): ReviewDao
    abstract fun blockedDao(): BlockedDao
    abstract fun userDao(): UserDao
    abstract fun restaurantRemoteKeysDao(): RestaurantRemoteKeysDao

}