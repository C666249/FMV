// FMV-CONTINUOUS-MOTION-001: pure numerical primitives, no platform or business state.
const finite=(v,name)=>{if(!Number.isFinite(v))throw RangeError(name);return v};
export const unit=u=>Math.max(0,Math.min(1,finite(u,'progress')));
export const cubicOut=u=>1-(1-unit(u))**3;
export const smoothStep=u=>{u=unit(u);return u*u*(3-2*u)};
export const minimumJerk=u=>{u=unit(u);return u*u*u*(10+u*(-15+6*u))};
export const minimumJerkSpeed=u=>{u=unit(u);return 30*u*u*(1-u)*(1-u)};
const curves={cubicOut,smoothStep,minimumJerk};
export function sampleProgress(from,to,elapsed,duration,curve='smoothStep'){
 from=unit(from);to=unit(to);finite(elapsed,'elapsed');finite(duration,'duration');
 if(duration<0||!Object.hasOwn(curves,curve))throw RangeError('duration/curve');
 return duration===0?to:from+(to-from)*curves[curve](elapsed/duration);
}
// Length is measured by platform PathMeasure/getTotalLength, in path units.
export function strokeAt(length,progress){
 finite(length,'length');if(length<0)throw RangeError('length');
 const p=unit(progress);return {progress:p,visibleLength:length*p,remainingLength:length*(1-p),visible:length>0&&p>0};
}
export function retargetDuration(from,to,fullMs,{minMs=90,reduced=false}={}){
 const d=Math.abs(unit(to)-unit(from));finite(fullMs,'duration');finite(minMs,'minimum');
 if(fullMs<0||minMs<0)throw RangeError('negative duration');
 return reduced||!d||!fullMs?0:Math.min(fullMs,Math.max(Math.min(minMs,fullMs),fullMs*d));
}
export function orderedStagger(count,{reverse=false,stepCap=42,budget=180,lead=0,reduced=false}={}){
 if(!Number.isSafeInteger(count)||count<0)throw RangeError('count');
 for(const v of [stepCap,budget,lead])if(!Number.isFinite(v)||v<0)throw RangeError('timing');
 const step=count>1?Math.min(stepCap,budget/(count-1)):0;
 return Array.from({length:count},(_,i)=>({index:reverse?count-1-i:i,start:reduced?0:lead+i*step}));
}
