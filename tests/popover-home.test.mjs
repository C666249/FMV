import test from 'node:test';
import assert from 'node:assert/strict';
import {popoverFrames,triggerBox} from '../packages/web/popover-home.mjs';
const panel={left:21.5,top:70.5,width:277,height:160};
for(const [name,button] of Object.entries({actions:{left:14,top:305,width:38,height:42},effort:{left:66,top:305,width:62,height:42}})){
 test(name+' opens and returns to its own button',()=>{
  const home=triggerBox(button);
  const close=popoverFrames(panel,home), open=popoverFrames(home,panel);
  assert.deepEqual(close.surface,[...open.surface].reverse());
  assert.deepEqual(close.mask,[...open.mask].reverse());
  const end=close.surface[1];
  assert.equal(close.frame.left+parseFloat(end.left)+parseFloat(end.width)/2,button.left+button.width/2);
  assert.equal(close.frame.top+parseFloat(end.top)+parseFloat(end.height)/2,button.top+button.height/2);
  assert.equal(end.borderRadius,'3px');
 });
}
test('hidden, absent and non-finite geometry never invent a fallback target',()=>{
 assert.equal(triggerBox({...panel,width:0}),null);
 assert.equal(triggerBox({...panel,height:Infinity}),null);
 assert.equal(popoverFrames(panel,null),null);
});
