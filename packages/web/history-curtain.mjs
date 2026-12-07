// Independently mounted, real-height history curtain; host decides placement and focus.
// Height is the only parent layout channel; each item owns its own alpha/transform.
import {historyPlan} from '../core/search-transfer.mjs';
export function mountHistoryCurtain(shell,{inner=shell.firstElementChild,items=()=>[...inner.children],reduced=()=>matchMedia('(prefers-reduced-motion: reduce)').matches,onState=()=>{}}={}){
 let run=null,goal=false,dead=false;
 shell.style.height='0px';shell.style.overflow='hidden';shell.inert=true;shell.setAttribute('aria-hidden','true');
 function set(open){
  if(dead)return Promise.resolve('destroyed');
  open=!!open;const rows=items(),height=shell.getBoundingClientRect().height;
  const from=rows.map(el=>{const cs=getComputedStyle(el);return {opacity:Number(cs.opacity),transform:cs.transform}});
  const previous=run;run=null;previous?.animations.forEach(a=>a.cancel());
  goal=open;shell.style.height=height+'px';shell.inert=!open;shell.setAttribute('aria-hidden',String(!open));onState(open);
  const target=open?inner.getBoundingClientRect().height:0;
  const plan=historyPlan(rows.length,open,{reduced:reduced()||!shell.animate});
  if(!plan.parentMs||!target&&open){shell.style.height=open&&rows.length&&target?'auto':'0px';return Promise.resolve('landed')}
  const ease=open?'cubic-bezier(.18,.82,.22,1)':'cubic-bezier(.28,.62,.30,1)';
  const frames=open?[{height:height+'px'},{height:target+'px'}]:[{height:height+'px',offset:0},{height:height+'px',offset:plan.holdMs/plan.parentMs,easing:ease},{height:'0px',offset:1}];
  const animations=[shell.animate(frames,{duration:plan.parentMs,easing:open?ease:'linear',fill:'forwards'})];
  for(const t of plan.children){const el=rows[t.index];const begin=open&&height<1?{opacity:0,transform:'translateY(-10px)'}:from[t.index];
   animations.push(el.animate([begin,{opacity:open?1:0,transform:open?'translateY(0)':'translateY(-8px)'}],{duration:t.duration,delay:t.start,easing:open?'cubic-bezier(.18,.83,.22,1)':'cubic-bezier(.36,0,.70,.34)',fill:'both'}));
  }
  const current={animations};run=current;
  return Promise.allSettled(animations.map(a=>a.finished)).then(()=>{
   if(run!==current)return 'superseded';shell.style.height=open?'auto':'0px';animations.forEach(a=>a.cancel());run=null;return 'landed';
  });
 }
 return {set,toggle:()=>set(!goal),get open(){return goal},destroy(){dead=true;const old=run;run=null;old?.animations.forEach(a=>a.cancel());shell.style.height='';shell.style.overflow='';shell.inert=false;shell.removeAttribute('aria-hidden')}};
}
