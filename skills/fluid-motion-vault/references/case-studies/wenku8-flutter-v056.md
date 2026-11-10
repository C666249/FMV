# Wenku8 Flutter v0.5.6 学习报告｜FMV v3.2.0 原版案例研究

> **审阅基线**：`24a31d15093fbdab2131872fcfbd97d1801da98d`（Wenku8 Flutter v0.5.6）；**收录等级**：documented / source-audited（静态源码分析），不是 Android 真机 1:1 验收。
> **FMV 主结论**：识别了 **34 个动效／控件资产**，分为六组；另沉淀 **8 条跨页面排版原则**。完整参数与移植陷阱见本目录的六份 motion 文件。

## 一、研究对象与可打开的原版案例

项目主页：[Wenku8 Flutter 官方仓库](https://github.com/mikufoxxx/Wenku8_Flutter)；固定版本：[本次审阅的 commit](https://github.com/mikufoxxx/Wenku8_Flutter/tree/24a31d15093fbdab2131872fcfbd97d1801da98d)；根许可证：[LICENSE](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/LICENSE)。这是原作者项目的代码与截屏，**FMV 未复制第三方完整 Dart 控件，也没有将截图/图片重新打包**。

| 原版页面实拍 / 原项目资产 | 关注结构 | 入口 |
|---|---|---|
| 发现页（Discovery） | Masthead、底部 Dock、书架／内容分组、搜索入口 | [官方 discovery.png](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/discovery.png) |
| 阅读页（Reader） | 长篇文本与固定 Chrome 分层、读书进度栏 | [官方 reader.png](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/reader.png) |
| 设置页（Settings） | 内容分组、控件密度、浅玻璃按钮 | [官方 settings.png](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/settings.png) |

注意：这三张是**静态截图而非动效录屏**。所有持续性、晃动、弹性、飞行轨迹等描述以固定 commit 源码为依据；不能仅凭截图宣称时间或物理参数已实机验证。

## 二、最值得迁移的六类模式（精读原版）

### 1. 按钮像一页纸长成弹层：不是 Popup 简单缩放

原版 [lib/app_ui.dart L1968–2096](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L1968-L2096) 的 `GlassMenuAnchor + showGlassMenu` 首先绑定**触发按钮自身**的 RenderBox，再映射到 Navigator Overlay 的坐标空间；[lib/motion_ui.dart L687–878](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L687-L878) 实现受锚点驱动的伸展。打开时让源按钮保持布局占位但隐藏表面，关闭时从当前进度反向还原。[lib/app_ui.dart L2208–2328](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L2208-L2328) 让菜单行错峰出现。

**复用公式：** 源对象身份 → 精确锚点 → 单一材质伸展 → 内部内容渐次释放 → 反向归位。**失败范例：** 用整页 `context` 打开，菜单就在画面中间凭空出现，这不属于原版体验。优先组件：`FMV-WK8-GLASS-003` + `004` + `005`。

### 2. 底部胶质 Dock：不是简单左右移动一个选中底色

原版 [lib/glass_dock.dart L79–116](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_dock.dart#L79-L116) 把位移、手指压力、拉伸变形和成员变化拆成不同控制器；[lib/glass_dock.dart L206–333](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_dock.dart#L206-L333) 使用 `SpringSimulation` 从当前数值接管触点，伸缩目标由速度计算，而不是按「换了几格」凭空加 bounce。[lib/app_ui.dart L808–833](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L808-L833) 的透镜与 Dock 保持同一个对象身份。

**复用公式：** 连续选中材质 + 拖拽跟手 + 速度驱动的短尾流 + 手松开回到离散槽位；用于音乐播放器、小说阅读器、个人工具 App。对应 `FMV-WK8-NAV-001/002/003`。它与已有的 `FMV-SEG-RUBBER-001` 相关，但额外涵盖 glass optics、dock membership 和拖动路径，不应把两者误写成同一个实现。

### 3. 顶栏 / 底栏 Sticky 玻璃：材质层与可交互层脱钩

原版 [lib/app_ui.dart L410–559](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L410-L559) 中，`ArchiveHeaderBar` 独立布局左右按钮和中间标题；`FrostedHeader` 把系统状态栏补偿、固定工具栏和下方 feather 渐隐合成一个顶部平面。`DockUnderlay` 见 [lib/app_ui.dart L564–587](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L564-L587)：视觉渐变不拦截触摸。

**复用公式：** 内容正常滚动 → Chrome 独立悬浮 → 后景经过渐变模糊 → 真实点击区不随内容翻动。**不要**在每张内容卡上、顶栏下和底栏上反复加多层 BackdropFilter。优先 `FMV-WK8-NAV-005/006`。

### 4. 封面从书架连续飞向详情，然后轻微落位

入口在 [lib/pages.dart L1560–1611](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L1560-L1611)；`PaperCoverRectTween` 见 [lib/motion_ui.dart L105–168](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L105-L168)，`PaperCoverPlane` 见 [lib/motion_ui.dart L173–263](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L173-L263)，`PaperCoverFlight` / `PaperCoverRender` 见 [lib/motion_ui.dart L264–682](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L264-L682)。关键不只是 Hero 的 Rect，而是**从 3D 书架现有的斜面、遮挡和落脚点出发**，接近终点时做有限弯折 / 接触收敛。源码 `NovelMotion` 设定封面前进约 `1000ms`、返回 `840ms`（[lib/motion_ui.dart L17–39](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L17-L39)）。其渲染使用 17 列近似纸张形变，而非随机 shake。

图片首帧处理见 [lib/cover_arrival.dart L9–165](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/cover_arrival.dart#L9-L165)：先解码、避免已经显示过的图回到 skeleton，再允许入场，防止用户感觉封面「又重来一次」。

**组合**：`FMV-WK8-COVER-001` + `002` + `003` + `004`；为高优先级复用范式。**切忌**删掉原封面后在详情页重新建一张不相关的图片。

### 5. 搜索图标向左铺展成整个搜索栏，下面的选项滑动切换

[lib/pages.dart L827–902](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L827-L902) 中，搜索从约 46 宽生长至整个容器，`NovelMotion.jelly(t)` 给出短促的横纵不同步变形；输入通过 OverflowBox 保持固定布局，展开期间不会随着剪裁反复排版。搜索下面「书名／作者／标签／ID」参考 [lib/pages.dart L937–966](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L937-L966) 和 [lib/glass_controls.dart L282–371](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_controls.dart#L282-L371)，由同一 selected value 控制胶囊位置。

搜索历史点击后 [lib/pages.dart L469–503](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L469-L503) 复用原工作区，不创建新的搜索路由。搜索叠层的可交互状态处理见 [lib/pages.dart L599–819](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L599-L819)。

**组合**：`FMV-WK8-SEARCH-001/002/003/004`。这套并不是四个孤立效果，而是**一个搜索模式 State Machine**：图标→横向生长→接受输入→字段切换→结果层→关闭返回主页面并保留滚动。

### 6. 页面每次切换时「小东西轻晃一下」的真实来源

[lib/archive_motion.dart L31–69](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_motion.dart#L31-L69) 的 `ArchivePart` 给细线、编号、标题不同的 reveal 时间窗；[lib/archive_motion.dart L273–430](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_motion.dart#L273-L430) 的 `ArchivePlaneTransition` 给新旧内容不同的浅斜方向运动，其中 incoming 偏移初始约 `(-24px, +12px)`，不是随机震动。[lib/motion_ui.dart L1193–1311](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L1193-L1311) 的异步批次 stagger 则只作用在新加载的项目上。

**复用公式：** 页面整体做一次短距离斜向换片；标题、编号、细线、卡片按少量错峰逐级进入；旧页面保留。**不要**给每行无穷 stagger，也不要在切回已有页面时重复跑所有数据加载动画。优先 `FMV-WK8-NAV-004` + `FMV-WK8-MOTION-001/002`。

## 三、34 个 FMV 独立模式如何查找

| 模式组 | 数量 | 详细原版案例与参数 |
|---|---:|---|
| `FMV-WK8-GLASS-001…008` | 8 | [玻璃按钮、菜单、弹层、Segmentation](../motion/wenku8-glass.md) |
| `FMV-WK8-NAV-001…006` | 6 | [底栏、Sticky Chrome、Retained Pane](../motion/wenku8-navigation.md) |
| `FMV-WK8-SEARCH-001…004` | 4 | [搜索条生长、字段切换、历史与结果](../motion/wenku8-search.md) |
| `FMV-WK8-COVER-001…007` | 7 | [封面飞行、纸张弯曲、书架、惯性](../motion/wenku8-cover-shelf.md) |
| `FMV-WK8-MOTION-001…006` | 6 | [分层入场、加载、重排、反馈](../motion/wenku8-content.md) |
| `FMV-WK8-READER-001…003` | 3 | [翻页、阅读抽屉、悬浮工具](../motion/wenku8-reader.md) |
| **合计** | **34** | 每项具备对象、状态、Motion DNA、适用/禁用、跨端、Reduced Motion、源码永久链接 |

跨页面版式不是额外凑成「动画组件」，请看 [8 条布局准则](../layout/wenku8-layout-system.md)。这是对设计思想的总结，不等同 34 个组件。

## 四、页面组织方法：为什么它整体上不显得像模板式 AI UI

原版的基础是**暖纸色、黑墨字、细分隔线、极短编号、真正服务于阅读内容的固定控制区**。[lib/archive_design.dart L1–44](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_design.dart#L1-L44) 指定温暖页面背景 `#F4F3EF`、浅色内容表面 `#FDFCFA`、panelRadius `4.0`、coverRadius `3.0`；[lib/archive_design.dart L45–236](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_design.dart#L45-L236) 把标题、短编号和章节标题组织成出版目录式分级。即使把动态效果全部关闭，这套布局仍可读。

- **层级 1：信息优先**。封面、书名、章节/进度是视觉主轴，不是「每段文字放进一个大卡片」。
- **层级 2：玻璃只服务导航和操作**。真实正文保持不透明、对比明显；玻璃集中用于顶部 Chrome、底部 Dock、弹层。
- **层级 3：运动从对象关系出发**。按压只在原位置缩一点；点击书籍则同一本封面穿过空间；点搜索则从搜索按钮生长。
- **层级 4：只动画正在变化的部分**。`ArchiveReveal`、`PaperCoverRender`、`LibraryReflowRender` 把重绘限制在局部 RenderObject，不每帧重建整个书架。
- **层级 5：宽屏不是简单拉宽手机版**。[lib/library_workspace.dart L125–239](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/library_workspace.dart#L125-L239) 支持约 1200 上限与宽屏主从双栏，浏览栏保持对象身份。
- **层级 6：输入、返回、键盘和滚动是统一动作链**。做完视觉过渡后必须验证交互状态是否也连续。

详见 [Wenku8 页面排版研究](../layout/wenku8-layout-system.md)。

## 五、建议未来在其它 App 按优先级移植

| 优先级 | FMV 组合 | 适用项目 | 验收重点 |
|---|---|---|---|
| **P0** | `GLASS-003+004` | 全局设置、下载选项、筛选菜单 | 锚点准确、正反向连贯、无残影 |
| **P0** | `NAV-005+006` | 阅读器 / 工具 App 顶底栏 | Sticky、不遮字、不阻滚动 |
| **P0** | `NAV-004+MOTION-001` | 任何 Tab 和列表页面 | 保持滚动与对象身份、克制错峰 |
| **P1** | `COVER-001+002+003+004` | 音乐封面、书架 / 作品详情 | 共享图像身份、低性能降级 |
| **P1** | `SEARCH-001+002+004` | 多字段搜索、项目/单词检索 | 从按钮展开、软键盘/输入不闪烁 |
| **P2** | `COVER-005+006+007` | 书架/媒体库 | 惯性停格和封面预热 |
| **P2** | `READER-001+002+003` | 阅读器专用 | 正文选中/阅读位置不受动效干扰 |

FMV 文档的 Flutter 源是**具体案例证据，不是跨端可直接执行组件**。需要 Android View / Compose / Web 的生产代码时，再进入 App Forge，独立提炼可运行 demo 和可回归测试，升级 `level`。

## 六、验证和知识产权边界

- **已核验**：固定 commit 中的类名/路径/主要数值；34 项与 GitHub 原版代码链接；原版 3 张静态界面图；对 FMV v3.1 结构的增量兼容。
- **未完成**：Wenku8 原版 Android 录屏逐帧采样、跨端实机复刻、60/120Hz FPS/触感测试，所以所有新项 `documented`，不虚报 `verified`。
- **版权**：上游仓库根目录为 GNU GPL 许可文本；`third_party` 各自有独立许可。此 Skill 只保存文字研究、Motion DNA 与指向源代码/官方图片的链接；不得未经许可将原版完整 Dart 代码或资源直接打包进独立闭源 App。
- **稳定业务隔离**：本次仅更新私人 `personal-app-stack` 的 FMV 规范、索引、报告和打包脚本；不修改 Arc Reader、FlowLedger、Nexa 等业务项目或 APK 签名。

