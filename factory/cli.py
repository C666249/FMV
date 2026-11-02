#!/usr/bin/env python3
"""App Factory: reproducible Android View demo generation and pinned FMV motion import."""
from __future__ import annotations
import argparse
import hashlib
import json
import re
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TEMPLATE = ROOT / "factory" / "templates" / "android-view"
CATALOG = ROOT / "catalog" / "components.json"
MOTION_PATHS = {
    "FMV-NAV-LEDGER-TAB-001": ["ElasticSegmentBar.kt", "UiKit.kt"],
    "FMV-GESTURE-LEDGER-SWIPE-001": ["LedgerSwipeRow.kt", "LedgerDeleteFlight.kt", "UiKit.kt"],
    "FMV-CARD-LEDGER-FLIGHT-001": ["LedgerDeleteFlight.kt", "UiKit.kt"],
    "FMV-LIST-LEDGER-REFLOW-001": ["LedgerListReflow.kt"],
}
MOTION_ROOT = ROOT / "packages" / "android" / "reference" / "flowledger-v2.1.14"
REQUIRED = tuple(MOTION_PATHS)

def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()

def validate_identity(name: str, package: str) -> None:
    if not (1 <= len(name) <= 60) or any(ch in name for ch in "\r\n<>"):
        raise ValueError("Invalid app name")
    if not re.fullmatch(r"[a-z][a-z0-9_]*(?:\.[a-z][a-z0-9_]*)+", package):
        raise ValueError("Package must be a lowercase dotted application ID")

def manifest_for(motions: tuple[str, ...]) -> list[dict]:
    catalog = {a["id"]: a for a in json.loads(CATALOG.read_text(encoding="utf-8"))["assets"]}
    entries = []
    for motion in motions:
        item = catalog.get(motion)
        if item is None or item.get("level") not in ("extracted-beta", "verified"):
            raise ValueError(f"Motion {motion} is not executable / supported")
        if "Android View" not in item.get("platforms", []):
            raise ValueError(f"Motion {motion} lacks Android View implementation")
        if motion not in MOTION_PATHS:
            raise ValueError(f"Motion {motion} needs a dedicated port, not an invented copy")
        entries.append({"id": motion, "level": item["level"], "source": item.get("origin", "unknown")})
    return entries

def new_project(name: str, package: str, output: Path, motions: tuple[str, ...] = REQUIRED):
    validate_identity(name, package)
    # Phase 1 starter needs all four because its demo UI exercises every path.
    if set(motions) != set(REQUIRED):
        raise ValueError("v1 Android View showcase requires all four pinned Ledger motions")
    entries = manifest_for(motions)
    output = output.expanduser().resolve()
    if output.exists():
        raise FileExistsError(f"Refusing to replace existing project: {output}")
    shutil.copytree(TEMPLATE, output)
    for path in output.rglob("*"):
        if path.is_file() and path.suffix in (".kt", ".kts", ".xml", ".properties", ".md"):
            txt = path.read_text(encoding="utf-8")
            txt = txt.replace("__PACKAGE__", package).replace("__APP_NAME__", name)
            path.write_text(txt, encoding="utf-8")
    dest = output / "app" / "src" / "main" / "java" / "com" / "monkeys" / "flowledger"
    dest.mkdir(parents=True, exist_ok=True)
    copied = []
    for filename in sorted({f for ident in motions for f in MOTION_PATHS[ident]}):
        src = MOTION_ROOT / filename
        if not src.is_file():
            raise FileNotFoundError(src)
        dst = dest / filename
        shutil.copy2(src, dst)
        copied.append({"path": str(dst.relative_to(output)), "sha256": sha256(dst),
                       "upstream": str(src.relative_to(ROOT))})
    meta = {"appName": name, "applicationId": package, "factorySchema": 1,
            "upstream": "C666249/personal-app-stack", "motionAssets": entries,
            "sources": copied, "sourcePolicy": "unmodified extracted-beta Kotlin; real device unverified"}
    (output / "source-manifest.json").write_text(json.dumps(meta, ensure_ascii=False, indent=2)+"\n", encoding="utf-8")
    verify_project(output)
    return output

def verify_project(project: Path):
    meta = json.loads((project / "source-manifest.json").read_text(encoding="utf-8"))
    validate_identity(meta["appName"], meta["applicationId"])
    for source in meta["sources"]:
        path = project / source["path"]
        if not path.is_file() or sha256(path) != source["sha256"]:
            raise ValueError(f"Source identity mismatch: {source['path']}")
    gradle = (project / "app" / "build.gradle.kts").read_text(encoding="utf-8")
    for required in (meta["applicationId"], 'create("stable")', 'create("beta")', 'create("cloud")',
                     'applicationIdSuffix = ".beta"', 'applicationIdSuffix = ".cloud"'):
        if required not in gradle:
            raise ValueError(f"Missing Gradle identity: {required}")
    return True

def main():
    parser = argparse.ArgumentParser(description="Generate a safe Android View project from verified FMV paths")
    sub = parser.add_subparsers(dest="command", required=True)
    create = sub.add_parser("new")
    create.add_argument("--name", required=True)
    create.add_argument("--package", required=True)
    create.add_argument("--output", required=True)
    verify = sub.add_parser("verify")
    verify.add_argument("--project", required=True)
    a = parser.parse_args()
    if a.command == "new":
        print(f"Created {new_project(a.name, a.package, Path(a.output))}")
    else:
        verify_project(Path(a.project))
        print("Verified source hashes and channel identity")

if __name__ == "__main__":
    main()
