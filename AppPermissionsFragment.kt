package com.example.privacyguardian.dashboard.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.privacyguardian.R
import com.example.privacyguardian.dashboard.ui.adapters.AppInfoAdapter
import com.example.privacyguardian.dashboard.viewmodel.AppPermissionsViewModel
import com.example.privacyguardian.databinding.FragmentAppPermissionsBinding
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.models.RiskLevel
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/**
 * App Permissions Fragment
 * Displays and manages app permissions
 */
class AppPermissionsFragment : Fragment() {

    private var _binding: FragmentAppPermissionsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AppPermissionsViewModel
    private lateinit var appInfoAdapter: AppInfoAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAppPermissionsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        val repository = ResourceTrackingRepository(requireContext())
        viewModel = ViewModelProvider(
            this,
            AppPermissionsViewModelFactory(repository)
        )[AppPermissionsViewModel::class.java]
        
        // Set up adapter
        setupAdapter()
        
        // Set up UI
        setupUI()
        
        // Observe data
        observeData()
    }
    
    private fun setupAdapter() {
        appInfoAdapter = AppInfoAdapter { appInfo ->
            showAppDetails(appInfo)
        }
        
        binding.recyclerViewApps.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = appInfoAdapter
        }
    }
    
    private fun setupUI() {
        // Set up refresh layout
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshData()
        }
        
        // Set up search
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.setSearchQuery(it) }
                return true
            }
            
            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let { viewModel.setSearchQuery(it) }
                return true
            }
        })
        
        // Set up risk level filter
        setupRiskLevelFilter()
        
        // Set up resource type filter
        setupResourceTypeFilter()
        
        // Set up clear filters button
        binding.buttonClearFilters.setOnClickListener {
            viewModel.clearFilters()
            binding.searchView.setQuery("", false)
            binding.spinnerRiskLevel.setSelection(0)
            binding.spinnerResourceType.setSelection(0)
        }
    }
    
    private fun setupRiskLevelFilter() {
        val riskLevels = listOf("All Risk Levels") + RiskLevel.values().map { 
            when (it) {
                RiskLevel.LOW -> "Low Risk"
                RiskLevel.MEDIUM -> "Medium Risk"
                RiskLevel.HIGH -> "High Risk"
                RiskLevel.UNKNOWN -> "Unknown Risk"
            }
        }
        
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            riskLevels
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        
        binding.spinnerRiskLevel.adapter = adapter
        binding.spinnerRiskLevel.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position == 0) {
                    viewModel.setRiskLevelFilter(null)
                } else {
                    val riskLevel = RiskLevel.values()[position - 1]
                    viewModel.setRiskLevelFilter(riskLevel)
                }
            }
            
            override fun onNothingSelected(parent: AdapterView<*>?) {
                viewModel.setRiskLevelFilter(null)
            }
        }
    }
    
    private fun setupResourceTypeFilter() {
        val resourceTypes = listOf("All Resources") + ResourceType.values().map { 
            when (it) {
                ResourceType.CAMERA -> "Camera"
                ResourceType.MICROPHONE -> "Microphone"
                ResourceType.LOCATION -> "Location"
                ResourceType.STORAGE -> "Storage"
            }
        }
        
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            resourceTypes
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        
        binding.spinnerResourceType.adapter = adapter
        binding.spinnerResourceType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position == 0) {
                    viewModel.setResourceTypeFilter(null)
                } else {
                    val resourceType = ResourceType.values()[position - 1]
                    viewModel.setResourceTypeFilter(resourceType)
                }
            }
            
            override fun onNothingSelected(parent: AdapterView<*>?) {
                viewModel.setResourceTypeFilter(null)
            }
        }
    }
    
    private fun observeData() {
        // Observe filtered apps
        viewModel.filteredApps.observe(viewLifecycleOwner) { apps ->
            appInfoAdapter.submitList(apps)
            binding.textViewNoApps.visibility = if (apps.isEmpty()) View.VISIBLE else View.GONE
            binding.swipeRefreshLayout.isRefreshing = false
            
            // Update count
            binding.textViewAppCount.text = "${apps.size} apps"
        }
        
        // Observe permission counts
        viewModel.permissionCounts.observe(viewLifecycleOwner) { counts ->
            updatePermissionCounters(counts)
        }
        
        // Observe filter changes
        viewModel.currentRiskLevelFilter.observe(viewLifecycleOwner) { riskLevel ->
            updateFilterIndicators()
        }
        
        viewModel.currentResourceTypeFilter.observe(viewLifecycleOwner) { resourceType ->
            updateFilterIndicators()
        }
        
        viewModel.searchQuery.observe(viewLifecycleOwner) { query ->
            updateFilterIndicators()
        }
    }
    
    private fun updatePermissionCounters(counts: Map<ResourceType, Int>) {
        binding.textViewCameraCount.text = counts[ResourceType.CAMERA].toString()
        binding.textViewMicrophoneCount.text = counts[ResourceType.MICROPHONE].toString()
        binding.textViewLocationCount.text = counts[ResourceType.LOCATION].toString()
        binding.textViewStorageCount.text = counts[ResourceType.STORAGE].toString()
    }
    
    private fun updateFilterIndicators() {
        val hasFilters = viewModel.currentRiskLevelFilter.value != null ||
                         viewModel.currentResourceTypeFilter.value != null ||
                         !viewModel.searchQuery.value.isNullOrEmpty()
                         
        binding.buttonClearFilters.visibility = if (hasFilters) View.VISIBLE else View.GONE
    }
    
    private fun showAppDetails(appInfo: AppInfo) {
        // Show app details in a dialog
        val message = """
            App: ${appInfo.appName}
            Package: ${appInfo.packageName}
            Risk Level: ${getRiskLevelText(appInfo.riskLevel)}
            
            Permissions:
            Camera: ${if (appInfo.hasCameraPermission) "Granted" else "Not granted"}
            Microphone: ${if (appInfo.hasMicrophonePermission) "Granted" else "Not granted"}
            Location: ${if (appInfo.hasLocationPermission) "Granted" else "Not granted"}
            Storage: ${if (appInfo.hasStoragePermission) "Granted" else "Not granted"}
            
            Installed: ${appInfo.installDate}
            Last Updated: ${appInfo.lastUpdated}
            Last Used: ${appInfo.lastUsed ?: "Unknown"}
        """.trimIndent()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("App Details")
            .setMessage(message)
            .setPositiveButton("Close", null)
            .setNeutralButton("View Access Logs") { _, _ ->
                navigateToAppLogs(appInfo)
            }
            .show()
    }
    
    private fun navigateToAppLogs(appInfo: AppInfo) {
        // Navigate to logs screen filtered by this app
        // In a real implementation, we would use Navigation component
        Snackbar.make(binding.root, "Viewing logs for ${appInfo.appName}", Snackbar.LENGTH_SHORT).show()
    }
    
    private fun getRiskLevelText(riskLevel: RiskLevel): String {
        return when (riskLevel) {
            RiskLevel.LOW -> "Low Risk"
            RiskLevel.MEDIUM -> "Medium Risk"
            RiskLevel.HIGH -> "High Risk"
            RiskLevel.UNKNOWN -> "Unknown Risk"
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
