# Arc Reader Native 2.0

This branch starts directly from [the upstream Wenku8 Flutter source at ebcd7f1](https://github.com/mikufoxxx/Wenku8_Flutter/tree/ebcd7f1891b54a92fc045c372974d70ec829f10a). The build applies one patch to the upstream checkout. It uses the original bookshelf search entry, expansion animation, search results, cover flight, book reader and file import.

- The bookshelf search queries the local shelf and multiple online sources for titles and authors. The original search tab and animation widgets are preserved.
- Built-in results include verified publisher entries, four Chinese classics, Project Gutenberg, Chinese Wikisource and the licensed Chinese EPUB of Snowmoon. The publisher entries show the official editions for 仙逆, 诡秘之主 and 蛊真人, whose WebNovel edition is in English.
- Source management accepts compatible Legado JSON rules for sources the user has rights to access. Tap an imported source to check search, chapters and first-chapter content. HTTPS EPUB/TXT links and the original local import flow are available.
- The app uses Android package `com.c666249.arc_reader`, version code 9 and the established signing certificate. Release signing checks the certificate against the established fingerprint. No key material is part of the patch.

## Build

Use Flutter 3.41.5, JDK 17 and Android SDK 36. Clone the pinned upstream commit, apply `source.patch` using Git, and set up `android/key.properties` with the established release keystore. Run `flutter pub get` and `flutter build apk --release --target-platform android-arm64`. The workflow also supports unsigned staging explicitly when the fixed signing secrets are unavailable.

## Book source evaluation

| Candidate | Integration |
| --- | --- |
| [Legado](https://github.com/gedoor/legado), [Tickmao Novel](https://github.com/tickmao/Novel) | Configuration formats. The app supports simple HTTPS GET, CSS and JSONPath with a source test. |
| [NovelVerse](https://github.com/sssst1118/novel-verse), [Shuka](https://github.com/seizue/Shuka) | Chapter and EPUB pipeline references. Source rules and book rights need separate checks. |
| [Gutendex](https://github.com/garethbjohnson/gutendex), [WS Export](https://wikisource.org/wiki/Wikisource:WS_Export), [LifeBook](https://github.com/SaberOnGo/public-domain-books-translation), [文硕阁](https://github.com/zhpelo/wenshuoge) | Catalogue and download adapters run on-device. Only four curated classics from 文硕阁 are indexed. |

The public snapshot omits separate Flutter artwork files. This branch uses the matching artwork already shipped in the original Android widget resources for reading theme previews and report exports.
