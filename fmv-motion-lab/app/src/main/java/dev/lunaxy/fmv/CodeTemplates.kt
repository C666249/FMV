package dev.lunaxy.fmv

/**
 * Outputs editable, real Kotlin/Compose samples rather than screenshots or pseudo code.
 * The samples intentionally avoid app-local theme dependencies and can be pasted into
 * a project that already depends on androidx.compose foundation + animation.
 */
object CodeTemplates {
    private val imports = """
import android.animation.*
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import kotlin.math.*
    """.trimIndent()

    fun generate(preset: Int, s: MotionSettings): String {
        val intro = "// FMV Motion Lab | Native Kotlin / Jetpack Compose\n" +
            "// Copy into your Compose project's package; dependencies: foundation, animation, material3.\n" +
            "// All values are adjustable; colors and layout are intentionally self-contained.\n\n"
        val code = when (preset) {
            0 -> rubber.replace("STIFFNESS",s.stiffness.toInt().toString())
                .replace("DAMPING",s.damping.toString())
                .replace("RESISTANCE",s.resistance.toString())
            1 -> flight.replace("FLIGHT_MS",s.flightMs.toInt().toString())
                .replace("FLIGHT_DEG",s.flightDegrees.toString())
            2 -> jelly.replace("TAB_DURATION",s.tabDurationMs.toLong().toString()+"L")
                .replace("TAB_STRETCH",s.tabStretch.toInt().toString())
                .replace("TAB_RECOIL",s.tabRecoil.toString())
            else -> ripple.replace("RIPPLE_MS",s.rippleMs.toInt().toString())
        }
        return intro + imports + "\n\n" + code.trimIndent() + "\n"
    }

    private val rubber = """
/** Two-stage rubber resistance, adapted from FMV 3.1 motion geometry. */
@Composable
fun FmvRubberCard() {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var travel by remember { mutableFloatStateOf(0f) }
    val stiffness = STIFFNESSf
    val damping = DAMPINGf
    val resistance = RESISTANCEf

    BoxWithConstraints(Modifier.fillMaxWidth().height(108.dp)) {
        val density = LocalDensity.current
        val width = with(density) { maxWidth.toPx() }
        val recover: () -> Unit = {
            travel = 0f
            scope.launch {
                offset.animateTo(0f, spring(dampingRatio=damping,stiffness=stiffness))
            }
        }
        Box(Modifier.fillMaxSize()
            .background(Color(0xFF693F43),RoundedCornerShape(18.dp)),
            contentAlignment=Alignment.CenterEnd) {
            Text("← EDIT / DELETE",color=Color.White,modifier=Modifier.padding(14.dp))
        }
        Box(Modifier.fillMaxSize()
            .offset { IntOffset(offset.value.roundToInt(),0) }
            .clip(RoundedCornerShape(18.dp)).background(Color(0xFFF1ECE6))
            .pointerInput(resistance,stiffness,damping) {
                detectDragGestures(
                    onDragStart={scope.launch {offset.stop()}},
                    onDragCancel=recover,
                    onDragEnd=recover,
                    onDrag={change,amount->
                        change.consume()
                        travel=(travel-amount.x).coerceAtLeast(0f)
                        val knee=width*.17f
                        val cap=width*.34f
                        val base=knee*.81f
                        val x=if(travel<=knee) travel*.81f
                            else base+(cap-base)*(1f-exp(-(travel-knee)*resistance/max(1f,cap-base)))
                        scope.launch {offset.snapTo(-x.coerceIn(0f,cap))}
                    }
                )
            },contentAlignment=Alignment.CenterStart) {
            Text("DRAG ME ←",color=Color(0xFF252925),
                fontWeight=FontWeight.Bold,modifier=Modifier.padding(20.dp))
        }
    }
}
    """.trimIndent()

    private val flight = """
/** Call onRemoved after the outgoing flight completes; parent removes the item. */
@Composable
fun FmvFlightCard(onRemoved:()->Unit) {
    val scope=rememberCoroutineScope()
    val x=remember { Animatable(0f) }
    val phase=remember { Animatable(0f) }
    var flying by remember { mutableStateOf(false) }
    val threshold=with(LocalDensity.current){72.dp.toPx()}
    val durationMs=FLIGHT_MS
    val degrees=FLIGHT_DEGf
    Box(Modifier.fillMaxWidth().height(78.dp)
        .graphicsLayer {
            translationX=x.value-phase.value*size.width*1.2f
            translationY=-phase.value*size.height*.9f
            rotationZ=phase.value*degrees
            alpha=1f-phase.value
            scaleX=1f-phase.value*.18f
            scaleY=1f-phase.value*.18f
        }
        .clip(RoundedCornerShape(18.dp))
        .background(Color(0xFFF1ECE6))
        .pointerInput(durationMs,degrees) {
            detectDragGestures(
                onDragCancel={if(!flying) scope.launch{x.animateTo(0f,spring())}},
                onDragEnd={
                    if(!flying) {
                        if(x.value < -threshold) {
                            flying=true
                            scope.launch {
                                phase.animateTo(1f,tween(durationMs,easing=FastOutSlowInEasing))
                                onRemoved()
                            }
                        } else scope.launch { x.animateTo(0f,spring()) }
                    }
                },
                onDrag={change,amount->
                    change.consume()
                    if(!flying)scope.launch {x.snapTo((x.value+amount.x).coerceIn(-380f,0f))}
                }
            )
        },contentAlignment=Alignment.CenterStart) {
        Text("SWIPE LEFT TO DELETE",color=Color(0xFF252925),
            fontWeight=FontWeight.Bold,modifier=Modifier.padding(18.dp))
    }
}
    """.trimIndent()

    private val jelly = """
/** Original FlowLedger elastic segmented control embedded via Compose AndroidView. */
@Composable
fun FmvJellyTabs() {
    var selected by remember { mutableIntStateOf(0) }
    AndroidView(
        factory = { context ->
            ElasticSegmentBar(
                context = context,
                labels = listOf("首页", "统计", "设置"),
                initialIndex = selected,
                labelSizeSp = 14f,
                verticalInsetDp = 7,
                onIndexSelected = { selected = it }
            ).also {
                it.durationMs = TAB_DURATION
                it.maxStretchDp = TAB_STRETCH
                it.recoilFactor = TAB_RECOILf
            }
        },
        update = { view ->
            view.durationMs = TAB_DURATION
            view.maxStretchDp = TAB_STRETCH
            view.recoilFactor = TAB_RECOILf
            if (view.selectedIndex != selected) view.setSelectedIndex(selected, animate = true)
        },
        modifier = Modifier.fillMaxWidth().height(68.dp)
    )
}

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
                contentDescription="${'，切换页面"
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

    """.trimIndent()

    private val ripple = """
/** Reveals a second screen from exactly the user's tap location. */
@Composable
fun FmvRippleReveal() {
    var page by remember { mutableIntStateOf(0) }
    var next by remember { mutableIntStateOf(1) }
    var showing by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val reveal=remember { Animatable(0f) }
    val scope=rememberCoroutineScope()
    Box(Modifier.fillMaxWidth().height(240.dp)
        .clip(RoundedCornerShape(18.dp))
        .pointerInput(Unit) {
            detectTapGestures { tap ->
                if(!showing) {
                    origin=tap
                    next=1-page
                    showing=true
                    scope.launch {
                        reveal.snapTo(0f)
                        reveal.animateTo(1f,tween(RIPPLE_MS,easing=FastOutSlowInEasing))
                        page=next
                        showing=false
                    }
                }
            }
        }) {
        FmvRipplePage(page)
        if(showing) {
            Box(Modifier.matchParentSize().drawWithContent {
                val radius=hypot(
                    max(origin.x,size.width-origin.x),
                    max(origin.y,size.height-origin.y)
                )*reveal.value
                val path=Path().apply {
                    addOval(Rect(origin.x-radius,origin.y-radius,origin.x+radius,origin.y+radius))
                }
                drawContext.canvas.save()
                drawContext.canvas.clipPath(path)
                drawContent()
                drawContext.canvas.restore()
            }) { FmvRipplePage(next) }
        }
    }
}

@Composable
private fun FmvRipplePage(index:Int) {
    Box(Modifier.fillMaxSize().background(
        if(index==0) Color(0xFF365A54) else Color(0xFFAA8067)
    ),contentAlignment=Alignment.Center) {
        Text(if(index==0)"Tap to reveal" else "New page",color=Color.White)
    }
}
    """.trimIndent()
}
}label，切换页面"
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

    """.trimIndent()

    private val ripple = """
/** Reveals a second screen from exactly the user's tap location. */
@Composable
fun FmvRippleReveal() {
    var page by remember { mutableIntStateOf(0) }
    var next by remember { mutableIntStateOf(1) }
    var showing by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val reveal=remember { Animatable(0f) }
    val scope=rememberCoroutineScope()
    Box(Modifier.fillMaxWidth().height(240.dp)
        .clip(RoundedCornerShape(18.dp))
        .pointerInput(Unit) {
            detectTapGestures { tap ->
                if(!showing) {
                    origin=tap
                    next=1-page
                    showing=true
                    scope.launch {
                        reveal.snapTo(0f)
                        reveal.animateTo(1f,tween(RIPPLE_MS,easing=FastOutSlowInEasing))
                        page=next
                        showing=false
                    }
                }
            }
        }) {
        FmvRipplePage(page)
        if(showing) {
            Box(Modifier.matchParentSize().drawWithContent {
                val radius=hypot(
                    max(origin.x,size.width-origin.x),
                    max(origin.y,size.height-origin.y)
                )*reveal.value
                val path=Path().apply {
                    addOval(Rect(origin.x-radius,origin.y-radius,origin.x+radius,origin.y+radius))
                }
                drawContext.canvas.save()
                drawContext.canvas.clipPath(path)
                drawContent()
                drawContext.canvas.restore()
            }) { FmvRipplePage(next) }
        }
    }
}

@Composable
private fun FmvRipplePage(index:Int) {
    Box(Modifier.fillMaxSize().background(
        if(index==0) Color(0xFF365A54) else Color(0xFFAA8067)
    ),contentAlignment=Alignment.Center) {
        Text(if(index==0)"Tap to reveal" else "New page",color=Color.White)
    }
}
    """.trimIndent()
}
