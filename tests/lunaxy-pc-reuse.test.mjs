import assert from 'node:assert/strict';
import test from 'node:test';
import { positionTabUnderline } from '../packages/web/elastic-tab-underline.mjs';
import { defaultGlass, normalizeGlass } from '../packages/web/lunaxy-glass-material.mjs';

test('positions both edges for unequal tabs and chooses direction from the live underline', () => {
  const track = { clientWidth: 300 };
  const line = { offsetLeft: 24, offsetWidth: 106, dataset: {}, style: {} };
  positionTabUnderline(track, line, { offsetLeft: 120, offsetWidth: 50 }, { animate: true });
  assert.deepEqual(line.style, { left: '120px', right: '130px' });
  assert.equal(line.dataset.slide, 'right');
  positionTabUnderline(track, line, { offsetLeft: 0, offsetWidth: 65 }, { animate: true });
  assert.deepEqual(line.style, { left: '0px', right: '235px' });
  assert.equal(line.dataset.slide, 'left');
  positionTabUnderline(track, line, { offsetLeft: 0, offsetWidth: 60 });
  assert.equal(line.dataset.slide, undefined);
  assert.equal(line.style.right, '240px');
});

test('copies the thin-edge preset and clamps individual overrides', () => {
  assert.deepEqual(defaultGlass, {
    dispersionGain: 1, refractionIndex: 1.4, thickness: 10, rimWidth: 6, highlight: .14, tint: .28,
  });
  assert.deepEqual(normalizeGlass({ rimWidth: -1, highlight: Infinity, thickness: 100 }), {
    ...defaultGlass, rimWidth: 3, thickness: 32,
  });
});
