/* MIT; Copyright (c) 2024 Charles Yin; iyinchao/liquid-glass-studio@36e8ef2e512886605c488ad760f1899b909b64ee. See LICENSE.txt. FMV adapter. */


// Unit-radius cubic: P0=(0,0), P1=(2b,0), P2=(3b,0), P3=(3b+c,d).
// Its curvature starts at zero and ends at one, matching the unit circle.
function transition(angle) {
  if (angle < 0.0001) return [0, 0, 0, 0];
  const sine = Math.sin(angle);
  const d = 2 * Math.sin(angle / 2) ** 2;
  const c = d / Math.tan(angle);
  const b = 3 * d * d / (2 * sine ** 3);
  return [b, c, d, 3 * b + c - sine];
}

function fitTransition(smoothing, available) {
  let low = 0;
  let high = Math.max(0, Math.min(1, smoothing)) * Math.PI / 4;
  if (transition(high)[3] <= available) return transition(high);
  for (let i = 0; i < 32; i++) {
    const mid = (low + high) / 2;
    if (transition(mid)[3] > available) high = mid;
    else low = mid;
  }
  return transition(low);
}

export function buildSmoothCorners(g) {
  const radius = Math.max(0, Math.min(g.radius, g.width / 2, g.height / 2));
  return {
    horizontal: fitTransition(g.smoothing, radius > 0 ? Math.max(0, g.width / 2 / radius - 1) : 0),
    vertical: fitTransition(g.smoothing, radius > 0 ? Math.max(0, g.height / 2 / radius - 1) : 0),
  };
}

export function transitionPoint(t, k) {
  return [k[0] * (6 * t - 3 * t * t) + k[1] * t ** 3, k[2] * t ** 3];
}

// Counter-clockwise from the right-hand midpoint to the top midpoint.
export function smoothQuarter(g) {
  const r = Math.max(0, Math.min(g.radius, g.width / 2, g.height / 2));
  const w = g.width / 2;
  const h = g.height / 2;
  if (r === 0) return [[w, 0], [w, h], [0, h]];
  const { horizontal: top, vertical: side } = buildSmoothCorners(g);
  const points = [[w, 0], [w, Math.max(0, h - r * (1 + side[3]))]];
  if (side[2] > 0) {
    for (let i = 1; i <= 64; i++) {
      const [x, y] = transitionPoint(i / 64, side);
      points.push([w - r * y, h - r * (1 + side[3]) + r * x]);
    }
  }
  const from = side[2] > 0 ? Math.atan2(side[2], side[1]) : 0;
  const to = Math.PI / 2 - (top[2] > 0 ? Math.atan2(top[2], top[1]) : 0);
  for (let i = 0; i <= 64; i++) {
    const angle = from + (to - from) * i / 64;
    points.push([w - r + r * Math.cos(angle), h - r + r * Math.sin(angle)]);
  }
  if (top[2] > 0) {
    for (let i = 63; i >= 0; i--) {
      const [x, y] = transitionPoint(i / 64, top);
      points.push([w - r * (1 + top[3]) + r * x, h - r * y]);
    }
  }
  points.push([0, h]);
  return points;
}


export const MAX_CONTOUR_POINTS = 128;



// Build one stable, local-space perimeter. Translation, lighting and fusion never resample it.
export function buildRectangleContour(g) {
  const halfWidth = g.width / 2;
  const samples = [{ x: halfWidth, y: 0, length: 0 }];
  const append = (x, y) => {
    const previous = samples[samples.length - 1];
    const distance = Math.hypot(x - previous.x, y - previous.y);
    if (distance > 0.000001) samples.push({ x, y, length: previous.length + distance });
  };
  for (const [x, y] of smoothQuarter(g)) append(x, y);
  const quarterLength = samples[samples.length - 1].length;

    const fit = (a, b) => {
    const start = samples[a];
    const end = samples[b];
    let error = 0;
    let split = a;
    for (let i = a + 1; i < b; i++) {
      const p = samples[i];
      const t = (p.length - start.length) / (end.length - start.length);
      const deviation = Math.hypot(p.x - start.x - (end.x - start.x) * t, p.y - start.y - (end.y - start.y) * t);
      if (deviation > error) { error = deviation; split = i; }
    }
    return { a, b, split, error };
  };
  const pieces = [fit(0, samples.length - 1)];
  while (pieces.length < MAX_CONTOUR_POINTS / 4) {
    let worst = -1;
    for (let i = 0; i < pieces.length; i++) {
      if (pieces[i].error > 0.1 && (worst < 0 || pieces[i].error > pieces[worst].error)) worst = i;
    }
    if (worst < 0) break;
    const p = pieces[worst];
    pieces.splice(worst, 1, fit(p.a, p.split), fit(p.split, p.b));
  }
  const quarter = pieces.map(p => samples[p.a]);
  quarter.push(samples[samples.length - 1]);
  const points = new Float32Array(MAX_CONTOUR_POINTS * 4);
  const segmentCount = quarter.length - 1;
  let count = 0;
  const write = (x, y, length) => {
    points[count * 4] = x;
    points[count * 4 + 1] = y;
    // Unwrapped perimeter fraction. The shader explicitly unwraps the closing segment.
    points[count * 4 + 2] = length / (4 * quarterLength);
    points[count * 4 + 3] = 1 / quarterLength;
    count++;
  };
  for (let i = 0; i < segmentCount; i++) {
    const p = quarter[i];
    write(p.x, p.y, p.length);
  }
  for (let i = segmentCount; i > 0; i--) {
    const p = quarter[i];
    write(-p.x, p.y, 2 * quarterLength - p.length);
  }
  for (let i = 0; i < segmentCount; i++) {
    const p = quarter[i];
    write(-p.x, -p.y, 2 * quarterLength + p.length);
  }
  for (let i = segmentCount; i > 0; i--) {
    const p = quarter[i];
    write(p.x, -p.y, 4 * quarterLength - p.length);
  }
  return { points, count };
}
