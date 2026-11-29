/* FMV Portfolio V3 extraction. Source: Lily1788/dreamscape@2c0487a617a5a1ce0cdb50f81e9b8ea0eb9a21dc / portfolio/v3/motion.js.
   All DOM targets are explicit opt-in. Use on individual items, not both parent and descendants. */
export const EASING='cubic-bezier(.21,.74,.25,1)';
export function enoughVisible(rect,view){
  return rect.height>0 && rect.width>0 && Math.max(0,Math.min(rect.bottom,view.bottom)-Math.max(rect.top,view.top))>=Math.min(rect.height*.18,view.height*.12,72);
}
export function outside(rect,view,margin=40){return rect.bottom<view.top-margin || rect.top>view.bottom+margin;}
export function staggerDelay(index,{hero=false,mobile=false,intro=false}={}){
  return hero?(intro?350:0)+Math.min(index*(mobile?110:130),520):Math.min(index*145,290);
}
export function directionalVector(direction,mobile=false){
  const x=mobile?18:38,y=mobile?36:54;
  return ({left:[-x,0],right:[x,0],up:[0,y]})[direction]||[0,y];
}
export function heroVector(role,mobile=false){
  const x=mobile?30:52,y=mobile?38:58;
  return ({header:[0,-(mobile?12:18)],intro:[-x,y*.55],pet:[x,-y*.60],diary:[-x,0],music:[x,0],motion:[-x*.80,y*.80],dream:[x*.80,y*.80],love:[0,y]})[role]||[0,y];
}
export function mountPortfolioReveal(elements){
  const targets=[...new Set(elements)];
  if(targets.some(el=>targets.some(other=>other!==el&&other.contains(el))))throw Error('Choose leaf content blocks; do not animate nested targets');
  if(!targets.length||typeof Element.prototype.animate!=='function')return {dispose(){}};
  const reduced=matchMedia('(prefers-reduced-motion: reduce)'),mobile=matchMedia('(max-width:760px)');
  const states=new Map(targets.map(el=>[el,{phase:'waiting',animation:null,opacity:el.style.opacity}]));
  let frame=0,disposed=false;
  const removers=[];
  const listen=(obj,type,fn,options)=>{if(!obj?.addEventListener)return;obj.addEventListener(type,fn,options);removers.push(()=>obj.removeEventListener(type,fn,options));};
  function view(){const vv=window.visualViewport;const top=vv?.offsetTop||0,height=vv?.height||innerHeight;return {top,bottom:top+height,height};}
  function stop(s){if(s.animation)s.animation.cancel();s.animation=null;}
  function hide(el,s){stop(s);s.phase='waiting';el.style.opacity='0';}
  function show(el,delay=0){
    const s=states.get(el);if(s.phase!=='waiting')return;
    s.phase='shown';el.style.opacity=s.opacity; if(reduced.matches)return;
    const role=el.dataset.fmvHero,vector=role?heroVector(role,mobile.matches):directionalVector(el.dataset.fmvDirection,mobile.matches);
    const duration=role==='header'?850:role==='intro'||role==='pet'?1200:el.dataset.fmvCopy!==undefined?1250:1150;
    const [x,y]=vector;
    s.animation=el.animate([{opacity:0,translate:x+'px '+y+'px'},{opacity:1,translate:'0px 0px'}],{duration,delay,easing:EASING,fill:'backwards'});
    const animation=s.animation;animation.onfinish=()=>{if(s.animation===animation)s.animation=null;};
  }
  function scan(){
    frame=0;if(disposed||reduced.matches)return;
    const v=view(),entering=[];
    for(const [el,s] of states){const rect=el.getBoundingClientRect();if(!rect.height||!rect.width)continue;
      if(s.phase==='shown'&&outside(rect,v))hide(el,s);
      if(s.phase==='waiting'&&enoughVisible(rect,v))entering.push({el,rect});
    }
    entering.sort((a,b)=>Math.abs(a.rect.top-b.rect.top)<12?a.rect.left-b.rect.left:a.rect.top-b.rect.top);
    const intro=entering.some(({el})=>['intro','pet'].includes(el.dataset.fmvHero));
    const cards=entering.filter(({el})=>el.dataset.fmvHero&&!['header','intro','pet'].includes(el.dataset.fmvHero));
    const groups=new Map();
    for(const {el} of entering){const role=el.dataset.fmvHero;
      if(role==='header')show(el,0);
      else if(role==='intro')show(el,90);
      else if(role==='pet')show(el,180);
      else if(role)show(el,staggerDelay(cards.findIndex(x=>x.el===el),{hero:true,mobile:mobile.matches,intro}));
      else {const n=groups.get(el.parentElement)||0;groups.set(el.parentElement,n+1);show(el,staggerDelay(n));}
    }
  }
  function schedule(){if(!disposed&&!frame)frame=requestAnimationFrame(scan);}
  function configure(){for(const [el,s] of states){stop(s);if(reduced.matches){s.phase='shown';el.style.opacity=s.opacity;}else hide(el,s);}schedule();}
  listen(window,'scroll',schedule,{passive:true});listen(window,'resize',schedule,{passive:true});
  listen(window.visualViewport,'resize',schedule,{passive:true});listen(window.visualViewport,'scroll',schedule,{passive:true});
  listen(window,'pageshow',schedule);listen(document,'load',schedule,true);listen(reduced,'change',configure);
  listen(document,'focusin',e=>{for(const el of targets)if(el.contains(e.target)){show(el,0);const s=states.get(el);stop(s);el.style.opacity=s.opacity;break;}});
  const ro=typeof ResizeObserver==='function'?new ResizeObserver(schedule):null;
  targets.forEach(el=>ro?.observe(el));configure();
  return {dispose(){disposed=true;if(frame)cancelAnimationFrame(frame);ro?.disconnect();removers.forEach(fn=>fn());for(const [el,s] of states){stop(s);el.style.opacity=s.opacity;}}};
}
