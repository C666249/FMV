# Lexi · 六级生词本
Minimal original Android application, without ads.
- Offline Chinese lookup based on ECDICT mini CSV converted to SQLite in CI.
- Optional free English definitions/examples via dictionaryapi.dev.
- Saved words, favorites and tap-to-reveal meaning cards.
- Text-to-speech and user-triggered floating lookup.
- Database stays on device. Online lookup sends only the searched English term.

## Signing continuity
First build creates a release keystore once, signs the APK, and uploads an additional private signing-backup artifact.
Download that keystore and credentials immediately; then configure the four private GitHub Actions secrets:
LEXI_KEYSTORE_BASE64, LEXI_STORE_PASSWORD, LEXI_KEY_ALIAS, LEXI_KEY_PASSWORD.
Subsequent builds reuse exactly the same certificate. Never install a new APK signed by a different key.
First-time key backup expires with artifact retention; without backing it up and setting secrets,
upgrade compatibility CANNOT be guaranteed.

Keep applicationId com.c666249.lexi and increment versionCode.
Cloud CI tests APK signature and applicationId; device-specific overlays need real-device testing.
Upstream dictionary: https://github.com/skywind3000/ECDICT .
Data copyright and licensing require separate review before public/commercial distribution.
