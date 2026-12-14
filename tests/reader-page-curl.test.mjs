import { runInNewContext } from 'node:vm';
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { foldState, paperMesh } from '../docs/page-curl/v1.0/page-curl.js';
import { shouldTurn, restCurve } from '../docs/page-curl/v1.0/lab.js';

const read = path => readFileSync(new URL('../'+path,import.meta.url));
const json = path => JSON.parse(read(path));
const near = (a,b,eps=1e-7) => assert.ok(Math.abs(a-b)<eps,a+' differs from '+b);
const id = 'FMV-READER-PAGE-CURL-001';
const w=720,h=980;

test('Actual pickup determines crease; previous mirrors across the spine', () => {
  const lower = foldState(w,h,.28,-.13,.92,1);
  const upper = foldState(w,h,.28,.13,.08,1);
  const previous = foldState(w,h,.28,-.13,.92,-1);
  const side = foldState(w,h,.28,0,.5,1);
  assert.ok(lower.ny>0 && upper.ny<0);
  near(side.ny,0); near(upper.ny,-lower.ny);
  near(lower.nx,-previous.nx);near(lower.ny,previous.ny);
  for(const [x,y] of [[0,0],[173,241],[w,h]]) {
    near(lower.nx*x + lower.ny*y - lower.f, previous.nx*(w-x)+previous.ny*y - previous.f);
  }
});

test('Curved triangles have nonzero depth, reverse winding and contiguous source UV area', () => {
  for (const side of [1,-1]) for (const origin of [.02,.5,.94]) for (const p of [.001,.17,.32,.46,.75,.997]) {
    const state = foldState(w,h,p,.28*(.5-origin),origin,side);
    let area=0,turned=false,arced=false;
    for(const tri of paperMesh(state)) {
      const [a,b,c] = tri;
      const cross=(x,y)=>(b[x]-a[x])*(c[y]-a[y])-(c[x]-a[x])*(b[y]-a[y]);
      area+=Math.abs(cross(3,4))/2;
      for(const [x,y,z,u,v,angle] of tri) {
        assert.ok([x,y,z,u,v,angle].every(Number.isFinite));
        assert.ok(u>=-1e-9 && u<=1+1e-9 && v>=-1e-9 && v<=1+1e-9);
        near(z,state.r*(1-Math.cos(angle)));
        if(angle>0 && angle<Math.PI && z>0)arced=true;
      }
      if(cross(0,1)*cross(3,4)<0)turned=true;
    }
    near(area,1);
    if(p===.32)assert.ok(turned && arced);
  }
});

test('Rest and handoff have no residual folded vertices', () => {
  for (const [x,y,z,u,v,a] of paperMesh(foldState(w,h,0,.18,.94)).flat()) {
    near(x,u*w);near(y,v*h);near(z,0);near(a,0);
  }
  assert.deepEqual(paperMesh(foldState(w,h,1,-.18,.95)),[]);
});

test('Return, forward flick, interrupted release and exact terminal frames', () => {
  assert.equal(shouldTurn(.01,1),false);
  assert.equal(shouldTurn(.13,0),false);
  assert.equal(shouldTurn(.13,.001),true);
  assert.equal(shouldTurn(.30,-.001),false);
  assert.equal(shouldTurn(.32,0),true);
  for(const end of [0,1]){
    const start=.36, frame=t=>start+(end-start)*restCurve(t);
    near(frame(0),start);near(frame(1),end);
    for(let i=1;i<=80;i++)assert.ok((frame(i/80)-frame((i-1)/80))*(end-start)>=0);
  }
});

test('Frozen ES modules, release hashes and two reuse modes are registered', () => {
  const base='docs/page-curl/';
  const release=json(base+'versions.json').versions.find(x=>x.version==='1.0');
  assert.ok(release.frozen);
  for(const name of ['index.html','lab.js','page-curl.js']){
    const bytes=read(base+release.path+name);
    assert.equal(createHash('sha256').update(bytes).digest('hex'),release.sha256[name]);
  }
  for(const file of ['components','dual-use-inventory']){
    const entries=json('catalog/'+file+'.json').assets.filter(a=>a.id===id);
    assert.equal(entries.length,1);
    assert.equal(entries[0].directReuse.module,base+'v1.0/page-curl.js');
    assert.ok(entries[0].transferReuse.scenarios.length>=2);
  }
  assert.ok(json('catalog/transfer-recipes.json').recipes.find(a=>a.id===id).scenarios.length>=2);
});

test('Raw workspace scene registry does not claim a missing lab; inline bundle does', () => {
  const raw=read('docs/fmv-real-scenes.js').toString();
  const bundled=read('docs/fmv-motion-gallery.html').toString().match(/<script>\s*([\s\S]*?)<\/script>/)[1];
  for(const [src,available] of [[raw,false],[bundled,true]]){
    const scope={window:{},document:{}};
    runInNewContext(src,scope);
    assert.equal(scope.window.FMVScenes.has(id),available);
    assert.equal(scope.window.FMVScenes.has('FMV-TAB-GLASS-GEL-001'),true);
    if(!available)scope.window.FMVScenes.init({dataset:{}},{id});
  }
});
