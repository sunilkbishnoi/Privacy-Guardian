package com.example.privacyguardian.permission_management.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.privacyguardian.R
import com.example.privacyguardian.databinding.FragmentPermissionAuditBinding
import com.example.privacyguardian.permission_management.PermissionManager
import com.example.privacyguardian.permission_management.PermissionRecommendation
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Fragment for permission audit and recommendations
 */
class PermissionAuditFragment : Fragment() {

    private var _binding: FragmentPermissionAuditBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: PermissionAuditViewModel
    private lateinit var recommendationsAdapter: RecommendationAdapter
    private lateinit var permissionManager: PermissionManager
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPermissionAuditBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel and PermissionManager
        val repository = ResourceTrackingRepository(requireContext())
        permissionManager = PermissionManager(requireContext(), repository)
        viewModel = ViewModelProvider(
            this,
            PermissionAuditViewModelFactory(repository, permissionManager)
        )[PermissionAuditViewModel::class.java]
        
        // Set up adapter
        setupAdapter()
        
        // Set up UI
        setupUI()
        
        // Observe data
        observeData()
        
        // Generate recommendations
        generateRecommendations()
    }
    
    private fun setupAdapter() {
        recommendationsAdapter = RecommendationAdapter(
            onItemClick = { recommendation ->
                showRecommendationDetails(recommendation)
            },
            onActionClick = { recommendation ->
                openAppSettings(recommendation)
            }
        )
        
        binding.recyclerViewRecommendations.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recommendationsAdapter
        }
    }
    
    private fun setupUI() {
        // Set up refresh layout
        binding.swipeRefreshLayout.setOnRefreshListener {
            generateRecommendations()
        }
        
        // Set up schedule audit button
        binding.buttonScheduleAudit.setOnClickListener {
            showScheduleAuditDialog()
        }
    }
    
    private fun observeData() {
        // Observe recommendations
        viewModel.recommendations.observe(viewLifecycleOwner) { recommendations ->
            recommendationsAdapter.submitList(recommendations)
            binding.textViewNoRecommendations.visibility = 
                if (recommendations.isEmpty()) View.VISIBLE else View.GONE
            binding.swipeRefreshLayout.isRefreshing = false
            
            // Update count
            binding.textViewRecommendationCount.text = "${recommendations.size} recommendations"
        }
        
        // Observe next audit date
        viewModel.nextAuditDate.observe(viewLifecycleOwner) { date ->
            binding.textViewNextAudit.text = if (date != null) {
                "Next audit: ${android.text.format.DateFormat.getDateFormat(requireContext()).format(date)}"
            } else {
                "No scheduled audit"
            }
        }
    }
    
    private fun generateRecommendations() {
        binding.swipeRefreshLayout.isRefreshing = true
        viewModel.generateRecommendations()
    }
    
    private fun showRecommendationDetails(recommendation: PermissionRecommendation) {
        // Build resource types string
        val resourceTypes = recommendation.resourceTypes.joinToString(", ") { 
            when (it) {
                ResourceType.CAMERA -> "Camera"
                ResourceType.MICROPHONE -> "Microphone"
                ResourceType.LOCATION -> "Location"
                ResourceType.STORAGE -> "Storage"
            }
        }
        
        // Show recommendation details in a dialog
        val message = """
            App: ${recommendation.app.appName}
            Package: ${recommendation.app.packageName}
            
            Recommendation Type: ${getRecommendationTypeText(recommendation.recommendationType)}
            
            Permissions: $resourceTypes
            
            Reason: ${recommendation.reason}
            
            Tap "Open Settings" to review and manage this app's permissions.
        """.trimIndent()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Permission Recommendation")
            .setMessage(message)
            .setPositiveButton("Open Settings") { _, _ ->
                openAppSettings(recommendation)
            }
            .setNegativeButton("Close", null)
            .show()
    }
    
    private fun openAppSettings(recommendation: PermissionRecommendation) {
        try {
            val intent = permissionManager.getAppSettingsIntent(recommendation.app.packageName)
            startActivity(intent)
        } catch (e: Exception) {
            Snackbar.make(
                binding.root,
                "Unable to open settings for this app",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }
    
    private fun showScheduleAuditDialog() {
        val options = arrayOf("Weekly", "Monthly", "Quarterly")
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Schedule Permission Audit")
            .setItems(options) { _, which ->
                val days = when (which) {
                    0 -> 7    // Weekly
                    1 -> 30   // Monthly
                    2 -> 90   // Quarterly
                    else -> 30
                }
                
                scheduleAudit(days)
            }
            .show()
    }
    
    private fun scheduleAudit(days: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                withContext(Dispatchers.IO) {
                    permissionManager.schedulePermissionAudit(days)
                }
                
                Snackbar.make(
                    binding.root,
                    "Permission audit scheduled",
                    Snackbar.LENGTH_SHORT
                ).show()
                
                // Refresh next audit date
                viewModel.refreshNextAuditDate()
                
            } catch (e: Exception) {
                Snackbar.make(
                    binding.root,
                    "Failed to schedule audit: ${e.message}",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun getRecommendationTypeText(type: RecommendationType): String {
        return when (type) {
            RecommendationType.UNUSED_APP -> "Unused App"
            RecommendationType.HIGH_RISK_APP -> "High Risk App"
            RecommendationType.EXCESSIVE_PERMISSIONS -> "Excessive Permissions"
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
