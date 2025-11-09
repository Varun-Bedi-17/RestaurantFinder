package com.example.restrauntfinder.presentation.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.example.restrauntfinder.R
import com.example.restrauntfinder.databinding.DialogAddReviewBinding
import com.example.restrauntfinder.databinding.FragmentRestaurantDetailBinding
import com.example.restrauntfinder.presentation.adapters.ReviewAdapter
import com.example.restrauntfinder.presentation.viewmodels.AuthViewModel
import com.example.restrauntfinder.presentation.viewmodels.RestaurantViewModel
import com.example.restrauntfinder.utils.UiState
import com.example.restrauntfinder.utils.hide
import com.example.restrauntfinder.utils.show
import com.example.restrauntfinder.utils.showSnackbar
import com.example.restrauntfinder.utils.toDistanceString
import com.example.restrauntfinder.utils.toPriceString
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.Locale

class RestaurantDetailFragment : Fragment() {

    private var _binding: FragmentRestaurantDetailBinding? = null
    private val binding get() = _binding!!

    private val restaurantViewModel: RestaurantViewModel by viewModel()
    private val authViewModel: AuthViewModel by viewModel()

    private val args: RestaurantDetailFragmentArgs by navArgs()
    private lateinit var reviewAdapter: ReviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRestaurantDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRestaurantDetails()
        setupReviewsRecyclerView()
        setupClickListeners()
        observeReviews()
        observeReviewAddState()
    }

    /**
     * Setup restaurant information display
     */
    private fun setupRestaurantDetails() {
        val restaurant = args.restaurant

        binding.apply {

            // Basic info
            tvName.text = restaurant.name
            tvAddress.text = restaurant.address ?: "Address not available"
            tvCategories.text = restaurant.categories.joinToString(", ")

            // Distance
            restaurant.distance?.let {
                tvDistance.text = getString(R.string.distance, it.toDistanceString())
            } ?: run {
                tvDistance.hide()
            }

            // Price
            tvPrice.text = getString(R.string.price, restaurant.priceLevel.toPriceString())

            // Rating
            restaurant.rating?.let {
                tvRating.text = String.format(Locale.getDefault(), "%.1f", it)
                ratingBar.rating = it.toFloat()
            } ?: run {
                tvRating.text = "N/A"
                ratingBar.rating = 0f
            }
        }
    }

    /**
     * Setup reviews RecyclerView
     */
    private fun setupReviewsRecyclerView() {
        reviewAdapter = ReviewAdapter()

        binding.rvReviews.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = reviewAdapter
            setHasFixedSize(false)
            isNestedScrollingEnabled = false

        }
    }

    /**
     * Setup button click listeners
     */
    private fun setupClickListeners() {
        binding.fabAddReview.setOnClickListener {
            showAddReviewDialog()
        }
    }

    /**
     * Observe reviews from database
     */
    private fun observeReviews() {
        restaurantViewModel.getReviewsForRestaurant(args.restaurant.fsqId)
            .observe(viewLifecycleOwner) { reviews ->
                if (reviews.isEmpty()) {
                    binding.tvNoReviews.show()
                    binding.rvReviews.hide()
                } else {
                    binding.tvNoReviews.hide()
                    binding.rvReviews.visibility = View.VISIBLE
                    reviewAdapter.submitList(reviews)
                }
            }
    }

    /**
     * Observe review add state
     */
    private fun observeReviewAddState() {
        restaurantViewModel.reviewAddState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is UiState.Success -> {
                    showSnackbar(binding.root, "Review added successfully!")
                    restaurantViewModel.resetReviewState()
                }
                is UiState.Error -> {
                    showSnackbar(binding.root, resource.errorState.throwable?.message ?: "Failed to add review")
                    restaurantViewModel.resetReviewState()
                }
                else -> {}
            }
        }
    }

    /**
     * Show dialog to add review
     */
    private fun showAddReviewDialog() {
        val userId = authViewModel.currentUser.value?.id ?: return

        val dialogBinding = DialogAddReviewBinding.inflate(layoutInflater)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.add_review))
            .setView(dialogBinding.root)
            .setPositiveButton(getString(R.string.submit)) { _, _ ->
                val rating = dialogBinding.ratingBar.rating
                val comment = dialogBinding.etComment.text.toString().trim()

                restaurantViewModel.addReview(
                    restaurantFsqId = args.restaurant.fsqId,
                    userId = userId,
                    rating = rating,
                    comment = comment
                )
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}