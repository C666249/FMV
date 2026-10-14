package com.monkeys.flowledger

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

/** Two-stage rubber swipe UI. No direct database or capture-engine mutations. */
internal class LedgerSwipeRow(context: Context) : FrameLayout(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var tracking = false
    private var stage = 0
    private var committed = false
    var onEdit: (() -> Unit)? = null
    var onDelete: (() -> Unit)? = null
    var onOpen: (() -> Unit)? = null

    private val hint = TextView(context).apply {
        gravity = Gravity.END or Gravity.CENTER_VERTICAL
        setPadding(context.dp(8), 0, context.dp(17), 0)
        textSize = 12.5f
        typeface = Typeface.DEFAULT_BOLD
        alpha = 0f
    }
    private val underlay = FrameLayout(context).apply {
        background = roundedBg(Color.parseColor("#F7F1EE"), 18f, context)
    }
    val surface = horizontal(context).apply {
        minimumHeight = context.dp(74)
        setPadding(context.dp(14), context.dp(11), context.dp(14), context.dp(11))
        background = roundedBg(Color.WHITE, 18f, context, Color.parseColor("#E9E7E0"), 1)
    }

    init {
        clipChildren = false
        clipToPadding = false
        underlay.addView(hint, LayoutParams(-1, -1))
        addView(underlay, LayoutParams(-1, -1))
        addView(surface, LayoutParams(-1, -2))
        surface.setOnClickListener { onOpen?.invoke() }
    }

    fun prepareForReuse() {
        committed = false
        tracking = false
        stage = 0
        // A deleted invisible row may be reused for another transaction.
        alpha = 1f
        translationY = 0f
        surface.animate().cancel()
        surface.translationX = 0f
        surface.translationY = 0f
        surface.rotation = 0f
        surface.scaleX = 1f
        surface.scaleY = 1f
        surface.alpha = 1f
        hint.animate().cancel()
        hint.alpha = 0f
        hint.scaleX = 1f
        hint.scaleY = 1f
        underlay.background = roundedBg(Color.parseColor("#F7F1EE"), 18f, context)
    }

    // Distances are measured in FINGER TRAVEL, not card displacement.
    // Dragging further than half a screen must never throw half the card
    // out of the viewport. The physical card tops out near 33% width.
    private fun editTravel(width: Float) = max(context.dp(52).toFloat(), width * .16f)
    private fun deleteTravel(width: Float) = max(context.dp(116).toFloat(), width * .37f)

    private fun rubberOffset(travel: Float, width: Float): Float {
        val knee = width * .17f
        val cap = width * .34f
        val base = knee * .81f
        return if (travel <= knee) {
            travel * .81f
        } else {
            val remaining = max(1f, cap - base)
            base + remaining * (1f - exp(-((travel - knee) * .72f / remaining).toDouble()).toFloat())
        }.coerceIn(0f, cap)
    }

    private fun displayStage(next: Int, travel: Float, width: Float) {
        if (next != stage) {
            stage = next
            if (next > 0) {
                performHapticFeedback(
                    if (next == 2) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.CLOCK_TICK
                )
                if (next == 2) {
                    // One brief squash/relax at the DELETE detent; not repeated
                    // every time MOVE is delivered.
                    surface.animate().scaleX(1.018f).scaleY(.978f).setDuration(100L)
                        .withEndAction {
                            if (!committed) surface.animate().scaleX(1f).scaleY(1f)
                                .setDuration(180L).setInterpolator(OvershootInterpolator(.8f)).start()
                        }.start()
                    hint.animate().cancel()
                    hint.scaleX = .93f
                    hint.scaleY = .93f
                    hint.animate().scaleX(1f).scaleY(1f).setDuration(230L)
                        .setInterpolator(OvershootInterpolator(1.2f)).start()
                }
            }
            underlay.background = roundedBg(
                Color.parseColor(if (next == 2) "#F9E7E8" else "#F7F1EE"),
                18f, context
            )
        }
        hint.text = when (stage) {
            2 -> "松手删除  ×"
            1 -> "松手编辑  ✎"
            else -> "向左滑动 · 编辑 / 删除"
        }
        hint.setTextColor(Color.parseColor(if (stage == 2) "#C94D5B" else "#706B65"))
        hint.alpha = min(1f, .1f + travel / max(1f, width * .19f))
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (committed) return true
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                tracking = false
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - downX
                val dy = ev.y - downY
                if (dx < -touchSlop && abs(dx) > abs(dy) * 1.16f) {
                    tracking = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }
        }
        return tracking
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (committed) return true
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - downX
                val dy = ev.y - downY
                if (!tracking && dx < -touchSlop && abs(dx) > abs(dy) * 1.16f) {
                    tracking = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                }
                if (!tracking) return true
                val travel = (-dx).coerceAtLeast(0f)
                val w = width.toFloat().coerceAtLeast(context.dp(200).toFloat())
                val next = when {
                    travel >= deleteTravel(w) -> 2
                    travel >= editTravel(w) -> 1
                    else -> 0
                }
                // A shared physical card: two gesture detents, one continuous
                // rubber curve. Stage changes do not jump the card geometry.
                surface.translationX = -rubberOffset(travel, w)
                displayStage(next, travel, w)
                return true
            }
            MotionEvent.ACTION_UP -> {
                val action = stage
                val didDrag = tracking
                tracking = false
                parent?.requestDisallowInterceptTouchEvent(false)
                if (didDrag && action == 2) {
                    committed = true
                    startDeleteFlight()
                } else if (didDrag && action == 1) {
                    committed = true
                    // Editing settles the rubber card back into its original
                    // footprint, THEN opens the existing edit dialog.
                    surface.animate().cancel()
                    surface.animate().translationX(0f).scaleX(1f).scaleY(1f)
                        .setDuration(215L).setInterpolator(OvershootInterpolator(.9f))
                        .withEndAction {
                            if (committed) {
                                committed = false
                                stage = 0
                                hint.animate().alpha(0f).setDuration(130L).start()
                                onEdit?.invoke()
                            }
                        }.start()
                } else {
                    reset(true)
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                reset(true)
                return true
            }
        }
        return super.onTouchEvent(ev)
    }

    private fun startDeleteFlight() {
        val savedCallback = onDelete
        // Snapshot is captured into the window overlay before hiding this row.
        // Hide the WHOLE ListView row, including the red delete underlay.
        // Never shrink or rebound a visible placeholder.
        LedgerDeleteFlight.launch(
            source = surface,
            onClearSpace = {
                // Keep a transparent fixed-size placeholder for the flight.
                // The adapter removal will reflow sibling cards afterwards.
            },
            onFinish = { savedCallback?.invoke() }
        )
        alpha = 0f
        hint.animate().cancel()
    }

    private fun reset(animate: Boolean) {
        committed = false
        stage = 0
        tracking = false
        surface.animate().cancel()
        surface.animate().scaleX(1f).scaleY(1f)
            .translationX(0f).translationY(0f)
            .setDuration(if (animate && ValueAnimator.areAnimatorsEnabled()) 240L else 0L)
            .setInterpolator(OvershootInterpolator(.8f)).start()
        hint.animate().alpha(0f).setDuration(if (animate) 165L else 0L).start()
    }
}