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
import com.example.privacyguardian.databinding.FragmentForgotPasswordBinding

/**
 * Forgot Password Fragment
 * Handles password reset functionality
 */
class ForgotPasswordFragment : Fragment() {

    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AuthViewModel
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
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
        // Reset password button click
        binding.buttonResetPassword.setOnClickListener {
            val email = binding.editTextEmail.text.toString().trim()
            
            if (validateInput(email)) {
                viewModel.sendPasswordResetEmail(email)
            }
        }
        
        // Back to login click
        binding.textViewBackToLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }
    
    private fun observeAuthState() {
        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                AuthState.LOADING -> {
                    // Show loading indicator
                    binding.progressBar.visibility = View.VISIBLE
                    binding.buttonResetPassword.isEnabled = false
                }
                AuthState.PASSWORD_RESET_EMAIL_SENT -> {
                    // Show success message
                    binding.progressBar.visibility = View.GONE
                    binding.buttonResetPassword.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        "Password reset email sent. Check your inbox.",
                        Toast.LENGTH_LONG
                    ).show()
                    // Navigate back to login
                    findNavController().navigateUp()
                }
                AuthState.ERROR -> {
                    // Show error message
                    binding.progressBar.visibility = View.GONE
                    binding.buttonResetPassword.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        "Failed to send reset email. Please check the email address.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> {
                    // Reset UI
                    binding.progressBar.visibility = View.GONE
                    binding.buttonResetPassword.isEnabled = true
                }
            }
        }
    }
    
    private fun validateInput(email: String): Boolean {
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
        
        return isValid
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
