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
import com.example.privacyguardian.databinding.FragmentLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider

/**
 * Login Fragment
 * Handles user login with email/password and Google Sign-In
 */
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AuthViewModel
    private lateinit var googleSignInClient: GoogleSignInClient
    
    companion object {
        private const val RC_SIGN_IN = 9001
    }
    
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
        
        // Initialize ViewModel
        val repository = FirebaseAuthRepository()
        viewModel = ViewModelProvider(
            this,
            AuthViewModelFactory(repository)
        )[AuthViewModel::class.java]
        
        // Configure Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
        
        // Set up UI listeners
        setupListeners()
        
        // Observe authentication state
        observeAuthState()
    }
    
    private fun setupListeners() {
        // Login button click
        binding.buttonLogin.setOnClickListener {
            val email = binding.editTextEmail.text.toString().trim()
            val password = binding.editTextPassword.text.toString().trim()
            
            if (validateInput(email, password)) {
                viewModel.signInWithEmailPassword(email, password)
            }
        }
        
        // Google Sign-In button click
        binding.buttonGoogleSignIn.setOnClickListener {
            signInWithGoogle()
        }
        
        // Forgot password click
        binding.textViewForgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_forgotPasswordFragment)
        }
        
        // Sign up click
        binding.textViewSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }
    
    private fun observeAuthState() {
        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                AuthState.LOADING -> {
                    // Show loading indicator
                    binding.progressBar.visibility = View.VISIBLE
                    binding.buttonLogin.isEnabled = false
                    binding.buttonGoogleSignIn.isEnabled = false
                }
                AuthState.AUTHENTICATED -> {
                    // Navigate to main activity
                    binding.progressBar.visibility = View.GONE
                    navigateToMainActivity()
                }
                AuthState.UNAUTHENTICATED -> {
                    // Enable buttons
                    binding.progressBar.visibility = View.GONE
                    binding.buttonLogin.isEnabled = true
                    binding.buttonGoogleSignIn.isEnabled = true
                }
                AuthState.ERROR -> {
                    // Show error message
                    binding.progressBar.visibility = View.GONE
                    binding.buttonLogin.isEnabled = true
                    binding.buttonGoogleSignIn.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        "Authentication failed. Please check your credentials.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> {
                    // Reset UI
                    binding.progressBar.visibility = View.GONE
                    binding.buttonLogin.isEnabled = true
                    binding.buttonGoogleSignIn.isEnabled = true
                }
            }
        }
    }
    
    private fun validateInput(email: String, password: String): Boolean {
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
        
        return isValid
    }
    
    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                // Google Sign In was successful, authenticate with Firebase
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                viewModel.signInWithGoogle(credential)
            } catch (e: ApiException) {
                // Google Sign In failed
                Toast.makeText(
                    requireContext(),
                    "Google sign in failed: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun navigateToMainActivity() {
        // Navigate to main activity
        // This would typically be implemented with an Intent to start MainActivity
        // For this implementation, we'll assume navigation to the dashboard fragment
        findNavController().navigate(R.id.action_loginFragment_to_dashboardFragment)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
