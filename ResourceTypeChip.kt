package com.example.privacyguardian.dashboard.ui.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.privacyguardian.R
import com.example.privacyguardian.tracking.models.ResourceType

/**
 * Custom view for displaying resource type as a chip
 */
class ResourceTypeChip @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val chipTextView: TextView
    private val chipIcon: View

    init {
        // Inflate layout
        val view = LayoutInflater.from(context).inflate(R.layout.view_resource_type_chip, this, true)
        chipTextView = view.findViewById(R.id.textViewChip)
        chipIcon = view.findViewById(R.id.iconChip)
    }

    /**
     * Set resource type to display
     */
    fun setResourceType(resourceType: ResourceType) {
        // Set text
        chipTextView.text = getResourceTypeName(resourceType)
        
        // Set background color
        val backgroundColor = getResourceTypeColor(resourceType)
        chipTextView.setBackgroundColor(backgroundColor)
        
        // Set icon
        chipIcon.setBackgroundResource(getResourceTypeIcon(resourceType))
    }
    
    /**
     * Get resource type name for display
     */
    private fun getResourceTypeName(resourceType: ResourceType): String {
        return when (resourceType) {
            ResourceType.CAMERA -> "Camera"
            ResourceType.MICROPHONE -> "Microphone"
            ResourceType.LOCATION -> "Location"
            ResourceType.STORAGE -> "Storage"
        }
    }
    
    /**
     * Get color for resource type
     */
    private fun getResourceTypeColor(resourceType: ResourceType): Int {
        return when (resourceType) {
            ResourceType.CAMERA -> 0xFFE91E63.toInt() // Pink
            ResourceType.MICROPHONE -> 0xFF9C27B0.toInt() // Purple
            ResourceType.LOCATION -> 0xFF2196F3.toInt() // Blue
            ResourceType.STORAGE -> 0xFF4CAF50.toInt() // Green
        }
    }
    
    /**
     * Get icon for resource type
     */
    private fun getResourceTypeIcon(resourceType: ResourceType): Int {
        return when (resourceType) {
            ResourceType.CAMERA -> android.R.drawable.ic_menu_camera
            ResourceType.MICROPHONE -> android.R.drawable.ic_btn_speak_now
            ResourceType.LOCATION -> android.R.drawable.ic_menu_mylocation
            ResourceType.STORAGE -> android.R.drawable.ic_menu_save
        }
    }
}
