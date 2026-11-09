import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:flutter/material.dart';
import 'package:path_provider/path_provider.dart';
import 'library_state.dart';
import 'local_books.dart';

enum OpenBookSource { wikisource, gutenberg }

class OpenBookHit {
  const OpenBookHit(this.title, this.author, this.url, this.source);
  final String title, author;
  final Uri url;
  final OpenBookSource source;
}

/// User-initiated open-license/public-domain ebook search and EPUB importing.
/// Every download is bound to a supported provider and verified as ZIP/EPUB.
class OpenBookPage extends StatefulWidget {
  const OpenBookPage({super.key, required this.books, required this.library});
  final LocalBookStore books;
  final LibraryState library;
  @override
  State<OpenBookPage> createState() => _OpenBookPageState();
}
class _OpenBookPageState extends State<OpenBookPage> {
  final query = TextEditingController();
  final searchFocus = FocusNode(debugLabel: 'arc-animated-book-search');
  bool searchPanelOpen = false;

  void openSearchPanel() {
    if (searching || downloading != null || searchPanelOpen) return;
    setState(() => searchPanelOpen = true);
    Future<void>.delayed(const Duration(milliseconds: 280), () {
      if (mounted && searchPanelOpen) searchFocus.requestFocus();
    });
  }

  void closeSearchPanel({bool submit = false}) {
    searchFocus.unfocus();
    if (searchPanelOpen) setState(() => searchPanelOpen = false);
    if (submit) unawaited(search());
  }

  String normalizeTitle(String text) => text.toLowerCase().replaceAll(
    RegExp(r'[\s《》〈〉【】（）“”"‘’·:：，,。.!！?？—_]'), '');

  bool titleMatches(String title, String keyword) {
    final normalized = normalizeTitle(title);
    final wanted = normalizeTitle(keyword);
    return wanted.isNotEmpty && normalized.contains(wanted);
  }

  int titleScore(String title, String keyword) {
    final normalized = normalizeTitle(title);
    final wanted = normalizeTitle(keyword);
    if (normalized == wanted) return 0;
    if (normalized.startsWith(wanted)) return 1;
    return 2;
  }

  OpenBookSource source = OpenBookSource.wikisource;
  List<OpenBookHit> hits = const [];
  String? message, downloading;
  int percent = 0, generation = 0;
  bool searching = false;

  @override
  void dispose() { generation++; query.dispose(); searchFocus.dispose(); super.dispose(); }

  bool trusted(Uri url, OpenBookSource provider) {
    if (url.scheme != 'https' || url.userInfo.isNotEmpty) return false;
    return provider == OpenBookSource.wikisource
      ? url.host == 'ws-export.wmcloud.org'
      : url.host == 'www.gutenberg.org' || url.host == 'gutenberg.org';
  }

  Future<Map> catalog(Uri url) async {
    if (url.scheme != 'https') throw const FormatException('只支持 HTTPS 书源');
    final client = HttpClient()..connectionTimeout = const Duration(seconds: 12);
    try {
      final request = await client.getUrl(url).timeout(const Duration(seconds: 16));
      request.headers.set(HttpHeaders.userAgentHeader, 'ArcReader/1.3 personal reader');
      final response = await request.close().timeout(const Duration(seconds: 30));
      if (response.statusCode != 200) throw HttpException('检索 HTTP ' + response.statusCode.toString());
      if (response.contentLength > 1024 * 1024) throw const FormatException('书源响应过大');
      final bytes = <int>[];
      await for (final part in response.timeout(const Duration(seconds: 25))) {
        bytes.addAll(part);
        if (bytes.length > 1024 * 1024) throw const FormatException('书源响应过大');
      }
      return jsonDecode(utf8.decode(bytes)) as Map;
    } finally { client.close(force: true); }
  }

  Future<List<OpenBookHit>> fetchBooks(String keyword, OpenBookSource provider) async {
    if (provider == OpenBookSource.wikisource) {
      final doc = await catalog(Uri.https('zh.wikisource.org', '/w/api.php', {
        'action':'query','list':'search','srsearch':keyword,'srnamespace':'0','srwhat':'title',
        'srlimit':'40','format':'json','formatversion':'2',
      }));
      final found = (doc['query'] as Map?)?['search'];
      if (found is! List) throw const FormatException('维基文库响应格式异常');
      final matches = <OpenBookHit>[];
      for (final e in found) {
        if (e is! Map || e['title'] is! String) continue;
        final title = e['title'] as String;
        if (!titleMatches(title, keyword)) continue;
        matches.add(OpenBookHit(
          title, '中文维基文库 · 开放文献',
          Uri.https('ws-export.wmcloud.org', '/', {
            'lang':'zh','page': title,'format':'epub-3','credits':'0',
          }), provider,
        ));
      }
      matches.sort((a, b) {
        final rank = titleScore(a.title, keyword).compareTo(
          titleScore(b.title, keyword));
        return rank != 0 ? rank : a.title.length.compareTo(b.title.length);
      });
      return matches;
    }
    final doc = await catalog(Uri.https('gutendex.com','/books/',{
      'search':keyword, 'copyright':'false',
    }));
    final found = doc['results'];
    if (found is! List) throw const FormatException('古登堡书目格式异常');
    final result = <OpenBookHit>[];
    for (final e in found) {
      if (e is! Map || e['copyright'] == true || e['title'] is! String) continue;
      final formats = e['formats'];
      if (formats is! Map || formats['application/epub+zip'] is! String) continue;
      final link = Uri.tryParse(formats['application/epub+zip'] as String);
      if (link == null || !trusted(link, provider)) continue;
      final people = e['authors'];
      final authors = people is List
        ? people.whereType<Map>().map((a) => a['name']).whereType<String>().join(' / ')
        : '';
      result.add(OpenBookHit(e['title'] as String,
        authors.isEmpty ? '未知作者' : authors, link, provider));
    }
    result.sort((a, b) {
      int score(OpenBookHit book) {
        if (normalizeTitle(book.title) == normalizeTitle(keyword)) return 0;
        if (titleMatches(book.title, keyword)) return 1;
        if (titleMatches(book.author, keyword)) return 2;
        return 3;
      }
      return score(a).compareTo(score(b));
    });
    return result;
  }

  Future<void> search() async {
    if (searching || downloading != null) return;
    final keyword = query.text.trim();
    if (keyword.isEmpty) { setState(() => message = '请输入书名或作者'); return; }
    final token = ++generation;
    final chosen = source;
    setState(() { searching = true; hits = const []; message = null; });
    try {
      final data = await fetchBooks(keyword, chosen);
      if (!mounted || generation != token) return;
      setState(() {
        hits = data;
        if (data.isEmpty) {
          message = '没有找到与「$keyword」书名匹配的开放作品。此书源不是全网小说库，可换来源或返回书架导入已有文件。';
        }
      });
    } catch (e) {
      if (mounted && generation == token) setState(() => message =
        '检索失败：' + e.toString() + '。你仍可使用本地导入。');
    } finally {
      if (mounted && generation == token) setState(() => searching = false);
    }
  }

  Future<void> importBook(OpenBookHit hit) async {
    if (downloading != null || !trusted(hit.url, hit.source)) return;
    setState(() { downloading = hit.title; percent = 0; message = null; });
    final client = HttpClient()..connectionTimeout = const Duration(seconds: 15);
    File? temporary;
    try {
      final request = await client.getUrl(hit.url).timeout(const Duration(seconds: 25));
      request.headers.set(HttpHeaders.userAgentHeader, 'ArcReader/1.3 personal reader');
      final response = await request.close().timeout(const Duration(seconds: 50));
      if (response.statusCode != 200) throw HttpException('下载 HTTP ' + response.statusCode.toString());
      const maxBytes = 120 * 1024 * 1024;
      if (response.contentLength > maxBytes) throw const FormatException('书籍超过 120MB 下载上限');
      final folder = await getTemporaryDirectory();
      temporary = File(folder.path + '/arc-open-' +
        DateTime.now().microsecondsSinceEpoch.toString() + '.epub');
      final sink = temporary.openWrite();
      var received = 0;
      try {
        await for (final part in response.timeout(const Duration(seconds: 60))) {
          received += part.length;
          if (received > maxBytes) throw const FormatException('书籍超过 120MB 下载上限');
          sink.add(part);
          final length = response.contentLength;
          if (mounted && length > 0) {
            final now = (received * 100 ~/ length).clamp(0, 99);
            if (now != percent) setState(() => percent = now);
          }
        }
        await sink.flush();
      } finally { await sink.close(); }
      final bytes = await temporary.openRead(0, 4).fold<List<int>>(
        <int>[], (value, chunk) => value..addAll(chunk));
      if (bytes.length != 4 || bytes[0] != 0x50 || bytes[1] != 0x4b ||
          bytes[2] != 0x03 || bytes[3] != 0x04) {
        throw const FormatException('书源未返回 EPUB，请尝试选择作品首页');
      }
      final clean = hit.title.replaceAll(RegExp(r'[\/:*?"<>|]'), '_');
      final fileName = (clean.length > 90 ? clean.substring(0,90) : clean) + '.epub';
      final novel = await widget.books.importFile(fileName, temporary.path);
      await widget.library.setLocalBookHidden(novel.id, false);
      if (mounted) {
        setState(() => percent = 100);
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(
          content: const Text('已导入本地书架，可离线阅读'),
          action: SnackBarAction(label: '返回书架', onPressed: () {
            if (mounted) Navigator.of(context).pop();
          }),
        ));
      }
    } catch (e) {
      if (mounted) setState(() => message = '导入失败：' + e.toString());
    } finally {
      try { if (temporary != null && await temporary.exists()) await temporary.delete(); } catch (_) {}
      client.close(force: true);
      if (mounted) setState(() => downloading = null);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.colorScheme;
    return Scaffold(
      appBar: AppBar(title: const Text('免费书源'), centerTitle: false),
      body: SafeArea(child: Stack(children: [
        Column(children: [
        Padding(padding: const EdgeInsets.fromLTRB(20, 12, 20, 8),
          child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Text('查找书籍 · 一键入库',
              style: theme.textTheme.titleLarge?.copyWith(fontWeight: FontWeight.w700)),
            const SizedBox(height: 6),
            Text('无需登录、会员或付费。下载后可永久离线阅读。',
              style: theme.textTheme.bodySmall?.copyWith(color: colors.onSurfaceVariant)),
            const SizedBox(height: 16),
            Material(
              color: colors.surfaceContainerLow,
              borderRadius: BorderRadius.circular(19),
              child: InkWell(
                key: const ValueKey('animated-search-open'),
                borderRadius: BorderRadius.circular(19),
                onTap: openSearchPanel,
                child: Container(
                  height: 62,
                  padding: const EdgeInsets.symmetric(horizontal: 18),
                  child: Row(children: [
                    const Icon(Icons.search_rounded, size: 25),
                    const SizedBox(width: 14),
                    Expanded(child: Text(
                      query.text.isEmpty ? '搜索书名、作者' : query.text,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.titleMedium?.copyWith(
                        color: query.text.isEmpty ? colors.onSurfaceVariant : colors.onSurface,
                      ),
                    )),
                    const Icon(Icons.arrow_forward_rounded, size: 23),
                  ]),
                ),
              ),
            ),
            const SizedBox(height: 10),
            Wrap(spacing: 8, children: [
              ChoiceChip(label: const Text('中文维基文库'),
                selected: source == OpenBookSource.wikisource,
                onSelected: searching || downloading != null ? null : (_) {
                  setState(() { source = OpenBookSource.wikisource; hits = const []; message = null; });
                }),
              ChoiceChip(label: const Text('古登堡（英文经典）'),
                selected: source == OpenBookSource.gutenberg,
                onSelected: searching || downloading != null ? null : (_) {
                  setState(() { source = OpenBookSource.gutenberg; hits = const []; message = null; });
                }),
            ]),
          ])),
        if (searching) const LinearProgressIndicator(minHeight: 2),
        if (message != null)
          Padding(padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 9),
            child: Text(message!, style: theme.textTheme.bodySmall)),
        Expanded(child: hits.isEmpty
          ? Center(child: Padding(padding: const EdgeInsets.symmetric(horizontal: 28),
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              Icon(Icons.auto_stories_rounded, size: 60, color: colors.primary),
              const SizedBox(height: 18),
              Text('发现一本好书', style: theme.textTheme.titleLarge),
              const SizedBox(height: 10),
              Text('中文可试「红楼梦」「论语」，英文可试「Pride and Prejudice」。部分文库章节不支持完整 EPUB 导出。',
                textAlign: TextAlign.center,
                style: theme.textTheme.bodyMedium?.copyWith(color: colors.onSurfaceVariant)),
              const SizedBox(height: 16),
              TextButton.icon(onPressed: () => Navigator.of(context).pop(),
                icon: const Icon(Icons.folder_open_rounded),
                label: const Text('返回书架 · 本地文件导入')),
            ])))
          : ListView.separated(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 30),
            itemCount: hits.length,
            separatorBuilder: (_, _) => const SizedBox(height: 7),
            itemBuilder: (context, index) {
              final hit = hits[index];
              final isActive = downloading == hit.title;
              return Card(
                color: colors.surfaceContainerLow, elevation: 0,
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
                child: Padding(padding: const EdgeInsets.all(12),
                  child: Row(children: [
                    Container(width: 46, height: 62,
                      decoration: BoxDecoration(
                        color: colors.primaryContainer,
                        borderRadius: BorderRadius.circular(9)),
                      child: Icon(Icons.menu_book_rounded, color: colors.onPrimaryContainer)),
                    const SizedBox(width: 12),
                    Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(hit.title, maxLines: 2, overflow: TextOverflow.ellipsis,
                          style: theme.textTheme.titleSmall?.copyWith(fontWeight: FontWeight.w700)),
                        const SizedBox(height: 6),
                        Text(hit.author, maxLines: 1, overflow: TextOverflow.ellipsis,
                          style: theme.textTheme.bodySmall?.copyWith(color: colors.onSurfaceVariant)),
                        if (isActive) Padding(padding: const EdgeInsets.only(top: 8),
                          child: LinearProgressIndicator(value: percent == 0 ? null : percent / 100)),
                      ])),
                    const SizedBox(width: 8),
                    FilledButton.tonal(
                      onPressed: downloading == null && !searching ? () => importBook(hit) : null,
                      style: FilledButton.styleFrom(
                        padding: const EdgeInsets.symmetric(horizontal: 12)),
                      child: isActive ? const SizedBox(width: 18, height: 18,
                        child: CircularProgressIndicator(strokeWidth: 2)) : const Text('入库')),
                  ])),
              );
            },
          )),
      ]),
        Positioned.fill(child: IgnorePointer(
          ignoring: !searchPanelOpen,
          child: AnimatedOpacity(
            opacity: searchPanelOpen ? 1.0 : 0.0,
            duration: const Duration(milliseconds: 300),
            child: GestureDetector(
              onTap: closeSearchPanel,
              child: ColoredBox(color: Colors.black.withValues(alpha: 0.12)),
            ),
          ),
        )),
        AnimatedPositioned(
          duration: const Duration(milliseconds: 440),
          curve: Curves.easeOutCubic,
          top: 12,
          right: searchPanelOpen ? 12 : -MediaQuery.sizeOf(context).width,
          width: MediaQuery.sizeOf(context).width - 24,
          child: IgnorePointer(
            ignoring: !searchPanelOpen,
            child: Material(
              elevation: 14,
              borderRadius: BorderRadius.circular(24),
              clipBehavior: Clip.antiAlias,
              color: colors.surface,
              child: Padding(
                padding: const EdgeInsets.fromLTRB(18, 16, 18, 14),
                child: Column(mainAxisSize: MainAxisSize.min, children: [
                  Row(children: [
                    const Icon(Icons.auto_stories_rounded, size: 21),
                    const SizedBox(width: 10),
                    Expanded(child: Text('检索开放书库',
                      style: theme.textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w700))),
                    IconButton(
                      key: const ValueKey('animated-search-close'),
                      icon: const Icon(Icons.close_rounded),
                      tooltip: '关闭搜索',
                      onPressed: closeSearchPanel,
                    ),
                  ]),
                  const SizedBox(height: 10),
                  TextField(
                    key: const ValueKey('animated-search-field'),
                    controller: query,
                    focusNode: searchFocus,
                    textInputAction: TextInputAction.search,
                    onChanged: (_) => setState(() {}),
                    onSubmitted: (_) => closeSearchPanel(submit: true),
                    decoration: InputDecoration(
                      hintText: source == OpenBookSource.wikisource ? '输入准确作品名称' : '书名或作者',
                      prefixIcon: const Icon(Icons.search_rounded),
                      suffixIcon: IconButton(
                        tooltip: '清空关键词',
                        icon: const Icon(Icons.backspace_outlined),
                        onPressed: () {
                          query.clear();
                          setState(() {});
                          searchFocus.requestFocus();
                        },
                      ),
                      border: OutlineInputBorder(borderRadius: BorderRadius.circular(16)),
                      isDense: true,
                    ),
                  ),
                  const SizedBox(height: 12),
                  Row(children: [
                    Expanded(child: Text('只展示相关作品，拒绝无关全文命中',
                      maxLines: 2,
                      style: theme.textTheme.bodySmall?.copyWith(color: colors.onSurfaceVariant))),
                    const SizedBox(width: 8),
                    FilledButton.icon(
                      key: const ValueKey('animated-search-submit'),
                      onPressed: () => closeSearchPanel(submit: true),
                      icon: const Icon(Icons.arrow_forward_rounded),
                      label: const Text('搜索'),
                    ),
                  ]),
                ]),
              ),
            ),
          ),
        ),
      ])),
    );
  }
}
