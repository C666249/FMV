// This demo has no network or media dependency. Preserve one node per identity.
const ids = ['shell','cover','title','artist','play','pill'];
const nodes = Object.fromEntries(ids.map(id => [id, document.getElementById(id)]));
const stage = document.getElementById('stage');
const toggle = document.getElementById('toggle');
const media = matchMedia('(prefers-reduced-motion: reduce)');
let progress=0, target=0, frame=0, slow=false, playing=false, width=0;
const lerp=(a,b,p)=>a+(b-a)*p;
function anchors(w){
  const disc=Math.min(166,w*.49), buttonX=w-60, miniLeft=22, lineRight=buttonX-9;
  return [
    [[12,348,w-24,68,20],[9,11,w-18,408,23]],
    [[miniLeft,360,44,44,10],[(w-disc)/2,75,disc,disc,disc/2]],
    [[75,363,Math.max(20,lineRight-75),21,0],[26,255,w-52,31,0]],
    [[75,385,Math.max(20,lineRight-75),19,0],[26,286,w-52,23,0]],
    [[buttonX,364,36,36,18],[(w-60)/2,331,60,60,30]],
    [[w-119,315,106,25,13],[(w-106)/2,29,106,25,13]],
  ];
}
function render(p){
  progress=p;
  const rects=anchors(width);
  for (const [i,id] of ids.entries()){
    const el=nodes[id], [a,b]=rects[i], [x,y,w,h,r]=a.map((v,k)=>lerp(v,b[k],p));
    Object.assign(el.style,{transform:`translate3d(${x}px,${y}px,0)`,width:w+'px',height:h+'px',
      borderRadius:r+'px',lineHeight:h+'px'});
  }
  for(const [id,a,b] of [['title',14,24],['artist',11,14]]){
    const node=nodes[id];
    node.style.fontSize=lerp(a,b,p)+'px';
    const f = (id==='title'?'700':'400') + ' ' + node.style.fontSize + ' system-ui';
    if(!render.measure)render.measure=document.createElement('canvas').getContext('2d');
    render.measure.font=f;
    // Align the same glyphs from left to center, not a sudden text-align swap.
    const ink=Math.min(parseFloat(node.style.width),render.measure.measureText(node.textContent).width);
    node.style.textIndent=(Math.max(0,parseFloat(node.style.width)-ink)*p*.5)+'px';
  }
  nodes.play.style.backgroundColor=`rgba(${Math.round(lerp(92,160,p))},${Math.round(lerp(119,211,p))},${Math.round(lerp(157,243,p))},${lerp(.56,1,p)})`;
  nodes.play.style.color=`rgb(${Math.round(lerp(255,17,p))},${Math.round(lerp(255,36,p))},${Math.round(lerp(255,56,p))})`;
  stage.dataset.progress=p.toFixed(5);
}
function move(next) {
  target=next;
  toggle.textContent=target?'收起到 Mini':'展开详情';
  toggle.setAttribute('aria-pressed',Boolean(target));
  cancelAnimationFrame(frame);
  if(media.matches){render(target);return;}
  const from=progress,start=performance.now(),duration=(slow?1250:570)*Math.max(.25,Math.abs(target-from));
  function step(now){
    const t=Math.min(1,(now-start)/duration);
    render(lerp(from,target,1-(1-t)**3));
    if(t<1)frame=requestAnimationFrame(step);
  }
  frame=requestAnimationFrame(step);
}
toggle.addEventListener('click',()=>move(1-target));
media.addEventListener('change',()=>{if(media.matches){cancelAnimationFrame(frame);render(target);}});
document.getElementById('status').addEventListener('click',e=>{
  nodes.pill.hidden=!nodes.pill.hidden;
  e.currentTarget.setAttribute('aria-pressed',!nodes.pill.hidden);
});
document.getElementById('slow').addEventListener('click',e=>{
  slow=!slow;e.currentTarget.setAttribute('aria-pressed',slow);
});
nodes.play.addEventListener('click',()=>{
  playing=!playing;
  nodes.play.setAttribute('aria-label',playing?'暂停':'播放');
  document.getElementById('glyph').setAttribute('d',playing?'M6 5 H10 V19 H6 Z M14 5 H18 V19 H14 Z':'M7 4.5 L20 12 L7 19.5 Z');
});
function resize(){width=stage.clientWidth;render(progress);}
new ResizeObserver(resize).observe(stage);resize();
