"""FMV Motion Atlas: offline artifact must be a runnable HTML page, not a code listing."""
from pathlib import Path
import json
import re
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
TEMPLATE = (ROOT / "docs/fmv-motion-gallery.template.html").read_text(encoding="utf-8")
PAGE = (ROOT / "docs/fmv-motion-gallery.html").read_text(encoding="utf-8")

assert TEMPLATE.count("__FMV_DATA__") == 1
assert "<!doctype html>" in PAGE.lower()
assert "__FMV_DATA__" not in PAGE
assert '<main id="top">' in PAGE
for required in ['id="library"', 'id="search"', 'id="categories"', 'id="platform"', 'id="groups"', 'id="detail"', 'function runDemo', "function render", 'prefers-reduced-motion']:
    assert required in PAGE, required

match = re.search(r'<script type="application/json" id="fmv-data">(.+?)</script>', PAGE, re.S)
assert match, "embedded catalog missing"
catalog = json.loads(match.group(1))
items = catalog["items"]
ids = [item["id"] for item in items]
assert len(ids) == len(set(ids)), "duplicate atlas IDs"
assert len(ids) >= 59, "some original FMV assets are missing"
registry = json.loads((ROOT / "catalog/components.json").read_text(encoding="utf-8"))
assert set(x["id"] for x in registry["assets"]).issubset(set(ids)), "original catalog omitted"

# Validate the website JavaScript syntax using the same Node.js runtime used by CI.
scripts = re.findall(r'<script(?:\s[^>]*)?>(.*?)</script>', PAGE, re.S)
assert scripts, "website code missing"
with tempfile.TemporaryDirectory() as tmp:
    path = Path(tmp) / "atlas.js"
    path.write_text(scripts[-1], encoding="utf-8")
    subprocess.run(["node", "--check", str(path)], check=True, capture_output=True)
print(f"PASS: FMV HTML is complete, JS parses, {len(items)} unique interactive entries")

# A gallery that relies on generic category demos is not an acceptable FMV show-room.
scenes = (ROOT / "docs/fmv-real-scenes.js").read_text(encoding="utf-8")
styles = (ROOT / "docs/fmv-real-scenes.css").read_text(encoding="utf-8")
assert "window.FMVScenes=" in scenes
assert "function demoKind(x){var id=" not in PAGE
assert "window.FMVScenes=" in PAGE, "scenes JS not bundled"
assert ".fx-dock" in PAGE, "scenes CSS not bundled"
assert 'src="./fmv-real-scenes.js"' not in PAGE, "script must be inline and offline"
scene_ids = set(re.findall(r"'((?:FMV|APP|PAGE)-[A-Z0-9-]+-\d{3})':", scenes))
assert len(scene_ids) >= 30, f"Expected at least 30 explicit per-ID scenes, got {len(scene_ids)}"
assert scene_ids <= set(ids), "Scene registered without a catalog ID"
with tempfile.TemporaryDirectory() as tmp:
    path = Path(tmp) / "scenes.js"
    path.write_text(scenes, encoding="utf-8")
    subprocess.run(["node", "--check", str(path)], check=True, capture_output=True)
assert len(styles)>3000
print(f"PASS: {len(scene_ids)} explicit Web motion scenes; category-based fake demos removed")

# A JavaScript exception must never leave mobile users with an empty catalog.
assert 'id="fmv-fallback"' in PAGE
assert PAGE.count('class="fallback-entry"') == len(items)
assert "root.replaceChildren(built)" in PAGE, "Render must atomically replace fallback only after scenes are built"
lite=(ROOT / "docs/fmv-lite.html").read_text(encoding="utf-8")
assert "<!doctype html>" in lite.lower()
assert "<script" not in lite.lower(), "Fallback must run with JavaScript completely disabled"
assert lite.count('class="entry"') == len(items), "Lite catalog must enumerate all current assets"
print("PASS: static fallback directory and no-script backup verified")
