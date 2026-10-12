import {neighborYield} from '../core/yield.mjs';

/**
 * Zero-dependency DOM demo/adapter for FMV-DRAG-REORDER-001 + FMV-DRAG-YIELD-001.
 * No persistence is performed. Host must persist onCommit(from,to) using stable item IDs.
 * Works on pointer-capable browsers. Keyboard ArrowUp/ArrowDown works on drag handles.
 */
export function enableReorder(list, {
  itemSelector='[data-reorder-item]', handleSelector='[data-reorder-handle]',
  onCommit=()=>{}, holdMs=240, onAnnounce=()=>{}
}={}) {
  let press=null, drag=null, timer=0;
  const motionOK=!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
  const items=()=>[...list.querySelectorAll(itemSelector)];
  const handleOf=e=>e.target instanceof Element ? e.target.closest(handleSelector):null;
  const cleanTimer=()=>{clearTimeout(timer);timer=0;};
  const cleanPress=()=>{cleanTimer();press=null;};
  const bound=(v,min,max)=>Math.max(min,Math.min(max,v));
  const centerOf=el=>{let r=el.getBoundingClientRect();return r.top+r.height/2;};
  const resetRows=()=>items().forEach(el=>{el.style.transform='';el.style.transition='';el.style.opacity='';el.style.zIndex='';el.style.position='';});
  function start(){
    if(!press||drag)return;
    const rows=items(),from=rows.indexOf(press.item);if(from<0||rows.length<2)return;
    const rect=press.item.getBoundingClientRect();
    const ghost=press.item.cloneNode(true);
    ghost.classList.add('fmv-drag-proxy');
    ghost.removeAttribute('data-reorder-item');
    Object.assign(ghost.style,{
      position:'fixed',left:`${rect.left}px`,top:`${rect.top}px`,width:`${rect.width}px`,height:`${rect.height}px`,
      pointerEvents:'none',zIndex:'100000',margin:'0',transition:'transform 120ms ease, box-shadow 120ms ease',
      transform:motionOK?'scale(1.025)':'none'
    });
    document.body.appendChild(ghost);
    const centers=rows.map(centerOf),heights=rows.map(el=>el.getBoundingClientRect().height);
    drag={rows,from,target:from,centers,heights,source:press.item,ghost,rect,
      offset:bound(press.startY-rect.top,0,rect.height),sourceCenter:centers[from]};
    drag.source.style.opacity='.16';
    drag.source.style.position='relative';
    drag.source.style.zIndex='0';
    list.classList.add('fmv-is-dragging');
    onAnnounce('已拾起项目，移动手指或箭头以更改排序');
    update(press.startY);
  }
  function update(clientY){
    if(!drag)return;
    const d=drag;
    d.ghost.style.top=`${clientY-d.offset}px`;
    const dragCenter=clientY-d.offset+d.rect.height/2;
    let next=d.target,loops=d.rows.length+1;
    let move=true;
    while(move && loops--){
      move=false;
      if(next<d.rows.length-1){
        const q=next,original=q<d.from?q:q+1;
        if(dragCenter>d.centers[original]+8){next++;move=true;continue;}
      }
      if(next>0){
        const q=next-1,original=q<d.from?q:q+1;
        if(dragCenter<d.centers[original]-8){next--;move=true;}
      }
    }
    d.target=next;
    d.rows.forEach((row,index)=>{
      if(index===d.from)return;
      const value=neighborYield({from:d.from,target:d.target,position:index,
        dragCenter,sourceCenter:d.sourceCenter,rowCenter:d.centers[index],
        rowHeight:d.heights[index],dividerHeight:8,dp:1});
      row.style.transition=motionOK?'transform 168ms cubic-bezier(.16,1,.3,1)':'none';
      row.style.transform=`translate3d(0,${value.shift.toFixed(2)}px,0) scale(${value.scale.toFixed(5)})`;
    });
  }
  function finish(commit){
    cleanPress();if(!drag)return;
    const d=drag;drag=null;
    list.classList.remove('fmv-is-dragging');
    const target=commit?d.target:d.from;
    const final=d.rows.filter(row=>row!==d.source);
    final.splice(target,0,d.source);
    resetRows();
    d.ghost.remove();
    if(commit&&target!==d.from){
      // Semantic DOM order changes exactly once on release, not on every pointer MOVE.
      final.forEach(row=>list.appendChild(row));
      onCommit(d.from,target);
      onAnnounce(`已将第 ${d.from+1} 项移至第 ${target+1} 项`);
    }else onAnnounce(commit?'位置未改变':'已取消拖拽');
  }
  function onPointerDown(event){
    if(event.button!==0||drag)return;
    const handle=handleOf(event),item=handle?.closest(itemSelector);
    if(!handle||!item||!list.contains(item))return;
    cleanPress();press={item,handle,startX:event.clientX,startY:event.clientY,pointer:event.pointerId};
    try{list.setPointerCapture(event.pointerId);}catch(_){}
    timer=setTimeout(start,holdMs);
  }
  function onPointerMove(event){
    if(drag){event.preventDefault();update(event.clientY);return;}
    if(press && Math.hypot(event.clientX-press.startX,event.clientY-press.startY)>8)cleanPress();
  }
  function onPointerUp(){finish(true);}
  function onPointerCancel(){finish(false);}
  function onKeyDown(event){
    const handle=handleOf(event),item=handle?.closest(itemSelector);
    if(!handle||!item||!(event.key==='ArrowUp'||event.key==='ArrowDown'))return;
    const rows=items(),from=rows.indexOf(item);
    const to=bound(from+(event.key==='ArrowDown'?1:-1),0,rows.length-1);
    if(to===from)return;
    event.preventDefault();
    const sequence=rows.filter(row=>row!==item);sequence.splice(to,0,item);
    sequence.forEach(row=>list.appendChild(row));handle.focus();
    onCommit(from,to);onAnnounce(`已将第 ${from+1} 项移至第 ${to+1} 项`);
  }
  function onContextMenu(event){if(handleOf(event))event.preventDefault();}
  list.addEventListener('pointerdown',onPointerDown);
  list.addEventListener('pointermove',onPointerMove);
  list.addEventListener('pointerup',onPointerUp);
  list.addEventListener('pointercancel',onPointerCancel);
  list.addEventListener('keydown',onKeyDown);
  list.addEventListener('contextmenu',onContextMenu);
  return ()=>{finish(false);cleanPress();for(const [type,fn] of [
    ['pointerdown',onPointerDown],['pointermove',onPointerMove],['pointerup',onPointerUp],
    ['pointercancel',onPointerCancel],['keydown',onKeyDown],['contextmenu',onContextMenu]
  ])list.removeEventListener(type,fn);};
}
