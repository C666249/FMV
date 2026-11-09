# Arc Reader Native 2.1.0

This release starts from the [official Wenku8 Flutter v0.5.6 tag](https://github.com/mikufoxxx/Wenku8_Flutter/releases/tag/v0.5.6), commit `24a31d1`. The public tag is a partial source snapshot. The build restores missing Dart modules from [Wenku8 Flutter Next](https://github.com/yingxue6688/Wenku8_Flutter_Next/tree/50deba87938a188e5616c81e81be6a1db1b27d21) and missing preview and report art from the [Myfel1ne archive](https://github.com/Myfel1ne/Wenku8_Flutter/tree/1f54fa09f6aba16f810d47e77caa76235d519e0d). Both are pinned in the workflow. The official snapshot supplies the shelf, search and book-opening animation code.

The original search UI queries the local shelf and the enabled online sources. The built-in Shuhai source searches the public catalog, follows its pagination and reads public chapter pages. Results are labelled by source and actions. Idejian entries open on the provider's platform. The application package includes selectors and links. The source manager lets users disable the built-in adapter or add compatible Legado rules.

Android release package `com.c666249.arc_reader`, version code `10`. The distribution workflow enforces the same SHA-256 certificate as version 2.0.0. Unconfigured Actions runners produce an explicitly unsigned staging artifact for signing with the existing release key.
