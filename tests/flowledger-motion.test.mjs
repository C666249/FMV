import test from 'node:test';
import assert from 'node:assert/strict';
import {LEDGER_MOTION,swipeDetents,rubberOffset,swipeStage,elasticTabAt,deletionPath,flightAt,reflowDeltas} from '../packages/core/flowledger-motion.mjs';
test('finger-based detents and continuous capped rubber',()=>{
  const w=400;
  assert.deepEqual(swipeDetents(w),{edit:64,delete:148});
  assert.equal(swipeStage(63,w),0);assert.equal(swipeStage(64,w),1);assert.equal(swipeStage(148,w),2);
  assert.equal(rubberOffset(0,w),0);
  assert.ok(Math.abs(rubberOffset(w*.17,w)-w*.17*.81)<1e-5);
  const samples=[0,20,60,68,70,100,160,240,500,1000].map(x=>rubberOffset(x,w));
  for(let i=1;i<samples.length;i++)assert.ok(samples[i]>=samples[i-1]);
  assert.ok(samples.at(-1)<w*.34&&samples.at(-1)>w*.30);
});
test('segment retains geometry while stretching and settling',()=>{
  const start=elasticTabAt(0,30,220,80,80);
  const middle=elasticTabAt(.5,30,220,80,80);
  const end=elasticTabAt(1,30,220,80,80);
  assert.equal(start.left,-10);assert.equal(end.left,180);assert.equal(end.width,80);
  assert.ok(middle.width>80);assert.ok(middle.scaleY<1);
  assert.equal(LEDGER_MOTION.tabMs,420);
});
test('delete flight bends right/up, shrinks and fades late',()=>{
  const p=deletionPath({startX:30,startY:450,width:350,height:76});
  assert.ok(p.x[1]<30);assert.ok(p.x[3]>30);assert.ok(p.y[3]<450);
  const a=flightAt(p,0),b=flightAt(p,.4),c=flightAt(p,1);
  assert.equal(a.x,30);assert.equal(a.y,450);assert.equal(a.opacity,1);
  assert.equal(b.opacity,1);assert.equal(c.opacity,0);assert.equal(c.scale,.8);assert.equal(c.rotation,-12);
  assert.ok(c.y<a.y);assert.ok(c.x>a.x);
});
test('reflow by stable ID, not index',()=>{
  const old=new Map([['tx1',100],['tx2',180],['tx3',260]]);
  const now=new Map([['tx1',100],['tx3',180],['tx4',260]]);
  assert.deepEqual([...reflowDeltas(old,now)],[['tx3',80]]);
});
