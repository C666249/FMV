# FMV Motion Lab · 原生动效与视觉规范

**从 v1.4 起强制遵守。**

1. **图标：禁止字符伪图标。** 不能使用 `Text("↗")`、`Text("⌄")`、`Text("→")` 等。所有箭头、关闭、展开、收藏、分享、下载与导航图标统一使用 `FmvLineIcon` 的矢量路径。
2. **Nexa 优先：** 层级展开与箭头旋转参考 `C666249/Nexa/ui/todo.html` 的 checklist 动画：从当前像素高度展开，关闭时内容不断层，子项按顺序出现／反向收起；Chevron 采用弹簧旋转。
3. **分类丝带导航：** `RibbonGlideTabs` 不显示默认点击灰色 ripple/shadow。通过 `clickable(indication = null, interactionSource = remember { MutableInteractionSource() })` 去掉按压阴影。保留标签栏最下方的细墨色伸展丝带。
4. **配色：** 暖白 `#FAFAFB`、云灰 `#F4F5F7`、石墨 `#24262B`、冷灰 `#858B94`、冷雾蓝 `#7B899D`。演示卡片严禁肉粉色 `#E9D5C8` 和米褐色 `#AA8067` 等与主视觉冲突的大块配色。
5. **实现与交付：** 所有新增动效必须是可触发的真实 Compose 交互；FMV 参考源码导出对应本版实现；新增 native demo 时优先基于 Nexa/FlowLedger 已归档的原始代码，非现成的才独立设计。
6. **发布：** 必须通过 GitHub Actions APK 编译与 SHA-256 校验，公开 Release 链接经过实际检查后才能分享，不要把只提交了源码当成已交付。
