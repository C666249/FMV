import test from 'node:test';
import assert from 'node:assert/strict';
import {normalizeRoute,staggerDelay,prefersLessMotion} from '../packages/web/app-shell.mjs';
const routes=['home','library','agent','settings'];
test('route normalization prevents unknown routes from exposing hidden page',()=>{
 assert.equal(normalizeRoute('#/library',routes),'library');
 assert.equal(normalizeRoute('#/AGENT',routes),'agent');
 assert.equal(normalizeRoute('#/random',routes),'home');
 assert.equal(normalizeRoute(null,routes),'home');
});
test('stagger is capped and rejects negative indexes',()=>{
 assert.equal(staggerDelay(0),0);assert.equal(staggerDelay(2),92);
 assert.equal(staggerDelay(999),360);assert.equal(staggerDelay(-1),0);
});
test('reduced motion is safe with missing window',()=>{
 assert.equal(prefersLessMotion(undefined),false);
 assert.equal(prefersLessMotion({matchMedia:()=>({matches:true})}),true);
 assert.equal(prefersLessMotion({matchMedia:()=>({matches:false})}),false);
});
