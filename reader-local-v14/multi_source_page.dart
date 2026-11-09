import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:path_provider/path_provider.dart';
import 'package:url_launcher/url_launcher.dart';

import 'app_ui.dart';
import 'book_search.dart';
import 'catalog.dart';
import 'library_state.dart';
import 'local_books.dart';

enum _ArcSource { wenku, wikisource, gutenberg, google, openLibrary }

extension _ArcLabel on _ArcSource {
  String get label => switch (this) {
    _ArcSource.wenku => 'Wenku8',
    _ArcSource.wikisource => '维基文库',
    _ArcSource.gutenberg => '古登堡',
    _ArcSource.google => 'Google Books',
    _ArcSource.openLibrary => 'Open Library',
  };
}

/// Only catalogue results actually returned by a provider are presented as
/// matches. Official site buttons are explicit fallback searches, not hits.
class _ArcResult {
  const _ArcResult(this.title, this.author, this.source,
      {this.url, this.novel, this.epub = false});
  final String title, author;
  final _ArcSource source;
  final Uri? url;
  final Novel? novel;
  final bool epub;
}

class ArcMultiSourcePage extends StatefulWidget {
  const ArcMultiSourcePage({
    super.key,
    required this.books,
    required this.library,
    required this.wenku,
    this.onOpenWenku,
  });
  final LocalBookStore books;
  final LibraryState library;
  final NovelRepository wenku;
  final void Function(BuildContext context, Novel novel)? onOpenWenku;
  @override
  State<ArcMultiSourcePage> createState() => _ArcMultiSourcePageState();
}

class _ArcMultiSourcePageState extends State<ArcMultiSourcePage> {
  final query = TextEditingController();
  final searchFocus = FocusNode(debugLabel: 'arc-multisource-search');
  List<_ArcResult> results = const [];
  String? lastQuery, message;
  String? downloading;
  int generation = 0, percent = 0;
  bool searching = false, panelOpen = false;

  @override
  void dispose() {
    generation++;
    query.dispose();
    searchFocus.dispose();
    super.dispose();
  }

  String _plain(String term) => term.toLowerCase().replaceAll(
    RegExp(r'[\s《》〈〉【】（）“”"‘’·:：，,。.!！?？—_]'), '');
  bool _relevant(String value, String keyword) {
    final t = _plain(value), q = _plain(keyword);
    return q.isNotEmpty && t.contains(q);
  }
  int _rank(_ArcResult book, String keyword) {
    final title = _plain(book.title), q = _plain(keyword);
    if (title == q) return 0;
    if (title.startsWith(q)) return 1;
    if (title.contains(q)) return 2;
    if (_relevant(book.author, keyword)) return 3;
    return 4;
  }

  void _openSearch() {
    if (searching || downloading != null || panelOpen) return;
    setState(() => panelOpen = true);
    Future<void>.delayed(const Duration(milliseconds: 250), () {
      if (mounted && panelOpen) searchFocus.requestFocus();
    });
  }
  void _closeSearch({bool submit = false}) {
    searchFocus.unfocus();
    if (panelOpen) setState(() => panelOpen = false);
    if (submit) unawaited(_search());
  }

  Future<Map> _json(Uri endpoint) async {
    if (endpoint.scheme != 'https') throw const FormatException('仅允许 HTTPS 书源');
    final client = HttpClient()..connectionTimeout = const Duration(seconds: 10);
    try {
      final request = await client.getUrl(endpoint).timeout(const Duration(seconds: 13));
      request.headers.set(HttpHeaders.userAgentHeader, 'ArcReader/1.4 personal library');
      final response = await request.close().timeout(const Duration(seconds: 19));
      if (response.statusCode != HttpStatus.ok) {
        throw HttpException('书源 HTTP ${response.statusCode}');
      }
      if (response.contentLength > 1200000) throw const FormatException('目录响应过大');
      final bytes = <int>[];
      await for (final chunk in response.timeout(const Duration(seconds: 20))) {
        bytes.addAll(chunk);
        if (bytes.length > 1200000) throw const FormatException('目录响应过大');
      }
      final body = jsonDecode(utf8.decode(bytes));
      if (body is! Map) throw const FormatException('目录格式无效');
      return body;
    } finally { client.close(force:true); }
  }

  Future<List<_ArcResult>> _find(_ArcSource source, String keyword) async {
    switch(source) {
      case _ArcSource.wenku:
        final page = await widget.wenku.searchFilteredPage(
          keyword, field: BookSearchField.title, page: 1);
        return [
          for(final book in page.items)
            if (_relevant(book.title, keyword) ||
                _relevant(book.author, keyword))
              _ArcResult(book.title,book.author,source,
                novel:book,
                url: Uri.https('www.wenku8.net','/book/${book.id}.htm')),
        ];
      case _ArcSource.wikisource:
        final result = await _json(Uri.https('zh.wikisource.org','/w/api.php',{
          'action':'query','list':'search','srsearch':keyword,
          'srnamespace':'0','srwhat':'title','srlimit':'30',
          'format':'json','formatversion':'2',
        }));
        final hits = (result['query'] as Map?)?['search'];
        if (hits is! List) return const [];
        return [
          for(final row in hits)
            if (row is Map && row['title'] is String &&
                _relevant(row['title'] as String, keyword))
              _ArcResult(row['title'] as String,'',source,epub:true,
                url:Uri.https('ws-export.wmcloud.org','/',{
                  'lang':'zh','page':row['title'] as String,
                  'format':'epub-3','credits':'0',
                })),
        ];
      case _ArcSource.gutenberg:
        final result = await _json(Uri.https('gutendex.com','/books/',{
          'search':keyword,'copyright':'false',
        }));
        final hits = result['results'];
        if(hits is! List) return const [];
        final books = <_ArcResult>[];
        for(final row in hits) {
          if(row is! Map || row['title'] is! String || row['copyright'] == true) continue;
          final formats = row['formats'];
          if(formats is! Map || formats['application/epub+zip'] is! String) continue;
          final title = row['title'] as String;
          final rawAuthors = row['authors'];
          final authors = rawAuthors is List
            ? rawAuthors.whereType<Map>().map((e)=> e['name'])
                .whereType<String>().join(' / ') : '';
          if (!_relevant(title,keyword) && !_relevant(authors,keyword)) continue;
          final url = Uri.tryParse(formats['application/epub+zip'] as String);
          if(url == null || !_trustedEpub(url,source)) continue;
          books.add(_ArcResult(title,authors,source,url:url,epub:true));
        }
        return books;
      case _ArcSource.google:
        final result = await _json(Uri.https('www.googleapis.com',
          '/books/v1/volumes',{'q':'intitle:$keyword','maxResults':'25','printType':'books'}));
        final hits = result['items'];
        if(hits is! List) return const [];
        final books = <_ArcResult>[];
        for(final row in hits) {
          if(row is! Map || row['volumeInfo'] is! Map) continue;
          final v = row['volumeInfo'] as Map;
          if(v['title'] is! String) continue;
          final title = v['title'] as String;
          final people = v['authors'];
          final authors = people is List ? people.whereType<String>().join(' / ') : '';
          if(!_relevant(title,keyword) && !_relevant(authors,keyword)) continue;
          final link = v['infoLink'];
          final url = link is String ? Uri.tryParse(link) : null;
          if(url == null || !url.host.endsWith('google.com')) continue;
          books.add(_ArcResult(title,authors,source,url:url.replace(scheme:'https')));
        }
        return books;
      case _ArcSource.openLibrary:
        final result = await _json(Uri.https('openlibrary.org','/search.json',{
          'title':keyword,'limit':'25','fields':'key,title,author_name',
        }));
        final hits = result['docs'];
        if(hits is! List) return const [];
        final books = <_ArcResult>[];
        for(final row in hits) {
          if(row is! Map || row['key'] is! String || row['title'] is! String) continue;
          final key = row['key'] as String;
          if(!RegExp(r'^/works/OL\d+W$').hasMatch(key)) continue;
          final title = row['title'] as String;
          if(!_relevant(title,keyword)) continue;
          final people = row['author_name'];
          final authors = people is List ? people.whereType<String>().join(' / ') : '';
          books.add(_ArcResult(title,authors,source,
            url: Uri.https('openlibrary.org',key)));
        }
        return books;
    }
  }

  Future<void> _search() async {
    final keyword=query.text.trim();
    if(keyword.isEmpty || searching || downloading!=null) return;
    final ticket=++generation;
    setState(() {
      searching=true; lastQuery=keyword; message=null; results=const [];
    });
    try {
      var failures=0;
      final batches=await Future.wait([
        for(final source in _ArcSource.values)
          _find(source,keyword).timeout(const Duration(seconds: 30))
            .catchError((Object error) {
              failures++;
              return <_ArcResult>[];
            }),
      ]);
      if(!mounted || ticket!=generation) return;
      final combined=batches.expand((e)=>e).toList();
      combined.sort((a,b) {
        final rank=_rank(a,keyword).compareTo(_rank(b,keyword));
        if(rank!=0)return rank;
        if(a.epub!=b.epub) return a.epub?-1:1;
        return a.source.index.compareTo(b.source.index);
      });
      // Deduplicate identical edition from same source; leave distinct sources
      // visible because different rights and reading methods may apply.
      final seen=<String>{};
      final filtered=< _ArcResult>[];
      for(final book in combined) {
        if(_rank(book,keyword)>=4)continue;
        final key='${book.source.index}|${_plain(book.title)}|${_plain(book.author)}';
        if(seen.add(key))filtered.add(book);
      }
      setState(() {
        results=filtered;
        message=filtered.isEmpty
          ? '未发现匹配作品，可继续在正版平台搜索'
          : failures>0 ? '部分书源暂时不可用，已显示可用结果' : null;
      });
    } catch (_) {
      if(mounted && ticket==generation) setState(() =>
        message='书源暂不可用，请尝试官网搜索或本地导入');
    } finally {
      if(mounted && ticket==generation) setState(() => searching=false);
    }
  }

  bool _trustedEpub(Uri uri,_ArcSource source) {
    if(uri.scheme!='https' || uri.userInfo.isNotEmpty) return false;
    return switch(source) {
      _ArcSource.wikisource => uri.host == 'ws-export.wmcloud.org',
      _ArcSource.gutenberg => uri.host == 'www.gutenberg.org' ||
        uri.host == 'gutenberg.org',
      _ => false,
    };
  }

  Future<void> _download(_ArcResult book) async {
    final link=book.url;
    if(link==null || !_trustedEpub(link,book.source) || downloading!=null)return;
    setState(() { downloading=book.title; percent=0; message=null; });
    final client=HttpClient()..connectionTimeout=const Duration(seconds:15);
    File? temp;
    try {
      final req=await client.getUrl(link).timeout(const Duration(seconds:25));
      req.headers.set(HttpHeaders.userAgentHeader,'ArcReader/1.4');
      final reply=await req.close().timeout(const Duration(seconds:45));
      if(reply.statusCode!=200) throw HttpException('下载失败 HTTP ${reply.statusCode}');
      const limit=120*1024*1024;
      if(reply.contentLength>limit) throw const FormatException('文件超过 120 MB');
      final dir=await getTemporaryDirectory();
      temp=File('${dir.path}/arc-book-${DateTime.now().microsecondsSinceEpoch}.epub');
      final output=temp.openWrite();
      var total=0;
      try {
        await for(final chunk in reply.timeout(const Duration(seconds:60))) {
          total+=chunk.length;
          if(total>limit) throw const FormatException('文件超过 120 MB');
          output.add(chunk);
          if(mounted && reply.contentLength>0) {
            final now=(total*100~/reply.contentLength).clamp(0,99);
            if(percent!=now) setState(() => percent=now);
          }
        }
        await output.flush();
      } finally { await output.close(); }
      final magic=await temp.openRead(0,4).fold<List<int>>(
        <int>[],(value,chunk)=>value..addAll(chunk));
      if(magic.length!=4 || magic[0]!=0x50 || magic[1]!=0x4B ||
        magic[2]!=3 || magic[3]!=4) {
        throw const FormatException('网站未返回合法 EPUB');
      }
      final clean=book.title.replaceAll(RegExp(r'[\\/:*?"<>|]'),'_');
      final fileName='${clean.length>80?clean.substring(0,80):clean}.epub';
      final novel=await widget.books.importFile(fileName,temp.path);
      await widget.library.setLocalBookHidden(novel.id,false);
      if(mounted) {
        setState(()=>percent=100);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: const Text('已入库，可离线阅读'),
          action:SnackBarAction(label:'书架',onPressed:() {
            if(mounted)Navigator.pop(context);
          })),
        );
      }
    } catch(e) {
      if(mounted)setState(()=>message='入库失败：$e');
    } finally {
      try { if(temp!=null && await temp.exists())await temp.delete(); }catch(_){}
      client.close(force:true);
      if(mounted)setState(()=>downloading=null);
    }
  }

  Future<void> _openResult(_ArcResult book) async {
    if(book.epub){await _download(book);return;}
    if(book.novel case final novel?) {
      if(widget.onOpenWenku!=null){widget.onOpenWenku!(context,novel);return;}
    }
    if(book.url case final uri?) {
      if(uri.scheme!='https')return;
      try { await launchUrl(uri, mode:LaunchMode.externalApplication); }
      catch(_) {
        if(mounted)setState(()=>message='无法打开来源网页');
      }
    }
  }

  Future<void> _official(String site) async {
    final value=lastQuery?.trim()??query.text.trim();
    final link=switch(site) {
      '起点' => Uri.https('www.qidian.com','/'),
      '纵横' => Uri.https('search.zongheng.com','/s'),
      _ => Uri.https('fanqienovel.com','/'),
    };
    // The official site handles its own query. Copying preserves the typed
    // keyword without pretending we queried its private catalogue.
    if(value.isNotEmpty) {
      await Clipboard.setData(ClipboardData(text:value));
    }
    try { await launchUrl(link,mode:LaunchMode.externalApplication); }
    catch(_) {
      if(mounted)setState(()=>message='无法打开$site，请检查网络');
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme=Theme.of(context), colors=theme.colorScheme;
    final route=ModalRoute.of(context);
    final clock=route?.animation;
    final body=PopScope<void>(
      canPop: !panelOpen,
      onPopInvokedWithResult:(popped,_) {
        if(!popped && panelOpen)_closeSearch();
      },
      child: Scaffold(
        appBar:AppBar(title:const Text('搜索'),centerTitle:false),
        body:SafeArea(child:Stack(children:[
          Column(children:[
            Padding(padding:const EdgeInsets.fromLTRB(16,10,16,8),
              child:JellyTapSurface(onTap:_openSearch,
                child:Container(height:58,padding:const EdgeInsets.symmetric(horizontal:18),
                  decoration:BoxDecoration(
                    color:colors.surfaceContainerLow,
                    borderRadius:BorderRadius.circular(22)),
                  child:Row(children:[
                    const Icon(CupertinoIcons.search,size:22),
                    const SizedBox(width:14),
                    Expanded(child:Text(
                      query.text.isEmpty?'书名、作者':query.text,
                      maxLines:1,overflow:TextOverflow.ellipsis,
                      style:theme.textTheme.titleMedium?.copyWith(
                        color:query.text.isEmpty?colors.onSurfaceVariant:colors.onSurface))),
                    const Icon(CupertinoIcons.arrow_right,size:19),
                  ])),
              )),
            ),
            if(searching)const LinearProgressIndicator(minHeight:2),
            if(message!=null)
              Padding(padding:const EdgeInsets.fromLTRB(18,5,18,0),
                child:Text(message!,style:theme.textTheme.bodySmall)),
            Expanded(child:results.isEmpty
              ? Center(child: lastQuery==null
                  ? Icon(CupertinoIcons.book,size:45,
                      color:colors.onSurfaceVariant.withValues(alpha:.45))
                  : const SizedBox.shrink())
              : ListView.builder(
                padding:const EdgeInsets.fromLTRB(12,4,12,12),
                itemCount:results.length,
                itemBuilder:(context,index) {
                  final book=results[index];
                  return Padding(padding:const EdgeInsets.only(bottom:8),
                    child:JellyTapSurface(
                      onTap:downloading!=null?null:()=>_openResult(book),
                      child:Container(
                        padding:const EdgeInsets.fromLTRB(12,12,12,12),
                        decoration:BoxDecoration(
                          color:colors.surfaceContainerLow,
                          borderRadius:BorderRadius.circular(16)),
                        child:Row(children:[
                          Container(width:48,height:65,
                            decoration:BoxDecoration(color:colors.surfaceContainerHighest,
                              borderRadius:BorderRadius.circular(10)),
                            child:const Icon(CupertinoIcons.book,size:21)),
                          const SizedBox(width:12),
                          Expanded(child:Column(
                            crossAxisAlignment:CrossAxisAlignment.start,
                            children:[
                              Text(book.title,maxLines:2,
                                overflow:TextOverflow.ellipsis,
                                style:theme.textTheme.titleSmall?.copyWith(
                                  fontWeight:FontWeight.w700)),
                              const SizedBox(height:5),
                              Text([if(book.author.isNotEmpty)book.author,
                                    book.source.label].join(' · '),
                                maxLines:1,overflow:TextOverflow.ellipsis,
                                style:theme.textTheme.bodySmall?.copyWith(
                                  color:colors.onSurfaceVariant)),
                              if(downloading==book.title)
                                Padding(padding:const EdgeInsets.only(top:8),
                                  child:LinearProgressIndicator(
                                    value:percent==0?null:percent/100)),
                            ])),
                          const SizedBox(width:9),
                          Text(book.epub?'入库':book.novel!=null?'阅读':'查看',
                            style:theme.textTheme.bodySmall?.copyWith(
                              fontWeight:FontWeight.w700)),
                          const SizedBox(width:4),
                          const Icon(CupertinoIcons.chevron_right,size:14),
                        ]),
                      )),
                  );
                },
              )),
            if(lastQuery!=null)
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
                ])),
          ]),
          Positioned.fill(child:IgnorePointer(
            ignoring:!panelOpen,
            child:AnimatedOpacity(
              duration:NovelMotion.enter,
              opacity:panelOpen?1:0,
              child:GestureDetector(
                onTap:_closeSearch,
                child:ColoredBox(color:Colors.black.withValues(alpha:.14))),
            ),
          )),
          AnimatedPositioned(
            duration:NovelMotion.enter,curve:NovelMotion.settle,
            top:12,
            right:panelOpen?12:-MediaQuery.sizeOf(context).width,
            width:MediaQuery.sizeOf(context).width-24,
            child:IgnorePointer(
              ignoring:!panelOpen,
              child:Material(
                elevation:12,
                borderRadius:BorderRadius.circular(22),
                clipBehavior:Clip.antiAlias,
                color:colors.surface,
                child:Padding(
                  padding:const EdgeInsets.all(14),
                  child:Row(children:[
                    Expanded(child:TextField(
                      controller:query,
                      focusNode:searchFocus,
                      onChanged:(_)=>setState((){}),
                      textInputAction:TextInputAction.search,
                      onSubmitted:(_)=>_closeSearch(submit:true),
                      decoration:InputDecoration(
                        hintText:'搜索书名、作者',
                        prefixIcon:const Icon(CupertinoIcons.search),
                        border:OutlineInputBorder(
                          borderRadius:BorderRadius.circular(17)),
                        isDense:true,
                      ),
                    )),
                    const SizedBox(width:8),
                    IconButton(
                      tooltip:'搜索',
                      onPressed:()=>_closeSearch(submit:true),
                      icon:const Icon(CupertinoIcons.arrow_right)),
                    IconButton(
                      tooltip:'关闭',
                      onPressed:_closeSearch,
                      icon:const Icon(CupertinoIcons.xmark)),
                  ]),
                ),
              ),
            ),
          ),
        ])),
      ),
    );
    // A small gel return on push/pop, gated by accessible reduced-motion flags.
    if(clock==null || MediaQuery.disableAnimationsOf(context) ||
        widget.library.reduceMotion) return body;
    return AnimatedBuilder(animation:clock,child:body,
      builder:(context,child) {
        final jelly=NovelMotion.jelly(clock.value);
        return Transform.scale(
          scale:1+.014*jelly,
          child:child,
        );
      });
  }
}
