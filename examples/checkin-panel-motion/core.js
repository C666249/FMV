/* ============ 基础：常量、状态、格式化 ============ */

const $ = id => document.getElementById(id);

const STORE = 'wb_ck_key';

const REDUCED = matchMedia('(prefers-reduced-motion: reduce)').matches;

let KEY = 'demo';   // 演示版无需访问码

const _hk = (location.hash.match(/[#&]k=([^&]+)/) || [])[1];
if (_hk) KEY = decodeURIComponent(_hk);


let DATA = null, busyUntil = 0, selIdx = -1, openUid = null, seq = 0;

const nums = new Map();


const esc = s => String(s == null ? '' : s).replace(/[<>&"]/g, c => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' }[c]));

const fmt = n => (n === null || n === undefined || !isFinite(n)) ? '--'
  : Number(n).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

const fn = n => {
  if (n === null || n === undefined || !isFinite(n)) return '—';
  const r = Math.round(n);
  if (Math.abs(n - r) < 0.05) return r.toLocaleString('zh-CN');
  return Number(n).toLocaleString('zh-CN', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
};

const maskPhone = p => { p = String(p || '').replace(/\s/g, ''); return p.length >= 7 ? p.slice(0, 3) + '****' + p.slice(-4) : (p || '—'); };

const md = d => {
  if (!d) return '--';
  const t = (typeof d === 'string' && d.length <= 10) ? new Date(d + 'T00:00:00') : new Date(d);
  if (isNaN(t.getTime())) return '--';
  return String(t.getMonth() + 1).padStart(2, '0') + '-' + String(t.getDate()).padStart(2, '0');
};

/* FMV-WEB-COUNT-001 · 可取消数值滚动 */
