package dev.personalapp.forge.agent

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.commonmark.node.*
import org.commonmark.node.Paragraph
import org.commonmark.parser.Parser
import org.commonmark.ext.gfm.strikethrough.Strikethrough
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension


// Nexa Stable 67 extracted Compose renderer; caller owns link and hold actions.
private val markdownParser=Parser.builder().extensions(listOf(StrikethroughExtension.create())).build()
private val ink=Color(0xff514659)
private val muted=Color(0xff776b80)
private val soft=Color(0xffeee8f2)
private fun children(node: Node): List<Node> {val out=mutableListOf<Node>();var n:Node?=node.firstChild;while(n!=null){out.add(n);n=n.next};return out}
private fun safeLink(raw:String):String?=try{val u=Uri.parse(raw);if(u.scheme=="http"||u.scheme=="https")raw else null}catch(_:Exception){null}
private fun AnnotatedString.Builder.inline(node:Node,onLink:(String)->Unit) {
    when(node){
        is Text -> append(node.literal)
        is SoftLineBreak -> append(" ")
        is HardLineBreak -> append("\n")
        is StrongEmphasis -> withStyle(SpanStyle(fontWeight=FontWeight.Bold)){children(node).forEach{inline(it,onLink)}}
        is Emphasis -> withStyle(SpanStyle(fontStyle=FontStyle.Italic)){children(node).forEach{inline(it,onLink)}}
        is Strikethrough -> withStyle(SpanStyle(textDecoration=TextDecoration.LineThrough)){children(node).forEach{inline(it,onLink)}}
        is Code -> withStyle(SpanStyle(fontFamily=FontFamily.Monospace,background=soft)){append(node.literal)}
        is Link -> {
            val url=safeLink(node.destination)
            if(url==null)children(node).forEach{inline(it,onLink)}
            else { pushLink(LinkAnnotation.Url(url,TextLinkStyles(style=SpanStyle(color=Color(0xff77628e),textDecoration=TextDecoration.Underline)),LinkInteractionListener{onLink(url)}));children(node).forEach{inline(it,onLink)};pop() }
        }
        is HtmlInline -> append(node.literal) // literal text, never executable markup
        else -> children(node).forEach{inline(it,onLink)}
    }
}
@Composable fun AgentMarkdown(source:String,onLink:(String)->Unit,onHold:()->Unit={}) {
    val doc=remember(source){markdownParser.parse(source)}
    Column(Modifier.fillMaxWidth().pointerInput(source){detectTapGestures(onLongPress={onHold()})},verticalArrangement=Arrangement.spacedBy(7.dp)) {
        children(doc).forEach{MarkdownBlock(it,onLink)}
    }
}
@Composable private fun MarkdownBlock(node:Node,onLink:(String)->Unit) {
    when(node){
        is Heading -> {val size=(22-node.level*1.5f).coerceAtLeast(14f);BasicText(buildAnnotatedString{children(node).forEach{inline(it,onLink)}},style=TextStyle(color=ink,fontSize=size.sp,lineHeight=(size+6).sp,fontWeight=FontWeight.Bold))}
        is Paragraph -> BasicText(buildAnnotatedString{children(node).forEach{inline(it,onLink)}},style=TextStyle(color=ink,fontSize=14.sp,lineHeight=22.sp))
        is BulletList,is OrderedList -> Column(verticalArrangement=Arrangement.spacedBy(5.dp)){
            val start=(node as? OrderedList)?.markerStartNumber?:1
            children(node).forEachIndexed{index,item->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                BasicText(if(node is OrderedList)"${start+index}." else "•",style=TextStyle(color=ink,fontSize=14.sp,lineHeight=22.sp))
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){children(item).forEach{MarkdownBlock(it,onLink)}}
            }}
        }
        is BlockQuote -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Box(Modifier.width(3.dp).height(25.dp).background(Color(0xffc6bbc8)))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){children(node).forEach{MarkdownBlock(it,onLink)}}
        }
        is FencedCodeBlock,is IndentedCodeBlock -> {
            val code=if(node is FencedCodeBlock)node.literal else (node as IndentedCodeBlock).literal
            Box(Modifier.fillMaxWidth().background(soft).padding(8.dp).horizontalScroll(rememberScrollState())){BasicText(code.trimEnd(),style=TextStyle(color=ink,fontFamily=FontFamily.Monospace,fontSize=12.sp,lineHeight=18.sp),softWrap=false)}
        }
        is ThematicBreak -> Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xffdcd3df)))
        is HtmlBlock -> BasicText(node.literal,style=TextStyle(color=muted,fontSize=13.sp))
        else -> Column(verticalArrangement=Arrangement.spacedBy(5.dp)){children(node).forEach{MarkdownBlock(it,onLink)}}
    }
}
