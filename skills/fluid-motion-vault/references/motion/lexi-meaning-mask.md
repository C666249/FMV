# FMV-MASK-SLIDE-001 · 词义遮蔽纸片滑动揭示

状态：documented（来源于 Lexi CET6 v1.2 生词本实际 Android View，用户截图确认动画观感好）。安卓源码在独立开发分支，真机帧率未测试。

## Motion DNA

- **两层身份一直存在**：底层完整中文释义 TextView，上层独立的不透明遮挡片 View。点击仅改变遮挡片位置，不更换中文 TextView 节点、不闪烁。
- **揭示**：上层遮挡沿局部 X 轴向左滑出至 -coverWidth - 8dp；时长 420ms；Android OvershootInterpolator tension .50；父卡高度不变，clipChildren=true 防止越界。
- **重新遮蔽**：保持同一遮挡片 Object Identity，滑回 X=0，350ms，OvershootInterpolator tension .2。新的点击必须从当前位置继续 Retarget，不重置再播。
- **交互**：点击整片区域可揭示或遮住。无需显示“轻触揭示释义”提示文字；使用 contentDescription 向读屏用户暴露“已遮蔽/已揭示”。
- **色彩**：遮挡颜色由当前主题提供；过程中不改底层和卡片颜色，不随机换色。
- **列表复用**：revealed state 以稳定 word ID 绑定；长释义使底层高度自适应，遮挡高度跟随容器；滚动不重播。
- **Reduced Motion**：关闭动画时直接设置遮挡最终位移，可读性不变。

## 组合关系

本模式不改变父容器高度，不替代 Nexa 的 FMV-DISCLOSURE-CASCADE-001；
也不切换卡片索引，不替代 FMV-CARD-SWAP-001 或 FMV-STUDY-DECK-360-001。
可以在生词列表中使用 MASK-SLIDE，在卡组里使用 STUDY-DECK-360，在详情中使用 DISCLOSURE-TODO + CASCADE。

## 源码与验收

- Android View：apps/lexi/app/src/main/java/com/c666249/lexi/MainActivity.java 的 cardRow。
- https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/MainActivity.java
- 验收：点击两次交替滑走/滑回；连续快速点击可中断反向；遮挡完全离开时内容没有换帧；没有可见字符提示，布局不跳高度；读屏语义明确。

保持本资产级别为 documented，直至独立组件真机与回归测试通过。
