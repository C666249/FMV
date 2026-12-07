// FMV-INK-GROWTH-001: renderer-independent motion primitives, extracted/adapted from chapter V12.
export const defaults=Object.freeze({inkIn:235,revealIn:245,lag:155,fadeIn:180,revealOut:145,fadeOut:115,inkOut:175,withdrawLag:105,staggerIn:44,staggerOut:30,maxIn:160,maxOut:110,layoutMin:330,enterTotal:430,exitTotal:290,startWidth:3.5,endWidth:1.55,bend:.46});
export const clamp=v=>Math.max(0,Math.min(1,v)),lerp=(a,b,t)=>a+(b-a)*t;
export const smooth=t=>{t=clamp(t);return t*t*(3-2*t)},out=t=>1-Math.pow(1-clamp(t),3);
const pt=(a,b,t)=>[lerp(a[0],b[0],t),lerp(a[1],b[1],t)];
export function prefix(points,t){t=clamp(t);const [a,b,c,d]=points,q0=pt(a,b,t),q1=pt(b,c,t),q2=pt(c,d,t),r0=pt(q0,q1,t),r1=pt(q1,q2,t);return [a,q0,r0,pt(r0,r1,t)]}
export function horizontalCurve(a,b,bend=defaults.bend){return [a,[lerp(a[0],b[0],bend),a[1]],[lerp(a[0],b[0],1-bend),b[1]],b]}
export function ribbon(points,progress=1,sw=defaults.startWidth,ew=defaults.endWidth){if(progress<=.001)return '';const p=prefix(points,progress),w=[sw,lerp(sw,ew,progress/3),lerp(sw,ew,progress*2/3),lerp(sw,ew,progress)];const q=p.map((v,i)=>{const a=p[Math.max(0,i-1)],b=p[Math.min(3,i+1)],dx=b[0]-a[0],dy=b[1]-a[1],len=Math.hypot(dx,dy)||1;return [v[0]-dy/len*w[i]/2,v[1]+dx/len*w[i]/2]});const r=p.map((v,i)=>[2*v[0]-q[i][0],2*v[1]-q[i][1]]);const xy=v=>v.join(' ');return 'M'+xy(q[0])+' C'+xy(q[1])+' '+xy(q[2])+' '+xy(q[3])+' L'+xy(r[3])+' C'+xy(r[2])+' '+xy(r[1])+' '+xy(r[0])+' Z'}
// Presentation state, not business state. Call again from currently displayed values when reversing.
export function sample(from={},enter=true,elapsed=0,options={}){const p={...defaults,...options},t=elapsed-(options.delay||0);const av=from.reveal??(enter?0:1),ai=from.ink??(enter?0:1),ao=from.opacity??(enter?0:1);if(enter){const lag=options.note?35:Math.min(p.lag,p.lag*(1-ai));return {ink:lerp(ai,1,out(t/p.inkIn)),reveal:lerp(av,1,out((t-lag)/p.revealIn)),opacity:lerp(ao,1,smooth((t-lag)/p.fadeIn))}}return {ink:ai*(1-smooth((t-p.withdrawLag)/p.inkOut)),reveal:av*(1-smooth(t/p.revealOut)),opacity:ao*(1-smooth(t/p.fadeOut))}}
export function stagger(n,enter=true,options={}){const p={...defaults,...options},step=n>1?Math.min(enter?p.staggerIn:p.staggerOut,(enter?p.maxIn:p.maxOut)/(n-1)):0;return Array.from({length:n},(_,i)=>(enter?i:n-1-i)*step)}
export function interpolateRect(a,b,t){return Object.fromEntries(['x','y','w','h'].map(k=>[k,lerp(a[k],b[k],out(t))]))}
export function duration(n,enter=true,options={}){const p={...defaults,...options};const delays=stagger(n,enter,p);return Math.max(p.layoutMin,(enter?Math.max(p.enterTotal,p.inkIn,p.lag+p.revealIn,p.lag+p.fadeIn):Math.max(p.exitTotal,p.revealOut,p.fadeOut,p.withdrawLag+p.inkOut))+Math.max(0,...delays))}

// Geometry-only bilateral tree layout. Inputs are measured rectangles, never content.
// Node shape: {id,w,h,side?,note?:{id,w,h},children:[]}; visible(id) decides the expanded state.
// Note is below its owner, has no edge and consumes layout space. Output uses centered coordinates.
export function layoutForest(root,{visible=()=>true,gapX=70,gapY=24,noteGap=8}={}){
 const positions=new Map(),blocks=new Map(),children=n=>visible(n.id)?(n.children||[]):[];
 function measure(n){if(blocks.has(n.id))return blocks.get(n.id);const note=visible(n.id)?n.note:null;
 if(note&&note.w>n.w)throw Error('Measure footnote to owner width before layout: '+n.id);
 const w=n.w,h=n.h+(note?noteGap+note.h:0),cs=children(n).map(measure);
 const sum=a=>a.reduce((v,c)=>v+c.span,0)+Math.max(0,a.length-1)*gapY;
 const span=n===root?Math.max(h,sum(cs.filter((_,i)=>children(n)[i].side===-1)),sum(cs.filter((_,i)=>children(n)[i].side!==-1))):Math.max(h,sum(cs));
 const b={w,h,span,note};blocks.set(n.id,b);return b}
 function place(n,x,y,parent=null,side=0){const b=measure(n),cy=y-b.h/2+n.h/2;positions.set(n.id,{id:n.id,parent,side,x,y:cy,w:n.w,h:n.h});if(b.note)positions.set(b.note.id,{id:b.note.id,parent:n.id,side,x,y:cy+n.h/2+noteGap+b.note.h/2,w:b.note.w,h:b.note.h,note:true});
 const list=children(n),groups=n===root?[-1,1].map(k=>[k,list.filter(c=>(c.side===-1?-1:1)===k)]):[[side,list]];
 for(const [k,arr] of groups){let top=y-(arr.reduce((sum,c)=>sum+measure(c).span,0)+Math.max(0,arr.length-1)*gapY)/2;
 for(const c of arr){const m=measure(c);place(c,x+k*(n.w/2+gapX+c.w/2),top+m.span/2,n.id,k);top+=m.span+gapY}}
 }measure(root);place(root,0,0);return positions
}
// Layout tween by stable identity; callers choose whether disappearing nodes remain in the overlay.
// This is a presentation interpolator, not a collision-free animation solver.
export function reflowRects(before,after,t){const m=new Map();for(const [id,b] of after){const a=before.get(id)||b;m.set(id,{...b,...interpolateRect(a,b,t)})}return m}
