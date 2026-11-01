package dev.lunaxy.fmv

import android.content.Context
import android.content.Intent
import android.os.Bundle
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

val LabNight = Color(0xFF101114)
val LabPanel = Color(0xFF202227)
val LabMuted = Color(0xFF9EA1AB)
val LabCream = Color(0xFFF3EFE8)
val LabCopper = Color(0xFFD9AE89)
val LabBorder = Color(0xFF393B41)

data class MotionSettings(
    val stiffness: Float = 420f,
    val damping: Float = 0.66f,
    val resistance: Float = 0.72f,
    val flightMs: Float = 640f,
    val flightDegrees: Float = -12f,
    val tabStretch: Float = 28f,
    val rippleMs: Float = 580f,
    val reducedMotion: Boolean = false
)

data class MotionPreset(val title: String, val english: String, val subtitle: String)
val motionPresets = listOf(
    MotionPreset("橡胶阻力", "RUBBER / 01", "拖拽两段阻尼 · 阈值触觉 · 松手回弹"),
    MotionPreset("斜飞删除", "FLIGHT / 02", "向左拖动卡片 · 斜上飞出 · 队列补位"),
    MotionPreset("果冻胶囊", "JELLY / 03", "一枚选择胶囊 · 弹簧移动与拉伸"),
    MotionPreset("水波转场", "RIPPLE / 04", "触点为圆心 · 圆形遮罩扩展至全屏")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16,17,20)
        window.navigationBarColor = android.graphics.Color.rgb(16,17,20)
        setContent { FmvApp() }
    }
}

@Composable
fun FmvApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("fmv_lab", Context.MODE_PRIVATE) }
    var current by remember { mutableIntStateOf(0) }
    var stiffness by remember { mutableFloatStateOf(prefs.getFloat("stiffness",420f)) }
    var damping by remember { mutableFloatStateOf(prefs.getFloat("damping",0.66f)) }
    var resistance by remember { mutableFloatStateOf(prefs.getFloat("resistance",0.72f)) }
    var flightMs by remember { mutableFloatStateOf(prefs.getFloat("flightMs",640f)) }
    var flightDegrees by remember { mutableFloatStateOf(prefs.getFloat("flightDegrees",-12f)) }
    var tabStretch by remember { mutableFloatStateOf(prefs.getFloat("tabStretch",28f)) }
    var rippleMs by remember { mutableFloatStateOf(prefs.getFloat("rippleMs",580f)) }
    var haptics by remember { mutableStateOf(prefs.getBoolean("haptics",true)) }
    val systemReduced = remember { !android.animation.ValueAnimator.areAnimatorsEnabled() }
    var reduced by remember { mutableStateOf(prefs.getBoolean("reduced",false) || systemReduced) }
    var pendingCode by remember { mutableStateOf("") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) runCatching {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(pendingCode) }
        }
    }
    val feedback = LocalHapticFeedback.current
    val settings = MotionSettings(stiffness,damping,resistance,flightMs,flightDegrees,tabStretch,rippleMs,reduced)
    val copperScheme = darkColorScheme(
        primary = LabCopper,
        onPrimary = LabNight,
        background = LabNight,
        surface = LabPanel,
        onSurface = LabCream,
        onBackground = LabCream
    )
    MaterialTheme(colorScheme = copperScheme) {
        Surface(color = LabNight, modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding().navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier=Modifier.fillMaxWidth()) {
                    Column(modifier=Modifier.weight(1f)) {
                        Text("FMV  /  MOTION LAB", color=LabCopper, fontSize=11.sp, letterSpacing=2.sp, fontWeight=FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("让手势，有重量。", color=LabCream, fontSize=27.sp, fontWeight=FontWeight.SemiBold, lineHeight=33.sp)
                    }
                    Surface(shape = RoundedCornerShape(100.dp), color = Color(0xFF303329)) {
                        Text("NATIVE · v1", color=Color(0xFFB9D1A4), fontSize=10.sp, modifier=Modifier.padding(horizontal=12.dp,vertical=8.dp))
                    }
                }
                Text("四种真实的 Jetpack Compose 动效。触摸、调整参数，并将 Kotlin 实现保存到你的项目。",
                    color=LabMuted,fontSize=12.sp,lineHeight=19.sp)
                Row(
                    modifier=Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement=Arrangement.spacedBy(8.dp)
                ) {
                    motionPresets.forEachIndexed { index, preset ->
                        val active = index == current
                        Surface(
                            onClick = { current = index },
                            shape=RoundedCornerShape(15.dp),
                            color=if(active) LabCopper else LabPanel,
                            border=if(active) null else BorderStroke(1.dp, LabBorder)
                        ) {
                            Column(modifier=Modifier.padding(horizontal=15.dp, vertical=12.dp)) {
                                Text(preset.title, fontWeight=FontWeight.SemiBold, color=if(active) LabNight else LabCream, fontSize=13.sp)
                                Text(preset.english, color=if(active) LabNight.copy(alpha=.65f) else LabMuted,fontSize=9.sp,letterSpacing=.4.sp)
                            }
                        }
                    }
                }
                Surface(
                    shape=RoundedCornerShape(25.dp),
                    color=LabPanel,
                    border=BorderStroke(1.dp,LabBorder)
                ) {
                    Column(modifier=Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()) {
                            Column(modifier=Modifier.weight(1f)) {
                                Text(motionPresets[current].english, color=LabCopper,fontSize=10.sp,letterSpacing=1.2.sp)
                                Spacer(Modifier.height(3.dp))
                                Text(motionPresets[current].title, color=LabCream,fontWeight=FontWeight.Bold,fontSize=19.sp)
                            }
                            Text("LIVE",color=Color(0xFFADD19F),fontSize=10.sp,fontWeight=FontWeight.Bold)
                        }
                        Text(motionPresets[current].subtitle,color=LabMuted,fontSize=11.sp)
                        Box(
                            modifier=Modifier.fillMaxWidth().height(285.dp)
                                .background(Color(0xFF17191D),RoundedCornerShape(18.dp))
                                .border(1.dp,Color(0xFF292B30),RoundedCornerShape(18.dp))
                                .padding(12.dp)
                        ) {
                            MotionStage(
                                preset=current,
                                settings=settings,
                                onDetent={ if(haptics) feedback.performHapticFeedback(HapticFeedbackType.LongPress) }
                            )
                        }
                    }
                }
                Row(modifier=Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Text("动力学参数",fontSize=18.sp,fontWeight=FontWeight.SemiBold,color=LabCream,modifier=Modifier.weight(1f))
                    Text("REAL-TIME TUNING",color=LabMuted,fontSize=9.sp,letterSpacing=.6.sp)
                }
                when (current) {
                    0 -> {
                        LabSlider("弹簧刚度",stiffness,120f..1000f,"%.0f".format(stiffness)) { stiffness=it; prefs.edit().putFloat("stiffness",it).apply() }
                        LabSlider("弹簧阻尼",damping,.25f..1.15f,"%.2f".format(damping)) { damping=it; prefs.edit().putFloat("damping",it).apply() }
                        LabSlider("橡胶阻力",resistance,.2f..1.2f,"%.2f".format(resistance)) { resistance=it; prefs.edit().putFloat("resistance",it).apply() }
                    }
                    1 -> {
                        LabSlider("飞出时长",flightMs,260f..1100f,flightMs.toInt().toString()+" ms") { flightMs=it; prefs.edit().putFloat("flightMs",it).apply() }
                        LabSlider("飞出旋转",flightDegrees,-30f..30f,"%.0f°".format(flightDegrees)) { flightDegrees=it; prefs.edit().putFloat("flightDegrees",it).apply() }
                        LabSlider("列表回弹刚度",stiffness,120f..1000f,"%.0f".format(stiffness)) { stiffness=it; prefs.edit().putFloat("stiffness",it).apply() }
                    }
                    2 -> {
                        LabSlider("胶囊弹簧刚度",stiffness,120f..1000f,"%.0f".format(stiffness)) { stiffness=it; prefs.edit().putFloat("stiffness",it).apply() }
                        LabSlider("胶囊阻尼",damping,.25f..1.15f,"%.2f".format(damping)) { damping=it; prefs.edit().putFloat("damping",it).apply() }
                        LabSlider("最大拉伸",tabStretch,0f..60f,tabStretch.toInt().toString()+" dp") { tabStretch=it; prefs.edit().putFloat("tabStretch",it).apply() }
                    }
                    else -> {
                        LabSlider("扩散时长",rippleMs,200f..1300f,rippleMs.toInt().toString()+" ms") { rippleMs=it; prefs.edit().putFloat("rippleMs",it).apply() }
                    }
                }
                Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("触觉反馈",color=LabCream,fontSize=14.sp)
                        Text("跨越档位时震动",color=LabMuted,fontSize=11.sp)
                    }
                    Switch(checked=haptics,onCheckedChange={ haptics=it; prefs.edit().putBoolean("haptics",it).apply() })
                }
                Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("减少动态效果",color=LabCream,fontSize=14.sp)
                        Text("系统禁用动画时自动开启",color=LabMuted,fontSize=11.sp)
                    }
                    Switch(checked=reduced,onCheckedChange={ reduced=it || systemReduced; prefs.edit().putBoolean("reduced",reduced).apply() }, enabled=!systemReduced)
                }
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp), modifier=Modifier.fillMaxWidth()) {
                    Button(
                        modifier=Modifier.weight(1f),
                        onClick={
                            pendingCode=CodeTemplates.generate(current,settings)
                            launcher.launch("FMV_"+listOf("Rubber","Flight","Jelly","Ripple")[current]+".kt")
                        },
                        shape=RoundedCornerShape(15.dp),contentPadding=PaddingValues(vertical=15.dp)
                    ) { Text("↓  导出 Kotlin",fontWeight=FontWeight.SemiBold) }
                    OutlinedButton(
                        modifier=Modifier.weight(1f),
                        onClick={
                            val send=Intent(Intent.ACTION_SEND).apply {
                                type="text/plain"
                                putExtra(Intent.EXTRA_SUBJECT,"FMV Motion Lab · "+motionPresets[current].title)
                                putExtra(Intent.EXTRA_TEXT,CodeTemplates.generate(current,settings))
                            }
                            context.startActivity(Intent.createChooser(send,"分享动效代码"))
                        },
                        border=BorderStroke(1.dp,LabBorder),
                        shape=RoundedCornerShape(15.dp),
                        contentPadding=PaddingValues(vertical=15.dp)
                    ) { Text("↗  分享代码",color=LabCream) }
                }
                Text("SOURCE / FMV 3.1  ·  本地运行，无需网络与账号。参数自动保存。",fontSize=10.sp,color=LabMuted,
                    textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(bottom=12.dp))
            }
        }
    }
}

@Composable
private fun LabSlider(label:String,value:Float,range:ClosedFloatingPointRange<Float>,display:String,onChange:(Float)->Unit) {
    Column {
        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()) {
            Text(label,color=LabMuted,fontSize=12.sp,modifier=Modifier.weight(1f))
            Text(display,color=LabCopper,fontWeight=FontWeight.Bold,fontSize=12.sp)
        }
        Slider(value=value.coerceIn(range.start,range.endInclusive),onValueChange=onChange,valueRange=range,
            modifier=Modifier.fillMaxWidth())
    }
}
