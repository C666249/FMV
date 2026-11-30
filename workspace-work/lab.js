/* Independent Work laboratory. Parameter names map to individual scene algorithms. */
const field=(key,label,value,min,max,step=1,unit='')=>({key,label,value,min,max,step,unit});
const ms=(k,l,v,min=80,max=1600)=>field(k,l,v,min,max,10,'ms');
const scalar=(k,l,v,min=0,max=1,step=.01)=>field(k,l,v,min,max,step);
const WORK_SPECS={
 searchmorph:[ms('sink','下沉',250),ms('grow','横向生长',210),ms('overlap','提前重叠',210,0,600),ms('hold','下沉后等待',0,0,500),ms('close','逆序收纳',420)],
 gel:[ms('duration','胶囊滑行 / 凝胶回弹',760),scalar('deform','非对称圆角幅度',1,0,2)],
 ledger:[ms('duration','归槽',420),field('stretch','最大拉伸',28,0,70,1,'px'),scalar('stretchRatio','位移拉伸比例',.24),scalar('recoil','回摆系数',.045,0,.15,.005),scalar('squash','中段压扁',.045,0,.3,.005)],
 jelly:[scalar('push','邻项让位比例',.2,0,.6),scalar('scale','选中横向膨胀',1.19,1,1.4),scalar('scaleY','选中纵向膨胀',1.08,1,1.3),ms('stagger','邻项延迟',22,0,160)],
 rubber:[ms('settleMs','归槽回弹',370),scalar('projection','甩动预测秒数',.065,0,.2,.005)],
 gooey:[ms('travelMs','主胶囊移动',380),field('drops','聚合液滴数',15,3,32),field('radius','聚合半径',45,15,100,1,'px'),ms('mergeMs','液滴合并',530)],
 arc:[ms('duration','标签胶囊',470),ms('resultMs','结果状态延迟',380,0,1400)],
 cascade:[ms('openMs','父容器生长',446),ms('closeMs','父容器收纳',342),ms('stagger','逐项进入间隔',42,0,160),ms('exitStagger','逆序退出间隔',32,0,160)],
 search:[ms('entryMs','搜索条横入',420),ms('historyMs','历史抽屉撑高',597),ms('stagger','历史条目间隔',60,0,150),ms('exitMs','幕布退出',320)],
 flip:[ms('duration','双面翻转',520),field('perspective','透视距离',800,300,1600,10,'px')],
 mask:[ms('duration','遮蔽片滑移',560),field('reveal','揭开距离',105,70,120,1,'%')],
 deck:[scalar('rotation','跟手旋转系数',.12,0,.3),field('threshold','飞出阈值',27,15,120,1,'px'),scalar('throwScale','飞出位移倍数',3,1.5,6,.1)],
 deck360:[scalar('rotation','跟手旋转系数',.12,0,.3),field('threshold','甩飞阈值',27,15,120,1,'px'),scalar('throwScale','飞出位移倍数',3,1.5,6,.1)],
 slosh:[scalar('spring','液面弹簧频率',8.2,3,18,.1),scalar('damping','液面阻尼比',.67,.15,1.2),scalar('target','目标液位',.8,.15,.95)],
 glassmenu:[ms('duration','原点生长',450),ms('stagger','菜单项间隔',52,0,160),field('blur','玻璃模糊',15,0,30,1,'px')],
 sheet:[ms('duration','底部弹出',480),field('blur','背景模糊',20,0,36,1,'px')],
 flight:[ms('duration','飞出',640),field('dx','横向飞行',80,20,200,1,'px'),field('dy','向上飞行',150,40,280,1,'px')],
 reflow:[ms('duration','补位',360),ms('delay','删除后等待',40,0,300)],
 reorder:[ms('holdMs','长按拾起',240,120,700)],
 swipe:[scalar('knee','阻力拐点 / 宽度',.17,.08,.28),scalar('cap','最大位移 / 宽度',.34,.3,.55),scalar('resistance','初段跟手比例',.81,.3,1)],
 cover:[ms('duration','封面生长',620),scalar('scale','封面放大',1.25,1,1.7)],
 counter:[ms('duration','计数',740),field('amplitude','弹性扰动幅度',25,0,100),scalar('damping','扰动衰减',6,1,12,.1),scalar('frequency','扰动频率',10,3,24,.1)],
 ripple:[ms('duration','点击点扩散',750),field('radius','终点半径',160,110,220,1,'%')],
 loader:[ms('period','脉冲周期',1300,300,2500),ms('stagger','点阵延迟',100,0,300)],
 skeleton:[ms('period','流光周期',1100,300,2400),ms('duration','内容揭示',350)],
 reader:[ms('duration','翻页',670),field('angle','翻页终角',155,90,175,1,'deg')],
 particles:[field('count','粒子数',75,12,150),scalar('speed','漂移速度',.009,.001,.03,.001),scalar('attraction','指针吸引',.14,0,.5)],
 retained:[ms('duration','保留页面切换',420),field('offset','对角位移',24,0,60,1,'px')],
 switch:[ms('duration','开关移动',240),scalar('scale','选中缩放',1,1,1.15)],
 expandsearch:[ms('duration','搜索宽度生长',420),field('width','展开宽度',88,50,95,1,'%')],
 reveal:[ms('duration','首层进入',360),ms('stagger','标题/细线/正文间隔',125,0,320)],
 glassdock:[ms('duration','镜片移动',500),field('blur','镜片模糊',15,0,30,1,'px')],
 shelf:[field('angle','每层旋转',15,0,35,1,'deg'),field('offset','层间下沉',7,0,20,1,'px'),scalar('scale','选中放大',1.17,1,1.35)],
 batch:[ms('duration','单项入场',320),ms('stagger','批次间隔',95,0,260)],
 trail:[ms('duration','尾迹收回',260),field('width','拉伸宽度',65,46,100,1,'px')],
 toast:[ms('holdMs','停留',1250,300,3000),ms('duration','浮起/消失',240)],
 hero:[ms('duration','生长到详情',470),ms('closeMs','逆向归位',410),field('radius','详情圆角',20,0,40,1,'px')],
 viewport:[field('band','渐显视口比例',.333,.15,.5,.001),field('lift','上浮距离',28,0,70,1,'px')],
 press:[scalar('scale','按压缩放',.965,.9,1,.005),ms('duration','复位',180)],
 guide:[ms('duration','白线生长',520),field('width','线宽',1.5,1,5,.1,'px')],
 count:[ms('duration','数字增长',500),field('target','目标数字',6438,100,10000,100)],
};
const incomplete={deck360:'保留原独立场景；四向前后卡索引与首末阻尼尚未实现',counter:'保留原独立场景；原版逐位数字滚轮 adapter 尚未实现',retained:'Web 场景保留两页身份；原生完整页面生命周期未验证',flight:'保留原独立场景；原生贝塞尔飞行轨迹和晚淡出尚未完成'};
function workType(r){return WORK_TYPES[r.id]||null;}
function workParams(type){return Object.fromEntries((WORK_SPECS[type]||[]).map(f=>[f.key,f.value]));}
function workStatus(r){const t=workType(r);return !t?'未实现 Web adapter':incomplete[t]?'部分实现 · '+incomplete[t]:'Web adapter · 未核验原生等价';}
function applySceneCSS(stage,type,p){
 const css=(sel,prop,value)=>stage.querySelectorAll(sel).forEach(n=>n.style[prop]=value);
 if(p.duration){css('*','transitionDuration',p.duration+'ms');}
 if(type==='gel'){
  css('.fx-thumb','transitionDuration',p.duration+'ms');css('.fx-thumb','animationDuration',p.duration+'ms');
  stage.style.setProperty('--gel-deform',p.deform);
  stage.querySelector('.fx-head').textContent='GLASSMATCH / PDV · '+p.duration+' MS';
 }
 if(type==='ledger')stage.querySelector('.fx-head').textContent='FLOWLEDGER · '+p.duration+' MS';
 if(type==='arc')css('.fx-arc-thumb','transitionDuration',p.duration+'ms');
 if(type==='flip')css('.fx-cardflip','perspective',p.perspective+'px');
 if(type==='mask')stage.style.setProperty('--mask-reveal',p.reveal+'%');
 if(type==='reader')stage.style.setProperty('--reader-angle',-p.angle+'deg');
 if(type==='cover')stage.style.setProperty('--cover-scale',p.scale);
 if(type==='ripple')stage.style.setProperty('--ripple-radius',p.radius+'%');
 if(type==='glassmenu'){css('.fx-glass-menu','backdropFilter','blur('+p.blur+'px)');stage.querySelectorAll('.fx-menu-item').forEach((n,i)=>n.style.transitionDelay=(i*p.stagger)+'ms');}
 if(type==='sheet')css('.fx-sheet-panel','backdropFilter','blur('+p.blur+'px)');
 if(type==='loader')stage.querySelectorAll('.fx-loader span').forEach((n,i)=>{n.style.animationDuration=p.period+'ms';n.style.animationDelay=i*p.stagger+'ms';});
 if(type==='skeleton')css('.fx-sk-lines span,.fx-sk-avatar','animationDuration',p.period+'ms');
 if(type==='glassdock')css('.lens','backdropFilter','blur('+p.blur+'px)');
}
let workCleanup=()=>{};
function mountWorkLab(host,r){
 const type=workType(r),fields=WORK_SPECS[type];
 host.replaceChildren();
 if(!fields){host.append(el('p','unimplemented','未实现 Web adapter。此组件保留真实源码 / 规范入口，尚无可调实验室。'));return;}
 let params=workParams(type),stage,dispose=()=>{};
 const wrap=el('div','lab-layout'),preview=el('div','lab-preview'),controls=el('div','lab-controls'),out=el('pre','params');
 const actions=el('div','detailactions'),selector=el('select');selector.setAttribute('aria-label','参数预设');
 const presets=type==='searchmorph'?{'PDV v0.4.7':workParams(type),'FMV 顺序旧参数':{sink:220,hold:30,grow:170,overlap:0,close:430},'慢速检查':{sink:500,hold:0,grow:420,overlap:420,close:840}}:{'原场景默认':workParams(type),'慢速观察':Object.fromEntries(fields.map(f=>[f.key,/(Ms|duration|period|stagger|sink|grow|close|overlap|hold)$/i.test(f.key)?Math.min(f.max,f.value*1.5):f.value]))};
 for(const name of Object.keys(presets)){const opt=el('option','',name);opt.value=name;selector.append(opt);}
 const inputMap=new Map();
 const exportValue=()=>({component:r.id,adapter:'workspace-work/'+(WORK_EXTRA[r.id]?'real-adapters.js':'scenes.js'),source:r.source,motion:r.motion||r.note||'',status:workStatus(r),preset:selector.value,parameters:params});
 const updateOutput=()=>out.textContent=JSON.stringify(exportValue(),null,2);
 const play=e=>{if(WORK_EXTRA[r.id])stage._play?.(e);else FMVScenes.trigger(stage,e);};
 function remount(){dispose();preview.replaceChildren();stage=el('div','scene-stage');stage.dataset.noDrawerSwipe='';stage._params=params;preview.append(stage);
  if(WORK_EXTRA[r.id])dispose=mountExtra(stage,type,params);
  else{stage.innerHTML=FMVScenes.html(r);FMVScenes.init(stage,r);applySceneCSS(stage,type,params);stage.onclick=e=>{if(!['deck','deck360','rubber','reorder','particles','swipe','searchmorph'].includes(type))play(e);};dispose=()=>{stage._searchMorph?.destroy();for(const k of ['_ledgerRAF','_slosh','_countRAF','_particle'])cancelAnimationFrame(stage[k]);stage.querySelectorAll('*').forEach(n=>n.getAnimations().forEach(a=>a.cancel()));};}
 }
 fields.forEach(f=>{const label=el('label','param-field'),head=el('span','param-head'),value=el('output','',String(params[f.key])+f.unit),input=el('input');input.type='range';input.min=f.min;input.max=f.max;input.step=f.step;input.value=params[f.key];input.setAttribute('aria-label',f.label);head.append(el('span','',f.label),value);label.append(head,input);controls.append(label);inputMap.set(f.key,{input,value,f});input.oninput=()=>{params[f.key]=Number(input.value);value.textContent=input.value+f.unit;updateOutput();remount();if(!['reorder','deck','deck360','rubber','particles','swipe','viewport','press','hero'].includes(type))play();};});
 function setParams(next){params={...next};for(const [k,{input,value,f}]of inputMap){input.value=params[k];value.textContent=params[k]+f.unit;}remount();updateOutput();}
 selector.onchange=()=>setParams(presets[selector.value]);
 actions.append(selector,act('播放 / 切换','refresh',()=>{if(['reorder','rubber','deck','deck360','swipe','viewport','press','hero','particles'].includes(type)){toast('请直接操作预览中的控件');return;}play();}),act('恢复默认','refresh',()=>{selector.selectedIndex=0;setParams(workParams(type));}),act('复制 JSON','copy',()=>copy(JSON.stringify(exportValue(),null,2)),true));
 controls.prepend(el('h3','','参数'));wrap.append(preview,controls);host.append(el('p','lab-evidence',workStatus(r)),actions,wrap,out);
 host.append(el('p','note','可复用实现：workspace-work/'+(WORK_EXTRA[r.id]?'real-adapters.js':'scenes.js')+' · 参数直接驱动此处执行的算法。'));
 remount();updateOutput();workCleanup=dispose;
}
