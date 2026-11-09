#!/usr/bin/env python3
"""Arc Reader v1.6 - online EPUB catalog + OPDS + safe Legado subset + queue."""
from pathlib import Path
import sys

root=Path(sys.argv[1]).resolve()
overlay=Path(sys.argv[2]).resolve()

def swap(file,before,after):
    p=root/file
    original=p.read_text(encoding='utf8')
    n=original.count(before)
    if n!=1: raise RuntimeError(f"{file}: found {n} expected exactly one: {before[:130]!r}")
    p.write_text(original.replace(before,after,1),encoding='utf8')
    print('PATCH',file)

for name in ('arc_sources.dart','arc_chapter_downloads.dart','arc_opds.dart'):
    (root/'lib'/name).write_bytes((overlay/name).read_bytes())
(root/'assets/arc_catalog_wenshuoge.json').write_bytes(
    (overlay/'catalog_wenshuoge.json').read_bytes())

swap('pubspec.yaml','version: 1.5.0+6','version: 1.6.0+7')
swap('pubspec.yaml','  url_launcher: ^6.3.2',
     '  url_launcher: ^6.3.2\n  file_picker: 10.3.10')
swap('pubspec.yaml','    - assets/branding/app-icon.png',
     '    - assets/branding/app-icon.png\n    - assets/arc_catalog_wenshuoge.json')

swap('lib/multi_source_page.dart',
     "import 'app_ui.dart';",
     """import 'app_ui.dart';
import 'arc_sources.dart';
import 'arc_chapter_downloads.dart';
import 'arc_opds.dart';
import 'app_interactions.dart';""")
swap('lib/multi_source_page.dart',
     "enum _ArcSource { wenku, wikisource, gutenberg, google, openLibrary }",
     "enum _ArcSource { wenku, wikisource, gutenberg, wenshuoge, opds, legado, google, openLibrary }")
swap('lib/multi_source_page.dart',
     "    _ArcSource.gutenberg => '古登堡',",
     """    _ArcSource.gutenberg => '古登堡',
    _ArcSource.wenshuoge => '文硕阁',
    _ArcSource.opds => 'OPDS',
    _ArcSource.legado => '自定义',""")
swap('lib/multi_source_page.dart',
     """  const _ArcResult(this.title, this.author, this.source,
      {this.url, this.novel, this.epub = false});""",
     """  const _ArcResult(this.title, this.author, this.source,
      {this.url, this.novel, this.epub = false, this.rule});""")
swap('lib/multi_source_page.dart',
     "  final Novel? novel;\n  final bool epub;",
     "  final Novel? novel;\n  final ArcRuleBook? rule;\n  final bool epub;")

swap('lib/multi_source_page.dart',
     "  List<_ArcResult> results = const [];",
     """  List<_ArcResult> results = const [];
  String sourceFilter = '全部';
  String _sourceLabel(_ArcResult book) =>
      book.rule?.source.name ?? book.source.label;
  static Future<List<dynamic>>? _wenshuoge;
  Future<List<dynamic>> _indexWenshuoge() => _wenshuoge ??=
      rootBundle.loadString('assets/arc_catalog_wenshuoge.json')
      .then((text) => jsonDecode(text) as List<dynamic>);""")

swap('lib/multi_source_page.dart',
     "    switch(source) {\n      case _ArcSource.wenku:",
     """    switch(source) {
      case _ArcSource.legado:
        // Custom rules are queried as separate source-specific futures.
        return const [];
      case _ArcSource.wenku:""")

swap('lib/multi_source_page.dart',
     "      case _ArcSource.google:",
     """      case _ArcSource.wenshuoge:
        final index = await _indexWenshuoge();
        final found = <_ArcResult>[];
        final seen = <String>{};
        for (final row in index) {
          if (row is! List || row.length < 2) continue;
          final id = row[0];
          final title = row[1];
          if (id is! int || title is! String) continue;
          if (!_relevant(title, keyword)) continue;
          if (!seen.add(_plain(title))) continue;
          final url = Uri.https('raw.githubusercontent.com',
            '/zhpelo/wenshuoge/main/ebookfiles/$id/文硕阁_$title.epub');
          found.add(_ArcResult(title, '中文公版书目录', source,
            url:url, epub:true));
          if (found.length>=45) break;
        }
        return found;
      case _ArcSource.opds:
        final books=await ArcOpdsCatalog.search(keyword);
        return [
          for(final b in books)
            if (_relevant(b.title,keyword) ||
                _relevant(b.author,keyword))
              _ArcResult(b.title,b.author,source,
                url:b.url,epub:true),
        ];
      case _ArcSource.google:""")

swap('lib/multi_source_page.dart',
     "    final ticket = ++generation;",
     "    await ArcSourceRegistry.instance.load();\n    final ticket = ++generation;")

swap('lib/multi_source_page.dart',
     """        for(final source in _ArcSource.values)
          _find(source,keyword)""",
     """        for(final source in _ArcSource.values)
          if (source != _ArcSource.legado)
          _find(source,keyword)""")

swap('lib/multi_source_page.dart',
     """            .catchError((Object _) { failures++; }),
      ];
      await Future.wait(tasks);""",
     """            .catchError((Object _) { failures++; }),
        for (final config in ArcSourceRegistry.instance.sources)
          if (config.enabled && config.compatible)
            ArcLegadoLite(config).search(keyword)
              .timeout(const Duration(seconds:24))
              .then((books) {
                if (!mounted || ticket!=generation) return;
                received.addAll([
                  for (final book in books)
                    if (_relevant(book.title,keyword) ||
                        _relevant(book.author,keyword))
                      _ArcResult(book.title,book.author,_ArcSource.legado,
                        rule:book),
                ]);
                setState(() => results=_sortResults(received,keyword));
              }).catchError((Object _) {failures++;}),
      ];
      await Future.wait(tasks);""")

swap('lib/multi_source_page.dart',
     """      _ArcSource.gutenberg => uri.host == 'www.gutenberg.org' ||
        uri.host == 'gutenberg.org',
      _ => false,""",
     """      _ArcSource.gutenberg => uri.host == 'www.gutenberg.org' ||
        uri.host == 'gutenberg.org',
      _ArcSource.opds => uri.host == 'www.gutenberg.org' ||
        uri.host == 'gutenberg.org',
      _ArcSource.wenshuoge =>
        uri.host == 'raw.githubusercontent.com' &&
        uri.path.startsWith('/zhpelo/wenshuoge/main/ebookfiles/') &&
        uri.path.endsWith('.epub'),
      _ => false,""")

swap('lib/multi_source_page.dart',
     """    if(book.epub){await _download(book);return;}
    if(book.novel case final novel?) {""",
     """    if(book.epub){await _download(book);return;}
    if(book.rule case final rule?) {
      await pushNovelPage<void>(
        context,
        ArcRuleBookPage(book:rule, books:widget.books,
          library:widget.library),
        reduceMotion:widget.library.reduceMotion,
      );
      return;
    }
    if(book.novel case final novel?) {""")

swap('lib/multi_source_page.dart',
     """            GlassMenuItem(
              label: 'EPUB / TXT 文件链接入库',""",
     """            GlassMenuItem(
              label: '书源管理 · Legado JSON',
              onPressed: () => Navigator.pop(sheet, 'sources'),
            ),
            GlassMenuItem(
              label: '下载管理 · 断点续传',
              onPressed: () => Navigator.pop(sheet, 'downloads'),
            ),
            GlassMenuItem(
              label: 'EPUB / TXT 文件链接入库',""")

swap('lib/multi_source_page.dart',
     """    if (action == 'link') {
      await pushNovelPage<bool>(""",
     """    if (action == 'sources') {
      await pushNovelPage<void>(
        context,
        const ArcSourceManagerPage(),
        reduceMotion:widget.library.reduceMotion,
      );
    } else if (action == 'downloads') {
      await pushNovelPage<void>(
        context,
        ArcChapterDownloadPage(
          books:widget.books,library:widget.library),
        reduceMotion:widget.library.reduceMotion,
      );
    } else if (action == 'link') {
      await pushNovelPage<bool>(""")

swap('lib/multi_source_page.dart',
     "    final theme=Theme.of(context), colors=theme.colorScheme;",
     """    final theme=Theme.of(context), colors=theme.colorScheme;
    final displayed = results.where((book)=>
      sourceFilter=='全部' || _sourceLabel(book)==sourceFilter).toList();""")

swap('lib/multi_source_page.dart',
     """          actions: [
            IconButton(
              key: const ValueKey('arc-source-tools'),""",
     """          actions: [
            PopupMenuButton<String>(
              key: const ValueKey('arc-source-filter'),
              tooltip:'筛选书源',
              icon:const Icon(CupertinoIcons.line_horizontal_3_decrease),
              onSelected:(value)=>setState(()=>sourceFilter=value),
              itemBuilder:(_)=>[
                for(final name in <String>{
                  '全部',
                  for(final source in _ArcSource.values)
                    if(source != _ArcSource.legado)source.label,
                  for(final cfg in ArcSourceRegistry.instance.sources)
                    if(cfg.enabled && cfg.compatible)cfg.name,
                })
                  PopupMenuItem(value:name,child:Text(name)),
              ],
            ),
            IconButton(
              key: const ValueKey('arc-source-tools'),""")

swap('lib/multi_source_page.dart',
     "            Expanded(child:results.isEmpty",
     "            Expanded(child:displayed.isEmpty")
swap('lib/multi_source_page.dart',
     "                 itemCount:results.length,",
     "                 itemCount:displayed.length,")
swap('lib/multi_source_page.dart',
     "                   final book=results[index];",
     "                   final book=displayed[index];")
swap('lib/multi_source_page.dart',
     """                                     book.source.label].join(' · '),""",
     """                                     _sourceLabel(book)].join(' · '),""")
swap('lib/multi_source_page.dart',
     """                           Text(book.epub?'入库':book.novel!=null?'阅读':'查看',""",
     """                           Text(book.epub?'入库':book.novel!=null || book.rule!=null?'阅读':'查看',""")

assert "ArcSourceRegistry.instance.load()" in (root/'lib/multi_source_page.dart').read_text()
assert "assets/arc_catalog_wenshuoge.json" in (root/'pubspec.yaml').read_text()
assert "version: 1.6.0+7" in (root/'pubspec.yaml').read_text()
print('Arc Reader v1.6 overlay: source catalog, rule subset and queue integrated')
