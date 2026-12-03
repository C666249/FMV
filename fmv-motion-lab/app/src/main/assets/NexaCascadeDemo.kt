package dev.lunaxy.fmv

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val nexaInk=Color(0xFF24262B)
private val nexaSub=Color(0xFF81858C)
private val nexaLine=Color(0xFFE5E7EB)
private val nexaSurface=Color(0xFFFFFFFF)

/**
 * Compose interpretation of Nexa's original checklist:
 * ui/todo.html lines 740-775 and 6763-6843.
 *
 * - Arrow rotates 180 degrees with spring response.
 * - Nest opens by actual clipping height, no "hidden blank card" on collapse.
 * - Children arrive in order and collapse in reverse, preserving continuity
 *   on rapid taps (LaunchedEffect cancellation retains the current visible count).
 * - Zero character glyphs for arrows. Vector chevrons only.
 */
@Composable
fun NexaCascadeDemo(onDetent:()->Unit,tree:Boolean=false) {
    var group by remember(tree){mutableIntStateOf(0)}
    var count by remember(tree){mutableIntStateOf(3)}
    val content=if(tree)
        listOf("源文件","动画模块","导出工具")
    else
        listOf("弹簧设置","缓动曲线","触觉反馈")
    LaunchedEffect(group,tree) {
        val target=if(group>=0)3 else 0
        if(target>count) {
            while(count<target) { delay(80);count++ }
        } else {
            while(count>target) { delay(55);count-- }
        }
    }
    Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Surface(shape=RoundedCornerShape(18.dp),color=nexaSurface,
            border=BorderStroke(1.dp,nexaLine)) {
            Column(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=7.dp)) {
                Row(Modifier.fillMaxWidth().height(45.dp).clickable {
                    group=if(group>=0)-1 else 0
                    onDetent()
                },verticalAlignment=Alignment.CenterVertically) {
                    FmvLineIcon(if(tree)"folder" else "sliders",Modifier.size(18.dp),nexaInk)
                    Spacer(Modifier.width(11.dp))
                    Text(if(tree)"Motion Library" else "Physics Controls",
                        fontSize=13.sp,color=nexaInk,modifier=Modifier.weight(1f))
                    Text(if(group>=0)"03" else "00",fontSize=10.sp,color=nexaSub)
                    Spacer(Modifier.width(9.dp))
                    FmvChevron(group>=0)
                }
                AnimatedVisibility(
                    visible=count>0,
                    enter=expandVertically(animationSpec=tween(350,easing=FastOutSlowInEasing),expandFrom=Alignment.Top)+fadeIn(tween(180)),
                    exit=shrinkVertically(animationSpec=tween(245,easing=FastOutSlowInEasing),shrinkTowards=Alignment.Top)
                ) {
                    Column(Modifier.fillMaxWidth().padding(start=28.dp,bottom=5.dp),
                        verticalArrangement=Arrangement.spacedBy(1.dp)) {
                        content.forEachIndexed { index,text ->
                            AnimatedVisibility(
                                visible=index<count,
                                enter=expandVertically(animationSpec=tween(260,easing=FastOutSlowInEasing))
                                    +fadeIn(tween(220)),
                                exit=shrinkVertically(animationSpec=tween(200,easing=FastOutSlowInEasing))
                                    +fadeOut(tween(100))
                            ) {
                                Column {
                                    HorizontalDivider(color=nexaLine,thickness=.7.dp)
                                    Row(Modifier.fillMaxWidth().height(33.dp).clickable {
                                        if(tree && index==1){
                                            group=if(group==1)0 else 1
                                        } else if(!tree) {
                                            group=index
                                        }
                                        onDetent()
                                    },verticalAlignment=Alignment.CenterVertically) {
                                        Box(Modifier.width(3.dp).height(13.dp)
                                            .background(Color(0xFFC5CBD5),RoundedCornerShape(2.dp)))
                                        Spacer(Modifier.width(10.dp))
                                        Text(text,color=nexaInk,fontSize=12.sp,modifier=Modifier.weight(1f))
                                        if(tree && index==1) {
                                            FmvChevron(group==1,Modifier.size(15.dp))
                                        } else FmvLineIcon("right",Modifier.size(14.dp),nexaSub)
                                    }
                                    if(tree && index==1) {
                                        AnimatedVisibility(
                                            visible=group==1,
                                            enter=expandVertically(tween(260))+fadeIn(tween(130)),
                                            exit=shrinkVertically(tween(210))
                                        ) {
                                            Column(Modifier.padding(start=18.dp,bottom=5.dp),
                                                verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                                Text("ElasticSegmentBar.kt",fontSize=10.sp,color=nexaSub)
                                                Text("MotionDemos.kt",fontSize=10.sp,color=nexaSub)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Text("Nexa · 分层展开 / 反向收起 / 箭头弹簧旋转",
            fontSize=10.sp,color=nexaSub,modifier=Modifier.padding(start=3.dp))
    }
}
