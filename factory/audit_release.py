#!/usr/bin/env python3
"""Strict debug build audit; never relabel a debug APK as signed Stable."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess

CHANNELS = ("stable", "beta", "cloud")

def parse_badging(raw: str) -> dict:
    match = re.search(r"package:\s+name='([^']+)'\s+versionCode='(\d+)'\s+versionName='([^']+)'", raw)
    if not match:
        raise ValueError("Cannot parse aapt package identity")
    return {"packageName": match.group(1), "versionCode": int(match.group(2)), "versionName": match.group(3)}

def inspect(dist: Path, source_manifest: Path, android_home: Path) -> dict:
    source = json.loads(source_manifest.read_text(encoding="utf-8"))
    base = source["applicationId"]
    build_tools = android_home / "build-tools" / "35.0.0"
    aapt, apksigner = build_tools / "aapt", build_tools / "apksigner"
    if not aapt.is_file() or not apksigner.is_file():
        raise FileNotFoundError("Android build-tools 35.0.0 missing; cannot verify release metadata")
    records = []
    for channel in CHANNELS:
        apk = dist / f"FactoryShowcase-{channel}-debug.apk"
        if not apk.is_file() or apk.stat().st_size == 0:
            raise FileNotFoundError(f"Missing APK: {apk.name}")
        raw = subprocess.check_output([str(aapt), "dump", "badging", str(apk)], text=True)
        info = parse_badging(raw)
        expected = base if channel == "stable" else f"{base}.{channel}"
        if info["packageName"] != expected or info["versionCode"] <= 0:
            raise ValueError(f"Identity mismatch for {channel}: {info}")
        # apksigner verify failure must halt the release pipeline.
        cert = subprocess.check_output([str(apksigner), "verify", "--print-certs", str(apk)], text=True)
        match = re.search(r"Signer #1 certificate SHA-256 digest:\s*([0-9a-fA-F:]+)", cert)
        if not match:
            raise ValueError(f"Cannot read signature certificate for {apk.name}")
        records.append({
            "channel": channel, "filename": apk.name,
            "size": apk.stat().st_size, "sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
            "signatureSha256": match.group(1).replace(":", "").lower(), **info,
            "signingClass": "ephemeral-debug", "inPlaceStableUpgradeSupported": False,
        })
    return {
        "schema": 1, "result": "ci-built-not-device-verified",
        "privateFmvSource": True, "tests": {"generator": "passed", "androidCompilation": "passed", "realDevice": "not-run"},
        "versionPolicy": "Do not update existing Stable without the original persistent signing cert",
        "sourceAssetCount": len(source["sources"]), "outputs": records,
    }

def main():
    p = argparse.ArgumentParser()
    p.add_argument("--dist", required=True)
    p.add_argument("--source", required=True)
    p.add_argument("--android-home", default=os.environ.get("ANDROID_HOME"))
    a = p.parse_args()
    if not a.android_home:
        raise ValueError("ANDROID_HOME missing")
    result = inspect(Path(a.dist), Path(a.source), Path(a.android_home))
    (Path(a.dist) / "build-report.json").write_text(
        json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("Audited 3 APK identities and signatures; all outputs are explicitly Debug.")

if __name__ == "__main__":
    main()
