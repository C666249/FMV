package com.monkeys.flowledger

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.PathMeasure
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import kotlin.math.max
import kotlin.math.min

/**
 * A transient, screenshot-based rendering layer for a confirmed swipe deletion.
 *
 * Only the card's pixels leave the ListView. The real row stays in the adapter
 * until onFinish (the existing DB delete callback) and never changes the
 * notification listener, database or transaction capture pipeline.
 */
internal object LedgerDeleteFlight {
    fun launch(
        source: View,
        onClearSpace: () -> Unit,
        onFinish: () -> Unit
    ) {
        var cleared = false
        var finished = false
        fun clearOnce() {
            if (!cleared) {
                cleared = true
                onClearSpace()
            }
        }
        fun finishOnce() {
            if (finished) return
            finished = true
            clearOnce()
            // Avoid mutating BaseAdapter while the ListView is laying itself out.
            Handler(Looper.getMainLooper()).post { onFinish() }
        }
        if (!ValueAnimator.areAnimatorsEnabled() || source.width < 2 || source.height < 2) {
            finishOnce()
            return
        }

        // rootView resolves to THIS window's DecorView, including for a Dialog
        // list. Unlike a ListView row, the DecorView is not clipped by the list.
        val host = (source.rootView as? FrameLayout)
        if (host == null) {
            finishOnce()
            return
        }
        var bitmap: Bitmap? = null
        var ghost: ImageView? = null
        try {
            val capture = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
            bitmap = capture
            val canvas = Canvas(capture)
            source.draw(canvas)
            val location = IntArray(2)
            val container = IntArray(2)
            source.getLocationOnScreen(location)
            host.getLocationOnScreen(container)
            val initialX = (location[0] - container[0]).toFloat()
            val initialY = (location[1] - container[1]).toFloat()
            val frame = ImageView(source.context).apply {
                setImageBitmap(capture)
                scaleType = ImageView.ScaleType.FIT_XY
                pivotX = source.width * .5f
                pivotY = source.height * .5f
                elevation = source.context.dp(22).toFloat()
                isClickable = false
                isFocusable = false
            }
            host.addView(frame, FrameLayout.LayoutParams(source.width, source.height))
            ghost = frame
            frame.x = initialX
            frame.y = initialY
            frame.bringToFront()
            // The native row becomes invisible only AFTER the complete card
            // pixels have been captured and placed in the unclipped overlay.
            source.alpha = 0f

            val carry = min(source.context.dp(16).toFloat(), source.width * .045f)
            val endX = initialX + max(source.width * .88f, source.context.dp(300).toFloat())
            val endY = initialY - max(source.context.dp(275).toFloat(), source.height * 3.5f)
            // Path is purely mathematical: NEVER drawn to the user's screen.
            // The first control point carries the leftward release momentum;
            // the second draws a long, clearly visible right/up trajectory.
            val path = Path().apply {
                moveTo(initialX, initialY)
                cubicTo(
                    initialX - carry * 2.2f, initialY - source.context.dp(6),
                    initialX + source.width * .24f, initialY - source.height * 1.95f,
                    endX, endY
                )
            }
            val measure = PathMeasure(path, false)
            val pos = FloatArray(2)
            val motion = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 640L
                interpolator = PathInterpolator(.19f, .47f, .25f, 1f)
                addUpdateListener { animation ->
                    val progress = (animation.animatedValue as Float).coerceIn(0f, 1f)
                    measure.getPosTan(measure.length * progress, pos, null)
                    frame.x = pos[0]
                    frame.y = pos[1]
                    frame.rotation = -12f * progress
                    val scale = 1f - .20f * progress
                    frame.scaleX = scale
                    frame.scaleY = scale
                    // Keep the card legible across the first half of the arc.
                    val fade = ((progress - .48f) / .50f).coerceIn(0f, 1f)
                    frame.alpha = 1f - fade * fade * (3f - 2f * fade)
                    if (progress >= .40f) clearOnce()
                }
                addListener(object : AnimatorListenerAdapter() {
                    private var ended = false
                    private fun release() {
                        if (ended) return
                        ended = true
                        host.removeView(frame)
                        frame.setImageDrawable(null)
                        bitmap?.recycle()
                        bitmap = null
                        finishOnce()
                    }
                    override fun onAnimationEnd(animation: Animator) = release()
                    override fun onAnimationCancel(animation: Animator) = release()
                })
            }
            motion.start()
        } catch (error: Exception) {
            ghost?.let { (it.parent as? ViewGroup)?.removeView(it) }
            ghost?.setImageDrawable(null)
            bitmap?.recycle()
            finishOnce()
        }
    }
}