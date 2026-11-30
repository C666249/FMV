/* Loaded before PDV boot. Shell motion, history and scroll code remain the v0.4.7 implementation. */
const WORK_TYPES={...P.types,...WORK_EXTRA};
let frequentRows=parseFrequent(P.frequent),workRevision='main';
function call(r){return r.id+' | '+r.title+'\nRepository: https://github.com/C666249/FMV\nSource: '+r.source+'\nMotion: '+(r.motion||r.note||'')+'\nAdapter: '+(workType(r)?'workspace-work/'+(WORK_EXTRA[r.id]?'real-adapters.js':'scenes.js'):'未实现')+'\n'+workStatus(r);}
function rawURL(path,sha=workRevision){return 'https://raw.githubusercontent.com/C666249/FMV/'+sha+'/'+path.split('/').map(encodeURIComponent).join('/');}
function card(r){
 const c=el('article','card'),v=el('button','cover work-cover fmv-press');c.dataset.resource=r.id;v.setAttribute('aria-label','查看 '+r.title);if(r.preview){v.append(image(r.preview,r.title+' · 实际场景截图'));v.classList.add('scene-thumbnail');}else v.append(icon(workType(r)?'layout':'book'),el('span','',workType(r)?'交互实验室':'规范 / 源码'),el('strong','',r.title));v.onclick=()=>openDetail(r,v);
 const f=el('button','fav fmv-press'+(saved.has(r.id)?' on':''));f.setAttribute('aria-label','收藏');f.setAttribute('aria-pressed',String(saved.has(r.id)));f.append(icon('heart'));f.onclick=()=>{saved.has(r.id)?saved.delete(r.id):saved.add(r.id);try{localStorage.setItem('fmv-work-favorites',JSON.stringify([...saved]));}catch{}render(false);};
 const info=el('div','info'),meta=el('div','meta');meta.append(el('span','',r.id),el('span','',!workType(r)?'未实现 Web adapter':incomplete[workType(r)]?'部分实现':'Web adapter'));info.append(meta,el('h3','',r.title),el('p','',r.origin||'FMV'));info.onclick=()=>openDetail(r,v);c.append(v,f,info);return c;
}
function render(anim=true){
 for(const n of document.querySelectorAll('.nav')){n.classList.toggle('active',n.dataset.page===page);if(n.dataset.page==='saved')n.lastElementChild.textContent=saved.size;if(n.dataset.page==='frequent')n.lastElementChild.textContent=new Set(frequentRows.flatMap(r=>r.ids)).size;}
 $('eyebrow').textContent=page==='repo'?'REPOSITORY / FMV':page==='frequent'?'FREQUENT COMPONENTS / FMV':'FLUID MOTION VAULT / WORK';
 $('repo').classList.toggle('hidden',page!=='repo');$('library').classList.toggle('hidden',page==='repo');
 if(page==='repo'){for(const [n]of [...activeReveals])settleReveal(n);observed.clear();return;}
 for(const b of $('seg').querySelectorAll('button'))b.setAttribute('aria-pressed',String(b.dataset.filter===filter));thumb(anim);
 const byId=new Map(catalog.map(r=>[r.id,r])),frequentIds=new Set(frequentRows.flatMap(r=>r.ids));
 const aliases=new Map();for(const row of frequentRows)for(const id of row.ids){const a=aliases.get(id)||[];a.push(row);aliases.set(id,a);}
 let pool=page==='frequent'?frequentRows.flatMap(row=>row.ids.map(id=>byId.get(id)||{id,title:row.alias,origin:row.origin,source:'catalog/frequent-components.md',description:'MD 正式 ID 尚未登记',status:'缺少索引',module:'document',category:'常用'})):catalog;
 pool=[...new Map(pool.map(r=>[r.id,r])).values()];
 const query=$('search').value.trim().toLowerCase();const rows=pool.filter(r=>(page==='all'||page==='frequent'||page==='saved'&&saved.has(r.id)||r.module===page)&&(filter==='all'||filter==='visual'&&workType(r)||filter==='web'&&(workType(r)||r.platforms?.some(s=>/web/i.test(s)))||filter==='app'&&r.platforms?.some(s=>/android|flutter|app|native|compose/i.test(s))||filter==='reference'&&(!workType(r)||incomplete[workType(r)]))&&[r.id,r.title,r.origin,r.description,...(aliases.get(r.id)||[]).flatMap(a=>[a.alias,a.distinction,a.origin])].join(' ').toLowerCase().includes(query));
 $('count').textContent=rows.length+' 项';
 let note=$('frequentNote');if(!note){note=el('div','frequent-note');note.id='frequentNote';$('grid').before(note);}note.replaceChildren();note.classList.toggle('hidden',page!=='frequent');if(page==='frequent')note.append(anchor('常用组件 MD',repoURL('catalog/frequent-components.md'),'book'));
 const grid=$('grid'),ids=new Set(rows.map(r=>r.id));for(const n of [...grid.children])if(!ids.has(n.dataset.resource)){observed.delete(n);if(activeReveals.has(n))settleReveal(n);n.remove();}
 if(!rows.length){grid.replaceChildren(el('p','empty','没有匹配的组件'));return;}
 rows.forEach((r,i)=>{let n=cardCache.get(r.id);if(!n){n=card(r);cardCache.set(r.id,n);}const f=n.querySelector('.fav');f.classList.toggle('on',saved.has(r.id));f.setAttribute('aria-pressed',String(saved.has(r.id)));if(grid.children[i]!==n)grid.insertBefore(n,grid.children[i]||null);watch(n);});
}
function paintDetail(r,s){
 workCleanup();if(s)settleReveal(s.closest('.card'));source=s;const start=visibleRect(s);++detailToken;detailOpen=true;
 const panel=$('dialog');panel.replaceChildren();const top=el('div','dialogtop'),close=el('button','close fmv-press');close.append(icon('close'));close.setAttribute('aria-label','关闭详情');close.onclick=closeDetail;top.append(el('div','eyebrow',r.id),close);
 const cover=el('div','detailcover');if(r.preview)cover.append(image(r.preview,r.title+' · 同一场景'));else cover.textContent=r.title;panel.append(top,cover,el('h2','',r.title),el('p','',r.origin||'FMV'));
 const alias=frequentRows.filter(row=>row.ids.includes(r.id));for(const row of alias)panel.append(el('p','note',row.alias+' · '+row.distinction));
 const lab=el('section','section');panel.append(lab);const actions=el('div','detailactions');if(safePath(r.source))actions.append(anchor('真实源码 / 规范',repoURL(r.source),'code'));if(safePath(r.motion||r.note))actions.append(anchor('Motion DNA',repoURL(r.motion||r.note),'book'));if(workType(r))actions.append(anchor('Web adapter',repoURL('workspace-work/'+(WORK_EXTRA[r.id]?'real-adapters.js':'scenes.js')),'code'));actions.append(act('复制调用信息','copy',()=>copy(call(r))));panel.append(actions,el('pre','params',call(r)));
 $('overlay').classList.add('open');$('overlay').setAttribute('aria-hidden','false');panel.scrollTop=0;mountWorkLab(lab,r);close.focus({preventScroll:true});
 if(start&&!reduced()){panel.style.transition='none';panel.style.transform='none';const dest=cover.getBoundingClientRect();panel.style.transition='';panel.style.transform='';flyHero(s,cover,false,start,dest);}
}
async function paintFile(p,autoScroll=true){
 if(!safePath(p))return;const token=++fileToken;selectedPath=p;for(const r of $('tree').querySelectorAll('.row'))r.classList.toggle('selected',r.dataset.path===p);
 const box=$('filebox'),body=el('pre','doc','读取文件…');box.replaceChildren(el('h2','',p.split('/').pop()),el('div','path',p),body,anchor('GitHub 文件',repoURL(p)),act('复制路径','copy',()=>copy(p)));
 try{const res=await fetch(rawURL(p),{signal:AbortSignal.timeout(12000)});if(!res.ok)throw Error();const text=await res.text();if(token!==fileToken)return;body.textContent=text.slice(0,120000);}catch{if(token===fileToken)body.textContent=p==='catalog/frequent-components.md'?P.frequent:'读取失败，请打开 GitHub 文件。';}
 if(autoScroll&&innerWidth<800)box.scrollIntoView({behavior:reduced()?'instant':'smooth',block:'start'});
}
async function syncCatalog(force=false){
 if(syncBusy||document.hidden||(!force&&Date.now()-lastSync<60000))return;if(detailOpen||routeState?.side)return;
 syncBusy=true;$('syncAssets').disabled=true;lastSync=Date.now();const status=$('syncStatus');status.textContent='正在同步真实仓库…';
 try{
  const treeRes=await fetch('https://api.github.com/repos/C666249/FMV/git/trees/main?recursive=1',{cache:'no-store',signal:AbortSignal.timeout(12000)});if(!treeRes.ok)throw Error('tree');const data=await treeRes.json();if(data.truncated||!Array.isArray(data.tree))throw Error('tree');
  const sha=data.sha;const paths=['catalog/components.json','catalog/web-patterns.json','catalog/page-patterns.json','catalog/frequent-components.md'];
  const results=await Promise.allSettled(paths.map(async path=>{const res=await fetch(rawURL(path,sha),{cache:'no-store',signal:AbortSignal.timeout(12000)});if(!res.ok)throw Error(path);return path.endsWith('.json')?res.json():res.text();}));
  if(results.some(r=>r.status==='rejected'))throw Error('catalog');
  if(detailOpen||routeState?.side){status.textContent='关闭详情后同步';return;}
  const next=normalizeCatalogs(...results.slice(0,3).map(r=>r.value));const documents=discoverDocuments(data.tree,next);let documentFailures=0;
  for(let i=0;i<documents.length;i+=6){await Promise.all(documents.slice(i,i+6).map(async d=>{let row=d;try{const res=await fetch(rawURL(d.source,sha),{signal:AbortSignal.timeout(8000)});if(!res.ok)throw Error();row=parseDocument(d.source,await res.text());}catch{documentFailures++;row=P.catalog.find(r=>r.source===d.source)||d;}if(!next.some(r=>r.id===row.id))next.push(row);}));}
  if(!next.length)throw Error('empty');
  for(const r of next){const preview=P.catalog.find(item=>item.id===r.id)?.preview;if(preview)r.preview=preview;}
  if(detailOpen||routeState?.side){status.textContent='关闭详情后同步';return;}
  const changed=JSON.stringify(next)!==JSON.stringify(catalog),nextFrequent=parseFrequent(results[3].value),frequentChanged=JSON.stringify(nextFrequent)!==JSON.stringify(frequentRows);
  if(changed){const byId=new Map(next.map(r=>[r.id,r]));for(const old of catalog){if(JSON.stringify(old)!==JSON.stringify(byId.get(old.id))){const node=cardCache.get(old.id);if(node){observed.delete(node);if(activeReveals.has(node))settleReveal(node);node.remove();cardCache.delete(old.id);}}}catalog.splice(0,catalog.length,...next);}
  treeData=data.tree.map(f=>({path:f.path,type:f.type,size:f.size??null}));frequentRows=nextFrequent;workRevision=sha;
  status.textContent='实时仓库 · '+sha.slice(0,7)+(documentFailures?' · 部分文档使用快照':'');$('treeStatus').textContent=status.textContent;if(changed||frequentChanged)render(false);if(page==='repo')renderTree();
 }catch{status.textContent='实时读取失败 · 正在使用发布快照';$('treeStatus').textContent='实时读取失败 · 保留目录快照';if(force)toast('实时读取失败，已保留快照');}
 finally{syncBusy=false;$('syncAssets').disabled=false;}
}
// Capture close to dispose rAFs, observers and pointer controllers before the shell returns.
const originalHideWorkDetail=hideDetail;
hideDetail=function(){workCleanup();workCleanup=()=>{};originalHideWorkDetail();};
document.querySelector('.footnote').append(el('div','sync-message','Work 独立版本'),anchor('比较 Chat 版','../workspace-chat/','layout'));
