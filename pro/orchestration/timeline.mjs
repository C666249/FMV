// Pure schedule planner. No UI side effects, timers or platform assumptions.
// Every track owns exactly one visual property on a stable object at a time.
export function planTimeline(tracks,{reduced=false}={}){
 if(!Array.isArray(tracks))throw TypeError('tracks');
 const ids=new Map();
 const nonneg=(n)=>Number.isFinite(n)&&n>=0;
 for(const t of tracks){
  if(!t||typeof t.id!=='string'||!t.id||ids.has(t.id)||typeof t.owner!=='string'||!t.owner||!nonneg(t.duration)||!nonneg(t.delay??0)||!Array.isArray(t.after??[]))throw RangeError('invalid track');
  ids.set(t.id,t);
 }
 const done=new Map(),active=new Set();
 function visit(id){
  if(done.has(id))return done.get(id);
  if(active.has(id))throw Error('cyclic dependency '+id);
  const t=ids.get(id);if(!t)throw Error('unknown dependency '+id);
  active.add(id);
  const deps=(t.after??[]).map(visit);
  const start=reduced?0:Math.max(0,...deps.map(d=>d.end))+(t.delay??0);
  const end=start+(reduced?0:t.duration);
  const v={id,owner:t.owner,start,end,duration:end-start};
  active.delete(id);done.set(id,v);return v;
 }
 const result=tracks.map(t=>visit(t.id));
 if(!reduced)for(let i=0;i<result.length;i++)for(let j=i+1;j<result.length;j++){
  const a=result[i],b=result[j];
  if(a.owner===b.owner&&Math.max(a.start,b.start)<Math.min(a.end,b.end))throw Error('overlapping owner '+a.owner);
 }
 return {tracks:result,total:Math.max(0,...result.map(t=>t.end))};
}
// Token invalidates obsolete async completion after a new user action.
export function createGeneration(){
 let generation=0;
 return {next:()=>++generation,current:()=>generation,isCurrent:(token)=>token===generation};
}
