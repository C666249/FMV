package dev.lunaxy.fmv

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.*

/**
 * Hourglass Liquid Tabs — fluid transfer, not a translated selection pill.
 * Five soft outlined vessels remain gently connected by narrow necks.
 * Touch drains the source, stretches a narrow thread, and fills the destination.
 * Interrupted taps resume from the closest endpoint without a flashing reset.
 */
@Composable
fun HourglassLiquidTabs(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Int = 530
) {
    var from by remember { mutableIntStateOf(selected) }
    var toward by remember { mutableIntStateOf(selected) }
    val progress = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(selected, labels.size) {
        val next = selected.coerceIn(0, labels.lastIndex)
        if (next == toward && progress.value >= .999f) return@LaunchedEffect
        // Close the old motion at its closest occupied vessel before retargeting.
        val nextFrom = if(progress.value >= .55f) toward else from
        progress.stop()
        from = nextFrom
        toward = next
        progress.snapTo(0f)
        if(from == toward || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(1f,tween(durationMs.coerceIn(120,1400), easing=FastOutSlowInEasing))
        }
        from = toward
    }

    Box(modifier.height(58.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val n = labels.size.coerceAtLeast(1)
            val segment = size.width / n
            val vPad = 4.dp.toPx()
            val gap = 3.dp.toPx()
            val h = size.height - 2*vPad
            val r = h / 2
            val base = Color(0xFFF1F2F4)
            val edge = Color(0xFFE2E3E8)
            val ink = Color(0xFF222329)
            val centerY = size.height / 2f
            for (i in 0 until n-1) {
                val right = (i+1)*segment-gap
                val left = (i+1)*segment+gap
                drawLine(edge,Offset(right,centerY),Offset(left,centerY),strokeWidth=5.dp.toPx())
            }
            for (i in 0 until n) {
                val x = i*segment+gap
                val w = segment - gap*2
                drawRoundRect(base, topLeft=Offset(x,vPad),size=Size(w,h),cornerRadius=CornerRadius(r))
                drawRoundRect(edge, topLeft=Offset(x,vPad),size=Size(w,h),cornerRadius=CornerRadius(r),style=androidx.compose.ui.graphics.drawscope.Stroke(width=0.65.dp.toPx()))
            }
            val p=progress.value.coerceIn(0f,1f)
            if(from==toward || p>=.999f) {
                drawRoundRect(ink,topLeft=Offset(toward*segment+gap,vPad),size=Size(segment-2*gap,h),cornerRadius=CornerRadius(r))
            } else {
                val sourceCenter = (from + .5f)*segment
                val targetCenter = (toward + .5f)*segment
                val distance = targetCenter-sourceCenter
                val flowX=sourceCenter+distance*p
                val pulse = sin(PI.toFloat()*p).coerceAtLeast(0f)
                val sourceAlpha=((1f-p)*1.45f).coerceIn(0f,1f)
                val targetAlpha=(p*1.45f).coerceIn(0f,1f)
                if(sourceAlpha>0f) drawRoundRect(
                    ink.copy(alpha=sourceAlpha),
                    topLeft=Offset(from*segment+gap,vPad),size=Size(segment-2*gap,h),
                    cornerRadius=CornerRadius(r)
                )
                if(targetAlpha>0f) drawRoundRect(
                    ink.copy(alpha=targetAlpha),
                    topLeft=Offset(toward*segment+gap,vPad),size=Size(segment-2*gap,h),
                    cornerRadius=CornerRadius(r)
                )
                val sign=if(distance>=0f)1f else -1f
                val startX=sourceCenter+sign*(segment*.28f)
                val endX=targetCenter-sign*(segment*.28f)
                val neck=(2.8f+2.1f*pulse).dp.toPx()
                val path=Path().apply {
                    moveTo(startX,centerY-neck)
                    cubicTo(startX+distance*.23f,centerY-neck*1.8f,
                        endX-distance*.23f,centerY-neck*.55f,endX,centerY-neck)
                    lineTo(endX,centerY+neck)
                    cubicTo(endX-distance*.23f,centerY+neck*.55f,
                        startX+distance*.23f,centerY+neck*1.8f,startX,centerY+neck)
                    close()
                }
                drawPath(path, ink.copy(alpha=(pulse*1.1f).coerceIn(0f,.93f)))
                // Narrow connecting neck flanked by a swelling drop.
                drawCircle(ink.copy(alpha=pulse.coerceIn(0f,.95f)),
                    radius=(r*.25f+r*.19f*pulse),center=Offset(flowX,centerY))
            }
        }
        Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically) {
            labels.forEachIndexed { i,title ->
                val foreground = if (progress.value >= .55f) toward else from
                Box(
                    Modifier.weight(1f).fillMaxHeight().clickable { if(i!=selected) onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(title,fontSize=12.sp,maxLines=1,textAlign=TextAlign.Center,
                        fontWeight=if(i==foreground)FontWeight.SemiBold else FontWeight.Medium,
                        color=if(i==foreground)Color.White else Color(0xFF777A82))
                }
            }
        }
    }
}


/**
 * Ribbon Glide — the restrained, line-based FMV navigation chosen in v1.3.
 * A single ink ribbon stretches from its leading edge and the trailing edge
 * catches up after a short delay. No filled capsule or long liquid bridge.
 * Interrupting the motion retargets both edges from their current position.
 */
@Composable
fun RibbonGlideTabs(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Int = 450
) {
    if (labels.isEmpty()) return
    val index = selected.coerceIn(0, labels.lastIndex)
    val leading = remember { Animatable(index.toFloat() + .16f) }
    val trailing = remember { Animatable(index.toFloat() + .84f) }
    val reduceMotion = !android.animation.ValueAnimator.areAnimatorsEnabled()
    LaunchedEffect(index, labels.size, durationMs, reduceMotion) {
        val a = index + .16f
        val b = index + .84f
        if (reduceMotion) {
            leading.snapTo(a)
            trailing.snapTo(b)
        } else {
            val goRight = a > (leading.value + trailing.value) / 2f
            kotlinx.coroutines.coroutineScope {
                val rapid = durationMs.coerceIn(180,850)
                val tailDelay = (rapid * .15f).toInt()
                if(goRight) {
                    launch { trailing.animateTo(b, tween(rapid, easing=FastOutSlowInEasing)) }
                    launch {
                        kotlinx.coroutines.delay(tailDelay.toLong())
                        leading.animateTo(a, tween((rapid-tailDelay).coerceAtLeast(1), easing=FastOutSlowInEasing))
                    }
                } else {
                    launch { leading.animateTo(a, tween(rapid, easing=FastOutSlowInEasing)) }
                    launch {
                        kotlinx.coroutines.delay(tailDelay.toLong())
                        trailing.animateTo(b, tween((rapid-tailDelay).coerceAtLeast(1), easing=FastOutSlowInEasing))
                    }
                }
            }
        }
    }
    Box(modifier.height(54.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val n=labels.size
            val itemW=size.width/n
            val padding=2.dp.toPx()
            val top=4.dp.toPx()
            val height=size.height-2*top
            val corner=height/2f
            drawRoundRect(
                color=Color(0xFFF4F4EF),
                topLeft=Offset(0f,top),
                size=Size(size.width,height),
                cornerRadius=CornerRadius(corner)
            )
            for (i in 1 until n) {
                val cx=i*itemW
                drawLine(
                    color=Color(0xFFE0E3DD),
                    start=Offset(cx,top+height*.24f),
                    end=Offset(cx,top+height*.76f),
                    strokeWidth=.75.dp.toPx()
                )
            }
            val x1=leading.value*itemW
            val x2=trailing.value*itemW
            val left=min(x1,x2)
            val width=max(3.dp.toPx(),abs(x2-x1))
            drawRoundRect(
                color=Color(0xFF292C2A),
                topLeft=Offset(left,size.height-12.dp.toPx()),
                size=Size(width,3.5.dp.toPx()),
                cornerRadius=CornerRadius(2.dp.toPx())
            )
        }
        Row(Modifier.fillMaxSize(), verticalAlignment=Alignment.CenterVertically) {
            labels.forEachIndexed { i,label ->
                Box(Modifier.weight(1f).fillMaxHeight().clickable(
                    interactionSource=remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication=null
                ) {
                    if(i != index) onSelect(i)
                }, contentAlignment=Alignment.Center) {
                    Text(
                        label,
                        fontSize=12.sp,
                        maxLines=1,
                        fontWeight=if(i==index) FontWeight.SemiBold else FontWeight.Medium,
                        color=if(i==index) Color(0xFF292C2A) else Color(0xFF818781),
                        textAlign=TextAlign.Center
                    )
                }
            }
        }
    }
}
