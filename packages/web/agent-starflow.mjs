// FMV-AGENT-STARFLOW-001 · exact particle parameters extracted from Study Hub 4c4c0ccd6f4549bfa26a17f65d9df4cfa786e192
export function createEnergyFlow(doc=globalThis.document){
 const el=(tag,cls)=>{const e=doc.createElement(tag);e.className=cls;return e};
 const flow=el('span','fmv-energy-flow');flow.setAttribute('aria-hidden','true');flow.dataset.active='false';
 const particles=[[25,1.3,1.62,-.18,.58],[67,2.1,2.18,-1.41,.78],[42,1.4,1.36,-.83,.65],[75,1.6,2.45,-1.02,.48],[33,2.3,1.85,-1.2,.86],[54,1.2,1.48,-.56,.55]];
 for(const [y,size,duration,delay,opacity] of particles){
  const lane=el('span','fmv-energy-lane'),spark=el('i','fmv-energy-spark');
  lane.style.setProperty('--spark-y',y+'%');lane.style.setProperty('--spark-size',size+'px');
  lane.style.setProperty('--spark-duration',duration+'s');lane.style.setProperty('--spark-delay',delay+'s');lane.style.setProperty('--spark-alpha',String(opacity));
  lane.append(spark);flow.append(lane)
 }
 return flow
}
export function setEnergyFlowActive(flow,active){flow.dataset.active=String(Boolean(active));}
