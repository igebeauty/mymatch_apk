package beauty.ige.mymatch.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import beauty.ige.mymatch.data.ZodiacRepository
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

class ZodiacWheelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    private var signOrder: List<String> = emptyList()
    private var signNames: Map<String, String> = emptyMap()
    private var stepDeg = 30f

    private var renderAngle = 0f
    private var targetAngle = 0f
    private var activeIndex = 0

    private var isDragging = false
    private var dragMoved = false
    private var downY = 0f
    private var lastY = 0f
    private var velocity = 0f
    private var velocityTracker: VelocityTracker? = null

    var onSelectSign: ((String) -> Unit)? = null
    var onOpenSign: ((String) -> Unit)? = null

    private val bitmapCache = mutableMapOf<String, Bitmap>()
    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val clipPath = Path()
    private val dstRect = RectF()

    private val frameRunnable = object : Runnable {
        override fun run() {
            if (!isAttachedToWindow) return
            if (!isDragging) {
                val diff = targetAngle - renderAngle
                if (abs(diff) > 0.05f) {
                    renderAngle += diff * 0.18f
                    invalidate()
                    postOnAnimation(this)
                    return
                } else if (diff != 0f) {
                    renderAngle = targetAngle
                    invalidate()
                }
            }
        }
    }

    init {
        isFocusable = true
        isClickable = true
    }

    fun updateThemePaints() {
        invalidate()
    }

    fun setSigns(
        order: List<String>,
        names: Map<String, String>,
        selectedSign: String
    ) {
        signOrder = order
        signNames = names
        stepDeg = if (order.isNotEmpty()) 360f / order.size else 30f
        val idx = max(0, order.indexOf(selectedSign))
        activeIndex = idx
        renderAngle = -idx * stepDeg
        targetAngle = renderAngle
        updateAccessibilityDescription()
        invalidate()
    }

    fun updateSignNames(names: Map<String, String>) {
        signNames = names
        updateAccessibilityDescription()
    }

    fun setSelectedSign(signId: String, animate: Boolean = true) {
        val idx = signOrder.indexOf(signId)
        if (idx == -1 || idx == activeIndex || isDragging) return
        val baseTarget = -idx * stepDeg
        val k = ((renderAngle - baseTarget) / 360f).roundToInt()
        targetAngle = baseTarget + k * 360f
        activeIndex = idx
        if (!animate) {
            renderAngle = targetAngle
        } else {
            removeCallbacks(frameRunnable)
            postOnAnimation(frameRunnable)
        }
        updateAccessibilityDescription()
        invalidate()
    }

    fun stepBy(deltaSteps: Int) {
        if (signOrder.isEmpty()) return
        val snapped = (targetAngle / stepDeg).roundToInt() * stepDeg
        targetAngle = snapped + deltaSteps * stepDeg
        val nextIdx = normalizeIndex(targetAngle)
        if (nextIdx != activeIndex) {
            activeIndex = nextIdx
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            updateAccessibilityDescription()
            onSelectSign?.invoke(signOrder[nextIdx])
        }
        removeCallbacks(frameRunnable)
        postOnAnimation(frameRunnable)
    }

    private fun normalizeIndex(angle: Float): Int {
        if (signOrder.isEmpty()) return 0
        val raw = (-angle / stepDeg).roundToInt()
        return ((raw % signOrder.size) + signOrder.size) % signOrder.size
    }

    private fun updateAccessibilityDescription() {
        val signId = signOrder.getOrNull(activeIndex) ?: return
        contentDescription = signNames[signId] ?: signId
    }

    private fun getOrLoadBitmap(signId: String): Bitmap? {
        val existing = bitmapCache[signId]
        if (existing != null && !existing.isRecycled) return existing

        val resId = ZodiacRepository.signDrawableRes(signId)
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(resources, resId, opts)
        val targetPx = (144f * density).roundToInt().coerceIn(192, 360)
        var sample = 1
        while (opts.outWidth / (sample * 2) >= targetPx && opts.outHeight / (sample * 2) >= targetPx) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = BitmapFactory.decodeResource(resources, resId, decodeOpts) ?: return null
        val scaled = if (raw.width != targetPx || raw.height != targetPx) {
            Bitmap.createScaledBitmap(raw, targetPx, targetPx, true).also {
                if (it !== raw) raw.recycle()
            }
        } else {
            raw
        }
        bitmapCache[signId] = scaled
        return scaled
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(frameRunnable)
        velocityTracker?.recycle()
        velocityTracker = null
        bitmapCache.values.forEach { if (!it.isRecycled) it.recycle() }
        bitmapCache.clear()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (signOrder.isEmpty()) return

        val cx = width * 0.5f
        val cy = height * 0.5f
        val minDim = min(width, height).toFloat()
        val wheelRadius = height * 0.42f
        val centerIconSize = minDim * 0.72f

        data class DrawEntry(
            val idx: Int,
            val signId: String,
            val relDeg: Float,
            val absRel: Float,
            val yOffset: Float,
            val scale: Float,
            val alpha: Float
        )

        val entries = signOrder.mapIndexed { idx, signId ->
            val faceAngle = idx * stepDeg
            val rel = ((((faceAngle + renderAngle) % 360f) + 540f) % 360f) - 180f
            val absRel = abs(rel)
            val rad = (rel * PI / 180.0).toFloat()
            val yOffset = sin(rad) * wheelRadius
            val depthFactor = cos(rad).coerceIn(-1f, 1f)
            val alpha = max(0f, 1f - absRel / 22f) * if (depthFactor > 0f) 1f else 0f
            val scale = max(0.7f, 1f - absRel / 120f)
            DrawEntry(idx, signId, rel, absRel, yOffset, scale, alpha)
        }.sortedByDescending { it.absRel }

        for (entry in entries) {
            if (entry.alpha <= 0.02f) continue
            val size = centerIconSize * entry.scale
            val radius = size * 0.5f
            val iy = cy + entry.yOffset

            val bmp = getOrLoadBitmap(entry.signId) ?: continue
            dstRect.set(cx - radius, iy - radius, cx + radius, iy + radius)
            clipPath.reset()
            clipPath.addOval(dstRect, Path.Direction.CW)

            val saveCount = canvas.save()
            canvas.clipPath(clipPath)
            bmpPaint.alpha = (entry.alpha * 255).roundToInt().coerceIn(0, 255)
            canvas.drawBitmap(bmp, null, dstRect, bmpPaint)
            canvas.restoreToCount(saveCount)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                removeCallbacks(frameRunnable)
                isDragging = true
                dragMoved = false
                downY = event.y
                lastY = event.y
                velocity = 0f
                velocityTracker?.recycle()
                velocityTracker = VelocityTracker.obtain().apply { addMovement(event) }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (!isDragging) return false
                velocityTracker?.addMovement(event)
                val totalDy = abs(event.y - downY)
                if (!dragMoved && totalDy > touchSlop) {
                    dragMoved = true
                }
                if (dragMoved) {
                    val dy = event.y - lastY
                    val dAngle = (dy / max(1f, height * 0.5f)) * 52f
                    renderAngle += dAngle
                    targetAngle = renderAngle
                    lastY = event.y
                    val idx = normalizeIndex(renderAngle)
                    if (idx != activeIndex) {
                        activeIndex = idx
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        updateAccessibilityDescription()
                        onSelectSign?.invoke(signOrder[idx])
                    }
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                if (!isDragging) return false
                isDragging = false
                velocityTracker?.apply {
                    addMovement(event)
                    computeCurrentVelocity(1000)
                    velocity = (yVelocity / max(1f, height * 0.5f)) * 52f
                }
                velocityTracker?.recycle()
                velocityTracker = null

                if (dragMoved) {
                    val momentum = (velocity * 0.16f).coerceIn(-90f, 90f)
                    val projected = renderAngle + momentum
                    val snapped = (projected / stepDeg).roundToInt() * stepDeg
                    targetAngle = snapped
                    val idx = normalizeIndex(snapped)
                    if (idx != activeIndex) {
                        activeIndex = idx
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        updateAccessibilityDescription()
                        onSelectSign?.invoke(signOrder[idx])
                    }
                    postOnAnimation(frameRunnable)
                } else if (event.actionMasked == MotionEvent.ACTION_UP) {
                    val dyFromCenter = event.y - height * 0.5f
                    val centerHitRadius = min(width, height) * 0.24f
                    when {
                        abs(dyFromCenter) <= centerHitRadius -> {
                            signOrder.getOrNull(activeIndex)?.let { onOpenSign?.invoke(it) }
                        }
                        dyFromCenter < 0 -> stepBy(1)
                        else -> stepBy(-1)
                    }
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                stepBy(1)
                true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                stepBy(-1)
                true
            }
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER -> {
                signOrder.getOrNull(activeIndex)?.let { onOpenSign?.invoke(it) }
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
