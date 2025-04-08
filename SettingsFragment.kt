package com.example.privacyguardian.dashboard.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.privacyguardian.R
import com.example.privacyguardian.dashboard.viewmodel.SettingsViewModel
import com.example.privacyguardian.databinding.FragmentSettingsBinding
import com.example.privacyguardian.tracking.repository.ResourceTrackingRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.slider.Slider
import com.google.android.material.snackbar.Snackbar

/**
 * Settings Fragment
 * Manages app settings and preferences
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: SettingsViewModel
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        val repository = ResourceTrackingRepository(requireContext())
        viewModel = ViewModelProvider(
            this,
            SettingsViewModelFactory(repository)
        )[SettingsViewModel::class.java]
        
        // Set up UI
        setupUI()
        
        // Observe data
        observeData()
    }
    
    private fun setupUI() {
        // Set up notification switches
        binding.switchCameraNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setNotifyOnCameraAccess(isChecked)
        }
        
        binding.switchMicrophoneNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setNotifyOnMicrophoneAccess(isChecked)
        }
        
        binding.switchLocationNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setNotifyOnLocationAccess(isChecked)
        }
        
        binding.switchStorageNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setNotifyOnStorageAccess(isChecked)
        }
        
        // Set up theme switch
        binding.switchDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setUseDarkTheme(isChecked)
            showThemeChangeMessage()
        }
        
        // Set up data retention slider
        binding.sliderDataRetention.addOnChangeListener { slider, value, fromUser ->
            if (fromUser) {
                val days = value.toInt()
                binding.textViewDataRetentionValue.text = "$days days"
                viewModel.setDataRetentionPeriodDays(days)
            }
        }
        
        // Set up monitoring switch
        binding.switchMonitoring.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.startMonitoring()
            } else {
                showMonitoringDisableConfirmation()
            }
        }
        
        // Set up about button
        binding.buttonAbout.setOnClickListener {
            showAboutDialog()
        }
        
        // Set up help button
        binding.buttonHelp.setOnClickListener {
            showHelpDialog()
        }
        
        // Set up privacy policy button
        binding.buttonPrivacyPolicy.setOnClickListener {
            showPrivacyPolicyDialog()
        }
    }
    
    private fun observeData() {
        // Observe notification settings
        viewModel.notifyOnCameraAccess.observe(viewLifecycleOwner) { enabled ->
            binding.switchCameraNotifications.isChecked = enabled
        }
        
        viewModel.notifyOnMicrophoneAccess.observe(viewLifecycleOwner) { enabled ->
            binding.switchMicrophoneNotifications.isChecked = enabled
        }
        
        viewModel.notifyOnLocationAccess.observe(viewLifecycleOwner) { enabled ->
            binding.switchLocationNotifications.isChecked = enabled
        }
        
        viewModel.notifyOnStorageAccess.observe(viewLifecycleOwner) { enabled ->
            binding.switchStorageNotifications.isChecked = enabled
        }
        
        // Observe theme setting
        viewModel.useDarkTheme.observe(viewLifecycleOwner) { useDark ->
            binding.switchDarkTheme.isChecked = useDark
        }
        
        // Observe data retention setting
        viewModel.dataRetentionPeriodDays.observe(viewLifecycleOwner) { days ->
            binding.sliderDataRetention.value = days.toFloat()
            binding.textViewDataRetentionValue.text = "$days days"
        }
        
        // Observe monitoring state
        viewModel.monitoringState.observe(viewLifecycleOwner) { isMonitoring ->
            binding.switchMonitoring.isChecked = isMonitoring
        }
    }
    
    private fun showMonitoringDisableConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Disable Monitoring?")
            .setMessage("Disabling monitoring will stop tracking resource access. Are you sure you want to continue?")
            .setPositiveButton("Disable") { _, _ ->
                viewModel.stopMonitoring()
            }
            .setNegativeButton("Cancel") { _, _ ->
                binding.switchMonitoring.isChecked = true
            }
            .show()
    }
    
    private fun showThemeChangeMessage() {
        Snackbar.make(
            binding.root,
            "Theme change will take effect when you restart the app",
            Snackbar.LENGTH_SHORT
        ).show()
    }
    
    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("About Privacy Guardian")
            .setMessage(
                "Privacy Guardian v1.0\n\n" +
                "A privacy monitoring app that helps you track which apps access sensitive resources " +
                "on your device, including camera, microphone, location, and storage.\n\n" +
                "© 2025 Privacy Guardian Team"
            )
            .setPositiveButton("Close", null)
            .show()
    }
    
    private fun showHelpDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Help & Support")
            .setMessage(
                "Privacy Guardian monitors when apps access sensitive resources on your device.\n\n" +
                "Dashboard: View your privacy score and recent activity\n" +
                "Logs: See detailed access logs with filtering options\n" +
                "App Permissions: Manage app permissions and view risk levels\n" +
                "Settings: Configure notifications and app preferences\n\n" +
                "For more help, visit our website or contact support."
            )
            .setPositiveButton("Close", null)
            .show()
    }
    
    private fun showPrivacyPolicyDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Privacy Policy")
            .setMessage(
                "Privacy Guardian is committed to protecting your privacy.\n\n" +
                "Data Collection: All data is stored locally on your device. We do not collect or " +
                "transmit any personal information or usage data to external servers.\n\n" +
                "Permissions: Privacy Guardian requires usage stats permission to monitor app activity " +
                "and notification access to provide real-time alerts.\n\n" +
                "For the complete privacy policy, please visit our website."
            )
            .setPositiveButton("Close", null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
