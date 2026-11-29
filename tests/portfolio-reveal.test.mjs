import {test} from 'node:test';import assert from 'node:assert/strict';
import {enoughVisible,outside,staggerDelay,directionalVector,heroVector} from '../packages/web/fmv-portfolio-reveal.mjs';
const view={top:0,bottom:600,height:600};
test('visibility waits for actual overlap, tall card uses capped threshold',()=>{assert.equal(enoughVisible({top:580,bottom:880,height:300,width:100},view),false);assert.equal(enoughVisible({top:530,bottom:830,height:300,width:100},view),true);assert.equal(enoughVisible({top:530,bottom:1530,height:1000,width:100},view),false);assert.equal(enoughVisible({top:528,bottom:1528,height:1000,width:100},view),true);});
test('rearm only beyond margin',()=>{assert.equal(outside({top:639,bottom:800},view),false);assert.equal(outside({top:641,bottom:800},view),true);});
test('stagger caps and directions match V3',()=>{assert.equal(staggerDelay(10),290);assert.equal(staggerDelay(2,{hero:true,mobile:true,intro:true}),570);assert.equal(staggerDelay(8,{hero:true}),520);assert.deepEqual(directionalVector('left',true),[-18,0]);assert.deepEqual(heroVector('love',false),[0,58]);assert.deepEqual(heroVector('music',true),[30,0]);});
