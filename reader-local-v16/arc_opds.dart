import 'dart:async';
import 'dart:io';
import 'package:xml/xml.dart';

class ArcOpdsItem {
  const ArcOpdsItem(this.title,this.author,this.url);
  final String title,author;
  final Uri url;
}

/// Atom OPDS1 acquisition parsing, no login/DRM. XML OPDS is being sunset by
/// Gutenberg; leave adapter isolated for an OPDS2 migration.
abstract final class ArcOpdsCatalog {
  static Future<List<ArcOpdsItem>> search(String keyword) async {
    final uri=Uri.https('www.gutenberg.org','/ebooks/search.opds/',{
      'query':keyword,
    });
    final client=HttpClient()..connectionTimeout=const Duration(seconds:12);
    try {
      final request=await client.getUrl(uri).timeout(const Duration(seconds:18));
      request.followRedirects=false;
      request.headers.set(HttpHeaders.userAgentHeader,'ArcReader/1.6 OPDS');
      final response=await request.close().timeout(const Duration(seconds:25));
      if(response.statusCode!=200 || response.isRedirect) {
        throw HttpException('OPDS 返回 ${response.statusCode}');
      }
      if(response.contentLength>2*1024*1024) {
        throw const FormatException('OPDS 目录过大');
      }
      final body=await response.transform(const SystemEncoding().decoder).join()
        .timeout(const Duration(seconds:30));
      if(body.length>2*1024*1024) {
        throw const FormatException('OPDS 目录过大');
      }
      final doc=XmlDocument.parse(body);
      final items=<ArcOpdsItem>[];
      for(final entry in doc.findAllElements('entry')) {
        final title=entry.findElements('title').map((e)=>e.innerText)
            .firstOrNull?.trim() ?? '';
        final author=entry.findAllElements('name')
            .map((e)=>e.innerText).firstOrNull?.trim() ?? '';
        if(title.isEmpty)continue;
        for(final link in entry.findElements('link')) {
          final mime=link.getAttribute('type')??'';
          final relation=link.getAttribute('rel')??'';
          if(!mime.startsWith('application/epub+zip') ||
            !relation.contains('acquisition'))continue;
          final address=link.getAttribute('href')??'';
          final uri=Uri.tryParse(address);
          if(uri==null||uri.scheme!='https' ||
             !['gutenberg.org','www.gutenberg.org'].contains(uri.host))continue;
          items.add(ArcOpdsItem(title,author,uri));
          break;
        }
      }
      return items.take(40).toList();
    }finally{client.close(force:true);}
  }
}
