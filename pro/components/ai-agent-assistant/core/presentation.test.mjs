import assert from 'node:assert/strict';
import {latticeFrame,disclosurePlan,answerRevealDuration,createTurn,applyEvent,shouldFollow} from './presentation.mjs';
assert.deepEqual(latticeFrame('working',0),latticeFrame('working',864));
assert.equal(latticeFrame('working',0)[4].opacity,.07);
assert.ok(latticeFrame('done',632).every(x=>x.opacity===1&&x.scale===1));
assert.ok(latticeFrame('error',0,{reduced:true}).every(x=>x.opacity===1));
for(const n of [1,2,7,20,100]){let a=disclosurePlan(n,true),b=disclosurePlan(n,false);assert.equal(a.rows[0].index,0);assert.equal(b.rows[0].index,n-1);assert.ok(a.rows.at(-1).delay<=238);assert.ok(b.rows.at(-1).delay<=120);assert.ok(a.duration<=535&&b.duration<=420)}
assert.equal(disclosurePlan(8,true,{reduced:true}).duration,0);assert.equal(answerRevealDuration(10000),3800);
let t=createTurn('turn'),e=(type,at,extra={})=>({turnId:'turn',type,at,...extra});t=applyEvent(t,e('start',0));t=applyEvent(t,e('tool.start',12,{callId:'a',name:'search'}));t=applyEvent(t,e('tool.start',13,{callId:'b',name:'search'}));t=applyEvent(t,e('tool.finish',60,{callId:'b',ok:true,resultPreview:'found'}));assert.equal(t.tools[0].state,'running');assert.equal(t.tools[1].duration,47);assert.equal(applyEvent(t,{...e('finish',100),turnId:'other'}),t);t=applyEvent(t,e('finish',120,{answer:'answer'}));assert.equal(t.tools[0].state,'interrupted');assert.equal(t.phase,'done');assert.equal(applyEvent(t,e('tool.finish',150,{callId:'a',ok:true})),t);assert.equal(shouldFollow({followLatest:false,distancePx:120}),false);
console.log('AI Agent presentation core tests passed');
