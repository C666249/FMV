// FMV-AGENT-STARFLOW-001 · exact particle parameters extracted from Study Hub d71ec4675185bae715ef372c52e3225de9766caf
export function createEnergyFlow(doc=globalThis.document){
 const el=(tag,cls)=>{const e=doc.createElement(tag);e.className=cls;return e};
 const flow=el('span','fmv-energy-flow');flow.setAttribute('aria-hidden','true');flow.dataset.active='false';
 const particles=[[25,1.3,1.62,-.18,.58],[67,2.1,2.18,-1.41,.78],[42,1.4,1.36,-.83,.65],[75,1.6,2.45,-1.02,.48],[33,2.3,1.85,-1.2,.86],[54,1.2,1.48,-.56,.55]];
 for(const [y,size,duration,delay,opacity] of particles){
  const lane=el('span','fmv-energy-lane'),spark=el('i','fmv-energy-spark');
  lane.style.setProperty('--spark-y',y+'%');lane.style.setProperty('--spark-size',size+'px');
  lane.style.setProperty('--spark-duration',duration+'s');lane.style.setProperty('--spark-delay',delay+'s');lane.style.setProperty('--spark-alpha',String(opacity));
  lane.append(spark);flow.append(lane)
 }
 return flow
}
export function setEnergyFlowActive(flow,active){flow.dataset.active=String(Boolean(active));}

// Reusable focus-preserving range/level adapter. Native keyboard and desktop range
// behavior are retained unless the composer currently owns text focus.
// Host supplies preview(value), commit(value), cancel(), and isOpen()/isBusy().
export function bindEffortFocus({composer,trigger,popover,rail,slider,preview,commit,cancel,isOpen=()=>true,isBusy=()=>false}){
 const doc=composer.ownerDocument;let pointer=null;const off=[];
 const on=(el,type,fn)=>{el.addEventListener(type,fn);off.push(()=>el.removeEventListener(type,fn))};
 const focused=()=>doc.activeElement===composer;
 function keep(e){if(focused()&&e.target.closest?.('button'))e.preventDefault()}
 for(const type of ['pointerdown','mousedown']){on(trigger,type,keep);on(popover,type,keep)}
 on(slider,'mousedown',e=>{if(focused())e.preventDefault()});
 function valueAt(x){const r=rail.getBoundingClientRect(),cap=Math.min(r.height/2,r.width/2);return 2*Math.max(0,Math.min(1,(x-r.left-cap)/Math.max(1,r.width-2*cap)))}
 function release(){const id=pointer;pointer=null;try{if(id!==null&&slider.hasPointerCapture(id))slider.releasePointerCapture(id)}catch(_){}}
 on(slider,'pointerdown',e=>{
  if(!focused()||!e.isPrimary||e.button!==0||!isOpen()||isBusy())return;
  e.preventDefault();pointer=e.pointerId;try{slider.setPointerCapture(pointer)}catch(_){}popover.classList.add('is-dragging');preview(valueAt(e.clientX))
 });
 on(slider,'pointermove',e=>{if(pointer===null||pointer!==e.pointerId)return;e.preventDefault();preview(valueAt(e.clientX))});
 on(slider,'pointerup',e=>{if(pointer===null||pointer!==e.pointerId)return;e.preventDefault();const value=valueAt(e.clientX);release();popover.classList.remove('is-dragging');if(isOpen()&&!isBusy())commit(Math.round(value));else cancel?.()});
 function abort(){if(pointer===null)return;release();popover.classList.remove('is-dragging');cancel?.()}
 on(slider,'pointercancel',abort);on(slider,'lostpointercapture',e=>{if(pointer===e.pointerId)abort()});
 return {isDragging:()=>pointer!==null,cancel:abort,destroy(){abort();off.splice(0).forEach(fn=>fn())}}
}
