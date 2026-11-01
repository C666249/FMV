package dev.lunaxy.fmv

/**
 * Outputs editable, real Kotlin/Compose samples rather than screenshots or pseudo code.
 * The samples intentionally avoid app-local theme dependencies and can be pasted into
 * a project that already depends on androidx.compose foundation + animation.
 */
object CodeTemplates {
    private val imports = """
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
            2 -> jelly.replace("STIFFNESS",s.stiffness.toInt().toString())
                .replace("DAMPING",s.damping.toString())
                .replace("STRETCH",s.tabStretch.toString())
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
/** One shared capsule — animated position can be interrupted by another tap. */
@Composable
fun FmvJellyTabs() {
    val labels=listOf("Home","Explore","Settings")
    var selected by remember { mutableIntStateOf(0) }
    val x by animateFloatAsState(
        targetValue=selected.toFloat(),
        animationSpec=spring(dampingRatio=DAMPINGf,stiffness=STIFFNESSf),
        label="jelly"
    )
    Box(Modifier.fillMaxWidth().height(66.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(Color(0xFF292C31))) {
        Canvas(Modifier.matchParentSize()) {
            val segment=size.width/labels.size
            val fraction=abs(x-x.roundToInt().toFloat()).coerceIn(0f,1f)
            val stretch=STRETCHf.dp.toPx()*sin(fraction*PI.toFloat())
            val pad=6.dp.toPx()
            drawRoundRect(
                color=Color(0xFFD9AE89),
                topLeft=Offset(x.coerceIn(0f,2f)*segment+pad-stretch/2,pad),
                size=Size(segment-2*pad+stretch,size.height-2*pad),
                cornerRadius=CornerRadius(16.dp.toPx())
            )
        }
        Row(Modifier.fillMaxSize()) {
            labels.forEachIndexed { index,name ->
                Box(Modifier.weight(1f).fillMaxHeight().clickable { selected=index },
                    contentAlignment=Alignment.Center) {
                    Text(name,color=if(index==selected) Color.Black else Color.White)
                }
            }
        }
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
