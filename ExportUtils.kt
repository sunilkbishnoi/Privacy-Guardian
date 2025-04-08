package com.example.privacyguardian.dashboard.utils

import android.content.Context
import android.os.Environment
import com.example.privacyguardian.tracking.models.AccessEvent
import com.example.privacyguardian.tracking.models.ResourceType
import com.opencsv.CSVWriter
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility class for exporting access logs to CSV and PDF formats
 */
class ExportUtils(private val context: Context) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
    private val eventDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    /**
     * Export access events to CSV file
     * @param events List of access events to export
     * @return File containing the exported data
     */
    fun exportToCsv(events: List<AccessEvent>): File {
        // Create file in Downloads directory
        val fileName = "privacy_logs_${dateFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)

        // Create CSV writer
        val writer = CSVWriter(FileWriter(file))

        // Write header
        val header = arrayOf(
            "App Name",
            "Package Name",
            "Resource Type",
            "Start Time",
            "End Time",
            "Duration (ms)",
            "Detection Method"
        )
        writer.writeNext(header)

        // Write data rows
        events.forEach { event ->
            val row = arrayOf(
                event.appName,
                event.packageName,
                getResourceTypeName(event.resourceType),
                eventDateFormat.format(event.startTime),
                event.endTime?.let { eventDateFormat.format(it) } ?: "",
                event.durationMs?.toString() ?: "",
                event.detectionMethod.toString()
            )
            writer.writeNext(row)
        }

        // Close writer
        writer.close()

        return file
    }

    /**
     * Export access events to PDF file
     * @param events List of access events to export
     * @return File containing the exported data
     */
    fun exportToPdf(events: List<AccessEvent>): File {
        // Create file in Downloads directory
        val fileName = "privacy_logs_${dateFormat.format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)

        // In a real implementation, we would use a PDF library like iTextPDF
        // For this implementation, we'll create a placeholder PDF file
        
        // Create a simple text file with PDF extension as a placeholder
        val writer = FileWriter(file)
        writer.write("Privacy Guardian Access Logs\n")
        writer.write("Generated on: ${eventDateFormat.format(Date())}\n\n")
        
        events.forEach { event ->
            writer.write("App: ${event.appName} (${event.packageName})\n")
            writer.write("Resource: ${getResourceTypeName(event.resourceType)}\n")
            writer.write("Start Time: ${eventDateFormat.format(event.startTime)}\n")
            event.endTime?.let { writer.write("End Time: ${eventDateFormat.format(it)}\n") }
            event.durationMs?.let { writer.write("Duration: ${formatDuration(it)}\n") }
            writer.write("Detection Method: ${event.detectionMethod}\n\n")
        }
        
        writer.close()

        return file
    }
    
    /**
     * Format duration in milliseconds to a human-readable string
     */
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
}
