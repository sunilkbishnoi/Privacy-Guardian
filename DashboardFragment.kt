package com.example.privacyguardian.dashboard.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.privacyguardian.R
import com.example.privacyguardian.dashboard.ui.adapters.AccessEventAdapter
import com.example.privacyguardian.dashboard.ui.adapters.AppInfoAdapter
import com.example.privacyguardian.dashboard.viewmodel.DashboardViewModel
import com.example.privacyguardian.databinding.FragmentDashboardBinding
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository

/**
 * Main dashboard fragment
 * Displays privacy score, recent activity, and high-risk apps
 */
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: DashboardViewModel
    private lateinit var recentEventsAdapter: AccessEventAdapter
    private lateinit var highRiskAppsAdapter: AppInfoAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        val repository = ResourceTrackingRepository(requireContext())
        viewModel = ViewModelProvider(
            this,
            DashboardViewModelFactory(repository)
        )[DashboardViewModel::class.java]
        
        // Set up adapters
        setupAdapters()
        
        // Set up UI
        setupUI()
        
        // Observe data
        observeData()
        
        // Start monitoring if not already running
        viewModel.monitoringState.observe(viewLifecycleOwner) { isMonitoring ->
            if (!isMonitoring) {
                viewModel.startMonitoring()
            }
        }
    }
    
    private fun setupAdapters() {
        // Recent events adapter
        recentEventsAdapter = AccessEventAdapter { accessEvent ->
            navigateToEventDetails(accessEvent)
        }
        
        binding.recyclerViewRecentEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recentEventsAdapter
        }
        
        // High-risk apps adapter
        highRiskAppsAdapter = AppInfoAdapter { appInfo ->
            navigateToAppDetails(appInfo)
        }
        
        binding.recyclerViewHighRiskApps.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = highRiskAppsAdapter
        }
    }
    
    private fun setupUI() {
        // Set up refresh layout
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshData()
        }
        
        // Set up view all buttons
        binding.buttonViewAllEvents.setOnClickListener {
            navigateToLogsScreen()
        }
        
        binding.buttonViewAllApps.setOnClickListener {
            navigateToAppPermissionsScreen()
        }
    }
    
    private fun observeData() {
        // Observe privacy score
        viewModel.privacyScore.observe(viewLifecycleOwner) { score ->
            binding.privacyScoreView.score = score
        }
        
        // Observe recent events
        viewModel.recentEvents.observe(viewLifecycleOwner) { events ->
            recentEventsAdapter.submitList(events)
            binding.textViewNoRecentEvents.visibility = if (events.isEmpty()) View.VISIBLE else View.GONE
            binding.swipeRefreshLayout.isRefreshing = false
        }
        
        // Observe high-risk apps
        viewModel.highRiskApps.observe(viewLifecycleOwner) { apps ->
            highRiskAppsAdapter.submitList(apps)
            binding.textViewNoHighRiskApps.visibility = if (apps.isEmpty()) View.VISIBLE else View.GONE
        }
        
        // Observe resource access counts
        viewModel.resourceAccessCounts.observe(viewLifecycleOwner) { counts ->
            updateResourceCounters(counts)
        }
    }
    
    private fun updateResourceCounters(counts: Map<ResourceType, Int>) {
        binding.textViewCameraCount.text = counts[ResourceType.CAMERA].toString()
        binding.textViewMicrophoneCount.text = counts[ResourceType.MICROPHONE].toString()
        binding.textViewLocationCount.text = counts[ResourceType.LOCATION].toString()
        binding.textViewStorageCount.text = counts[ResourceType.STORAGE].toString()
    }
    
    private fun navigateToEventDetails(accessEvent: AccessEvent) {
        // Navigate to event details screen
        // In a real implementation, we would use Navigation component
    }
    
    private fun navigateToAppDetails(appInfo: AppInfo) {
        // Navigate to app details screen
        // In a real implementation, we would use Navigation component
    }
    
    private fun navigateToLogsScreen() {
        // Navigate to logs screen
        // In a real implementation, we would use Navigation component
    }
    
    private fun navigateToAppPermissionsScreen() {
        // Navigate to app permissions screen
        // In a real implementation, we would use Navigation component
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
