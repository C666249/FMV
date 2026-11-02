# __APP_NAME__

Generated with Personal App Factory (Android View starter).

## Build

Open this directory in Android Studio with JDK 17 and Android SDK 35, or run:

```bash
gradle :app:assembleBetaDebug
gradle :app:assembleStableDebug :app:assembleCloudDebug
```

Three debug APKs are separate installs. Their signatures are **temporary debug identities**, NOT existing Stable upgrade keys.

- Stable applicationId: `__PACKAGE__`
- Beta applicationId: `__PACKAGE__.beta`
- Cloud applicationId: `__PACKAGE__.cloud`

## FMV provenance
`source-manifest.json` records exact source SHA256 and origin for imported Kotlin modules. Source is copied from private C666249/personal-app-stack FlowLedger v2.1.14 UI-only reference files. Never publish this generated source publicly without a rights/privacy review.

## CI
`.github/workflows/android.yml` builds all three debug variants on push and PR, and checks app IDs. It does **not** automatically publish Stable or call a debug variant "Stable Release".

## Promotion
Only after testing on a real target device and configuring an unchanging signing certificate for each channel, introduce a separate gated release workflow. Save certificate fingerprints, versionCode, source SHA, and SHA256.
