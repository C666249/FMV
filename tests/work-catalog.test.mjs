import {test} from 'node:test';
import assert from 'node:assert/strict';
import {normalizeCatalogs,parseFrequent,discoverDocuments,safePath,parseDocument} from '../workspace-work/catalog-model.mjs';
test('three indexes merge by stable ID, retain executable paths and source evidence',()=>{
 const rows=normalizeCatalogs({assets:[{id:'FMV-A-001',name:'A',code:['packages/a.mjs'],motion:'skills/a.md'}]}, {patterns:[{id:'FMV-A-001',implementation:'packages/b.mjs'},{id:'FMV-B-001',name:'B'}]}, {patterns:[{id:'PAGE-C-001',doc:'design/c.md'}]});
 assert.equal(rows.length,3);assert.equal(rows[0].source,'packages/b.mjs');assert.equal(rows[0].motion,'skills/a.md');
 assert.equal(normalizeCatalogs({assets:[{id:'bad',name:'x'}]}, {}, {}).length,0);
 assert.equal(normalizeCatalogs({assets:[{id:'APP-AGENT-PANEL-CANDIDATE',name:'Candidate'}]}, {}, {})[0].status,'documented');
});
test('frequent markdown preserves exact IDs, distinctions and multiple IDs',()=>{
 const rows=parseFrequent('| 简称 | 正式ID | 源项目 | 区别 |\n| --- | --- | --- | --- |\n| 搜索 | `FMV-A-001` + `FMV-B-001` | PDV | 联动 |');
 assert.deepEqual(rows[0].ids,['FMV-A-001','FMV-B-001']);assert.equal(rows[0].distinction,'联动');assert.equal(rows.length,1);
});
test('tree discovery never treats arbitrary source files as implemented components',()=>{
 const rows=discoverDocuments([{path:'skills/fluid-motion-vault/references/motion/new.md',type:'blob'},{path:'packages/a.mjs',type:'blob'}],[]);
 assert.equal(rows.length,1);assert.equal(rows[0].status,'待登记');assert.equal(rows[0].adapter,null);
 assert.equal(safePath('../private'),false);assert.equal(safePath('javascript:alert(1)'),false);
});
test('standalone motion documents keep their real formal IDs',()=>{
 const r=parseDocument('skills/fluid-motion-vault/references/motion/a.md','# FMV-SELECT-JELLY-001 · 果冻推挤\nOther data');assert.equal(r.id,'FMV-SELECT-JELLY-001');assert.ok(r.title.includes('果冻推挤'));assert.equal(r.adapter,null);
});
