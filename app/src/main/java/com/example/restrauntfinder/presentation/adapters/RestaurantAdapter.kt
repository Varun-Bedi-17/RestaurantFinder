package com.example.restrauntfinder.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.example.restrauntfinder.R
import com.example.restrauntfinder.data.local.entities.RestaurantEntity
import com.example.restrauntfinder.data.repositories.toDomainModel
import com.example.restrauntfinder.databinding.ItemRestaurantBinding
import com.example.restrauntfinder.domain.models.Restaurant
import com.example.restrauntfinder.utils.toDistanceString
import com.example.restrauntfinder.utils.toPriceString
import java.util.Locale

/**
 * Paging adapter for restaurant list
 * Handles item clicks and blacklist actions
 */
class RestaurantAdapter(
    private val onItemClick: (Restaurant) -> Unit,
    private val onBlacklistClick: (Restaurant) -> Unit
) : PagingDataAdapter<RestaurantEntity, RestaurantAdapter.RestaurantViewHolder>(RestaurantComparator) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RestaurantViewHolder {
        val binding = ItemRestaurantBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RestaurantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RestaurantViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    inner class RestaurantViewHolder(
        private val binding: ItemRestaurantBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(restaurantEntity: RestaurantEntity) {
            binding.apply {
                val restaurant = restaurantEntity.toDomainModel()
                // Basic info
                tvName.text = restaurant.name
                tvAddress.text = restaurant.address ?: "Address not available"

                // Categories
                tvCategories.text = restaurant.categories.joinToString(", ")

                // Distance
                restaurant.distance?.let {
                    tvDistance.text = it.toDistanceString()
                }

                // Price level
                tvPrice.text = restaurant.priceLevel.toPriceString()

                // Rating
                restaurant.rating?.let {
                    tvRating.text = String.format(Locale.getDefault(),"%.1f", it)
                    ratingBar.rating = it.toFloat()
                } ?: run {
                    tvRating.text = "N/A"
                    ratingBar.rating = 0f
                }

                // Load image with Coil
                ivRestaurant.load(restaurant.photoUrl) {
                    crossfade(true)
                    placeholder(R.drawable.ic_restaurant_placeholder)
                    error(R.drawable.ic_restaurant_placeholder)
                    transformations(RoundedCornersTransformation(16f))
                }

                // Click listeners
                root.setOnClickListener { onItemClick(restaurant) }
                btnBlacklist.setOnClickListener { onBlacklistClick(restaurant) }
            }
        }
    }


    /**
     * DiffUtil for efficient list updates
     */
    object RestaurantComparator : DiffUtil.ItemCallback<RestaurantEntity>() {
        override fun areItemsTheSame(oldItem: RestaurantEntity, newItem: RestaurantEntity): Boolean {
            return oldItem.fsqId == newItem.fsqId
        }

        override fun areContentsTheSame(oldItem: RestaurantEntity, newItem: RestaurantEntity): Boolean {
            return oldItem == newItem
        }
    }
}
