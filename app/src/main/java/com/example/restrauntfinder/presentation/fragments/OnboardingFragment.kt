package com.example.restrauntfinder.presentation.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.restrauntfinder.R
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.restrauntfinder.databinding.FragmentOnboardingBinding
import com.example.restrauntfinder.presentation.viewmodels.AuthViewModel

class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModel()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Check if user is already logged in
        if (authViewModel.isLoggedIn()) {
            navigateToRestaurants()
            return
        }

        setupClickListeners()
        setupAnimations()
    }

    /**
     * Setup button click listeners
     */
    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            findNavController().navigate(R.id.action_onboardingFragment_to_loginFragment)
        }

        binding.btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_onboardingFragment_to_registerFragment)
        }
    }

    /**
     * Setup entrance animations
     */
    private fun setupAnimations() {
        binding.apply {
            // Fade in animation for logo
            ivLogo.alpha = 0f
            ivLogo.animate()
                .alpha(1f)
                .setDuration(1000)
                .start()

            // Slide up animation for title
            tvTitle.translationY = 100f
            tvTitle.alpha = 0f
            tvTitle.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(200)
                .start()

            // Slide up animation for subtitle
            tvSubtitle.translationY = 100f
            tvSubtitle.alpha = 0f
            tvSubtitle.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(400)
                .start()

            // Fade in buttons
            btnLogin.alpha = 0f
            btnLogin.animate()
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(600)
                .start()

            btnRegister.alpha = 0f
            btnRegister.animate()
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(800)
                .start()
        }
    }

    /**
     * Navigate to restaurants list
     */
    private fun navigateToRestaurants() {
        findNavController().navigate(R.id.action_onboardingFragment_to_restaurantListFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
