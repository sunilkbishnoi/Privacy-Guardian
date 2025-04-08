package com.example.privacyguardian.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.privacyguardian.R
import com.example.privacyguardian.databinding.FragmentRegisterBinding

/**
 * Register Fragment
 * Handles new user registration with email/password
 */
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AuthViewModel
    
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
        
        // Initialize ViewModel
        val repository = FirebaseAuthRepository()
        viewModel = ViewModelProvider(
            this,
            AuthViewModelFactory(repository)
        )[AuthViewModel::class.java]
        
        // Set up UI listeners
        setupListeners()
        
        // Observe authentication state
        observeAuthState()
    }
    
    private fun setupListeners() {
        // Register button click
        binding.buttonRegister.setOnClickListener {
            val email = binding.editTextEmail.text.toString().trim()
            val password = binding.editTextPassword.text.toString().trim()
            val confirmPassword = binding.editTextConfirmPassword.text.toString().trim()
            
            if (validateInput(email, password, confirmPassword)) {
                viewModel.registerWithEmailPassword(email, password)
            }
        }
        
        // Login link click
        binding.textViewLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }
    
    private fun observeAuthState() {
        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                AuthState.LOADING -> {
                    // Show loading indicator
                    binding.progressBar.visibility = View.VISIBLE
                    binding.buttonRegister.isEnabled = false
                }
                AuthState.AUTHENTICATED -> {
                    // Navigate to main activity
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Registration successful!",
                        Toast.LENGTH_SHORT
                    ).show()
                    navigateToMainActivity()
                }
                AuthState.UNAUTHENTICATED -> {
                    // Enable button
                    binding.progressBar.visibility = View.GONE
                    binding.buttonRegister.isEnabled = true
                }
                AuthState.ERROR -> {
                    // Show error message
                    binding.progressBar.visibility = View.GONE
                    binding.buttonRegister.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        "Registration failed. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> {
                    // Reset UI
                    binding.progressBar.visibility = View.GONE
                    binding.buttonRegister.isEnabled = true
                }
            }
        }
    }
    
    private fun validateInput(email: String, password: String, confirmPassword: String): Boolean {
        var isValid = true
        
        // Validate email
        if (email.isEmpty()) {
            binding.editTextEmail.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.editTextEmail.error = "Enter a valid email address"
            isValid = false
        } else {
            binding.editTextEmail.error = null
        }
        
        // Validate password
        if (password.isEmpty()) {
            binding.editTextPassword.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            binding.editTextPassword.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            binding.editTextPassword.error = null
        }
        
        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            binding.editTextConfirmPassword.error = "Confirm password is required"
            isValid = false
        } else if (confirmPassword != password) {
            binding.editTextConfirmPassword.error = "Passwords do not match"
            isValid = false
        } else {
            binding.editTextConfirmPassword.error = null
        }
        
        return isValid
    }
    
    private fun navigateToMainActivity() {
        // Navigate to main activity
        // This would typically be implemented with an Intent to start MainActivity
        // For this implementation, we'll assume navigation to the dashboard fragment
        findNavController().navigate(R.id.action_registerFragment_to_dashboardFragment)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
