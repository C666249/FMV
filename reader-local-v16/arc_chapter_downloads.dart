import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:archive/archive.dart';
import 'package:crypto/crypto.dart';
import 'package:file_picker/file_picker.dart';
import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:path_provider/path_provider.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'arc_sources.dart';
import 'library_state.dart';
import 'local_books.dart';

class ArcChapterJob {
  ArcChapterJob({required this.id, required this.book, this.status='queued',
    this.completed=0, this.error='', List<ArcRuleChapter>? chapters})
    : chapters = chapters ?? <ArcRuleChapter>[];
  final String id;
  final ArcRuleBook book;
  final List<ArcRuleChapter> chapters;
  String status;
  int completed;
  String error;
  String? finalTxt;
  String? finalEpub;

  int get count => chapters.length;
  double? get fraction => count == 0 ? null : completed / count;
  Map<String,dynamic> toJson() => {
    'id':id, 'title':book.title, 'author':book.author,
    'url':book.url.toString(), 'source':book.source.raw,
    'status':status == 'running' ? 'paused' : status,
    'completed':completed, 'error':error,
    'chapters':[for(final c in chapters)
      {'title':c.title,'url':c.url.toString()}],
    'finalTxt':finalTxt,'finalEpub':finalEpub,
  };

  static ArcChapterJob? fromJson(dynamic raw) {
    if(raw is! Map || raw['source'] is! Map) return null;
    final source = ArcLegadoSource.inspect(
      Map<String,dynamic>.from(raw['source'] as Map),enabled:true);
    final uri = Uri.tryParse(raw['url']?.toString() ?? '');
    if(source == null || uri == null || !source.compatible) return null;
    final book = ArcRuleBook((raw['title']??'').toString(),
      (raw['author']??'').toString(),uri,source);
    final items = <ArcRuleChapter>[];
    if(raw['chapters'] is List) {
      for(final item in raw['chapters'] as List) {
        if(item is! Map) continue;
        final chapterUri = Uri.tryParse((item['url']??'').toString());
        if(chapterUri!=null) {
          items.add(ArcRuleChapter((item['title']??'').toString(),chapterUri));
        }
      }
    }
    return ArcChapterJob(id:(raw['id']??'').toString(), book:book,
      status:(raw['status']??'paused').toString(),
      completed: (raw['completed'] as num?)?.toInt()??0,
      error:(raw['error']??'').toString(),chapters:items)
      ..finalTxt=raw['finalTxt'] as String?
      ..finalEpub=raw['finalEpub'] as String?;
  }
}

/// One serial queue: bounded requests, chapter checkpoints, resumable after
/// app restart, no background service and no bypass of source permissions.
class ArcChapterQueue extends ChangeNotifier {
  ArcChapterQueue._();
  static final instance = ArcChapterQueue._();
  final jobs = <ArcChapterJob>[];
  bool _loaded=false;
  final _active=<String>{};
  Future<void> _writes=Future<void>.value();
  static const key='arc_reader_chapter_jobs_v1';

  Future<void> load() async {
    if(_loaded)return;
    _loaded=true;
    final prefs=await SharedPreferences.getInstance();
    try {
      final data=jsonDecode(prefs.getString(key)??'[]');
      if(data is List) {
        for(final item in data) {
          final job=ArcChapterJob.fromJson(item);
          if(job!=null && jobs.length<40)jobs.add(job);
        }
      }
    }catch(_){}
    notifyListeners();
  }

  Future<void> _save() async {
    notifyListeners();
    final snapshot=jsonEncode(jobs.map((j)=>j.toJson()).toList());
    _writes=_writes.catchError((Object _) {}).then((_) async {
      final prefs=await SharedPreferences.getInstance();
      await prefs.setString(key,snapshot);
    });
    await _writes;
  }

  String _id(ArcRuleBook book) =>
      sha1.convert(utf8.encode('${book.source.website}|${book.url}')).toString();

  Future<ArcChapterJob> queue(ArcRuleBook book,
      LocalBookStore books,LibraryState library) async {
    await load();
    final id=_id(book);
    ArcChapterJob job=jobs.firstWhere(
      (j)=>j.id==id,
      orElse:(){
        final item=ArcChapterJob(id:id,book:book);
        jobs.insert(0,item);
        return item;
      },
    );
    if(job.status=='complete')return job;
    job.status='queued';
    job.error='';
    await _save();
    unawaited(start(job,books,library));
    return job;
  }

  Future<Directory> _folder(String id) async {
    final parent=await getApplicationSupportDirectory();
    return Directory('${parent.path}/arc_chapters/$id')..createSync(recursive:true);
  }

  Future<void> start(ArcChapterJob job, LocalBookStore books,
      LibraryState library) async {
    if(_active.isNotEmpty || job.status=='running' ||
        job.status=='complete')return;
    _active.add(job.id);
    job.status='running';
    job.error='';
    await _save();
    try {
      final provider=ArcLegadoLite(job.book.source);
      if(job.chapters.isEmpty) {
        final chapters=await provider.chapters(job.book);
        if(chapters.isEmpty)throw const FormatException('无法获得章节目录');
        if(chapters.length>3000) {
          throw const FormatException('章节超过 3000，请使用分卷方式下载');
        }
        job.chapters.addAll(chapters);
        await _save();
      }
      final folder=await _folder(job.id);
      for(var i=0;i<job.count;i++) {
        if(job.status=='paused')break;
        final part=File('${folder.path}/c${i.toString().padLeft(5,'0')}.txt');
        if(await part.exists() && await part.length()>=20) {
          if(job.completed<i+1) {job.completed=i+1;await _save();}
          continue;
        }
        String? data;
        Object? lastError;
        for(var retry=0;retry<3;retry++) {
          try {
            data=await provider.content(job.chapters[i]);
            break;
          }catch(e) {
            lastError=e;
            if(retry<2) await Future<void>.delayed(
              Duration(milliseconds:900*(retry+1)));
          }
        }
        if(data==null)throw FormatException(
          '第${i+1}章失败（可重试）：$lastError');
        await part.writeAsString(data,encoding:utf8,flush:true);
        job.completed=i+1;
        await _save();
      }
      if(job.status=='paused') {await _save();return;}
      if(job.completed!=job.count) {
        throw const FormatException('未完成全部章节');
      }
      final base=job.book.title.replaceAll(RegExp(r'[\\/:*?"<>|]'),'_');
      final title=base.isEmpty ? '在线书籍' :
          base.length>65?base.substring(0,65):base;
      final txt=File('${folder.path}/$title.txt');
      final epub=File('${folder.path}/$title.epub');
      final sink=txt.openWrite(encoding:utf8);
      sink.writeln(job.book.title);
      sink.writeln('作者：${job.book.author}');
      sink.writeln();
      var total=0;
      final entries=<String>[];
      try {
        for(var i=0;i<job.chapters.length;i++) {
          final path=File('${folder.path}/c${i.toString().padLeft(5,'0')}.txt');
          final text=await path.readAsString(encoding:utf8);
          total+=utf8.encode(text).length;
          if(total>45*1024*1024) {
            throw const FormatException('正文超过 45MB，请分卷保存');
          }
          sink.writeln(job.chapters[i].title);
          sink.writeln(text);
          sink.writeln();
          entries.add(text);
        }
      } finally {
        await sink.flush();
        await sink.close();
      }
      await ArcEpubWriter.write(epub,job.book.title,job.book.author,
        job.chapters.map((e)=>e.title).toList(),entries);
      job.finalTxt=txt.path;
      job.finalEpub=epub.path;
      final novel=await books.importFile('$title.epub',epub.path);
      await library.setLocalBookHidden(novel.id,false);
      job.status='complete';
      job.error='';
      await _save();
    }catch(e) {
      if(job.status!='paused') {
        job.status='failed';
        job.error=e.toString();
        await _save();
      }
    }finally{
      _active.remove(job.id);
      notifyListeners();
    }
  }

  Future<void> pause(ArcChapterJob job) async {
    if(job.status=='running'||job.status=='queued') {
      job.status='paused';
      await _save();
    }
  }

  Future<void> remove(ArcChapterJob job) async {
    if(job.status=='running') {
      await pause(job);
      return;
    }
    jobs.remove(job);
    await _save();
  }
}

class ArcEpubWriter {
  static String _xml(String s) => s.replaceAll('&','&amp;')
    .replaceAll('<','&lt;').replaceAll('>','&gt;')
    .replaceAll('"','&quot;').replaceAll("'",'&apos;');

  static Future<void> write(File file,String title,String author,
      List<String> headings,List<String> texts) async {
    if(headings.length!=texts.length || headings.isEmpty) {
      throw const FormatException('EPUB 章节不完整');
    }
    final zip=Archive();
    final mime=utf8.encode('application/epub+zip');
    zip.addFile(ArchiveFile.noCompress('mimetype',mime.length,mime));
    void add(String name,String content) {
      final bytes=utf8.encode(content);
      zip.addFile(ArchiveFile(name,bytes.length,bytes));
    }
    add('META-INF/container.xml','''<?xml version="1.0" encoding="UTF-8"?>
<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
<rootfiles><rootfile full-path="OEBPS/content.opf"
media-type="application/oebps-package+xml"/></rootfiles></container>''');
    final manifests=<String>[];
    final spine=<String>[];
    final links=<String>[];
    for(var i=0;i<headings.length;i++) {
      final id='c${i+1}';
      final name='chapters/$id.xhtml';
      final text=_xml(texts[i]).replaceAll('\r\n','\n')
        .split('\n').where((line)=>line.trim().isNotEmpty)
        .map((line)=>'<p>$line</p>').join('\n');
      add('OEBPS/$name','''<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head><title>${_xml(headings[i])}</title>
<meta charset="UTF-8"/></head>
<body><h2>${_xml(headings[i])}</h2>$text</body></html>''');
      manifests.add('<item id="$id" href="$name" media-type="application/xhtml+xml"/>');
      spine.add('<itemref idref="$id"/>');
      links.add('<li><a href="$name">${_xml(headings[i])}</a></li>');
    }
    add('OEBPS/nav.xhtml','''<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<head><title>目录</title></head><body><nav epub:type="toc" id="toc">
<ol>${links.join()}</ol></nav></body></html>''');
    final date=DateTime.now().toUtc().toIso8601String().split('.').first+'Z';
    add('OEBPS/content.opf','''<?xml version="1.0" encoding="UTF-8"?>
<package version="3.0" unique-identifier="bookid"
xmlns="http://www.idpf.org/2007/opf">
<metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
<dc:identifier id="bookid">urn:arc-reader:${DateTime.now().microsecondsSinceEpoch}</dc:identifier>
<dc:title>${_xml(title)}</dc:title><dc:creator>${_xml(author)}</dc:creator>
<dc:language>zh</dc:language>
<meta property="dcterms:modified">$date</meta>
</metadata><manifest>
<item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
${manifests.join()}</manifest><spine>${spine.join()}</spine>
</package>''');
    final bytes=ZipEncoder().encode(zip);
    await file.writeAsBytes(bytes,flush:true);
  }
}

class ArcChapterDownloadPage extends StatefulWidget {
  const ArcChapterDownloadPage({super.key, required this.books,required this.library});
  final LocalBookStore books;
  final LibraryState library;
  @override
  State<ArcChapterDownloadPage> createState()=>_ArcChapterDownloadPageState();
}
class _ArcChapterDownloadPageState extends State<ArcChapterDownloadPage> {
  final queue=ArcChapterQueue.instance;
  @override
  void initState() {super.initState();unawaited(queue.load());}

  Future<void> _export(ArcChapterJob job,bool epub) async {
    final path=epub?job.finalEpub:job.finalTxt;
    if(path==null)return;
    try {
      final bytes=await File(path).readAsBytes();
      await FilePicker.platform.saveFile(
        dialogTitle:'导出电子书',
        fileName:'${job.book.title}.${epub?'epub':'txt'}',
        bytes:bytes,
      );
    }catch(e) {
      if(mounted)ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content:Text('导出失败：$e')));
    }
  }

  @override
  Widget build(BuildContext context)=>Scaffold(
    appBar:AppBar(title:const Text('下载管理')),
    body:AnimatedBuilder(animation:queue,builder:(context,_)=>ListView(
      padding:const EdgeInsets.all(14),
      children:[
        for(final job in queue.jobs)
          Card(child:Padding(padding:const EdgeInsets.all(14),
            child:Column(crossAxisAlignment:CrossAxisAlignment.stretch,children:[
              Text(job.book.title,style:Theme.of(context).textTheme.titleMedium),
              const SizedBox(height:8),
              LinearProgressIndicator(value:job.fraction),
              const SizedBox(height:7),
              Text('${job.status} · ${job.completed}/${job.count} 章',
                style:Theme.of(context).textTheme.bodySmall),
              if(job.error.isNotEmpty)
                Text(job.error,style:TextStyle(color:Theme.of(context).colorScheme.error)),
              Wrap(spacing:8,children:[
                if(job.status=='running'||job.status=='queued')
                  TextButton(onPressed:()=>queue.pause(job),
                    child:const Text('暂停')),
                if(job.status=='paused'||job.status=='failed')
                  TextButton(onPressed:()=>queue.start(job,widget.books,widget.library),
                    child:const Text('继续/重试')),
                if(job.status=='complete')...[
                  TextButton(onPressed:()=>_export(job,true),
                    child:const Text('导出 EPUB')),
                  TextButton(onPressed:()=>_export(job,false),
                    child:const Text('导出 TXT')),
                ],
                if(job.status!='running')
                  TextButton(onPressed:()=>queue.remove(job),
                    child:const Text('移除任务')),
              ]),
            ]))),
        if(queue.jobs.isEmpty)const Padding(
          padding:EdgeInsets.all(24),
          child:Center(child:Text('还没有下载任务')),
        ),
      ],
    )),
  );
}

class ArcRuleBookPage extends StatefulWidget {
  const ArcRuleBookPage({super.key,required this.book,required this.books,
    required this.library});
  final ArcRuleBook book;
  final LocalBookStore books;
  final LibraryState library;
  @override
  State<ArcRuleBookPage> createState()=>_ArcRuleBookPageState();
}
class _ArcRuleBookPageState extends State<ArcRuleBookPage> {
  late final Future<List<ArcRuleChapter>> toc=
    ArcLegadoLite(widget.book.source).chapters(widget.book);

  void _download() async {
    await ArcChapterQueue.instance.queue(widget.book,widget.books,widget.library);
    if(!mounted)return;
    await Navigator.of(context).push(MaterialPageRoute<void>(
      builder:(_)=>ArcChapterDownloadPage(
        books:widget.books,library:widget.library)));
  }

  @override
  Widget build(BuildContext context)=>Scaffold(
    appBar:AppBar(title:Text(widget.book.title),actions:[
      IconButton(
        tooltip:'下载管理',
        onPressed:()=>Navigator.push(context,MaterialPageRoute<void>(
          builder:(_)=>ArcChapterDownloadPage(
            books:widget.books,library:widget.library))),
        icon:const Icon(CupertinoIcons.arrow_down_circle)),
    ]),
    body:FutureBuilder<List<ArcRuleChapter>>(
      future:toc,
      builder:(context,snapshot){
        if(snapshot.hasError) return Center(child:Text(
          '目录读取失败：${snapshot.error}'));
        if(!snapshot.hasData) return const Center(
          child:CircularProgressIndicator());
        final chapters=snapshot.data!;
        return Column(children:[
          Padding(padding:const EdgeInsets.all(14),
            child:FilledButton.icon(
              onPressed:chapters.isEmpty?null:_download,
              icon:const Icon(CupertinoIcons.arrow_down_to_line),
              label:const Text('整本下载并加入书架'),
            )),
          Expanded(child:ListView.builder(
            itemCount:chapters.length,
            itemBuilder:(context,index)=>ListTile(
              title:Text(chapters[index].title),
              trailing:const Icon(CupertinoIcons.chevron_right,size:15),
              onTap:()=>Navigator.push(context,MaterialPageRoute<void>(
                builder:(_)=>ArcRuleChapterPreviewPage(
                  chapter:chapters[index],book:widget.book))),
            ),
          )),
        ]);
      },
    ),
  );
}

class ArcRuleChapterPreviewPage extends StatefulWidget {
  const ArcRuleChapterPreviewPage({super.key,required this.chapter,
    required this.book});
  final ArcRuleBook book;
  final ArcRuleChapter chapter;
  @override
  State<ArcRuleChapterPreviewPage> createState() =>
      _ArcRuleChapterPreviewPageState();
}
class _ArcRuleChapterPreviewPageState extends State<ArcRuleChapterPreviewPage> {
  late final Future<String> body=ArcLegadoLite(widget.book.source)
    .content(widget.chapter);
  @override
  Widget build(BuildContext context)=>Scaffold(
    appBar:AppBar(title:Text(widget.chapter.title)),
    body:FutureBuilder<String>(future:body,builder:(context,snapshot){
      if(snapshot.hasError)return Center(child:Text('正文获取失败：${snapshot.error}'));
      if(!snapshot.hasData)return const Center(child:CircularProgressIndicator());
      return ListView(padding:const EdgeInsets.fromLTRB(24,22,24,50),
        children:[
          Text(widget.chapter.title,
            style:Theme.of(context).textTheme.titleLarge),
          const SizedBox(height:24),
          Text(snapshot.data!,style:const TextStyle(fontSize:18,height:1.8)),
        ]);
    }),
  );
}
