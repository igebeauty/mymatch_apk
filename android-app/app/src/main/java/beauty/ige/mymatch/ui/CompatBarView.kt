package beauty.ige.mymatch.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import beauty.ige.mymatch.R

class CompatBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var percent: Int = 90
    private val trackRect = RectF()
    private val fillRect = RectF()
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var lastWidth = -1

    fun setPercent(value: Int) {
        percent = value.coerceIn(0, 100)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val radius = h * 0.5f
        trackRect.set(0f, 0f, w, h)
        trackPaint.color = ContextCompat.getColor(context, R.color.ring_track)
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint)

        val fillW = (w * (percent / 100f)).coerceIn(h, w)
        if (layoutDirection == LAYOUT_DIRECTION_RTL) {
            fillRect.set(w - fillW, 0f, w, h)
        } else {
            fillRect.set(0f, 0f, fillW, h)
        }

        if (lastWidth != width) {
            lastWidth = width
            fillPaint.shader = LinearGradient(
                0f,
                0f,
                w,
                0f,
                intArrayOf(
                    ContextCompat.getColor(context, R.color.gradient_start),
                    ContextCompat.getColor(context, R.color.gradient_mid),
                    ContextCompat.getColor(context, R.color.gradient_end)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(fillRect, radius, radius, fillPaint)
    }
}
