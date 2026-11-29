// Source: Lily portfolio V3, 2026-11-29, commit 2c0487a617a5a1ce0cdb50f81e9b8ea0eb9a21dc.
// UI-only extraction; no portfolio content, personal assets, or business state.
export const EASING = 'cubic-bezier(.21,.74,.25,1)';
export function enoughVisible(rect, view) {
  if (!(rect.height > 0 && rect.width > 0 && view.height > 0)) return false;
  const overlap = Math.max(0, Math.min(rect.bottom,view.bottom)-Math.max(rect.top,view.top));
  return overlap >= Math.min(rect.height*.18,view.height*.12,72);
}
export function outsideRearm(rect,view) {
  return rect.bottom < view.top-40 || rect.top > view.bottom+40;
}
export function direction(role, narrow=false) {
  const x=narrow?18:38, y=narrow?36:54, hx=narrow?30:52, hy=narrow?38:58;
  const map={up:[0,y],left:[-x,0],right:[x,0],
    header:[0,-(narrow?12:18)],intro:[-hx,hy*.55],portrait:[hx,-hy*.60],
    'hero-left':[-hx,0],'hero-right':[hx,0],
    'hero-lower-left':[-hx*.8,hy*.8],'hero-lower-right':[hx*.8,hy*.8],'hero-bottom':[0,hy]};
  return map[role]||map.up;
}
export function visibleDelay(index, {hero=false,narrow=false,introVisible=false}={}) {
  return hero?(introVisible?350:0)+Math.min(index*(narrow?110:130),520):Math.min(index*145,290);
}
export function revealFrames(role,narrow) {
  const [x,y]=direction(role,narrow);
  return [{opacity:0,translate:x+'px '+y+'px'},{opacity:1,translate:'0px 0px'}];
}
export function attachPortfolioMotion(root, {selector='[data-fmv-reveal]'}={}) {
  const elements=[...root.querySelectorAll(selector)];
  if (typeof Element.prototype.animate!=='function') return ()=>{};
  if (elements.some(el=>elements.some(other=>other!==el&&other.contains(el)))) throw new Error('Select leaf reveal targets; never both parent and child.');
  const reduced=matchMedia('(prefers-reduced-motion: reduce)'), narrow=matchMedia('(max-width:760px)');
  const states=new Map(elements.map(el=>[el,{shown:false,animation:null}]));
  const role=el=>el.dataset.fmvReveal||'up';
  const heroCard=el=>role(el).startsWith('hero-');
  const intro=el=>['intro','portrait'].includes(role(el));
  let raf=0,disposed=false;
  function viewport() {const v=window.visualViewport;const top=v?v.offsetTop:0,height=v?v.height:innerHeight;return {top,bottom:top+height,height};}
  function reset(el,state,show=false) {
    state.animation?.cancel();state.animation=null;state.shown=show;
    el.classList.toggle('fmv-reveal-waiting',!show);
  }
  function show(el,delay=0) {
    const state=states.get(el);
    if(state.shown)return;
    state.shown=true;el.classList.remove('fmv-reveal-waiting');
    if(reduced.matches)return;
    const r=role(el),duration=r==='header'?850:intro(el)?1200:el.dataset.fmvCopy==='true'?1250:1150;
    const anim=el.animate(revealFrames(r,narrow.matches),{duration,delay,easing:EASING,fill:'backwards'});
    state.animation=anim;
    anim.onfinish=()=>{if(state.animation===anim)state.animation=null;};
  }
  function scan(){
    raf=0;if(disposed||reduced.matches)return;
    const view=viewport(),entering=[];
    for(const [el,state] of states){
      const rect=el.getBoundingClientRect();
      if(state.shown&&outsideRearm(rect,view))reset(el,state);
      if(!state.shown&&enoughVisible(rect,view))entering.push({el,rect});
    }
    entering.sort((a,b)=>Math.abs(a.rect.top-b.rect.top)<12?a.rect.left-b.rect.left:a.rect.top-b.rect.top);
    const groups=new Map(),introVisible=entering.some(({el})=>intro(el)),heroCards=entering.filter(({el})=>heroCard(el));
    for(const {el} of entering){
      const parent=el.parentElement,index=groups.get(parent)||0;groups.set(parent,index+1);
      const r=role(el);
      const delay=r==='header'?0:r==='intro'?90:r==='portrait'?180:heroCard(el)?visibleDelay(heroCards.findIndex(o=>o.el===el),{hero:true,narrow:narrow.matches,introVisible}):visibleDelay(index);
      show(el,delay);
    }
  }
  function schedule(){if(!disposed&&!raf)raf=requestAnimationFrame(scan);}
  function configure(){for(const [el,state] of states)reset(el,state,reduced.matches);schedule();}
  function focus(event){const el=event.target.closest?.(selector);if(states.has(el)){const state=states.get(el);reset(el,state,true);}}
  const listeners=[[window,'scroll'],[window,'resize'],[window,'pageshow'],[document,'load',true]];
  if(window.visualViewport)listeners.push([window.visualViewport,'resize'],[window.visualViewport,'scroll']);
  for(const [target,event,capture] of listeners)target.addEventListener(event,schedule,{passive:true,capture:!!capture});
  root.addEventListener('focusin',focus);
  reduced.addEventListener?.('change',configure);
  const ro=typeof ResizeObserver==='function'?new ResizeObserver(schedule):null;
  elements.forEach(el=>ro?.observe(el));
  configure();
  return ()=>{disposed=true;cancelAnimationFrame(raf);ro?.disconnect();for(const [target,event,capture] of listeners)target.removeEventListener(event,schedule,!!capture);root.removeEventListener('focusin',focus);reduced.removeEventListener?.('change',configure);for(const [el,state] of states)reset(el,state,true);};
}
