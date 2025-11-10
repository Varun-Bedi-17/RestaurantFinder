package com.example.restrauntfinder.presentation.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.restrauntfinder.R
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restrauntfinder.databinding.FragmentRestaurantListBinding
import com.example.restrauntfinder.presentation.adapters.RestaurantAdapter
import com.example.restrauntfinder.presentation.adapters.RestaurantLoadStateAdapter
import com.example.restrauntfinder.presentation.viewmodels.AuthViewModel
import com.example.restrauntfinder.presentation.viewmodels.RestaurantViewModel
import com.example.restrauntfinder.utils.UiState
import com.example.restrauntfinder.utils.showSnackbar
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


class RestaurantListFragment : Fragment() {

    private var _binding: FragmentRestaurantListBinding? = null
    private val binding get() = _binding!!

    private val restaurantViewModel: RestaurantViewModel by viewModel()
    private val authViewModel: AuthViewModel by viewModel()

    private lateinit var restaurantAdapter: RestaurantAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Default location (Delhi coordinates)
    private var currentLatitude = 28.6139
    private var currentLongitude = 77.2090



    /**
     * Location permission launcher
     */
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            loadCurrentLocation()
        } else {
            showSnackbar(binding.root, "Location permission denied. Using default location.")
            loadRestaurants()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRestaurantListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        checkLocationPermission()
        observeBlacklistState()
    }

    /**
     * Setup toolbar with MenuProvider (Modern way)
     */
    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_refresh_location -> {
                    checkLocationPermission()
                    true
                }
                R.id.action_logout -> {
                    authViewModel.logout()
                    findNavController().navigate(
                        R.id.action_restaurantListFragment_to_onboardingFragment
                    )
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Setup RecyclerView with paging adapter
     */
    private fun setupRecyclerView() {
        val userId = authViewModel.currentUser.value?.id ?: return

        restaurantAdapter = RestaurantAdapter(
            onItemClick = { restaurant ->
                val action = RestaurantListFragmentDirections
                    .actionRestaurantListFragmentToRestaurantDetailFragment(restaurant)
                findNavController().navigate(action)
            },
            onBlacklistClick = { restaurant ->
                restaurantViewModel.blacklistRestaurant(userId, restaurant.fsqId)
            }
        )

        binding.rvRestaurants.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = restaurantAdapter.withLoadStateFooter(
                footer = RestaurantLoadStateAdapter { restaurantAdapter.retry() }
            )
            itemAnimator = null
            setHasFixedSize(true)
        }

        // Show progress bar on initial load
        restaurantAdapter.addLoadStateListener { loadState ->
            val isListEmpty = restaurantAdapter.itemCount == 0
            val isLoading = loadState.source.refresh is LoadState.Loading

            // Show progress bar only on very first load
            binding.progressBar.isVisible = isLoading && isListEmpty

            // Show RecyclerView only when data loaded
            binding.rvRestaurants.isVisible = !isLoading || !isListEmpty

            // Optional: hide footer loader when initial load
            if (isListEmpty && isLoading) {
                binding.rvRestaurants.adapter = restaurantAdapter // without footer
            } else {
                binding.rvRestaurants.adapter = restaurantAdapter.withLoadStateFooter(
                    footer = RestaurantLoadStateAdapter { restaurantAdapter.retry() }
                )
            }
        }

    }


    /**
     * Check and request location permission
     */
    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                loadCurrentLocation()
            }
            else -> {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    /**
     * Load current device location
     */
    private fun loadCurrentLocation() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    currentLatitude = location.latitude
                    currentLongitude = location.longitude
                }
                loadRestaurants()
            }.addOnFailureListener {
                loadRestaurants()
            }
        } catch (e: SecurityException) {
            loadRestaurants()
        }
    }

    /**
     * Load restaurants with current location
     */
    private fun loadRestaurants() {
        val userId = authViewModel.currentUser.value?.id ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            restaurantViewModel.loadRestaurants(currentLatitude, currentLongitude, userId)
                .collectLatest { pagingData ->
                    restaurantAdapter.submitData(pagingData)
                }
        }
    }

    /**
     * Observe blacklist state
     */
    private fun observeBlacklistState() {
        restaurantViewModel.blacklistState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is UiState.Success -> {
                    showSnackbar(binding.root, "Restaurant blacklisted")
                    restaurantAdapter.refresh()
                    restaurantViewModel.resetBlacklistState()
                }
                is UiState.Error -> {
                    showSnackbar(binding.root, resource.errorState.throwable?.message ?: "Failed to blacklist")
                    restaurantViewModel.resetBlacklistState()
                }
                else -> {}
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

