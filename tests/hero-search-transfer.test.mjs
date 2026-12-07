import test from 'node:test';
import assert from 'node:assert/strict';
import {mixRect,localRect,trackFrame,damped,easeOut,coverCrop,edgeError,handoffReady,movingFrame,sampleGroup,remainingDuration} from '../packages/core/shared-element.mjs';
import {createHeroController} from '../packages/web/shared-element.mjs';
import {searchGeometry,recentHistory,historyPlan} from '../packages/core/search-transfer.mjs';
const pose=(x,y,w=40,h=40,radius=10)=>({rect:{x,y,w,h},radius});
test('root geometry, endpoints and bounded curves',()=>{
 const a=pose(10,20),b=pose(100,200,120,180,24);
 assert.deepEqual(localRect(a.rect,{x:5,y:8}),{x:5,y:12,w:40,h:40});
 assert.deepEqual(trackFrame(a,b,0),a);assert.deepEqual(trackFrame(a,b,1),b);
 for(const fn of [damped,easeOut]){let last=0;for(let i=0;i<=100;i++){const v=fn(i/100);assert.ok(v>=last&&v<=1);last=v}assert.equal(last,1)}
 assert.ok(handoffReady(trackFrame(a,b,1),b));assert.ok(!handoffReady(trackFrame(a,b,.5),b));assert.throws(()=>mixRect(a.rect,{x:0,y:0,w:0,h:0},.5));
});
test('text baseline and size independent from surface; cover preserves aspect',()=>{
 const a={...pose(10,20),baseline:35,fontSize:14},b={...pose(60,100,90,50),baseline:124,fontSize:28};
 const f=trackFrame(a,b,.5,{kind:'text',arc:40});assert.equal(f.baseline,79.5);assert.equal(f.fontSize,21);assert.equal(f.rect.y,60);
 assert.ok(handoffReady(trackFrame(a,b,1,{kind:'text'}),b));
 const crop=coverCrop(200,100,80,80);assert.equal(crop.w,160);assert.equal(crop.h,80);assert.equal(crop.x,-40);
 assert.equal(remainingDuration(840,.5),420);
});
test('shared clock, moving anchors and exact reverse endpoints',()=>{
 const a=pose(0,0),b=pose(100,100,80,80);
 const g=sampleGroup([{id:'surface',from:a,to:b},{id:'icon',from:pose(10,10),to:pose(110,110)}],.5);assert.equal(g[1].rect.x-g[0].rect.x,10);
 const f=movingFrame(a,b,.4),m=movingFrame(pose(0,70),pose(100,170,80,80),.4);assert.equal(m.rect.y-f.rect.y,70);
 assert.equal(edgeError(trackFrame(a,b,1).rect,b.rect),0);
 assert.deepEqual(trackFrame(a,b,.3).rect,trackFrame(b,a,.7).rect);
});
function harness(reduce=false){
 let time=0,seq=0,q=new Map,paint=[],destroyed=0,done=[];
 const ctl=createHeroController({raf:fn=>{q.set(++seq,fn);return seq},caf:id=>q.delete(id),now:()=>time,reduced:()=>reduce});
 const source={style:{visibility:'visible'}},target={style:{visibility:''}};let end=pose(100,100,80,80);
 const spec={id:'object/surface',from:()=>pose(0,0),target:()=>end,sourceElement:()=>source,targetElement:()=>target,createProxy:()=>({paint:p=>paint.push(p),destroy:()=>destroyed++})};
 return {ctl,spec,source,target,paint,done,setEnd:v=>end=v,tick:t=>{time=t;const batch=[...q.values()];q.clear();batch.forEach(fn=>fn(t))},get destroyed(){return destroyed}};
}
test('controller retarget samples current pose; obsolete callback suppressed; target moves',()=>{
 const h=harness();h.ctl.start({id:'g',tracks:[h.spec],ms:100,done:s=>h.done.push(s)});h.tick(40);
 const before=h.paint.at(-1);h.ctl.start({id:'g',tracks:[{...h.spec,target:()=>pose(0,0)}],ms:100,done:s=>h.done.push(s)});
 assert.deepEqual(h.paint.at(-1),before);assert.deepEqual(h.done,[]);h.tick(140);assert.equal(h.ctl.active,1);h.tick(156);assert.equal(h.ctl.active,0);assert.deepEqual(h.done,['landed']);assert.equal(h.source.style.visibility,'visible');assert.equal(h.target.style.visibility,'');assert.equal(h.destroyed,2);
});
test('live target, simultaneous independent groups, cancellation and fallback cleanup',()=>{
 const h=harness();h.ctl.start({id:'a',tracks:[h.spec],ms:100,done:s=>h.done.push(s)});
 const other={...h.spec,id:'second',sourceElement:()=>null,targetElement:()=>null};h.ctl.start({id:'b',tracks:[other],ms:100});assert.equal(h.ctl.active,2);h.setEnd(pose(200,50,80,80));h.tick(100);assert.equal(h.paint.at(-1).rect.x,200);h.ctl.cancel('b');h.tick(116);assert.equal(h.ctl.active,0);
 h.ctl.start({id:'a',tracks:[h.spec],ms:100,done:s=>h.done.push(s)});h.setEnd(null);h.tick(132);assert.equal(h.done.at(-1),'fallback');assert.equal(h.target.style.visibility,'');h.ctl.destroy();
 const r=harness(true);assert.equal(r.ctl.start({id:'a',tracks:[r.spec],done:s=>r.done.push(s)}),false);assert.deepEqual(r.done,['reduced']);assert.equal(r.destroyed,0);
});
test('search modes and capped history reverse',()=>{
 const s=searchGeometry('sink',1,{width:360}),g=searchGeometry('grow',1,{width:360}),i=searchGeometry('inline',0,{width:360});
 assert.equal(s.height,54);assert.equal(g.height,0);assert.equal(i.width,360);assert.equal(searchGeometry('sink',0,{width:360}).width,42);
 assert.deepEqual(recentHistory(['Alpha','b','c','d','e','f'],' alpha '),['alpha','b','c','d','e']);
 for(const n of [0,1,5,12]){const p=historyPlan(n,false);assert.deepEqual(p.children.map(x=>x.index),Array.from({length:n},(_,i)=>n-1-i));if(n)assert.ok(p.holdMs>=p.children.at(-1).start+p.children.at(-1).duration);else assert.equal(p.parentMs,0)}
 assert.equal(historyPlan(5,true,{reduced:true}).parentMs,0);
});
