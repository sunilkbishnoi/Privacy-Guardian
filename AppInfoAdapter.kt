package com.example.privacyguardian.dashboard.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.privacyguardian.R
import com.example.privacyguardian.tracking.models.AppInfo
import com.example.privacyguardian.tracking.models.ResourceType
import com.example.privacyguardian.tracking.models.RiskLevel

/**
 * Adapter for displaying app information in a RecyclerView
 */
class AppInfoAdapter(
    private val onItemClick: (AppInfo) -> Unit
) : ListAdapter<AppInfo, AppInfoAdapter.AppInfoViewHolder>(AppInfoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppInfoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_info, parent, false)
        return AppInfoViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppInfoViewHolder, position: Int) {
        val appInfo = getItem(position)
        holder.bind(appInfo)
    }

    inner class AppInfoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val appNameTextView: TextView = itemView.findViewById(R.id.textViewAppName)
        private val packageNameTextView: TextView = itemView.findViewById(R.id.textViewPackageName)
        private val riskLevelTextView: TextView = itemView.findViewById(R.id.textViewRiskLevel)
        private val appIconImageView: ImageView = itemView.findViewById(R.id.imageViewAppIcon)
        
        private val cameraIndicator: View = itemView.findViewById(R.id.indicatorCamera)
        private val microphoneIndicator: View = itemView.findViewById(R.id.indicatorMicrophone)
        private val locationIndicator: View = itemView.findViewById(R.id.indicatorLocation)
        private val storageIndicator: View = itemView.findViewById(R.id.indicatorStorage)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
        }

        fun bind(appInfo: AppInfo) {
            appNameTextView.text = appInfo.appName
            packageNameTextView.text = appInfo.packageName
            riskLevelTextView.text = getRiskLevelText(appInfo.riskLevel)
            
            // Set risk level text color
            riskLevelTextView.setTextColor(getRiskLevelColor(appInfo.riskLevel))
            
            // Set app icon if available
            if (appInfo.iconPath != null) {
                // In a real implementation, we would load the icon from the path
                // For this implementation, we'll use a placeholder
                appIconImageView.setImageResource(android.R.drawable.sym_def_app_icon)
            } else {
                appIconImageView.setImageResource(android.R.drawable.sym_def_app_icon)
            }
            
            // Set permission indicators
            cameraIndicator.visibility = if (appInfo.hasCameraPermission) View.VISIBLE else View.GONE
            microphoneIndicator.visibility = if (appInfo.hasMicrophonePermission) View.VISIBLE else View.GONE
            locationIndicator.visibility = if (appInfo.hasLocationPermission) View.VISIBLE else View.GONE
            storageIndicator.visibility = if (appInfo.hasStoragePermission) View.VISIBLE else View.GONE
        }
        
        private fun getRiskLevelText(riskLevel: RiskLevel): String {
            return when (riskLevel) {
                RiskLevel.LOW -> "Low Risk"
                RiskLevel.MEDIUM -> "Medium Risk"
                RiskLevel.HIGH -> "High Risk"
                RiskLevel.UNKNOWN -> "Unknown Risk"
            }
        }
        
        private fun getRiskLevelColor(riskLevel: RiskLevel): Int {
            return when (riskLevel) {
                RiskLevel.LOW -> 0xFF4CAF50.toInt() // Green
                RiskLevel.MEDIUM -> 0xFFFFC107.toInt() // Yellow
                RiskLevel.HIGH -> 0xFFF44336.toInt() // Red
                RiskLevel.UNKNOWN -> 0xFF9E9E9E.toInt() // Gray
            }
        }
    }

    /**
     * DiffUtil callback for efficient RecyclerView updates
     */
    class AppInfoDiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem == newItem
        }
    }
}
