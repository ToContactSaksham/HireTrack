package com.hiretrack.app.ui.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/** Animated ring chart drawn on a Canvas, with the total in the middle. */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    data class Segment(val color: Int, val value: Int)

    private var segments: List<Segment> = emptyList()
    private var progress = 1f
    private var animator: ValueAnimator? = null
    private val density = resources.displayMetrics.density
    private val bounds = RectF()

    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 18 * density
    }
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 40 * resources.displayMetrics.scaledDensity
        isFakeBoldText = true
    }

    fun setSegments(value: List<Segment>) {
        if (value == segments) return
        segments = value
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 900
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        val inset = ring.strokeWidth / 2
        val left = (width - size) / 2
        val top = (height - size) / 2
        bounds.set(left + inset, top + inset, left + size - inset, top + size - inset)

        ring.color = 0x40FFFFFF
        canvas.drawArc(bounds, 0f, 360f, false, ring)

        val total = segments.sumOf { it.value }
        if (total > 0) {
            var start = -90f
            segments.forEach { segment ->
                val sweep = 360f * segment.value / total * progress
                ring.color = segment.color
                canvas.drawArc(bounds, start, sweep, false, ring)
                start += sweep
            }
        }
        val baseline = height / 2f - (label.ascent() + label.descent()) / 2
        canvas.drawText(total.toString(), width / 2f, baseline, label)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        progress = 1f
        super.onDetachedFromWindow()
    }
}
