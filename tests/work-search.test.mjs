import {test} from 'node:test';import assert from 'node:assert/strict';import {readFileSync} from 'node:fs';import vm from 'node:vm';
const context={document:{},window:{}};vm.runInNewContext(readFileSync(new URL('../workspace-work/scenes.js',import.meta.url),'utf8'),context);const {geometry,defaults}=context.window.FMVScenes;
test('Work uses actual PDV 250/210/210/420 overlap, preserving original FMV sequence',()=>{
 assert.equal(defaults.sink,250);assert.equal(defaults.grow,210);assert.equal(defaults.overlap,210);assert.equal(defaults.close,420);
 for(const width of [300,360,390,800]){assert.equal(geometry(40/250,width).width,42);assert.ok(geometry(80/250,width).width>42);const g=geometry(1,width);assert.equal(g.width,width);assert.equal(g.height,54);assert.equal(g.x,0);assert.equal(g.y,43);}
 const old={sink:220,hold:30,grow:170,overlap:0,close:430};assert.equal(geometry(250/420,390,old).width,42);assert.equal(geometry(1,390,old).width,390);
});
test('interrupted geometry is finite throughout the overlap for narrow and wide hosts',()=>{for(const width of [100,390,1440])for(let i=0;i<=100;i++){const g=geometry(i/100,width);assert.ok(Object.values(g).every(Number.isFinite));assert.ok(g.width>=42&&g.width<=width);assert.ok(g.height>=0&&g.height<=54);}});
