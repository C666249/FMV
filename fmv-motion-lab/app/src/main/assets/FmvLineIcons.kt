package dev.lunaxy.fmv

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.*

/**
 * Single vector-only icon system. UI icons are paths and strokes, never Unicode
 * pseudo-icons / arrow characters. Inspired by Nexa's outlined SVG icon policy.
 */
@Composable
fun FmvLineIcon(
    kind: String,
    modifier: Modifier = Modifier.size(20.dp),
    color: Color = Color(0xFF24262B),
    stroke: Float = 1.65f
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = min(w,h) * .078f * (stroke/1.65f)
        val style=Stroke(width=t,cap=androidx.compose.ui.graphics.StrokeCap.Round,
            join=androidx.compose.ui.graphics.StrokeJoin.Round)
        fun line(x:Float,y:Float,a:Float,b:Float) = drawLine(color,Offset(w*x,h*y),Offset(w*a,h*b),t,
            cap=androidx.compose.ui.graphics.StrokeCap.Round)
        fun path(vararg p: Pair<Float,Float>) {
            if(p.size<2)return
            val a=Path().apply{moveTo(w*p[0].first,h*p[0].second)
                for(i in 1 until p.size)lineTo(w*p[i].first,h*p[i].second)}
            drawPath(a,color,style=style)
        }
        when(kind) {
            "search" -> {
                drawCircle(color,radius=w*.29f,center=Offset(w*.42f,h*.42f),style=style)
                line(.63f,.63f,.87f,.87f)
            }
            "close" -> {line(.24f,.24f,.76f,.76f);line(.76f,.24f,.24f,.76f)}
            "chevron" -> path(.24f to .37f,.50f to .63f,.76f to .37f)
            "right" -> path(.38f to .22f,.68f to .50f,.38f to .78f)
            "left" -> path(.63f to .22f,.32f to .50f,.63f to .78f)
            "share" -> {
                path(.46f to .23f,.76f to .23f,.76f to .53f)
                line(.76f,.23f,.37f,.62f)
                path(.57f to .55f,.57f to .79f,.20f to .79f,.20f to .42f,.45f to .42f)
            }
            "download" -> {
                line(.50f,.15f,.50f,.64f)
                path(.29f to .47f,.50f to .68f,.71f to .47f)
                path(.18f to .76f,.18f to .87f,.82f to .87f,.82f to .76f)
            }
            "drag" -> {
                line(.26f,.32f,.73f,.32f);line(.26f,.50f,.73f,.50f);line(.26f,.68f,.73f,.68f)
            }
            "plus" -> {line(.50f,.19f,.50f,.81f);line(.19f,.50f,.81f,.50f)}
            "check" -> path(.17f to .52f,.40f to .73f,.84f to .25f)
            "heart" -> {
                val p=Path().apply{
                    moveTo(w*.5f,h*.85f)
                    cubicTo(w*.13f,h*.57f,w*.06f,h*.34f,w*.23f,h*.23f)
                    cubicTo(w*.37f,h*.12f,w*.49f,h*.25f,w*.5f,h*.31f)
                    cubicTo(w*.51f,h*.25f,w*.64f,h*.12f,w*.77f,h*.23f)
                    cubicTo(w*.94f,h*.34f,w*.87f,h*.57f,w*.5f,h*.85f)
                };drawPath(p,color,style=style)
            }
            "trash" -> {
                path(.28f to .34f,.32f to .81f,.68f to .81f,.72f to .34f)
                line(.22f,.28f,.78f,.28f);line(.41f,.19f,.59f,.19f)
            }
            "sliders" -> {
                line(.17f,.28f,.83f,.28f);line(.17f,.70f,.83f,.70f)
                drawCircle(color,w*.075f,Offset(w*.39f,h*.28f),style=style)
                drawCircle(color,w*.075f,Offset(w*.66f,h*.70f),style=style)
            }
            "document" -> {
                path(.26f to .13f,.66f to .13f,.80f to .27f,.80f to .87f,.26f to .87f,.26f to .13f)
                line(.39f,.47f,.67f,.47f);line(.39f,.62f,.67f,.62f)
            }
            "stack" -> {
                drawRoundRect(color,Offset(w*.15f,h*.28f),Size(w*.56f,h*.47f),
                    CornerRadius(w*.10f),style=style)
                path(.33f to .18f,.79f to .18f,.79f to .59f)
            }
            "ripple" -> {
                drawCircle(color,w*.30f,Offset(w*.5f,h*.5f),style=style)
                drawCircle(color,w*.12f,Offset(w*.5f,h*.5f),style=style)
            }
            "flight" -> {
                path(.20f to .78f,.77f to .21f)
                path(.49f to .21f,.77f to .21f,.77f to .49f)
            }
            "tab" -> {
                drawRoundRect(color,Offset(w*.12f,h*.27f),Size(w*.76f,h*.46f),CornerRadius(w*.20f),style=style)
                line(.51f,.31f,.51f,.69f)
            }
            "switch" -> {
                drawRoundRect(color,Offset(w*.12f,h*.30f),Size(w*.76f,h*.4f),CornerRadius(w*.2f),style=style)
                drawCircle(color,w*.13f,Offset(w*.64f,h*.5f),style=style)
            }
            "grid" -> {
                for(x in 0..1)for(y in 0..1)
                    drawRoundRect(color,Offset(w*(.14f+x*.40f),h*(.14f+y*.40f)),
                        Size(w*.30f,h*.30f),CornerRadius(w*.06f),style=style)
            }
            "dots" -> {
                for(i in 0..2)drawCircle(color,w*.055f,Offset(w*(.24f+i*.26f),h*.50f))
            }
            "menu" -> {
                line(.22f,.27f,.78f,.27f);line(.22f,.49f,.66f,.49f);line(.22f,.71f,.53f,.71f)
            }
            "clock" -> {
                drawCircle(color,w*.34f,Offset(w*.5f,h*.5f),style=style)
                path(.5f to .28f,.5f to .50f,.66f to .58f)
            }
            "folder" -> {
                val p=Path().apply{
                    moveTo(w*.15f,h*.32f);lineTo(w*.39f,h*.32f)
                    lineTo(w*.48f,h*.42f);lineTo(w*.85f,h*.42f)
                    lineTo(w*.85f,h*.76f);lineTo(w*.15f,h*.76f);close()
                };drawPath(p,color,style=style)
            }
            else -> {
                drawRoundRect(color,Offset(w*.14f,h*.14f),Size(w*.72f,h*.72f),
                    CornerRadius(w*.16f),style=style)
                line(.31f,.49f,.69f,.49f)
            }
        }
    }
}

@Composable
fun FmvChevron(
    expanded: Boolean,
    modifier: Modifier = Modifier.size(18.dp),
    color: Color = Color(0xFF858991)
) {
    val angle by animateFloatAsState(
        targetValue=if(expanded)180f else 0f,
        animationSpec=spring(dampingRatio=.69f,stiffness=370f),
        label="nexa-chevron-rotation"
    )
    FmvLineIcon("chevron",modifier.graphicsLayer{rotationZ=angle},color)
}

@Composable
fun FmvCatalogGlyph(index:Int,modifier:Modifier=Modifier.size(24.dp)) {
    val kinds=listOf(
        "stack","flight","tab","ripple","tab","grid","dots","clock",
        "switch","sliders","clock","check","chevron","folder","flight","menu",
        "drag","stack","sliders","ripple","check","stack","document","menu",
        "tab","check","document","plus","stack","ripple","sliders","plus","check","switch"
    )
    FmvLineIcon(kinds[index.coerceIn(0,kinds.lastIndex)],modifier)
}
