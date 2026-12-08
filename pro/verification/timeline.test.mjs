import test from 'node:test';
import assert from 'node:assert/strict';
import {planTimeline,createGeneration} from '../orchestration/timeline.mjs';
import {strokeAt,retargetDuration,sampleProgress} from '../../packages/core/continuous-motion.mjs';
const tracks=[{id:'wave',owner:'root:clip',duration:520},{id:'ink',owner:'tick:path',duration:280,after:['wave']},{id:'close',owner:'drawer:height',duration:410,after:['ink']},{id:'state',owner:'theme:state',duration:0}];
test('explicit dependencies and independent immediate state',()=>{
 const p=planTimeline(tracks);assert.equal(p.total,1210);assert.deepEqual(p.tracks.map(x=>[x.start,x.end]),[[0,520],[520,800],[800,1210],[0,0]]);
});
test('parallel and serial ownership',()=>{
 assert.equal(planTimeline([{id:'a',owner:'x',duration:2},{id:'b',owner:'y',duration:3}]).total,3);
 assert.throws(()=>planTimeline([{id:'a',owner:'x',duration:2},{id:'b',owner:'x',duration:3}]),/overlapping/);
 assert.equal(planTimeline([{id:'a',owner:'x',duration:2},{id:'b',owner:'x',duration:3,after:['a']}]).total,5);
});
test('invalid dependencies and reduced motion',()=>{
 assert.throws(()=>planTimeline([{id:'a',owner:'x',duration:1,after:['b']}]),/unknown/);
 assert.throws(()=>planTimeline([{id:'a',owner:'x',duration:1,after:['a']}]),/cyclic/);
 assert.throws(()=>planTimeline([{id:'a',owner:'x',duration:-1}]));
 assert.equal(planTimeline(tracks,{reduced:true}).total,0);
});
test('generation invalidation and existing core retarget',()=>{
 const g=createGeneration(),a=g.next(),b=g.next();assert.equal(g.isCurrent(a),false);assert.equal(g.isCurrent(b),true);
 const p=sampleProgress(0,1,140,280),ms=retargetDuration(p,0,210);
 assert.equal(sampleProgress(p,0,0,ms),p);assert.equal(strokeAt(24,sampleProgress(p,0,ms,ms)).visibleLength,0);
});
