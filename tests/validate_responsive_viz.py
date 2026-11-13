#!/usr/bin/env python3
"""FMV V21 responsive visualization static acceptance checks (no third-party deps)."""
from pathlib import Path
import json

ROOT=Path(__file__).resolve().parents[1]
css=(ROOT/'packages/web/responsive-viz.css').read_text(encoding='utf-8')
demo=(ROOT/'examples/responsive-viz/index.html').read_text(encoding='utf-8')
doc=(ROOT/'design/web/cases/chicago-2011-v21-responsive.md').read_text(encoding='utf-8')
cat=json.loads((ROOT/'catalog/web-patterns.json').read_text(encoding='utf-8'))
ids=[p['id'] for p in cat['patterns']]
assert len(ids)==len(set(ids)), 'catalog web IDs must remain unique'
matches=[p for p in cat['patterns'] if p['id']=='FMV-WEB-VIZ-REFLOW-001']
assert len(matches)==1
entry=matches[0]
assert entry['implementation']=='packages/web/responsive-viz.css'
assert entry['case']=='design/web/cases/chicago-2011-v21-responsive.md'
assert entry['status']=='web-css-available'
assert 'container: fmv-viz / inline-size' in css
assert '@container fmv-viz (max-width:620px)' in css
assert 'position:absolute' in css and 'position:relative' in css
assert 'grid-template-areas:"plot" "legend"' in css
assert 'flex-direction:column-reverse' in css, 'vertical scale must read high at top'
assert 'flex-direction:row' in css, 'horizontal scale must read low to high'
assert '!important' not in css, 'do not layer forced overrides'
assert '--fmv-viz-legend-columns' in css
assert 'fmv-viz--overlay-desktop' in css
assert '@supports not (container-type:inline-size)' in css
assert 'fmv-viz__legend--continuous' in demo
assert 'fmv-viz__legend--discrete' in demo
assert demo.count('class="fmv-viz__legend-unit"')==8, "exactly eight legend cells"
assert 'id="widthControl"' in demo and 'type="range"' in demo
assert 'Chicago V21' in doc
assert any(term in doc for term in ('数据比例','坐标比例','经纬度比例')), 'coordinate ratio guard must be documented'
assert len(css)<16000 and len(demo)<25000, 'do not turn adapter into full Chicago page'
print('FMV V21 responsive viz: catalog, source, demo and behavior contract OK')
