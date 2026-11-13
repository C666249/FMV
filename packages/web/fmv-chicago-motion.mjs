/**
 * FMV / Chicago V16 distilled motion adapters.
 * Browser-only DOM functions are called explicitly; pure geometry is Node-testable.
 * No data, map provider or charting library is bundled.
 */
export const FMV = Object.freeze({
  liquid: 'FMV-GAUGE-SLOSH-001',
  guide: 'FMV-WEB-GUIDE-GROW-001',
  once: 'FMV-WEB-REVEAL-ONCE-001',
  counter: 'FMV-WEB-COUNT-001'
});
export const clamp=(v,a,b)=>Math.max(a,Math.min(b,v));
export const easeOutCubic=t=>1-Math.pow(1-clamp(t,0,1),3);
export function snapMonth(v){return clamp(Math.round(Number(v)||1),1,12)}
export function surfacePath(position,velocity,time,direction=1){
  const surface=100-100*clamp(position,0,1.035);
  const envelope=clamp((100-surface)/27,0,1);
  const wave=Math.min(8.5,Math.abs(velocity)*2)*envelope*Math.exp(-time*.65);
  const tilt=clamp(velocity*1.85,-8,8)*(direction>=0?1:-1)*envelope;
  const left=surface+tilt*.55,right=surface-tilt*.55;
  const crest=wave*Math.sin(time*11.7+.38);
  const n=x=>Number(x).toFixed(2);
  return ['M','0',n(left),'C','21',n(left-crest*.88),'42',n(surface+wave*.68),
    '62',n(surface+crest*.65),'S','85',n(right-wave*.36),'100',n(right),
    'L','100','100','L','0','100','Z'].join(' ');
}
export function simulateLiquidStep(x,v,dt,opts={}){
  const spring=opts.spring??8.2,damping=opts.damping??.67;
  let remaining=clamp(dt,0,.04);
  while(remaining>1e-7){
    const h=Math.min(remaining,1/120);remaining-=h;
    const a=(1-x)*spring*spring-2*damping*spring*v;
    v+=a*h;x+=v*h;
  }
  return {x,v};
}
const svgNS='http://www.w3.org/2000/svg';
let instance=0;
export function createLiquidFill(container,{colors=['#63dcff','#56d6df','#6dd09b','#f0d75b']}={}){
  const doc=container.ownerDocument||document,id='fmv-liquid-'+(++instance);
  const make=tag=>doc.createElementNS(svgNS,tag);
  const svg=make('svg');svg.setAttribute('viewBox','0 0 100 100');
  svg.setAttribute('preserveAspectRatio','none');svg.setAttribute('aria-hidden','true');
  svg.classList.add('fmv-liquid-svg');
  const defs=make('defs'),grad=make('linearGradient');grad.id=id;
  grad.setAttribute('x1','0');grad.setAttribute('y1','0');
  grad.setAttribute('x2','0');grad.setAttribute('y2','1');
  colors.forEach((c,i)=>{const s=make('stop');s.setAttribute('offset',i/(colors.length-1)*100+'%');
    s.setAttribute('stop-color',c);grad.append(s);});
  defs.append(grad);svg.append(defs);
  const path=make('path');path.setAttribute('fill','url(#'+id+')');svg.append(path);
  container.append(svg);
  let raf=0,generation=0;
  const cancel=()=>{generation++;if(raf)cancelAnimationFrame(raf);raf=0};
  const draw=(x,v,t,d)=>path.setAttribute('d',surfacePath(x,v,t,d));
  function play(direction=1,{reducedMotion=false}={}){
    cancel();const gen=generation;
    if(reducedMotion){draw(1,0,1,direction);return}
    let x=0,v=0,last=0,elapsed=0,splashed=false;draw(0,0,0,direction);
    function frame(now){
      if(gen!==generation)return;
      if(!last)last=now;
      let dt=clamp((now-last)/1000,0,.04);last=now;elapsed+=dt;
      const next=simulateLiquidStep(x,v,dt);x=next.x;v=next.v;
      if(x>=1&&v>0&&!splashed){x=1;v=-v*.29;splashed=true}
      draw(x,v,elapsed,direction);
      if((elapsed>.65&&Math.abs(1-x)<.006&&Math.abs(v)<.11)||elapsed>1.05){
        draw(1,0,1,direction);raf=0;return;
      }
      raf=requestAnimationFrame(frame);
    }
    raf=requestAnimationFrame(frame);
  }
  return {play,cancel,dispose(){cancel();svg.remove()},element:svg};
}
export function growGuide(svg,{x=0,yTop=0,yBottom=100,duration=520,color='#ffffff'}={}){
  const line=svg.ownerDocument.createElementNS(svgNS,'path');
  const len=Math.abs(yBottom-yTop);
  line.setAttribute('d','M '+x+' '+yBottom+' L '+x+' '+yTop);
  line.setAttribute('fill','none');line.setAttribute('stroke',color);
  line.setAttribute('stroke-width','1.5');line.setAttribute('pointer-events','none');
  line.setAttribute('stroke-dasharray',len+' '+len);
  svg.append(line);
  let anim=null;
  function show(reducedMotion=false){
    if(anim)anim.cancel();
    line.style.strokeDashoffset=String(reducedMotion?0:len);
    if(reducedMotion)return;
    anim=line.animate([{strokeDashoffset:String(len)},{strokeDashoffset:'0'}],
      {duration,easing:'cubic-bezier(.22,1,.36,1)',fill:'forwards'});
    anim.onfinish=()=>{line.style.strokeDashoffset='0';anim.cancel();anim=null};
  }
  return {line,show,dispose(){if(anim)anim.cancel();line.remove()}};
}
export function onceVisible(node,cb,{threshold=.08}={}){
  let done=false,observer=null;
  const run=()=>{if(done)return;done=true;if(observer)observer.disconnect();cb()};
  if(typeof IntersectionObserver==='undefined'){requestAnimationFrame(run);return {disconnect(){done=true}}}
  observer=new IntersectionObserver(entries=>{if(entries.some(e=>e.isIntersecting))run()},{threshold});
  observer.observe(node);
  return {disconnect(){done=true;observer.disconnect()}};
}
export function countTo(node,target,{duration=500,decimals=0}={}){
  if(node.__fmvCancel)node.__fmvCancel();
  let raf=0,stop=false;
  const startValue=Number(String(node.textContent||'0').replace(/,/g,''))||0;
  const endValue=Number(target);
  if(!Number.isFinite(endValue))throw new TypeError('target must be finite');
  if(typeof requestAnimationFrame==='undefined'||duration<=0){
    node.textContent=endValue.toLocaleString('zh-CN',{minimumFractionDigits:decimals,maximumFractionDigits:decimals});
    return ()=>{};
  }
  let begin=0;
  const render=v=>node.textContent=v.toLocaleString('zh-CN',
    {minimumFractionDigits:decimals,maximumFractionDigits:decimals});
  function frame(now){
    if(stop)return;
    if(!begin)begin=now;
    const t=clamp((now-begin)/duration,0,1);
    render(startValue+(endValue-startValue)*easeOutCubic(t));
    if(t<1)raf=requestAnimationFrame(frame);else node.__fmvCancel=null;
  }
  const cancel=()=>{stop=true;if(raf)cancelAnimationFrame(raf)};
  node.__fmvCancel=cancel;raf=requestAnimationFrame(frame);
  return cancel;
}
