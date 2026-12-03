package dev.lunaxy.fmv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val nexInk = Color(0xFF282B2A)
private val nexStroke = Color(0xFFACB3AC)

/** Hand-drawn vector chevron. Character arrows must not be used as icons. */
@Composable
fun NexaChevron(open: Boolean, modifier: Modifier = Modifier, color: Color = nexInk) {
    val rotation by animateFloatAsState(
        targetValue = if(open) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = .68f),
        label = "nexa-chevron-rotation"
    )
    Canvas(modifier.size(20.dp).graphicsLayer { rotationZ = rotation }) {
        val stroke = 1.75.dp.toPx()
        val path = Path().apply {
            moveTo(size.width * .24f, size.height * .40f)
            lineTo(size.width * .50f, size.height * .64f)
            lineTo(size.width * .76f, size.height * .40f)
        }
        drawPath(path, color, style = Stroke(width = stroke))
    }
}

/** Local vector set: no Unicode glyphs, arrows, emojis, or font-dependent icons. */
@Composable
fun FmvLineIcon(index: Int, modifier: Modifier = Modifier, color: Color = nexInk) {
    Canvas(modifier.size(25.dp)) {
        val sw = 1.7.dp.toPx()
        val k = index % 8
        if(k==0 || k==4) {
            drawRoundRect(color, Offset(size.width*.17f,size.height*.23f),
                androidx.compose.ui.geometry.Size(size.width*.66f,size.height*.54f),
                androidx.compose.ui.geometry.CornerRadius(size.width*.12f),style=Stroke(sw))
            if(k==4) drawLine(color,Offset(size.width*.30f,size.height*.5f),Offset(size.width*.70f,size.height*.5f),sw)
        } else if(k==1) {
            drawLine(color,Offset(size.width*.24f,size.height*.77f),Offset(size.width*.74f,size.height*.27f),sw)
            drawLine(color,Offset(size.width*.47f,size.height*.27f),Offset(size.width*.74f,size.height*.27f),sw)
            drawLine(color,Offset(size.width*.74f,size.height*.27f),Offset(size.width*.74f,size.height*.54f),sw)
        } else if(k==2) {
            drawCircle(color,size.width*.31f,center=Offset(size.width*.5f,size.height*.5f),style=Stroke(sw))
            drawLine(color,Offset(size.width*.25f,size.height*.5f),Offset(size.width*.75f,size.height*.5f),sw)
        } else if(k==3) {
            drawCircle(color,size.width*.33f,center=Offset(size.width*.5f,size.height*.5f),style=Stroke(sw))
            drawCircle(color,size.width*.14f,center=Offset(size.width*.5f,size.height*.5f),style=Stroke(sw))
        } else if(k==5) {
            for(i in 0..2) drawLine(color,Offset(size.width*.19f,size.height*(.27f+i*.23f)),Offset(size.width*.81f,size.height*(.27f+i*.23f)),sw)
        } else if(k==6) {
            val p=Path().apply {
                moveTo(size.width*.19f,size.height*.75f)
                lineTo(size.width*.19f,size.height*.28f)
                lineTo(size.width*.76f,size.height*.28f)
                lineTo(size.width*.76f,size.height*.75f)
            }
            drawPath(p,color,style=Stroke(sw))
        } else {
            drawLine(color,Offset(size.width*.19f,size.height*.25f),Offset(size.width*.81f,size.height*.75f),sw)
            drawLine(color,Offset(size.width*.81f,size.height*.25f),Offset(size.width*.19f,size.height*.75f),sw)
        }
    }
}

/**
 * Nexa recent-search curtain translated to Compose:
 * parent opens ~500ms; four nested rows enter at 120ms intervals with
 * increasing starting offsets. Close reverses bottom-to-top.
 * A genuine vector chevron spring-rotates without swapping Unicode characters.
 * Source reference: Nexa README v1.0.13 + motion assets (Nexa MIT license).
 */
@Composable
fun NexaCascadeDemo(onDetent: () -> Unit, isTree: Boolean = false) {
    var expanded by remember { mutableStateOf(false) }
    var nested by remember { mutableIntStateOf(-1) }
    val reduced = !android.animation.ValueAnimator.areAnimatorsEnabled()
    val names = if(isTree) listOf("项目文件", "动效组件", "实验配置", "构建记录")
                else listOf("属性", "物理参数", "触觉反馈", "完成状态")
    val entries = if(isTree) listOf("README.md","MotionDemos.kt","Settings.kt","CHANGELOG.md")
                  else listOf("动效时长与曲线","刚度与阻尼参数","落点轻触反馈","展开状态同步")
    val openSpec = if(reduced) 1 else 500
    Column(
        Modifier.fillMaxWidth().background(Color(0xFFFFFEFC), RoundedCornerShape(20.dp))
            .border(1.dp,Color(0xFFE5E5DF),RoundedCornerShape(20.dp))
            .padding(horizontal=15.dp,vertical=12.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().height(46.dp).clickable(
                interactionSource=remember { MutableInteractionSource() }, indication=null
            ) {
                expanded=!expanded;onDetent()
            },
            verticalAlignment=Alignment.CenterVertically
        ) {
            Text(if(isTree)"源文件树" else "逐级展开",fontSize=14.sp,fontWeight=FontWeight.SemiBold,
                color=nexInk,modifier=Modifier.weight(1f))
            NexaChevron(open=expanded)
        }
        AnimatedVisibility(
            visible=expanded,
            enter=expandVertically(tween(openSpec))+fadeIn(tween(if(reduced) 1 else 350)),
            exit=shrinkVertically(tween(if(reduced) 1 else 570))+fadeOut(tween(if(reduced) 1 else 470))
        ) {
            Column(verticalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.padding(bottom=2.dp)) {
                names.forEachIndexed { i,name ->
                    val delay=if(reduced) 0 else i*120
                    val closing=if(reduced) 0 else (names.lastIndex-i)*115
                    var revealed by remember { mutableStateOf(false) }
                    LaunchedEffect(expanded) {
                        if(expanded) { kotlinx.coroutines.delay(delay.toLong()); revealed=true }
                        else { kotlinx.coroutines.delay(closing.toLong());revealed=false }
                    }
                    AnimatedVisibility(
                        visible=revealed,
                        enter=slideInVertically(tween(if(reduced) 1 else 420)){ height->height/3+i*4 }+
                            fadeIn(tween(if(reduced) 1 else 320)),
                        exit=slideOutVertically(tween(if(reduced) 1 else 220)){height->height/4}+
                            fadeOut(tween(if(reduced) 1 else 180))
                    ) {
                        Column(
                            Modifier.fillMaxWidth().background(Color(0xFFF5F5F1),RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                Modifier.fillMaxWidth().clickable(
                                    interactionSource=remember { MutableInteractionSource() },indication=null
                                ){ nested=if(nested==i)-1 else i;onDetent() }.padding(12.dp),
                                verticalAlignment=Alignment.CenterVertically
                            ) {
                                FmvLineIcon(i,Modifier.size(17.dp),nexStroke)
                                Spacer(Modifier.width(10.dp))
                                Text(name,fontSize=12.sp,color=nexInk,modifier=Modifier.weight(1f))
                                NexaChevron(open=nested==i,modifier=Modifier.size(17.dp),color=nexStroke)
                            }
                            AnimatedVisibility(
                                visible=nested==i,
                                enter=expandVertically(tween(250))+fadeIn(tween(180)),
                                exit=shrinkVertically(tween(220))+fadeOut(tween(150))
                            ) {
                                Text(entries[i],fontSize=11.sp,color=Color(0xFF757B75),
                                    modifier=Modifier.padding(start=39.dp,end=13.dp,bottom=12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
