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
import com.example.privacyguardian.dashboard.ui.adapters.AccessEventAdapter
import com.example.privacyguardian.dashboard.utils.ExportUtils
import com.example.privacyguardian.dashboard.viewmodel.LogsViewModel
import com.example.privacyguardian.databinding.FragmentLogsBinding
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.util.Date

/**
 * Logs fragment
 * Displays and filters resource access logs
 */
class LogsFragment : Fragment() {

    private var _binding: FragmentLogsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: LogsViewModel
    private lateinit var accessEventAdapter: AccessEventAdapter
    private lateinit var exportUtils: ExportUtils
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLogsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        val repository = ResourceTrackingRepository(requireContext())
        viewModel = ViewModelProvider(
            this,
            LogsViewModelFactory(repository)
        )[LogsViewModel::class.java]
        
        // Initialize export utils
        exportUtils = ExportUtils(requireContext())
        
        // Set up adapter
        setupAdapter()
        
        // Set up UI
        setupUI()
        
        // Observe data
        observeData()
    }
    
    private fun setupAdapter() {
        accessEventAdapter = AccessEventAdapter { accessEvent ->
            showEventDetails(accessEvent)
        }
        
        binding.recyclerViewLogs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = accessEventAdapter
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
        
        // Set up resource type filter
        setupResourceTypeFilter()
        
        // Set up date range filter
        setupDateRangeFilter()
        
        // Set up export button
        binding.buttonExport.setOnClickListener {
            showExportDialog()
        }
        
        // Set up clear filters button
        binding.buttonClearFilters.setOnClickListener {
            viewModel.clearFilters()
            binding.searchView.setQuery("", false)
            binding.spinnerResourceType.setSelection(0)
            binding.spinnerDateRange.setSelection(0)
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
    
    private fun setupDateRangeFilter() {
        val dateRanges = listOf(
            "All Time",
            "Today",
            "Yesterday",
            "Last 7 Days",
            "Last 30 Days",
            "Custom Range"
        )
        
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            dateRanges
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        
        binding.spinnerDateRange.adapter = adapter
        binding.spinnerDateRange.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> viewModel.setDateRangeFilter(LogsViewModel.DateRange.ALL_TIME)
                    1 -> viewModel.setDateRangeFilter(LogsViewModel.DateRange.TODAY)
                    2 -> viewModel.setDateRangeFilter(LogsViewModel.DateRange.YESTERDAY)
                    3 -> viewModel.setDateRangeFilter(LogsViewModel.DateRange.LAST_7_DAYS)
                    4 -> viewModel.setDateRangeFilter(LogsViewModel.DateRange.LAST_30_DAYS)
                    5 -> showDateRangePicker()
                }
            }
            
            override fun onNothingSelected(parent: AdapterView<*>?) {
                viewModel.setDateRangeFilter(LogsViewModel.DateRange.ALL_TIME)
            }
        }
    }
    
    private fun showDateRangePicker() {
        val dateRangePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Select Date Range")
            .build()
            
        dateRangePicker.addOnPositiveButtonClickListener { selection ->
            val startDate = Date(selection.first)
            val endDate = Date(selection.second)
            viewModel.setDateRangeFilter(startDate, endDate)
        }
        
        dateRangePicker.addOnCancelListener {
            binding.spinnerDateRange.setSelection(0)
        }
        
        dateRangePicker.addOnDismissListener {
            if (!dateRangePicker.selection.first.toString().isNullOrEmpty()) {
                // Keep custom selection
            } else {
                binding.spinnerDateRange.setSelection(0)
            }
        }
        
        dateRangePicker.show(parentFragmentManager, "DATE_RANGE_PICKER")
    }
    
    private fun observeData() {
        // Observe filtered events
        viewModel.filteredEvents.observe(viewLifecycleOwner) { events ->
            accessEventAdapter.submitList(events)
            binding.textViewNoLogs.visibility = if (events.isEmpty()) View.VISIBLE else View.GONE
            binding.swipeRefreshLayout.isRefreshing = false
            
            // Update count
            binding.textViewEventCount.text = "${events.size} events"
        }
        
        // Observe filter changes
        viewModel.currentResourceTypeFilter.observe(viewLifecycleOwner) { resourceType ->
            updateFilterIndicators()
        }
        
        viewModel.currentDateRangeFilter.observe(viewLifecycleOwner) { dateRange ->
            updateFilterIndicators()
        }
        
        viewModel.searchQuery.observe(viewLifecycleOwner) { query ->
            updateFilterIndicators()
        }
    }
    
    private fun updateFilterIndicators() {
        val hasFilters = viewModel.currentResourceTypeFilter.value != null ||
                         viewModel.currentDateRangeFilter.value != null ||
                         !viewModel.searchQuery.value.isNullOrEmpty()
                         
        binding.buttonClearFilters.visibility = if (hasFilters) View.VISIBLE else View.GONE
    }
    
    private fun showEventDetails(accessEvent: AccessEvent) {
        // Show event details in a dialog
        val message = """
            App: ${accessEvent.appName}
            Package: ${accessEvent.packageName}
            Resource: ${getResourceTypeName(accessEvent.resourceType)}
            Start Time: ${accessEvent.startTime}
            ${if (accessEvent.endTime != null) "End Time: ${accessEvent.endTime}" else ""}
            ${if (accessEvent.durationMs != null) "Duration: ${formatDuration(accessEvent.durationMs)}" else ""}
            Detection Method: ${accessEvent.detectionMethod}
        """.trimIndent()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Access Event Details")
            .setMessage(message)
            .setPositiveButton("Close", null)
            .show()
    }
    
    private fun showExportDialog() {
        val options = arrayOf("Export to CSV", "Export to PDF")
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Export Logs")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> exportToCsv()
                    1 -> exportToPdf()
                }
            }
            .show()
    }
    
    private fun exportToCsv() {
        val events = viewModel.filteredEvents.value ?: emptyList()
        if (events.isEmpty()) {
            Snackbar.make(binding.root, "No events to export", Snackbar.LENGTH_SHORT).show()
            return
        }
        
        val file = exportUtils.exportToCsv(events)
        Snackbar.make(binding.root, "Exported to ${file.name}", Snackbar.LENGTH_LONG).show()
    }
    
    private fun exportToPdf() {
        val events = viewModel.filteredEvents.value ?: emptyList()
        if (events.isEmpty()) {
            Snackbar.make(binding.root, "No events to export", Snackbar.LENGTH_SHORT).show()
            return
        }
        
        val file = exportUtils.exportToPdf(events)
        Snackbar.make(binding.root, "Exported to ${file.name}", Snackbar.LENGTH_LONG).show()
    }
    
    private fun getResourceTypeName(resourceType: ResourceType): String {
        return when (resourceType) {
            ResourceType.CAMERA -> "Camera"
            ResourceType.MICROPHONE -> "Microphone"
            ResourceType.LOCATION -> "Location"
            ResourceType.STORAGE -> "Storage"
        }
    }
    
    private fun formatDuration(durationMs: Long): String {
        val seconds = durationMs / 1000
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        
        return if (minutes > 0) {
            "$minutes min $remainingSeconds sec"
        } else {
            "$seconds sec"
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
