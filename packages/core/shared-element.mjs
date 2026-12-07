// Shared element motion: platform-independent geometry, profiles and track sampling.
// No DOM, artwork or business routing. All rects use one coordinate space.
export const clamp=x=>Math.max(0,Math.min(1,x));
export const lerp=(a,b,p)=>a+(b-a)*p;
export const easeOut=p=>1-(1-clamp(p))**3;
export const damped=(p,c=6.4)=>{p=clamp(p);if(p===0||p===1)return p;return (1-(1+c*p)*Math.exp(-c*p))/(1-(1+c)*Math.exp(-c))};
export const validRect=r=>!!r&&[r.x,r.y,r.w,r.h].every(Number.isFinite)&&r.w>0&&r.h>0;
export function localRect(r,root={x:0,y:0}){return {x:r.x-root.x,y:r.y-root.y,w:r.w,h:r.h}}
export function mixRect(a,b,p){
 if(!validRect(a)||!validRect(b))throw RangeError('Invalid hero bounds');
 p=clamp(p);return {x:lerp(a.x,b.x,p),y:lerp(a.y,b.y,p),w:lerp(a.w,b.w,p),h:lerp(a.h,b.h,p)};
}
export function edgeError(a,b){return Math.max(Math.abs(a.x-b.x),Math.abs(a.y-b.y),Math.abs(a.x+a.w-b.x-b.w),Math.abs(a.y+a.h-b.y-b.h))}
export function coverCrop(iw,ih,w,h,fx=.5,fy=.5){
 if(![iw,ih,w,h].every(v=>Number.isFinite(v)&&v>0))throw RangeError('invalid image size');
 const scale=Math.max(w/iw,h/ih);return {scale,x:(w-iw*scale)*clamp(fx),y:(h-ih*scale)*clamp(fy),w:iw*scale,h:ih*scale};
}
export const PROFILES=Object.freeze({
 surface:Object.freeze({ms:770,handoff:55,curve:'cubic-out',arc:0}),
 media:Object.freeze({ms:770,handoff:0,curve:'cubic-out',arc:0}),
 group:Object.freeze({ms:840,handoff:0,curve:'cubic-out',arc:0}),
 text:Object.freeze({ms:610,handoff:0,curve:'cubic-out',arc:0}),
 moving:Object.freeze({ms:620,handoff:0,curve:'damped',arc:0})
});
// Generic defaults are independent of the exact native source choreography.
export function trackFrame(a,b,p,{kind='surface',arc=0}={}){
 p=clamp(p);const rect=mixRect(a.rect,b.rect,p);
 const lift=kind==='text'||p===0||p===1?0:Math.sin(Math.PI*p)*arc;
 rect.y+=lift;
 const radius=Math.min(rect.w/2,rect.h/2,Math.max(0,lerp(a.radius??0,b.radius??0,p)));
 const out={rect,radius};
 if(kind==='text'){
  if(![a.baseline,b.baseline,a.fontSize,b.fontSize].every(Number.isFinite)||a.fontSize<=0||b.fontSize<=0)throw RangeError('text needs baseline/fontSize');
  out.baseline=lerp(a.baseline,b.baseline,p);out.fontSize=lerp(a.fontSize,b.fontSize,p);
 }
 return out;
}
// Moving anchors: use actual bounds, not a stale initial destination. Both anchor
// translation and interpolation contribute to velocity. A discontinuous anchor
// replacement must instead rebase from the last presentation frame.
export function movingFrame(startLive,endLive,p,options){return trackFrame(startLive,endLive,p,options)}
export function remainingDuration(base,remaining,min=170){return remaining<=0?0:Math.max(min,Math.round(base*clamp(remaining)))}
export function sampleGroup(tracks,p){return tracks.map(t=>({id:t.id,...trackFrame(t.from,t.to,p,t)}))}
export function handoffReady(frame,target,tolerance=1){
 if(!frame||!target||!validRect(frame.rect)||!validRect(target.rect))return false;
 return edgeError(frame.rect,target.rect)<=tolerance&&Math.abs((frame.radius??0)-(target.radius??0))<=tolerance&&
 (target.baseline==null||Math.abs(frame.baseline-target.baseline)<=tolerance)&&
 (target.fontSize==null||Math.abs(frame.fontSize-target.fontSize)<=tolerance);
}
