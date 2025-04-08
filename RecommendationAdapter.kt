package com.example.privacyguardian.permission_management.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.privacyguardian.R
import com.example.privacyguardian.permission_management.PermissionRecommendation
import com.example.privacyguardian.permission_management.RecommendationType
import com.example.privacyguardian.tracking.models.ResourceType

/**
 * Adapter for displaying permission recommendations in a RecyclerView
 */
class RecommendationAdapter(
    private val onItemClick: (PermissionRecommendation) -> Unit,
    private val onActionClick: (PermissionRecommendation) -> Unit
) : ListAdapter<PermissionRecommendation, RecommendationAdapter.RecommendationViewHolder>(RecommendationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecommendationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recommendation, parent, false)
        return RecommendationViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecommendationViewHolder, position: Int) {
        val recommendation = getItem(position)
        holder.bind(recommendation)
    }

    inner class RecommendationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val appNameTextView: TextView = itemView.findViewById(R.id.textViewAppName)
        private val recommendationTypeTextView: TextView = itemView.findViewById(R.id.textViewRecommendationType)
        private val reasonTextView: TextView = itemView.findViewById(R.id.textViewReason)
        private val appIconImageView: ImageView = itemView.findViewById(R.id.imageViewAppIcon)
        private val actionButton: Button = itemView.findViewById(R.id.buttonAction)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
            
            actionButton.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onActionClick(getItem(position))
                }
            }
        }

        fun bind(recommendation: PermissionRecommendation) {
            appNameTextView.text = recommendation.app.appName
            recommendationTypeTextView.text = getRecommendationTypeText(recommendation.recommendationType)
            reasonTextView.text = recommendation.reason
            
            // Set app icon if available
            if (recommendation.app.iconPath != null) {
                // In a real implementation, we would load the icon from the path
                // For this implementation, we'll use a placeholder
                appIconImageView.setImageResource(android.R.drawable.sym_def_app_icon)
            } else {
                appIconImageView.setImageResource(android.R.drawable.sym_def_app_icon)
            }
            
            // Set action button text based on recommendation type
            actionButton.text = when (recommendation.recommendationType) {
                RecommendationType.UNUSED_APP -> "Review"
                RecommendationType.HIGH_RISK_APP -> "Manage"
                RecommendationType.EXCESSIVE_PERMISSIONS -> "Review"
            }
        }
        
        private fun getRecommendationTypeText(type: RecommendationType): String {
            return when (type) {
                RecommendationType.UNUSED_APP -> "Unused App"
                RecommendationType.HIGH_RISK_APP -> "High Risk App"
                RecommendationType.EXCESSIVE_PERMISSIONS -> "Excessive Permissions"
            }
        }
    }

    /**
     * DiffUtil callback for efficient RecyclerView updates
     */
    class RecommendationDiffCallback : DiffUtil.ItemCallback<PermissionRecommendation>() {
        override fun areItemsTheSame(oldItem: PermissionRecommendation, newItem: PermissionRecommendation): Boolean {
            return oldItem.app.packageName == newItem.app.packageName && 
                   oldItem.recommendationType == newItem.recommendationType
        }

        override fun areContentsTheSame(oldItem: PermissionRecommendation, newItem: PermissionRecommendation): Boolean {
            return oldItem == newItem
        }
    }
}
