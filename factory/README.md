# App Factory · Phase 1–4 prototype

This is an additive tool for the existing private personal-app-stack. It does not alter FMV, its source assets, or existing app Stable sources.

## Local
```bash
python3 factory/cli.py new --name "Factory Showcase" --package dev.personalapp.factory.showcase --output /tmp/factory-showcase
python3 factory/cli.py verify --project /tmp/factory-showcase
python3 -m unittest discover -s factory/tests -v
cd /tmp/factory-showcase
gradle :app:assembleBetaDebug
```

The generated starter demonstrates the *real, unmodified* FlowLedger v2.1.14 Android View assets in this private repository. It uses no payment, notification, database, or networking services.

### What the prototype does / does not do
- Generates independent Gradle application project, app ID, channel flavors, and manifest.
- Resolves four FMV source assets by ID and rejects candidate/documented-only components.
- Copies the pinned Android View Kotlin sources; produces source-manifest.json with SHA-256 of every copied source.
- Validates generated project. GitHub Actions runs Python tests, Android lint, unit compilation, beta-debug APK build, signing/package metadata audit, SHA-256 and upload-artifact.
- Demo APK is **temporary debug signed** unless independent signing secrets are explicitly configured. It does not promise stable in-place upgrades.
- **No** device validation, no emulator screenshots, no stable release signing, and no autonomous arbitrary-feature coding.
- Existing personal-app-stack 2.1 and FMV 3.1 files are not replaced.

### Channel identity
`stable`: base applicationId; `beta`: .beta suffix; `cloud`: .cloud suffix. Each installable alongside another. Never rename a debug APK to stable.

### Public delivery
The core repository is private. A separate public proof-of-concept preview can be built in the public study-hub factory/demo-v01 branch without copying private FMV source. Keep production assets private; do not send them to a public repo.

### Required release policy
Signed Stable / Beta / Cloud releases require stable certificate fingerprints, an incremented versionCode, and a passing real-device sign-off. Releasing is distinct from merely passing assembleDebug.
