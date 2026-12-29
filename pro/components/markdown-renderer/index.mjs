import MarkdownIt from 'markdown-it';
import katex from 'katex';
const MATH='http://www.w3.org/1998/Math/MathML', HTML='http://www.w3.org/1999/xhtml';
const ALLOWED=new Set('p h1 h2 h3 h4 h5 h6 ul ol li blockquote pre code strong em s del hr br table thead tbody tr th td a span div sup sub kbd mark input'.split(' '));
const MATH_ALLOWED=new Set('math semantics mrow mi mn mo mtext mspace mfrac msqrt mroot msup msub msubsup munder mover munderover mtable mtr mtd mpadded mphantom menclose mstyle mmultiscripts mprescripts none'.split(' '));
const MATH_ATTR=new Set('display mathvariant stretchy symmetric fence separator lspace rspace minsize maxsize accent accentunder columnalign rowalign columnspacing rowspacing width height depth voffset linethickness notation scriptlevel displaystyle'.split(' '));
function mathHTML(tex,display){
 if(!tex || tex.length>4000)return null;
 try{return katex.renderToString(tex,{output:'mathml',displayMode:display,throwOnError:true,trust:false,strict:'ignore',maxExpand:200,maxSize:12});}catch{return null;}
}
function esc(s){return s.replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
function delimiter(src,pos,open,close){
 if(!src.startsWith(open,pos))return null;
 const begin=pos+open.length;
 if(open==='$'&&(src[begin]==='$'||/\s/.test(src[begin]||' ')))return null;
 let end=begin;
 while((end=src.indexOf(close,end))>=0){
  if(end>begin&&src[end-1]!=='\\'&&!(open==='$'&&(/\s/.test(src[end-1])||/\d/.test(src[end+1]||''))))return {tex:src.slice(begin,end),end:end+close.length};
  end++;
 }return null;
}
function configure({math=true,breaks=false}={}){
 const md=new MarkdownIt({html:false,linkify:true,typographer:false,breaks});
 md.inline.ruler.before('escape','fmv_inline',(state,silent)=>{
  const src=state.src,p=state.pos;
  const br=src.slice(p).match(/^(?:<br\s*\/?>|&lt;br\s*\/?&gt;)/i);
  if(br){if(!silent){const t=state.push('hardbreak','br',0);t.markup=br[0]}state.pos+=br[0].length;return true;}
  const safe=src.slice(p).match(/^<(sup|sub|kbd|mark)>([^\n]*?)<\/\1>/i);
  if(safe){if(!silent){const t=state.push('fmv_safe','',0);t.meta={tag:safe[1].toLowerCase(),body:safe[2]};}state.pos+=safe[0].length;return true;}
  if(src.startsWith('==',p)){const end=src.indexOf('==',p+2);if(end>p+2&&!src.slice(p+2,end).includes('\n')){
   if(!silent){const t=state.push('fmv_safe','',0);t.meta={tag:'mark',body:src.slice(p+2,end)};}state.pos=end+2;return true;}}
  if(math)for(const [open,close,display] of [['$$','$$',true],['\\[','\\]',true],['\\(','\\)',false],['$','$',false]]){
   const m=delimiter(src,p,open,close);if(!m||(!display&&m.tex.includes('\n')))continue;
   if(!silent){const t=state.push('fmv_math','',0);t.meta={tex:m.tex,display,raw:src.slice(p,m.end)};}state.pos=m.end;return true;
  }return false;
 });
 // markdown-it text scanning stops at these syntax punctuation characters; the inline rule consumes only exact allowlisted forms.
 md.renderer.rules.fmv_safe=(tokens,i,options,env)=>{const {tag,body}=tokens[i].meta;const depth=env.fmvInlineDepth||0;let inner=esc(body);if(depth<8&&body.length<=4000){env.fmvInlineDepth=depth+1;try{inner=md.renderInline(body,env);}finally{env.fmvInlineDepth=depth;}}return '<'+tag+'>'+inner+'</'+tag+'>';};
 md.renderer.rules.fmv_math=(tokens,i)=>{const {tex,display,raw}=tokens[i].meta;const rendered=mathHTML(tex,display);return rendered?'<span class="fmv-math-'+(display?'display':'inline')+'">'+rendered+'</span>':esc(raw);};
 if(math)md.block.ruler.before('fence','fmv_math_block',(state,start,end,silent)=>{
  if(state.sCount[start]-state.blkIndent>=4)return false;
  const line=n=>state.src.slice(state.bMarks[n]+state.tShift[n],state.eMarks[n]);
  const opening=line(start).trim();if(opening!=='$$'&&opening!=='\\[')return false;
  const close=opening==='$$'?'$$':'\\]';let next=start+1;
  for(;next<end&&line(next).trim()!==close;next++);if(next===end)return false;if(silent)return true;
  const t=state.push('fmv_math','',0);t.block=true;t.map=[start,next+1];t.meta={tex:Array.from({length:next-start-1},(_,i)=>line(start+i+1)).join('\n'),display:true,raw:Array.from({length:next-start+1},(_,i)=>line(start+i)).join('\n')};state.line=next+1;return true;
 },{alt:['paragraph','reference','blockquote','list']});
 md.core.ruler.after('inline','fmv_tasks',state=>{
  for(let i=2;i<state.tokens.length;i++){const t=state.tokens[i];if(t.type!=='inline'||state.tokens[i-1]?.type!=='paragraph_open'||state.tokens[i-2]?.type!=='list_item_open')continue;
   const first=t.children?.[0],m=first?.type==='text'&&first.content.match(/^\[([ xX])\][ \t]+/);if(!m)continue;first.content=first.content.slice(m[0].length);const check=new state.Token('fmv_task','',0);check.meta={checked:m[1]!==' '};t.children.unshift(check);}
 });
 md.renderer.rules.fmv_task=(tokens,i)=>'<input type="checkbox" disabled'+(tokens[i].meta.checked?' checked':'')+'> ';
 md.renderer.rules.image=(tokens,i)=>esc(tokens[i].content||tokens[i].attrGet('alt')||'');
 return md;
}
function safeURL(value){try{const u=new URL(value);return ['https:','http:','mailto:'].includes(u.protocol)?u.href:null;}catch{return null;}}
function copyNode(node,doc){
 if(node.nodeType===3)return doc.createTextNode(node.nodeValue);if(node.nodeType!==1)return null;
 const math=node.namespaceURI===MATH,tag=node.localName;
 if(math&&['annotation','annotation-xml'].includes(tag))return null;
 if(math?!MATH_ALLOWED.has(tag):node.namespaceURI!==HTML||!ALLOWED.has(tag))return doc.createTextNode(node.textContent||'');
 const out=math?doc.createElementNS(MATH,tag):doc.createElement(tag);
 for(const a of node.attributes){
  if(math&&MATH_ATTR.has(a.name))out.setAttribute(a.name,a.value);
  else if(!math&&a.name==='class'&&/^(?:fmv-math-(?:inline|display)|katex(?:-mathml)?|language-[\w+.-]+)$/.test(a.value))out.setAttribute('class',a.value);
  else if(tag==='a'&&a.name==='href'){const url=safeURL(a.value);if(url){out.setAttribute('href',url);out.setAttribute('rel','noopener noreferrer');}}
  else if(!math&&a.name==='title')out.setAttribute('title',a.value);
  else if(tag==='ol'&&a.name==='start'&&/^-?\d+$/.test(a.value))out.setAttribute('start',a.value);
  else if(tag==='input'&&a.name==='checked')out.setAttribute('checked','');
  else if((tag==='td'||tag==='th')&&a.name==='style'){const m=a.value.match(/^text-align:\s*(left|right|center);?$/);if(m)out.style.textAlign=m[1];}
 }if(tag==='input'){out.type='checkbox';out.disabled=true;}
 for(const child of node.childNodes){const safe=copyNode(child,doc);if(safe)out.append(safe);}return out;
}
export function createMarkdownRenderer(options={}){
 const md=configure(options);function render(source,document){
  if(!document?.createElement)throw new TypeError('DOM document required');
  if(typeof source!=='string'||source.length>200000)throw new RangeError('Markdown source exceeds 200000 characters or is not text');
  const template=document.createElement('template');template.innerHTML=md.render(source);
  const result=document.createDocumentFragment();for(const node of template.content.childNodes){const safe=copyNode(node,document);if(safe)result.append(safe);}return result;
 }
 function update(container,source){
  const fragment=render(source,container.ownerDocument);const next=[...fragment.childNodes],old=[...container.childNodes];let reused=0;
  while(reused<old.length&&reused<next.length&&old[reused].isEqualNode(next[reused]))reused++;
  for(let i=old.length-1;i>=reused;i--)old[i].remove();for(let i=reused;i<next.length;i++)container.append(next[i]);return {reused,changed:old.length-reused+next.length-reused};
 }
 return Object.freeze({render,update});
}
