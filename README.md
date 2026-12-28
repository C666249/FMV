# FMV · Fluid Motion Vault | Web × App 动效与设计资产库

> **三个字母统一简称：FMV。** 以后提到「FMV」，默认指此 GitHub 仓库的**整套 Web + App + Motion 设计系统**，不是仅指子目录的某一个动画。仓库技术路径和地址仍是 `C666249/personal-app-stack`（原 Personal App Stack），以免影响 Actions、引用、脚本与旧 App。

> 从 Lunaxy Music V133、Nexa V1.0.25、LumiFloat V0.5.7 沉淀成的个人开发资产。**把优秀动效保存为真实可复用能力，而不是反复让 AI 模仿。**

## P0 机制优先 · 一与反（2026-12-28）
[核心原则与迁移方法](design/shared/mechanism-first.md) · [八项机制索引](catalog/mechanisms.json) · [纯计算与组合规划](packages/core/mechanism-transfer.mjs) · [跨场景实验室](docs/mechanisms/v1.0/index.html)。**机制不是组件：** 对象、身份、真实几何、因果、时间曲线是可迁移的“一”；显式输入、适配推导、组合所有权和测试是怎么“反”。原版、已有配方及历史案例保留；新场景默认原理迁移，不把一个控件锁死在一个项目。

## P0 默认控件风格
[FMV-DEFAULT-UI-001](design/shared/default-ui-contract.md) 为 Web、App、桌面统一默认：勾号真实笔画、Study Hub 浅渐变立体输入框、自定义业务弹层；系统强制安全确认例外。Web opt-in 输入框源码：[soft-gradient-input.css](packages/web/soft-gradient-input.css)。

## 动效总展厅 · FMV Motion Atlas（自动同步）

**[直接打开 FMV 动效展厅（GitHub Pages · 手机/电脑均可）](https://c666249.github.io/study-hub/fmv/)** · [仓库内离线 HTML](docs/fmv-motion-gallery.html) · [生成器](scripts/build-fmv-motion-gallery.py) · [模板](docs/fmv-motion-gallery.template.html)

**V2 修正版（真实场景优先）**：完整目录保留 84 个不重复条目，35 个按具体编号开发、具有独立动作状态与触控响应的 Web 交互复现；其它只有规范的条目不显示伪造的通用预览。13 类目录仍可完整查询。交互包含 Gel 510ms 偏心圆角、FlowLedger 420ms 拉伸、Jelly 邻项让位、Lexi measured history、Nexa measured cascade 等按原始 Motion DNA 编排的行为。**复现不等同于已逐帧复刻或生产级原生移植。** 新增**防空白兜底**：JS 未执行时静态显示全部 84 个条目；`docs/fmv-lite.html` 是零外部脚本的轻量备份页，包含 CSS 交互示例与完整档案（公开网址 `https://c666249.github.io/study-hub/fmv/lite.html`）。由于此仓库是 Private 且未启用 Pages，公开可访问站点以 **`C666249/study-hub/fmv/` 静态镜像**发布，只有展示 HTML 和公开可理解的动效元数据，不公开原始私有源码；镜像发布需随私有仓库新版目录另行同步。公开展示依赖相邻 `fmv-real-scenes.js` / `fmv-real-scenes.css`，离线使用需连同这两个文件保存到同目录。支持分类检索、微缩动效原理预览、一键复制 FMV 编号调用语句、查看源码/平台/移植状态。**每次动效资源提交到 GitHub main，Actions 自动重建 HTML 并回写主分支**，无需人工维护列表；本地已下载的副本不会自动联网刷新。只把可用 Web 实现标为有源码，Android 纯规范条目展示为原理示意。

## 局部转场 · 面板展开与收纳

**FMV-POPOVER-HOME-001 四向归钮**：[规范和固定源码](skills/fluid-motion-vault/references/motion/popover-home.md) · [双入口独立演示](docs/transitions/popover-home/v1.0/index.html)。容器四边收向各自的入口，只裁露出范围，文字不跟着缩放或抖动。

## 共享元素转场

**多元素默认案例：** [Lunaxy Mini ↔ 播放详情](docs/transitions/shared-elements/v1.0/index.html) · [原版源码与迁移规则](skills/fluid-motion-vault/references/motion/lunaxy-player-multi-hero.md)。封面、胶囊、歌名、歌手和播放键分别落到自己的位置；通用做法是把身份一致且可见的元素全部配对，同步而非整组平移。

[按项目查找原版动效](skills/fluid-motion-vault/references/motion/shared-element-continuity.md#shared-element-projects)。可直接用「Lunaxy 迷你播放器到播放详情的转场框」「Lunaxy 歌单到歌单详情」或「签到网页展开收起数据飞」调用。

## 新收录 · GlassMatch 玻璃凝片果冻 Tab

- **FMV-TAB-GLASS-GEL-001 · 玻璃凝片果冻 Tab / Glass Gel Slider Dock**：归入果冻 Tab 子分支。一个共享的玻璃高亮片跨选项滑行，经过非对称圆角轻微凝胶变形；选中图标上浮，内容同步微滑入。**没有真正推动邻项**，不同于 Jelly Radio / FlowLedger Thumb 的算法。参见 [FMV 动效说明与源码索引](skills/fluid-motion-vault/references/motion/glassmatch-glass-gel-tab.md)。
- **Lexi 搜索误用提醒**：已有的 `FMV-SEARCH-GROW-CASCADE-001` 规范正确规定紧凑浮层右入、历史撑开抽屉、逐项回卷和单词文字飞向详情；不能用整页右滑或矩形卡片缩放冒充。

## FMV 新案例 · V21 响应式图表不重叠

- [真实经验与验收清单](design/web/cases/chicago-2011-v21-responsive.md) · [可调宽度演示](examples/responsive-viz/index.html) · [CSS 模块](packages/web/responsive-viz.css)。
- `FMV-WEB-VIZ-REFLOW-001`：桌面色标可在安全留白内竖排；窄图卡中自动移到绘图区下方并横排，保持完整坐标与色阶；识别依据是**组件宽度**而不是电脑/手机型号。仅沉淀复用逻辑，不复制 V21 整个 7.5 MB 网页。
- FMV Motion Atlas 会在改动合并到 main 后自动同步这个新编号。

## v2.0 新增：真正可运行的页面级设计系统

- [Atelier 可交互样板](docs/showcase.html)：可直接双击打开的单文件 Demo；四个页面、搜索过滤、级联展开、Agent 模拟轨迹、主题切换、响应式底部导航与状态恢复。
- [Design Tokens](design/tokens.json) + [Web CSS](packages/web/design-system.css)：两套语义主题、排版/圆角/运动与最低触控区域统一定义。
- [App Shell](packages/web/app-shell.mjs)：可拆卸的路由/焦点/滚动恢复层，不接管业务数据库。
- [页面范式目录](catalog/page-patterns.json)、[设计与版式指南](design/page-patterns.md)、[质量验收规范](design/quality-gates.md)、[原生端移植说明](design/android-porting.md)。
- 发布/验收：`npm test`；`npm run build:showcase` 重新生成单文件 Demo，CI 检查产物一致性。**当前不是已验证 Android 原生组件库。**

## 组成

| 层 | 目录 | 当前状态 |
|---|---|---|
| 总入口 | [`AGENTS.md`](AGENTS.md) + [`catalog/components.json`](catalog/components.json) | 可检索/机器可读 |
| Motion 规则 | [`skills/fluid-motion-vault`](skills/fluid-motion-vault/SKILL.md) | **v3.2.1**；持续增补动效规范，组件目录 59 项及 Web/Page 扩展，总展厅 84 项 |
| Design 规则 | [`baselines/apple-fluid-app-design-4.0.3.skill`](baselines/apple-fluid-app-design-4.0.3.skill) | 原样保留为基线 |
| 组件复用 | [`skills/app-forge`](skills/app-forge/SKILL.md) | **v1.0.0** |
| 跨平台计算 | [`packages/core`](packages/core/yield.mjs) | 纯 JS，可测试 |
| Android View | [`packages/android`](packages/android/README.md) | 抽离版本，待真机验收 |
| Web | [`packages/web`](packages/web/README.md) | 可独立运行 Demo |
| 视觉总入口 | [`docs/index.html`](docs/index.html) | 支持搜索、分类、交互演示 |

## 一分钟使用

**人类**：在仓库目录运行 `python -m http.server 8000`，浏览器打开 `http://localhost:8000/docs/`。

**Codex / Agent**：先读 [`AGENTS.md`](AGENTS.md)，再按 `catalog/components.json` 定位模块。禁止直接复制现有 App 的巨大 Activity 类。

**测试**：`node --test tests/*.test.mjs`。GitHub Actions 在 push/PR 时自动运行 JS 单测、Skill 路径与 catalog 一致性验证。Android 真机检查独立保留为必要人工验收，不伪装为已验证。

## 技术资产状态

`extracted-beta` 代表真实源码可访问、测试有覆盖，**不代表已在荣耀/小米/三星等设备完整验证**。未来模块遵循 `candidate → documented/extracted-beta → verified` 路线。

## 保护现有 Stable

- 从源压缩包取证并记录 SHA，**没有修改用户三份 Stable 源码**。
- 只保存精简模块，不整包公开播放器数据/密钥/账号配置。
- 涉及无障碍、悬浮窗、截图、支付事件等系统能力，不能通过美观 UI 适配顺便重构业务。
- `.skill` 基线含用户积累的第三方引用资料。仓库应设 **Private**；公开前需要重新审查版权与敏感信息。

## 版本发布

- `FMV v3.0.0`：基于 FMV 2.9.0 的**增量**升级，不重写既有 14 个模式。
- `App Forge v1.0.0`：首批三个 Lunaxy 模块（长按排序、连续让位、双面翻转）。
- `Stack v1.0.0`：总入口、源码目录、在线 Demo、版本维护规范与 CI。

每次新增控件走 `feature/*` 分支与 PR，使用 `CHANGELOG.md` 记录变更并打 tag；提交前确认 GitHub 仓库是私有仓库。

## 版本 2.0.0

此次仅增量增加设计系统、页面模板及 Web Demo。Lunaxy / Nexa / LumiFloat 的 Stable 未改动，FMV 3.0 的已有资产和 Apple Fluid 4.0.3 基线不做覆盖。


## FlowLedger 2.1.14 Motion DNA · FMV 3.1.0

直接在**原有** `skills/fluid-motion-vault/` 中增加四份 Motion 规范与索引，未新建替代 Skill：
- `FMV-NAV-LEDGER-TAB-001`：原生 420ms 底部胶囊伸缩与回摆；
- `FMV-GESTURE-LEDGER-SWIPE-001`：双档手指位移阈值、指数橡胶阻力、Android 触感反馈；
- `FMV-CARD-LEDGER-FLIGHT-001`：640ms 卡片截图在窗口层向右上飞出；
- `FMV-LIST-LEDGER-REFLOW-001`：成功删除后 360ms stable-ID 列表补位。

**[打开 FlowLedger Motion Lab](docs/flowledger-motion.html)** · [Android UI-only 原版 Kotlin 案例](packages/android/reference/flowledger-v2.1.14/README.md) · [组件清单](catalog/components.json)。

原始 5 份 UI-only Kotlin 对照文件从私人 FlowLedger 仓库固定 commit 提取；没有修改 FlowLedger 主仓库、锁定支付捕获、数据库或 Stable 签名。Web 案例可交互并有单测，但手机震动/原生帧率仍待目标机型验收。

构建单文件演示：`python3 scripts/build-flowledger-demo.py`。原有 3.0.0 模式和 2.9.0 基线保持不变。


## FMV v3.2.0 · Wenku8 Flutter 官方原版参考

在原有 `skills/fluid-motion-vault/` 内增量升级：**34 个带官方源码固定链接的 Motion/控件案例**（8 玻璃、6 导航、4 搜索、7 封面、6 内容、3 阅读器），以及 [清晰学习报告](skills/fluid-motion-vault/references/case-studies/wenku8-flutter-v056.md) 与 [8 条布局/排版准则](skills/fluid-motion-vault/references/layout/wenku8-layout-system.md)。这批 `FMV-WK8-*` 是 `documented` 规范：只引用原版代码、截图，不把上游控件/资产重打包，也不声称已跨端验证。原 FMV 和 Stable 项目保留。


## FMV v3.2.1 · Nexa 几何箭头与全局图标门禁

- 唯一默认展开箭头：Nexa 双边框几何 Chevron（8×8px、2px、中心 180°、420ms 弹性），与级项逐联抽屉同步，不可用 Unicode 字符替代。
- 全局 [Icon Geometry Contract](skills/fluid-motion-vault/references/icon-policy.md) 禁止 Unicode、Emoji、文本字形充当功能图标。
- 删除 Starter Showcase 原字符下拉箭头，将其改为双边框实体；同步修复旧 Portal 和 FlowLedger Motion Lab 里的字符图标，改成 SVG。自动测试会阻止相关回归。
- 本次只升级 FMV 技术规范和展示资源，不修改用户现有 App、数据库或签名。


## Arc Reader 搜索 Tab 录屏案例（2026-11-12）

[Arc Reader 四段搜索模式切换](skills/fluid-motion-vault/references/case-studies/arc-reader-search-segment.md)：已观察「书名 / 作者 / 标签 / ID」的选中胶囊与搜索框、结果骨架联动；对应现有 `FMV-WK8-GLASS-008` + `FMV-WK8-SEARCH-002`，**没有重复创建新的基础动效**。用户录屏没有公开上传，本案例也未直接审计其改版 APK 的内部源码。


## Web / App 双轨设计入口（2026-11-13）

用户网页与 App 现在分开检索但共用 FMV：

- **Web Track**：[网页设计、地图/图表版式与动效规范](design/web/README.md)，与 [Web 模式目录](catalog/web-patterns.json)
- **App Track**：[原生 App 路由](design/app/README.md)，指向已有 App Forge、Apple Fluid 与 Android 资产，不重写 Stable
- **Shared**：[跨端反馈契约](design/shared/interaction-feedback.md)，明令禁止点击后残留矩形阴影框；允许物理按压和果冻回弹
- **Opt-in CSS**：[Web 按压/清爽焦点样式](packages/web/clean-press.css)；不会自动修改旧页面

关键案例：大地图的多视图胶囊与**地图内**局部水波；网页主题切换的**全屏**水波；夜间地图底板与网格一体化；热点单格 hover / touch 抬升（与地理坐标解耦）。这批设计条目已记录，但不把单独芝加哥可视化作业的个人数据和 7MB 图表页面加入通用 UI 组件库。


## 新增真实案例 · Chicago 2011 V16

- [Web 动效案例与经验](design/web/cases/chicago-2011-v16.md) — 数据准确性、流体填充、白线生长、只首次入场、主题及联动等真实踩坑
- [可交互精简示例](examples/chicago-heatmap-motion/index.html) — 使用 V16 的真实月份与四分带统计，运行时不依赖在线图库或图表 CDN
- [可复用 Web JS](packages/web/fmv-chicago-motion.mjs) + [可选择性 CSS](packages/web/fmv-chicago-motion.css) — FMV-GAUGE-SLOSH-001、FMV-WEB-GUIDE-GROW-001、FMV-WEB-REVEAL-ONCE-001、FMV-WEB-COUNT-001

原有 Android Stable、签名、包名、旧组件和服务不做任何修改；旧资源与所有原路径有效。

## P0 全局网站迭代规范

[FMV-WEB-RELEASE-IMMUTABLE-001 · 三类更新与历史 URL 永久绑定](design/web/release-version-contract.md)：默认先判断 Version（UI、布局、动效、功能或交互逻辑的迭代，独立版本 URL 并冻结历史快照）、Content（新增学习题目、文章、作品或词汇等，独立内容 ID 与档案，更新内容索引而非复制网站）、Live（明确需要实时同步的目录，使用单独可变入口）。具体情况具体分析，用户当次明确要求优先；不得把已交付历史版本链接转向最新版。 适用于所有 FMV Web 项目。


## Lunaxy V140 Lab 4 · 原生液态玻璃（用户认可案例）
**FMV-MATERIAL-ANDROID-GLASS-001**：Lume 材质族 Android View 分支，[真实源码归档](packages/android/reference/lunaxy-v140-lab4/README.md)、[16 参数 / 7 预设](packages/android/reference/lunaxy-v140-lab4/parameters.json)、[通用 Java 组件](packages/android/src/main/java/dev/personalapp/forge/glass/)、[调用与验收规则](skills/fluid-motion-vault/references/motion/android-liquid-glass.md)。扩大可调范围，原版默认和预设不变；通用版待真机回归。没有修改 Lunaxy 或其他 Stable。


## FMV 双模式资产契约与笔画生长
[全库 P0 双模式规范](design/shared/dual-use-contract.md) · [历史补齐清单](catalog/dual-use-inventory.json) · [FMV-INK-GROWTH-001 技术分析](skills/fluid-motion-vault/references/motion/ink-growth.md) · [可调参数实验室（在线）](https://c666249.github.io/study-hub/fmv/ink-growth/) · [知图案例](https://c666249.github.io/study-hub/mindmap/)。
新资产必须同时提供直接复用与可迁移原理；旧资产按真实源码逐项补齐，不把目录标注当作验证完成。原生平台未验收不标 verified。


## 原理迁移工作流 · 2026-12-07
[全库默认开发流程](design/shared/transfer-workflow.md) · [机制索引](catalog/transfer-recipes.json) · [可执行规划器](packages/core/transfer-planner.mjs) · [Study Hub 三个真实适配复盘](design/web/cases/study-hub-transfer-20261207.md)。默认根据交互目的、对象和拓扑推演，不机械套组件；用户明确要求复刻时保留原版。首批机制索引覆盖级联、搜索、让位与笔画生长。其余资产仍需逐项复核；仅源码/数值测试不代表跨端视觉验收。


## 高频动效核心 · Hero 与 Search
[共享元素深度研究](skills/fluid-motion-vault/references/motion/shared-element-core.md) · [搜索组合指南](skills/fluid-motion-vault/references/motion/search-transfer.md) · [可运行实验室](examples/hero-transfer/index.html) · [测试](tests/hero-search-transfer.test.mjs)。运行仓库根目录 `python -m http.server 8000` 后打开 `/examples/hero-transfer/`。新 core 与 Web adapter 独立于业务；原版复刻路径保留，未经真机验收不称 verified。


## FMV 核心审美 · 连续生成式动效
[全库 P0 设计契约](design/shared/continuous-motion-contract.md) · [纯数值运动工具](packages/core/continuous-motion.mjs) · [回归测试](tests/continuous-motion.test.mjs)。笔画、生长、连续、物理、传递、材质六类基础运动语言；以知图因果生长与 Study Hub 勾号为核心范例。默认以语义、真实几何、过程、可中断和最小作用域推演新设计，而非机械套用组件。原版复刻与已确认参数保留。当前为代表性源码/档案归纳及数值验证，非全库真机认证。


## FMV Pro Agent · 全功能工作台
[源码解构与接入契约](skills/fluid-motion-vault/references/layout/agent-workspace.md) · [可运行本地示例](examples/agent-workspace-v1/index.html) · [核心](packages/core/agent-workspace.mjs) · [Web shell](packages/web/agent-workspace.mjs) · [Android 双指识别器](packages/android/agent/AgentTwoFingerWake.kt)。固定来源 Nexa Stable 1.0.72 与 LunaxyMusic Stable 143；功能语义与主题/布局/宿主工具解耦。保留既有 Agent 输出组件，不修改生产 App。示例明确为 fixture；真实模型、原生文件及跨端真机验收待接入。

## 新收录 · FMV-NAV-DIAGONAL-001

### 转场动画

[转场动画总入口](https://c666249.github.io/FMV/docs/transitions/)：多元素共享转场、纸张卷曲翻页与 Study Hub 斜向柔边刷新，各自保留独立入口。

**斜向柔边刷新转场**：从 Study Hub 的 500ms 斜向 Tab 刷新提取，采用 135° 视口遮罩、64–128px 柔边、smoothstep 与可取消帧循环。[技术分析](skills/fluid-motion-vault/references/motion/diagonal-page-sweep.md) · [Web 模块](packages/web/fmv-diagonal-sweep.mjs) · [交互示例](examples/diagonal-sweep/index.html)。阅读器 V0.8 已接入源码；原生移植和真机逐帧验收尚未完成。

## FMV-READER-PAGE-CURL-001 · 真实纸张卷曲与斜角翻页

[打开 V1.0 实验室](https://c666249.github.io/FMV/docs/page-curl/v1.0/#inspect) · [Web 渲染器](docs/page-curl/v1.0/page-curl.js) · [实现、迁移与验证边界](skills/fluid-motion-vault/references/motion/reader-page-curl.md)。拖动页角或进度条，看同一张纸上的墨迹如何在背面反向显现。示例使用四张本地绘制的图版，不含教材。

## 局部转场 · 粒子移除（2026-12-28）

- [FMV-REMOVE-PAPER-001 斜向纸屑消散](skills/fluid-motion-vault/references/motion/chat-paper-dissolve.md)：Nexa 当前会话 135° 柔边 alpha mask、95ms 准备 + 760ms 渐进擦除、112 个细纸屑；适合文本。
- [FMV-REMOVE-WIND-001 照片颗粒风散](skills/fluid-motion-vault/references/motion/photo-particle-wind.md)：朝夕日记照片一次局部色彩采样，720ms 左→右有序剥离，二次加速与正弦风场；适合照片和画板图层。
- [独立 V1.0 双案例实验室](docs/transitions/particle-removal/v1.0/index.html) · [几何核心](docs/transitions/particle-removal/v1.0/particle-core.mjs) · [Web 适配器](docs/transitions/particle-removal/v1.0/particle-web.mjs) · [单测](tests/particle-removal.test.mjs)。两套源均真实审计，实验室为独立 Web 实现、无私人照片或业务代码。原生真机性能未验收。
