package com.hiretrack.app.ui.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

/** A short burst of confetti, used to celebrate an offer. */
class ConfettiView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private class Piece(val x: Float, val delay: Float, val drift: Float, val color: Int)

    private val colors = intArrayOf(Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.MAGENTA)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private var pieces: List<Piece> = emptyList()
    private var time = 0f
    private var animator: ValueAnimator? = null

    fun burst() {
        pieces = List(120) {
            Piece(Random.nextFloat(), Random.nextFloat() * 0.4f, Random.nextFloat() - 0.5f, colors.random())
        }
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1.4f).apply {
            duration = 2200
            addUpdateListener {
                time = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        pieces.forEach { piece ->
            val t = time - piece.delay
            if (t <= 0f || t >= 1f) return@forEach
            val x = (piece.x + piece.drift * t * 0.4f) * width
            val y = t * height
            paint.color = piece.color
            canvas.save()
            canvas.rotate(t * 720f * piece.drift, x, y)
            canvas.drawRect(x, y, x + 8 * density, y + 5 * density, paint)
            canvas.restore()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        pieces = emptyList()
        super.onDetachedFromWindow()
    }
}
