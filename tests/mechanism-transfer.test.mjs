import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync,existsSync} from 'node:fs';
import {resolveMechanisms,deriveHeroTracks,deriveCascade,composeMechanisms} from '../packages/core/mechanism-transfer.mjs';
import {sampleGroup,easeOut,handoffReady} from '../packages/core/shared-element.mjs';
import {extentAt,weightedSlots} from '../packages/core/transfer-planner.mjs';
import {strokeAt} from '../packages/core/continuous-motion.mjs';
const read=p=>JSON.parse(readFileSync(new URL('../'+p,import.meta.url),'utf8'));
const registry=read('catalog/mechanisms.json');
const rect=(x,y,w=40,h=20)=>({x,y,w,h});
const node=(entity,role,kind,r,extras={})=>({entity,role,kind,rect:r,visible:true,...extras});
const claim=(target,channel)=>({target,channel});
const stage=(id,durationMs,claims,after=[],delayMs=0)=>({id,durationMs,claims,after,delayMs});
test('curated mechanisms link actual source, not new component clones',()=>{
 const assets=new Set(read('catalog/components.json').assets.map(a=>a.id)),recipes=new Set(read('catalog/transfer-recipes.json').recipes.map(r=>r.id)),ids=new Set();
 assert.equal(registry.mechanisms.length,8);
 for(const m of registry.mechanisms){
  assert.ok(!ids.has(m.id));ids.add(m.id);
  assert.ok(m.goals.length&&m.requires.length&&m.forbids.length&&m.invariants.length&&m.variables.length&&m.channels.length&&m.checks.length&&m.evidence);
  assert.ok(m.core.length||m.adapters.length);
  for(const p of [m.reference,...m.core,...m.adapters])assert.ok(existsSync(new URL('../'+p,import.meta.url)),p);
  for(const r of m.recipes)assert.ok(assets.has(r)||recipes.has(r),r);
 }
});
test('unknown facts or forbidden mechanism do not auto-select; unknown goals explicit',()=>{
 const facts={sameLogicalIdentity:true,measuredEndpoints:true,singleVisualOwner:true,changedSemanticIdentity:false};
 assert.equal(resolveMechanisms(registry,{goals:['identity-continuity'],facts}).matches[0].eligible,true);
 const denied=resolveMechanisms(registry,{goals:['identity-continuity','page-reveal','unmapped'],facts:{...facts,changedSemanticIdentity:true}});
 assert.equal(denied.matches[0].eligible,false);assert.deepEqual(denied.matches[0].conflicts,['changedSemanticIdentity']);
 assert.equal(denied.matches[1].eligible,false);assert.deepEqual(denied.unknownGoals,['unmapped']);
 assert.equal(resolveMechanisms(registry,{goals:['committed-removal'],facts:{boundedTargetGeometry:true}}).matches[0].eligible,false);
 assert.equal(resolveMechanisms(registry,{goals:['neighbor-yield'],facts:{stableSlots:true,measuredAvailableSpace:true,indicatorOnly:true}}).matches[0].eligible,false);
});
test('same Hero algorithm adapts cover, title, play button, metric and quote independently',()=>{
 const a=[
  node('song1','cover','media',rect(8,600,46,46)),
  node('song1','name','text',rect(60,610,90,20),{baseline:625,fontSize:13}),
  node('song1','play','surface',rect(300,607,36,36)),
  node('song1','subtitle','text',rect(60,633),{baseline:646,fontSize:11})
 ];
 const b=[
  node('song1','name','text',rect(22,412,200,32),{baseline:435,fontSize:26}),
  node('song1','cover','media',rect(24,85,342,300)),
  node('song1','play','surface',rect(172,500,48,48)),
  node('song2','subtitle','text',rect(20,450),{baseline:464,fontSize:12})
 ];
 const p=deriveHeroTracks(a,b,{coordinateSpace:'viewport'});
 assert.equal(p.tracks.length,3);assert.equal(p.unmatched.length,2);
 for(const progress of [0,.1,.5,.9,1]){
  const frames=sampleGroup(p.tracks,easeOut(progress));
  assert.equal(frames.length,3);
  if(progress===0||progress===1)for(const [i,f] of frames.entries())assert.ok(handoffReady(f,progress?p.tracks[i].to:p.tracks[i].from,1e-6));
 }
 const metric=deriveHeroTracks([node('ledger42','amount','text',rect(5,10),{baseline:27,fontSize:16})],[node('ledger42','amount','text',rect(120,200,100,40),{baseline:230,fontSize:28})],{coordinateSpace:'viewport'});
 const quote=deriveHeroTracks([node('turn2/quote7','quote','text',rect(25,370,100,22),{baseline:388,fontSize:13})],[node('turn2/quote7','quote','text',rect(18,504,200,22),{baseline:522,fontSize:13})],{coordinateSpace:'viewport'});
 assert.equal(metric.tracks.length,1);assert.equal(quote.tracks.length,1);
 assert.equal(sampleGroup(quote.tracks,.5)[0].baseline,455);
});
test('hero refuses false matches, duplicate roles, different spaces and invalid endpoints',()=>{
 const a=node('x','icon','surface',rect(1,2));
 assert.throws(()=>deriveHeroTracks([a,a],[a],{coordinateSpace:'viewport'}),/ambiguous/);
 assert.throws(()=>deriveHeroTracks([a],[a],{coordinateSpace:'viewport',toSpace:'window'}),/coordinate/);
 assert.equal(deriveHeroTracks([a],[{...a,rect:rect(1,1,0,0)}],{coordinateSpace:'viewport'}).unmatched[0].reason,'invalid-measurement');
 assert.equal(deriveHeroTracks([a],[{...a,visible:false}],{coordinateSpace:'viewport'}).tracks.length,0);
 assert.equal(deriveHeroTracks([a],[{...a,kind:'text'}],{coordinateSpace:'viewport'}).tracks.length,0);
});
test('cascade generation uses measured order instead of item array index',()=>{
 const children=[{id:'right',rect:rect(230,0)},{id:'left',rect:rect(10,0)},{id:'middle',rect:rect(120,0)}];
 const down=deriveCascade(children,{open:true,topology:'horizontal'});
 assert.deepEqual(down.children.map(x=>x.id),['left','middle','right']);
 const up=deriveCascade(children,{open:false,topology:'horizontal'});
 assert.deepEqual(up.children.map(x=>x.id),['right','middle','left']);
 assert.ok(up.holdMs>=up.children.at(-1).start+up.children.at(-1).duration);
 assert.equal(extentAt(60,0,up.holdMs,up),60);
 assert.equal(extentAt(60,0,up.totalMs,up),0);
 assert.deepEqual(deriveCascade(children,{open:true,topology:'horizontal',direction:'rtl'}).order,['right','middle','left']);
});
test('same cascade algorithm supports vertical, grid and explicit tree traversal; proof of clipping remains required',()=>{
 const grid=[{id:'r2c1',row:2,rect:rect(0,90)},{id:'r1c2',row:1,rect:rect(60,0)},{id:'r1c1',row:1,rect:rect(0,0)}];
 assert.deepEqual(deriveCascade(grid,{open:true,topology:'grid'}).order,['r1c1','r1c2','r2c1']);
 const vertical=deriveCascade(grid,{open:false,topology:'vertical'});
 assert.equal(vertical.requiresGeometryCheck,true);
 const tree=grid.map((x,i)=>({...x,order:i}));
 assert.deepEqual(deriveCascade(tree,{open:false,topology:'tree'}).children.map(x=>x.id),['r1c1','r1c2','r2c1']);
 assert.throws(()=>deriveCascade(grid.map(({row,...x})=>x),{open:true,topology:'grid'}),/measured grid/);
 assert.throws(()=>deriveCascade(grid,{open:true,topology:'tree'}),/explicit/);
 assert.equal(deriveCascade(grid,{open:false,topology:'grid',reduced:true}).totalMs,0);
});
test('composition: arrow stroke, reveal and measured parent have distinct ownership',()=>{
 const a=composeMechanisms([
  stage('stroke',110,[claim('chevron','stroke')]),
  stage('grow',260,[claim('panel','layout-extent')],['stroke']),
  stage('children',210,[claim('rowA','opacity'),claim('rowB','opacity')],['stroke'],40)
 ]);
 assert.equal(a.totalMs,370);assert.equal(a.stages[1].startMs,110);
 assert.equal(a.stages[2].startMs,150);
});
test('composition rejects simultaneous transform or clip writers; sequential handoff succeeds',()=>{
 const a=stage('hero',240,[claim('cover','transform')]);
 const b=stage('scale',170,[claim('cover','transform')]);
 assert.throws(()=>composeMechanisms([a,b]),/channel conflict/);
 assert.equal(composeMechanisms([a,{...b,after:['hero']}]).totalMs,410);
 assert.equal(composeMechanisms([a,{...b,claims:[claim('other','transform')]}]).totalMs,240);
 assert.throws(()=>composeMechanisms([a,{...b,after:['missing']}]),/missing dependency/);
 assert.throws(()=>composeMechanisms([{...a,after:['scale']},{...b,after:['hero']}]),/cyclic/);
 assert.equal(composeMechanisms([a,b],{reduced:true}).totalMs,0);
});
test('mechanism cores remain generic and final math exact',()=>{
 const w=weightedSlots(350,[1,1,1.5,1],4);assert.ok(Math.abs(w.at(-1).x+w.at(-1).width-350)<1e-8);
 assert.ok(w[2].width>w[1].width);
 const tick=strokeAt(55,.65);assert.equal(tick.visibleLength,35.75);
 assert.equal(strokeAt(55,1).remainingLength,0);
});
