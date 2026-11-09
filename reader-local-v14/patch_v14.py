#!/usr/bin/env python3
"""Arc Reader 1.4.0 overlay. Apply after v1.1, v1.2 and v1.3.
Preserve applicationId, signing line, user preferences and reading positions.
"""
from pathlib import Path
import sys
root = Path(sys.argv[1]).resolve()
overlay = Path(sys.argv[2]).resolve()

def swap(path, before, after):
    target = root / path
    data = target.read_text(encoding='utf-8')
    if data.count(before) != 1:
        raise RuntimeError(f"{path}: expected one patch anchor, found {data.count(before)}: {before[:95]!r}")
    target.write_text(data.replace(before, after, 1), encoding='utf-8')
    print("PATCHED", path)

for name in ('reading_stats.dart', 'reading_dashboard.dart', 'multi_source_page.dart'):
    (root / 'lib' / name).write_bytes((overlay / name).read_bytes())
swap('lib/main.dart',
     "import 'library_state.dart';",
     "import 'library_state.dart';\nimport 'reading_stats.dart';")
swap('lib/main.dart',
     "  final state = await LibraryState.load();",
     "  final state = await LibraryState.load();\n  await ArcReadingStats.instance.load();")
swap('lib/pages.dart',
     "import 'font_settings_page.dart';",
     "import 'font_settings_page.dart';\nimport 'reading_stats.dart';\nimport 'multi_source_page.dart';")
swap('lib/pages.dart',
     "    GlassDockItem(CupertinoIcons.bookmark, '书房'),",
     "    GlassDockItem(CupertinoIcons.person_crop_circle, '我的'),")
swap('lib/pages.dart',
     """                  OpenBookPage(
                    books: (repository as OfflineNovelRepository).local!,
                    library: state,
                  ),""",
     """                  ArcMultiSourcePage(
                    books: (repository as OfflineNovelRepository).local!,
                    library: state,
                    wenku: (repository as OfflineNovelRepository).remote,
                    onOpenWenku: (pageContext, novel) {
                      openDetail(pageContext, novel, state, repository);
                    },
                  ),""")
swap('lib/pages.dart',
     "class _ReaderPageState extends State<ReaderPage>\n    with TickerProviderStateMixin, WidgetsBindingObserver {",
     """class _ReaderPageState extends State<ReaderPage>
    with TickerProviderStateMixin, WidgetsBindingObserver {
  late final ArcReaderSession _arcTime = ArcReaderSession(
    isReadable: () {
      if (!mounted || !_ready) return false;
      final lifecycle = WidgetsBinding.instance.lifecycleState;
      if (lifecycle != null && lifecycle != AppLifecycleState.resumed) return false;
      return ModalRoute.of(context)?.isCurrent != false;
    },
  );""")
swap('lib/pages.dart',
     "    WidgetsBinding.instance.addObserver(this);\n    final saved =",
     "    WidgetsBinding.instance.addObserver(this);\n    _arcTime.start();\n    final saved =")
swap('lib/pages.dart',
     "  void dispose() {\n    widget.state.illustrationChanges.removeListener(_illustrationLayoutChanged);",
     "  void dispose() {\n    _arcTime.stop();\n    widget.state.illustrationChanges.removeListener(_illustrationLayoutChanged);")
swap('lib/pages.dart',
     "    if (state == AppLifecycleState.inactive ||\n        state == AppLifecycleState.paused) {",
     "    if (state == AppLifecycleState.inactive ||\n        state == AppLifecycleState.paused) {")
swap('lib/my_page.dart',
     "import 'library_state.dart';",
     "import 'library_state.dart';\nimport 'reading_dashboard.dart';")
swap('lib/my_page.dart',
     "ArchiveMasthead(title: '书房', code: '04 / PRIVATE LIBRARY')",
     "ArchiveMasthead(title: '我的', code: '04 / PERSONAL READING')")
swap('lib/my_page.dart',
     "    return GlassHeaderLayout(\\n      showHeader: showHeader,",
     "    return ArcReturnJelly(child: GlassHeaderLayout(\\n      showHeader: showHeader,")
swap('lib/my_page.dart',
     "      ),\\n    );\\n  }\\n}",
     "      ),\\n    ));\\n  }\\n}")
swap('lib/my_page.dart',
     """            children: [
              ActiveListenableBuilder(
                listenable: state.bookmarkChanges,""",
     """            children: [
              // Private statistics follow the original design language.
              // No account, registration, points or background trackers.
              ArcReadingDashboard(state: state, repository: repository),
              const SizedBox(height: 24),
              ActiveListenableBuilder(
                listenable: state.bookmarkChanges,""")
swap('lib/app_ui.dart',
     "      : NovelMotion.exit;\n}",
     "      : NovelMotion.enter;\n}")
swap('pubspec.yaml',
     "version: 1.3.0+4",
     "version: 1.4.0+5")
swap('pubspec.yaml',
     "  path_provider: ^2.1.6",
     "  path_provider: ^2.1.6\n  url_launcher: ^6.3.2")
pubspec = (root / 'pubspec.yaml').read_text()
assert 'version: 1.4.0+5' in pubspec
assert 'url_launcher: ^6.3.2' in pubspec
my = (root / 'lib/my_page.dart').read_text()
assert '登录文库账号' not in my and "ArcReadingDashboard(" in my
assert 'com.c666249.arc_reader' in (root / 'android/app/build.gradle.kts').read_text()
print("Arc Reader v1.4.0 overlays applied.")
