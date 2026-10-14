package com.monkeys.flowledger

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun roundedBg(color: Int, radiusDp: Float, context: Context, strokeColor: Int? = null, strokeWidthDp: Int = 0): GradientDrawable {
    return GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(color)
        cornerRadius = context.dp(radiusDp.toInt()).toFloat()
        if (strokeColor != null && strokeWidthDp > 0) setStroke(context.dp(strokeWidthDp), strokeColor)
    }
}

fun Context.text(
    value: String,
    sizeSp: Float,
    color: Int = Color.parseColor("#111111"),
    bold: Boolean = false,
    gravityValue: Int = Gravity.START
): TextView = TextView(this).apply {
    text = value
    textSize = sizeSp
    setTextColor(color)
    gravity = gravityValue
    includeFontPadding = false
    typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
}

fun vertical(context: Context): LinearLayout = LinearLayout(context).apply {
    orientation = LinearLayout.VERTICAL
}

fun horizontal(context: Context): LinearLayout = LinearLayout(context).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
}

fun View.setMargins(left: Int, top: Int, right: Int, bottom: Int) {
    val p = layoutParams as? LinearLayout.LayoutParams ?: return
    p.setMargins(left, top, right, bottom)
    layoutParams = p
}
