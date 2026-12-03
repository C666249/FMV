/* FMV-WEB-CROSSFLIGHT-001 · 列表详情「一带一收」交叉共享元素转场（Web adapter）
 *
 * 零依赖 ES Module。浏览器专用；Android/Compose 需按同一 Motion DNA 独立实现。
 *
 * 它解决的是三类真实踩过的坑：
 *   1. 飞行体用 position:fixed 且坐标只算一次 → 一滚屏就停在旧位置。
 *      这里每帧重新测量起点与落点，插值的是「两个实时坐标」，
 *      滚动、相邻卡片折叠、容器重排引起的位移会自动成为轨迹的一部分（合速度）。
 *   2. 只有展开有共享元素、收起是瞬收 → 视觉断裂。
 *      flyShared 双向可用：收起时从详情位置飞回列表行。
 *   3. 展开 A 的同时点 B：旧卡收起会把 B 整体顶上去，落点算出来就是过期的。
 *      createCrossSwitcher 在同一帧启动两条轨道，并把「旧卡收起造成的位移」
 *      预先计入滚动补量，落点永远对齐。
 *
 * 依赖约定（都可以用 options 改）：
 *   每个可展开单元 = 容器元素，内含
 *     .row        列表行（点击目标，aria-expanded）
 *     .detail     高度抽屉（初始 height:0;overflow:hidden）
 *     .detail-in  抽屉内容（其直接子元素参与级联错峰）
 *   容器通过 data-expanded="0|1" 暴露状态；模块负责 open / closing / anim 三个类名。
 */

const REDUCE_QUERY = '(prefers-reduced-motion: reduce)';

/** 用户是否要求减少动效。每次调用都重新读，便于系统设置中途变化。 */
export function prefersReduced() {
  return typeof matchMedia === 'function' && matchMedia(REDUCE_QUERY).matches;
}

/* ---------- 曲线 ---------- */

/** 临界阻尼阶跃：速度持续下降直到静止，不越过目标。共享元素默认用它。 */
export const SPRING_C = 6.4;
const SPRING_N = 1 - (1 + SPRING_C) * Math.exp(-SPRING_C);
export const springOut = p => (1 - (1 + SPRING_C * p) * Math.exp(-SPRING_C * p)) / SPRING_N;

export const EASE = {
  unfold: 'cubic-bezier(.18,.82,.22,1)',
  fold: 'cubic-bezier(.38,0,.44,1)',
  cascadeIn: 'cubic-bezier(.18,.86,.25,1)',
  cascadeOut: 'cubic-bezier(.36,0,.70,.34)',
  scroll: 'easeOutCubic'
};

const clamp01 = v => (v < 0 ? 0 : v > 1 ? 1 : v);
const easeOutCubic = p => 1 - Math.pow(1 - p, 3);

/* ---------- 共享元素飞行 ---------- */

/**
 * 把一个「视觉上同一个对象」从 src 的真实位置送到 dst 的真实位置。
 * 每帧重测两端，因此期间发生的任何滚动/位移都不会让轨迹脱靶。
 *
 * @param {Element} src 起点元素（收起态那一份）
 * @param {Element} dst 终点元素（展开态那一份）；调用方应先把它 visibility:hidden
 * @param {Object} [opts]
 * @param {number} [opts.duration=620] 毫秒
 * @param {(p:number)=>number} [opts.easing=springOut] 归一化缓动
 * @param {string} [opts.zIndex='90']
 * @param {()=>void} [opts.onEnd]
 * @returns {{el:HTMLElement, cancel:()=>void}|null}
 */
export function flyShared(src, dst, opts) {
  const o = opts || {};
  const duration = o.duration != null ? o.duration : 620;
  const easing = o.easing || springOut;

  if (prefersReduced() || !src || !dst || duration <= 0) {
    if (o.onEnd) o.onEnd();
    return null;
  }

  const cs = getComputedStyle(dst);
  const ghost = document.createElement('div');
  ghost.textContent = dst.textContent;
  ghost.setAttribute('aria-hidden', 'true');
  ghost.style.cssText =
    'position:fixed;left:0;top:0;pointer-events:none;line-height:1;white-space:nowrap;' +
    'will-change:transform;font-variant-numeric:tabular-nums;transform-origin:50% 50%;' +
    'z-index:' + (o.zIndex || 90) + ';' +
    'font-weight:' + cs.fontWeight + ';color:' + cs.color + ';letter-spacing:' + cs.letterSpacing +
    ';font-size:' + cs.fontSize;
  document.body.appendChild(ghost);

  const gw = ghost.offsetWidth;
  const gh = ghost.offsetHeight;
  if (!gw || !gh) { ghost.remove(); if (o.onEnd) o.onEnd(); return null; }

  // 起点字号可能与终点不同：按行高比例给一个起始缩放，避免起步瞬间"跳字号"
  const first = src.getBoundingClientRect();
  const k0 = first.height ? Math.max(0.34, Math.min(1.5, first.height / gh)) : 1;

  let dead = false;
  const t0 = performance.now();

  function frame(t) {
    if (dead) return;
    const p = clamp01((t - t0) / duration);
    const e = easing(p);
    const s = src.getBoundingClientRect();
    const d = dst.getBoundingClientRect();
    const ax = s.left + s.width / 2, ay = s.top + s.height / 2;
    const bx = d.left + d.width / 2, by = d.top + d.height / 2;
    const cx = ax + (bx - ax) * e;
    const cy = ay + (by - ay) * e;
    const k = k0 + (1 - k0) * e;
    ghost.style.transform =
      'translate3d(' + (cx - gw * k / 2) + 'px,' + (cy - gh * k / 2) + 'px,0) scale(' + k + ')';
    if (p < 1) { requestAnimationFrame(frame); return; }
    if (o.onEnd) o.onEnd();
    ghost.remove();
  }
  requestAnimationFrame(frame);

  return {
    el: ghost,
    cancel() { dead = true; ghost.remove(); }
  };
}

/* ---------- 真实高度抽屉（FMV-DISCLOSURE-CASCADE-001 的承载层） ---------- */

/**
 * 让抽屉在真实像素高度之间过渡，结束后落成 auto / 0，避免二次测量漂移。
 * @returns {number} 实际时长（ms），便于排后续时间轴
 */
export function drawerTo(el, expand, opts) {
  const o = opts || {};
  const reduced = prefersReduced();
  const cur = Math.max(0, el.getBoundingClientRect().height);

  el.style.transition = 'none';
  el.style.height = cur + 'px';
  void el.offsetHeight;

  const rows = Math.min(o.rows != null ? o.rows : 4, 7);
  const duration = reduced ? 1 : (o.duration != null ? o.duration
    : (expand ? Math.min(560, 370 + 24 * rows) : Math.min(420, 270 + 18 * rows)));
  const ease = o.easing || (expand ? EASE.unfold : EASE.fold);
  const target = expand ? el.scrollHeight : 0;

  el.style.transition = 'height ' + duration + 'ms ' + ease;
  el.style.height = target + 'px';

  const token = (el._fmvTok = (el._fmvTok || 0) + 1);
  clearTimeout(el._fmvT);
  el._fmvT = setTimeout(() => {
    if (el._fmvTok !== token) return;
    el.style.transition = 'none';
    el.style.height = expand ? 'auto' : '0px';
  }, duration + 60);

  return duration;
}

/* ---------- 子项级联 ---------- */

/**
 * 逐项错峰淡入/淡出。展开正序、收起倒序（先放下的最后消失）。
 * @param {Element[]} rows
 * @param {boolean} expand
 * @param {Object} [opts] stagger 总预算、单项上限、stable 选择器、时长
 * @returns {Animation[]} 可直接 cancel()
 */
export function cascade(rows, expand, opts) {
  const o = opts || {};
  if (!rows || !rows.length) return [];
  if (prefersReduced()) {
    rows.forEach(r => { r.style.opacity = ''; r.style.transform = ''; });
    return [];
  }

  const maxStagger = expand ? (o.maxIn || 180) : (o.maxOut || 120);
  const cap = expand ? (o.capIn || 42) : (o.capOut || 32);
  const step = rows.length > 1 ? Math.min(cap, maxStagger / (rows.length - 1)) : 0;
  const ordered = expand ? rows.slice() : rows.slice().reverse();
  const stableSel = o.stable || '.stable';

  return ordered.map((row, i) => {
    const stable = row.matches && row.matches(stableSel);
    const delay = (expand ? 56 : 0) + i * step;
    const frames = expand
      ? (stable
        ? [{ opacity: 0 }, { opacity: 1 }]
        : [{ opacity: 0, transform: 'translate3d(0,-9px,0) scaleY(.82)' },
           { opacity: 0.72, offset: 0.62, transform: 'translate3d(0,-1.5px,0) scaleY(.98)' },
           { opacity: 1, transform: 'translate3d(0,0,0) scaleY(1)' }])
      : (stable
        ? [{ opacity: 1 }, { opacity: 0 }]
        : [{ opacity: 1, transform: 'translate3d(0,0,0) scaleY(1)' },
           { opacity: 0.22, transform: 'translate3d(0,-6px,0) scaleY(.90)' },
           { opacity: 0, transform: 'translate3d(0,-9px,0) scaleY(.84)' }]);
    return row.animate(frames, {
      duration: expand ? (stable ? 200 : 245) : (stable ? 140 : 175),
      delay,
      easing: expand ? EASE.cascadeIn : EASE.cascadeOut,
      fill: 'both'
    });
  });
}

/* ---------- 逐帧补滚动 ---------- */

/**
 * 把 dy 像素滚出来。每帧都按「当前」可滚高度夹取，
 * 不会被动画刚开始时还没长高的页面夹住（一次性 scrollBy 的经典 bug）。
 */
export function revealScrollBy(dy, opts) {
  const o = opts || {};
  if (!dy) return;
  if (prefersReduced()) { window.scrollBy(0, dy); return; }
  const duration = o.duration || 340;
  const y0 = window.scrollY;
  const t0 = performance.now();
  (function step(t) {
    const p = clamp01((t - t0) / duration);
    const want = y0 + dy * easeOutCubic(p);
    const maxY = document.documentElement.scrollHeight - window.innerHeight;
    const y = Math.min(want, Math.max(0, maxY));
    if (y > window.scrollY + 0.5) window.scrollTo(0, y);
    if (p < 1) requestAnimationFrame(step);
  })(t0);
}

/* ---------- 交叉编排 ---------- */

/**
 * 单开列表：点开一项时，已展开的那项带飞行收起，新项带飞行展开，两条轨道同帧启动。
 *
 * @param {Object} cfg
 * @param {()=>Element[]} cfg.items       所有可展开单元的当前快照
 * @param {(el:Element)=>Element} cfg.detail  返回高度抽屉
 * @param {(el:Element)=>Element[]} cfg.rows  返回级联子项
 * @param {(el:Element)=>Array<{src:Element,dst:Element}>} cfg.channels  共享元素通道
 * @param {string} [cfg.openClass='open']
 * @param {string} [cfg.closingClass='closing']
 * @param {string} [cfg.animClass='anim']
 * @param {number} [cfg.foldMs=430]
 * @param {number} [cfg.unfoldMs=620]
 * @param {number} [cfg.revealGap=78]  详情底部留白（决定补滚多少）
 * @param {(el:Element, open:boolean)=>void} [cfg.onState]  同步 aria / 自定义类名
 * @returns {{open:(el:Element)=>void, close:(el:Element)=>void, cancel:()=>void}}
 */
export function createCrossSwitcher(cfg) {
  const openClass = cfg.openClass || 'open';
  const closingClass = cfg.closingClass || 'closing';
  const animClass = cfg.animClass || 'anim';
  const FOLD = cfg.foldMs != null ? cfg.foldMs : 430;
  const UNFOLD = cfg.unfoldMs != null ? cfg.unfoldMs : 620;
  const gap = cfg.revealGap != null ? cfg.revealGap : 78;

  const state = new WeakMap();   // el -> {flyers:[], anims:[]}
  const st = el => {
    let s = state.get(el);
    if (!s) { s = { flyers: [], anims: [] }; state.set(el, s); }
    return s;
  };

  const isOpen = el => el.dataset.expanded === '1';
  const detailOf = el => cfg.detail(el);
  const rowsOf = el => cfg.rows(el);
  const channelsOf = el => (cfg.channels(el) || []).filter(p => p && p.src && p.dst);

  function hideDst(pairs) { pairs.forEach(p => { p.dst.style.visibility = 'hidden'; }); }
  function showDst(pairs) { pairs.forEach(p => { p.dst.style.visibility = ''; }); }

  function kill(el) {
    const s = st(el);
    s.flyers.forEach(f => { if (f && f.cancel) f.cancel(); });
    s.anims.forEach(a => { try { a.cancel(); } catch (e) {} });
    s.flyers = [];
    s.anims = [];
    showDst(channelsOf(el));
  }

  function setState(el, open) {
    el.classList.toggle(openClass, open);
    el.dataset.expanded = open ? '1' : '0';
    const row = el.querySelector('.row');
    if (row) row.setAttribute('aria-expanded', open ? 'true' : 'false');
    if (cfg.onState) cfg.onState(el, open);
  }

  /* 展开：抽屉、级联、飞行、补滚都在这里，opt.shiftUp = 旧卡在上方收起会把本卡顶上去的量 */
  function expand(el, opt) {
    const o = opt || {};
    const detail = detailOf(el);
    const rows = rowsOf(el);

    kill(el);
    el.classList.add(animClass);
    setState(el, true);

    const pairs = channelsOf(el);
    hideDst(pairs);

    const r = el.getBoundingClientRect();
    const curH = detail.getBoundingClientRect().height;
    const grow = Math.max(0, detail.scrollHeight - curH);
    const shift = o.shiftUp || 0;
    const bottom = r.top - shift + r.height + grow;
    const need = bottom - (window.innerHeight - gap);
    const limit = Math.max(0, r.top - shift - 56);
    const dy = Math.min(need, limit);
    if (need > 0 && dy > 4) revealScrollBy(dy);

    const dur = drawerTo(detail, true, { rows: rows.length, duration: o.duration });
    st(el).anims = cascade(rows, true);
    if (typeof cfg.onExpand === 'function') cfg.onExpand(el);

    if (!pairs.length) return;
    st(el).flyers = pairs
      .map(p => flyShared(p.src, p.dst, { duration: dur, onEnd: () => {
        p.dst.style.visibility = '';
      }}))
      .filter(Boolean);
    // 抓不到飞行体（零尺寸、Reduced Motion）时兜底，别把落点永久藏起来
    clearTimeout(el._fmvShow);
    el._fmvShow = setTimeout(() => showDst(pairs), dur + 160);
  }

  /* 收起：带飞行飞回列表行，中心类名立刻切回收起态 */
  function collapse(el, duration) {
    const detail = detailOf(el);
    const rows = rowsOf(el);
    const D = prefersReduced() ? 1 : (duration || FOLD);

    kill(el);
    el.classList.add(animClass, closingClass);
    setState(el, false);

    const pairs = channelsOf(el);
    hideDst(pairs);

    const dur = drawerTo(detail, false, { rows: rows.length, duration: D, easing: EASE.fold });
    st(el).anims = cascade(rows, false);

    const finish = () => {
      el.classList.remove(openClass, closingClass);
      showDst(pairs);
    };

    if (!pairs.length) { finish(); return dur; }

    let left = pairs.length;
    st(el).flyers = pairs
      .map(p => flyShared(p.dst, p.src, { duration: D + 30, onEnd: () => {
        if (--left > 0) return;
        finish();
      }}))
      .filter(Boolean);

    clearTimeout(el._fmvFinish);
    el._fmvFinish = setTimeout(finish, D + 200);
    return dur;
  }

  function open(target) {
    const items = cfg.items();
    const current = items.filter(isOpen)[0] || null;

    if (current === target) { collapse(target); return; }

    if (!current) { expand(target, {}); return; }

    // 旧卡在新卡上方时，它收起会让新卡上移 —— 落点预算必须先减掉这段
    const shiftUp = items.indexOf(current) < items.indexOf(target)
      ? detailOf(current).getBoundingClientRect().height : 0;

    expand(target, { shiftUp, duration: UNFOLD });
    collapse(current, FOLD);
  }

  function close(target) {
    if (isOpen(target)) collapse(target);
  }

  function cancel() {
    cfg.items().forEach(kill);
  }

  return { open, close, cancel };
}
