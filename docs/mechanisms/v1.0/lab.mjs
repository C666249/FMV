import {deriveHeroTracks,deriveCascade} from '../../../packages/core/mechanism-transfer.mjs';
import {sampleGroup,easeOut,handoffReady} from '../../../packages/core/shared-element.mjs';
import {extentAt} from '../../../packages/core/transfer-planner.mjs';
const $=id=>document.getElementById(id);
const hstage=$('heroStage'),plane=$('heroPlane'),hslider=$('heroProgress'),cslider=$('cascadeProgress'),rows=$('rows'),shell=$('curtain');
const reduced=()=>matchMedia('(prefers-reduced-motion: reduce)').matches;
const scenes={
 song:[['cover','media',''],['name','text','Lunaxy'],['play','surface','']],
 metric:[['amount','text','¥ 128.00']],
 quote:[['quote','text','选中的原文']]
};
let hero=[],hp=0,heroRAF=0,heroGoal=0,scene='song',proxies=[];
function createGuide(role,kind,value){
 const g=document.createElement('span');g.className='guide '+(kind==='media'?'cover':kind==='surface'?'action':'text');g.dataset.role=role;g.dataset.kind=kind;
 if(kind==='text'){g.textContent=value;const baseline=document.createElement('span');baseline.className='baseline';g.append(baseline)}
 g.setAttribute('aria-hidden','true');return g;
}
function measure(el){
 const r=el.getBoundingClientRect(),root=hstage.getBoundingClientRect(),kind=el.dataset.kind,c=getComputedStyle(el);
 const corner=c.borderTopLeftRadius;const radius=Math.min(r.width/2,r.height/2,corner.endsWith('%')?(parseFloat(corner)||0)*Math.min(r.width,r.height)/100:parseFloat(corner)||0);
 return {entity:scene,role:el.dataset.role,kind,visible:true,rect:{x:r.x-root.x,y:r.y-root.y,w:r.width,h:r.height},radius,...(kind==='text'?{baseline:el.querySelector('.baseline').getBoundingClientRect().top-root.y,fontSize:parseFloat(c.fontSize)}:{})};
}
function renderHero(p){
 hp=Math.max(0,Math.min(1,p));hslider.value=Math.round(hp*1000);const frames=sampleGroup(hero,easeOut(hp));
 frames.forEach((f,i)=>{const n=proxies[i],r=f.rect;Object.assign(n.style,{left:r.x+'px',top:r.y+'px',width:r.w+'px',height:r.h+'px',borderRadius:f.radius+'px'});if(hero[i].kind==='text'){n.style.fontSize=f.fontSize+'px';n.style.top=r.y+'px'}});
 $('heroInfo').textContent=`${hero.length} 条独立轨道 · ${Math.round(hp*100)}% · ${hp===1?frames.every((f,i)=>handoffReady(f,hero[i].to))?'落点验证通过':'落点误差':'同一几何核心'}`;
}
function rebuildHero(){
 const [a,b]=[...hstage.querySelectorAll('.items')];hero=deriveHeroTracks([...a.children].map(measure),[...b.children].map(measure),{coordinateSpace:'lab'}).tracks;
 plane.replaceChildren();proxies=hero.map(t=>{
 const e=document.createElement('span');e.className='proxy '+(t.kind==='media'?'cover':t.kind==='surface'?'action':'text');
 if(t.kind==='text'){e.textContent=scenes[scene].find(x=>x[0]===t.to.role)[2];const baseline=document.createElement('span');baseline.className='baseline';e.append(baseline);}
 if(t.kind==='surface')e.innerHTML='<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9 5v14l11-7z" fill="currentColor"/></svg>';
 plane.append(e);return e;});
 renderHero(hp);
}
function selectHero(value){
 cancelAnimationFrame(heroRAF);scene=value;hp=0;heroGoal=0;
 for(const items of hstage.querySelectorAll('.items')){items.replaceChildren();for(const [role,kind,value] of scenes[scene])items.append(createGuide(role,kind,value));}
 rebuildHero();
}
function animateHero(){
 cancelAnimationFrame(heroRAF);const from=hp;heroGoal=heroGoal===1?0:1;const goal=heroGoal,t0=performance.now(),duration=reduced()?0:Math.max(80,650*Math.abs(goal-from));
 const frame=now=>{const f=duration?Math.min(1,(now-t0)/duration):1;renderHero(from+(goal-from)*f);if(f<1)heroRAF=requestAnimationFrame(frame);};heroRAF=requestAnimationFrame(frame);
}
$('heroScene').onchange=e=>selectHero(e.target.value);$('heroToggle').onclick=animateHero;
hslider.oninput=()=>{cancelAnimationFrame(heroRAF);renderHero(+hslider.value/1000);heroGoal=hp>=.5?1:0;};
const clabels={vertical:['证据规则','管辖制度','强制措施'],horizontal:['移动','查看','收藏']};
let mode='vertical',opened=true,cplan=null,cf=1,full=0,crun=0;
const rect=n=>{const r=n.getBoundingClientRect(),root=rows.getBoundingClientRect();return {x:r.x-root.x,y:r.y-root.y,w:r.width,h:r.height}};
function makeCascade(open){
 full=rows.getBoundingClientRect().height;
 return deriveCascade([...rows.children].map(n=>({id:n.dataset.id,rect:rect(n)})),{open,topology:mode,reduced:reduced(),sharedClipBand:true});
}
function renderCascade(f,origin=null){
 cf=Math.max(0,Math.min(1,f));cslider.value=Math.round(cf*1000);
 const time=cplan.totalMs*cf;
 const from=origin?.height??(opened?0:full);
 shell.style.height=extentAt(from,opened?full:0,time,cplan)+'px';
 for(const child of rows.children){
 const tr=cplan.children.find(x=>x.id===child.dataset.id);
 const p=tr.duration?Math.max(0,Math.min(1,(time-tr.start)/tr.duration)):1;
 const initial=origin?.alphas.get(tr.id)??(opened?0:1);
 const alpha=initial+((opened?1:0)-initial)*easeOut(p);child.style.opacity=alpha;
 }
 $('cascadeInfo').textContent=(opened?'显露：':'逆序回收：')+cplan.children.map(t=>clabels[mode][Number(t.id)]).join(' / ')+` · ${Math.round(cf*100)}% · 父容器保留 ${Math.round(cplan.holdMs)}ms`;
}
function selectCascade(value){
 cancelAnimationFrame(crun);mode=value;rows.classList.toggle('horizontal',mode==='horizontal');rows.replaceChildren();clabels[mode].forEach((label,i)=>{const n=document.createElement('div');n.textContent=label;n.dataset.id=String(i);n.className='item';rows.append(n)});
 opened=true;cplan=makeCascade(true);renderCascade(1);
}
function animateCascade(){
 cancelAnimationFrame(crun);
 const origin={height:shell.getBoundingClientRect().height,alphas:new Map([...rows.children].map(n=>[n.dataset.id,+getComputedStyle(n).opacity]))};
 opened=!opened;cplan=makeCascade(opened);const t0=performance.now(),dur=cplan.totalMs;
 const frame=now=>{const f=dur?Math.min(1,(now-t0)/dur):1;renderCascade(f,origin);if(f<1)crun=requestAnimationFrame(frame);};crun=requestAnimationFrame(frame);
}
$('cascadeScene').onchange=e=>selectCascade(e.target.value);$('cascadeToggle').onclick=animateCascade;
cslider.oninput=()=>{cancelAnimationFrame(crun);renderCascade(+cslider.value/1000);};
selectHero('song');selectCascade('vertical');
let resizeTimer;window.addEventListener('resize',()=>{clearTimeout(resizeTimer);resizeTimer=setTimeout(()=>{cancelAnimationFrame(crun);rebuildHero();cplan=makeCascade(opened);renderCascade(1);},60);});
document.documentElement.dataset.labReady='true';
