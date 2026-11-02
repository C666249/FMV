# App Factory generated project
- Read source-manifest.json before changing motion code.
- Keep copied FMV source provenance and preserve the exact gesture/animation semantics.
- Never change package identities when upgrading the same installed channel.
- Do not use a debug certificate to overwrite an existing Stable.
- Do not copy database, notification-capture, accessibility or payment engines from any original app.
- UI-only demo has no persistent data. Adding persistence requires explicit migration and regression tests.
- Test separately: build, emulator interaction and real-device haptic experience.
