// Extracted allowlisted DOM reconstruction from Nexa Stable 1.0.72. Inject a trusted Markdown parser, never model HTML.
 const tags=new Set(['P','STRONG','B','EM','I','DEL','S','H1','H2','H3','H4','H5','H6','UL','OL','LI','BLOCKQUOTE','PRE','CODE','A','HR','BR','TABLE','THEAD','TBODY','TFOOT','TR','TH','TD']);
 function safeUrl(raw){try{const url=new URL(raw);return ['http:','https:'].includes(url.protocol)?url.href:null;}catch(_){return null;}}
 function clean(node,parent){
  if(node.nodeType===3){parent.append(document.createTextNode(node.nodeValue));return;}
  if(node.nodeType!==1)return;
  if(!tags.has(node.tagName)){if(!['SCRIPT','STYLE','IFRAME','OBJECT','EMBED','SVG','IMG'].includes(node.tagName))for(const child of node.childNodes)clean(child,parent);return;}
  const el=document.createElement(node.tagName.toLowerCase());
  if(node.tagName==='A'){const href=safeUrl(node.getAttribute('href'));if(href){el.href=href;el.rel='noopener noreferrer';el.target='_blank';}}
  if(node.tagName==='OL'){const n=Number(node.getAttribute('start'));if(Number.isInteger(n)&&n>0&&n<100000)el.start=n;}
  for(const child of node.childNodes)clean(child,el);parent.append(el);
 }
export function makeMarkdownRenderer(parse){return (target,text)=>{const body=document.createElement('div');try{if(typeof parse!=='function')throw Error('parser unavailable');const tmp=document.createElement('template');tmp.innerHTML=parse(String(text));for(const child of tmp.content.childNodes)clean(child,body);}catch(_){body.textContent=String(text);body.style.whiteSpace='pre-wrap';}target.replaceChildren(body);};}
