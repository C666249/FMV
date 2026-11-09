#!/usr/bin/env python3
"""Arc Reader 1.2.0 online catalog overlay on the pinned compatible GPL source.
Run after reader-local-v11/patch_reader.py. Does not alter stored files or DB.
"""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
overlay = Path(sys.argv[2]).resolve()

def swap(file, old, new):
    path = root / file
    content = path.read_text(encoding='utf-8')
    if content.count(old) != 1:
        raise RuntimeError(file + ': expected 1 anchor but got ' +
                           str(content.count(old)) + ' for ' + repr(old[:90]))
    path.write_text(content.replace(old, new, 1), encoding='utf-8')
    print('PATCH', file)

(root / 'lib/free_book_page.dart').write_bytes(
    (overlay / 'free_book_page.dart').read_bytes()
)
swap('lib/pages.dart', "import 'font_settings_page.dart';",
     "import 'font_settings_page.dart';\nimport 'free_book_page.dart';")
swap('lib/pages.dart',
     "            GlassIconButton(\n              key: const ValueKey('shelf-search-entry'),",
     """            if (repository is OfflineNovelRepository &&
                (repository as OfflineNovelRepository).local != null)
              GlassIconButton(
                key: const ValueKey('shelf-online-books'),
                icon: CupertinoIcons.globe,
                label: '在线免费书源',
                onPressed: () => pushNovelPage<void>(
                  context,
                  OpenBookPage(
                    books: (repository as OfflineNovelRepository).local!,
                    library: state,
                  ),
                  reduceMotion: state.reduceMotion,
                ),
              ),
            GlassIconButton(
              key: const ValueKey('shelf-search-entry'),""")
swap('lib/pages.dart',
     "              key: const ValueKey('shelf-search-entry'),\n"
     "              icon: CupertinoIcons.search,\n"
     "              label: '搜索书架',",
     "              key: const ValueKey('shelf-search-entry'),\n"
     "              icon: CupertinoIcons.search,\n"
     "              label: '搜索已导入的书籍',")
swap('lib/pages.dart',
     "    GlassDockItem(CupertinoIcons.person_crop_circle, '我的'),",
     "    GlassDockItem(CupertinoIcons.bookmark, '书房'),")

file = root / 'lib/my_page.dart'
content = file.read_text(encoding='utf-8')
begin = "              AnimatedBuilder(\n                animation: Listenable.merge([\n                  features?.account"
ending = "              ActiveListenableBuilder(\n                listenable: state.bookmarkChanges,"
assert content.count(begin) == 1 and content.count(ending) == 1
a = content.index(begin)
b = content.index(ending,a)
content = content[:a] + content[b:]
content = content.replace("    final features = WenkuFeaturesScope.maybeOf(context);\n", "")
content = content.replace("import 'wenku_features.dart';\n", "")
content = content.replace("ArchiveMasthead(title: '我的', code: '04 / PERSONAL ARCHIVE')",
                          "ArchiveMasthead(title: '书房', code: '04 / PRIVATE LIBRARY')")
assert "'登录文库账号'" not in content and "'my-account'" not in content
file.write_text(content, encoding='utf-8')
print('PATCH my_page.dart: removed disabled account card entirely')

swap('android/app/src/main/AndroidManifest.xml',
     '    <uses-permission android:name="android.permission.WAKE_LOCK" />',
     '    <uses-permission android:name="android.permission.INTERNET" />\n'
     '    <uses-permission android:name="android.permission.WAKE_LOCK" />')
swap('pubspec.yaml', 'version: 1.1.0+2', 'version: 1.2.0+3')

manifest = (root / 'android/app/src/main/AndroidManifest.xml').read_text()
assert 'android.permission.INTERNET' in manifest
assert 'android.permission.MANAGE_EXTERNAL_STORAGE' in manifest
assert 'com.c666249.arc_reader' in (root / 'android/app/build.gradle.kts').read_text()
print('Arc Reader 1.2.0 patch applied. Package + reading DB preserved.')
