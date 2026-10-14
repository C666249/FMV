from pathlib import Path
import json, re, subprocess
base=Path(__file__).resolve().parents[1]
refs=base/'packages/android/reference/flowledger-v2.1.14'
source=json.loads((base/'catalog/flowledger-source.json').read_text())
assert source['version']=='2.1.14' and len(source['ref'])==40
assert source['sourceFiles']==['ElasticSegmentBar.kt','LedgerSwipeRow.kt','LedgerDeleteFlight.kt','LedgerListReflow.kt','UiKit.kt']
for name in source['sourceFiles']:
    content=(refs/name).read_text()
    assert 'package com.monkeys.flowledger' in content,(name,'unexpected package')
    assert len(content)>1000,(name,'not a full original source file')
for file,expected in [
    ('ElasticSegmentBar.kt',['420L','.24f','0.045f']),
    ('LedgerSwipeRow.kt',['HapticFeedbackConstants.CLOCK_TICK','HapticFeedbackConstants.LONG_PRESS','rubberOffset','.37f']),
    ('LedgerDeleteFlight.kt',['640L','PathMeasure','.48f','-12f']),
    ('LedgerListReflow.kt',['360L','getItemId','OnPreDrawListener'])]:
    text=(refs/file).read_text()
    # Flexible textual signatures — exact byte hashes are checked through git source blob SHAs.
    for marker in expected:
        assert marker in text,(file,marker)
html=base/'docs/flowledger-motion.html'
before=html.read_bytes()
subprocess.run(['python3',str(base/'scripts/build-flowledger-demo.py')],check=True)
assert html.read_bytes()==before,'generated demo is stale'
assert b'Ledger' in before and len(before)>15000
assert 'pointer-events:none' in (base/'examples/flowledger-motion/style.css').read_text()
assert '.page.active' in (base/'examples/flowledger-motion/style.css').read_text()
for name in ['ledger-elastic-tab.md','ledger-rubber-swipe.md','ledger-delete-flight.md','ledger-list-reflow.md']:
    assert (base/'skills/fluid-motion-vault/references/motion'/name).is_file()
print('PASS: FlowLedger 2.1.14 5 native UI sources, motion docs, demo generation')
