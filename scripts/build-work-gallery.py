"""Build ONLY workspace-work; never touches workspace-chat or the legacy gallery."""
from pathlib import Path
import argparse,base64,json,re,subprocess,sys
ROOT=Path(__file__).resolve().parents[1]
WORK=ROOT/'workspace-work'
def read(p):return (ROOT/p).read_text(encoding='utf-8')
def bundle_module(p):return re.sub(r'^import .+?;\s*','',read(p),flags=re.M).replace('export ','')
def render():
 script="""import {readFileSync} from 'node:fs';import {normalizeCatalogs,discoverDocuments} from './workspace-work/catalog-model.mjs';
import {execFileSync} from 'node:child_process';import {parseDocument} from './workspace-work/catalog-model.mjs';
const files=['components','web-patterns','page-patterns'].map(n=>JSON.parse(readFileSync('catalog/'+n+'.json','utf8')));
const rows=normalizeCatalogs(...files);const tree=execFileSync('git',['ls-files'],{encoding:'utf8'}).trim().split(/\\r?\\n/).map(path=>({path,type:'blob'}));
for(const f of discoverDocuments(tree,rows)){const r=parseDocument(f.source,readFileSync(f.source,'utf8'));if(!rows.some(x=>x.id===r.id))rows.push(r);}
console.log(JSON.stringify(rows));"""
 items=json.loads(subprocess.check_output(['node','--input-type=module','-e',script],cwd=ROOT,text=True,encoding='utf-8'))
 tree=[]
 paths=subprocess.check_output(['git','ls-files','--cached','--others','--exclude-standard'],cwd=ROOT,text=True,encoding='utf-8').splitlines()
 dirs=set()
 for p in sorted(set(paths)):
  f=ROOT/p
  if not f.is_file():continue
  tree.append(dict(path=p,type='blob',size=None))
  parent=Path(p).parent
  while str(parent)!='.':dirs.add(parent.as_posix());parent=parent.parent
 tree.extend(dict(path=p,type='tree') for p in sorted(dirs))
 scenes=read('workspace-work/scenes.js')
 types=dict(re.findall(r"'((?:FMV|APP|PAGE)-[A-Z0-9-]+-\d{3})':'([a-z0-9]+)'",scenes))
 for item in items:
  preview=WORK/'previews'/f"{item['id']}.jpg"
  if preview.is_file():item['preview']='data:image/jpeg;base64,'+base64.b64encode(preview.read_bytes()).decode('ascii')
 labels={'background':'背景','content':'内容','cover-shelf':'封面与书架','document':'独立规范','gesture':'手势','glass':'玻璃','layout':'布局','motion':'运动','navigation':'导航','page':'页面范式','reader':'阅读器','search':'搜索','web':'Web 交互'}
 modules=[[c,labels.get(c,c),c,c,'layout'] for c in sorted({r['module'] for r in items})]
 data=dict(catalog=items,modules=modules,snapshot=tree,types=types,frequent=read('catalog/frequent-components.md'))
 model=read('workspace-work/catalog-model.mjs').replace('export ','')
 physics='const FMVPhysics=(()=>{'+bundle_module('packages/web/fmv-chicago-motion.mjs')+';return {surfacePath,simulateLiquidStep,growGuide,countTo};})();'
 reorder='const FMVReorder=(()=>{'+bundle_module('packages/core/yield.mjs')+bundle_module('packages/web/reorder.mjs')+';return {enableReorder};})();'
 runtime=physics+reorder+read('workspace-work/real-adapters.js')+read('workspace-work/lab.js')+read('workspace-work/runtime.js')
 values={'__FMV_WORK_DATA__':json.dumps(data,ensure_ascii=False,separators=(',',':')).replace('</','<\\/'),'__FMV_WORK_MODEL__':model,'__FMV_WORK_SCENES__':scenes,'__FMV_WORK_RUNTIME__':runtime,'__FMV_WORK_CSS__':read('workspace-work/scenes.css')+read('workspace-work/work.css')}
 html=read('workspace-work/shell.template.html')
 for k,v in values.items():
  assert html.count(k)==1,(k,html.count(k));html=html.replace(k,v)
 html=html.replace('</main>', '<noscript><p>当前已禁用 JavaScript。请在 GitHub 阅读 <a href="https://github.com/C666249/FMV/blob/main/catalog/frequent-components.md">常用组件 MD</a> 和组件目录。</p></noscript></main>')
 return html
def main():
 parser=argparse.ArgumentParser();parser.add_argument('--check',action='store_true');args=parser.parse_args()
 html=render();out=WORK/'index.html'
 if args.check:
  if not out.exists() or out.read_text(encoding='utf-8')!=html:print('Work gallery stale');return 1
 else:out.write_text(html,encoding='utf-8');print('Built independent Work gallery:',len(html),'characters')
 return 0
if __name__=='__main__':sys.exit(main())
