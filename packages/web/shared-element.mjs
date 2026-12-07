// Opt-in Web adapter. Host owns real content, routes, scroll, and focus.
// No arbitrary DOM cloning. Renderers create an inert proxy and paint its geometry.
import {validRect,trackFrame,damped,easeOut} from '../core/shared-element.mjs';
export const rectOf=el=>{if(!el?.isConnected)return null;const r=el.getBoundingClientRect();return {x:r.left,y:r.top,w:r.width,h:r.height}};
export function measureElement(el,{radius=0,baseline,fontSize}={}){
 const rect=rectOf(el);return validRect(rect)?{rect,radius,...(baseline==null?{}:{baseline,fontSize})}:null;
}
export function createHeroController({raf=requestAnimationFrame,caf=cancelAnimationFrame,reduced=()=>matchMedia('(prefers-reduced-motion: reduce)').matches,now=()=>performance.now()}={}){
 let jobs=new Map(),frameId=0,disposed=false;
 const owners=new Map();
 const restore=job=>{for(const [el,v] of job.hidden){if(owners.get(el)===job){el.style.visibility=v;owners.delete(el)}}job.hidden.clear()};
 const hide=(job,el)=>{if(!el)return;if(owners.has(el)&&owners.get(el)!==job)throw Error('shared endpoint is owned by another group');if(!job.hidden.has(el)){job.hidden.set(el,el.style.visibility);owners.set(el,job);el.style.visibility='hidden'}};
 const finish=(job,status)=>{
  if(jobs.get(job.id)!==job)return;
  jobs.delete(job.id);restore(job);
  for(const t of job.tracks){try{t.proxy.destroy()}catch{}}
  if(status!=='superseded'){try{job.done?.(status)}catch(e){console.error(e)}}
 };
 function schedule(){if(!frameId&&jobs.size&&!disposed)frameId=raf(tick)}
 function tick(time){
  frameId=0;const writes=[];
  // Phase 1: read every active anchor before any render writes.
  for(const job of [...jobs.values()]){
   try{
    let p=job.ms<=0?1:Math.max(0,Math.min(1,(time-job.start)/job.ms));
    const e=job.curve==='damped'?damped(p):easeOut(p);
    const targets=job.tracks.map(t=>({t,end:t.target(),start:t.liveSource?.()||t.from,el:t.targetElement?.()}));
    if(targets.some(x=>!validRect(x.end?.rect)||!validRect(x.start?.rect))){writes.push(()=>finish(job,'fallback'));continue}
    const frames=targets.map(x=>({ ...x,pose:trackFrame(x.start,x.end,e,x.t)}));
    writes.push(()=>{
     if(jobs.get(job.id)!==job)return;
     try{
      for(const x of frames){hide(job,x.el);x.t.current=x.pose;x.t.proxy.paint(x.pose,p)}
      if(p===1){
       // Hold exact target through a display turn. Re-read it again next frame.
       if(job.landing){finish(job,'landed')}else job.landing=true;
      }else job.landing=false;
     }catch{finish(job,'fallback')}
    });
   }catch{writes.push(()=>finish(job,'fallback'))}
  }
  for(const w of writes)w();schedule();
 }
 function start({id,tracks,ms=620,curve='damped',done}){
  if(disposed)throw Error('controller disposed');
  if(!id||!Number.isFinite(ms)||ms<0||!tracks.length||new Set(tracks.map(t=>t.id)).size!==tracks.length)throw Error('unique group/track IDs required');
  const old=jobs.get(id),saved=new Map(old?.tracks.map(t=>[t.id,t.current])||[]);
  // Keep sampled pose across same-ID retarget. A host must not reuse a track ID for a different object.
  if(old)finish(old,'superseded'); // same task: do not commit obsolete route via old done
  if(reduced()){done?.('reduced');return false}
  const job={id,tracks:[],hidden:new Map(),ms:Math.max(0,ms),curve,done,start:now(),landing:false};
  jobs.set(id,job);
  try{
   for(const spec of tracks){
    const from=saved.get(spec.id)||spec.from(),to=spec.target();
    if(!validRect(from?.rect)||!validRect(to?.rect))throw Error('missing bounds');
    const proxy=spec.createProxy(),t={...spec,from,proxy,current:from,liveSource:saved.has(spec.id)?null:spec.liveSource};
    job.tracks.push(t);
    proxy.paint(from,0);hide(job,spec.sourceElement?.());hide(job,spec.targetElement?.());
   }
  }catch{finish(job,'fallback');return false}
  schedule();return true;
 }
 return {start,cancel(id){const job=jobs.get(id);if(job)finish(job,'cancelled');if(!jobs.size&&frameId){caf(frameId);frameId=0}},destroy(){disposed=true;for(const j of [...jobs.values()])finish(j,'cancelled');if(frameId)caf(frameId);frameId=0},get active(){return jobs.size}};
}
// Renderers are separate from geometry. A surface renderer never scales its interactive children.
export function surfaceProxy({root=document.body,background='#839bb7',zIndex=9999}={}){
 const el=document.createElement('div');el.setAttribute('aria-hidden','true');el.inert=true;
 Object.assign(el.style,{position:'fixed',left:'0',top:'0',pointerEvents:'none',background,zIndex:String(zIndex),willChange:'transform,width,height',overflow:'hidden',boxSizing:'border-box'});
 root.append(el);
 return {element:el,paint({rect,radius}){Object.assign(el.style,{transform:'translate3d('+rect.x+'px,'+rect.y+'px,0)',width:rect.w+'px',height:rect.h+'px',borderRadius:radius+'px'})},destroy(){el.remove()}};
}
export function imageProxy({src,root,background='transparent',zIndex}){
 const p=surfaceProxy({root,background,zIndex});const image=document.createElement('img');image.alt='';image.src=src;Object.assign(image.style,{width:'100%',height:'100%',objectFit:'cover',display:'block'});p.element.append(image);return p;
}
// Single-line text baseline is caller-measured; renderer uses canvas baseline, not box center.
export function textProxy({text,fontFamily='sans-serif',weight='600',color='#26374d',root=document.body,zIndex=10000}){
 const el=document.createElement('canvas');el.setAttribute('aria-hidden','true');el.inert=true;
 Object.assign(el.style,{position:'fixed',inset:'0',width:'100vw',height:'100vh',pointerEvents:'none',zIndex:String(zIndex)});
 root.append(el);const ctx=el.getContext('2d');
 return {paint({rect,baseline,fontSize}){const d=Math.min(2,devicePixelRatio||1),w=Math.ceil(innerWidth*d),h=Math.ceil(innerHeight*d);if(el.width!==w||el.height!==h){el.width=w;el.height=h}ctx.setTransform(d,0,0,d,0,0);ctx.clearRect(0,0,w/d,h/d);ctx.fillStyle=color;ctx.font=weight+' '+fontSize+'px '+fontFamily;ctx.textBaseline='alphabetic';ctx.fillText(text,rect.x,baseline)},destroy(){el.remove()}};
}
