#!/usr/bin/env python3
"""Arc Reader 1.1.0 changes on pinned GPL-3.0 Wenku8 Flutter compatible source.
Strict source matching prevents accidental unsafe upgrades on changed upstream.
"""
from pathlib import Path
import sys
ROOT = Path(sys.argv[1]).resolve()

def replace(file, old, new):
    path = ROOT / file
    text = path.read_text(encoding='utf-8')
    if text.count(old) != 1:
        raise RuntimeError(f"{file}: expected one anchor, found {text.count(old)}: {old[:95]!r}")
    path.write_text(text.replace(old, new, 1), encoding='utf-8')
    print("PATCH:", file, "OK")

replace("lib/main.dart",
    "import 'library_state.dart';",
    "import 'library_state.dart';\nimport 'reader_preferences.dart';")
replace("lib/main.dart",
    "  final state = await LibraryState.load();",
    """  final state = await LibraryState.load();
  // Keep legacy reading positions, imported files and customized preferences.
  // Only apply the visual reading preset once, and only if the reader has
  // never stored its own preferences.
  final arcPreferences = await SharedPreferences.getInstance();
  if (arcPreferences.getBool('arcReader11Setup') != true) {
    await state.setNavigationMode(localReaderMode: true, combinedShelf: true);
    if (!arcPreferences.containsKey('readerPreferences')) {
      await state.setReaderPreferences(
        const ReaderPreferences(
          paper: ReaderPaper.milk,
          mode: ReaderMode.paged,
          pageEffect: ReaderPageEffect.paper,
          tapPaging: true,
          indent: true,
          justify: true,
        ),
      );
    }
    await arcPreferences.setBool('arcReader11Setup', true);
  } else {
    await state.setNavigationMode(localReaderMode: true, combinedShelf: true);
  }""")
replace("lib/main.dart",
    "  final account = defaultTargetPlatform == TargetPlatform.android\n      ? WenkuAccount()\n      : null;",
    "  // Offline personal reader: no Wenku credentials or paid accounts.\n  final WenkuAccount? account = null;")
replace("lib/main.dart",
    "      updates: defaultTargetPlatform == TargetPlatform.android\n          ? AppUpdates(preferences: await SharedPreferences.getInstance())\n          : null,",
    "      updates: null,")
replace("lib/home_navigation.dart",
    "    localReader: preferences.localReaderMode,\n    cachedShelf: preferences.adaptWhenOffline && (network?.offline ?? false),\n    combinedShelf: preferences.combinedShelf,",
    "    localReader: true,\n    cachedShelf: false,\n    combinedShelf: true,")
replace("lib/archive_scroll_simulation.dart",
    "  static const _dragRate = 4.4;\n  static const _omega = 12.0;",
    "  // Slightly longer free glide, quicker but critically damped final detent.\n  static const _dragRate = 4.0;\n  static const _omega = 13.0;")
old_import = """  @override
  Widget build(BuildContext context) => AnimatedBuilder(
    animation: importer,
    builder: (context, _) => GlassMenuAnchor(
      child: Builder(
        builder: (anchor) => GlassIconButton(
          key: const ValueKey('shelf-import-book'),
          icon: CupertinoIcons.plus,
          label: switch (importer.progress) {
            final progress? => '正在导入 ${progress.$1} / ${progress.$2} 本',
            _ => importer.busy ? '正在导入书籍' : '导入书籍',
          },
          onPressed: importer.busy
              ? null
              : () => importer.showMenu(
                  anchor,
                  management: widget.onManage != null,
                  onManage: widget.onManage,
                ),
        ),
      ),
    ),
  );
}"""
new_import = """  @override
  Widget build(BuildContext context) => AnimatedBuilder(
    animation: importer,
    builder: (context, _) => Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        // A single tap goes straight to Android's multi-file picker.
        GlassIconButton(
          key: const ValueKey('shelf-import-book'),
          icon: CupertinoIcons.plus,
          label: switch (importer.progress) {
            final progress? => '正在导入 ${progress.$1} / ${progress.$2} 本',
            _ => importer.busy ? '正在导入书籍' : '快速导入书籍',
          },
          onPressed: importer.busy ? null : () => importer.run(context),
        ),
        // Advanced import/scan, cloud folders, classification and sync remain
        // available, but no longer slow down the common local import path.
        GlassMenuAnchor(
          child: Builder(
            builder: (anchor) => GlassIconButton(
              key: const ValueKey('shelf-import-more'),
              icon: CupertinoIcons.ellipsis,
              label: '更多导入和书籍管理方式',
              onPressed: importer.busy
                  ? null
                  : () => importer.showMenu(
                      anchor,
                      management: widget.onManage != null,
                      onManage: widget.onManage,
                    ),
            ),
          ),
        ),
      ],
    ),
  );
}"""
replace("lib/local_book_importer.dart",old_import,new_import)
replace("lib/pages.dart",
    "'缓存正文或导入本地书籍后即可在这里阅读'",
    "'点击右上角 ＋，选择 EPUB / TXT 书籍即可阅读'")
replace("lib/pages.dart",
    "'收藏、缓存或点击右上角 ＋ 导入书籍'",
    "'点击右上角 ＋，将你喜欢的书放进私人书架'")
replace("android/app/build.gradle.kts",
    'applicationId = "org.mewx.wenku8_flutter"',
    'applicationId = "com.c666249.arc_reader"')
replace("android/app/build.gradle.kts",
    'manifestPlaceholders["wenkuAppLabel"] = "轻小说文库"',
    'manifestPlaceholders["wenkuAppLabel"] = "Arc Reader · 私人书库"')
replace("android/app/src/main/AndroidManifest.xml",
    '    <uses-permission android:name="android.permission.INTERNET" />\n',
    '')
replace("android/app/src/main/AndroidManifest.xml",
    '    <uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />\n',
    '')
# All-files is explicitly used by the built-in optional scan-all action.
# The normal SAF multi-file chooser does not need this permission.
# Keep the declaration so MagicOS can actually enable the displayed toggle.
replace("pubspec.yaml","version: 0.4.1+88","version: 1.1.0+2")
manifest = (ROOT / "android/app/src/main/AndroidManifest.xml").read_text()
assert 'android.permission.MANAGE_EXTERNAL_STORAGE' in manifest
assert 'android.permission.INTERNET' not in manifest
print("Arc Reader 1.1.0 source patch complete.")
