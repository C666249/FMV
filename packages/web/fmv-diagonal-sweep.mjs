// FMV-NAV-DIAGONAL-001 — Study Hub 500ms feathered diagonal reveal.
// A controller owns only the target's mask/clip/opacity, not business navigation.
export function createDiagonalSweep(target,{duration=500}={}){
 let frame=0,generation=0,progress=1;
 const reduced=matchMedia("(prefers-reduced-motion: reduce)");
 const mask=CSS.supports("mask-image","linear-gradient(135deg,black,transparent)")||CSS.supports("-webkit-mask-image","linear-gradient(135deg,black,transparent)");
 const clip=CSS.supports("clip-path","polygon(0 0,100% 0,0 100%)");
 function clear(){for(const key of ["mask-image","-webkit-mask-image","clip-path","opacity"])target.style.removeProperty(key)}
 function stop(){++generation;cancelAnimationFrame(frame);frame=0;clear();progress=1}
 function draw(p){progress=p;const r=target.getBoundingClientRect(),vv=window.visualViewport,vh=vv?.height||innerHeight,vt=vv?.offsetTop||0,w=r.width,h=r.height,y0=Math.max(0,vt-r.top),y1=Math.min(h,vt+vh-r.top);
 const ease=p*p*(3-2*p);
 if(mask){const feather=Math.max(64,Math.min(128,(w+vh)*.095)),start=y0/Math.SQRT2-feather-2,end=(w+Math.max(y0,y1))/Math.SQRT2+2,edge=start+(end-start)*ease;
 const value="linear-gradient(135deg,#000 "+edge+"px,transparent "+(edge+feather)+"px)";target.style.setProperty("mask-image",value);target.style.setProperty("-webkit-mask-image",value);}
 else if(clip){const e=y0+(w+Math.max(y0,y1)-y0)*ease,clamp=(v,m)=>Math.max(0,Math.min(m,v));const pts=[[0,0],[clamp(e,w),0],[w,clamp(e-w,h)],[clamp(e-h,w),h],[0,clamp(e,h)]].filter((pt,i)=>i!==2||e>=w).filter(pt=>pt[1]!==h||e>=h);target.style.clipPath="polygon("+pts.map(pt=>pt[0]+"px "+pt[1]+"px").join(",")+")";target.style.opacity=String(Math.min(1,p*3));}
 else target.style.opacity=String(ease);}
 function play(show,{restart=false,done=()=>{}}={}){const id=++generation;cancelAnimationFrame(frame);const from=restart?(show?0:1):progress,to=show?1:0;
 if(reduced.matches||from===to){progress=to;if(!show)draw(0);else clear();done();return;}
 let start=null;draw(from);const span=Math.max(1,duration*Math.abs(to-from));
 function tick(now){if(id!==generation)return;if(start===null)start=now;const p=Math.min(1,(now-start)/span);draw(from+(to-from)*p);if(p<1)frame=requestAnimationFrame(tick);else{frame=0;if(show)clear();done();}}
 frame=requestAnimationFrame(tick);}
 return {play,stop};
}
