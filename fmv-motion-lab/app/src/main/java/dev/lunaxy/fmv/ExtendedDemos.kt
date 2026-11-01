package dev.lunaxy.fmv

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.stickyHeader
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import kotlin.math.*

private val dark=Color(0xFF202126)
private val mist=Color(0xFFF0F1F4)
private val muted=Color(0xFF7A7D85)
@Composable private fun Sub(t:String){Text(t,color=muted,fontSize=12.sp)}
@Composable private fun Action(t:String,onClick:()->Unit){
 Button(onClick=onClick,shape=RoundedCornerShape(15.dp),colors=ButtonDefaults.buttonColors(containerColor=dark)){Text(t)}
}
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable fun ExtendedMotionDemo(id:Int,s:MotionSettings,onDetent:()->Unit) {
 var state by remember(id){mutableStateOf(false)}
 var step by remember(id){mutableIntStateOf(0)}
 var amount by remember(id){mutableFloatStateOf(.35f)}
 var count by remember(id){mutableIntStateOf(2)}
 val animated by animateFloatAsState(if(state)1f else 0f,tween(s.flightMs.toInt().coerceAtLeast(1)),label="fmv")
 val scope=rememberCoroutineScope()
 Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){
 when(id){
  4 -> {
   var active by remember{mutableIntStateOf(0)}
   Column {Sub("液体从源头抽离，沿细颈流入目标")
    HourglassLiquidTabs(listOf("概览","活动","洞察"),active,{active=it;onDetent()},Modifier.fillMaxWidth())}
  }
  5 -> {
   val chips=remember { mutableStateListOf("Motion") }
   Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
    listOf(listOf("Motion","Glass"),listOf("Haptics","Layout")).forEach{row->
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach{v->
      Surface(onClick={if(v in chips)chips.remove(v)else chips.add(v);onDetent()},
       color=if(v in chips)dark else Color.White,shape=RoundedCornerShape(100.dp)){
       Text(v,color=if(v in chips)Color.White else dark,modifier=Modifier.padding(12.dp))}
     }}
    }
    Sub("已选择 "+chips.size+" 项")
   }
  }
  6,15,24 -> {
   var show by remember{mutableStateOf(false)}
   Column(horizontalAlignment=Alignment.CenterHorizontally){
    Box {
     Action(when(id){6->"打开选择菜单";15->"长按菜单";else->"运行 / 更多"},{
      if(id!=15){show=true;onDetent()}
     })
     if(id==15)Box(Modifier.matchParentSize().pointerInput(Unit){
      detectTapGestures(onLongPress={show=true;onDetent()})
     })
     DropdownMenu(expanded=show,onDismissRequest={show=false}){
      listOf("编辑","复制","删除").forEach {item->DropdownMenuItem(text={Text(item)},onClick={show=false;onDetent()})}
     }
    }
    Sub(if(id==15)"长按按钮触发" else "选择操作后自动收起")
   }
  }
  7 -> {
   val ctx=LocalContext.current
   var picked by remember{mutableStateOf("选择日期")}
   Action(picked,{
    val cal=java.util.Calendar.getInstance()
    DatePickerDialog(ctx,{_,y,m,d->picked=y.toString()+"/"+(m+1)+"/"+d;onDetent()},
     cal.get(1),cal.get(2),cal.get(5)).show()
   })
  }
  8 -> Row(verticalAlignment=Alignment.CenterVertically){
   Text("实时预览",color=dark,modifier=Modifier.weight(1f))
   Switch(state,{state=it;onDetent()})
  }
  9 -> Column {
   Text("刻度  "+(amount*100).roundToInt().toString(),fontSize=28.sp,color=dark)
   Slider(amount,{amount=it},steps=3,onValueChangeFinished={amount=(amount*4).roundToInt()/4f;onDetent()})
   Sub("0           25           50           75          100")
  }
  10,11 -> Column(verticalArrangement=Arrangement.spacedBy(15.dp)){
   Sub(if(id==10)"确定进度" else "步骤推进")
   LinearProgressIndicator(progress={if(id==10)amount else step/3f},
     modifier=Modifier.fillMaxWidth().height(6.dp),color=dark,trackColor=mist)
   Action(if(id==10)"下一阶段" else "下一步",{
    if(id==10)amount=if(amount>=1f).0f else (amount+.2f).coerceAtMost(1f)
    else step=(step+1)%4
    onDetent()
   })
  }
  12,13 -> Column(verticalArrangement=Arrangement.spacedBy(7.dp)){
   listOf("组件","动画","配置").forEachIndexed{idx,text->
    val isOpen=step==idx
    Column(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(12.dp))
     .clickable{step=if(isOpen)-1 else idx;onDetent()}.padding(12.dp)){
     Text((if(isOpen)"⌄ " else "› ")+text,color=dark,fontSize=13.sp)
     AnimatedVisibility(isOpen){
      Text(if(id==13)"    └── "+text+".kt" else "时长 · 阻尼 · 状态参数",
       fontSize=11.sp,color=muted,modifier=Modifier.padding(top=8.dp))
     }
    }
   }
  }
  14,30 -> {
   val offset=remember{id.let {Animatable(0f)}}
   Box(Modifier.fillMaxWidth().height(80.dp).background(mist,RoundedCornerShape(15.dp)),
    contentAlignment=Alignment.CenterEnd){
    Text(if(id==14)"删除" else "吸附",color=muted,modifier=Modifier.padding(12.dp))
    Box(Modifier.fillMaxSize().graphicsLayer{translationX=offset.value}
     .background(Color.White,RoundedCornerShape(15.dp))
     .pointerInput(s.resistance){
      detectDragGestures(onDrag={ch,d->ch.consume();scope.launch{offset.snapTo(
       (offset.value+d.x*s.resistance).coerceIn(-165f,165f))}},
       onDragEnd={scope.launch{offset.animateTo(0f,spring(stiffness=s.stiffness))};onDetent()})
     },contentAlignment=Alignment.Center){Text(if(id==14)"← 拖拽操作" else "↔ 磁吸跟随")}
   }
  }
  16 -> {
   val items=remember{mutableStateListOf("Motion","Surface","Feedback")}
   Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
    Sub("长按并拖动右侧 ≡ 重排")
    items.toList().forEach{v->
     var drag by remember{mutableFloatStateOf(0f)}
     Row(Modifier.fillMaxWidth().height(46.dp).background(Color.White,RoundedCornerShape(11.dp))
      .pointerInput(v){detectDragGestures(onDrag={change,d->
       change.consume();drag+=d.y
       if(abs(drag)>65f){
        val i=items.indexOf(v);val j=(i+if(drag>0)1 else -1).coerceIn(0,items.lastIndex)
        if(i!=j){items.removeAt(i);items.add(j,v);onDetent()};drag=0f
       }
      },onDragEnd={drag=0f})}.padding(horizontal=13.dp),
      verticalAlignment=Alignment.CenterVertically){
      Text(v,modifier=Modifier.weight(1f),fontSize=13.sp,color=dark);Text("≡",fontSize=22.sp,color=muted)
     }
    }
   }
  }
  17 -> {
   val pulse=rememberInfiniteTransition(label="loading")
   val alpha by pulse.animateFloat(.3f,.9f,infiniteRepeatable(tween(900),RepeatMode.Reverse),label="skeleton")
   Row(verticalAlignment=Alignment.CenterVertically){
    Box(Modifier.size(64.dp).background(mist.copy(alpha=alpha),RoundedCornerShape(13.dp)))
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(11.dp)){
     repeat(3){i->Box(Modifier.fillMaxWidth(if(i==1).63f else 1f).height(11.dp)
      .background(mist.copy(alpha=alpha),RoundedCornerShape(7.dp)))}
    }
   }
  }
  18 -> {
   val value by animateIntAsState(count*128,tween(s.flightMs.toInt()),label="counter")
   Column(horizontalAlignment=Alignment.CenterHorizontally){
    Text("%,d".format(value),fontWeight=FontWeight.Bold,fontSize=42.sp,color=dark)
    Action("+128",{count++;onDetent()})
   }
  }
  19 -> {
   val transition=remember{Animatable(0f)}
   Column(horizontalAlignment=Alignment.CenterHorizontally){
    Box(Modifier.size(135.dp),contentAlignment=Alignment.Center){
     Canvas(Modifier.fillMaxSize()){
      val mid=Offset(size.width/2,size.height/2)
      repeat(12){i->
       val theta=2f*PI.toFloat()*i/12
       val d=transition.value*size.width*.38f
       drawCircle(Color(0xFF829BDD).copy(alpha=1f-transition.value),
        radius=3.8.dp.toPx(),center=Offset(mid.x+cos(theta)*d,mid.y+sin(theta)*d))
      }
     }
     Text("♥",fontSize=40.sp,color=dark,modifier=Modifier.clickable {
      onDetent();scope.launch{transition.snapTo(0f);transition.animateTo(1f,tween(s.flightMs.toInt()))}
     })
    }
    Sub("点击爱心")
   }
  }
  20 -> {
   val sweep=remember{Animatable(0f)}
   Column(horizontalAlignment=Alignment.CenterHorizontally){
    Canvas(Modifier.size(104.dp)){
     drawArc(dark,startAngle=-90f,sweepAngle=360f*sweep.value,useCenter=false,
      style=androidx.compose.ui.graphics.drawscope.Stroke(width=5.dp.toPx()))
     if(sweep.value>.65f){
      val p=androidx.compose.ui.graphics.Path().apply{
       moveTo(size.width*.27f,size.height*.5f)
       lineTo(size.width*.45f,size.height*.68f)
       lineTo(size.width*.75f,size.height*.35f)
      }
      drawPath(p,Color(0xFF57A272),style=androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx()))
     }
    }
    Action("完成",{onDetent();scope.launch{sweep.snapTo(0f);sweep.animateTo(1f,tween(s.flightMs.toInt()))}})
   }
  }
  21 -> {
   val rotation by animateFloatAsState(if(state)180f else 0f,tween(s.flightMs.toInt()),label="flip")
   Box(Modifier.fillMaxWidth().height(150.dp).graphicsLayer{rotationY=rotation;cameraDistance=12*density}
    .clip(RoundedCornerShape(18.dp)).background(Color.White)
    .clickable{state=!state;onDetent()},contentAlignment=Alignment.Center){
    Text(if(rotation<90f)"FRONT →" else "BACK ✓",color=dark,fontSize=22.sp,
     modifier=Modifier.graphicsLayer{rotationY=if(rotation>=90f)180f else 0f})
   }
  }
  22 -> {
   var show by remember{mutableStateOf(false)}
   Action("打开底部弹层",{show=true;onDetent()})
   if(show){
    ModalBottomSheet(onDismissRequest={show=false}){
     Column(Modifier.fillMaxWidth().padding(24.dp)){
      Text("底部操作面板",fontSize=20.sp)
      Spacer(Modifier.height(24.dp))
      Action("关闭",{show=false;onDetent()})
      Spacer(Modifier.height(30.dp))
     }
    }
   }
  }
  23 -> Box(Modifier.fillMaxWidth().height(165.dp)){
   Action("展开抽屉",{state=!state;onDetent()})
   AnimatedVisibility(state,modifier=Modifier.align(Alignment.CenterEnd),
    enter=slideInHorizontally{it}+fadeIn(),exit=slideOutHorizontally{it}+fadeOut()){
    Column(Modifier.width(180.dp).fillMaxHeight().background(Color.White,RoundedCornerShape(17.dp)).padding(14.dp)){
     Text("快速工具",color=dark)
     Spacer(Modifier.height(12.dp));Sub("复制源码");Sub("调整参数")
     TextButton(onClick={state=false}){Text("关闭")}
    }
   }
  }
  25 -> Column {
   Sub("依次勾选，观察反馈")
   repeat(4){i->
    var checked by remember{mutableStateOf(false)}
    Row(Modifier.fillMaxWidth().clickable{checked=!checked;onDetent()},
     verticalAlignment=Alignment.CenterVertically){
     Checkbox(checked,{checked=it;onDetent()});Text("检查项  "+(i+1),fontSize=13.sp)
    }
   }
  }
  26 -> Column(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(15.dp)).padding(14.dp)){
   Text(if(state)"完整的交互不仅是动画，而是连续的状态变化、清晰的触摸反馈和可中断的目标过渡。"
     else "完整的交互不仅是动画，而是连续的状态变化…",fontSize=13.sp,color=dark)
   TextButton(onClick={state=!state;onDetent()}){Text(if(state)"收起 ↑" else "展开 ↓")}
  }
  27 -> Column(verticalArrangement=Arrangement.spacedBy(5.dp)){
   repeat(count){i->Box(Modifier.fillMaxWidth().height(30.dp).background(Color.White,RoundedCornerShape(8.dp)),
    contentAlignment=Alignment.CenterStart){Text("   Item "+(i+1),fontSize=12.sp)}}
   Action(if(count>=5)"重置" else "加载更多",{
    count=if(count>=5)2 else count+1;onDetent()
   })
  }
  28 -> LazyColumn(Modifier.fillMaxWidth().height(204.dp)){
   repeat(3){i->
    stickyHeader {Box(Modifier.fillMaxWidth().height(48.dp).background(Color.White,RoundedCornerShape(13.dp)),
     contentAlignment=Alignment.CenterStart){Text("   0"+(i+1)+" / STICKY",fontSize=12.sp)}}
    items(2){j->Text("内容 "+(i+1)+"."+(j+1),fontSize=12.sp,
     modifier=Modifier.fillMaxWidth().height(47.dp).padding(12.dp))}
   }
  }
  29 -> {
   val reveal=remember{Animatable(0f)}
   var pos by remember{mutableStateOf(Offset.Zero)}
   Box(Modifier.fillMaxWidth().height(180.dp).background(mist,RoundedCornerShape(18.dp))
    .pointerInput(Unit){detectTapGestures{loc->
     pos=loc;onDetent();scope.launch{reveal.snapTo(0f);reveal.animateTo(1f,tween(s.flightMs.toInt()))}
    }},contentAlignment=Alignment.Center){
    Canvas(Modifier.fillMaxSize()){drawCircle(Color(0xFF93A8D4).copy(alpha=.65f),
     radius=size.maxDimension*reveal.value,center=pos)}
    Text("点击任意位置",color=dark)
   }
  }
  31 -> Column(horizontalAlignment=Alignment.CenterHorizontally){
   AnimatedVisibility(state,enter=expandVertically()+fadeIn(),exit=shrinkVertically()+fadeOut()){
    Column{Action("创建新项",onDetent);Action("分享代码",onDetent)}
   }
   FloatingActionButton(onClick={state=!state;onDetent()},containerColor=dark,
    contentColor=Color.White){Text(if(state)"×" else "+",fontSize=26.sp)}
  }
  32 -> Column(horizontalAlignment=Alignment.CenterHorizontally){
   Sub("连续点击压力测试")
   Action("触发 "+step+" 次",{step++;onDetent()})
   if(step>=5)Text("✓ 已触发 5 次",color=Color(0xFF5B9F75))
  }
  33 -> {
   val h=LocalHapticFeedback.current
   Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
    Action("轻触反馈",{h.performHapticFeedback(HapticFeedbackType.TextHandleMove);onDetent()})
    Action("长按反馈",{h.performHapticFeedback(HapticFeedbackType.LongPress);onDetent()})
   }
  }
  else -> Text("FMV",color=dark)
 }
 }
}
