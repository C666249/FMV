# Wenku8 Flutter v0.5.6 · 玻璃材质、控件与锚点形变

**来源**：原作者 [mikufoxxx/Wenku8_Flutter](https://github.com/mikufoxxx/Wenku8_Flutter)，固定源码 commit `24a31d15093fbdab2131872fcfbd97d1801da98d`。这是 **documented reference**：只保存 Motion DNA / 映射 / 移植说明；没有在 FMV 中复刻或复制原项目源码；真机行为不标 verified。

**设计主张**：可交互玻璃是带状态的前景材料，而不只是加了 BackdropFilter 的半透明卡片；先锁定真实按钮/命中区域，再处理材质连续性。

**共性约束**：保留 Object Identity；从当前 presentation state 中断并 Retarget；Reduced Motion 下保留功能但去掉空间性弹动；正文/按钮仍具可访问性；不要在独立胶囊/菜单/列表中重复采样造成性能浪费。

## FMV-WK8-GLASS-001 · 玻璃交互面（Interactive Liquid Glass Surface）

- **对象 / 入口**：`LiquidGlass`；**触发**：按钮闲置 → 按下 → 松手。
- **状态 / 变形**：同一玻璃面随接触改变 scale、activation、touchPosition；材质保持圆角和触点身份，不在每一层额外叠高斯模糊。。
- **Motion DNA**：主按钮、圆形操作入口、底栏表面
- **适用**：高密度列表每个条目都用实时折射；会增加采样成本；**避免**：Flutter 保留 LiquidGlass 的 pointer/haptic 与一层 optics；Compose 用 RenderEffect/绘制降级，默认静态奶白 tint。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:663-809](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L663-L809)。

## FMV-WK8-GLASS-002 · 图标按钮弹性触感（Glass Icon Button Press Feedback）

- **对象 / 入口**：`GlassIconButton`；**触发**：点击顶部云朵/返回/设置图标。
- **状态 / 变形**：46×46 外层命中与 21px 左右图标分离；按下通过共享液面和 haptic 反馈，图标不与父路由二次动画叠加。。
- **Motion DNA**：顶栏操作、下载入口、设置齿轮
- **适用**：把图标缩小同时缩小命中区；**避免**：在 Flutter 保留 Semantics/Tooltip + 可配置 haptic；Web 需 keyboard button 与 focus-visible。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:834-939](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L834-L939)。

## FMV-WK8-GLASS-003 · 按钮长成菜单（Anchored Glass Menu Morph）

- **对象 / 入口**：`GlassMenuAnchor / showGlassMenu`；**触发**：按钮点击 → 菜单展开 / 返回。
- **状态 / 变形**：从触发控件 RenderBox 转换到 Navigator Overlay 坐标；源按钮在飞行期间保持占位并隐藏，菜单由该几何原点长出，反向收回同一锚点。。
- **Motion DNA**：下载格式、筛选、快速操作菜单
- **适用**：用整页 context 打开，否则弹层从屏幕中部凭空出现；禁止双层玻璃残影；**避免**：Flutter 用 GlobalKey.currentContext + GlassMenuAnchor；Compose 使用 onGloballyPositioned 与 Popup/LayoutCoordinates；关闭时保留触发器位置。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:1968-2096](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L1968-L2096)。

## FMV-WK8-GLASS-004 · 菜单行错峰释放（Glass Menu Progressive Reveal）

- **对象 / 入口**：`GlassMenuContents / GlassMenuItem`；**触发**：锚定菜单展开后各选项显现。
- **状态 / 变形**：玻璃面先舒展，内部选项通过 ArchivePart 的 start=.06+order×.025 按短错峰展开；语义和点击目标全程有效，顺序受控。。
- **Motion DNA**：2–6 个动作项的玻璃菜单
- **适用**：数十个选项逐项无限延迟；数据先被展示动画阻断；**避免**：Flutter ArchivePart/RenderObject；Native 用有限 stagger，总时长受控且允许快速关闭。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:2208-2328](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L2208-L2328)。

## FMV-WK8-GLASS-005 · 抽屉式玻璃 Sheet（Anchored Jelly Sheet Transition）

- **对象 / 入口**：`_showGlassOverlay / GlassOverlayTransition`；**触发**：点击筛选/操作后打开设置面板。
- **状态 / 变形**：区分 menu 与 sheet；有触发源时借用源面材质和几何，非锚定 sheet 走 ArchivePlane；布局同时考虑安全区和关闭手势。。
- **Motion DNA**：筛选面板、阅读偏好、底栏上方工具抽屉
- **适用**：把所有对话框都做成按钮锚定弹层；大表单会挤坏屏幕；**避免**：Flutter 复用 PopupRoute + CapturedThemes；Compose 使用 Dialog/Popup 与物理锚点；保留障碍层与返回键。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:2098-2149](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L2098-L2149)。

## FMV-WK8-GLASS-006 · 药丸按钮和文字按钮（Pill / Text Button Affordance）

- **对象 / 入口**：`GlassPillButton / GlassTextButton`；**触发**：按下 CTA、选择细分操作。
- **状态 / 变形**：胶囊轮廓、内容排版和微压缩同一节奏；selected 状态独立于 pressed，文本层不随玻璃材质独立漂移。。
- **Motion DNA**：底部主操作、二级筛选、阅读操作
- **适用**：把所有动词都放入巨大玻璃胶囊而破坏信息密度；**避免**：复制对象状态机，不复制业务按钮回调；维持 44dp 左右最小触控空间。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:1147-1349](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L1147-L1349)。

## FMV-WK8-GLASS-007 · 玻璃开关与滑块（Glass Switch and Slider Contact）

- **对象 / 入口**：`AppGlassSwitch / AppGlassSlider`；**触发**：拖动滑块、切换选项。
- **状态 / 变形**：直接操控优先，拖动反馈跟手；松手时才做 settle；当前数值/disabled 状态不依赖反光来辨识。。
- **Motion DNA**：阅读器字重/透明度/动效强度设置
- **适用**：在滑动中重建整张设置页或把触点抖成难以精确调节；**避免**：Flutter Slider/Switch 的语义保留，几何与材质层解耦。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/glass_controls.dart:11-281](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_controls.dart#L11-L281)。

## FMV-WK8-GLASS-008 · 玻璃分段高亮（Liquid Glass Segmented Control）

- **对象 / 入口**：`AppGlassSegments<T>`；**触发**：点击分类选项/搜索字段。
- **状态 / 变形**：根据字体与 TextScaler 测量高度和单元格宽度，预留选中胶囊膨胀余量；移动的是同一个选中材料，不是重建每个标签。。
- **Motion DNA**：搜索书名/作者/标签切换、少量 Tab
- **适用**：文本太长、文本缩放后截断；和 FMV-JellyRadio 混为一谈；**避免**：保留独立的 value→index 映射、HapticCue.selection 和响应式宽度；Web/Compose 重新测量。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/glass_controls.dart:282-371](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_controls.dart#L282-L371)。

## Arc Reader 改版搜索页参照

录屏中「书名 / 作者 / 标签 / ID」的单一高亮胶囊切换，可优先映射本文件 `FMV-WK8-GLASS-008`。这只是 **Arc Reader 的实际使用案例**，不创建第二个重复的 LiquidGlassSegmented 基础模式。搜索提示文本与结果骨架态属于 `FMV-WK8-SEARCH-002` 的业务层联动，详见 [Arc Reader 搜索四 Tab 录屏案例](../case-studies/arc-reader-search-segment.md)。未取得该改版对应的完整可编辑源码前，不声称任何时长、弹簧参数或触觉实现与上游完全相同。

## 集成验收（Acceptance Criteria）

1. 使用原项目的实际入口验证触发对象、正反向动作和滚动中重入；不把源截图误当作动效录屏。
2. 连续点击两次、快速返回、切换方向、屏幕旋转和大字体下不跳点、不掉焦点、不丢内容。
3. Reduce Motion 开启后所有状态仍可到达；重复 30 次后无重复 Overlay、未释放 ticker、遮挡层或滚动重置。
4. 性能等级仅为源码分析，没有跨平台复刻与手机 FPS/电量实测；若要 App Forge 可执行组件，请另建源码/测试并提升 level。
