// Search is a composition: optional entrance, independent history and host routing.
// Original PDV and Lexi profiles remain unchanged in their own adapters.
import {clamp,easeOut} from './shared-element.mjs';
export const SEARCH_MODES=Object.freeze({
 sink:Object.freeze({sink:220,hold:30,grow:170,close:430}),
 grow:Object.freeze({sink:0,hold:0,grow:250,close:260}),
 inline:Object.freeze({sink:0,hold:0,grow:0,close:0})
});
export function searchGeometry(mode,p,{width,icon=42,row=54,drop=42,timing=SEARCH_MODES[mode]}={}){
 if(!timing||!Number.isFinite(width)||width<=0)throw RangeError('search geometry');
 p=clamp(p);const w=Math.min(icon,width),total=timing.sink+timing.hold+timing.grow;
 if(mode==='inline')return {x:0,y:0,width,height:0,fieldOpacity:1,input:1,close:1};
 const t=p*total,s=timing.sink?easeOut(t/timing.sink):1,g=timing.grow?easeOut((t-timing.sink-timing.hold)/timing.grow):1;
 const field=w+(width-w)*g;
 return {x:width-field,y:mode==='sink'?drop*s:0,width:field,height:mode==='sink'?row*s:0,fieldOpacity:g,input:easeOut((g-.28)/.64),close:easeOut((g-.57)/.43)};
}
export function recentHistory(values,query,limit=5){
 if(!Number.isInteger(limit)||limit<0)throw RangeError('history limit');
 const seen=new Set;return [query,...values].filter(v=>typeof v==='string'&&v.trim()).map(v=>v.trim()).filter(v=>{const k=v.toLocaleLowerCase();if(seen.has(k))return false;seen.add(k);return true}).slice(0,limit);
}
export function historyPlan(count,open,{profile='lexi',sharedClipBand=false,reduced=false}={}){
 if(!Number.isInteger(count)||count<0)throw RangeError('history count');
 if(!['lexi','compact'].includes(profile))throw RangeError('history profile');
 const lead=open?80:0,ms=open?290:190,step=count>1?Math.min(open?73:37,(open?300:148)/(count-1)):0;
 const last=count?lead+(count-1)*step+ms:0;
 // Preserve the exit ordering even for a single row or a shared vertical clip.
 // Conservative default: no parent clipping until child exits finish.
 const hold=!open&&count?last:0;
 const parent=open?(profile==='lexi'?525+Math.min(140,count*18):Math.max(350,last)):hold+220;
 return {holdMs:reduced?0:hold,parentMs:reduced||!count?0:Math.max(parent,last),children:Array.from({length:count},(_,i)=>({index:open?i:count-1-i,start:reduced?0:lead+i*step,duration:reduced?0:ms})),sharedClipBand};
}
