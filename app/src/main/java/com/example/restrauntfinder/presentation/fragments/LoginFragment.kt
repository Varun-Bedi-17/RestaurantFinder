package com.example.restrauntfinder.presentation.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.restrauntfinder.R
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.restrauntfinder.databinding.FragmentLoginBinding
import com.example.restrauntfinder.presentation.viewmodels.AuthViewModel
import com.example.restrauntfinder.utils.UiState
import com.example.restrauntfinder.utils.hide
import com.example.restrauntfinder.utils.hideKeyboard
import com.example.restrauntfinder.utils.show
import com.example.restrauntfinder.utils.showSnackbar

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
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
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            it.hideKeyboard()
            authViewModel.login(email, password)
        }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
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
                    binding.btnLogin.isEnabled = false
                }
                is UiState.Success -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    showSnackbar(binding.root, "Login successful!")
                    navigateToRestaurants()
                }
                is UiState.Error -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    showSnackbar(binding.root, resource.errorState.throwable?.message ?: "Login failed")
                }
                else -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                }
            }
        }
    }

    /**
     * Navigate to restaurants list
     */
    private fun navigateToRestaurants() {
        authViewModel.resetAuthState()
        findNavController().navigate(R.id.action_loginFragment_to_restaurantListFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
