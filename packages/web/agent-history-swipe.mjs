// FMV history swipe · adapted from Study Hub d71ec4675185bae715ef372c52e3225de9766caf.
// Pure direction classification plus optional host-controlled pointer binding.
export const HISTORY_SLOP=12,HISTORY_COMMIT=56,HISTORY_SLOPE=Math.tan(Math.PI/10);
export function historyAxis(g,x,y,selected=false){
 const dx=x-g.x,dy=y-g.y,forward=g.closing?-dx:dx;
 if(selected){g.axis='y';return {g,dx,dy,forward}}
 if(!g.axis&&Math.hypot(dx,dy)>=HISTORY_SLOP)g.axis=forward>0&&Math.abs(dy)<=forward*HISTORY_SLOPE?'x':'y';
 if(g.axis==='x'){
  if(forward<0||Math.abs(dy)>forward*HISTORY_SLOPE+4||g.peak-forward>HISTORY_SLOP)g.axis='y';
  g.peak=Math.max(g.peak,forward)
 }
 return {g,dx,dy,forward}
}
export function shouldCommitHistory(v){return !!v&&v.g.axis==='x'&&v.forward>=HISTORY_COMMIT&&Math.abs(v.dy)<=v.forward*HISTORY_SLOPE}
export function bindHistorySwipe({panel,log,getHistory,onOpen,onClose,blocked=()=>false,selection=()=>String(panel.ownerDocument.defaultView?.getSelection?.()||'').trim()}){
 let g=null,suppress=0;const off=[];
 const on=(type,fn,options)=>{panel.addEventListener(type,fn,options);off.push(()=>panel.removeEventListener(type,fn,options))};
 const excluded='input,textarea,[contenteditable],a,button,.agent-rich-table-scroll,.fmv-output-viewport,.agent-rich-code,pre,.agent-panel-grab,.map-agent-form,.agent-effort-popover,.agent-effort-trigger';
 on('pointerdown',e=>{
  if(!e.isPrimary){g=null;return}g=null;suppress=0;if(e.pointerType==='mouse'||blocked()||selection())return;
  const sheet=getHistory(),closing=!!sheet,skip=closing?excluded.replace(',button,',',button:not(.agent-session-open),'):excluded;
  if(e.target.closest?.(skip)||(closing?!sheet.contains(e.target):!log.contains(e.target)))return;
  g={id:e.pointerId,x:e.clientX,y:e.clientY,axis:null,closing,peak:0};
 },{passive:true});
 function classify(e){return g&&g.id===e.pointerId?historyAxis(g,e.clientX,e.clientY,!!selection()):null}
 on('pointermove',classify,{passive:true});
 on('pointercancel',e=>{if(g?.id===e.pointerId)g=null},{passive:true});
 on('pointerup',e=>{const v=classify(e);if(g?.id===e.pointerId)g=null;if(!shouldCommitHistory(v)||blocked()||selection())return;suppress=performance.now()+300;if(v.g.closing){if(getHistory())onClose()}else if(!getHistory())onOpen()},{passive:true});
 on('click',e=>{if(e.detail&&performance.now()<suppress){suppress=0;e.preventDefault();e.stopImmediatePropagation()}},true);
 return ()=>{g=null;off.splice(0).forEach(fn=>fn())}
}
