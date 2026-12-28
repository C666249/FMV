// Mechanism-first translation layer: explicit facts, stable identities, measured
// geometry and channel ownership. Independent of UI framework/business state.
import {validRect} from './shared-element.mjs';
import {cascadePlan} from './transfer-planner.mjs';

const nonempty=v=>typeof v==='string'&&v.trim().length>0;
const unique=(rows,key)=>{const map=new Map();for(const row of rows){const k=key(row);if(map.has(k))throw new RangeError('ambiguous identity: '+k);map.set(k,row)}return map};
const positive=v=>typeof v==='number'&&Number.isFinite(v)&&v>0;
const nonnegative=v=>typeof v==='number'&&Number.isFinite(v)&&v>=0;

// No guessed eligibility: unknown facts are blockers, not implicit true.
export function resolveMechanisms(registry,{goals=[],facts={}}={}){
 const wanted=new Set(goals);
 const matches=registry.mechanisms.filter(m=>m.goals.some(g=>wanted.has(g))).map(m=>{
  const missing=m.requires.filter(f=>facts[f]!==true);
  const conflicts=m.forbids.filter(f=>facts[f]===true);
  return {id:m.id,eligible:missing.length===0&&conflicts.length===0,missing,conflicts,
   invariants:[...m.invariants],variables:[...m.variables],reference:m.reference};
 });
 return {matches,unknownGoals:[...wanted].filter(g=>!registry.mechanisms.some(m=>m.goals.includes(g)))};
}

function identityKey(node){
 if(!nonempty(node?.entity)||!nonempty(node?.role))throw new TypeError('stable entity and semantic role required');
 return JSON.stringify([node.entity,node.role]);
}
// Source/destination nodes are host measurements in one coordinate space.
// Hidden or unmeasured peers are unmatched, not flown to (0,0).
export function deriveHeroTracks(source,destination,{coordinateSpace,fromSpace=coordinateSpace,toSpace=coordinateSpace}={}){
 if(!nonempty(coordinateSpace)||fromSpace!==coordinateSpace||toSpace!==coordinateSpace)throw new RangeError('common coordinate space required');
 const from=unique(source,identityKey),to=unique(destination,identityKey);
 const tracks=[],unmatched=[];
 for(const [key,a] of from){
  const b=to.get(key);let reason='';
  if(!b)reason='no-target';
  else if(a.visible!==true||b.visible!==true)reason='not-visible';
  else if(a.kind!==b.kind)reason='renderer-mismatch';
  else if(!['surface','media','text'].includes(a.kind))reason='unsupported-renderer';
  else if(!validRect(a.rect)||!validRect(b.rect))reason='invalid-measurement';
  else if(a.kind==='text'&&(!Number.isFinite(a.baseline)||!Number.isFinite(b.baseline)||!positive(a.fontSize)||!positive(b.fontSize)))reason='unmeasured-text';
  if(reason)unmatched.push({key,side:'source',reason});else tracks.push({id:key,kind:a.kind,from:a,to:b});
 }
 for(const key of to.keys())if(!from.has(key))unmatched.push({key,side:'target',reason:'no-source'});
 return {coordinateSpace,tracks,unmatched};
}

// Semantic order is explicit when provided; otherwise measured row/axis order.
// Grid row IDs must be derived by the host's actual layout (not guessed index).
export function deriveCascade(children,{open,topology='vertical',direction='ltr',profile='nexa',reduced=false,sharedClipBand=false}={}){
 if(typeof open!=='boolean')throw new TypeError('open required');
 if(!['ltr','rtl'].includes(direction))throw new RangeError('reading direction');
 const nodes=[...unique(children,n=>{if(!nonempty(n?.id))throw new TypeError('stable child ID required');return n.id}).values()];
 const allExplicit=nodes.every(n=>Number.isSafeInteger(n.order));
 if(!allExplicit&&nodes.some(n=>n.order!=null))throw new RangeError('incomplete semantic order');
 if(allExplicit&&new Set(nodes.map(n=>n.order)).size!==nodes.length)throw new RangeError('duplicate semantic order');
 if(nodes.some(n=>!validRect(n.rect)))throw new RangeError('actual child geometry required');
 if(!allExplicit&&topology==='grid'&&nodes.some(n=>!Number.isSafeInteger(n.row)))throw new RangeError('measured grid row required');
 if(!allExplicit&&topology==='tree')throw new RangeError('tree requires explicit semantic traversal');
 const x=(a,b)=>(direction==='rtl'?-1:1)*(a.rect.x-b.rect.x);
 nodes.sort((a,b)=>allExplicit?a.order-b.order:topology==='horizontal'?x(a,b):topology==='grid'?a.row-b.row||x(a,b):a.rect.y-b.rect.y||x(a,b));
 const plan=cascadePlan({count:nodes.length,open,topology,profile,reduced,sharedClipBand});
 return {...plan,order:nodes.map(n=>n.id),children:plan.children.map(t=>({...t,id:nodes[t.index].id}))};
}

// Build a schedule with explicit dependency edges. Exclusivity is checked for
// actual target/channel pairs, not for mechanism names. Overlap on same visual
// channel fails; independent tracks or ordered handoffs are allowed.
export function composeMechanisms(stages,{reduced=false}={}){
 const byId=unique(stages,s=>{if(!nonempty(s?.id))throw new TypeError('stage ID required');return s.id});
 const done=new Map(),visiting=new Set();
 function visit(id){
  if(done.has(id))return done.get(id);
  const stage=byId.get(id);if(!stage)throw new RangeError('missing dependency: '+id);
  if(visiting.has(id))throw new RangeError('cyclic stage dependency');
  if(!nonnegative(stage.durationMs)||!nonnegative(stage.delayMs??0))throw new RangeError('invalid time');
  if(!Array.isArray(stage.claims)||stage.claims.some(c=>!nonempty(c?.target)||!nonempty(c?.channel)))throw new TypeError('explicit channel claims required');
  unique(stage.claims,c=>JSON.stringify([c.target,c.channel]));
  const after=stage.after??[];if(!Array.isArray(after)||after.some(x=>!nonempty(x)))throw new TypeError('invalid dependency');
  visiting.add(id);
  const startMs=Math.max(0,...after.map(x=>visit(x).endMs))+(reduced?0:(stage.delayMs??0));
  const endMs=startMs+(reduced?0:stage.durationMs);
  const item={id,startMs,endMs,claims:stage.claims.map(c=>({...c}))};
  done.set(id,item);visiting.delete(id);return item;
 }
 const timeline=stages.map(s=>visit(s.id));
 for(let i=0;i<timeline.length;i++)for(let j=i+1;j<timeline.length;j++){
  const a=timeline[i],b=timeline[j];
  if(Math.max(a.startMs,b.startMs)>=Math.min(a.endMs,b.endMs))continue;
  for(const c of a.claims)if(b.claims.some(d=>c.target===d.target&&c.channel===d.channel))throw new RangeError('channel conflict: '+c.target+'/'+c.channel+' ('+a.id+', '+b.id+')');
 }
 return {stages:timeline,totalMs:Math.max(0,...timeline.map(s=>s.endMs))};
}
