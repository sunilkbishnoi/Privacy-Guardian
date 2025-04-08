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
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.ResourceType
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Adapter for displaying access events in a RecyclerView
 */
class AccessEventAdapter(
    private val onItemClick: (AccessEvent) -> Unit
) : ListAdapter<AccessEvent, AccessEventAdapter.AccessEventViewHolder>(AccessEventDiffCallback()) {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccessEventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_access_event, parent, false)
        return AccessEventViewHolder(view)
    }

    override fun onBindViewHolder(holder: AccessEventViewHolder, position: Int) {
        val accessEvent = getItem(position)
        holder.bind(accessEvent)
    }

    inner class AccessEventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val appNameTextView: TextView = itemView.findViewById(R.id.textViewAppName)
        private val resourceTypeTextView: TextView = itemView.findViewById(R.id.textViewResourceType)
        private val timestampTextView: TextView = itemView.findViewById(R.id.textViewTimestamp)
        private val durationTextView: TextView = itemView.findViewById(R.id.textViewDuration)
        private val resourceIconImageView: ImageView = itemView.findViewById(R.id.imageViewResourceIcon)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
        }

        fun bind(accessEvent: AccessEvent) {
            appNameTextView.text = accessEvent.appName
            resourceTypeTextView.text = getResourceTypeName(accessEvent.resourceType)
            timestampTextView.text = dateFormat.format(accessEvent.startTime)
            
            // Set duration text if available
            if (accessEvent.durationMs != null && accessEvent.durationMs > 0) {
                val seconds = accessEvent.durationMs / 1000
                val minutes = seconds / 60
                val remainingSeconds = seconds % 60
                
                durationTextView.text = if (minutes > 0) {
                    "$minutes min $remainingSeconds sec"
                } else {
                    "$seconds sec"
                }
                durationTextView.visibility = View.VISIBLE
            } else {
                durationTextView.visibility = View.GONE
            }
            
            // Set resource icon
            resourceIconImageView.setImageResource(getResourceTypeIcon(accessEvent.resourceType))
        }
        
        private fun getResourceTypeName(resourceType: ResourceType): String {
            return when (resourceType) {
                ResourceType.CAMERA -> "Camera"
                ResourceType.MICROPHONE -> "Microphone"
                ResourceType.LOCATION -> "Location"
                ResourceType.STORAGE -> "Storage"
            }
        }
        
        private fun getResourceTypeIcon(resourceType: ResourceType): Int {
            return when (resourceType) {
                ResourceType.CAMERA -> android.R.drawable.ic_menu_camera
                ResourceType.MICROPHONE -> android.R.drawable.ic_btn_speak_now
                ResourceType.LOCATION -> android.R.drawable.ic_menu_mylocation
                ResourceType.STORAGE -> android.R.drawable.ic_menu_save
            }
        }
    }

    /**
     * DiffUtil callback for efficient RecyclerView updates
     */
    class AccessEventDiffCallback : DiffUtil.ItemCallback<AccessEvent>() {
        override fun areItemsTheSame(oldItem: AccessEvent, newItem: AccessEvent): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AccessEvent, newItem: AccessEvent): Boolean {
            return oldItem == newItem
        }
    }
}
