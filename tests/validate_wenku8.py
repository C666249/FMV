#!/usr/bin/env python3
"""Validate FMV Wenku8 v3.2 docs, index, stable links and skill provenance."""
from collections import Counter
from pathlib import Path
import json
import re

ROOT = Path(__file__).resolve().parents[1]
SKILL = ROOT / "skills/fluid-motion-vault"
V = "24a31d15093fbdab2131872fcfbd97d1801da98d"
EXPECTED = {"GLASS": 8, "NAV": 6, "SEARCH": 4, "COVER": 7, "MOTION": 6, "READER": 3}
CATALOG = json.loads((ROOT / "catalog/components.json").read_text(encoding="utf-8"))
assert CATALOG["catalogVersion"] == "1.2.0"
assets = [x for x in CATALOG["assets"] if x["id"].startswith("FMV-WK8-")]
assert len(assets) == 34, len(assets)
assert Counter(x["id"].split("-")[2] for x in assets) == EXPECTED
assert len({x["id"] for x in assets}) == len(assets)

skill = (SKILL / "SKILL.md").read_text(encoding="utf-8")
assert 'version: "3.2.0"' in skill
for path in [
    "references/case-studies/wenku8-flutter-v056.md",
    "references/layout/wenku8-layout-system.md",
    "references/motion/wenku8-glass.md",
    "references/motion/wenku8-navigation.md",
    "references/motion/wenku8-search.md",
    "references/motion/wenku8-cover-shelf.md",
    "references/motion/wenku8-content.md",
    "references/motion/wenku8-reader.md",
]:
    assert (SKILL / path).is_file(), path

for x in assets:
    assert x["level"] == "documented", x["id"]
    assert x["code"] == [], "No upstream source repackaged: " + x["id"]
    src = x.get("upstream", "")
    assert src.startswith("https://github.com/mikufoxxx/Wenku8_Flutter/blob/" + V + "/lib/"), src
    assert re.search(r"\.dart#L\d+-L\d+$", src), src
    description = (ROOT / x["motion"]).read_text(encoding="utf-8")
    assert x["id"] in description, x["id"]
    assert src in description, x["id"]
    assert all(term in description for term in ["Reduced Motion", "Motion DNA", "跨端移植"]), x["motion"]

report = (SKILL / "references/case-studies/wenku8-flutter-v056.md").read_text(encoding="utf-8")
layout = (SKILL / "references/layout/wenku8-layout-system.md").read_text(encoding="utf-8")
assert V in report and V in layout
for name in ("discovery.png", "reader.png", "settings.png"):
    assert name in report, name
for number in range(1, 9):
    assert f"### L{number} ·" in layout
assert "34" in report and "八条" in layout
assert "上游" in report or "原版" in report

# The shipped skill contains only native markdown references, not upstream
# copyrighted Dart source, APKs, copied screenshots, or credentials.
for p in SKILL.rglob("*"):
    if p.is_file():
        assert p.suffix == ".md", "Unexpected bundled file: " + str(p)

print("PASS: FMV 3.2.0, 34 pinned Wenku8 patterns, 8 layout rules, no copied upstream binaries")
