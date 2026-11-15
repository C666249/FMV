# FMV-ICON-SEMANTIC-FIRST-001 · 图标优先与信息密度

状态：documented。适用于所有 FMV App 和 Web 项目。

用户明确要求：对于书签、收藏、词书、筛选、眼睛、返回等可识别的高频操作，优先高质量 SVG Path、Android VectorDrawable、Compose Canvas 图标，避免每一个按钮都写冗长句子。禁止任何 Unicode 字符冒充图标。

1. 图标语义必须与对象一一对应：书签=加入生词本、书堆=加入词书、星标=收藏、眼睛=显示/遮挡。不可只靠颜色区分操作。
2. 触控至少 44–48dp。必须提供 contentDescription / Compose semantics 和 Tooltip/长按解释；按压、已选、不可用状态要可见且具有动画过程。
3. 同组图标的描边、尺寸和背景风格统一；颜色遵从页面主题，不能按动作随机换色。
4. 不可逆/不明确的操作需要短文字或确认弹层，不能为了精简隐藏必要解释。
5. 单词、词性、释义属于正文信息，应维持可读的层次和字号；精简的是冗余操作文案，不是关键内容。

Lexi v1.8 实现：MainActivity 的 semanticIcon 和 drawable/lexi_ic_bookmark.xml、lexi_ic_books.xml、lexi_ic_star.xml。
验收：只看图标就可识别高频操作，屏幕阅读器可朗读操作，长按可解释，状态切换连续，且绝无字符图标。