#!/usr/bin/env python3
"""P0 regression guard: real geometry icons; no Unicode-as-icon in FMV demos."""
from pathlib import Path
import re

BASE=Path(__file__).resolve().parents[1]
FMV=BASE/'skills/fluid-motion-vault'
skill=(FMV/'SKILL.md').read_text(encoding='utf-8')
chev=(FMV/'references/motion/todo-disclosure-chevron.md').read_text(encoding='utf-8')
policy=(FMV/'references/icon-policy.md').read_text(encoding='utf-8')
agents=(BASE/'AGENTS.md').read_text(encoding='utf-8')

assert 'version: "3.2.1"' in skill
assert 'FMV-DISCLOSURE-TODO-001' in skill and 'Unicode' in skill
assert all(s in policy for s in ('P0', 'MUST', 'Unicode', 'SVG', 'Canvas', '8×8', '420ms'))
assert 'Nexa' in agents and '字符' in agents
assert all(s in chev for s in (
    'width: 8px', 'height: 8px',
    'border-right: 2px solid currentColor',
    'border-bottom: 2px solid currentColor',
    'transform-origin: center center',
    'rotate(45deg)', 'rotate(225deg)',
    '420ms cubic-bezier(.22,1.35,.36,1)',
    'FMV-DISCLOSURE-CASCADE-001'
)), 'Nexa original geometry contract missing'

# These are first-party runnable UI examples, not Markdown documentation.
# No sample may teach the AI to reuse Unicode as a functional icon.
ui_paths=[
    'examples/starter-web/index.html',
    'examples/starter-web/main.mjs',
    'docs/showcase.html',
    'docs/index.html',
    'docs/portal-standalone.html',
    'examples/flowledger-motion/index.html',
    'packages/web/flowledger-motion-demo.mjs',
    'docs/flowledger-motion.html',
]
# Includes old standalone chevron, nav/label symbols and old FlowLedger emoji.
forbidden=set('⌄⌃▾▴▼▲⌂◈▦✧⌘≋⌁◇✦↗≡◫▤⌕▶☾☀↕↺☕✿❋◴⚙☝')
for path in ui_paths:
    source=(BASE/path).read_text(encoding='utf-8')
    bad=sorted(set(source)&forbidden)
    assert not bad, f'Character-as-icon regression in {path}: {bad}'
    assert '<svg' in source, f'Missing native vector icons in {path}'

for path in ['examples/starter-web/index.html','docs/showcase.html']:
    html=(BASE/path).read_text(encoding='utf-8')
    assert '<span class="chevron" aria-hidden="true"></span>' in html
    assert '.chevron{' in html
    assert 'border-right:2px solid currentColor' in html
    assert 'border-bottom:2px solid currentColor' in html
    assert 'transform-origin:center center' in html
    assert 'rotate(45deg)' in html and 'rotate(225deg)' in html
    assert '420ms cubic-bezier(.22,1.35,.36,1)' in html
    assert not re.search(r'class="chevron"[^>]*>\s*[^<\s]+\s*</span>',html)
    assert 'aria-expanded="false"' in html

for path in ['examples/flowledger-motion/index.html','docs/flowledger-motion.html']:
    html=(BASE/path).read_text(encoding='utf-8')
    assert 'fl-svg-icon' in html and '<symbol id="fl-home"' in html
for path in ['docs/index.html','docs/portal-standalone.html']:
    html=(BASE/path).read_text(encoding='utf-8')
    assert 'fmv-vector' in html and '<symbol id="fmv-home"' in html

assert 'stroke-width' in (BASE/'packages/web/design-system.css').read_text()
# Intentional negative fixture: ensure the old bug would actually be caught.
assert bool(set('<span class="chevron">⌄</span>')&forbidden)
print('PASS: P0 geometric Nexa Chevron; 8 first-party UI assets contain no Unicode icon glyphs')
