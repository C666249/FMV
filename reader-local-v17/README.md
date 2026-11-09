# Arc Reader 1.7.0

Arc Reader builds on the Wenku8 Flutter source. The pinned source and overlays from the 1.6.0 release provide the base for this update. The 3D shelf, reader, search motion and local import paths are reused. The app opens on the bookshelf without the discovery tab or an account entry.

- Search the English and Chinese classics catalogues, approved custom sources and the web novel publisher index from the bookshelf. Search results identify the available action. Publisher entries for 仙逆, 诡秘之主 and 蛊真人 point to the linked editions. The last is the WebNovel English translation.
- Chinese Wikisource uses supported search modules and exports via WS Export. LifeBook’s licensed Chinese edition of 雪月 is available as a verified EPUB. The EPUB comes from the original release and its SHA-256 is checked before import.
- Tap a compatible custom source in source management to check search, contents and first-chapter text. The app supports a subset of Legado HTTPS GET/CSS/JSONPath rules. The source engine does not execute JavaScript or handle sign-ins.
- Use the existing local import action for local books or the HTTPS file import action for directly downloadable EPUB/TXT.

## Source evaluation

| Project | Integration |
| --- | --- |
| [Wenku8 Flutter](https://github.com/mikufoxxx/Wenku8_Flutter) | GPLv3 reader UI, bookshelf and import base. The compatible public snapshot used by v1.6 is pinned at [e3f8270](https://github.com/P5UEDGK/Wenku8_Flutter/tree/e3f82709f562808e66cb6ee0ed5fddad28f4b507). |
| [Legado](https://github.com/gedoor/legado) and [Tickmao Novel](https://github.com/tickmao/Novel) | Rule format and collection reference. Rules are separate from book files. Every user-added rule needs compatibility and access checks. |
| [NovelVerse](https://github.com/sssst1118/novel-verse) | References the same rule ecosystem and uses a FastAPI service. Arc Reader uses its own on-device adapters. |
| [Shuka](https://github.com/seizue/Shuka) | A .NET tool with chapter-to-EPUB flows. Its site list offers no permission to redistribute works. |
| [Gutendex](https://github.com/garethbjohnson/gutendex), [WS Export](https://wikisource.org/wiki/Wikisource:WS_Export) and [LifeBook](https://github.com/SaberOnGo/public-domain-books-translation) | Catalog or release files connect to the existing EPUB import path. |

## Build and signing

Apply the 1.1–1.6 overlays in workflow order, then run `git -C upstream apply ../reader-local-v17/source.patch` from the repository root. Use Flutter 3.41.5, JDK 17 and Android SDK 36. Android package `com.c666249.arc_reader` and the original reading data paths carry forward. This version uses versionCode 8. Use the established release keystore via the untracked `android/key.properties` file or the established `ARC_READER_*` Actions secrets. Android release builds check the certificate fingerprint against v1.6. The explicitly requested unsigned CI staging mode must be signed with the original certificate before it can be distributed. Preserve the source license and notices.
