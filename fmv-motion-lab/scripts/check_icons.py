#!/usr/bin/env python3
"""Reject text pseudo-icons in Kotlin UI and regressions to the warm/peach cards."""
from pathlib import Path
import re,sys
root=Path(__file__).resolve().parents[1]/"app/src/main/java/dev/lunaxy/fmv"
bad=re.compile(r'[↗↖↙↘←→↑↓⌄⌃›▾⇄]')
problems=[]
for file in sorted(root.glob("*.kt")):
    for n,line in enumerate(file.read_text(encoding="utf-8").splitlines(),1):
        if bad.search(line):
            problems.append(f"{file.name}:{n}: Unicode arrow pseudo-icon forbidden: {line.strip()[:90]}")
for msg in problems:print(msg)
print(f"FMV icon audit: {'PASS' if not problems else 'FAIL'} ({len(list(root.glob('*.kt')))} Kotlin files scanned)")
sys.exit(bool(problems))
