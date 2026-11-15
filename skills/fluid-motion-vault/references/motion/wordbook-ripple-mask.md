# FMV-MODE-RIPPLE-MASK-001 · 水波切换词书遮蔽模式

状态：extracted-beta · Lexi v1.8 原生 Android 实现。

点击词书标题栏的真实眼睛矢量图标，以点击中心发起径向扩散纸幕；完全遮盖视口后刷新同一词书数据的模式，随后纸幕淡出显示新页面。普通释义/遮蔽模式禁止硬切和空白闪屏，减少动态效果时退化为即时切换。

遮蔽层高度约 34dp，不是撑满卡片的大矩形。底层中文释义保持同一 TextView，上层浅绿纸片滑出约 420ms，重复点击约 350ms 滑回。每词以词书 ID 和 word 绑定 reveal 状态，不能切换后错行或丢记录。

页面模式切换不得改动 SQLite 用户词书关系、收藏或生词状态；图标必须具有 Tooltip 与读屏语义。

源码：RippleTransitionView.java / MainActivity.bookMaskStrip。组合 FMV-MASK-SLIDE-001 与 FMV-ICON-SEMANTIC-FIRST-001。