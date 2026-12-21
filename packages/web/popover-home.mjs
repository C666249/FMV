// FMV-POPOVER-HOME-001: pure geometry in one common coordinate space.
export function triggerBox(rect, size = 6) {
  if (!rect || ![rect.left, rect.top, rect.width, rect.height, size].every(Number.isFinite)
      || rect.width <= 0 || rect.height <= 0 || size <= 0) return null;
  const d = Math.min(rect.width, rect.height, size);
  return {left: rect.left + (rect.width - d) / 2, top: rect.top + (rect.height - d) / 2, width:d, height:d};
}
export function popoverFrames(from, to) {
  const valid = r => r && [r.left,r.top,r.width,r.height].every(Number.isFinite) && r.width > 0 && r.height > 0;
  if (!valid(from) || !valid(to)) return null;
  const left = Math.floor(Math.min(from.left,to.left)), top = Math.floor(Math.min(from.top,to.top));
  const right = Math.ceil(Math.max(from.left+from.width,to.left+to.width));
  const bottom = Math.ceil(Math.max(from.top+from.height,to.top+to.height));
  const radius = r => Math.min(22,r.width/2,r.height/2)+'px';
  const positions = [from,to];
  return {frame:{left,top,width:right-left,height:bottom-top},
    surface:positions.map(r=>({left:(r.left-left)+'px',top:(r.top-top)+'px',
      width:r.width+'px',height:r.height+'px',borderRadius:radius(r)})),
    mask:positions.map(r=>({clipPath:'inset('+[r.top-top,right-r.left-r.width,bottom-r.top-r.height,r.left-left]
      .map(x=>Math.max(0,x)+'px').join(' ')+' round '+radius(r)+')'}))};
}
