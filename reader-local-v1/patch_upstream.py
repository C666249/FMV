#!/usr/bin/env python3
"""Arc Reader local-only overlay for pinned upstream Wenku8_Flutter.

Every replacement is verified; upstream changes fail the build rather than
silently producing an unintended online APK. GPLv3 upstream license retained.
"""
from pathlib import Path
import re
import sys

project = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()

def edit(path, old, new):
    file = project / path
    original = file.read_text(encoding="utf-8")
    count = original.count(old)
    if count != 1:
        raise RuntimeError(f"Source mismatch: {path}, {count} matches for {old[:70]!r}")
    file.write_text(original.replace(old, new, 1), encoding="utf-8")
    print(f"PATCH {path}: OK")

def edit_re(path, regex, replacement):
    file = project / path
    original = file.read_text(encoding="utf-8")
    new, count = re.subn(regex, replacement, original, count=1, flags=re.DOTALL)
    if count != 1:
        raise RuntimeError(f"Source mismatch: {path}, regex not found")
    file.write_text(new, encoding="utf-8")
    print(f"PATCH {path}: OK")

edit("lib/main.dart",
    "  final state = await LibraryState.load();",
    "  final state = await LibraryState.load();\n"
    "  // Always local-only: reuse upstream 3D bookshelf for imported books.\n"
    "  await state.setNavigationMode(localReaderMode: true, combinedShelf: true);\n"
    "  await state.setShelfView(layout: 'shelf', source: 'local');")

edit("lib/main.dart",
    "  final WenkuAccount? account = LocalPlatform.fileActions\n"
    "      ? WenkuAccount()\n"
    "      : null;",
    "  // Disable account / community / remote shelf session.\n"
    "  final WenkuAccount? account = null;")

edit_re("lib/main.dart",
    r"      updates: defaultTargetPlatform == TargetPlatform\.android\n.*?          : null,\n",
    "      updates: null,\n")

edit("lib/home_navigation.dart",
    "  ({bool localReader, bool cachedShelf, bool combinedShelf}) _read() => (\n"
    "    localReader: preferences.localReaderMode,\n"
    "    cachedShelf: preferences.adaptWhenOffline && (network?.offline ?? false),\n"
    "    combinedShelf: preferences.combinedShelf,\n"
    "  );",
    "  ({bool localReader, bool cachedShelf, bool combinedShelf}) _read() => (\n"
    "    localReader: true,\n"
    "    cachedShelf: false,\n"
    "    combinedShelf: true,\n"
    "  );")

edit("lib/library_state.dart",
    "      final local = localReaderMode ?? _localReaderMode;\n"
    "      final combined = combinedShelf ?? _combinedShelf;",
    "      const local = true;\n"
    "      const combined = true;")

edit("lib/pages.dart", "  int _tab = 0;",
    "  // Start at 3D book shelf rather than discovery.\n  int _tab = 1;")

edit("android/app/build.gradle.kts",
    'applicationId = "org.mewx.wenku8_flutter.source_preview"',
    'applicationId = "com.c666249.arc_reader"')
edit("android/app/build.gradle.kts",
    'manifestPlaceholders["wenkuAppLabel"] = "轻小说文库 · 源码预览"',
    'manifestPlaceholders["wenkuAppLabel"] = "Arc Reader · 私人书库"')
edit("android/app/build.gradle.kts",
    '    buildTypes {\n        release {',
    '    if (!releaseKeyFile.isFile) error("Release signing requires android/key.properties")\n'
    '    buildTypes {\n        release {')
edit("android/app/build.gradle.kts",
    '            signingConfig = signingConfigs.getByName(\n'
    '                if (releaseKeyFile.isFile && !readerPreview) "distribution" else "debug"\n'
    '            )',
    '            signingConfig = signingConfigs.getByName("distribution")')

for permission in ("android.permission.INTERNET",
                   "android.permission.REQUEST_INSTALL_PACKAGES",
                   "android.permission.MANAGE_EXTERNAL_STORAGE"):
    edit("android/app/src/main/AndroidManifest.xml",
         f'    <uses-permission android:name="{permission}" />\n', "")

edit("pubspec.yaml",
    'description: "轻小说文库 Flutter 迁移版（Android 优先）。"',
    'description: "Arc Reader - free, local-only Android reading app."')
edit("pubspec.yaml", 'version: 0.5.6+2277', 'version: 1.0.0+1')
print("Arc Reader local-only overlay applied.")
