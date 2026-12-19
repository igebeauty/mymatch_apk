package beauty.ige.mymatch.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import beauty.ige.mymatch.R
import kotlin.math.min

class CompatRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var percent: Int = 95

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        fontFeatureSettings = "tnum"
    }

    private val arcRect = RectF()
    private var lastGradientSize = -1

    fun setPercent(value: Int) {
        percent = value.coerceIn(0, 100)
        contentDescription = "$percent%"
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return

        val strokeWidth = size * 0.11f
        val halfStroke = strokeWidth * 0.5f
        val cx = width * 0.5f
        val cy = height * 0.5f
        val radius = size * 0.5f - halfStroke - 1f

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)

        trackPaint.strokeWidth = strokeWidth
        trackPaint.color = ContextCompat.getColor(context, R.color.ring_track)

        progressPaint.strokeWidth = strokeWidth
        if (lastGradientSize != size.toInt()) {
            lastGradientSize = size.toInt()
            progressPaint.shader = SweepGradient(
                cx,
                cy,
                intArrayOf(
                    ContextCompat.getColor(context, R.color.gradient_start),
                    ContextCompat.getColor(context, R.color.gradient_mid),
                    ContextCompat.getColor(context, R.color.gradient_end),
                    ContextCompat.getColor(context, R.color.gradient_start)
                ),
                floatArrayOf(0f, 0.35f, 0.7f, 1f)
            )
        }

        canvas.drawOval(arcRect, trackPaint)
        val sweep = (percent / 100f) * 360f
        canvas.drawArc(arcRect, -90f, sweep, false, progressPaint)

        textPaint.color = ContextCompat.getColor(context, R.color.text_main)
        textPaint.textSize = size * 0.27f
        val fm = textPaint.fontMetrics
        val baselineY = cy - (fm.ascent + fm.descent) * 0.5f
        canvas.drawText("$percent%", cx, baselineY, textPaint)
    }
}
