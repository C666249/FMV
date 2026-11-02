# FoldFrame Android CI
Checkout: success
Unpack: success
Commit source: success
Java: success
Android SDK: success
Platform: success
Gradle: success
Build result: success
Commit: 451790de4d6070aadf5fb52a35ce946b2332a06d
Run ID: 41393576439
Run URL: https://github.com/C666249/personal-app-stack/actions/runs/41393576439

## Last log lines
~~~

Welcome to Gradle 8.11.1!

Here are the highlights of this release:
 - Parallel load and store for Configuration Cache
 - Java compilation errors at the end of the build output
 - Consolidated report for warnings and deprecations

For more details see https://docs.gradle.org/8.11.1/release-notes.html

Starting a Gradle Daemon (subsequent builds will be faster)
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:mergeDebugNativeDebugMetadata NO-SOURCE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:generateDebugResValues
> Task :app:checkDebugAarMetadata
> Task :app:mapDebugSourceSetPaths
> Task :app:generateDebugResources
> Task :app:createDebugCompatibleScreenManifests
> Task :app:extractDeepLinksDebug
> Task :app:mergeDebugResources
> Task :app:processDebugMainManifest
> Task :app:packageDebugResources
> Task :app:parseDebugLocalResources
> Task :app:processDebugManifest
> Task :app:processDebugManifestForPackage
> Task :app:javaPreCompileDebug
> Task :app:mergeDebugShaders
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:mergeDebugAssets
> Task :app:compressDebugAssets
> Task :app:desugarDebugFileDependencies
> Task :app:processDebugResources
> Task :app:checkDebugDuplicateClasses
> Task :app:compileDebugKotlin
> Task :app:mergeExtDexDebug

> Task :app:compileDebugKotlin
w: file:///home/runner/work/personal-app-stack/personal-app-stack/apps/foldframe/app/src/main/java/dev/foldframe/atelier/MainActivity.kt:83:16 'var statusBarColor: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/personal-app-stack/personal-app-stack/apps/foldframe/app/src/main/java/dev/foldframe/atelier/MainActivity.kt:84:16 'var navigationBarColor: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/personal-app-stack/personal-app-stack/apps/foldframe/app/src/main/java/dev/foldframe/atelier/MainActivity.kt:85:26 'var systemUiVisibility: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/personal-app-stack/personal-app-stack/apps/foldframe/app/src/main/java/dev/foldframe/atelier/MainActivity.kt:85:65 'static field SYSTEM_UI_FLAG_LIGHT_STATUS_BAR: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/personal-app-stack/personal-app-stack/apps/foldframe/app/src/main/java/dev/foldframe/atelier/MainActivity.kt:85:118 'static field SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/personal-app-stack/personal-app-stack/apps/foldframe/app/src/main/java/dev/foldframe/atelier/MainActivity.kt:280:40 'val Icons.Filled.MenuBook: ImageVector' is deprecated. Use the AutoMirrored version at Icons.AutoMirrored.Filled.MenuBook.

> Task :app:compileDebugJavaWithJavac NO-SOURCE
> Task :app:dexBuilderDebug
> Task :app:mergeDebugGlobalSynthetics
> Task :app:processDebugJavaRes
> Task :app:mergeLibDexDebug
> Task :app:mergeProjectDexDebug
> Task :app:mergeDebugJniLibFolders
> Task :app:mergeDebugNativeLibs

> Task :app:stripDebugDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:mergeDebugJavaResource
> Task :app:validateSigningDebug
> Task :app:writeDebugAppMetadata
> Task :app:writeDebugSigningConfigVersions
> Task :app:packageDebug
> Task :app:createDebugApkListingFileRedirect
> Task :app:assembleDebug
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/android_build-1793596930477.json

BUILD SUCCESSFUL in 4m 37s
35 actionable tasks: 35 executed
~~~
