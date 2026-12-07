// FMV-TRANSFER-WORKFLOW-001: pure planning helpers; not a UI generator.
const finite=(v,n)=>{if(!Number.isFinite(v)||v<0)throw RangeError(n);return v};
export function findRecipes(recipes,{intents=[],topology,mechanisms=[]}={}){
 const wanted=new Set(intents),m=new Set(mechanisms);
 return recipes.map(r=>{const i=r.intents.filter(x=>wanted.has(x)),k=r.mechanisms.filter(x=>m.has(x)),t=!topology||r.topologies.includes(topology);return {id:r.id,score:3*i.length+2*k.length+(t?1:0),intentMatches:i,mechanismMatches:k,topologyMatch:t,reference:r.reference,needsAdapter:!t}}).filter(x=>x.intentMatches.length+x.mechanismMatches.length>0).sort((a,b)=>b.score-a.score||a.id.localeCompare(b.id));
}
export function cascadePlan({count,open,topology='vertical',sharedClipBand=false,holdUntilExit=false,profile='nexa',reduced=false}){
 if(!Number.isInteger(count)||count<0)throw RangeError('count');
 if(!['vertical','horizontal','grid','tree'].includes(topology))throw RangeError('topology');
 if(!['nexa','spacious'].includes(profile))throw RangeError('profile');
 const held=!open&&(holdUntilExit||sharedClipBand||topology==='horizontal'||topology==='grid'),s=profile==='spacious';
 const cap=open?(s?64:42):(s?78:32),budget=open?180:(s?156:120),step=count>1?Math.min(cap,budget/(count-1)):0;
 const itemMs=open?(s?300:245):(s?185:175),lead=open?(s?56:58):0;
 const original=open?Math.min(535,350+Math.min(count,7)*24):Math.min(420,270+Math.min(count,7)*18);
 const release=count?lead+(count-1)*step+itemMs:0,hold=held&&count?release:0,parentMs=held?hold+240:Math.max(original,release);
 return {children:Array.from({length:count},(_,i)=>({index:open?i:count-1-i,start:reduced?0:lead+i*step,duration:reduced?0:itemMs})),holdMs:reduced?0:hold,parentMs:reduced?0:parentMs,totalMs:reduced?0:Math.max(parentMs,release),step:reduced?0:step,clipStrategy:held?'hold-then-collapse':'parallel-check-visibility',requiresGeometryCheck:!held&&!open,sourceProfile:profile};
}
export function extentAt(from,to,elapsed,{holdMs=0,parentMs=0}={}){
 finite(from,'from');finite(to,'to');finite(elapsed,'elapsed');finite(holdMs,'holdMs');finite(parentMs,'parentMs');
 if(!parentMs)return to;if(elapsed<=holdMs)return from;
 const p=Math.min(1,(elapsed-holdMs)/Math.max(1,parentMs-holdMs));return from+(to-from)*(1-(1-p)**3);
}
export function weightedSlots(total,weights,gap=0){
 finite(total,'total');finite(gap,'gap');if(!weights.length)return [];
 for(const w of weights)finite(w,'weight');const sum=weights.reduce((a,b)=>a+b,0),available=total-gap*(weights.length-1);
 if(sum<=0||available<0)throw RangeError('invalid slot geometry');
 let x=0;return weights.map(w=>{const width=available*w/sum;const slot={x,width,center:x+width/2};x+=width+gap;return slot});
}
