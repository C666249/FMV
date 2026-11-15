package com.c666249.lexi

import android.content.Context
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.commonmark.ext.gfm.strikethrough.Strikethrough
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension
import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.Link
import org.commonmark.node.ListItem
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text as MdText
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.Parser

/** Embedded genuine Jetpack Compose rich-text renderer for Lexi's Java screens. */
object LexiMarkdown {
    @JvmStatic fun create(context: Context, markdown: String, foreground: Int): View =
        ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent { MarkdownDocument(markdown, Color(foreground)) }
        }
}

private val parser = Parser.builder()
    .extensions(listOf(StrikethroughExtension.create())).build()

private fun descendants(node: Node): List<Node> {
    val result=ArrayList<Node>()
    var n=node.firstChild
    while(n!=null){result.add(n);n=n.next}
    return result
}

private fun AnnotatedString.Builder.appendInlineNode(n: Node) {
    when(n) {
        is MdText -> append(n.literal)
        is Code -> {
            pushStyle(SpanStyle(fontFamily=FontFamily.Monospace,
                color=Color(0xff275b4e),background=Color(0xffedf2ed)))
            append(n.literal);pop()
        }
        is StrongEmphasis -> {
            pushStyle(SpanStyle(fontWeight=FontWeight.Bold))
            descendants(n).forEach{appendInlineNode(it)};pop()
        }
        is Emphasis -> {
            pushStyle(SpanStyle(fontStyle=FontStyle.Italic))
            descendants(n).forEach{appendInlineNode(it)};pop()
        }
        is Strikethrough -> {
            pushStyle(SpanStyle(textDecoration=TextDecoration.LineThrough))
            descendants(n).forEach{appendInlineNode(it)};pop()
        }
        is Link -> {
            pushStringAnnotation("URL",n.destination)
            pushStyle(SpanStyle(color=Color(0xff2b6656),
                textDecoration=TextDecoration.Underline))
            descendants(n).forEach{appendInlineNode(it)};pop();pop()
        }
        is HardLineBreak -> append("\n")
        is SoftLineBreak -> append(" ")
        else -> descendants(n).forEach{appendInlineNode(it)}
    }
}
private fun inlineText(n: Node): AnnotatedString =
    buildAnnotatedString { descendants(n).forEach{appendInlineNode(it)} }

@Composable
private fun Inline(n: Node,foreground: Color,size: Int=14,bold: Boolean=false) {
    val rich=remember(n){inlineText(n)}
    val opener=LocalUriHandler.current
    ClickableText(rich,modifier=Modifier.fillMaxWidth().padding(vertical=3.dp),
        style=TextStyle(color=foreground,fontSize=size.sp,lineHeight=(size*1.55f).sp,
            fontWeight=if(bold)FontWeight.SemiBold else FontWeight.Normal),
        onClick={index ->
            val url=rich.getStringAnnotations("URL",index,index).firstOrNull()?.item
            if(url!=null&&(url.startsWith("https://")||url.startsWith("http://"))) {
                try{opener.openUri(url)}catch(_:Exception){}
            }
        })
}
@Composable
private fun CodeBlock(raw: String) {
    Box(Modifier.fillMaxWidth().padding(vertical=6.dp)
        .background(Color(0xffedf1ed),RoundedCornerShape(9.dp))
        .horizontalScroll(rememberScrollState()).padding(12.dp)) {
        Text(raw.trimEnd(),fontSize=12.sp,lineHeight=18.sp,
            color=Color(0xff29483d),fontFamily=FontFamily.Monospace)
    }
}
@Composable
private fun Blocks(parent: Node,foreground: Color) {
    for(n in descendants(parent))when(n){
        is Paragraph -> Inline(n,foreground)
        is Heading -> {
            Inline(n,foreground,when(n.level){1->23;2->20;3->18;4->16;else->15},true)
            Spacer(Modifier.height(3.dp))
        }
        is BulletList -> Column(Modifier.fillMaxWidth().padding(start=4.dp,top=3.dp,bottom=5.dp)){
            for(item in descendants(n))Row(Modifier.fillMaxWidth()){
                Text("•",color=Color(0xff2b6656),fontSize=16.sp,
                    modifier=Modifier.width(21.dp))
                Column(Modifier.weight(1f)){Blocks(item,foreground)}
            }
        }
        is OrderedList -> {
            var number=n.startNumber
            Column(Modifier.fillMaxWidth().padding(start=4.dp,top=3.dp,bottom=5.dp)){
                for(item in descendants(n))Row(Modifier.fillMaxWidth()){
                    Text((number++).toString()+".",fontSize=13.sp,
                        color=Color(0xff2b6656),modifier=Modifier.width(27.dp))
                    Column(Modifier.weight(1f)){Blocks(item,foreground)}
                }
            }
        }
        is ListItem -> Blocks(n,foreground)
        is BlockQuote -> Column(Modifier.fillMaxWidth().padding(vertical=5.dp)
            .border(1.dp,Color(0xffd7e2d7),RoundedCornerShape(8.dp))
            .background(Color(0xfff0f5ef),RoundedCornerShape(8.dp))
            .padding(horizontal=12.dp,vertical=7.dp)){Blocks(n,foreground)}
        is FencedCodeBlock -> CodeBlock(n.literal)
        is IndentedCodeBlock -> CodeBlock(n.literal)
        is ThematicBreak -> {
            Spacer(Modifier.height(7.dp))
            HorizontalDivider(thickness=1.dp,color=Color(0xffd9e1d8))
            Spacer(Modifier.height(7.dp))
        }
        else -> if(n.firstChild!=null)Blocks(n,foreground)
    }
}
@Composable
private fun MarkdownDocument(raw: String,foreground: Color) {
    val ast=remember(raw){parser.parse(LexiTextFormat.markdown(raw))}
    Column(Modifier.fillMaxWidth()){Blocks(ast,foreground)}
}
