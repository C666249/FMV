// FMV particle removal v1.0 · deterministic, pure geometry; no DOM, I/O or deletion.
// Independently implemented from source-observed motion DNA. Times are wall-clock ms.
export const PAPER = Object.freeze({leadMs:95, durationMs:760, particles:112});
export const WIND = Object.freeze({leadMs:0, durationMs:720, columns:32, minRows:10, maxRows:48});
const clamp = (v,a=0,b=1) => Math.max(a,Math.min(b,v));
export function smooth01(x){ x=clamp(x); return x*x*(3-2*x); }
function validSize(w,h){ if(!(Number.isFinite(w)&&Number.isFinite(h)&&w>0&&h>0)) throw new RangeError('positive finite bounds required'); }
function elapsed(ms,lead,duration){ return clamp((Number.isFinite(ms)?ms-lead:0)/duration); }
function terminal(t){return 1-smooth01((t-.88)/.12);}
function random01(seed){
  let state=typeof seed==='number'?seed>>>0:2166136261;
  if(typeof seed!=='number')for(const c of String(seed)){state=Math.imul(state^c.charCodeAt(0),16777619)>>>0;}
  if(!state)state=1;
  return ()=>{state^=state<<13;state^=state>>>17;state^=state<<5;return (state>>>0)/4294967296;};
}
// Preserve the measured original palette/fragment cadence. Generated glyph
// confetti is intentional; it contains no sampled text pixels.
export function createPaper(w,h,count=PAPER.particles){
  validSize(w,h); if(!Number.isInteger(count)||count<1||count>256)throw new RangeError('paper count 1…256');
  return Array.from({length:count},(_,i)=>{
    const ux=((73*i+19)%113)/113,uy=((47*i+31)%127)/127;
    return {x:ux*w,y:uy*h,at:(ux+uy)/2,dx:12+(i*11%31),dy:9+(i*17%35),size:1.2+(i%5)*.58,angle:i*1.7,
      color:i%4===0?'#77747d':i%3===0?'#b9b3b7':'#d9d5d1'};
  });
}
export function paperFrame(particles,ms,durationMs=PAPER.durationMs){
  if(!(Number.isFinite(durationMs)&&durationMs>0))throw new RangeError('positive duration required');
  const t=elapsed(ms,PAPER.leadMs,durationMs),p=smooth01(t),edge=-9+118*p,shards=[];
  if(t>0&&t<1)for(const q of particles){
    const age=(p-q.at+.08)/.30;if(age<=0||age>=1)continue;
    const alpha=Math.sin(Math.PI*age)*.58*terminal(t);
    shards.push({x:q.x+q.dx*age,y:q.y+q.dy*age,w:q.size,h:q.size*.72,angle:q.angle+age*1.8,alpha,color:q.color});
  }
  return {t,p,done:t===1,edgePercent:edge,mask:`linear-gradient(135deg, transparent ${edge-7}%, #000 ${edge+5}%)`,
    translateX:p*7,translateY:p*5,sourceOpacity:t===1?0:1-.18*p,shards};
}
// Caller samples only a local, already-visible bitmap once. Colors are RGBA
// arrays or CSS strings, one per cell. No snapshot is persisted.
export function windGrid(w,h,{columns=WIND.columns,minRows=WIND.minRows,maxRows=WIND.maxRows}={}){
  validSize(w,h);
  if(!Number.isInteger(columns)||columns<1||columns>48||!Number.isInteger(minRows)||!Number.isInteger(maxRows)||minRows<1||maxRows<minRows||maxRows>48)throw new RangeError('bounded grid required');
  const rows=clamp(Math.round(columns*(h/w)),minRows,maxRows);
  return {columns,rows,cellW:w/columns,cellH:h/rows,width:w,height:h};
}
export function createWind(w,h,colors,seed=1,options={}){
  const grid=windGrid(w,h,options),{columns,rows,cellW,cellH}=grid;
  if(!colors||colors.length!==columns*rows)throw new RangeError('one color per sampled cell');
  const next=random01(seed);
  const cells=Array.from({length:columns*rows},(_,i)=>{
    const x=i%columns,y=Math.floor(i/columns),j0=next(),j1=next(),j2=next();
    // Never release the cell center while it is still on the intact side.
    const delay=Math.max(.68*(x+.35*j0)/columns,.72*(x+.5)/columns);
    const color=colors[i],cellOpacity=Array.isArray(color)?clamp(color[3]/255):1,paint=Array.isArray(color)?`rgb(${color.slice(0,3).join(',')})`:color;
    return {x:(x+.5)*cellW,y:(y+.5)*cellH,row:y,j0,j1,j2,delay,color,cellOpacity,paint};
  });
  return {...grid,cells};
}
export function windFrame(model,ms,durationMs=WIND.durationMs){
  if(!(Number.isFinite(durationMs)&&durationMs>0))throw new RangeError('positive duration required');
  const t=elapsed(ms,0,durationMs),sweep=Math.min(1,t/.72),shards=[];
  if(t>0&&t<1)for(const q of model.cells){
    const age=(t-q.delay)/(.32+.15*q.j1);if(age<=0||age>=1)continue;
    const travel=age*age;
    const x=q.x+model.width*(.12+.61*q.j1)*travel;
    const y=q.y-model.height*(.07+.22*q.j2)*travel+Math.sin(age*8+q.row*.34)*model.cellH*2*age;
    const cellOpacity=q.cellOpacity,color=q.paint;
    if(!cellOpacity)continue;
    shards.push({x,y,w:Math.max(1,model.cellW*(1-age*.87)),h:Math.max(1,model.cellH*(1-age*.87)),
      angle:(q.j0-.5)*150*Math.PI/180*age,alpha:(1-age*age)*cellOpacity*terminal(t),color});
  }
  return {t,done:t===1,sweep,edge:model.width*sweep,shards};
}
