package dev.lunaxy.fmv

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Direct port of user's FlowLedger ElasticSegmentBar.kt, originally FMV-SEG-RUBBER-001.
 * Single persistent thumb, cubic travel, pulse stretch, vertical squash, recoil.
 * Alterations: standalone local drawable helpers and adjustable motion parameters.
 */
class ElasticSegmentBar(
    context: Context,
    labels: List<String>,
    initialIndex: Int = 0,
    labelSizeSp: Float = 14f,
    verticalInsetDp: Int = 4,
    private val onIndexSelected: (Int) -> Unit
) : FrameLayout(context) {
    var durationMs: Long = 420L
    var maxStretchDp: Int = 28
    var travelBulgeFactor: Float = 0.24f
    var recoilFactor: Float = 0.045f
    var verticalSquash: Float = 0.045f

    private val options = labels.toList()
    private val items = mutableListOf<TextView>()
    private val thumb = View(context)
    private var running: ValueAnimator? = null

    var selectedIndex: Int = initialIndex.coerceIn(0, max(0, options.size - 1))
        private set

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(color: Int, radius: Float, stroke: Int? = null, strokeSize: Int = 0) =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadius = dp(radius.toInt()).toFloat()
            if(stroke != null && strokeSize > 0) setStroke(dp(strokeSize), stroke)
        }

    init {
        require(options.isNotEmpty())
        val pad = dp(4)
        setPadding(pad,dp(verticalInsetDp),pad,dp(verticalInsetDp))
        background=bg(Color.WHITE,22f,Color.parseColor("#E6E3DC"),1)
        clipChildren=false
        clipToPadding=false
        isFocusable=false

        thumb.background=bg(Color.parseColor("#151515"),17f)
        addView(thumb,LayoutParams(1,1))

        val row=LinearLayout(context).apply {
            orientation=LinearLayout.HORIZONTAL
            gravity=Gravity.CENTER_VERTICAL
        }
        options.forEachIndexed { index, label ->
            val chip=TextView(context).apply {
                text=label
                textSize=labelSizeSp
                gravity=Gravity.CENTER
                includeFontPadding=false
                setOnClickListener { choose(index) }
                isClickable=true
                isFocusable=true
                contentDescription="$label，切换页面"
            }
            items.add(chip)
            row.addView(chip,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.MATCH_PARENT,1f))
        }
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        updateLabelColors()
        post { snapThumb() }
    }

    private fun choose(index: Int) {
        if(index==selectedIndex)return
        setSelectedIndex(index,animate=true)
        onIndexSelected(index)
    }

    fun setSelectedIndex(index: Int, animate: Boolean = true) {
        val next=index.coerceIn(0,options.lastIndex)
        if(next==selectedIndex && !animate)return
        val beforeIndex=selectedIndex
        selectedIndex=next
        if(width<=0 || height<=0){
            updateLabelColors()
            post { snapThumb() }
            return
        }
        if(!animate || !ValueAnimator.areAnimatorsEnabled()){
            running?.cancel()
            snapThumb()
            updateLabelColors()
            return
        }
        val usable=width-paddingLeft-paddingRight
        val slot=usable.toFloat()/options.size
        val targetLeft=slot*next
        val fromLeft=(thumb.left-paddingLeft).toFloat().takeIf { thumb.width>1 } ?: slot*beforeIndex
        val fromWidth=thumb.width.toFloat().takeIf{it>1f} ?: slot
        val fromCenter=fromLeft+fromWidth/2f
        val endCenter=targetLeft+slot/2f
        val travel=endCenter-fromCenter
        val stretch=min(dp(maxStretchDp).toFloat(),abs(travel)*travelBulgeFactor)
        running?.cancel()
        val anim=ValueAnimator.ofFloat(0f,1f).apply {
            duration=durationMs
            interpolator=LinearInterpolator()
            addUpdateListener { frame ->
                val p=frame.animatedFraction
                val ease=1f-(1f-p)*(1f-p)*(1f-p)
                val recoil=sin(2.0*PI*p).toFloat()*(1f-p)*travel*recoilFactor
                val center=fromCenter+travel*ease+recoil
                val bulge=sin(PI*p).toFloat().coerceAtLeast(0f)*stretch
                val currentWidth=fromWidth+(slot-fromWidth)*ease+bulge
                positionThumb(center-currentWidth/2f,currentWidth,
                    1f-verticalSquash*sin(PI*p).toFloat())
                if(p>=.60f)updateLabelColors()
            }
            addListener(object:AnimatorListenerAdapter(){
                private var cancelled=false
                override fun onAnimationCancel(animation:Animator){cancelled=true}
                override fun onAnimationEnd(animation:Animator){
                    if(running===animation){
                        running=null
                        if(!cancelled)snapThumb()
                        updateLabelColors()
                    }
                }
            })
        }
        running=anim
        anim.start()
    }

    private fun positionThumb(left:Float,targetWidth:Float,verticalScale:Float){
        val lp=thumb.layoutParams as LayoutParams
        lp.width=max(1,targetWidth.toInt())
        lp.height=max(1,height-paddingTop-paddingBottom)
        lp.leftMargin=left.toInt()
        lp.topMargin=0
        thumb.layoutParams=lp
        thumb.pivotY=lp.height/2f
        thumb.scaleY=verticalScale
    }

    private fun snapThumb(){
        if(width<=paddingLeft+paddingRight)return
        val slot=(width-paddingLeft-paddingRight).toFloat()/options.size
        positionThumb(slot*selectedIndex,slot,1f)
    }
    private fun updateLabelColors(){
        items.forEachIndexed { i,item ->
            val selected=i==selectedIndex
            item.setTextColor(if(selected) Color.WHITE else Color.parseColor("#777773"))
            item.typeface=if(selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            item.isSelected=selected
        }
    }
    override fun onSizeChanged(w:Int,h:Int,oldw:Int,oldh:Int){
        super.onSizeChanged(w,h,oldw,oldh)
        if(w!=oldw || h!=oldh) post{ if(running==null)snapThumb() }
    }
    override fun onDetachedFromWindow(){
        running?.cancel()
        running=null
        super.onDetachedFromWindow()
    }
}
