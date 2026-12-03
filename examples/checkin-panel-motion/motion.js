/* ============ 动效：共享元素飞行 / 抽屉 / 级联 / 展开收起 ============
   本文件的 fly() 与 openTarget()/closeWithFlight() 是 FMV-WEB-SHARED-FLIGHT-001
   与 FMV-WEB-CROSSFLIGHT-001 的真实投产实现。 */
function animateNum(el, to, key) {
  const k = key || el.id || 'x';
  const from = nums.has(k) ? nums.get(k) : to;
  nums.set(k, to);
  const token = (el._tok = (el._tok || 0) + 1);
  if (!isFinite(to)) { el.textContent = '--'; return; }
  if (REDUCED || Math.abs(to - from) < 0.005) { el.textContent = fmt(to); return; }
  const dur = 520, t0 = performance.now(), ease = p => 1 - Math.pow(1 - p, 3);
  (function step(now) {
    if (el._tok !== token) return;
    const p = Math.min(1, (now - t0) / dur);
    el.textContent = fmt(from + (to - from) * ease(p));
    if (p < 1) requestAnimationFrame(step);
  })(performance.now());
}


/* ============ FMV-DISCLOSURE-CASCADE-001 ============ */
function drawerTo(el, expand, rowCount, opt) {
  opt = opt || {};
  const cur = Math.max(0, el.getBoundingClientRect().height);
  el.style.transition = 'none';
  el.style.height = cur + 'px';
  void el.offsetHeight;

  const target = expand ? el.scrollHeight : 0;
  const rows = Math.min(rowCount, 7);
  const dur = opt.dur != null ? opt.dur : (REDUCED ? 1 : (expand ? Math.min(560, 370 + 24 * rows) : Math.min(420, 270 + 18 * rows)));
  const ease = opt.ease || (expand ? 'cubic-bezier(.18,.82,.22,1)' : 'cubic-bezier(.28,.62,.30,1)');

  el.style.transition = 'height ' + dur + 'ms ' + ease;
  el.style.height = target + 'px';

  const token = (el._tok = (el._tok || 0) + 1);
  clearTimeout(el._t);
  el._t = setTimeout(() => {
    if (el._tok !== token) return;
    el.style.transition = 'none';
    el.style.height = expand ? 'auto' : '0px';
  }, dur + 60);
  return dur;
}


function cascade(rows, expand) {
  const count = rows.length;
  if (!count) return [];
  if (REDUCED) { rows.forEach(r => { r.style.opacity = ''; r.style.transform = ''; }); return []; }

  const maxStagger = expand ? 180 : 120;
  const cap = expand ? 42 : 32;
  const step = count > 1 ? Math.min(cap, maxStagger / (count - 1)) : 0;
  const ordered = expand ? rows.slice() : rows.slice().reverse();

  return ordered.map((row, i) => {
    const stable = row.classList.contains('d-hero') || row.classList.contains('tiles');
    const delay = (expand ? 56 : 0) + i * step;
    const frames = expand
      ? (stable ? [{ opacity: 0 }, { opacity: 1 }]
        : [{ opacity: 0, transform: 'translate3d(0,-9px,0) scaleY(.82)' },
           { opacity: .72, offset: .62, transform: 'translate3d(0,-1.5px,0) scaleY(.98)' },
           { opacity: 1, transform: 'translate3d(0,0,0) scaleY(1)' }])
      : (stable ? [{ opacity: 1 }, { opacity: 0 }]
        : [{ opacity: 1, transform: 'translate3d(0,0,0) scaleY(1)' },
           { opacity: .22, transform: 'translate3d(0,-6px,0) scaleY(.90)' },
           { opacity: 0, transform: 'translate3d(0,-9px,0) scaleY(.84)' }]);
    return row.animate(frames, {
      duration: expand ? (stable ? 200 : 245) : (stable ? 140 : 175),
      delay: delay,
      easing: expand ? 'cubic-bezier(.18,.86,.25,1)' : 'cubic-bezier(.36,0,.70,.34)',
      fill: 'both'
    });
  });
}


/* ============ 共享元素飞行（FMV-HERO-CONTINUITY-001 修订） ============
   关键：起点与落点每帧都重新测量，插值的是「两个实时坐标」。
   页面滚动时两端一起移动，飞行体因此自带滚动合速度，绝不会飞到旧位置；
   卡片折叠/展开引起别的行位移时同理，轨迹只会跟着弯，落点永远正确。 */
const SPRING_C = 6.4;

const SPRING_N = 1 - (1 + SPRING_C) * Math.exp(-SPRING_C);

const springOut = p => (1 - (1 + SPRING_C * p) * Math.exp(-SPRING_C * p)) / SPRING_N;


function fly(src, dst, dur, onEnd) {
  if (REDUCED) { onEnd && onEnd(); return null; }
  if (!src || !dst) { onEnd && onEnd(); return null; }
  const csD = getComputedStyle(dst);
  const el = document.createElement('div');
  el.textContent = dst.textContent;
  el.style.cssText = 'position:fixed;left:0;top:0;pointer-events:none;z-index:90;line-height:1;' +
    'white-space:nowrap;will-change:transform;font-variant-numeric:tabular-nums;transform-origin:50% 50%;' +
    'font-weight:' + csD.fontWeight + ';color:' + csD.color + ';letter-spacing:' + csD.letterSpacing +
    ';font-size:' + csD.fontSize;
  document.body.appendChild(el);

  const w1 = el.offsetWidth, h1 = el.offsetHeight;
  if (!w1 || !h1) { el.remove(); onEnd && onEnd(); return null; }
  const s0 = src.getBoundingClientRect();
  const k0 = s0.height ? Math.max(.34, Math.min(1.5, s0.height / h1)) : 1;

  const t0 = performance.now();
  function frame(now) {
    if (el._dead) { el.remove(); return; }
    const p = Math.min(1, (now - t0) / dur);
    const e = springOut(p);
    const s = src.getBoundingClientRect();
    const d = dst.getBoundingClientRect();
    const ax = s.left + s.width / 2, ay = s.top + s.height / 2;
    const bx = d.left + d.width / 2, by = d.top + d.height / 2;
    const cx = ax + (bx - ax) * e, cy = ay + (by - ay) * e;
    const k = k0 + (1 - k0) * e;
    el.style.transform = 'translate3d(' + (cx - w1 * k / 2) + 'px,' + (cy - h1 * k / 2) + 'px,0) scale(' + k + ')';
    if (p < 1) { requestAnimationFrame(frame); return; }
    if (onEnd) onEnd();
    el.remove();
  }
  requestAnimationFrame(frame);
  return el;
}


function killFlyers(acct) {
  (acct._flyers || []).forEach(el => { el._dead = true; try { el.remove(); } catch (e) {} });
  acct._flyers = [];
  acct.querySelectorAll('.d-bal,.t-streak,.t-inc').forEach(e => e.style.visibility = '');
}


function pairsOf(acct) {
  const row = acct.querySelector('.row'), inner = acct.querySelector('.detail-in');
  const pick = (a, b) => { const s = row.querySelector(a), d = inner.querySelector(b); return s && d ? { src: s, dst: d } : null; };
  return [pick('.bal', '.d-bal'), pick('.s-streak', '.t-streak'), pick('.s-today', '.t-inc')].filter(Boolean);
}


/* ============ 展开 / 收起 ============
   切换时「旧的带共享元素飞回 + 新的带共享元素飞出」同帧启动，
   不收瞬收；两边的高度、飞行体、页面滚动都在同一时间轴上推进。
   不乱飞的保障仍是每帧重测两端 rect（见 fly），互不干扰。 */
const FOLD_MS = 430, UNFOLD_MS = 620;


function closeWithFlight(acct, dur) {
  const d = acct.querySelector('.detail');
  const row = acct.querySelector('.row');
  const rows = [...acct.querySelectorAll('.detail-in > *')];
  const D = REDUCED ? 1 : (dur || FOLD_MS);

  killFlyers(acct);
  (acct._anims || []).forEach(a => { try { a.cancel(); } catch (e) {} });
  acct._anims = [];

  // 先摘掉「已展开」标记，下一次点击立刻能识别出新的目标
  acct.dataset.expanded = '0';
  acct.classList.add('anim', 'closing');
  if (row) row.setAttribute('aria-expanded', 'false');
  if (openUid === acct.dataset.uid) openUid = null;

  const pairs = pairsOf(acct);
  pairs.forEach(p => { p.dst.style.visibility = 'hidden'; });

  const height = drawerTo(d, false, rows.length, { dur: D, ease: 'cubic-bezier(.38,0,.44,1)' });
  acct._anims = cascade(rows, false);

  const finish = () => {
    acct.classList.remove('open', 'closing');
    pairs.forEach(p => { p.dst.style.visibility = ''; });
  };

  if (!pairs.length) { finish(); return height; }

  let left = pairs.length;
  const done = () => { if (--left > 0) return; finish(); };
  acct._flyers = pairs.map(p => fly(p.dst, p.src, D + 30, done)).filter(Boolean);
  // 抓不到飞行体（零尺寸等）时兜底
  acct._t = setTimeout(finish, D + 200);
  return height;
}


function hardClose(acct) {
  const d = acct.querySelector('.detail');
  d.style.transition = 'none';
  d.style.height = '0px';
  acct.dataset.expanded = '0';
  acct.classList.remove('open', 'closing');
  if (openUid === acct.dataset.uid) openUid = null;
}

/* 抽屉长高的同时把需要的那点距离滚出来：
   每帧按当前可滚高度补，不会被起始时的 scrollHeight 卡住 */

function revealScroll(dy) {
  const t0 = performance.now(), dur = 340, y0 = window.scrollY;
  (function step(now) {
    const p = Math.min(1, (now - t0) / dur);
    const want = y0 + dy * (1 - Math.pow(1 - p, 3));
    const maxY = document.documentElement.scrollHeight - window.innerHeight;
    const y = Math.min(want, Math.max(0, maxY));
    if (y > window.scrollY + 0.5) window.scrollTo(0, y);
    if (p < 1) requestAnimationFrame(step);
  })(performance.now());
}


function openTarget(acct) {
  ++seq;   // 令牌：任何过期回调都不再改动画状态
  const prev = document.querySelector('.acct[data-expanded="1"]');
  if (prev === acct) return;

  if (!prev) { setExpanded(acct, true, {}); return; }

  // 旧卡在上方时，它收起会让新卡整体上移；预算最终的落点要把这段位移算进去
  const all = [...document.querySelectorAll('.acct')];
  const prevH = prev.querySelector('.detail').getBoundingClientRect().height;
  const shiftUp = all.indexOf(prev) < all.indexOf(acct) ? prevH : 0;

  setExpanded(acct, true, { shiftUp, dur: UNFOLD_MS });
  closeWithFlight(prev, FOLD_MS);   // 与展开同帧开始
}


function setExpanded(acct, expand, opt) {
  opt = opt || {};
  const row = acct.querySelector('.row');
  const detail = acct.querySelector('.detail');
  const rows = [...acct.querySelectorAll('.detail-in > *')];

  killFlyers(acct);
  (acct._anims || []).forEach(a => { try { a.cancel(); } catch (e) {} });
  acct._anims = [];
  acct.classList.add('anim');
  acct.dataset.expanded = expand ? '1' : '0';

  if (expand) {
    acct.classList.add('open');
    row.setAttribute('aria-expanded', 'true');
    openUid = acct.dataset.uid;
  } else {
    row.setAttribute('aria-expanded', 'false');
    if (openUid === acct.dataset.uid) openUid = null;
  }

  const pairs = pairsOf(acct);
  pairs.forEach(p => { p.dst.style.visibility = 'hidden'; });

  // 展开后如果详情有一截在屏幕外，平滑补一点滚动，让整张卡进入视野；
  // 切换时上方旧卡在同时收起，会把这张卡整体往上抬 shiftUp，预算落点要减掉。
  // 飞行体每帧重测两端，滚动/位移都自带合速度，不会飞丢。
  if (expand) {
    const r = acct.getBoundingClientRect();
    const curH = detail.getBoundingClientRect().height;
    const grow = Math.max(0, detail.scrollHeight - curH);
    const shift = opt.shiftUp || 0;
    const bottom = r.top - shift + r.height + grow;
    const need = bottom - (window.innerHeight - 78);
    if (need > 0) {
      const limit = Math.max(0, r.top - shift - 56);
      const dy = Math.min(need, limit);
      if (dy > 4) revealScroll(dy);
    }
  }

  const dur = drawerTo(detail, expand, rows.length, opt.dur ? { dur: opt.dur } : null);
  acct._anims = cascade(rows, expand);
  paintAcctChart(acct, expand);
  busyUntil = Math.max(busyUntil, performance.now() + dur + 180);

  if (expand) {
    let left = pairs.length;
    if (!left) return;
    acct._flyers = pairs.map(p => fly(p.src, p.dst, dur, () => {
      p.dst.style.visibility = '';
      if (--left > 0) return;
    })).filter(Boolean);
    clearTimeout(acct._t);
    acct._t = setTimeout(() => { pairs.forEach(p => { p.dst.style.visibility = ''; }); }, dur + 160);
  } else {
    // 同一张卡直接收起：与切换时的收起走同一套逻辑
    let left = pairs.length;
    const done = () => {
      if (--left > 0) return;
      acct.classList.remove('open');
      pairs.forEach(p => { p.dst.style.visibility = ''; });
    };
    acct._flyers = pairs.map(p => fly(p.dst, p.src, dur, done)).filter(Boolean);
    if (!pairs.length) acct.classList.remove('open');
    clearTimeout(acct._t);
    acct._t = setTimeout(() => {
      acct.classList.remove('open');
      pairs.forEach(p => { p.dst.style.visibility = ''; });
    }, dur + 140);
  }
}


function openInstant(acct) {
  acct.classList.add('open');
  acct.dataset.expanded = '1';
  acct.querySelector('.row').setAttribute('aria-expanded', 'true');
  const d = acct.querySelector('.detail');
  d.style.transition = 'none';
  d.style.height = 'auto';
  paintAcctChart(acct, false);
}


function liquid(els, hold) {
  els.forEach(e => e.classList.add('lq'));
  els.forEach(e => { if (e._lt) clearTimeout(e._lt); });
  const t = setTimeout(() => els.forEach(e => e.classList.remove('lq')), hold);
  els.forEach(e => { e._lt = t; });
}

/* 把剩余高度补给趋势图和账号行：上下留白只保留必要的呼吸，卡片尽量撑满 */

function fitChart() {
  if (document.querySelector('.acct.open')) return;
  const docEl = document.documentElement;
  const wrap = document.querySelector('.wrap');
  if (!wrap) return;
  const acts = wrap.querySelector('.actions');
  const saved = acts ? acts.style.marginTop : '';
  if (acts) acts.style.marginTop = '0px';

  const measure = () => {
    const wcs = getComputedStyle(wrap);
    let total = (parseFloat(wcs.paddingTop) || 0) + (parseFloat(wcs.paddingBottom) || 0);
    [...wrap.children].forEach(k => {
      const s = getComputedStyle(k);
      total += k.getBoundingClientRect().height + (parseFloat(s.marginTop) || 0) + (parseFloat(s.marginBottom) || 0);
    });
    return total;
  };

  docEl.style.setProperty('--chart-h', '64px');
  docEl.style.setProperty('--row-pad', '25px');
  const rows = Math.max(1, wrap.querySelectorAll('.acct').length);
  let chartH = 64, rowPad = 25;

  // 迭代补满：先撑大趋势图，大不动了再加账号行内边距
  for (let k = 0; k < 4; k++) {
    const free = window.innerHeight - measure();
    if (free <= 1) break;
    if (chartH < 150) {
      chartH = Math.min(150, chartH + Math.round(free * 0.9));
      docEl.style.setProperty('--chart-h', chartH + 'px');
    } else if (rowPad < 34) {
      rowPad = Math.min(34, rowPad + Math.min(9, Math.max(1, Math.floor(free / (rows * 2)))));
      docEl.style.setProperty('--row-pad', rowPad + 'px');
    } else break;
  }

  const over = measure() - window.innerHeight;
  if (over > 1) docEl.style.setProperty('--chart-h', Math.max(64, chartH - over) + 'px');
  if (acts) acts.style.marginTop = saved;
}
