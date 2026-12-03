import { positionTabUnderline } from '../../packages/web/elastic-tab-underline.mjs';
import { createLunaxyGlassPass } from '../../packages/web/lunaxy-glass-pass.mjs';
import { defaultGlass, glassFields } from '../../packages/web/lunaxy-glass-material.mjs';

const track = document.querySelector('.tabs');
const tabs = [...track.querySelectorAll('[role="tab"]')];
const line = track.querySelector('.fmv-tab-underline');
const selection = document.querySelector('#selection');
let active = tabs[0];
function select(tab, animate = false) {
  active = tab;
  for (const item of tabs) {
    item.tabIndex = item === tab ? 0 : -1;
    item.setAttribute('aria-selected', String(item === tab));
  }
  selection.setAttribute('aria-labelledby', tab.id);
  selection.textContent = tab.textContent;
  positionTabUnderline(track, line, tab, { animate });
}
for (const tab of tabs) tab.onclick = () => { if (tab !== active) select(tab, true); };
track.onkeydown = event => {
  const step = { ArrowLeft: -1, ArrowRight: 1 }[event.key];
  if (!step) return;
  event.preventDefault();
  const next = tabs[(tabs.indexOf(active) + step + tabs.length) % tabs.length];
  select(next, true);
  next.focus();
};
select(active);
const tabResize = new ResizeObserver(() => positionTabUnderline(track, line, active));
tabResize.observe(track);
for (const tab of tabs) tabResize.observe(tab);

const stage = document.querySelector('.stage');
const canvas = stage.querySelector('canvas');
const glass = stage.querySelector('.glass');
const status = document.querySelector('#glass-status');
const reduced = matchMedia('(prefers-reduced-motion: reduce)');

async function startGlass() {
  const THREE = await import('three');
  const renderer = new THREE.WebGLRenderer({ canvas });
  renderer.setPixelRatio(Math.min(devicePixelRatio, 2));
  const scene = new THREE.Scene();
  const camera = new THREE.Camera();
  const geometry = new THREE.PlaneGeometry(2, 2);
  const material = new THREE.ShaderMaterial({
    uniforms: { time: { value: 0 } },
    vertexShader: 'varying vec2 p; void main(){p=uv; gl_Position=vec4(position.xy,0.,1.);}',
    fragmentShader: `varying vec2 p; uniform float time;
      void main() {
        vec2 uv = p - vec2(time, 0.);
        float waves = .5 + .5*sin(uv.x*13. + uv.y*5.);
        float bands = pow(.5 + .5*sin(uv.x*190. + sin(uv.y*12.)*3.),10.);
        gl_FragColor = vec4(mix(vec3(.08,.09,.23),vec3(.22,.48,.66),waves) + bands*.18,1.);
      }`,
  });
  const mesh = new THREE.Mesh(geometry, material);
  mesh.frustumCulled = false;
  scene.add(mesh);
  const pass = createLunaxyGlassPass(THREE, renderer);
  const redraw = () => {
    renderer.render(scene, camera);
    glass.toggleAttribute('data-glass-active', pass.draw(glass.getBoundingClientRect()));
    status.hidden = glass.hasAttribute('data-glass-active');
  };
  const resize = new ResizeObserver(() => {
    renderer.setSize(stage.clientWidth, stage.clientHeight, false);
    redraw();
  });
  resize.observe(stage);
  renderer.setAnimationLoop(time => {
    if (document.hidden || reduced.matches) return;
    material.uniforms.time.value = time * .00012;
    redraw();
  });
  const inputs = new Map();
  for (const [name, field] of Object.entries(glassFields)) {
    const label = document.createElement('label');
    const slider = document.createElement('input');
    slider.type = 'range';
    Object.assign(slider, { min: field.min, max: field.max, step: field.step, value: field.value });
    label.append(field.label, slider);
    document.querySelector('#parameters').append(label);
    inputs.set(name, slider);
    slider.oninput = () => {
      pass.setParameters(Object.fromEntries([...inputs].map(([key, input]) => [key, input.valueAsNumber])));
      redraw();
    };
  }
  const reset = document.querySelector('#reset');
  reset.disabled = false;
  reset.onclick = () => {
    for (const [name, slider] of inputs) slider.value = defaultGlass[name];
    pass.setParameters(defaultGlass);
    redraw();
  };
}
startGlass().catch(() => { status.hidden = false; });
