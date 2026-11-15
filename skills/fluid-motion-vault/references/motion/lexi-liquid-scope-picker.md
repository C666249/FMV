# FMV-SCOPE-GLASS-CASCADE-001 · 玻璃胶囊词书范围选择器

状态：extracted-beta · 来源 Lexi v1.7.0，Android View 原生实现；用户手机未做真机验收。

## Motion DNA

- **状态身份连续**：右上角 42–48dp 胶囊是一个可展开的真实对象；点击后从触发点位置开始放大成圆角面板，而不是直接显示 Dialog。
- **同步改变几何**：宽度约 48→238dp、高度 48→依据选项数最多 350dp；动画曲线 395ms、单调缓出，右侧边缘固定，左边界向外生长；边框圆润、浅色多层渐变、高光描边与 elevation 呈现液态玻璃质感，不通过随机改变书页颜色或大面积模糊制造假质感。
- **级项逐联**：选项随面板生长依次 Alpha 0→1、Y -9dp→0；起始延迟约 105ms、步进 42ms；列表行数超过 6 时内容可滚动。
- **选择收合**：从列表底部开始逆序渐隐和轻上移，同时面板按当前实际宽高收缩为右侧 48dp 胶囊，最后回调设置新学习范围。避免先切换书又关闭旧弹层的瞬间闪烁。
- **稳定交互**：选中项明确以墨绿色浅底 + 字重区分；一键关闭、背景轻暗遮幕；无插件资产、无字符箭头，原生 Canvas 图标承载唯一入口。
- **降低动态效果**：无动画时立即展示完整可操作列表与清晰关闭流程。背后真实 Android 模糊未实现，不得标榜为系统级实时毛玻璃。
- **应用语义**：选择「全部 / 生词本 / 六级核心 / 自建词书」，切换只影响学习卡片的数据来源，不更改本地保存标记。按词书记忆独立复习进度。
- **性能**：至多渲染选项数而非单词数；用 ViewPropertyAnimator 和 ValueAnimator 做变形，尽量避免在选项显隐阶段反复进行业务数据库查询。

## Source

- apps/lexi/app/src/main/java/com/c666249/lexi/LiquidScopePicker.java
- apps/lexi/app/src/main/java/com/c666249/lexi/MainActivity.java 的 openScopePicker 方法
- https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/LiquidScopePicker.java

## 组合方式

可和 FMV-DISCLOSURE-CASCADE-001、FMV-SEARCH-GROW-CASCADE-001 混合；同一页面避免叠加两个全屏玻璃遮罩。与 Wenku8 的动画设计原则相通，但不直接复制其 GPL 源码。

## 验收边界

仍需用户在 MagicOS 上检查落位、手感、触屏关闭、屏幕安全区和选项数较多时的滚动行为；真机通过前不可称 verified。
