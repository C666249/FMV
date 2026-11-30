#!/usr/bin/env node
// Run from the target site's Git repository. Paths are frozen files or directories.
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import { resolve } from 'node:path';

export function frozenDiff(base, head, paths, cwd=process.cwd()) {
  if (!base || !head || !paths.length) throw new Error('usage: verify-web-release.mjs BASE HEAD FROZEN_PATH...');
  const git = args => execFileSync('git', args, {cwd,encoding:'utf8',stdio:['ignore','pipe','pipe']});
  for (const ref of [base,head]) git(['rev-parse','--verify','--end-of-options',ref+'^{commit}']);
  const failures=[];
  for (const path of paths) {
    if (!path || path==='.' || path.startsWith('/') || path.split('/').includes('..')) throw new Error('Use relative frozen project paths: '+path);
    // ls-tree compares tracked file blobs/tree identity including modes, names and assets.
    const get = ref => git(['--literal-pathspecs','ls-tree',ref,'--',path.replace(/\/$/,'')]).trim();
    const before=get(base),after=get(head);
    if(!before) failures.push({path,reason:'missing from base release'});
    else if(before!==after) failures.push({path,reason:'frozen file or directory changed/deleted'});
  }
  return failures;
}
if (process.argv[1] && resolve(process.argv[1])===fileURLToPath(import.meta.url)) {
  try {
    const [base,head,...paths]=process.argv.slice(2);
    const failures=frozenDiff(base,head,paths);
    if(failures.length){for(const item of failures) console.error(item.path+': '+item.reason);process.exitCode=1;}
    else console.log('Frozen release check passed: '+paths.length+' paths');
  } catch(e) {console.error(e.message);process.exitCode=2;}
}
