import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {findRecipes,cascadePlan,extentAt,weightedSlots} from '../packages/core/transfer-planner.mjs';
const recipes=JSON.parse(readFileSync(new URL('../catalog/transfer-recipes.json',import.meta.url),'utf8')).recipes;
test('mechanism lookup',()=>{assert.equal(findRecipes(recipes,{intents:['progressive-disclosure'],topology:'horizontal',mechanisms:['reverse-order']})[0].id,'FMV-DISCLOSURE-CASCADE-001');const ambiguous=findRecipes(recipes,{intents:['focus-preservation'],topology:'overlay'});assert.equal(ambiguous[0].score,ambiguous[1].score);assert.deepEqual(new Set(ambiguous.slice(0,2).map(x=>x.id)),new Set(['FMV-SEARCH-GROW-CASCADE-001','FMV-AGENT-STARFLOW-001']));assert.equal(findRecipes(recipes,{intents:['search-history','focus-preservation'],topology:'overlay'})[0].id,'FMV-SEARCH-GROW-CASCADE-001');assert.equal(findRecipes(recipes,{intents:['agent-effort','focus-preservation'],topology:'overlay'})[0].id,'FMV-AGENT-STARFLOW-001');const causal=findRecipes(recipes,{intents:['causal-reveal'],topology:'free'});assert.equal(causal[0].score,causal[1].score);assert.deepEqual(new Set(causal.slice(0,2).map(x=>x.id)),new Set(['FMV-INK-GROWTH-001','FMV-HERO-CONTINUITY-001']));assert.equal(findRecipes(recipes,{intents:['causal-reveal'],topology:'free',mechanisms:['path-prefix']})[0].id,'FMV-INK-GROWTH-001');assert.equal(findRecipes(recipes,{intents:['causal-reveal'],topology:'free',mechanisms:['shared-proxy']})[0].id,'FMV-HERO-CONTINUITY-001');assert.equal(findRecipes(recipes,{intents:['selection'],topology:'horizontal'})[0].id,'FMV-TAG-YIELD-JELLY-001');assert.deepEqual(findRecipes(recipes,{intents:['unrelated']}),[])});
test('horizontal reverse',()=>{const p=cascadePlan({count:3,open:false,topology:'horizontal',profile:'spacious'});assert.deepEqual(p.children.map(x=>x.index),[2,1,0]);assert.deepEqual(p.children.map(x=>x.start),[0,78,156]);assert.equal(p.holdMs,341);assert.equal(p.parentMs,581);assert.equal(extentAt(68,0,340,p),68);assert.equal(extentAt(68,0,581,p),0)});
test('vertical and novel grid',()=>{const v=cascadePlan({count:3,open:true});assert.equal(v.parentMs,422);assert.equal(v.step,42);const g=cascadePlan({count:12,open:false,topology:'grid'});assert.ok(g.holdMs>=g.children.at(-1).start+g.children.at(-1).duration);assert.ok(g.children.at(-1).start<=120);assert.equal(g.children.at(-1).index,0)});
test('sampled retarget and reduced motion',()=>{const p=cascadePlan({count:3,open:false,topology:'horizontal'});const h=extentAt(100,0,p.holdMs+120,p);assert.ok(h>0&&h<100);const n=cascadePlan({count:3,open:true,topology:'horizontal'});assert.equal(extentAt(h,100,0,n),h);assert.equal(extentAt(h,100,n.parentMs,n),100);const r=cascadePlan({count:1,open:true,reduced:true});assert.equal(r.totalMs,0);assert.equal(extentAt(0,100,0,r),100);assert.deepEqual(cascadePlan({count:0,open:false}).children,[])});
test('normalized slots and bad geometry',()=>{for(const n of [2,4,5,9]){const s=weightedSlots(360,Array.from({length:n},(_,i)=>i===1?1.3:.9),3);assert.ok(Math.abs(s.at(-1).x+s.at(-1).width-360)<1e-9);assert.ok(s[1].width>s[0].width)}assert.throws(()=>weightedSlots(2,[1,1],4));assert.throws(()=>cascadePlan({count:-1,open:true}))});
test('recipe evidence',()=>{const ids=new Set;for(const r of recipes){assert.ok(!ids.has(r.id));ids.add(r.id);assert.ok(r.invariants.length&&r.variables.length&&r.scenarios.length>=2&&r.source&&r.reference&&r.limits)}});

test('all primary catalog assets explicitly registered for dual-use review',()=>{
 const registry=JSON.parse(readFileSync(new URL('../catalog/components.json',import.meta.url),'utf8')).assets;
 const inventory=JSON.parse(readFileSync(new URL('../catalog/dual-use-inventory.json',import.meta.url),'utf8')).assets;
 const map=new Map(inventory.map(x=>[x.id,x]));
 assert.equal(map.size,inventory.length);
 for(const entry of registry){const record=map.get(entry.id);assert.ok(record?.directReuse?.status&&record?.transferReuse?.status,'Missing dual-use review: '+entry.id);}
 for(const recipe of recipes){assert.ok(map.has(recipe.id));readFileSync(new URL('../'+recipe.reference,import.meta.url),'utf8');}
});

test('multi-element hero resolves the Mini-to-full topology',()=>{
 const matches=findRecipes(recipes,{intents:['spatial-continuity'],topology:'mini-to-full',mechanisms:['multi-track','single-motion-clock']});
 assert.equal(matches[0].id,'FMV-HERO-PLAYER-MULTI-001');
 assert.equal(matches[0].needsAdapter,false);
 const asset=JSON.parse(readFileSync(new URL('../catalog/components.json',import.meta.url),'utf8')).assets.find(x=>x.id===matches[0].id);
 assert.equal(asset.family,'transition');
 assert.ok(asset.keywords.includes('共享元素转场'));
 for(const path of [asset.motion,asset.demo,...asset.code])readFileSync(new URL('../'+path,import.meta.url),'utf8');
});
