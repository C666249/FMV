/* ============ 渲染、接口与交互 ============ */
/* ============ 渲染 ============ */
function acctHtml(a, i) {
  const ok = !!(a.ok || a.checked);
  const uid = String(a.uid || ('i' + i));
  const name = esc(a.name || '账号');
  const tInc = a.todayIncome == null ? 0 : a.todayIncome;
  const tExp = a.todayConsume == null ? null : a.todayConsume;
  const life = a.lifetime || {};

  return `
  <div class="acct" data-uid="${esc(uid)}" data-expanded="0" style="animation-delay:${i * 55}ms">
    <div class="row" role="button" tabindex="0" aria-expanded="false">
      <div class="ava">${esc(name.slice(0, 1))}</div>
      <div class="main">
        <div class="n">${name}</div>
        <div class="meta">
          <span>连签 <b class="s-streak">${a.streakDays ?? '--'}</b> 天</span>
          <span class="sep">·</span>
          <span>今 <b class="s-today c-inc">+${fn(tInc)}</b>${tExp ? ' <b class="c-exp">−' + fn(tExp) + '</b>' : ''}</span>
        </div>
      </div>
      <div class="right">
        <div class="bal">${fmt(a.balance)}</div>
        <div class="st ${ok ? 'ok' : 'no'}">${ok ? '已签到' : '未签到'}</div>
      </div>
      <span class="chev" aria-hidden="true"></span>
    </div>
    <div class="detail">
      <div class="detail-in">
        <div class="d-hero">
          <div><span class="d-bal">${fmt(a.balance)}</span><small>积分</small></div>
          <div class="pills">
            <span class="pill ${ok ? 'ok' : ''}">${ok ? '今日已签' : '今日未签'}</span>
            <span class="pill">${esc(maskPhone(a.phone))}</span>
          </div>
        </div>
        <div class="tiles">
          <div class="tile"><span class="tv t-streak">${a.streakDays ?? '--'}</span><i>连签天数</i></div>
          <div class="tile"><span class="tv t-inc c-inc">+${fn(tInc)}</span><i>今日收入</i></div>
          <div class="tile"><span class="tv c-exp">${tExp == null ? '—' : (tExp ? '−' + fn(tExp) : '0')}</span><i>今日消耗</i></div>
          <div class="tile"><span class="tv">${life.used == null ? '--' : fn(life.used)}</span><i>累计消耗</i></div>
        </div>
        <div class="dchart">
          <div class="dt-h"><span>近 7 天收支<span class="sc dscale"></span></span><span>净<b class="dnet">—</b></span></div>
          <div class="dcols"></div>
          <div class="axis daxis"></div>
          <div class="dday"><span class="dd">—</span><span class="vv"><b class="c-inc">—</b><b class="c-exp">—</b></span></div>
          <div class="dnote"></div>
        </div>
        <div class="d-foot">
          <span>累计发放 <b>${life.granted == null ? '--' : fn(life.granted)}</b></span>
          <span>本页连续 <b>${a.localStreak || 0}</b> 次 · 凭证至 <b>${md(a.tokenExp)}</b></span>
        </div>
      </div>
    </div>
  </div>`;
}


function render(d) {
  DATA = d;
  const accounts = d.accounts || [];

  $('list').innerHTML = accounts.map(acctHtml).join('');
  accounts.forEach((a, i) => {
    const uid = String(a.uid || ('i' + i));
    const acct = $('list').querySelector('.acct[data-uid="' + CSS.escape(uid) + '"]');
    if (!acct) return;
    acct._a = a;
    const el = acct.querySelector('.bal');
    if (el && a.balance != null) animateNum(el, a.balance, 'b' + uid);
    const db = acct.querySelector('.d-bal');
    if (db && a.balance != null) { nums.set('d' + uid, a.balance); db.textContent = fmt(a.balance); }
    paintAcctChart(acct, false);
  });
  animateNum($('totalBal'), d.totalBalance || 0, 'total');

  fitChart();
  renderFlow(d.stats);
  patchHead(d);
  clearTimeout(fitT);
  fitT = setTimeout(relayout, 280);

  if (openUid) {
    const acct = $('list').querySelector('.acct[data-uid="' + CSS.escape(openUid) + '"]');
    if (acct) openInstant(acct);
  }
}


function patchHead(d) {
  const accounts = d.accounts || [];
  const done = d.checkedCount || 0, all = d.totalCount || accounts.length;
  const badge = $('sumBadge'), was = badge.dataset.done;
  badge.textContent = done + '/' + all;
  badge.className = 'badge' + (done === all && all > 0 ? '' : ' wait');
  if (was !== undefined && was !== String(done)) { badge.classList.add('pop'); setTimeout(() => badge.classList.remove('pop'), 400); }
  badge.dataset.done = String(done);

  const t = d.serverTime ? new Date(d.serverTime) : new Date();
  $('stamp').textContent = String(t.getHours()).padStart(2, '0') + ':' + String(t.getMinutes()).padStart(2, '0') + ' 同步';

  const st = d.stats || {};
  const inc = st.todayIncome, exp = st.todayConsume, net = st.todayNet;
  $('hsToday').textContent = inc == null ? '—' : '+' + fn(inc);
  $('hsExp').textContent = exp == null ? '—' : '−' + fn(exp);
  $('hsNet').textContent = net == null ? '—' : (net >= 0 ? '+' : '−') + fn(Math.abs(net));
  $('hsNet').className = net == null ? 'c-mut' : (net >= 0 ? 'c-inc' : 'c-exp');

  const now = new Date();
  $('headSub').textContent = (now.getMonth() + 1) + '月' + now.getDate() + '日 周' +
    '日一二三四五六'[now.getDay()] + ' · ' + all + ' 个账号';
}

/* 轻量更新：不动 DOM 结构，只改数值 */

function patch(d) {
  DATA = d;
  const accounts = d.accounts || [];
  const old = $('list').querySelectorAll('.acct');
  if (old.length !== accounts.length) { render(d); return; }

  accounts.forEach((a, i) => {
    const acct = old[i];
    if (!acct) return;
    acct._a = a;
    const uid = a.uid || i;
    const bal = acct.querySelector('.bal');
    if (bal && a.balance != null) animateNum(bal, a.balance, 'b' + uid);
    const db = acct.querySelector('.d-bal');
    if (db && a.balance != null) {
      if (acct.classList.contains('open')) animateNum(db, a.balance, 'd' + uid);
      else { nums.set('d' + uid, a.balance); db.textContent = fmt(a.balance); }
    }
    const stk = acct.querySelector('.s-streak');
    if (stk && a.streakDays != null) stk.textContent = a.streakDays;
    const ts = acct.querySelector('.t-streak');
    if (ts && a.streakDays != null) ts.textContent = a.streakDays;
    const sd = acct.querySelector('.s-today');
    if (sd && a.todayIncome != null) sd.textContent = '+' + fn(a.todayIncome);
    const ti = acct.querySelector('.t-inc');
    if (ti && a.todayIncome != null) ti.textContent = '+' + fn(a.todayIncome);
    const st = acct.querySelector('.right .st');
    if (st) {
      const ok = !!(a.ok || a.checked);
      st.textContent = ok ? '已签到' : '未签到';
      st.className = 'st ' + (ok ? 'ok' : 'no');
    }
    const pill = acct.querySelector('.pills .pill');
    if (pill) {
      const ok = !!(a.ok || a.checked);
      pill.textContent = ok ? '今日已签' : '今日未签';
      pill.className = 'pill ' + (ok ? 'ok' : '');
    }
    if (Array.isArray(a.series)) paintAcctChart(acct, false);
  });

  animateNum($('totalBal'), d.totalBalance || 0, 'total');
  renderFlow(d.stats);
  patchHead(d);
}


/* ============ 交互 ============ */
function toast(msg) {
  const t = $('toast');
  t.textContent = msg; t.classList.add('show');
  clearTimeout(toast._h);
  toast._h = setTimeout(() => t.classList.remove('show'), 2200);
}

/* 演示版数据层：不请求任何后端，直接返回内置快照（字段与真实接口一致） */

async function api(path, method) {
  await new Promise(r => setTimeout(r, 260));
  const snap = JSON.parse(JSON.stringify(MOCK));
  if (path.indexOf('/api/checkin') === 0) snap.accounts.forEach(a => { a.action = 'already'; });
  return snap;
}


function dim(on) {
  $('hero').classList.toggle('dim', on);
  $('list').classList.toggle('dim', on);
  $('liveTag').classList.toggle('busy', on);
}


async function refreshLive(showTip) {
  const btn = $('liveBtn'), icon = $('topRefresh');
  icon.classList.add('loading'); btn.disabled = true; dim(true);
  try {
    patch(await api('/api/refresh', 'POST'));
    if (showTip) toast('已同步最新数据');
  } catch (e) {
    if (showTip) toast('刷新失败');
  } finally {
    icon.classList.remove('loading'); btn.disabled = false; dim(false);
  }
}


async function signAll(quiet) {
  const btn = $('signBtn');
  btn.disabled = true; btn.textContent = '签到中';
  $('topRefresh').classList.add('loading');
  if (!quiet) dim(true); else $('liveTag').classList.add('busy');
  try {
    const d = await api('/api/checkin', 'POST');
    if (d.error) toast(d.error);
    else {
      const news = (d.accounts || []).filter(a => a.action === 'checked');
      if (news.length) toast(news.map(a => a.name).join('、') + ' 签到成功');
      patch(d);
    }
  } catch (e) { toast('签到失败'); }
  finally {
    btn.disabled = false; btn.textContent = '一键签到';
    dim(false); $('topRefresh').classList.remove('loading');
    refreshLive(false);
  }
}


function toggleFromRow(row) {
  const acct = row.parentElement;
  const want = acct.dataset.expanded !== '1';
  if (want) openTarget(acct); else setExpanded(acct, false);
}

$('list').addEventListener('click', e => {
  const row = e.target.closest('.row');
  if (row) toggleFromRow(row);
});
$('list').addEventListener('keydown', e => {
  if (e.key !== 'Enter' && e.key !== ' ') return;
  const row = e.target.closest('.row');
  if (row) { e.preventDefault(); toggleFromRow(row); }
});


function showGate(err) {
  $('gate').style.display = 'flex';
  $('app').style.display = 'none';
  if (err) $('gateErr').textContent = err;
}


function enter() {
  KEY = $('keyInput').value.trim();
  if (!KEY) { $('gateErr').textContent = '请输入访问码'; return; }
  fetch('/api/status?key=' + encodeURIComponent(KEY)).then(r => {
    if (r.status === 401) { $('gateErr').textContent = '输入码不正确'; return; }
    localStorage.setItem(STORE, KEY);
    boot();
  }).catch(() => { $('gateErr').textContent = '网络异常，请重试'; });
}
$('gateBtn').onclick = enter;
$('keyInput').addEventListener('keydown', e => { if (e.key === 'Enter') enter(); });
$('signBtn').onclick = () => { if (!$('signBtn').disabled) signAll(); };
$('liveBtn').onclick = () => { if (!$('liveBtn').disabled) refreshLive(true); };
$('topRefresh').onclick = () => { if (!$('topRefresh').classList.contains('loading')) refreshLive(true); };

/* 实时：前台每 30 秒静默同步一次 */

async function poll() {
  if (!KEY || document.hidden || performance.now() < busyUntil || !DATA) return;
  try { patch(await api('/api/status')); } catch (e) {}
}
setInterval(poll, 30000);
document.addEventListener('visibilitychange', () => { if (!document.hidden) poll(); });


let fitT = 0, rzT = 0;

function relayout() { fitChart(); if (DATA && DATA.stats) renderFlow(DATA.stats); }
window.addEventListener('resize', () => { clearTimeout(rzT); rzT = setTimeout(relayout, 180); });
window.addEventListener('load', () => relayout());
if (document.fonts && document.fonts.ready) document.fonts.ready.then(() => relayout());


async function boot() {
  $('gate').style.display = 'none';
  $('app').style.display = 'flex';
  try { render(await api('/api/status')); } catch (e) {}
}

/* 演示版启动：跳过访问码门 */
$('gate').style.display = 'none';
$('app').style.display = 'flex';
boot();
