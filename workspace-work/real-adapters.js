/* New adapters use the actual FMV motion models / PDV geometry, not an animation stand-in. */
const WORK_EXTRA={
 'FMV-HERO-CONTINUITY-001':'hero','FMV-GAUGE-SLOSH-001':'slosh',
 'FMV-DRAG-REORDER-001':'reorder','FMV-DRAG-YIELD-001':'reorder',
 'FMV-WEB-REVEAL-ONCE-001':'viewport','FMV-WEB-PRESS-001':'press',
 'FMV-WEB-GUIDE-GROW-001':'guide','FMV-WEB-COUNT-001':'count',
 'FMV-DISCLOSURE-TODO-001':'cascade'
};
function mountExtra(stage,type,p){
 const host=el('div','extra-canvas');stage.append(host);let cancel=()=>{},raf=0;
 if(type==='slosh'){
  const box=el('div','extra-liquid');host.append(box);box.innerHTML='<svg viewBox="0 0 100 100" preserveAspectRatio="none"><path fill="#88cff2"/></svg>';
  const path=box.querySelector('path');let x=.25,v=0,target=p.target,last=0,elapsed=0;
  const paint=()=>path.setAttribute('d',FMVPhysics.surfacePath(x,v,elapsed));paint();
  stage._play=()=>{cancelAnimationFrame(raf);target=x>.5?.22:p.target;last=0;elapsed=0;
   function tick(now){if(!stage.isConnected)return;const dt=last?Math.min(.04,(now-last)/1000):0;last=now;elapsed+=dt;
    if(reduced()){x=target;v=0;paint();return;}
    let remain=dt;while(remain>1e-7){const h=Math.min(remain,1/120);remain-=h;const a=(target-x)*p.spring*p.spring-2*p.damping*p.spring*v;v+=a*h;x+=v*h;}
    paint();if(elapsed<4&&(Math.abs(x-target)>.0005||Math.abs(v)>.003))raf=requestAnimationFrame(tick);else{x=target;v=0;paint();}}
   raf=requestAnimationFrame(tick);
  };stage.onclick=()=>stage._play();host.append(el('p','note','点击液面改变目标；固定外壳，独立液面位置与速度状态。'));
 }
 if(type==='reorder'){
  const list=el('div');host.append(list);['A · 长按把手','B · 邻项提前让开','C · 落位后提交','D · 保留项目身份'].forEach((t,i)=>{const row=el('div','extra-row');row.dataset.reorderItem='';row.dataset.id=String(i);const handle=el('button');handle.dataset.reorderHandle='';handle.setAttribute('aria-label','拖拽 '+t);handle.append(icon('menu'));row.append(el('span','',t),handle);list.append(row);});
  const output=el('p','note','长按把手拖动，或聚焦把手用上下方向键排序。');host.append(output);
  const controller=FMVReorder.enableReorder(list,{holdMs:p.holdMs,onCommit:(from,to)=>output.textContent='已提交顺序：'+[...list.children].map(n=>n.dataset.id).join(' / '),onAnnounce:t=>output.textContent=t});
  cancel=controller;
 }
 if(type==='viewport'){
  const scroller=el('div','extra-scroll');host.append(scroller);scroller.append(el('p','note','在此独立视口滚动；卡片在下方 1/3 随滚动渐显。'));
  const nodes=Array.from({length:8},(_,i)=>el('div','extra-card','真实视口 · '+(i+1)));nodes.forEach(n=>scroller.append(n));const seen=new Set();
  const paint=()=>{const v=scroller.getBoundingClientRect(),height=scroller.clientHeight,top=v.top+scroller.clientTop,bottom=top+height;nodes.forEach(n=>{if(seen.has(n))return;const rect=n.getBoundingClientRect();const atEnd=scroller.scrollTop+height>=scroller.scrollHeight-2;const progress=atEnd?1:Math.max(0,Math.min(1,(bottom-rect.top)/(height*p.band)));n.style.opacity=String(progress);n.style.transform='translateY('+p.lift*(1-progress)+'px)';if(progress===1)seen.add(n);});};scroller.onscroll=paint;paint();
 }
 if(type==='hero'){
  const card=el('button','extra-hero','同一个对象 · 点击生长');host.append(card);let open=false,modal,anim=null,ghost=null;
  const flip=()=>{anim?.cancel();ghost?.remove();card.style.visibility='';const from=open?modal:card,fromRect=from.getBoundingClientRect();const to=open?card:el('button','extra-hero-modal','详情 · 点击逆向归位');if(!open){modal=to;stage.append(modal);modal.onclick=flip;}const toRect=to.getBoundingClientRect();const clone=el('div','extra-hero', '同一个对象');ghost=clone;document.body.append(clone);Object.assign(clone.style,{position:'fixed',zIndex:100,pointerEvents:'none',margin:0});const key=(r,radius)=>({left:r.left+'px',top:r.top+'px',width:r.width+'px',height:r.height+'px',borderRadius:radius+'px'});Object.assign(clone.style,key(fromRect,open?p.radius:12));from.style.visibility='hidden';to.style.visibility='hidden';const closing=open;open=!open;
   anim=clone.animate([key(fromRect,closing?p.radius:12),key(toRect,closing?12:p.radius)],{duration:reduced()?0:closing?p.closeMs:p.duration,easing:'cubic-bezier(.22,1,.36,1)',fill:'forwards'});anim.onfinish=()=>{clone.remove();to.style.visibility='';if(closing){modal.remove();modal=null;}else card.style.visibility='hidden';};};card.onclick=flip;cancel=()=>{anim?.cancel();ghost?.remove();};
 }
 if(type==='press'){const button=el('button','extra-card','按住，再松开');button.style.transition='transform '+p.duration+'ms cubic-bezier(.22,1,.36,1)';button.onpointerdown=()=>button.style.transform='scale('+p.scale+')';button.onpointerup=button.onpointerleave=button.onpointercancel=()=>button.style.transform='';host.append(button);}
 if(type==='guide'){host.innerHTML='<svg viewBox="0 0 240 180" width="100%"><path d="M0 165H240" stroke="#a2b9cb"/></svg>';const controller=FMVPhysics.growGuide(host.firstChild,{x:120,yTop:20,yBottom:165,duration:p.duration});controller.line.setAttribute('stroke-width',p.width);stage._play=()=>controller.show(reduced());stage.onclick=()=>stage._play();stage._play();cancel=()=>controller.dispose();}
 if(type==='count'){const number=el('div','extra-card','0');host.append(number);stage._play=()=>FMVPhysics.countTo(number,Number(number.textContent.replace(/,/g,''))>100?0:p.target,{duration:reduced()?0:p.duration});stage.onclick=()=>stage._play();cancel=()=>number.__fmvCancel?.();}
 if(type==='cascade'||type==='ripple'){
  stage.innerHTML=FMVScenes.html({id:type==='cascade'?'FMV-DISCLOSURE-CASCADE-001':'FMV-MODE-RIPPLE-MASK-001'});FMVScenes.init(stage,{id:type==='cascade'?'FMV-DISCLOSURE-CASCADE-001':'FMV-MODE-RIPPLE-MASK-001'});applySceneCSS(stage,type,p);stage._play=e=>FMVScenes.trigger(stage,e);stage.onclick=e=>stage._play(e);
 }
 return ()=>{cancel();cancelAnimationFrame(raf);stage.onclick=null;stage.querySelectorAll('*').forEach(n=>n.getAnimations().forEach(a=>a.cancel()));};
}
