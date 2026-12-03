/* ============ 图表：7 天收支、液柱、单账号序列 ============ */
/* ============ 液柱 ============ */
function gcellsHtml(n) {
  let h = '';
  for (let i = 0; i < n; i++) h += '<div class="gcell" data-i="' + i + '"><i class="bi"></i><i class="be"></i></div>';
  return h;
}

function scaleOf(vals) {
  vals.sort((a, b) => a - b);
  let m = vals.length ? vals[Math.min(vals.length - 1, Math.floor(vals.length * 0.85))] : 1;
  return m > 0 ? m : 1;
}

function hOf(v, max, H) { return v > 0 ? Math.max(2, Math.min(H, Math.round(v / max * H))) : 0; }

/* 液态期加圆顶，涨完淡出波光、落成圆角矩形（用户指定的收尾形态） */

function buildCols(n) {
  const root = $('colsG');
  if (root.children.length === n) return false;
  const cols = 'repeat(' + n + ',1fr)';
  root.style.gridTemplateColumns = cols;
  root.innerHTML = gcellsHtml(n);
  [...root.children].forEach(c => c.addEventListener('click', () => selectDay(+c.dataset.i)));
  const ax = $('axis');
  ax.style.gridTemplateColumns = cols;
  ax.innerHTML = '';
  return true;
}


function renderFlow(stats) {
  if (!stats || !Array.isArray(stats.days)) return;
  const days = stats.days;
  const n = days.length;
  if (!n) return;
  const fresh = buildCols(n);

  const vals = [];
  days.forEach(d => { if (d.income > 0) vals.push(d.income); if (d.consume > 0) vals.push(d.consume); });
  const scaleMax = scaleOf(vals);
  $('scaleTxt').textContent = '刻度 ' + fn(scaleMax);

  const ax = $('axis');
  if (ax.children.length !== n) {
    ax.innerHTML = days.map((d, i) => '<span class="' + (i === n - 1 ? 'now' : '') + '">' +
      (i === n - 1 ? '今天' : md(d.d)) + '</span>').join('');
  } else {
    days.forEach((d, i) => { if (i < n - 1) ax.children[i].textContent = md(d.d); });
  }

  const cells = $('colsG').children;
  let moved = false;
  const H = Math.max(44, Math.round(($('colsG').clientHeight || 64) * 0.94));
  const all = [];
  for (let i = 0; i < n; i++) {
    const d = days[i], c = cells[i];
    if (!c) continue;
    const up = c.children[0], dn = c.children[1];
    all.push(up, dn);
    const ph = hOf(d.income, scaleMax, H), pc = hOf(d.consume, scaleMax, H);
    if (up.style.height !== ph + 'px' || dn.style.height !== pc + 'px') moved = true;
    if (fresh) {
      up.style.transition = 'none'; dn.style.transition = 'none';
      up.style.height = '0px'; dn.style.height = '0px';
      setTimeout(() => {
        up.style.transition = ''; dn.style.transition = '';
        up.style.height = ph + 'px'; dn.style.height = pc + 'px';
      }, 60 + i * 16);
    } else {
      up.style.height = ph + 'px';
      dn.style.height = pc + 'px';
    }
  }
  if (fresh || moved) liquid(all, 60 + (n - 1) * 16 + 840 + 90);

  if (selIdx < 0 || selIdx >= n) selIdx = n - 1;
  selectDay(selIdx, true);

  const net = stats.windowNet || 0;
  $('netTxt').textContent = (net >= 0 ? '+' : '−') + fn(Math.abs(net));
  $('netTxt').className = net >= 0 ? 'c-inc' : 'c-exp';
}


function selectDay(i, silent) {
  if (!DATA || !DATA.stats) return;
  const days = DATA.stats.days;
  if (!days[i]) return;
  selIdx = i;
  document.querySelectorAll('.hero .gcell').forEach(c => c.classList.toggle('sel', +c.dataset.i === i));

  const d = days[i];
  const isToday = i === days.length - 1;
  $('dayLabel').innerHTML = md(d.d) + (isToday ? '<em>今天</em>' : '');

  const inc = d.income, exp = d.consume;
  $('dayInc').textContent = inc == null ? '—' : (inc ? '+' + fn(inc) : '0');
  $('dayInc').classList.toggle('zero', !inc);
  $('dayExp').textContent = exp == null ? '—' : '−' + fn(exp);
  $('dayExp').classList.toggle('zero', !exp);

  const rs = Object.keys(d.by || {}).filter(k => d.by[k]).sort((a, b) => d.by[b] - d.by[a]);
  let note = rs.length ? rs.slice(0, 3).map(k => k + ' +' + fn(d.by[k])).join(' · ') : '';
  if (!note) note = inc == null ? '收入早于可查询范围' : '当日无收入记录';
  if (exp == null) note += ' · 消耗未记录';
  $('dayReasons').textContent = note;

  if (!silent) {
    $('dayInc').animate([{ opacity: .35 }, { opacity: 1 }], { duration: 260, easing: 'ease-out' });
    $('dayExp').animate([{ opacity: .35 }, { opacity: 1 }], { duration: 260, easing: 'ease-out' });
  }
}

/* 单账号的每日收支：同一套「绿红并排」柱，点某天看当天数字与来源 */

function paintAcctChart(acct, animate) {
  const a = acct._a;
  if (!a) return;
  const s = Array.isArray(a.series) ? a.series : [];
  const root = acct.querySelector('.dcols');
  if (!root || !s.length) return;
  const n = s.length;
  const cols = 'repeat(' + n + ',1fr)';
  root.style.gridTemplateColumns = cols;
  if (root.children.length !== n) {
    root.innerHTML = gcellsHtml(n);
    [...root.children].forEach((c, i) => c.addEventListener('click', () => selectAcctDay(acct, i)));
    acct._sel = n - 1;
  }
  const ax = acct.querySelector('.daxis');
  if (ax) {
    ax.style.gridTemplateColumns = cols;
    if (ax.children.length !== n) {
      ax.innerHTML = s.map((d, i) => '<span class="' + (i === n - 1 ? 'now' : '') + '">' +
        (i === n - 1 ? '今天' : md(d.d)) + '</span>').join('');
    }
  }
  if (acct._sel == null || acct._sel >= n) acct._sel = n - 1;

  const vals = [];
  s.forEach(d => { if (d.income > 0) vals.push(d.income); if (d.consume > 0) vals.push(d.consume); });
  const max = scaleOf(vals);
  const scEl = acct.querySelector(".dscale");
  if (scEl) scEl.textContent = "刻度 " + fn(max);
  const H = Math.max(32, Math.round((root.clientHeight || 44) * 0.94));

  const all = [];
  for (let i = 0; i < n; i++) {
    const c = root.children[i];
    if (!c) continue;
    const up = c.children[0], dn = c.children[1];
    all.push(up, dn);
    const ph = hOf(s[i].income, max, H), pc = hOf(s[i].consume, max, H);
    if (animate) {
      up.style.transition = 'none'; dn.style.transition = 'none';
      up.style.height = '0px'; dn.style.height = '0px';
      setTimeout(((e1, e2, h1, h2) => () => {
        e1.style.transition = ''; e2.style.transition = '';
        e1.style.height = h1 + 'px'; e2.style.height = h2 + 'px';
      })(up, dn, ph, pc), 80 + i * 16);
    } else {
      up.style.height = ph + 'px'; dn.style.height = pc + 'px';
    }
  }
  if (animate) liquid(all, 80 + (n - 1) * 16 + 840 + 90);

  const net = s.reduce((t, d) => t + (d.income || 0) - (d.consume || 0), 0);
  const nEl = acct.querySelector('.dnet');
  if (nEl) {
    nEl.textContent = (net >= 0 ? '+' : '−') + fn(Math.abs(net));
    nEl.className = 'dnet ' + (net >= 0 ? 'c-inc' : 'c-exp');
  }
  selectAcctDay(acct, acct._sel, true);
}


function selectAcctDay(acct, i, silent) {
  const s = acct._a && acct._a.series;
  if (!s || !s[i]) return;
  acct._sel = i;
  const root = acct.querySelector('.dcols');
  if (root) [...root.children].forEach((c, j) => c.classList.toggle('sel', j === i));

  const d = s[i];
  const isToday = i === s.length - 1;
  const dd = acct.querySelector('.dday .dd');
  if (dd) dd.innerHTML = md(d.d) + (isToday ? '<em>今天</em>' : '');
  const vv = acct.querySelectorAll('.dday .vv b');
  if (vv.length === 2) {
    vv[0].textContent = d.income == null ? '—' : (d.income ? '+' + fn(d.income) : '0');
    vv[0].classList.toggle('zero', !d.income);
    vv[1].textContent = d.consume == null ? '—' : (d.consume ? '−' + fn(d.consume) : '0');
    vv[1].classList.toggle('zero', !d.consume);
  }
  const rs = Object.keys(d.by || {}).filter(k => d.by[k]).sort((a, b) => d.by[b] - d.by[a]);
  let note = rs.length ? rs.slice(0, 2).map(k => k + ' +' + fn(d.by[k])).join(' · ') : '';
  if (!note) note = d.income == null ? '收入早于可查询范围' : '当日无收入';
  if (d.consume == null) note += ' · 消耗未记录';
  const noteEl = acct.querySelector('.dnote');
  if (noteEl) noteEl.textContent = note;

  if (!silent) {
    const v = acct.querySelector('.dday .vv');
    if (v) v.animate([{ opacity: .35 }, { opacity: 1 }], { duration: 240, easing: 'ease-out' });
  }
}

