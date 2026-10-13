/* Personal App Stack 2.0 — hash-based adaptive shell, no dependency or data-layer coupling. */
export const normalizeRoute = (value, allowed, fallback = allowed[0]) => {
  const route = String(value ?? '').replace(/^#\/?/, '').trim().toLowerCase();
  return allowed.includes(route) ? route : fallback;
};
export const staggerDelay = (index, step = 46, cap = 360) => Math.min(Math.max(0, index) * step, cap);
export const prefersLessMotion = (win = globalThis.window) => !!win?.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
/** The host owns app data. We only manage navigation, focus and visual state. */
export function mountStackApp({ root = document, routes = ['home','library','agent','settings'], initialRoute, onRouteChange } = {}) {
  const win = root.defaultView || globalThis.window;
  const viewNodes = [...root.querySelectorAll('[data-view]')];
  const buttons = [...root.querySelectorAll('[data-route]')];
  const positions = new Map();
  let current = '';
  let destroyed = false;
  let request = 0;
  const scrollNode = root.scrollingElement || root.documentElement;
  const mobileNav = root.querySelector('.mobile-nav');
  function moveIndicator() {
    const selected = mobileNav?.querySelector('[data-route][aria-current="page"]');
    if (!selected) return;
    mobileNav.style.setProperty('--indicator-x', `${selected.offsetLeft}px`);
    mobileNav.style.setProperty('--indicator-width', `${selected.offsetWidth}px`);
  }
  function route(next, { history = true, focus = true } = {}) {
    if (destroyed) return current;
    const target = normalizeRoute(next, routes);
    if (target === current) return current;
    if (current) positions.set(current, scrollNode.scrollTop);
    current = target;
    for (const v of viewNodes) { const active = v.dataset.view === target; v.dataset.active = String(active); v.hidden = !active; v.setAttribute('aria-hidden', String(!active)); }
    for (const b of buttons) { const active = b.dataset.route === target; b.setAttribute('aria-current',active ? 'page' : 'false'); if (b.matches('button')) b.setAttribute('aria-pressed',String(active)); }
    if (history && win.location.hash !== `#/${target}`) win.history.pushState(null,'',`#/${target}`);
    win.requestAnimationFrame(moveIndicator);
    const saved = positions.get(target) ?? 0;
    const id = ++request;
    win.requestAnimationFrame(() => { if (id !== request || destroyed) return; win.scrollTo({top:saved,behavior:'instant'}); if(focus)root.querySelector(`[data-view="${target}"] h1`)?.focus({preventScroll:true}); });
    onRouteChange?.(target);
    return target;
  }
  function onClick(e) { const button = e.target.closest('[data-route]'); if(!button || !root.contains(button))return; e.preventDefault(); route(button.dataset.route); }
  function onHash() { route(win.location.hash, {history:false,focus:false}); }
  root.addEventListener('click',onClick);
  win.addEventListener('hashchange',onHash);
  win.addEventListener('popstate',onHash);
  win.addEventListener('resize',moveIndicator);
  route(initialRoute || win.location.hash,{history:false,focus:false});
  return {navigate:route,get current(){return current;},destroy(){destroyed=true;request++;root.removeEventListener('click',onClick);win.removeEventListener('hashchange',onHash);win.removeEventListener('popstate',onHash);win.removeEventListener('resize',moveIndicator);}};
}
