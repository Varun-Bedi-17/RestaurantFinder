package com.example.restrauntfinder.data.repositories

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.restrauntfinder.data.api.PlacesApi
import com.example.restrauntfinder.data.local.MyDatabase
import com.example.restrauntfinder.data.local.dao.BlockedDao
import com.example.restrauntfinder.data.local.dao.RestaurantDao
import com.example.restrauntfinder.data.local.dao.ReviewDao
import com.example.restrauntfinder.data.local.dao.UserDao
import com.example.restrauntfinder.data.local.entities.BlockedEntity
import com.example.restrauntfinder.data.local.entities.RestaurantEntity
import com.example.restrauntfinder.data.local.entities.ReviewEntity
import com.example.restrauntfinder.data.paging.RestaurantRemoteMediator
import com.example.restrauntfinder.domain.models.Restaurant
import com.example.restrauntfinder.domain.models.Review
import com.example.restrauntfinder.utils.UiErrorState
import com.example.restrauntfinder.utils.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Repository for restaurant operations
 * Handles API calls, caching, reviews, and blacklisting
 */
class RestaurantRepository(
    private val api: PlacesApi,
    private val myDatabase: MyDatabase,
    private val restaurantDao: RestaurantDao,
    private val reviewDao: ReviewDao,
    private val userDao: UserDao,
    private val blockedRestaurantDao: BlockedDao
) {

    companion object {
        const val PAGE_SIZE = 20
        private const val CACHE_VALIDITY_MS = 1000 * 10 * 60 * 60 // 10 hours
    }

    /**
     * Get paged restaurants with local caching
     * Implements RemoteMediator pattern for seamless pagination
     */
    @OptIn(ExperimentalPagingApi::class)
    fun getRestaurantsPaged(latitude: Double, longitude: Double, userId: Long): Flow<PagingData<RestaurantEntity>> {
        val searchLocation = formatLocation(latitude, longitude)
        val pagingSourceFactory = {
            restaurantDao.getRestaurantsPagingSource(searchLocation, userId)
        }
        println("Coming in repo pager $searchLocation")
        return Pager(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                enablePlaceholders = false,
                prefetchDistance = 1
            ),
            remoteMediator = RestaurantRemoteMediator(
                api = api,
                roomDB = myDatabase,
                searchLocation = searchLocation
            ),
            pagingSourceFactory = pagingSourceFactory
        ).flow
    }

    private fun formatLocation(lat: Double, lon: Double): String {
        return String.format(Locale.getDefault(),"%.4f,%.4f", lat, lon)
    }

    /**
     * Blacklist a restaurant (thumbs down)
     */
    suspend fun blacklistRestaurant(
        userId: Long,
        restaurantFsqId: String
    ): UiState<Unit> = withContext(Dispatchers.IO) {
        try {
            val blacklisted = BlockedEntity(
                userId = userId,
                restaurantFsqId = restaurantFsqId
            )
            blockedRestaurantDao.insertBlacklistedRestaurant(blacklisted)
            UiState.Success(Unit)
        } catch (e: Exception) {
            UiState.Error(UiErrorState.UnknownError(Throwable(message = "Failed to blacklist")))
        }
    }

    /**
     * Clean old cached restaurants
     */
    suspend fun cleanOldCache() = withContext(Dispatchers.IO) {
        val threshold = System.currentTimeMillis() - CACHE_VALIDITY_MS
        restaurantDao.deleteOldRestaurants(threshold)
    }

    /**
     * Add review for a restaurant
     */
    suspend fun addReview(
        restaurantFsqId: String,
        userId: Long,
        rating: Float,
        comment: String
    ): UiState<Review> = withContext(Dispatchers.IO) {
        try {
            val user = userDao.getUserById(userId)
                ?: return@withContext UiState.Error(UiErrorState.ValidationError(Throwable(message = "User not found")))

            val reviewEntity = ReviewEntity(
                restaurantFsqId = restaurantFsqId,
                userId = userId,
                rating = rating,
                comment = comment
            )

            val reviewId = reviewDao.insertReview(reviewEntity)

            val review = Review(
                id = reviewId,
                restaurantFsqId = restaurantFsqId,
                userId = userId,
                userName = user.name,
                rating = rating,
                comment = comment,
                createdAt = reviewEntity.createdAt
            )

            UiState.Success(review)
        } catch (e: Exception) {
            UiState.Error(UiErrorState.UnknownError(Throwable("Failed to add review")))
        }
    }

    /**
     * Get reviews for a restaurant
     */
    fun getReviewsForRestaurant(fsqId: String): Flow<List<Review>> {
        return reviewDao.getReviewsForRestaurant(fsqId).map { entities ->
            entities.map { entity ->
                val user = userDao.getUserById(entity.userId)
                Review(
                    id = entity.id,
                    restaurantFsqId = entity.restaurantFsqId,
                    userId = entity.userId,
                    userName = user?.name ?: "Unknown",
                    rating = entity.rating,
                    comment = entity.comment,
                    createdAt = entity.createdAt
                )
            }
        }
    }

}

/**
 * Extension function to convert entity to domain model
 */
fun RestaurantEntity.toDomainModel(): Restaurant {
    return Restaurant(
        fsqId = fsqId,
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        categories = categories,
        distance = distance,
        photoUrl = photoUrl,
        priceLevel = null,
        rating = rating
    )
}