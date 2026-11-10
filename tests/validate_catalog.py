from pathlib import Path
import json,re,zipfile,hashlib
BASE=Path(__file__).resolve().parents[1]
registry=json.loads((BASE/'catalog/components.json').read_text())
assert len(registry['assets'])==len({x['id'] for x in registry['assets']})
for entry in registry['assets']:
  assert entry['level'] in ('candidate','documented','extracted-beta','verified'),entry
  path=BASE/entry['motion']
  assert path.is_file(),f"Missing motion: {entry['id']} {path}"
  assert entry['id'] in path.read_text(),f"Motion ID mismatched: {entry['id']}"
  for code in entry['code']:
    assert (BASE/code).is_file(),f"Missing source code: {code}"
  if entry['level']=='candidate':assert entry['code']==[],entry
fmv=(BASE/'skills/fluid-motion-vault/SKILL.md').read_text()
assert 'version: "3.2.1"' in fmv
for id in ('FMV-DRAG-REORDER-001','FMV-DRAG-YIELD-001','FMV-CARD-FLIP-001','FMV-NAV-LEDGER-TAB-001','FMV-GESTURE-LEDGER-SWIPE-001','FMV-CARD-LEDGER-FLIGHT-001','FMV-LIST-LEDGER-REFLOW-001'):
  assert id in fmv
source=json.loads((BASE/'catalog/source-manifest.json').read_text())
assert len(source)==5
for entry in source:
  assert re.fullmatch(r'[0-9a-f]{64}',entry['sha256'])
for file in ['baselines/fluid-motion-vault-2.9.0.skill','baselines/apple-fluid-app-design-4.0.3.skill']:
 assert zipfile.is_zipfile(BASE/file)
 assert any(x['sha256']==hashlib.sha256((BASE/file).read_bytes()).hexdigest() for x in source)
print(f"PASS: {len(registry['assets'])} catalog entries, FMV 3.2.1, 5 source baselines verified")
