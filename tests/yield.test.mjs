import test from 'node:test';
import assert from 'node:assert/strict';
import {neighborYield,smoothstep01} from '../packages/core/yield.mjs';
const base={from:0,target:2,position:1,dragCenter:80,sourceCenter:0,rowCenter:100,rowHeight:60,dividerHeight:8};
test('smoothstep clamps and is monotonic',()=>{
  assert.equal(smoothstep01(-9),0);assert.equal(smoothstep01(2),1);
  assert.equal(smoothstep01(.5),.5);
  for(let i=1;i<=100;i++)assert.ok(smoothstep01(i/100)>=smoothstep01((i-1)/100));
});
test('neighbor begins yielding before dragged card reaches its center',()=>{
  const r=neighborYield({...base,dragCenter:60});
  assert.ok(r.progress>0 && r.progress<1);
  assert.ok(r.shift<0 && r.shift>-68);
});
test('neighbor completely shifts one stride after crossing',()=>{
  const r=neighborYield({...base,dragCenter:240});
  assert.equal(r.progress,1);assert.equal(r.shift,-68);
});
test('upward drag pushes earlier neighbor downward',()=>{
  const r=neighborYield({...base,from:3,target:0,position:2,dragCenter:50,sourceCenter:300,rowCenter:100});
  assert.ok(r.shift>0);
});
test('source row and out-of-range neighbors do not move',()=>{
  assert.equal(neighborYield({...base,position:0}).shift,0);
  assert.equal(neighborYield({...base,position:5}).shift,0);
});
test('matching position with non-crossing direction stays still',()=>{
  assert.equal(neighborYield({...base,dragCenter:-800,target:0}).shift,0);
});
test('bad input must not silently corrupt transforms',()=>{
  assert.throws(()=>neighborYield({...base,dragCenter:NaN}),TypeError);
});
