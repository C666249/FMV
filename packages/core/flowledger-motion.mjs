/** FMV 3.1 / FlowLedger 2.1.14 pure motion geometry — business agnostic. */
export const LEDGER_MOTION = Object.freeze({
  tabMs: 420, tabMaxStretchDp: 28, tabTravelStretch: .24, tabRecoil: .045,
  swipeKnee: .17, swipeCap: .34, swipeInitialRatio: .81, swipeResistance: .72,
  editFraction: .16, deleteFraction: .37, editMinDp: 52, deleteMinDp: 116,
  flightMs: 640, flightTurnDegrees: -12, flightScaleLoss: .20,
  reflowMs: 360
});
export const clamp=(x,min,max)=>Math.min(max,Math.max(min,x));
export function swipeDetents(width, dpScale=1){
  if (!(width>0) || !(dpScale>0)) throw new RangeError('invalid width/dpScale');
  return {edit:Math.max(52*dpScale,width*.16),delete:Math.max(116*dpScale,width*.37)};
}
/** travel is finger distance, not physical card offset. Matches LedgerSwipeRow.kt */
export function rubberOffset(travel,width){
  if (!(width>0)) throw new RangeError('width must be positive');
  const t=Math.max(0,travel),knee=width*.17,cap=width*.34,base=knee*.81;
  return clamp(t<=knee?t*.81:base+(cap-base)*(1-Math.exp(-(t-knee)*.72/Math.max(1,cap-base))),0,cap);
}
export function swipeStage(travel,width,dpScale=1){
  const {edit,delete:del}=swipeDetents(width,dpScale);
  return travel>=del?2:travel>=edit?1:0;
}
/** Same center travel / bulge / recoil as native ElasticSegmentBar.kt. */
export function elasticTabAt(progress,fromCenter,endCenter,fromWidth,toWidth,maxStretchPx=28){
  const p=clamp(progress,0,1),travel=endCenter-fromCenter;
  const ease=1-Math.pow(1-p,3);
  const recoil=Math.sin(2*Math.PI*p)*(1-p)*travel*.045;
  const center=fromCenter+travel*ease+recoil;
  const stretch=Math.min(maxStretchPx,Math.abs(travel)*.24);
  const width=fromWidth+(toWidth-fromWidth)*ease+Math.max(0,Math.sin(Math.PI*p))*stretch;
  return {left:center-width/2,width,scaleY:1-.045*Math.sin(Math.PI*p)};
}
export function cubicPoint(p0,p1,p2,p3,t){
  const u=1-clamp(t,0,1),p=1-u;
  return u*u*u*p0+3*u*u*p*p1+3*u*p*p*p2+p*p*p*p3;
}
/** Path controls, in px, from native LedgerDeleteFlight.kt. */
export function deletionPath({startX,startY,width,height,dpScale=1}){
  if(!(width>0&&height>0)) throw new RangeError('invalid card geometry');
  const carry=Math.min(16*dpScale,width*.045);
  return {
    x:[startX,startX-carry*2.2,startX+width*.24,startX+Math.max(width*.88,300*dpScale)],
    y:[startY,startY-6*dpScale,startY-height*1.95,startY-Math.max(275*dpScale,height*3.5)]
  };
}
/** PathMeasure advances by fraction of arc length, not cubic t. LUT approximates it. */
export function pathPositionAtDistance(path,progress,steps=90){
  const vertices=[];let total=0;
  for(let i=0;i<=steps;i++){
    const t=i/steps, x=cubicPoint(...path.x,t),y=cubicPoint(...path.y,t);
    if(vertices.length) total+=Math.hypot(x-vertices.at(-1).x,y-vertices.at(-1).y);
    vertices.push({x,y,t,d:total});
  }
  const target=clamp(progress,0,1)*total;
  for(let i=1;i<vertices.length;i++) if(vertices[i].d>=target){
    const a=vertices[i-1],b=vertices[i];const f=(target-a.d)/Math.max(1e-8,b.d-a.d);
    return {x:a.x+(b.x-a.x)*f,y:a.y+(b.y-a.y)*f};
  }
  return {x:vertices.at(-1).x,y:vertices.at(-1).y};
}
export function flightAt(path,progress){
  const p=clamp(progress,0,1),fade=clamp((p-.48)/.50,0,1);
  const point=pathPositionAtDistance(path,p);
  return {...point,rotation:-12*p,scale:1-.20*p,opacity:1-fade*fade*(3-2*fade)};
}
/** old and new positions keyed by transaction/item ID; don't use list indices. */
export function reflowDeltas(oldRects,newRects){
  const result=new Map();
  for(const [id,nowY] of newRects) if(oldRects.has(id)) {
    const delta=oldRects.get(id)-nowY;
    if(Math.abs(delta)>=1)result.set(id,delta);
  }
  return result;
}
