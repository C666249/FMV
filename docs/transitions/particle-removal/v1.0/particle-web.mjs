// FMV independently authored Web adapter. Host commits domain deletion first;
// this module only acknowledges that committed state. It never writes data.
import {createPaper,paperFrame,windGrid,createWind,windFrame,PAPER,WIND} from './particle-core.mjs';

const running=new WeakMap();
function drawShards(ctx,shards,ox,oy){
  for(const q of shards){
    ctx.save();ctx.globalAlpha=q.alpha;ctx.fillStyle=q.color;ctx.translate(ox+q.x,oy+q.y);
    ctx.rotate(q.angle);ctx.fillRect(-q.w/2,-q.h/2,q.w,q.h);ctx.restore();
  }
}
function sampleBitmap(bitmap,grid,doc){
  const sampler=doc.createElement('canvas');sampler.width=grid.columns;sampler.height=grid.rows;
  try{
    const ctx=sampler.getContext('2d',{willReadFrequently:true});
    if(!ctx)throw new Error('Canvas 2D unavailable');
    ctx.drawImage(bitmap,0,0,grid.columns,grid.rows);
    const rgba=ctx.getImageData(0,0,grid.columns,grid.rows).data;
    return Array.from({length:rgba.length/4},(_,i)=>Array.from(rgba.subarray(i*4,i*4+4)));
  }finally{sampler.width=sampler.height=0;}
}
/**
 * stage: positioned, own overflow/stacking context. source: visible content only,
 * not toolbar. bitmap: already-visible local CanvasImageSource, exactly matching
 * the source presentation; for wind only. No DOM screen capture or upload.
 * Caller must commit domain removal first; visualEnd replaces/removes source.
 * cancel is a finish-to-committed-state, NOT undo. Explicit business undo is separate.
 */
export function playCommittedRemoval({stage,source,mode='paper',bitmap=null,seed=1,onVisualEnd=()=>{},reducedMotion,durationMs}={}){
  if(!stage?.ownerDocument||!source||!stage.contains(source)||source===stage||!['paper','wind'].includes(mode))throw new TypeError('stage, child source and valid mode required');
  const previous=running.get(source);if(previous)return previous;
  const doc=stage.ownerDocument,win=doc.defaultView;
  const rect=source.getBoundingClientRect(),box=stage.getBoundingClientRect();
  const sw=stage.clientWidth,sh=stage.clientHeight;
  let sx=rect.left-box.left-stage.clientLeft+stage.scrollLeft,sy=rect.top-box.top-stage.clientTop+stage.scrollTop;
  const width=rect.width,height=rect.height;
  let overlay=null,context=null,model=null,raf=0,watchdog=0,observer=null,finished=false,start=0;
  let image=bitmap; bitmap=null;
  let resolve;const finishedPromise=new Promise(r=>{resolve=r;});
  const controller={finished:finishedPromise,cancel:()=>settle('cancelled')};running.set(source,controller);
  const saved={mask:source.style.maskImage,webkit:source.style.webkitMaskImage,translate:source.style.translate,opacity:source.style.opacity};
  const listeners=[];
  function listen(object,type,fn){ object?.addEventListener(type,fn);listeners.push(()=>object?.removeEventListener(type,fn)); }
  function settle(reason){
    if(finished)return;finished=true;win.cancelAnimationFrame(raf);win.clearTimeout(watchdog);observer?.disconnect();listeners.forEach(fn=>fn());
    // Hide first so restoring the mask cannot flash the deleted object.
    source.style.visibility='hidden';source.inert=true;source.setAttribute('aria-hidden','true');
    source.style.maskImage=saved.mask;source.style.webkitMaskImage=saved.webkit;source.style.translate=saved.translate;source.style.opacity=saved.opacity;
    if(overlay){overlay.remove();overlay.width=overlay.height=0;}
    context=null;model=null;image=null;running.delete(source);
    try{onVisualEnd({reason});}finally{resolve({reason});}
  }
  source.inert=true;source.setAttribute('aria-hidden','true');
  const skip = reducedMotion??win.matchMedia('(prefers-reduced-motion: reduce)').matches;
  if(skip||width<=0||height<=0||sw<=0||sh<=0||doc.hidden){settle('skipped');return controller;}
  if(mode==='paper'&&win.CSS?.supports&&!win.CSS.supports('mask-image','linear-gradient(135deg, transparent, black)')&&!win.CSS.supports('-webkit-mask-image','linear-gradient(135deg, transparent, black)')){
    settle('unsupported');return controller;
  }
  try{
    overlay=doc.createElement('canvas');overlay.setAttribute('aria-hidden','true');
    // <=2 DPR and <=4 megapixels; clear the allocation after every finish.
    const scale=Math.min(2,win.devicePixelRatio||1,Math.sqrt(4_000_000/(sw*sh)));
    overlay.width=Math.max(1,Math.floor(sw*scale));overlay.height=Math.max(1,Math.floor(sh*scale));
    Object.assign(overlay.style,{position:'absolute',inset:'0',width:'100%',height:'100%',pointerEvents:'none',zIndex:'10'});
    context=overlay.getContext('2d');if(!context)throw new Error('Canvas 2D unavailable');
    context.setTransform(overlay.width/sw,0,0,overlay.height/sh,0,0);
    if(mode==='wind'){if(!image)throw new Error('wind requires an already-visible bitmap');const grid=windGrid(width,height);model=createWind(width,height,sampleBitmap(image,grid,doc),seed);}
    else model=createPaper(width,height);
    stage.append(overlay);
    if(mode==='wind')source.style.visibility='hidden';
  }catch(_){settle('unavailable');return controller;}
  const duration=durationMs??(mode==='paper'?PAPER.durationMs:WIND.durationMs);
  if(!(Number.isFinite(duration)&&duration>0)){settle('invalid-duration');return controller;}
  function draw(ms){
    context.clearRect(0,0,sw,sh);
    if(mode==='paper'){
      const f=paperFrame(model,ms,duration);source.style.maskImage=f.mask;source.style.webkitMaskImage=f.mask;
      source.style.translate=f.translateX+'px '+f.translateY+'px';source.style.opacity=String(f.sourceOpacity);
      drawShards(context,f.shards,sx,sy);return f.done;
    }
    const f=windFrame(model,ms,duration);
    if(f.sweep<1){context.save();context.beginPath();context.rect(sx+f.edge,sy,width-f.edge,height);context.clip();
      context.globalAlpha=1;context.drawImage(image,sx,sy,width,height);context.restore();}
    drawShards(context,f.shards,sx,sy);return f.done;
  }
  const resize=()=>settle('geometry-changed');
  function step(now){if(finished)return;if(!stage.isConnected||!source.isConnected){settle('detached');return;}
    try {if(draw(Math.max(0,now-start))){settle('completed');return;}}catch(_){settle('render-error');return;}
    raf=win.requestAnimationFrame(step);
  }
  listen(doc,'visibilitychange',()=>{if(doc.hidden)settle('hidden');});
  listen(win,'resize',resize);listen(stage,'scroll',resize);
  if(win.ResizeObserver){const size=()=>[stage.clientWidth,stage.clientHeight];const initial=size().join();
    observer=new win.ResizeObserver(()=>{if(size().join()!==initial)resize();});observer.observe(stage);}
  start=win.performance.now();try{draw(0);}catch(_){settle('render-error');return controller;}
  raf=win.requestAnimationFrame(step);
  watchdog=win.setTimeout(()=>settle('watchdog'),duration+(mode==='paper'?PAPER.leadMs:0)+300);
  return controller;
}
