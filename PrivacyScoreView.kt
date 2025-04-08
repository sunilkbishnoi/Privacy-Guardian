package com.example.privacyguardian.dashboard.ui.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.privacyguardian.R

/**
 * Custom view for displaying privacy score as a circular gauge
 */
class PrivacyScoreView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Score value (0-100)
    var score: Int = 0
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }

    // Paint objects
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 30f
        color = 0xFFE0E0E0.toInt() // Light gray
    }

    private val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 30f
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 80f
        color = 0xFF212121.toInt() // Dark gray
        textAlign = Paint.Align.CENTER
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 40f
        color = 0xFF757575.toInt() // Medium gray
        textAlign = Paint.Align.CENTER
    }

    // Drawing bounds
    private val rectF = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()
        val centerX = width / 2
        val centerY = height / 2
        val radius = (Math.min(width, height) / 2 * 0.8).toFloat()

        // Set up the drawing bounds
        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        // Draw background circle
        canvas.drawArc(rectF, 135f, 270f, false, backgroundPaint)

        // Set score paint color based on score value
        scorePaint.color = getColorForScore(score)

        // Draw score arc
        val sweepAngle = 270f * score / 100
        canvas.drawArc(rectF, 135f, sweepAngle, false, scorePaint)

        // Draw score text
        canvas.drawText(
            score.toString(),
            centerX,
            centerY + textPaint.textSize / 3,
            textPaint
        )

        // Draw label text
        canvas.drawText(
            "Privacy Score",
            centerX,
            centerY + radius + labelPaint.textSize,
            labelPaint
        )
    }

    /**
     * Get color based on score value
     */
    private fun getColorForScore(score: Int): Int {
        return when {
            score >= 80 -> 0xFF4CAF50.toInt() // Green for good
            score >= 60 -> 0xFF8BC34A.toInt() // Light green for decent
            score >= 40 -> 0xFFFFC107.toInt() // Yellow for moderate
            score >= 20 -> 0xFFFF9800.toInt() // Orange for poor
            else -> 0xFFF44336.toInt() // Red for very poor
        }
    }
}
