# Wenku8 Flutter v0.5.6 · 入场编排、局部重排与反馈

**来源**：原作者 [mikufoxxx/Wenku8_Flutter](https://github.com/mikufoxxx/Wenku8_Flutter)，固定源码 commit `24a31d15093fbdab2131872fcfbd97d1801da98d`。这是 **documented reference**：只保存 Motion DNA / 映射 / 移植说明；没有在 FMV 中复刻或复制原项目源码；真机行为不标 verified。

**设计主张**：微动效是层级的提示，不是给每个元素乱加 bounce；父容器、标题、行内容、图标各有受控时间窗和渲染范围。

**共性约束**：保留 Object Identity；从当前 presentation state 中断并 Retarget；Reduced Motion 下保留功能但去掉空间性弹动；正文/按钮仍具可访问性；不要在独立胶囊/菜单/列表中重复采样造成性能浪费。

## FMV-WK8-MOTION-001 · 标题/细线逐层入场（Archive Part Clip Reveal）

- **对象 / 入口**：`ArchivePart / ArchiveReveal`；**触发**：页面切换 → 标题、地址、分隔线陆续出现。
- **状态 / 变形**：通过 start/end 窗口驱动局部 ClipPath/Translate；默认 start .08/end .72；不重绘底层玻璃面、让前景墨字保持清晰。。
- **Motion DNA**：分组标题、编号、分割线、小组件
- **适用**：给长篇正文每一行都重复 400ms 特效；**避免**：同一页面时钟供多个 Part，组件只消费各自 window，减少 widget rebuild。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/archive_motion.dart:31-69](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_motion.dart#L31-L69)。

## FMV-WK8-MOTION-002 · 异步结果批次级联（Loaded Content Sequence）

- **对象 / 入口**：`LoadedContentSequence / LoadedContentItem`；**触发**：搜索列表/目录一批数据到达。
- **状态 / 变形**：仅新加载批次从顶部轻微 release；历史批次保持静止，不让滚动列表每次 setState 都重播所有行。。
- **Motion DNA**：分页加载、目录初次成形
- **适用**：无限列表一口气给数千项 stagger；**避免**：批次记录 identity/进入序号，限制动画范围并可见性。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/motion_ui.dart:1193-1311](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L1193-L1311)。

## FMV-WK8-MOTION-003 · 依赖选项原位展开（Animated Option Section）

- **对象 / 入口**：`AnimatedOptionSection`；**触发**：开关启用 → 下方附属设置显现。
- **状态 / 变形**：同一组的高度由 SizeTransition 从当前状态展开，退出反向；与通用 FMV-DISCLOSURE-CASCADE-001 不同，它主要负责局部容器而非数行瀑布。。
- **Motion DNA**：高级参数、勾选后出现的子选项
- **适用**：只有开关状态时打开新页面破坏上下文；**避免**：布局真实释放空间，开启 Reduced Motion 直接显示。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/motion_ui.dart:1312-1376](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L1312-L1376)。

## FMV-WK8-MOTION-004 · 书架稳定对象补位（Library Reflow Without Relayout Flash）

- **对象 / 入口**：`LibraryReflowController / LibraryReflowRender`；**触发**：侧栏开详情、布局变宽、删除/筛选。
- **状态 / 变形**：记录旧对象位姿与新布局，稳定 ID 对齐，让移动只发生在绘制层；基于同一次复排，不在动画每一帧重建所有列表元素。。
- **Motion DNA**：多列书架、主从布局转换
- **适用**：丢掉旧 identity 后把项目重新加载并假装平滑；**避免**：Flutter 在 RenderProxyBox 做 transform；React 用 FLIP；快速反向保留当前位置。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/library_reflow.dart:6-353](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/library_reflow.dart#L6-L353)。

## FMV-WK8-MOTION-005 · 骨架图平滑交接正文（Skeleton → Content Handoff）

- **对象 / 入口**：`LoadingHandoff / _SkeletonRemainderRender`；**触发**：网络数据完成 → 实际页面被渲染。
- **状态 / 变形**：根据新内容几何接替骨架，先展示可读内容，再逐渐撤走剩余骨架；不突然闪白或二次进入。。
- **Motion DNA**：页面列表加载、网络图书详情
- **适用**：把骨架层和正文层同时完整显示造成双重文本残影；**避免**：数据到达才更新真实状态，动效仅解决视觉交接。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/loading_handoff.dart:6-208](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/loading_handoff.dart#L6-L208)。

## FMV-WK8-MOTION-006 · 悬浮状态提示收放（Transient Feedback Notice）

- **对象 / 入口**：`showNovelFeedback / NovelFeedbackNotice`；**触发**：操作成功/失败 → 小型反馈浮出收回。
- **状态 / 变形**：独立 OverlayEntry 与控件生命周期，位置/透明度小幅过渡； haptic 按状态触发，不能用装饰动画假报成功。。
- **Motion DNA**：加入书架、导入完成、错误反馈
- **适用**：通知堆成全屏 Modal 或频繁重叠闪烁；**避免**：悬浮层 pointer 规则和关闭逻辑需可控，适配系统播报。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_interactions.dart:128-382](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_interactions.dart#L128-L382)。

## 集成验收（Acceptance Criteria）

1. 使用原项目的实际入口验证触发对象、正反向动作和滚动中重入；不把源截图误当作动效录屏。
2. 连续点击两次、快速返回、切换方向、屏幕旋转和大字体下不跳点、不掉焦点、不丢内容。
3. Reduce Motion 开启后所有状态仍可到达；重复 30 次后无重复 Overlay、未释放 ticker、遮挡层或滚动重置。
4. 性能等级仅为源码分析，没有跨平台复刻与手机 FPS/电量实测；若要 App Forge 可执行组件，请另建源码/测试并提升 level。
