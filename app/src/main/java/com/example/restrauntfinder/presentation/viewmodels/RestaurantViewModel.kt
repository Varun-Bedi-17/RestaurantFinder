package com.example.restrauntfinder.presentation.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.restrauntfinder.data.local.entities.RestaurantEntity
import com.example.restrauntfinder.data.repositories.RestaurantRepository
import com.example.restrauntfinder.domain.models.Review
import com.example.restrauntfinder.utils.UiErrorState
import com.example.restrauntfinder.utils.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * ViewModel for restaurant operations
 * Manages restaurant list, reviews, and blacklisting
 */
class RestaurantViewModel(
    private val repository: RestaurantRepository
) : ViewModel() {

    private val _reviewAddState = MutableLiveData<UiState<Review>?>()
    val reviewAddState: LiveData<UiState<Review>?> = _reviewAddState

    private val _blacklistState = MutableLiveData<UiState<Unit>?>()
    val blacklistState: LiveData<UiState<Unit>?> = _blacklistState

    init {
        cleanOldCache()
    }


    /**
     * Load restaurants for a location with pagination
     */
    fun loadRestaurants(latitude: Double, longitude: Double, userId: Long): Flow<PagingData<RestaurantEntity>> {
        println("Coming in load restraunt viewmodel")
        return repository.getRestaurantsPaged(latitude, longitude, userId)
                .cachedIn(viewModelScope)
    }

    /**
     * Blacklist a restaurant (thumbs down)
     */
    fun blacklistRestaurant(userId: Long, restaurantFsqId: String) {
        viewModelScope.launch {
            _blacklistState.value = UiState.Loading
            val result = repository.blacklistRestaurant(userId, restaurantFsqId)
            _blacklistState.value = result
        }
    }

    /**
     * Reset blacklist state
     */
    fun resetBlacklistState() {
        _blacklistState.value = null
    }

    /**
     * Clean old cached data
     */
    private fun cleanOldCache() {
        println("Cleaning old cache")
        viewModelScope.launch {
            repository.cleanOldCache()
        }
    }

    /**
     * Get reviews for a specific restaurant
     */
    fun getReviewsForRestaurant(fsqId: String): LiveData<List<Review>> {
        return repository.getReviewsForRestaurant(fsqId).asLiveData()
    }

    /**
     * Add a review for a restaurant
     */
    fun addReview(
        restaurantFsqId: String,
        userId: Long,
        rating: Float,
        comment: String
    ) {
        if (comment.isBlank()) {
            _reviewAddState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message = "Review comment cannot be empty")))
            return
        }

        if (rating <= 0) {
            _reviewAddState.value = UiState.Error(UiErrorState.ValidationError(Throwable(message ="Please provide a rating")))
            return
        }

        viewModelScope.launch {
            _reviewAddState.value = UiState.Loading
            val result = repository.addReview(restaurantFsqId, userId, rating, comment)
            _reviewAddState.value = result
        }
    }


    /**
     * Reset review add state
     */
    fun resetReviewState() {
        _reviewAddState.value = null
    }


}