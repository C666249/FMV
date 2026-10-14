package com.monkeys.flowledger

import android.animation.ValueAnimator
import android.view.ViewTreeObserver
import android.view.animation.PathInterpolator
import android.widget.ListView
import kotlin.math.abs

/**
 * Smooth FLIP transition for existing ledger ListView survivor rows.
 * This UI utility never edits transaction storage, parsers or capture services.
 *
 * 1. Capture the on-screen positions keyed by stable transaction ID.
 * 2. Invoke the existing deletion callback; it refreshes the list once.
 * 3. After the new layout, transform survivors back to old coordinates.
 * 4. Animate only translationY to zero; no resizing or bouncing red placeholders.
 */
internal object LedgerListReflow {
    fun removeAndAnimate(list: ListView, remove: () -> Boolean) {
        val oldPositions = LinkedHashMap<Long, Float>()
        val oldAdapter = list.adapter
        val oldCount = oldAdapter?.count ?: 0
        if (oldAdapter != null) {
            for (index in 0 until list.childCount) {
                val position = list.firstVisiblePosition + index
                if (position in 0 until oldCount) {
                    oldPositions[oldAdapter.getItemId(position)] = list.getChildAt(index).y
                }
            }
        }

        // The ledger mutation stays entirely in the existing caller.
        if (!remove()) return
        if (!ValueAnimator.areAnimatorsEnabled() ||
            !list.isAttachedToWindow ||
            oldPositions.isEmpty() ||
            (list.adapter?.count ?: 0) >= oldCount) return

        val observer = list.viewTreeObserver
        if (!observer.isAlive) return
        val listener = object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (observer.isAlive) observer.removeOnPreDrawListener(this)
                val adapter = list.adapter ?: return true
                for (index in 0 until list.childCount) {
                    val position = list.firstVisiblePosition + index
                    if (position !in 0 until adapter.count) continue
                    val row = list.getChildAt(index)
                    val oldY = oldPositions[adapter.getItemId(position)] ?: continue
                    val distance = oldY - row.top
                    if (abs(distance) < 1f) continue
                    // Retarget a running animation rather than stacking it.
                    row.animate().cancel()
                    row.translationY = distance
                    row.animate().translationY(0f)
                        .setDuration(360L)
                        .setInterpolator(PathInterpolator(.18f, .80f, .24f, 1f))
                        .start()
                }
                return true
            }
        }
        observer.addOnPreDrawListener(listener)
        list.requestLayout()
    }
}
