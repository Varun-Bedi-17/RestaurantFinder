package com.example.restrauntfinder.presentation.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.restrauntfinder.R
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.restrauntfinder.databinding.FragmentRegisterBinding
import com.example.restrauntfinder.presentation.viewmodels.AuthViewModel
import com.example.restrauntfinder.utils.UiState
import com.example.restrauntfinder.utils.hide
import com.example.restrauntfinder.utils.hideKeyboard
import com.example.restrauntfinder.utils.show
import com.example.restrauntfinder.utils.showSnackbar

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
        observeAuthState()
    }

    /**
     * Setup button click listeners
     */
    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            if (password != confirmPassword) {
                showSnackbar(binding.root, "Passwords do not match")
                return@setOnClickListener
            }

            it.hideKeyboard()
            authViewModel.register(email, password, name)
        }

        binding.tvLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /**
     * Observe authentication state
     */
    private fun observeAuthState() {
        authViewModel.authState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is UiState.Loading -> {
                    binding.progressBar.show()
                    binding.btnRegister.isEnabled = false
                }
                is UiState.Success -> {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
                    showSnackbar(binding.root, "Registration successful!")
                    navigateToRestaurants()
                }
                is UiState.Error -> {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
                    showSnackbar(binding.root, resource.errorState.throwable?.message ?: "Registration failed")
                }
                else -> {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
                }
            }
        }
    }

    /**
     * Navigate to restaurants list
     */
    private fun navigateToRestaurants() {
        authViewModel.resetAuthState()
        findNavController().navigate(R.id.action_registerFragment_to_restaurantListFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

