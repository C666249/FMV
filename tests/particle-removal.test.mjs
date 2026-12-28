import test from 'node:test';
import assert from 'node:assert/strict';
import {PAPER,WIND,createPaper,paperFrame,windGrid,createWind,windFrame,smooth01} from '../docs/transitions/particle-removal/v1.0/particle-core.mjs';
import {playCommittedRemoval} from '../docs/transitions/particle-removal/v1.0/particle-web.mjs';

const colorsFor=(g)=>Array.from({length:g.columns*g.rows},(_,i)=>[i%255,32,128,255]);
test('paper: deterministic geometry, original counts, bounded values',()=>{
 const a=createPaper(360,260),b=createPaper(360,260);assert.equal(a.length,112);assert.deepEqual(a,b);
 assert.throws(()=>createPaper(0,260));assert.throws(()=>createPaper(360,260,257));
 assert.ok(a.every(q=>q.x>=0&&q.x<360&&q.y>=0&&q.y<260&&q.dx>0&&q.dy>0));
});
test('paper: lead, monotone mask, visible intermediate paper fragments, empty terminal',()=>{
 const model=createPaper(390,400);assert.equal(paperFrame(model,0).edgePercent,-9);
 assert.equal(paperFrame(model,94).shards.length,0);let prior=-Infinity,visible=false;
 for(let m=0;m<=PAPER.leadMs+PAPER.durationMs;m++){
  const f=paperFrame(model,m);assert.ok(f.edgePercent>=prior);prior=f.edgePercent;
  assert.ok(f.shards.every(q=>q.alpha>=0&&q.alpha<=.58&&q.w>0&&q.h>0&&Number.isFinite(q.x)&&Number.isFinite(q.y)));
  visible ||= f.shards.length>0;
 }
 assert.ok(visible);const end=paperFrame(model,855);assert.equal(end.edgePercent,109);assert.equal(end.sourceOpacity,0);assert.equal(end.shards.length,0);assert.ok(end.done);
 assert.ok(Math.max(0,...paperFrame(model,854).shards.map(q=>q.alpha))<.001);
});
test('wind grid: aspect ratios and hard memory limits',()=>{
 assert.equal(windGrid(320,240).rows,24);assert.equal(windGrid(800,30).rows,10);assert.equal(windGrid(20,800).rows,48);
 assert.throws(()=>windGrid(0,1));assert.throws(()=>windGrid(50,50,{columns:49}));assert.throws(()=>windGrid(50,50,{minRows:9,maxRows:5}));
 assert.ok(windGrid(4,100,{columns:48,maxRows:48}).columns*48<=2304);
});
test('wind colors come from each sampled cell; same seed same jitter',()=>{
 const g=windGrid(320,240),colors=colorsFor(g),a=createWind(320,240,colors,'example'),b=createWind(320,240,colors,'example');
 assert.deepEqual(a,b);assert.notDeepEqual(a,createWind(320,240,colors,'other'));
 assert.deepEqual(a.cells.map(q=>q.color),colors);assert.throws(()=>createWind(320,240,[]));
});
test('wind: release follows sweep, quadratic x travel, monotone source clip, finite shard lifetime',()=>{
 const g=windGrid(320,240),model=createWind(320,240,colorsFor(g),25);
 for(const q of model.cells)assert.ok(q.delay+1e-12>=.72*q.x/model.width);
 const target=model.cells[0],p=q=>.32+.15*q.j1;
 const t1=(target.delay+.1*p(target))*720,t2=(target.delay+.2*p(target))*720;
 const mini={...model,cells:[target]};const f1=windFrame(mini,t1).shards[0],f2=windFrame(mini,t2).shards[0];assert.ok(Math.abs((f2.x-target.x)/(f1.x-target.x)-4)<1e-9);
 let prior=0,visible=false;for(let t=0;t<=720;t++){
  const f=windFrame(model,t);assert.ok(f.edge>=prior&&f.edge<=320);prior=f.edge;visible ||= f.shards.length>0;
  assert.ok(f.shards.every(q=>q.alpha>=0&&q.alpha<=1&&q.w>=1&&q.h>=1&&Number.isFinite(q.x)&&Number.isFinite(q.y)));
 }
 assert.ok(visible);assert.ok(Math.abs(windFrame(model,518.4).sweep-1)<1e-12);assert.equal(windFrame(model,720).shards.length,0);assert.ok(windFrame(model,720).done);
 assert.ok(Math.max(0,...windFrame(model,719).shards.map(q=>q.alpha))<.001);
 const transparent=createWind(10,10,Array.from({length:windGrid(10,10).rows*32},()=>[255,0,0,0]));
 assert.equal(windFrame(transparent,300).shards.length,0);
});

function harness(){
 const callbacks=new Map(),timers=new Map(),globalListeners=new Map();let id=0,now=0;
 const ev={addEventListener:(k,f)=>globalListeners.set(k,f),removeEventListener:(k,f)=>{if(globalListeners.get(k)===f)globalListeners.delete(k);}};
 const win={...ev,devicePixelRatio:3,performance:{now:()=>now},matchMedia:()=>({matches:false}),CSS:{supports:()=>true},
 requestAnimationFrame:f=>(callbacks.set(++id,f),id),cancelAnimationFrame:k=>callbacks.delete(k),setTimeout:f=>(timers.set(++id,f),id),clearTimeout:k=>timers.delete(k)};
 const shape=()=>({width:390,height:360,left:20,top:30});
 const ctx={clearRect(){},setTransform(){},save(){},restore(){},translate(){},rotate(){},fillRect(){},beginPath(){},rect(){},clip(){},drawImage(){},getImageData(x,y,w,h){return {data:new Uint8ClampedArray(w*h*4).fill(255)}}};
 const overlays=[];
 const doc={...ev,defaultView:win,hidden:false,createElement:()=>({style:{},getContext:()=>ctx,setAttribute(){},remove(){overlays.splice(overlays.indexOf(this),1);}})};
 const source={style:{maskImage:'before',translate:'3px 0px'},setAttribute(k,v){this[k]=v},getBoundingClientRect:shape,isConnected:true};
 const stage={...ev,ownerDocument:doc,contains:s=>s===source,clientWidth:390,clientHeight:360,scrollLeft:0,scrollTop:0,clientLeft:0,clientTop:0,
 getBoundingClientRect:shape,isConnected:true,append:c=>overlays.push(c)};
 return {source,stage,win,doc,ctx,callbacks,timers,overlays,globalListeners,
 pump(t){now=t;for(const [k,fn] of [...callbacks]){callbacks.delete(k);fn(t);}},
 fire(k){globalListeners.get(k)?.()},watchdog(){for(const [k,fn] of [...timers]){timers.delete(k);fn();}}};
}
test('Web adapter completes exactly once, leaves original hidden, resets mask, releases Canvas',async()=>{
 const h=harness();const ended=[];const c=playCommittedRemoval({...h,onVisualEnd:e=>ended.push(e.reason)});
 assert.equal(h.overlays.length,1);assert.equal(h.overlays[0].width,780);
 assert.equal(playCommittedRemoval({...h}),c);h.pump(300);assert.ok(h.source.style.maskImage.includes('linear-gradient'));
 h.pump(855);c.cancel();h.watchdog();assert.deepEqual(ended,['completed']);
 assert.equal(h.source.style.visibility,'hidden');assert.equal(h.source.style.maskImage,'before');assert.equal(h.source.inert,true);assert.equal(h.overlays.length,0);assert.equal(h.callbacks.size,0);assert.equal(h.timers.size,0);
 assert.deepEqual(await c.finished,{reason:'completed'});
});
test('Web wind: uses existing raster, cancel/hidden/watchdog and geometry change all settle, no residual overlay',async()=>{
 for(const [type,reason] of [['cancel','cancelled'],['hidden','hidden'],['watchdog','watchdog'],['resize','geometry-changed'],['detach','detached']]){
  const h=harness();let count=0;const c=playCommittedRemoval({...h,mode:'wind',bitmap:{},onVisualEnd:()=>count++});
  assert.equal(h.overlays.length,1);assert.equal(h.source.style.visibility,'hidden');h.pump(200);
  if(type==='cancel')c.cancel();else if(type==='hidden'){h.doc.hidden=true;h.fire('visibilitychange');}else if(type==='watchdog')h.watchdog();else if(type==='resize')h.fire('resize');else{h.stage.isConnected=false;h.pump(300);}
  assert.equal((await c.finished).reason,reason);c.cancel();assert.equal(count,1);assert.equal(h.overlays.length,0);assert.equal(h.callbacks.size,0);
 }
});
test('Reduced motion, missing bitmap and tainted local bitmap finish safely without persisted pixels',async()=>{
 const h=harness();let count=0;const c=playCommittedRemoval({...h,reducedMotion:true,onVisualEnd:()=>count++});
 assert.equal((await c.finished).reason,'skipped');assert.equal(h.overlays.length,0);assert.equal(count,1);
 const h2=harness();assert.equal((await playCommittedRemoval({...h2,mode:'wind'}).finished).reason,'unavailable');
 const h3=harness();h3.ctx.getImageData=()=>{throw new Error('SecurityError')};assert.equal((await playCommittedRemoval({...h3,mode:'wind',bitmap:{}}).finished).reason,'unavailable');assert.equal(h3.overlays.length,0);
});
