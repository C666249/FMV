import {LEDGER_MOTION,rubberOffset,swipeStage,elasticTabAt,deletionPath,flightAt,reflowDeltas,clamp} from '../core/flowledger-motion.mjs';
const $=s=>document.querySelector(s);
const reduce=matchMedia('(prefers-reduced-motion: reduce)');
const ledger=$('#ledger'),tabs=[...document.querySelectorAll('[data-tab]')],selection=$('#selection');
const entries=[
  {id:'t1',title:'蓝山咖啡',kind:'餐饮',time:'今天 15:38',amount:'- 38.00',icon:'coffee',theme:'cafe'},
  {id:'t2',title:'城市轨道交通',kind:'出行',time:'今天 08:15',amount:'- 6.00',icon:'train',theme:'rail'},
  {id:'t3',title:'周末生活超市',kind:'生活',time:'昨天 20:21',amount:'- 146.80',icon:'market',theme:'market'},
  {id:'t4',title:'数字娱乐',kind:'娱乐',time:'昨天 18:40',amount:'- 68.00',icon:'games',theme:'games'},
  {id:'t5',title:'午后烘焙',kind:'餐饮',time:'周一 12:00',amount:'- 49.90',icon:'misc',theme:'misc'}
];
let current=0,activeAnimation=null,hapticEnabled=true,toastTimer=0,occupied=false;
function toast(text){const el=$('#toast');el.textContent=text;el.classList.add('visible');clearTimeout(toastTimer);toastTimer=setTimeout(()=>el.classList.remove('visible'),2200);}
function vibrate(stage){if(!hapticEnabled||reduce.matches||!navigator.vibrate)return;try{navigator.vibrate(stage===2?[20,30,16]:9)}catch{}}
function makeRow(data){
 const row=document.createElement('div');row.className='ledger-row';row.dataset.id=data.id;
 row.innerHTML=`<div class="underlay"><span class="hint">向左滑动 · 编辑 / 删除</span></div><div class="surface"><div class="merchant-icon ${data.theme}"><svg class="fl-svg-icon" aria-hidden="true" focusable="false" viewBox="0 0 24 24"><use href="#fl-${data.icon}"></use></svg></div><div class="merchant-copy"><strong>${data.title}</strong><small>${data.kind} · ${data.time}</small></div><div class="amount">${data.amount}</div></div>`;
 setupSwipe(row);return row;
}
function showRows(){ledger.innerHTML='';for(const x of entries)ledger.append(makeRow(x));if(!entries.length)ledger.innerHTML='<div class="ledger-empty">账单已整理完毕。<br>点击「恢复演示账单」重新体验。</div>';}
function resetRow(row,animate){const surface=row.querySelector('.surface'),hint=row.querySelector('.hint');surface.getAnimations().forEach(x=>x.cancel());
 if(animate&&!reduce.matches){surface.animate([{transform:surface.style.transform||'translateX(0px)'},{transform:'translateX(0px)'}],{duration:240,easing:'cubic-bezier(.18,1.25,.35,1)'}).onfinish=()=>surface.style.transform='translateX(0px)';}else surface.style.transform='translateX(0px)';
 hint.style.opacity='0';row.querySelector('.underlay').classList.remove('danger');}
function setupSwipe(row){const surface=row.querySelector('.surface'),hint=row.querySelector('.hint'),underlay=row.querySelector('.underlay');let startX=0,startY=0,tracking=false,stage=0,pid=null;
 row.addEventListener('pointerdown',ev=>{if(occupied||ev.button!==0)return;pid=ev.pointerId;startX=ev.clientX;startY=ev.clientY;tracking=false;stage=0;surface.getAnimations().forEach(x=>x.cancel());row.setPointerCapture(pid);});
 row.addEventListener('pointermove',ev=>{if(pid!==ev.pointerId||occupied)return;const dx=ev.clientX-startX,dy=ev.clientY-startY;if(!tracking&&dx<-7&&Math.abs(dx)>Math.abs(dy)*1.16){tracking=true;row.style.touchAction='none';}
  if(!tracking)return;ev.preventDefault();const width=Math.max(row.clientWidth,200),travel=Math.max(0,-dx),next=swipeStage(travel,width);
  surface.style.transform=`translate3d(${-rubberOffset(travel,width)}px,0,0)`;
  if(next!==stage){stage=next;if(next){vibrate(stage);if(stage===2&&!reduce.matches){surface.animate([{transform:`translateX(${-rubberOffset(travel,width)}px) scale(1.018,.978)`},{transform:`translateX(${-rubberOffset(travel,width)}px) scale(1)`}],{duration:280,easing:'cubic-bezier(.2,1.2,.2,1)'});hint.animate([{transform:'scale(.93)'},{transform:'scale(1)'}],{duration:230,easing:'cubic-bezier(.2,1.3,.3,1)'})}}}
  underlay.classList.toggle('danger',stage===2);hint.textContent=stage===2?'松手删除  ×':stage===1?'松手编辑  ✎':'向左滑动 · 编辑 / 删除';hint.style.opacity=String(Math.min(1,.1+travel/(width*.19)));
 });
 function end(ev,cancel=false){if(pid!==ev.pointerId)return;pid=null;row.style.touchAction='pan-y';try{row.releasePointerCapture(ev.pointerId)}catch{}const choice=stage,didDrag=tracking;stage=0;tracking=false;
  if(cancel||!didDrag||choice===0){resetRow(row,true);return;}
  if(choice===1){const a=surface.animate([{transform:surface.style.transform},{transform:'translateX(0px)'}],{duration:reduce.matches?0:215,easing:'cubic-bezier(.2,1.2,.2,1)'});a.onfinish=()=>{resetRow(row,false);toast('编辑档位 · 已恢复卡片位置（演示）')};return;}
  deleteWithFlight(row);
 }
 row.addEventListener('pointerup',ev=>end(ev));row.addEventListener('pointercancel',ev=>end(ev,true));
}
function animateFLIP(oldRects){const newRects=new Map([...ledger.querySelectorAll('.ledger-row')].map(row=>[row.dataset.id,row.getBoundingClientRect().top]));
 const deltas=reflowDeltas(oldRects,newRects);for(const row of ledger.querySelectorAll('.ledger-row')){const d=deltas.get(row.dataset.id);if(d===undefined)continue;row.getAnimations().forEach(x=>x.cancel());
 row.animate([{transform:`translateY(${d}px)`},{transform:'translateY(0px)'}],{duration:reduce.matches?0:LEDGER_MOTION.reflowMs,easing:'cubic-bezier(.18,.80,.24,1)'});}}
function deleteWithFlight(row){if(occupied)return;occupied=true;const surface=row.querySelector('.surface'),rect=surface.getBoundingClientRect();
 const ghost=surface.cloneNode(true);ghost.classList.add('ghost');ghost.style.left=`${rect.left}px`;ghost.style.top=`${rect.top}px`;ghost.style.width=`${rect.width}px`;ghost.style.height=`${rect.height}px`;ghost.style.transform='';document.body.append(ghost);row.style.opacity='0';
 const path=deletionPath({startX:rect.left,startY:rect.top,width:rect.width,height:rect.height});const t0=performance.now(),flightDuration=reduce.matches?0:LEDGER_MOTION.flightMs;
 function settle(){ghost.remove();const itemIndex=entries.findIndex(x=>x.id===row.dataset.id);if(itemIndex>=0)entries.splice(itemIndex,1);const old=new Map([...ledger.querySelectorAll('.ledger-row')].map(x=>[x.dataset.id,x.getBoundingClientRect().top]));row.remove();if(!entries.length)ledger.insertAdjacentHTML('beforeend','<div class="ledger-empty">账单已整理完毕。<br>点击「恢复演示账单」重新体验。</div>');requestAnimationFrame(()=>{animateFLIP(old);occupied=false;toast('卡片右上飞出 · 下方账单连续补位')});}
 if(!flightDuration){settle();return;}
 function frame(now){const linear=clamp((now-t0)/flightDuration,0,1); // Android PathInterpolator(.19,.47,.25,1) approximated with a cubic easing LUT.
  const eased=easeBezier(.19,.47,.25,1,linear);const p=flightAt(path,eased);
  ghost.style.transform=`translate3d(${p.x-rect.left}px,${p.y-rect.top}px,0) rotate(${p.rotation}deg) scale(${p.scale})`;
  ghost.style.opacity=String(p.opacity);
  if(linear<1)requestAnimationFrame(frame);else settle();
 }requestAnimationFrame(frame);
}
function easeBezier(x1,y1,x2,y2,x){let low=0,high=1;for(let i=0;i<18;i++){const t=(low+high)/2,inv=1-t;const val=3*inv*inv*t*x1+3*inv*t*t*x2+t*t*t;if(val<x)low=t;else high=t;}const t=(low+high)/2,inv=1-t;return 3*inv*inv*t*y1+3*inv*t*t*y2+t*t*t;}
function positionThumb(left,width,scale=1){selection.style.left=`${left}px`;selection.style.width=`${width}px`;selection.style.transform=`scaleY(${scale})`;}
function switchTo(index,animate=true){if(index===current&&animate)return;const nav=$('.bottom'),padding=5,slot=(nav.clientWidth-2*padding)/tabs.length;
 const getCurrent=()=>{const rect=selection.getBoundingClientRect(),base=nav.getBoundingClientRect();return{left:rect.left-base.left,width:rect.width}};
 let initial=getCurrent();if(activeAnimation){cancelAnimationFrame(activeAnimation);activeAnimation=null;}
 const fromCenter=initial.left+initial.width/2,endCenter=padding+slot*(index+.5);current=index;
 tabs.forEach((x,i)=>{x.classList.toggle('selected',i===index);if(i===index)x.setAttribute('aria-current','page');else x.removeAttribute('aria-current');});
 document.querySelectorAll('.page').forEach(x=>x.classList.toggle('active',Number(x.dataset.page)===index));
 const millis=animate&&!reduce.matches?LEDGER_MOTION.tabMs:0,start=performance.now();
 function step(time){const p=millis?clamp((time-start)/millis,0,1):1;const o=elasticTabAt(p,fromCenter,endCenter,initial.width,slot,28);positionThumb(o.left,o.width,o.scaleY);if(p<1)activeAnimation=requestAnimationFrame(step);else{activeAnimation=null;positionThumb(padding+slot*index,slot,1);}}
 activeAnimation=requestAnimationFrame(step);
}
tabs.forEach((tab,index)=>tab.addEventListener('click',()=>switchTo(index)));
$('#restore').addEventListener('click',()=>{if(occupied)return;entries.splice(0,entries.length,...[
{id:'t1',title:'蓝山咖啡',kind:'餐饮',time:'今天 15:38',amount:'- 38.00',icon:'coffee',theme:'cafe'},
{id:'t2',title:'城市轨道交通',kind:'出行',time:'今天 08:15',amount:'- 6.00',icon:'train',theme:'rail'},
{id:'t3',title:'周末生活超市',kind:'生活',time:'昨天 20:21',amount:'- 146.80',icon:'market',theme:'market'},
{id:'t4',title:'数字娱乐',kind:'娱乐',time:'昨天 18:40',amount:'- 68.00',icon:'games',theme:'games'},
{id:'t5',title:'午后烘焙',kind:'餐饮',time:'周一 12:00',amount:'- 49.90',icon:'misc',theme:'misc'}]);showRows();switchTo(0,false);toast('流水已恢复，可以再次左滑');});
$('#haptics').addEventListener('change',ev=>{hapticEnabled=ev.target.checked;toast(hapticEnabled?'触觉反馈已开启（取决于设备浏览器）':'触觉反馈已关闭');});
$('#reduce-motion').textContent=reduce.matches?'已减少':'跟随系统';
showRows();requestAnimationFrame(()=>switchTo(0,false));
window.addEventListener('resize',()=>switchTo(current,false));
