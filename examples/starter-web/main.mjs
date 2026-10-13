import { mountStackApp, staggerDelay, prefersLessMotion } from '../../packages/web/app-shell.mjs';
const $ = (q) => document.querySelector(q);
const labels={home:'总览',library:'组件库',agent:'Agent 轨迹',settings:'设计系统'};
let countStarted=false;
const stack=mountStackApp({onRouteChange:(route)=>{$('#breadcrumb-label').textContent=labels[route]||route; if(route==='home')animateCount();}});
const motifs=[
 {title:'长按悬浮排序',subtitle:'Lunaxy · Android / Web',category:'gesture',icon:'↕',state:'extracted-beta'},
 {title:'弹性邻项让位',subtitle:'Lunaxy · Core / Android / Web',category:'motion',icon:'≋',state:'extracted-beta'},
 {title:'双面卡片翻转',subtitle:'Lunaxy · Android / Web',category:'motion',icon:'◫',state:'extracted-beta'},
 {title:'逐项级联抽屉',subtitle:'Nexa · motion recipe',category:'motion',icon:'▤',state:'documented'},
 {title:'粒子场氛围背景',subtitle:'Web reference · GPU budget',category:'visual',icon:'✦',state:'documented'},
 {title:'橡胶惯性分段器',subtitle:'FMV · motion recipe',category:'gesture',icon:'≡',state:'documented'}
];
let category='all'; let lastToast;
function renderCards(){const needle=$('#library-search').value.trim().toLocaleLowerCase();const results=motifs.filter(x=>(category==='all'||x.category===category)&&`${x.title} ${x.subtitle} ${x.state}`.toLocaleLowerCase().includes(needle));$('#library-results').innerHTML=results.length?results.map(x=>`<button class="panel pad pattern-card" data-preview="${x.title}" aria-label="查看${x.title}"><div class="pattern-top"><span class="pattern-icon" aria-hidden="true">${x.icon}</span><span class="pill" style="font-size:10px">${x.state}</span></div><div><div class="pattern-title">${x.title}</div><div class="pattern-meta">${x.subtitle}</div></div></button>`).join(''):'<div class="empty">没有匹配项，请更换搜索条件。</div>';}
renderCards();$('#library-search').addEventListener('input',renderCards);
document.querySelectorAll('[data-category]').forEach(b=>b.addEventListener('click',()=>{category=b.dataset.category;document.querySelectorAll('[data-category]').forEach(x=>x.dataset.active=String(x===b));renderCards();}));
document.addEventListener('keydown',e=>{if(e.key==='/'&&!['INPUT','TEXTAREA'].includes(document.activeElement?.tagName)){e.preventDefault();stack.navigate('library');$('#library-search').focus();}if(e.key==='Escape')closeSheet();});
function toast(message){clearTimeout(lastToast);$('#toast').textContent=message;$('#toast').dataset.open='true';lastToast=setTimeout(()=>$('#toast').dataset.open='false',2200);}
document.addEventListener('click',e=>{const preview=e.target.closest('[data-preview]');if(preview)toast(`${preview.dataset.preview} · 查看组件说明与原始实现`);});
function animateCount(){if(countStarted)return;countStarted=true;const reduced=prefersLessMotion();document.querySelectorAll('[data-count]').forEach(node=>{const target=Number(node.dataset.count);if(reduced){node.textContent=target;return;}const start=performance.now();function tick(t){const p=Math.min((t-start)/800,1);node.textContent=String(Math.round(target*(1-(1-p)**3)));if(p<1)requestAnimationFrame(tick);}requestAnimationFrame(tick);});}
if(stack.current==='home')animateCount();
const root=document.documentElement;const themeKey='personal-app-stack.preview.theme';
function setTheme(theme){root.dataset.theme=theme;$('#theme-toggle').textContent=theme==='dark'?'☀':'☾';$('#theme-toggle').setAttribute('aria-label',theme==='dark'?'切换浅色模式':'切换深色模式');$('#theme-button').textContent=theme==='dark'?'切换浅色模式':'切换深色模式';try{localStorage.setItem(themeKey,theme);}catch(_){}}
let savedTheme='light';try{savedTheme=localStorage.getItem(themeKey)||'light';}catch(_){}setTheme(savedTheme==='dark'?'dark':'light');
for(const id of ['theme-toggle','theme-button'])$(`#${id}`).addEventListener('click',()=>setTheme(root.dataset.theme==='dark'?'light':'dark'));
const sheet=$('#sheet'),backdrop=$('#sheet-backdrop');let focusOrigin=null;
function openSheet(){focusOrigin=document.activeElement;sheet.dataset.open='true';backdrop.dataset.open='true';sheet.setAttribute('aria-hidden','false');backdrop.setAttribute('aria-hidden','false');document.body.style.overflow='hidden';$('#sheet-title').focus();}
function closeSheet(){if(sheet.dataset.open!=='true')return;sheet.dataset.open='false';backdrop.dataset.open='false';sheet.setAttribute('aria-hidden','true');backdrop.setAttribute('aria-hidden','true');document.body.style.overflow='';focusOrigin?.focus?.();}
document.querySelectorAll('[data-open-sheet]').forEach(x=>x.addEventListener('click',openSheet));$('#sheet-cancel').addEventListener('click',closeSheet);backdrop.addEventListener('click',closeSheet);
$('#sheet-create').addEventListener('click',()=>{const title=$('#sheet-title').value.trim();if(!title){$('#sheet-title').focus();return;}closeSheet();$('#sheet-title').value='';toast(`已创建演示卡片「${title}」（仅当前会话）`);});
sheet.addEventListener('keydown',e=>{if(e.key!=='Tab')return;const controls=[...sheet.querySelectorAll('input,button')];const first=controls[0],last=controls.at(-1);if(e.shiftKey&&document.activeElement===first){e.preventDefault();last.focus();}else if(!e.shiftKey&&document.activeElement===last){e.preventDefault();first.focus();}});
for(const card of document.querySelectorAll('[data-accordion]')){const trigger=card.querySelector('.trigger');trigger.addEventListener('click',()=>{const open=card.dataset.open!=='true';card.dataset.open=String(open);trigger.setAttribute('aria-expanded',String(open));card.querySelectorAll('.cascade-item').forEach((el,i)=>el.style.setProperty('--stagger',`${open?staggerDelay(i):staggerDelay(card.querySelectorAll('.cascade-item').length-i-1)}ms`));});}
let runId=0;
$('#agent-run').addEventListener('click',async()=>{const serial=++runId;const run=$('#agent-run');run.disabled=true;const items=[...document.querySelectorAll('.trace-item')];items.forEach(x=>{x.dataset.state='queued';x.querySelector('small').textContent='等待';});$('#agent-status').textContent='执行中';$('#agent-response').textContent='正在模拟分步执行…';for(const item of items){if(serial!==runId)break;item.dataset.state='running';item.querySelector('small').textContent='运行中';await new Promise(resolve=>setTimeout(resolve,prefersLessMotion()?50:520));if(serial!==runId)break;item.dataset.state='done';item.querySelector('small').textContent='模拟完成 ✓';}if(serial===runId){$('#agent-status').textContent='模拟完成';$('#agent-response').textContent='建议组合：连续导航 + 渐进式抽屉 + 克制的状态反馈。请在真实 App 中以实际工具返回值更新节点。';run.disabled=false;}});
