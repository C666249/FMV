#!/usr/bin/env python3
"""Build a deterministic, installable ZIP-format ChatGPT Skill for FMV."""
from pathlib import Path
import re
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "skills" / "fluid-motion-vault"
header = (SOURCE / "SKILL.md").read_text(encoding="utf-8")
match = re.search(r'\bversion:\s*["\']([^"\']+)["\']', header)
if match is None:
    raise SystemExit("Skill metadata.version not found")
version = match.group(1)
files = sorted(p for p in SOURCE.rglob("*") if p.is_file())
if not files or (SOURCE / "SKILL.md") not in files:
    raise SystemExit("Missing FMV SKILL.md")
if any(p.suffix != ".md" for p in files):
    raise SystemExit("Non-markdown asset in the original-source-reference skill")

out = ROOT / "dist" / f"fluid-motion-vault-v{version}.skill"
out.parent.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(out, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
    for path in files:
        entry = zipfile.ZipInfo("fluid-motion-vault/" + path.relative_to(SOURCE).as_posix())
        entry.date_time = (2020, 1, 1, 0, 0, 0)
        entry.external_attr = (0o644 << 16)
        entry.compress_type = zipfile.ZIP_DEFLATED
        archive.writestr(entry, path.read_bytes(), compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
with zipfile.ZipFile(out) as archive:
    assert archive.testzip() is None
    assert "fluid-motion-vault/SKILL.md" in archive.namelist()
    assert len(archive.namelist()) == len(files)
print(f"Created {out.relative_to(ROOT)} with {len(files)} markdown files")
