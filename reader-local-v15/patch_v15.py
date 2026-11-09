#!/usr/bin/env python3
"""Arc Reader v1.5.0: restore per-icon jelly, unify shelf add, usable ebook URLs,
and keep legitimate source fallback in a secondary action sheet.
Apply after 1.1 -> 1.2 -> 1.3 -> 1.4 overlays.
"""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
overlay = Path(sys.argv[2]).resolve()

def swap(filename, before, after):
    file = root / filename
    source = file.read_text(encoding='utf-8')
    count = source.count(before)
    if count != 1:
        raise RuntimeError(f"{filename}: expected unique anchor got {count}: {before[:90]!r}")
    file.write_text(source.replace(before, after, 1), encoding='utf-8')
    print('PATCH', filename)

# Keep the online reader as the same app, storing downloaded books in original DB.
(root/'lib/direct_file_import.dart').write_bytes(
    (overlay/'direct_file_import.dart').read_bytes())

# Reuse ONE existing springy glass menu as the add & manage entry.
source = root/'lib/local_book_importer.dart'
body = source.read_text(encoding='utf-8')
needle = "  @override\n  Widget build(BuildContext context) => AnimatedBuilder(\n    animation: importer,"
assert body.count(needle) == 1
before, _ = body.rsplit(needle, 1)
after = """  @override
  Widget build(BuildContext context) => AnimatedBuilder(
    animation: importer,
    builder: (context, _) => GlassMenuAnchor(
      child: Builder(
        builder: (anchor) => GlassIconButton(
          key: const ValueKey('shelf-import-book'),
          icon: CupertinoIcons.plus,
          label: switch (importer.progress) {
            final progress? => '正在导入 ${progress.$1} / ${progress.$2} 本',
            _ => importer.busy ? '正在导入书籍' : '导入与管理',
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
}
"""
source.write_text(before + after, encoding='utf-8')
assert "shelf-import-more" not in source.read_text()
print('PATCH local_book_importer.dart: one '+' button and original glass menu')

# Animate the icon GLYPH, not the page or glass background:
# Original NovelMotion.jelly clock is already provided to the entire header
# by HomeShell's ArchiveMotionScope and to the filter/view controls by the
# active tab's ArchiveMotionScope. Also respond to return route animation.
swap('lib/app_ui.dart',
"""            child: Icon(
              icon,
              size: 21,
              color:
                  color ??
                  (onPressed == null ? Theme.of(context).disabledColor : null),
            ),""",
"""            child: Builder(builder: (context) {
              final scope = ArchiveMotionScope.maybeOf(context);
              final tabClock = scope?.enabled == true ? scope!.animation : null;
              final returnClock = ModalRoute.of(context)?.secondaryAnimation;
              final glyph = Icon(
                icon,
                size: 21,
                color: color ??
                    (onPressed == null ? Theme.of(context).disabledColor : null),
              );
              if (MediaQuery.disableAnimationsOf(context) ||
                  (tabClock == null && returnClock == null)) return glyph;
              return AnimatedBuilder(
                animation: Listenable.merge([
                  if (tabClock != null) tabClock,
                  if (returnClock != null) returnClock,
                ]),
                child: glyph,
                builder: (context, child) {
                  final tabJelly = tabClock != null && tabClock.value < 1
                      ? NovelMotion.jelly(tabClock.value)
                      : 0.0;
                  final backJelly = returnClock != null &&
                          returnClock.status == AnimationStatus.reverse
                      ? NovelMotion.jelly(1 - returnClock.value)
                      : 0.0;
                  final jelly = tabJelly + backJelly * .8;
                  return Transform.translate(
                    offset: Offset(0, -2.8 * jelly),
                    child: Transform.rotate(
                      angle: .09 * jelly,
                      child: Transform.scale(
                        scale: 1 + .09 * jelly,
                        child: child,
                      ),
                    ),
                  );
                },
              );
            }),""")

swap('lib/multi_source_page.dart',
     "import 'app_ui.dart';",
     "import 'app_ui.dart';\nimport 'app_interactions.dart';\nimport 'direct_file_import.dart';")

# No fake URL-to-book import. The explicit URL importer only accepts a
# direct readable file and checks EPUB/TXT content before touching the library.
swap('lib/multi_source_page.dart',
     "  Future<void> _official(String site) async {",
     """  Future<void> _showSourceTools() async {
    final action = await showJellySheet<String>(
      context: context,
      reduceMotion: widget.library.reduceMotion,
      heightFactor: .68,
      builder: (sheet) => Material(
        type: MaterialType.transparency,
        child: Padding(
          padding: const EdgeInsets.all(18),
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            const Padding(
              padding: EdgeInsets.only(bottom: 14),
              child: Text('书源与导入', style: TextStyle(
                fontSize: 17, fontWeight: FontWeight.w700)),
            ),
            GlassMenuItem(
              label: 'EPUB / TXT 文件链接入库',
              onPressed: () => Navigator.pop(sheet, 'link'),
            ),
            const Divider(height: 18),
            for (final site in ['聚合书目', '起点', '纵横', '番茄', '七猫'])
              GlassMenuItem(
                label: '$site · 官方检索',
                onPressed: () => Navigator.pop(sheet, site),
              ),
          ]),
        ),
      ),
    );
    if (!mounted || action == null) return;
    if (action == 'link') {
      await pushNovelPage<bool>(
        context,
        ArcLinkImportPage(books: widget.books, library: widget.library),
        reduceMotion: widget.library.reduceMotion,
      );
    } else {
      await _official(action);
    }
  }

  Future<void> _official(String site) async {""")
swap('lib/multi_source_page.dart',
     """    final link=switch(site) {
      '起点' => Uri.https('www.qidian.com','/'),
      '纵横' => Uri.https('search.zongheng.com','/s'),
      _ => Uri.https('fanqienovel.com','/'),
    };""",
     """    final link=switch(site) {
      '聚合书目' => Uri.https('daosearch.io', '/search', {'q': value}),
      '起点' => Uri.https('www.qidian.com','/'),
      '纵横' => Uri.https('search.zongheng.com','/s'),
      '七猫' => Uri.https('www.qimao.com','/'),
      _ => Uri.https('fanqienovel.com','/'),
    };""")
swap('lib/multi_source_page.dart',
     "        appBar:AppBar(title:const Text('搜索'),centerTitle:false),",
     """        appBar:AppBar(
          title:const Text('搜索'),
          centerTitle:false,
          actions: [
            IconButton(
              key: const ValueKey('arc-source-tools'),
              tooltip:'书源与链接入库',
              icon:const Icon(CupertinoIcons.ellipsis),
              onPressed:_showSourceTools,
            ),
          ],
        ),""")

# Keep the user-visible results and the actual reader. Move fallback platform
# links out of the main surface into a compact, deliberate secondary action.
swap('lib/multi_source_page.dart',
"""            if(lastQuery!=null)
              Padding(padding:const EdgeInsets.fromLTRB(12,3,12,10),
                child:Row(children:[
                  Text('继续在',style:theme.textTheme.bodySmall?.copyWith(
                    color:colors.onSurfaceVariant)),
                  const SizedBox(width:7),
                  for(final site in ['起点','纵横','番茄'])
                    Expanded(child:Padding(
                      padding:const EdgeInsets.symmetric(horizontal:3),
                      child:TextButton(
                        onPressed:()=>_official(site),
                        child:Text(site,style:const TextStyle(fontSize:12)),
                      ))),
                  Text('搜索',style:theme.textTheme.bodySmall?.copyWith(
                    color:colors.onSurfaceVariant)),
                ])),""",
"""            if(lastQuery!=null && results.isEmpty && !searching)
              Padding(
                padding: const EdgeInsets.fromLTRB(12, 0, 12, 16),
                child: TextButton.icon(
                  onPressed: _showSourceTools,
                  icon: const Icon(CupertinoIcons.ellipsis_circle, size:18),
                  label: const Text('其他来源与文件入库'),
                ),
              ),""")

# Progressive real search: do not block the first useful result behind the
# slowest provider. Only show actual provider results, no fabricated books.
source = root/'lib/multi_source_page.dart'
text = source.read_text(encoding='utf-8')
start = "  Future<void> _search() async {"
end = "  bool _trustedEpub(Uri uri,_ArcSource source) {"
assert text.count(start)==1 and text.count(end)==1
a = text.index(start)
b = text.index(end,a)
new_search = """  List<_ArcResult> _sortResults(List<_ArcResult> books, String keyword) {
    final ranked = [...books]..sort((a, b) {
      final score = _rank(a,keyword).compareTo(_rank(b,keyword));
      if(score!=0) return score;
      if(a.epub!=b.epub) return a.epub?-1:1;
      if(a.novel!=null && b.novel==null) return -1;
      if(b.novel!=null && a.novel==null) return 1;
      return a.source.index.compareTo(b.source.index);
    });
    final seen = <String>{};
    return [
      for(final book in ranked)
        if(_rank(book,keyword)<4 &&
           seen.add('${book.source.index}|${_plain(book.title)}|${_plain(book.author)}'))
          book,
    ];
  }

  Future<void> _search() async {
    final keyword = query.text.trim();
    if(keyword.isEmpty || searching || downloading!=null) return;
    final ticket = ++generation;
    setState(() {
      searching=true; lastQuery=keyword; message=null; results=const [];
    });
    final received = <_ArcResult>[];
    var failures = 0;
    try {
      final tasks = <Future<void>>[
        for(final source in _ArcSource.values)
          _find(source,keyword)
            .timeout(const Duration(seconds: 24))
            .then((items) {
              if(!mounted || ticket!=generation) return;
              received.addAll(items);
              setState(() {
                results = _sortResults(received,keyword);
                message=null;
              });
            })
            .catchError((Object _) { failures++; }),
      ];
      await Future.wait(tasks);
      if(!mounted || ticket!=generation) return;
      setState(() {
        results = _sortResults(received,keyword);
        message = results.isEmpty
          ? '未找到可直接阅读或下载的匹配作品'
          : failures>0 ? '部分书源暂不可用，已显示可用结果' : null;
      });
    } catch (_) {
      if(mounted && ticket==generation) setState(() =>
        message='书源暂不可用，可尝试文件直链入库');
    } finally {
      if(mounted && ticket==generation) setState(() => searching=false);
    }
  }

"""
source.write_text(text[:a] + new_search + text[b:], encoding='utf-8')
print('PATCH multi_source_page.dart: progressive search and native-book priority')

swap('pubspec.yaml', 'version: 1.4.0+5', 'version: 1.5.0+6')
assert "shelf-import-more" not in (root/'lib/local_book_importer.dart').read_text()
assert "NovelMotion.jelly(tabClock.value)" in (root/'lib/app_ui.dart').read_text()
assert "ArcLinkImportPage" in (root/'lib/multi_source_page.dart').read_text()
assert 'applicationId = "com.c666249.arc_reader"' in (root/'android/app/build.gradle.kts').read_text()
print('Arc Reader v1.5.0 overlay complete. Same package; reading data preserved.')
