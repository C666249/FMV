#!/usr/bin/env python3
"""Basic semantic token, page catalog and standalone showcase integrity checks."""
from pathlib import Path
import json, re, subprocess, sys
root=Path(__file__).resolve().parents[1]
tokens=json.loads((root/'design/tokens.json').read_text())
assert tokens['version']=='2.0.0'
roles=['canvas','surface','surfaceRaised','surfaceMuted','ink','inkMuted','outline','primary','primaryInk','primarySoft','success','warning','danger','accent']
for theme in ('light','dark'):
 assert set(tokens['color'][theme]) == set(roles), theme
 assert all(re.fullmatch(r'#[0-9A-Fa-f]{6}',x) for x in tokens['color'][theme].values())
assert tokens['layout']['touchTargetMin']>=44
assert tokens['motion']['pageMs']<650
pages=json.loads((root/'catalog/page-patterns.json').read_text())['patterns']
assert len(pages)>=6
assert len(set(p['id'] for p in pages))==len(pages)
for page in pages:
 assert (root/page['doc']).is_file()
 if page['status'].startswith('web-demo'):
  assert page['demo'].startswith('docs/showcase.html')
  assert (root/'docs/showcase.html').is_file()
source=(root/'docs/showcase.html').read_bytes()
subprocess.run([sys.executable,str(root/'scripts/build-showcase.py')],check=True,capture_output=True)
assert (root/'docs/showcase.html').read_bytes()==source, 'docs/showcase.html is stale'
html=source.decode()
assert 'prefers-reduced-motion' in html
assert 'aria-label="底部主导航"' in html
assert all('data-view="'+route+'"' in html for route in ['home','library','agent','settings'])
print(f'Design validation passed: {len(roles)} roles x 2 themes, {len(pages)} patterns and reproducible showcase')
