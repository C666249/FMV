import test from 'node:test';
import assert from 'node:assert/strict';
import {mkdtempSync,mkdirSync,writeFileSync,rmSync} from 'node:fs';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {execFileSync} from 'node:child_process';
import {frozenDiff} from '../scripts/verify-web-release.mjs';

test('new release passes; old HTML, assets and legacy mappings cannot change or disappear',()=>{
 const cwd=mkdtempSync(join(tmpdir(),'fmv-release-'));
 const git=(...args)=>execFileSync('git',args,{cwd,encoding:'utf8',stdio:['ignore','pipe','pipe']}).trim();
 const put=(p,v)=>writeFileSync(join(cwd,p),v);
 const commit=(msg)=>{git('add','.');git('commit','-m',msg);return git('rev-parse','HEAD')};
 try{
  git('init','-q');git('config','user.email','fmv-test@example.invalid');git('config','user.name','FMV test');
  mkdirSync(join(cwd,'site/v1/assets'),{recursive:true});put('site/v1/index.html','old');put('site/v1/assets/style.css','old css');put('site/index.html','legacy pinned');
  const base=commit('v1');mkdirSync(join(cwd,'site/v2'),{recursive:true});put('site/v2/index.html','new');const head=commit('v2');
  const frozen=['site/v1','site/index.html'];
  assert.deepEqual(frozenDiff(base,head,frozen,cwd),[]);
  put('site/v1/assets/style.css','changed');const changed=commit('modify old dependency');assert.equal(frozenDiff(base,changed,frozen,cwd)[0].path,'site/v1');
  put('site/index.html','redirect latest');const redirected=commit('rewrite old link');assert.equal(frozenDiff(base,redirected,frozen,cwd).length,2);
  rmSync(join(cwd,'site/v1'),{recursive:true});const removed=commit('delete old');assert.equal(frozenDiff(base,removed,frozen,cwd).length,2);
  assert.equal(frozenDiff(base,head,['site/v0'],cwd)[0].reason,'missing from base release');
 }finally{rmSync(cwd,{recursive:true,force:true})}
});
