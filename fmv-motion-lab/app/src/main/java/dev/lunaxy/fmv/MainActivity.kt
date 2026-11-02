package dev.lunaxy.fmv

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

val LabNight = Color(0xFFF7F8FA)
val LabPanel = Color.White
val LabMuted = Color(0xFF777A82)
val LabCream = Color(0xFF202126)
val LabCopper = Color(0xFF6D88D8)
val LabBorder = Color(0xFFE4E5E8)
private val Ink = Color(0xFF202126)
private val Background = Color(0xFFFAFAFB)
private val Muted = Color(0xFF7C7E85)
private val Line = Color(0xFFE5E6E9)
private val Subtle = Color(0xFFF1F2F5)

data class MotionSettings(
 val stiffness: Float=420f,
 val damping: Float=.66f,
 val resistance: Float=.72f,
 val flightMs: Float=640f,
 val flightDegrees: Float=-12f,
 val tabStretch: Float=28f,
 val rippleMs: Float=580f,
 val reducedMotion: Boolean=false,
 val tabDurationMs: Float=420f,
 val tabRecoil: Float=.045f
)

data class MotionPreset(val title:String,val en:String,val subtitle:String,val category:Int)
val motionPresets=listOf(
 MotionPreset("橡胶阻力","RUBBER","双段阻尼 · 松手回弹",1),
 MotionPreset("斜飞删除","FLIGHT","斜向飞出 · 自动补位",1),
 MotionPreset("果冻 Tab","JELLY","FlowLedger 原生弹性胶囊",3),
 MotionPreset("水波转场","RIPPLE","触点扩散 · 全屏遮罩",2),
 MotionPreset("分段胶囊","SEGMENT","连续选择 · 弹性切换",3),
 MotionPreset("多选标签","CHIPS","自由增减 · 自然重排",3),
 MotionPreset("选择菜单","MENU","弹出选择 · 即时收起",3),
 MotionPreset("日期选择","DATE","系统日期对话框",3),
 MotionPreset("弹性开关","SWITCH","按压反馈 · 状态改变",3),
 MotionPreset("刻度吸附","SNAP","数值拖动 · 语义刻度",1),
 MotionPreset("进度反馈","PROGRESS","定值进度 · 平滑推进",4),
 MotionPreset("步骤推进","STEPS","阶段跃迁 · 弹性确认",4),
 MotionPreset("Nexa 逐级展开","ACCORDION","分层展开 · 旋转箭头 · 连续反向",3),
 MotionPreset("Nexa 层级树","TREE","子节点接力出现 · 箭头回转",3),
 MotionPreset("滑动操作","SWIPE","左右滑出快捷操作",1),
 MotionPreset("长按菜单","CONTEXT","按住触发场景操作",1),
 MotionPreset("列表重排","REORDER","直接操控 · 列表排序",1),
 MotionPreset("骨架屏","SKELETON","加载骨架 · 光带扫过",4),
 MotionPreset("数字跃迁","COUNT","数字滚动 · 落位",4),
 MotionPreset("粒子反馈","BURST","点击后粒子迸发",4),
 MotionPreset("成功描边","DRAW","路径勾画 · 完成",4),
 MotionPreset("3D 翻转","FLIP","双面卡片 · 旋转",2),
 MotionPreset("底部弹层","SHEET","自下而上 · 弹性进入",2),
 MotionPreset("侧边抽屉","DRAWER","侧向滑入 · 模糊遮罩",2),
 MotionPreset("分裂按钮","SPLIT","主动作 · 附属菜单",3),
 MotionPreset("交错多选","STAGGER","连续选择 · 分时反馈",4),
 MotionPreset("文本展开","EXPAND","渐进披露 · 收起",3),
 MotionPreset("加载更多","LOAD","增量添加 · 布局过渡",4),
 MotionPreset("粘性卡片","STICKY","滚动堆叠 · 层级保持",1),
 MotionPreset("触点揭示","REVEAL","圆形裁剪 · 局部揭示",2),
 MotionPreset("磁吸跟随","MAGNET","指尖吸引 · 释放复位",1),
 MotionPreset("悬浮弹出","FAB","按钮展开 · 菜单显现",3),
 MotionPreset("动效自检","CHECK","连续操作 · 状态核验",4),
 MotionPreset("轻触反馈","HAPTIC","触觉强弱 · 交互节点",4)
)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  window.statusBarColor=android.graphics.Color.rgb(250,250,251)
  window.navigationBarColor=android.graphics.Color.rgb(250,250,251)
  @Suppress("DEPRECATION")
  window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
  setContent { FmvApp() }
 }
}

@Composable
fun FmvApp(){
 val context=LocalContext.current
 val prefs=remember{context.getSharedPreferences("fmv_lab",0)}
 val feedback=LocalHapticFeedback.current
 var nav by remember { mutableIntStateOf(0) }
 var expandCatalog by remember { mutableStateOf(false) }
 var searchOpen by remember { mutableStateOf(false) }
 var query by remember { mutableStateOf("") }
 var current by remember { mutableIntStateOf(2) }
 var filter by remember { mutableIntStateOf(0) }
 var favorites by remember { mutableStateOf(prefs.getStringSet("favorites",emptySet())!!.toSet()) }
 var stiffness by remember { mutableFloatStateOf(prefs.getFloat("stiffness",420f)) }
 var damping by remember { mutableFloatStateOf(prefs.getFloat("damping",.66f)) }
 var resistance by remember { mutableFloatStateOf(prefs.getFloat("resistance",.72f)) }
 var flightMs by remember { mutableFloatStateOf(prefs.getFloat("flightMs",640f)) }
 var flightDegrees by remember { mutableFloatStateOf(prefs.getFloat("flightDegrees",-12f)) }
 var tabStretch by remember { mutableFloatStateOf(prefs.getFloat("tabStretch",28f)) }
 var tabDuration by remember { mutableFloatStateOf(prefs.getFloat("tabDuration",420f)) }
 var tabRecoil by remember { mutableFloatStateOf(prefs.getFloat("tabRecoil",.045f)) }
 var rippleMs by remember { mutableFloatStateOf(prefs.getFloat("rippleMs",580f)) }
 var haptics by remember { mutableStateOf(prefs.getBoolean("haptics",true)) }
 val systemReduced=remember{!android.animation.ValueAnimator.areAnimatorsEnabled()}
 var reduced by remember { mutableStateOf(prefs.getBoolean("reduced",false)||systemReduced) }
 var pendingCode by remember { mutableStateOf("") }
 val saveFile=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")){uri->
  if(uri!=null)runCatching{context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use{it.write(pendingCode)}}
 }
 val settings=MotionSettings(stiffness,damping,resistance,flightMs,flightDegrees,tabStretch,rippleMs,reduced,tabDuration,tabRecoil)
 fun exportSource():String {
  return if(current<4) CodeTemplates.generate(current,settings) else {
   val body=context.assets.open("FMVExtendedDemos.kt").bufferedReader().use{it.readText()}
    val icons=context.assets.open("FmvLineIcons.kt").bufferedReader().use{it.readText()}
    val nexa=if(current==12||current==13)context.assets.open("NexaCascadeDemo.kt").bufferedReader().use{it.readText()} else ""
    val implementation=body+"\n\n// Vector Icon system:\n"+icons+"\n\n"+nexa
   "// FMV Motion Lab v1.4 / "+motionPresets[current].title+
   "\n// 已收录真实实现：在源码中找到 ExtendedMotionDemo 里对应 index = "+current+
   " 的分支。复用时须携带 MotionSettings、通用 UI 与 FlowLedger 依赖。\n\n"+implementation
  }
 }
 MaterialTheme(colorScheme=lightColorScheme(primary=Ink,onPrimary=Color.White,background=Background,surface=Color.White,onSurface=Ink)){
 Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()){
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=18.dp),verticalArrangement=Arrangement.spacedBy(19.dp)){
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
   Text("FMV",fontSize=27.sp,fontWeight=FontWeight.Black,letterSpacing=(-1).sp,color=Ink)
   Spacer(Modifier.width(12.dp))
   Text("MOTION LAB",fontSize=10.sp,letterSpacing=2.sp,color=Muted,modifier=Modifier.weight(1f))
   Box(Modifier.size(36.dp).clickable{searchOpen=!searchOpen},contentAlignment=Alignment.Center){
    FmvLineIcon(if(searchOpen)"close" else "search",Modifier.size(20.dp),Muted)
   }
  }
  Column(verticalArrangement=Arrangement.spacedBy(5.dp)){
   Text("动效实验室",fontSize=35.sp,fontWeight=FontWeight.SemiBold,color=Ink)
   Text("触摸   ·   调校   ·   导出",fontSize=12.sp,color=Muted,letterSpacing=1.sp)
  }
  if(searchOpen) OutlinedTextField(value=query,onValueChange={query=it},placeholder={Text("搜索动效")},singleLine=true,modifier=Modifier.fillMaxWidth())
  RibbonGlideTabs(
    labels=listOf("全部","手势","转场","组件","反馈"),
    selected=filter,
    onSelect={filter=it},
    modifier=Modifier.fillMaxWidth(),
    durationMs=450
  )
  if(nav==0||nav==2){
   Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){
    Text(if(nav==2)"收藏" else "动效目录",fontSize=18.sp,fontWeight=FontWeight.SemiBold,color=Ink,modifier=Modifier.weight(1f))
    Text(if(nav==2) favorites.size.toString()+" 项" else motionPresets.size.toString()+" / FMV",color=Muted,fontSize=10.sp,letterSpacing=1.sp)
   }
   val ids=motionPresets.indices.filter{(filter==0||motionPresets[it].category==filter)&&(nav!=2||it.toString() in favorites)&&(query.isBlank()||motionPresets[it].title.contains(query,true)||motionPresets[it].en.contains(query,true))}
   val shown=if(nav==0&&!expandCatalog)ids.take(6) else ids
   if(ids.isEmpty()){
    Box(Modifier.fillMaxWidth().height(100.dp),contentAlignment=Alignment.Center){Text("当前分类暂无动效",color=Muted,fontSize=12.sp)}
   }else{
    shown.chunked(2).forEach{ pair->
     Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
      pair.forEach{idx->Tile(idx,Modifier.weight(1f),selected=current==idx){current=idx;nav=1}}
      if(pair.size==1) Spacer(Modifier.weight(1f))
     }
    }
   }
   if(nav==0 && ids.size>6)TextButton(onClick={expandCatalog=!expandCatalog}){
    Row(verticalAlignment=Alignment.CenterVertically){
      Text(if(expandCatalog)"收起动效目录" else "查看全部 "+ids.size+" 项动效",color=Ink)
      Spacer(Modifier.width(5.dp))
      FmvChevron(expandCatalog,Modifier.size(17.dp),Ink)
     }
   }
  }
  if(nav!=2){
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
    Text("实时预览",fontSize=18.sp,fontWeight=FontWeight.SemiBold,color=Ink,modifier=Modifier.weight(1f))
    Text("${(current+1).toString().padStart(2,'0')} / ${motionPresets.size}",color=Muted,fontSize=11.sp)
   }
   Surface(color=Color.White,shape=RoundedCornerShape(26.dp),border=BorderStroke(1.dp,Line)){
    Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(11.dp)){
     Row(verticalAlignment=Alignment.CenterVertically){
      Column(Modifier.weight(1f)){
       Text(motionPresets[current].title,fontSize=21.sp,fontWeight=FontWeight.SemiBold,color=Ink)
       Text(motionPresets[current].en,color=Muted,fontSize=10.sp,letterSpacing=1.4.sp)
      }
      Surface(onClick={
       favorites=if(current.toString() in favorites)favorites-current.toString() else favorites+current.toString()
       prefs.edit().putStringSet("favorites",favorites).apply()
      },color=Subtle,shape=RoundedCornerShape(100.dp)){
       FmvLineIcon("heart",Modifier.padding(horizontal=13.dp,vertical=9.dp).size(20.dp),
         if(current.toString() in favorites)Color(0xFF687D9B) else Ink)
      }
      Spacer(Modifier.width(10.dp))
      Row(verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.size(5.dp).background(Color(0xFF6B8B79),RoundedCornerShape(10.dp)))
        Spacer(Modifier.width(4.dp));Text("LIVE",color=Color(0xFF6B8B79),fontSize=10.sp)
       }
     }
     Box(Modifier.fillMaxWidth().height(244.dp)
       .background(Color(0xFFF7F8FA),RoundedCornerShape(18.dp))
       .border(1.dp,Color(0xFFE8E9ED),RoundedCornerShape(18.dp)).padding(12.dp)){
      MotionStage(current,settings,onDetent={if(haptics)feedback.performHapticFeedback(HapticFeedbackType.LongPress)})
     }
     Text(motionPresets[current].subtitle,fontSize=11.sp,color=Muted)
    }
   }
   Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){
    motionPresets.forEachIndexed{idx,p->
     Surface(onClick={current=idx},color=if(idx==current)Ink else Subtle,shape=RoundedCornerShape(13.dp)){
      Text(p.title,color=if(idx==current)Color.White else Ink,fontSize=12.sp,modifier=Modifier.padding(horizontal=14.dp,vertical=11.dp))
     }
    }
   }
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
    Text("参数调校",fontSize=18.sp,fontWeight=FontWeight.SemiBold,color=Ink,modifier=Modifier.weight(1f))
    Text("REAL-TIME",color=Muted,fontSize=10.sp,letterSpacing=1.sp)
   }
   when(current){
    0->{
     Param("弹簧刚度",stiffness,120f..1000f,"%.0f".format(stiffness)){stiffness=it;prefs.edit().putFloat("stiffness",it).apply()}
     Param("弹簧阻尼",damping,.25f..1.15f,"%.2f".format(damping)){damping=it;prefs.edit().putFloat("damping",it).apply()}
     Param("橡胶阻力",resistance,.2f..1.2f,"%.2f".format(resistance)){resistance=it;prefs.edit().putFloat("resistance",it).apply()}
    }
    1->{
     Param("飞出时长",flightMs,260f..1100f,flightMs.toInt().toString()+"ms"){flightMs=it;prefs.edit().putFloat("flightMs",it).apply()}
     Param("旋转角度",flightDegrees,-30f..30f,"%.0f°".format(flightDegrees)){flightDegrees=it;prefs.edit().putFloat("flightDegrees",it).apply()}
    }
    2->{
     Param("切换时长",tabDuration,240f..700f,tabDuration.toInt().toString()+"ms"){tabDuration=it;prefs.edit().putFloat("tabDuration",it).apply()}
     Param("最大拉伸",tabStretch,0f..58f,tabStretch.toInt().toString()+"dp"){tabStretch=it;prefs.edit().putFloat("tabStretch",it).apply()}
     Param("回弹惯性",tabRecoil,0f..0.12f,"%.3f".format(tabRecoil)){tabRecoil=it;prefs.edit().putFloat("tabRecoil",it).apply()}
    }
    3-> Param("扩散时长",rippleMs,200f..1300f,rippleMs.toInt().toString()+"ms"){rippleMs=it;prefs.edit().putFloat("rippleMs",it).apply()}
    else->{
     Param("反馈强度",resistance,.2f..1.2f,"%.2f".format(resistance)){resistance=it;prefs.edit().putFloat("resistance",it).apply()}
     Param("动画时长",flightMs,260f..1100f,flightMs.toInt().toString()+"ms"){flightMs=it;prefs.edit().putFloat("flightMs",it).apply()}
    }
   }
   HorizontalDivider(color=Line)
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
    Text("触觉反馈",fontSize=13.sp,color=Ink,modifier=Modifier.weight(1f))
    Switch(checked=haptics,onCheckedChange={haptics=it;prefs.edit().putBoolean("haptics",it).apply()},colors=SwitchDefaults.colors(checkedTrackColor=Ink))
   }
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
    Text("减少动态效果",fontSize=13.sp,color=Ink,modifier=Modifier.weight(1f))
    Switch(checked=reduced,onCheckedChange={reduced=it||systemReduced;prefs.edit().putBoolean("reduced",reduced).apply()},enabled=!systemReduced,colors=SwitchDefaults.colors(checkedTrackColor=Ink))
   }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
    Button(onClick={pendingCode=exportSource();saveFile.launch("FMV_"+motionPresets[current].en+".kt")},
     modifier=Modifier.weight(1.4f),shape=RoundedCornerShape(16.dp),contentPadding=PaddingValues(vertical=16.dp)){
     Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center){
      FmvLineIcon("download",Modifier.size(18.dp),Color.White)
      Spacer(Modifier.width(7.dp));Text("导出 Kotlin",fontSize=14.sp)
     }
    }
    OutlinedButton(onClick={
     val intent=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,exportSource())}
     context.startActivity(Intent.createChooser(intent,"分享 Kotlin 代码"))
    },modifier=Modifier.weight(1f),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,Ink),contentPadding=PaddingValues(vertical=16.dp)){
     Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center){
      FmvLineIcon("share",Modifier.size(17.dp),Ink)
      Spacer(Modifier.width(7.dp));Text("分享代码",color=Ink,fontSize=14.sp)
     }
    }
   }
  }
 }
 AndroidView(factory={ctx->
  ElasticSegmentBar(ctx,listOf("发现","实验室","收藏"),initialIndex=0,labelSizeSp=14f,verticalInsetDp=7,onIndexSelected={nav=it}).also{
   it.durationMs=tabDuration.toLong();it.maxStretchDp=tabStretch.toInt();it.recoilFactor=tabRecoil
  }
 },update={bar->
  bar.durationMs=tabDuration.toLong();bar.maxStretchDp=tabStretch.toInt();bar.recoilFactor=tabRecoil
  if(bar.selectedIndex!=nav)bar.setSelectedIndex(nav,animate=true)
 },modifier=Modifier.fillMaxWidth().padding(start=20.dp,end=20.dp,bottom=11.dp,top=8.dp).height(64.dp))
 }
 }
}

@Composable
private fun Tile(index:Int,modifier:Modifier,selected:Boolean,onClick:()->Unit){
 val p=motionPresets[index]
 Surface(onClick=onClick,modifier=modifier.height(123.dp),shape=RoundedCornerShape(19.dp),color=if(selected)Color(0xFFF0F3F7) else Color.White,
  border=BorderStroke(1.dp,if(selected)Color(0xFFC8CFD9)else Line)){
  Column(Modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.SpaceBetween){
   FmvCatalogGlyph(index,Modifier.size(27.dp))
   Column{
    Text(p.title,fontSize=13.sp,fontWeight=FontWeight.Medium,color=Ink)
    Text(p.en,fontSize=9.sp,color=Muted,letterSpacing=1.sp)
   }
  }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Param(name:String,value:Float,range:ClosedFloatingPointRange<Float>,shown:String,onChange:(Float)->Unit){
 Row(Modifier.fillMaxWidth().height(44.dp),verticalAlignment=Alignment.CenterVertically){
  Text(name,fontSize=12.sp,color=Muted,modifier=Modifier.width(80.dp))
  Slider(
   value=value.coerceIn(range.start,range.endInclusive),
   onValueChange=onChange,
   valueRange=range,
   modifier=Modifier.weight(1f),
   thumb={
    Box(
     Modifier.width(4.dp).height(13.dp)
      .background(Ink,RoundedCornerShape(3.dp))
    )
   },
   track={ sliderState ->
    val span=(range.endInclusive-range.start).coerceAtLeast(.0001f)
    val progress=((sliderState.value-range.start)/span).coerceIn(0f,1f)
    Box(Modifier.fillMaxWidth().height(9.dp).background(Line,RoundedCornerShape(5.dp))){
     if(progress>0f){
      Box(Modifier.fillMaxHeight().fillMaxWidth(progress)
       .background(Ink,RoundedCornerShape(5.dp)))
     }
    }
   }
  )
  Text(shown,fontSize=12.sp,color=Ink,modifier=Modifier.width(66.dp),textAlign=TextAlign.End)
 }
}