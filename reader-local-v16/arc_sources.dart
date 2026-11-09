import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:file_picker/file_picker.dart';
import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:html/parser.dart' as html_parser;
import 'package:shared_preferences/shared_preferences.dart';

import 'app_ui.dart';

/// Supported Legado subset: simple GET search URL with {{key}}, simple
/// JSONPath ($.a.b[*]) or HTML CSS text / href selectors. Everything else
/// is retained but disabled, not falsely advertised as compatible.
class ArcLegadoSource {
  ArcLegadoSource(this.raw, this.issues, {this.enabled = false});
  final Map<String, dynamic> raw;
  final List<String> issues;
  bool enabled;
  String get name => (raw['bookSourceName'] ?? '未命名书源').toString();
  String get website => (raw['bookSourceUrl'] ?? '').toString();
  String get id => website;
  bool get compatible => issues.isEmpty;

  static ArcLegadoSource? inspect(Map<String, dynamic> raw,
      {bool enabled = false}) {
    if (raw['bookSourceUrl'] is! String) return null;
    final errors = <String>[];
    final base = Uri.tryParse(raw['bookSourceUrl'] as String);
    if (base == null || base.scheme != 'https' || base.host.isEmpty ||
        InternetAddress.tryParse(base.host) != null) {
      errors.add('仅支持公开 HTTPS 站点');
    }
    final search = (raw['searchUrl'] ?? '').toString();
    if (!search.contains('{{key}}')) errors.add('缺少 {{key}} 搜索参数');
    if (search.contains('{') &&
        !(search.replaceAll('{{key}}','').contains('{') == false)) {
      errors.add('暂不支持动态 URL 脚本/请求体');
    }
    final rules = raw['ruleSearch'];
    if (rules is! Map || rules['bookList'] is! String ||
        rules['name'] is! String || rules['bookUrl'] is! String) {
      errors.add('缺少基础搜索规则');
    }
    for (final kind in ['ruleSearch','ruleBookInfo','ruleToc','ruleContent']) {
      final group = raw[kind];
      if (group is! Map) {
        if (kind != 'ruleBookInfo') errors.add('缺少 $kind');
        continue;
      }
      for (final value in group.values) {
        if (value is! String) continue;
        final q = value.toLowerCase();
        if (q.contains('@js:') || q.contains('js:') ||
            q.contains('webview') || q.contains('javascript:') ||
            q.contains('java.') || q.contains('eval(')) {
          errors.add('含 JS / WebView 规则，暂不执行');
        }
        if (q.contains('@xpath:') || q.startsWith('//') ||
            q.contains('##') || q.startsWith('@@') ||
            q.contains('||') || q.contains('&&')) {
          errors.add('含 XPath / 正则或组合规则，暂不支持');
        }
      }
    }
    final extra = raw['searchUrl']?.toString().toLowerCase() ?? '';
    if (extra.contains('method') || extra.contains('post') ||
        extra.contains('charset') || extra.contains('gbk')) {
      errors.add('暂不支持 POST / GBK 搜索');
    }
    // A small and predictable subset, never run untrusted JavaScript.
    for (final key in ['ruleToc','ruleContent']) {
      final field = raw[key];
      if (field is! Map) continue;
      for (final entry in field.values) {
        if (entry is String && entry.contains('{{')) {
          errors.add('暂不支持动态表达式');
        }
      }
    }
    return ArcLegadoSource(raw, errors.toSet().toList(),
        enabled: enabled && errors.isEmpty);
  }

  Map<String, dynamic> toJson() =>
      {'raw': raw, 'enabled': enabled};
}

class ArcRuleBook {
  const ArcRuleBook(this.title, this.author, this.url, this.source);
  final String title, author;
  final Uri url;
  final ArcLegadoSource source;
}

class ArcRuleChapter {
  const ArcRuleChapter(this.title, this.url);
  final String title;
  final Uri url;
}

/// A deliberately conservative portable Dart rule interpreter.
/// No JavaScript, cookies, login, WebView, CAPTCHA or paywall extraction.
class ArcLegadoLite {
  ArcLegadoLite(this.source);
  final ArcLegadoSource source;
  static DateTime? _lastRequest;

  Uri _safe(String link, [Uri? parent]) {
    final host = Uri.parse(source.website);
    final url = (parent ?? host).resolve(link);
    if (url.scheme != 'https' || url.host != host.host ||
        url.hasPort && url.port != 443 ||
        url.userInfo.isNotEmpty || url.fragment.isNotEmpty) {
      throw const FormatException('书源请求不得跨越原站域名或使用非 HTTPS');
    }
    return url;
  }

  Future<String> _get(Uri url) async {
    final last = _lastRequest;
    if (last != null) {
      final remaining = 650 -
          DateTime.now().difference(last).inMilliseconds;
      if (remaining > 0) {
        await Future<void>.delayed(Duration(milliseconds: remaining));
      }
    }
    _lastRequest = DateTime.now();
    final client = HttpClient()
      ..connectionTimeout = const Duration(seconds: 12);
    try {
      final request = await client.getUrl(url)
          .timeout(const Duration(seconds: 18));
      request.followRedirects = false;
      request.headers.set(HttpHeaders.userAgentHeader, 'ArcReader/1.6');
      final response = await request.close()
          .timeout(const Duration(seconds: 20));
      if (response.isRedirect) throw const FormatException('书源重定向，停止访问');
      if (response.statusCode != 200) {
        throw HttpException('书源返回 HTTP ${response.statusCode}');
      }
      const max = 3 * 1024 * 1024;
      if (response.contentLength > max) {
        throw const FormatException('书源正文过大');
      }
      final bytes = <int>[];
      await for (final chunk in response.timeout(
          const Duration(seconds: 25))) {
        bytes.addAll(chunk);
        if (bytes.length > max) {
          throw const FormatException('书源正文超出限制');
        }
      }
      return utf8.decode(bytes, allowMalformed: false);
    } finally { client.close(force: true); }
  }

  dynamic _jsonpath(dynamic value, String raw) {
    String expression = raw.trim();
    if (expression.startsWith('@json:')) {
      expression = expression.substring(6);
    }
    if (expression == r'$') return value;
    if (!expression.startsWith(r'$.')) return null;
    dynamic current = value;
    for (final token in expression.substring(2).split('.')) {
      final match = RegExp(r'^([^\[\]]+)(?:\[(\*|\d+)\])?$')
          .firstMatch(token);
      if (match == null) return null;
      if (current is! Map) return null;
      current = current[match.group(1)];
      if (match.group(2) == '*') {
        if (current is! List) return null;
      } else if (match.group(2) != null) {
        if (current is! List) return null;
        final index = int.parse(match.group(2)!);
        if (index >= current.length) return null;
        current = current[index];
      }
    }
    return current;
  }

  bool _isJsonRule(String rule) =>
      rule.startsWith(r'$.') || rule.startsWith('@json:');

  String _selector(String rule) {
    var q = rule.trim();
    q = q.replaceAllMapped(
      RegExp(r'\bclass\.([a-zA-Z0-9_-]+)'),
      (m) => '.${m.group(1)}');
    q = q.replaceAllMapped(
      RegExp(r'\bid\.([a-zA-Z0-9_-]+)'),
      (m) => '#${m.group(1)}');
    q = q.replaceAllMapped(
      RegExp(r'\btag\.([a-zA-Z0-9_-]+)'),
      (m) => m.group(1)!);
    return q;
  }

  List<dynamic> _list(dynamic input, String rule) {
    if (_isJsonRule(rule)) {
      final result = _jsonpath(input, rule);
      return result is List ? result : result == null ? [] : [result];
    }
    final doc = html_parser.parse(input is String ? input : '');
    return doc.querySelectorAll(_selector(rule.split('@').first));
  }

  String _string(dynamic input, String rule) {
    if (_isJsonRule(rule)) {
      return (_jsonpath(input, rule) ?? '').toString().trim();
    }
    final parts = rule.split('@');
    final attribute = parts.length > 1 ? parts.last : 'text';
    final selector = _selector(parts.length > 1
        ? parts.sublist(0, parts.length - 1).join(' ')
        : rule);
    dynamic node = input;
    if (selector.trim().isNotEmpty) {
      try { node = input.querySelector(selector); }
      catch (_) { node = null; }
    }
    if (node == null) return '';
    if (attribute == 'href' || attribute == 'src' ||
        attribute == 'content') {
      return (node.attributes?[attribute] ?? '').toString().trim();
    }
    if (attribute == 'html') return node.innerHtml?.toString() ?? '';
    return (node.text ?? '').toString().trim();
  }

  Future<List<ArcRuleBook>> search(String keyword) async {
    if (!source.enabled || !source.compatible) return const [];
    final urlTemplate = (source.raw['searchUrl'] ?? '').toString();
    final url = _safe(urlTemplate.replaceAll(
        '{{key}}', Uri.encodeQueryComponent(keyword)));
    final response = await _get(url);
    final group = Map<String, dynamic>.from(source.raw['ruleSearch'] as Map);
    final listRule = (group['bookList'] ?? '').toString();
    final body = _isJsonRule(listRule) ? jsonDecode(response) : response;
    final entries = _list(body, listRule);
    final output = <ArcRuleBook>[];
    for (final item in entries.take(40)) {
      final title = _string(item, (group['name'] ?? '').toString());
      final author = _string(item, (group['author'] ?? '').toString());
      final bookUrl = _string(item, (group['bookUrl'] ?? '').toString());
      if (title.isEmpty || bookUrl.isEmpty) continue;
      try {
        output.add(ArcRuleBook(title, author, _safe(bookUrl,url), source));
      } catch (_) {}
    }
    return output;
  }

  Future<List<ArcRuleChapter>> chapters(ArcRuleBook book) async {
    final details = await _get(_safe(book.url.toString()));
    final info = source.raw['ruleBookInfo'];
    var toc = book.url;
    if (info is Map && info['tocUrl'] is String) {
      final path = _string(html_parser.parse(details), info['tocUrl'] as String);
      if (path.isNotEmpty) toc = _safe(path, book.url);
    }
    final tocBody = await _get(toc);
    final rules = Map<String, dynamic>.from(source.raw['ruleToc'] as Map);
    final listRule = (rules['chapterList'] ?? '').toString();
    final data = _isJsonRule(listRule)
        ? jsonDecode(tocBody) : tocBody;
    final entries = _list(data,listRule);
    final items = <ArcRuleChapter>[];
    for (final item in entries.take(3000)) {
      final title = _string(item, (rules['chapterName'] ?? '').toString());
      final path = _string(item, (rules['chapterUrl'] ?? '').toString());
      if (title.isEmpty || path.isEmpty) continue;
      try { items.add(ArcRuleChapter(title, _safe(path, toc))); }
      catch (_) {}
    }
    return items;
  }

  Future<String> content(ArcRuleChapter chapter) async {
    final body = await _get(_safe(chapter.url.toString()));
    final rules = Map<String,dynamic>.from(source.raw['ruleContent'] as Map);
    final rule = (rules['content'] ?? '').toString();
    final data = _isJsonRule(rule) ? jsonDecode(body) : html_parser.parse(body);
    final result = _string(data, rule);
    if (result.length < 20) {
      throw const FormatException('正文为空或未命中规则，不能算作下载成功');
    }
    return result;
  }
}

class ArcSourceRegistry extends ChangeNotifier {
  ArcSourceRegistry._();
  static final instance = ArcSourceRegistry._();
  final _sources = <ArcLegadoSource>[];
  bool _loaded = false;
  List<ArcLegadoSource> get sources => List.unmodifiable(_sources);
  static const key = 'arc_reader_legado_sources_v1';

  Future<void> load() async {
    if (_loaded) return;
    _loaded = true;
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(key);
    if (raw == null) return;
    try {
      final items = jsonDecode(raw);
      if (items is! List) return;
      for (final item in items) {
        if (item is! Map || item['raw'] is! Map) continue;
        final config = ArcLegadoSource.inspect(
          Map<String,dynamic>.from(item['raw'] as Map),
          enabled:item['enabled']==true,
        );
        if(config!=null && _sources.length<100) _sources.add(config);
      }
    } catch (_) {}
    notifyListeners();
  }

  Future<int> importJson(String input) async {
    if (input.length > 2*1024*1024) {
      throw const FormatException('书源 JSON 不得超过 2MB');
    }
    final data = jsonDecode(input);
    final items = data is List ? data : [data];
    var added = 0;
    for (final item in items) {
      if (item is! Map || _sources.length >= 100) continue;
      final entry = ArcLegadoSource.inspect(Map<String,dynamic>.from(item));
      if (entry == null) continue;
      final index = _sources.indexWhere((e) => e.id == entry.id);
      if (index >= 0) {
        _sources[index] = entry;
      } else {
        _sources.add(entry);
        added++;
      }
    }
    await save();
    return added;
  }

  Future<void> toggle(ArcLegadoSource source, bool value) async {
    if (!source.compatible) return;
    source.enabled = value;
    await save();
  }

  Future<void> remove(ArcLegadoSource source) async {
    _sources.remove(source);
    await save();
  }

  Future<void> save() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(key,
        jsonEncode(_sources.map((e) => e.toJson()).toList()));
    notifyListeners();
  }
}

class ArcSourceManagerPage extends StatefulWidget {
  const ArcSourceManagerPage({super.key});
  @override
  State<ArcSourceManagerPage> createState() => _ArcSourceManagerPageState();
}

class _ArcSourceManagerPageState extends State<ArcSourceManagerPage> {
  final manager = ArcSourceRegistry.instance;
  bool busy = false;
  String? note;
  @override
  void initState() {
    super.initState();
    unawaited(manager.load());
  }

  Future<void> _importText(String text) async {
    try {
      final count = await manager.importJson(text);
      if (mounted) setState(() =>
          note = '导入 $count 个新书源，部分复杂规则会保留但禁用');
    } catch (e) {
      if (mounted) setState(() => note = '导入失败：$e');
    }
  }

  Future<void> _local() async {
    if (busy) return;
    setState(() => busy = true);
    try {
      final result = await FilePicker.platform.pickFiles(
        type: FileType.custom, allowedExtensions: ['json'], withData:true);
      if (result == null || result.files.isEmpty) return;
      final file = result.files.single;
      if (file.size > 2*1024*1024) {
        throw const FormatException('书源文件超过 2MB');
      }
      final bytes = file.bytes;
      if (bytes == null) throw const FormatException('无法读取选中的书源文件');
      await _importText(utf8.decode(bytes));
    } catch (e) {
      if (mounted) setState(() => note='读取失败：$e');
    } finally {
      if(mounted) setState(() => busy = false);
    }
  }

  Future<void> _network() async {
    final input = TextEditingController();
    final url = await showDialog<String>(
      context:context,
      builder:(dialog)=>AlertDialog(
        title: const Text('网络导入 JSON'),
        content:TextField(controller:input,autofocus:true,
          keyboardType:TextInputType.url,
          decoration:const InputDecoration(hintText:'https://.../sources.json')),
        actions:[
          TextButton(onPressed:()=>Navigator.pop(dialog),
            child:const Text('取消')),
          FilledButton(onPressed:()=>Navigator.pop(dialog,input.text),
            child:const Text('导入')),
        ],
      ),
    );
    input.dispose();
    if(url==null || url.isEmpty || busy) return;
    final uri = Uri.tryParse(url);
    if(uri==null || uri.scheme!='https' || uri.host.isEmpty ||
      uri.hasPort && uri.port != 443 || uri.userInfo.isNotEmpty ||
      uri.host=='localhost' || InternetAddress.tryParse(uri.host)!=null) {
      setState(()=>note='仅支持公开 HTTPS JSON 地址');
      return;
    }
    setState(()=>busy=true);
    final client=HttpClient()..connectionTimeout=const Duration(seconds:12);
    try {
      final req=await client.getUrl(uri).timeout(const Duration(seconds:18));
      req.followRedirects=false;
      final reply=await req.close().timeout(const Duration(seconds:20));
      if(reply.isRedirect || reply.statusCode!=200) {
        throw const FormatException('下载失败或发生跳转');
      }
      const max=2*1024*1024;
      final bytes=<int>[];
      await for(final chunk in reply.timeout(const Duration(seconds:25))) {
        bytes.addAll(chunk);
        if(bytes.length>max)throw const FormatException('文件超过 2MB');
      }
      await _importText(utf8.decode(bytes));
    } catch(e) {
      if(mounted)setState(()=>note='导入失败：$e');
    } finally {
      client.close(force:true);
      if(mounted)setState(()=>busy=false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar:AppBar(title:const Text('书源管理')),
    body:AnimatedBuilder(
      animation:manager,
      builder:(context,_) => ListView(
        padding:const EdgeInsets.fromLTRB(18,12,18,28),
        children:[
          Row(children:[
            Expanded(child:JellyTapSurface(onTap:busy?null:_local,
              child:const Padding(padding:EdgeInsets.all(13),
                child:Row(children:[
                  Icon(CupertinoIcons.doc),SizedBox(width:8),
                  Text('本地导入'),
                ])))),
            Expanded(child:JellyTapSurface(onTap:busy?null:_network,
              child:const Padding(padding:EdgeInsets.all(13),
                child:Row(children:[
                  Icon(CupertinoIcons.cloud_download),SizedBox(width:8),
                  Text('网络导入'),
                ])))),
          ]),
          if(busy) const LinearProgressIndicator(minHeight:2),
          if(note!=null)Padding(padding:const EdgeInsets.all(12),
            child:Text(note!)),
          const SizedBox(height:12),
          const Text('兼容范围：简单 GET + CSS/JSONPath。JS、WebView、XPath、正则和登录规则不会执行。',
            style:TextStyle(fontSize:12,color:Colors.grey)),
          const SizedBox(height:12),
          for(final source in manager.sources)
            Card(child:ListTile(
              title:Text(source.name, maxLines:1,
                overflow:TextOverflow.ellipsis),
              subtitle:Text(source.compatible
                  ? (source.enabled ? '已启用 · 基础解析' : '基础规则兼容 · 待启用')
                  : '暂不兼容：${source.issues.join('；')}',
                maxLines:3,overflow:TextOverflow.ellipsis),
              trailing:Row(mainAxisSize:MainAxisSize.min,children:[
                Switch(value:source.enabled,onChanged:source.compatible
                  ? (v)=>manager.toggle(source,v) : null),
                IconButton(
                  icon:const Icon(CupertinoIcons.trash,size:17),
                  tooltip:'删除书源',
                  onPressed:()=>manager.remove(source)),
              ]),
            )),
          if(manager.sources.isEmpty)
            const Padding(padding:EdgeInsets.all(24),
              child:Center(child:Text('尚未导入书源'))),
        ],
      ),
    ),
  );
}
