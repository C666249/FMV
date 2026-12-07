import test from 'node:test';
import assert from 'node:assert/strict';
import {cubicOut,smoothStep,minimumJerk,minimumJerkSpeed,sampleProgress,strokeAt,retargetDuration,orderedStagger} from '../packages/core/continuous-motion.mjs';
test('curves monotone and exact endpoints; minimum jerk starts and ends at rest',()=>{
 for(const f of [cubicOut,smoothStep,minimumJerk]){assert.equal(f(0),0);assert.equal(f(1),1);let prev=0;for(let i=1;i<=100;i++){const p=f(i/100);assert.ok(p>=prev&&p<=1);prev=p}}
 assert.equal(minimumJerkSpeed(0),0);assert.equal(minimumJerkSpeed(1),0);assert.equal(minimumJerkSpeed(.5),1.875);assert.equal(minimumJerk(.5),.5);
});
test('actual path prefix and reverse preserve current displayed state',()=>{
 const p=sampleProgress(0,1,140,420);const a=strokeAt(24,p);assert.ok(a.visibleLength>0&&a.visibleLength<24);
 const ms=retargetDuration(p,0,210);assert.equal(sampleProgress(p,0,0,ms),p);assert.equal(strokeAt(24,sampleProgress(p,0,ms,ms)).visibleLength,0);
 assert.equal(strokeAt(24,1).remainingLength,0);assert.equal(strokeAt(0,1).visible,false);
});
test('ordering and capped stagger are independent from layout',()=>{
 assert.deepEqual(orderedStagger(3,{reverse:true,stepCap:78,budget:156}).map(x=>[x.index,x.start]),[[2,0],[1,78],[0,156]]);
 assert.ok(orderedStagger(30).at(-1).start<=180+1e-9);assert.deepEqual(orderedStagger(0),[]);
 assert.equal(orderedStagger(1)[0].start,0);
});
test('reduced motion and invalid inputs',()=>{
 assert.equal(retargetDuration(0,1,420,{reduced:true}),0);assert.equal(sampleProgress(0,1,0,0),1);
 assert.equal(orderedStagger(3,{reduced:true}).at(-1).start,0);assert.equal(retargetDuration(.4,.4,420),0);
 assert.throws(()=>strokeAt(-1,1));assert.throws(()=>sampleProgress(0,1,0,-1));assert.throws(()=>orderedStagger(-1));assert.throws(()=>minimumJerk(NaN));
});
