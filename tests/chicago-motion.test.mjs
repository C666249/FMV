import test from 'node:test';
import assert from 'node:assert/strict';
import {FMV,snapMonth,clamp,simulateLiquidStep,surfacePath,easeOutCubic} from '../packages/web/fmv-chicago-motion.mjs';

test('stable IDs and time snapping',()=>{
 assert.equal(FMV.liquid,'FMV-GAUGE-SLOSH-001');
 assert.equal(snapMonth(.2),1);
 assert.equal(snapMonth(6.6),7);
 assert.equal(snapMonth(25),12);
 assert.equal(clamp(100,0,1),1);
});
test('liquid geometry is finite; stable level returns horizontal surface',()=>{
 const d=surfacePath(1,0,2,1);
 assert.match(d,/^M 0 0\.00/);
 assert.match(d,/100 0\.00 L 100 100/);
 assert.ok(!d.includes('NaN'));
 for(const v of [-3,-.5,0,1,7])assert.ok(!surfacePath(.5,v,.4,1).includes('NaN'));
});
test('damped spring converges toward target without changing container geometry',()=>{
 let x=0,v=0;
 for(let i=0;i<180;i++){const n=simulateLiquidStep(x,v,1/120);x=n.x;v=n.v}
 assert.ok(Math.abs(x-1)<.01,JSON.stringify({x,v}));
 assert.ok(Math.abs(v)<.1,JSON.stringify({x,v}));
 assert.equal(easeOutCubic(0),0);assert.equal(easeOutCubic(1),1);
});
