package com.hiretrack.app.ui.insights

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.hiretrack.app.R

/** One bar per week with its count above it. */
class BarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var values: List<Int> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private val bar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
    }
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.on_surface)
        textAlign = Paint.Align.CENTER
        textSize = 12 * resources.displayMetrics.scaledDensity
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.isEmpty()) return
        val max = maxOf(values.maxOrNull() ?: 0, 1)
        val slot = width.toFloat() / values.size
        val top = 20 * density
        val usable = height - top
        values.forEachIndexed { index, value ->
            val center = slot * index + slot / 2
            val barTop = height - maxOf(usable * value / max, 2 * density)
            canvas.drawRoundRect(
                center - slot * 0.3f, barTop, center + slot * 0.3f, height.toFloat(),
                6 * density, 6 * density, bar
            )
            canvas.drawText(value.toString(), center, barTop - 6 * density, label)
        }
    }
}
