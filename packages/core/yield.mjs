/** Re-derived from Lunaxy V133's continuous reorder field. Framework independent; CSS px/dp must be consistent. */
export const smoothstep01 = value => {
  const t = Math.max(0, Math.min(1, value));
  return t * t * (3 - 2 * t);
};

/**
 * @returns {{progress:number,shift:number,scale:number}} Presentation-only displacement.
 * Keep hit-testing against untouched layout geometry, never the returned translation.
 */
export function neighborYield({from, target, position, dragCenter, sourceCenter, rowCenter, rowHeight, dividerHeight=0, dp=1}) {
  if (![from,target,position,dragCenter,sourceCenter,rowCenter,rowHeight,dividerHeight,dp].every(Number.isFinite))
    throw new TypeError('Finite neighbor geometry is required');
  if (from < 0 || target < 0 || position < 0 || rowHeight <= 0 || dp <= 0)
    throw new RangeError('Invalid neighbor geometry');
  if (position === from) return {progress:0,shift:0,scale:1};
  const direction = target === from ? Math.sign(dragCenter-sourceCenter) : Math.sign(target-from);
  const activation = Math.max(28*dp, rowHeight*.88);
  const range = activation * 1.56;
  const stride = rowHeight + Math.max(0,dividerHeight);
  let progress=0, shift=0;
  if (direction>0 && position>from && position<=target+1) {
    progress=smoothstep01((dragCenter-(rowCenter-activation))/range);
    shift=-stride*progress;
  } else if (direction<0 && position<from && position>=target-1) {
    progress=smoothstep01(((rowCenter+activation)-dragCenter)/range);
    shift=stride*progress;
  }
  return {progress,shift,scale:Math.abs(shift)<.5?1:1-.0026*progress};
}
