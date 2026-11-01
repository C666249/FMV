package dev.lunaxy.fmv

import androidx.compose.animation.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import kotlin.math.*

/**
 * Native port of FMV's behavioral semantics, NOT a WebView/CSS animation.
 * All four previews are live Compose interactions.
 */
@Composable
fun MotionStage(preset: Int, settings: MotionSettings, onDetent: () -> Unit) {
    when (preset) {
        0 -> RubberDemo(settings, onDetent)
        1 -> FlightDemo(settings, onDetent)
        2 -> JellyDemo(settings, onDetent)
        else -> RippleDemo(settings, onDetent)
    }
}

private fun elasticOffset(fingerTravel:Float,width:Float,resistance:Float):Float {
    val knee=width*0.17f
    val cap=width*0.34f
    val base=knee*0.81f
    val x=fingerTravel.coerceAtLeast(0f)
    val mapped=if(x<=knee) x*0.81f
        else base+(cap-base)*(1f-exp(-(x-knee)*resistance / max(1f,cap-base)))
    return mapped.coerceIn(0f,cap)
}

@Composable
private fun RubberDemo(settings:MotionSettings,onDetent:()->Unit) {
    val scope=rememberCoroutineScope()
    val pos=remember { Animatable(0f) }
    var travel by remember { mutableFloatStateOf(0f) }
    var stage by remember { mutableIntStateOf(0) }
    BoxWithConstraints(modifier=Modifier.fillMaxSize()) {
        val density=LocalDensity.current
        val width=with(density){ maxWidth.toPx() }
        val restore:()->Unit = {
            stage=0; travel=0f
            scope.launch {
                pos.animateTo(0f,if(settings.reducedMotion) snap() else spring(
                    dampingRatio=settings.damping.coerceIn(.2f,1.5f),
                    stiffness=settings.stiffness))
            }
        }
        Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.Center) {
            Text("将卡片向左拖动",fontSize=12.sp,color=LabMuted,modifier=Modifier.padding(bottom=12.dp))
            Box(Modifier.fillMaxWidth().height(102.dp)) {
                Box(Modifier.fillMaxSize().background(Color(0xFF463037),RoundedCornerShape(17.dp)),
                    contentAlignment=Alignment.CenterEnd) {
                    Text(if(stage==2)"释放 · DELETE" else "EDIT  ←",
                        modifier=Modifier.padding(end=16.dp),
                        color=Color(0xFFFFC3B3),fontWeight=FontWeight.Bold,fontSize=12.sp)
                }
                Row(
                    Modifier.fillMaxSize()
                        .graphicsLayer { translationX=pos.value }
                        .clip(RoundedCornerShape(17.dp))
                        .background(Color(0xFFF0ECE5))
                        .pointerInput(settings.resistance,settings.stiffness,settings.damping,settings.reducedMotion,width) {
                            detectDragGestures(
                                onDragStart={ scope.launch { pos.stop() } },
                                onDragCancel=restore,
                                onDragEnd=restore,
                                onDrag={change,amount->
                                    change.consume()
                                    travel=(travel-amount.x).coerceAtLeast(0f)
                                    val next=-elasticOffset(travel,width,settings.resistance)
                                    scope.launch { pos.snapTo(next) }
                                    val nextStage=when{
                                        travel>=max(width*.37f,116.dp.toPx())->2
                                        travel>=max(width*.16f,52.dp.toPx())->1
                                        else->0
                                    }
                                    if(nextStage!=stage){ if(nextStage>stage)onDetent(); stage=nextStage }
                                }
                            )
                        }
                        .padding(horizontal=16.dp),
                    verticalAlignment=Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(54.dp).clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFC48F76)),
                        contentAlignment=Alignment.Center
                    ) { Text("◈",color=Color.White,fontSize=25.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Motion Surface",fontSize=15.sp,fontWeight=FontWeight.Bold,color=Color(0xFF252A28))
                        Text("物理拖动 · Rubber Resistance",fontSize=10.sp,color=Color(0xFF72766F))
                    }
                    Text("←",fontSize=22.sp,color=Color(0xFF515650))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                when(stage){0->"未触发阈值 · 请继续拖动";1->"EDIT  ·  第一档已触发";else->"DELETE  ·  第二档已触发"},
                color=if(stage==0)LabMuted else LabCopper,fontSize=12.sp
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                DemoTag("KNEE 17%")
                DemoTag("CAP 34%")
                DemoTag("SPRING")
            }
        }
    }
}

@Composable
private fun DemoTag(label:String) {
    Surface(color=Color(0xFF2B2E34),shape=RoundedCornerShape(7.dp)) {
        Text(label,color=LabMuted,fontSize=9.sp,modifier=Modifier.padding(horizontal=8.dp,vertical=7.dp))
    }
}

@Composable
private fun FlightDemo(settings:MotionSettings,onDetent:()->Unit) {
    val removed=remember { mutableStateListOf<Int>() }
    Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.Center) {
        Row(modifier=Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text("向左滑过阈值释放",fontSize=11.sp,color=LabMuted,modifier=Modifier.weight(1f))
            TextButton(onClick={removed.clear()}) { Text("↺ 重置",fontSize=11.sp) }
        }
        Spacer(Modifier.height(8.dp))
        val items=listOf("FLOW / DESIGN","MOTION / STATES","LUNAXY / SYSTEM")
        items.forEachIndexed { index,title ->
            key(index) {
                AnimatedVisibility(
                    visible=index !in removed,
                    enter=expandVertically(animationSpec=tween(330)),
                    exit=shrinkVertically(animationSpec=tween(360))+fadeOut(animationSpec=tween(220))
                ) {
                    Column {
                        FlightRow(index,title,settings,onDetent={onDetent()},onRemoved={if(index !in removed) removed.add(index)})
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
        if(removed.size==items.size) {
            Text("全部飞走了 · 点击重置继续体验",color=LabCopper,fontSize=12.sp,
                modifier=Modifier.fillMaxWidth().padding(20.dp),textAlign=TextAlign.Center)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            DemoTag("FLIGHT")
            DemoTag("ROTATE")
            DemoTag("REFLOW")
        }
    }
}

@Composable
private fun FlightRow(index:Int,title:String,settings:MotionSettings,onDetent:()->Unit,onRemoved:()->Unit) {
    val x=remember { Animatable(0f) }
    val progress=remember { Animatable(0f) }
    val scope=rememberCoroutineScope()
    val density=LocalDensity.current
    val threshold=with(density){72.dp.toPx()}
    var flying by remember { mutableStateOf(false) }
    Row(
        modifier=Modifier.fillMaxWidth().height(66.dp)
            .graphicsLayer {
                translationX=x.value-progress.value*size.width*1.25f
                translationY=-progress.value*size.height*.90f
                rotationZ=settings.flightDegrees*progress.value
                scaleX=1f-progress.value*.18f
                scaleY=1f-progress.value*.18f
                alpha=1f-progress.value
            }
            .clip(RoundedCornerShape(15.dp))
            .background(if(index==0) Color(0xFFE9D5C8) else Color(0xFFEEEAE3))
            .pointerInput(settings.flightMs,settings.flightDegrees,settings.stiffness,settings.reducedMotion) {
                detectDragGestures(
                    onDragStart={scope.launch {x.stop()}},
                    onDragCancel={
                        if(!flying) scope.launch {x.animateTo(0f,spring(stiffness=settings.stiffness))}
                    },
                    onDragEnd={
                        if(flying)return@detectDragGestures
                        if(x.value < -threshold) {
                            flying=true
                            onDetent()
                            scope.launch {
                                progress.animateTo(1f,tween(
                                    durationMillis=if(settings.reducedMotion) 1 else settings.flightMs.toInt().coerceAtLeast(1),
                                    easing=FastOutSlowInEasing
                                ))
                                onRemoved()
                            }
                        } else scope.launch {
                            x.animateTo(0f,if(settings.reducedMotion) snap() else spring(stiffness=settings.stiffness))
                        }
                    },
                    onDrag={change,amount->
                        change.consume()
                        if(!flying) scope.launch {x.snapTo((x.value+amount.x).coerceIn(-380f,0f))}
                    }
                )
            }
            .padding(horizontal=15.dp),
        verticalAlignment=Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF35383A)),contentAlignment=Alignment.Center) {
            Text((index+1).toString().padStart(2,'0'),color=LabCopper,fontWeight=FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier=Modifier.weight(1f)) {
            Text(title,color=Color(0xFF2C302C),fontWeight=FontWeight.Bold,fontSize=13.sp)
            Text("Swipe to remove",color=Color(0xFF7B7B75),fontSize=10.sp)
        }
        Text("↖",color=Color(0xFF706D67),fontSize=20.sp)
    }
}

@Composable
private fun JellyDemo(settings:MotionSettings,onDetent:()->Unit) {
    var selected by remember { mutableIntStateOf(0) }
    val animated by animateFloatAsState(
        targetValue=selected.toFloat(),
        animationSpec=if(settings.reducedMotion) snap() else spring(
            dampingRatio=settings.damping.coerceIn(.2f,1.5f),
            stiffness=settings.stiffness),
        label="shared-segment"
    )
    Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.Center) {
        Text("同一个胶囊始终保留对象身份",color=LabMuted,fontSize=12.sp)
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().height(68.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(Color(0xFF313339))) {
            Canvas(Modifier.matchParentSize()) {
                val segment=size.width/3f
                val x=animated.coerceIn(0f,2f)
                val fractional=abs(x-x.roundToInt().toFloat()).coerceIn(0f,1f)
                val stretch=settings.tabStretch.dp.toPx()*sin(fractional*PI.toFloat())
                val padding=6.dp.toPx()
                drawRoundRect(
                    color=LabCopper,
                    topLeft=Offset(x*segment+padding-stretch*.5f,padding),
                    size=Size(segment-2f*padding+stretch,size.height-2f*padding),
                    cornerRadius=CornerRadius(15.dp.toPx(),15.dp.toPx())
                )
            }
            Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically) {
                listOf("主页","探索","设置").forEachIndexed { i,label ->
                    Box(
                        modifier=Modifier.weight(1f).fillMaxHeight().clickable {
                            if(selected!=i){selected=i;onDetent()}
                        },contentAlignment=Alignment.Center
                    ) {
                        Text(label,fontWeight=FontWeight.Bold,color=if(selected==i)LabNight else LabCream,fontSize=13.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("快速连续切换测试弹簧打断与重新定位。",color=LabMuted,fontSize=11.sp,lineHeight=18.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            DemoTag("SHARED PILL")
            DemoTag("SPRING")
            DemoTag("STRETCH")
        }
    }
}

@Composable
private fun RipplePanel(page:Int) {
    val bg=if(page==0) Color(0xFF365A54) else Color(0xFFAA8067)
    Box(Modifier.fillMaxSize().background(bg),contentAlignment=Alignment.Center) {
        Column(horizontalAlignment=Alignment.CenterHorizontally) {
            Text(if(page==0)"01 / MEMORY" else "02 / MOMENT",
                fontSize=10.sp,letterSpacing=2.sp,color=Color.White.copy(alpha=.75f))
            Spacer(Modifier.height(12.dp))
            Text(if(page==0)"发现新的视角" else "让瞬间展开",
                color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("点击画面任意位置",color=Color.White.copy(alpha=.83f),fontSize=12.sp)
        }
    }
}

@Composable
private fun RippleDemo(settings:MotionSettings,onDetent:()->Unit) {
    var page by remember { mutableIntStateOf(0) }
    var incoming by remember { mutableIntStateOf(1) }
    var inFlight by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val progress=remember { Animatable(0f) }
    val scope=rememberCoroutineScope()
    Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.Center) {
        Text("从触摸位置开始揭示下一页",color=LabMuted,fontSize=12.sp)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(188.dp)
            .clip(RoundedCornerShape(15.dp))
            .pointerInput(settings.rippleMs,settings.reducedMotion) {
                detectTapGestures { touch ->
                    if(!inFlight) {
                        origin=touch
                        incoming=1-page
                        inFlight=true
                        onDetent()
                        scope.launch {
                            progress.snapTo(0f)
                            progress.animateTo(
                                1f,
                                tween(if(settings.reducedMotion) 1 else settings.rippleMs.toInt().coerceAtLeast(1),
                                    easing=FastOutSlowInEasing)
                            )
                            page=incoming
                            inFlight=false
                        }
                    }
                }
            }
        ) {
            RipplePanel(page)
            if(inFlight) {
                Box(Modifier.matchParentSize().drawWithContent {
                    val maxR=hypot(
                        max(origin.x,size.width-origin.x),
                        max(origin.y,size.height-origin.y)
                    )
                    val radius=(maxR*progress.value).coerceAtLeast(.1f)
                    val path=Path().apply {
                        addOval(Rect(origin.x-radius,origin.y-radius,origin.x+radius,origin.y+radius))
                    }
                    drawContext.canvas.save()
                    drawContext.canvas.clipPath(path)
                    drawContent()
                    drawContext.canvas.restore()
                }) {
                    RipplePanel(incoming)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            DemoTag("TOUCH ORIGIN")
            DemoTag("CIRCULAR REVEAL")
        }
    }
}
