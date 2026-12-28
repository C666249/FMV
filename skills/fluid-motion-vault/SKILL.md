---
name: fluid-motion-vault
description: UI 动效与动态背景模式库（Fluid Motion Vault）。用于选择、实现、适配和移植可复用的 UI 动效与背景视觉，包括控件状态变化、导航、卡片、数字、菜单、液体/果冻反馈，以及粒子场、GPU 环境背景等。Use for UI animation, micro-interactions, ambient backgrounds, particle fields, GPU visuals, and web-to-mobile motion porting.
metadata:
  version: "3.2.1"
  library: "Fluid Motion Vault｜流体动效库"
  language: "zh-CN + English terminology"
---

# Fluid Motion Vault｜流体动效库

这是一个**以中文为主、关键技术术语保留英文**的 UI 动效 + 动态背景模式库。现在明确分为 `references/motion/` 与 `references/backgrounds/` 两类。

使用本 Skill 时，不要只按“看起来很炫”来选动画，而要先判断：**哪个 UI 对象（Object）发生了什么状态变化（State Change），以及它在变化前后是否应该保持同一个对象身份（Object Identity）**。


**P0 全程无弹跳、无闪烁（2026-12-10）**：必读 [FMV-NO-JUMP-FLICKER-001](../../design/shared/continuous-motion-contract.md#p0--全程视觉连续与无弹跳无闪烁2026-12-10-用户确认)。所有动画/转场起始、过程、终点及交接帧必须连续、单调停稳；默认无过冲、回弹、闪白、尺寸突变。优先同一实际视觉节点，终态不可重置。此规则优先于历史组件中的轻弹性/回弹推荐；旧参考档案保留，不自动改旧项目。
## P0 默认控件（跨端）
[FMV-DEFAULT-UI-001](../../design/shared/default-ui-contract.md)：默认勾号笔画、Study Hub 柔和渐变立体输入框、项目化自定义业务弹窗；强制系统安全确认例外。Web 可按需使用 packages/web/soft-gradient-input.css，其他平台迁移材质原理。

## P0 双模式收录与调用
[FMV-DUAL-USE-001](../../design/shared/dual-use-contract.md) 适用于全部资产。先判定直接复刻还是迁移设计；A 保留实际代码/默认值/案例，B 保留核心技术与对象/状态/时序可变性，至少两个其他场景、跨端及验收。缺项须从真实源补充，不用虚构可执行实现。历史资产按 [清单](../../catalog/dual-use-inventory.json) 逐项复核。

- 笔画生长、对象从线端长出、图形/容器/页面连续转场、节点避让 → [FMV-INK-GROWTH-001](references/motion/ink-growth.md)；先选择 A（原版知图 V12 或 module）/ B（通用 Motion DNA）；与级联和共享元素组合。


## P0 Web 迭代发布规则

每次网站迭代、GitHub Pages 发布或动效对照，先读 [FMV-WEB-RELEASE-IMMUTABLE-001](../../design/web/release-version-contract.md)。默认先判断 Version（UI、布局、动效、功能或交互逻辑的迭代，独立版本 URL 并冻结历史快照）、Content（新增学习题目、文章、作品或词汇等，独立内容 ID 与档案，更新内容索引而非复制网站）、Live（明确需要实时同步的目录，使用单独可变入口）。具体情况具体分析，用户当次明确要求优先；不得把已交付历史版本链接转向最新版。 不为纯内容新增重复复制 HTML/CSS/JS；版本发布保留双窗口对照能力。

## P0 硬规则：所有功能图标必须是真实几何／矢量图形

**全局禁止**以 Unicode 字符、Emoji、文字字形、HTML 实体或 CSS `content` 字符模拟功能图标，包括箭头、下拉、菜单、搜索、设置、星标和 Tab 图标。禁止 `Text('...')`、`<span>字符</span>`、`innerText` 等字符冒充图标；即使旧示例曾采用也不能复用。**必须**使用 SVG Path、CSS 边框几何、Canvas/CustomPainter、VectorDrawable 或形状吻合的真实图标资源。完整禁令：[Icon Policy](references/icon-policy.md)。

**Nexa 展开箭头唯一默认**：`FMV-DISCLOSURE-TODO-001` 的原版几何 Chevron（8×8px 的 2px 双边框），**自身视觉中心**旋转 180°（CSS 45°→225°，420ms，无越界连续减速），和 `FMV-DISCLOSURE-CASCADE-001` 同步展开。不得用字符箭头/三角形、文字字体或上下两个图标互换，不得退回「简单做一个向下符号」。缺少实现时应绘制 Path，不能使用字符兜底。此规则优先于旧 Demo、组件默认样式和通用建议。

## P0 新增：图标优先与原生富文本

**图标优先，但语义必须完整。** 高频、可识别的操作优先高质量 SVG/VectorDrawable/Canvas Path，避免大量冗余文字按钮；不允许字符假图标。图标操作需要不小于 44–48dp 的触控区域、contentDescription/semantics、Tooltip、已选态及按压过渡。单词、词性、释义等核心信息仍必须清晰阅读。详见 [FMV-ICON-SEMANTIC-FIRST-001](references/layout/icon-first-information-density.md)。

**Compose 原生 Markdown 富文本。** 输入内容先识别并修复字面转义、再按 CommonMark/GFM AST 渲染。必须支持粗体、斜体、粗斜体、H1–H6、有序/无序列表、引用、删除线、行内代码、代码块、链接和分隔线；不准裸显示反斜杠 n 或 Markdown 标记。既有 Android View App 可嵌入 ComposeView，不必重写全部页面。详见 [FMV-RICHTEXT-COMPOSE-001](references/layout/compose-markdown-richtext.md)。

## 使用流程（Workflow）

1. 识别 UI 对象、当前状态、目标状态和触发方式（Trigger）。
2. 先判断属于 **UI Motion** 还是 **Background Visual**，再到 [references/catalog.md](references/catalog.md) 中匹配最接近的模式。
3. 实现前先阅读对应模式文件，不要只根据名字猜效果。
4. 保留该模式的核心“动效语义（Motion Semantics）”：连续性、时间性格、对象身份、中断/重定向行为、可访问性。
5. 如果目标是移动端/原生 App，必须先读 [references/mobile-porting.md](references/mobile-porting.md)，**移植行为，不机械复制 Web CSS / DOM API**。
6. 平台或用户启用 Reduced Motion / 减少动态效果时，应提供降级方案。

## 快速路由（Routing Shortcuts）

- 三轴进动、三点/五点圆周、星光拖尾、可复用空间加载器 → `FMV-ORBIT-MOTION-001`；先读 [空间轨道运动引擎](references/motion/orbit-motion.md)，真实进度与运动分离。

- 异步任务、加载环、进度环、完成变勾、失败变叉 → `FMV-STATUS-001`
- 液态导航、气泡导航、选中胶囊像液体凝聚 → `FMV-NAV-GOOEY-001`
- 3D 卡片堆叠、前卡退出、后卡依次补位 → `FMV-CARD-SWAP-001`
- 360° 学习卡任意角度甩飞；右/上下一张、左/下上一张，底卡弹性抬升，首末阻尼 → `FMV-STUDY-DECK-360-001`
- 生词本遮蔽条点击左滑露出释义、再次点击从当前位移弹性遮回，遮挡层本身保持身份 → `FMV-MASK-SLIDE-001`（Lexi 2026-11-15）
- 词书展示/遮蔽模式以点击点为圆心用水波扩散刷新，词条细遮挡片继续滑移揭示 → `FMV-MODE-RIPPLE-MASK-001`
- 输入框里的词/书本封面/任务条等视觉上同一个对象跨页面移动并生长到详情，不瞬间消失换节点 → `FMV-HERO-CONTINUITY-001`
- **共享元素转场按项目调用**：[同族入口](references/motion/shared-element-continuity.md#shared-element-projects)。只说「共享元素转场」先用 [`FMV-HERO-PLAYER-MULTI-001`](references/motion/lunaxy-player-multi-hero.md) 的身份扫描与各自落位规则；「Lunaxy Mini 到详情的封面、胶囊、歌名、歌手、播放键」同上。“Lunaxy 迷你播放器到播放详情的转场框” → `FMV-HERO-PLAYER-LANDING-001`（材质可换）。“Lunaxy 歌单到歌单详情” → `FMV-HERO-PLAYLIST-001`。“签到网页展开收起数据飞” → `FMV-WEB-SHARED-FLIGHT-001`，换账号时加 `FMV-WEB-CROSSFLIGHT-001`。
- **Lexi 用户特别认可的完整搜索联动**：搜索条从屏幕右侧滑入 → 历史抽屉测量真实高度并撑大整张幕布 → 历史一条条级联出现 → 倒序收回 → 搜索词连续飞向详情；系统 Back 先回收历史、再退出搜索，默认输入空白 → `FMV-SEARCH-GROW-CASCADE-001`（已复核 Lexi 源码，优先复用整套时序，禁止拆成普通搜索弹窗）
- 右上小玻璃胶囊从点击处生长成词书/范围选择列表、子项依次出现、选中逆序收回 → `FMV-SCOPE-GLASS-CASCADE-001`（Lexi）
- 新建词书/输入表单以点击点为原点生长，Android12+ 背景真实 RenderEffect 模糊，渐变高光玻璃材质和子项级联 → `FMV-GLASS-ORIGIN-SHEET-001`（Lexi v1.9）
- 数字上下滚动、机械里程表、KPI 数字滚轮 → `FMV-NUM-COUNTER-001`
- 层级菜单、树状导航、分支线展开、选中路径描边 → `FMV-MENU-BRANCH-001`
- 文件夹打开、标签/便签从文件夹弹出、漂浮碰撞 → `FMV-FOLDER-FLOAT-001`
- 液位仪表、液体晃动、惯性倾斜、拖动液位 → `FMV-GAUGE-SLOSH-001`
- 果冻单选、选中项膨胀、邻项让位、胶囊推挤 → `FMV-SELECT-JELLY-001`
- **GlassMatch 底栏玻璃凝片果冻 Tab**：共享玻璃高亮片滑行、圆角非对称凝胶回弹、选中图标轻上浮、正文微滑入；属于果冻 Tab 子分支，**没有真实邻项推挤** → `FMV-TAB-GLASS-GEL-001` · [源码案例](references/motion/glassmatch-glass-gel-tab.md)
- 词典/卡片详情二级标签：果冻胶囊连续移动、相邻标签真实让位、内容页轻滑联动 → `FMV-TAG-YIELD-JELLY-001`（Lexi v1.11）
- 橡胶分段选择、可拖拽高亮块、stretch/squash、flick between slots → `FMV-SEG-RUBBER-001`
- 点阵加载、AI Thinking、3×3/4×4 Loader、带耗时的任务状态 → `FMV-LOAD-LATTICE-001`
- Todo 清单箭头、Accordion/Disclosure 展开箭头、down-chevron 旋转成 up-chevron → `FMV-DISCLOSURE-TODO-001`
- 清单/Accordion 展开后内容逐项出现、父容器像抽屉生长、收起时倒序逐项回收 → `FMV-DISCLOSURE-CASCADE-001`
- 长按拖拽排序、抬升跟手、松手落位、列表排序 → `FMV-DRAG-REORDER-001`
- 邻近卡片弹性让位、拖拽挤开、continuous yield → `FMV-DRAG-YIELD-001`
- 封面翻面显示歌词、3D 双面卡片、途中反向 → `FMV-CARD-FLIP-001`
- FlowLedger 底栏胶囊高亮伸缩、回摆、3 Tab 页面切换 → `FMV-NAV-LEDGER-TAB-001`
- 流水卡片左滑、橡皮筋阻力、两段震动档位 → `FMV-GESTURE-LEDGER-SWIPE-001`
- 流水卡片左滑删除、弯曲向右上飞出、晚淡出 → `FMV-CARD-LEDGER-FLIGHT-001`
- 飞出后存活卡片平滑填补删除空位 → `FMV-LIST-LEDGER-REFLOW-001`
- Wenku8 按钮下方「像纸展开」的菜单 → `FMV-WK8-GLASS-003/004` · [玻璃原版](references/motion/wenku8-glass.md)
- Wenku8 固定玻璃顶栏/底栏 → `FMV-WK8-NAV-005/006` · [Chrome 原版](references/motion/wenku8-navigation.md)
- Wenku8 底栏连续胶质变形/页面轻微斜向晃动 → `FMV-WK8-NAV-001/002/004`
- Wenku8 搜索框横向伸展/书名作者标签切换 → `FMV-WK8-SEARCH-001/002/004`
- Arc Reader 搜索页「书名 / 作者 / 标签 / ID」四段 Tab 的胶囊切换 + 搜索结果状态联动 → `FMV-WK8-GLASS-008` + `FMV-WK8-SEARCH-002` · [Arc Reader 录屏案例](references/case-studies/arc-reader-search-segment.md)
- Wenku8 封面从原位置飞到详情并弯折落位 → `FMV-WK8-COVER-001/002/003/004`
- Wenku8 页面中标题、细线、内容依次露出 → `FMV-WK8-MOTION-001/002`
- 粒子背景、星空粒子、3D 粒子场、pointer parallax → `FMV-BG-PARTICLES-001`
- Aero Shards、金属碎片背景、GPU 风雕、stream/vortex/ribbon → `FMV-BG-AERO-SHARDS-001`

## Lunaxy V133 组合模式（新增 v3.0）

- 列表拖拽：`FMV-DRAG-REORDER-001` + `FMV-DRAG-YIELD-001`；拆成“交互/数据提交”与“邻项运动”两层，组合时保持原版跟手、提前让位、落位之后才提交的行为。
- 双面媒体卡片：`FMV-CARD-FLIP-001`；正反面原生 View 始终存活，歌词滚动位置不重建。
- 生产源码分离保存于 App Forge 组件库，优先迁移封装后的成熟代码，不根据 Skill 文字重新发明。

## FlowLedger v2.1.14 组合模式（新增 v3.1）

- 底部 Tab：`FMV-NAV-LEDGER-TAB-001`，它是已有 `FMV-SEG-RUBBER-001` 的**原生点击型特化案例**（不是完全相同的拖拽版）。`420ms`、共享 Thumb，已有栏目持续可用。
- 卡片左滑：`FMV-GESTURE-LEDGER-SWIPE-001`，手指距离驱动指数橡胶阻力，两档阈值各一次触感反馈；**不要以卡片位移判定删除**。
- 删除：`FMV-CARD-LEDGER-FLIGHT-001`，原行截图成窗口无裁切 ghost，`640ms` 右上弧线飞出，原位完整隐藏。
- 补位：`FMV-LIST-LEDGER-REFLOW-001`，成功删除后按 stable ID 做 `360ms FLIP`，不得弹出红色底层占位。
- **原生源码**留在 `packages/android/reference/flowledger-v2.1.14/`（从 FlowLedger 对应版本逐字备份，不掺杂入账、通知和数据库）；**Web 交互演示**在 `docs/flowledger-motion.html`；**数值层**在 `packages/core/flowledger-motion.mjs`。
- 验证等级：`extracted-beta`，仅证明源码、几何单测与浏览器演示可运行；Android 真机/硬件 Haptic 未在此版本做集成验收。

## Wenku8 Flutter 官方源码案例（FMV v3.2.0）

**34 项增量参考**：玻璃控件 8 · 导航/Chrome 6 · 搜索 4 · 封面/书架 7 · 内容动效 6 · 阅读器 3，沿用 FMV 模式 ID 与原有 Library，**没有创建第二个 Skill**。

- [Wenku8 学习报告 / 官方源码链接 / 原版截图](references/case-studies/wenku8-flutter-v056.md)
- [八条 Editorial Archive 版式原则](references/layout/wenku8-layout-system.md)
- [玻璃与按钮](references/motion/wenku8-glass.md) · [底栏与页面](references/motion/wenku8-navigation.md) · [搜索](references/motion/wenku8-search.md)
- [封面与书架](references/motion/wenku8-cover-shelf.md) · [逐层入场](references/motion/wenku8-content.md) · [阅读器](references/motion/wenku8-reader.md)

**按目标组合，不按外观盲抄**：锚定菜单用 `GLASS-003+004`；搜索用 `SEARCH-001+002+004`；书籍封面共享飞行用 `COVER-001+002+003+004`；页面晃动与逐项显现用 `NAV-004+MOTION-001/002`。

**底线**：34 项均为 `documented`（已读固定 v0.5.6 源码），不是已完成移植或真机验收的 Flutter/Android/View/Web 生产组件；源码版权与图片仅作链接引用，不打包第三方整套代码。新组件执行实现仍归 App Forge。

## 质量规则（Quality Rules）

- **直接操控（Direct Manipulation）**：拖拽时尽量 1:1 跟手；松手后使用无过冲的减速 / snap。
- **可中断（Interruptible）**：新输入应尽量能打断或重定向正在进行的动画。
- **展开箭头强制规范**：必须使用 `FMV-DISCLOSURE-TODO-001` 的 Nexa 几何双边框 Chevron；绕自身中心旋转 180°、420ms 无回弹连续落位；**不允许文本字符箭头、Glyph 替换或两张上下图标交换**。交付前必须检查其图形来源、旋转中心和状态同步。
- **逐项展开默认规范**：当展开的是多行子清单/设置组/工具调用明细时，优先使用 `FMV-DISCLOSURE-CASCADE-001`：先释放真实容器高度，再以有上限的 stagger 逐项 reveal；收起倒序回收；快速反向必须从当前高度与当前行状态 Retarget，不能重置后重播。
- **Todo 组合规范**：用户说“像 Nexa Todo 那样展开”时，**强制**组合 `FMV-DISCLOSURE-TODO-001`（几何箭头）+ `FMV-DISCLOSURE-CASCADE-001`（逐项抽屉），除非明确只要其中一部分；任何旧字符箭头示例都不再属于合格实现。
- **语义优先（Semantics First）**：粒子、光效等装饰不能承担唯一的状态表达。
- **高频操作克制**：频繁点击/切换不要默认使用很长的表现性动画，除非用户明确要求。
- Web 端保留键盘/焦点行为；移动端保留合适触控范围和平台可访问性语义。
- 不要把 DOM API、CSS filter、hover、ResizeObserver 等机制机械搬到 Native。
- **背景层不抢交互（Background Must Yield）**：背景默认不应阻挡前景 UI；需要 pointer interaction 时必须避开按钮、输入框、链接等。
- **背景性能预算（Performance Budget）**：粒子/GPU 背景要控制 DPR、实例数、后处理和帧率，并在离屏、后台或 Reduced Motion 时暂停/降级。
- **背景不是状态反馈**：不要用 Particles / Aero Shards 替代任务完成、错误、选中等功能性状态表达。

## 阅读语言规则（Language Convention）

- 面向用户的说明：**中文优先**。
- 标题：中文 + 英文关键术语。
- 技术关键词、库名、API 名、模式 ID：保留英文原名，例如 `Object Identity`、`Reanimated`、`GSAP`、`FMV-NAV-GOOEY-001`。
- 触发词：中英双语，便于用户和 AI 都能检索。

## 来源说明（Sources）

Vault 中部分动效行为参考了外部 UI 示例，包括 React Bits；本 ChatGPT Skill 主要保存**动效规范、触发规则、Motion DNA 与来源说明**，不把第三方完整组件源码作为 Skill 本体重新分发。详见 [references/sources.md](references/sources.md)。


## Web / App 双轨引用（2026-11-13，增量）

FMV 仍是唯一 Motion DNA 主库。网页路由到 `design/web/README.md`，原生 App 路由到 `design/app/README.md`，跨端共享 `design/shared/interaction-feedback.md`。网页交互的新增设计 ID 在 `catalog/web-patterns.json` 中列为 documented / Web CSS adapter，不覆盖已有 FMV ID 或原生组件。

P0 追加：**禁用点击后残留的矩形阴影框**，但允许短暂的物理按压、果冻弹性复位；必须区分鼠标/触控 focus 与键盘可访问焦点。网页场景可按需引入 `packages/web/clean-press.css`，不要全局篡改旧页面。网站主题使用全屏水波，地图视图使用局部水波；以点击位置为圆心，状态切换与动画同时管理。相关交互含义可迁移，CSS 与 Native 代码不可直接互拷。


## Real Case 001 / Chicago V16 (Web adapter)

共享 FMV-GAUGE-SLOSH-001 的目标/当前/速度惯性模型，已在 `packages/web/fmv-chicago-motion.mjs` 形成浏览器 DOM/SVG 适配器，并与 `FMV-WEB-GUIDE-GROW-001`（白色实线自底长出）、`FMV-WEB-REVEAL-ONCE-001`（首次可见才入场）、`FMV-WEB-COUNT-001`（500ms 可取消数值滚动）组成真实案例。见 `design/web/cases/chicago-2011-v16.md`。原生 Android/Compose 尚不能把该 Web 实现标为 verified；只迁移动效 DNA。口头简称「FMV」统一指整仓 Web + App + Motion，而不只是本 SKILL 子目录。

## Web P0 · 逐级返回、可逆侧栏、真实可视范围入场

所有网页任务必须先读 `design/web/navigation-viewport-contract.md`，不因已有 FMV 组件名而省略验收。浏览器 History / popstate 与内部返回共用分层路由（`FMV-WEB-BACK-STACK-001`）；PC 侧栏真宽度、移动侧栏双向位移和关闭入口（`FMV-WEB-ADAPTIVE-SIDEBAR-001`）；滚动列表按 IntersectionObserver 实际可见与稳定 ID 一次入场（强化 `FMV-WEB-REVEAL-ONCE-001`）。禁止首 N 项离屏预播、筛选全页重播和只开不关。PC + 360/390/430px 手机交互实测后才标 verified。

## Web P0 · Content-first

工具型网页不默认生成大 Hero、宣传语、多重解释性文案、冗余统计。导航身份清晰后只保留简短模块标识、核心操作（搜索/筛选）和内容；必要信息放详情或按需展示。见 `design/web/README.md`。按下方 H/3 的滚动渐显档案时，首屏带内元素同样位置驱动，目录未变不得刷新网格，真实离屏后的可选重播遵循 `design/web/navigation-viewport-contract.md`。

## 用户确认的 PDV 搜索 Morph

- “PDV 搜索生长”“放大镜下沉”“FMV-WEB-SEARCH-MORPH-001” → `FMV-WEB-SEARCH-MORPH-001`，先读 [Motion DNA](references/motion/web-search-morph.md)。默认 220/30/170/430ms。每次单独调用先出可实际点击的时长调节卡（下沉、停顿、生长、收纳、恢复默认），或明确用户直接要求默认时直接复用。无聊天交互能力时提供实验室链接，不伪称已显示互动。确认后应用，保留阻尼和真实布局；不是 Lexi 搜索幕布。

## FMV-MATERIAL-LUME-GLASS-001 · Lume 材质系统
“Lume 液态玻璃”“真实折射玻璃”优先阅读 [Material DNA](references/motion/lume-liquid-glass.md) 与 [三端契约](../../design/shared/lume-glass-platform-contract.md)，复用实际 MIT WebGL2 源码及原版默认 29 字段。材质、动效、背景捕获解耦；不得将普通 blur 冒充液态玻璃。Android/iOS/PC native 移植未验收。


## FMV-MATERIAL-ANDROID-GLASS-001 · 用户认可的 Android 原生液态玻璃
“Lunaxy 液态玻璃”“手机液态玻璃调控室”“透明折射 / 雾化亚克力”在 Android 13+ 优先读取 [真实源码 Material DNA](references/motion/android-liquid-glass.md)；父 ID FMV-MATERIAL-LUME-GLASS-001 仍负责跨端来源。直接使用 NativeLiquidGlassDrawable + NativeBackdropFrame + NativeGlassStudio；16 参数、7 原始预设，扩展范围与原始默认分离。必须先采样真实背景再雾化、再折射，前景不模糊；禁止用渐变或普通 blur 冒充。原始案例快照和通用移植分开，扩展范围尚待真机验证。


## P0 · 机制优先 · 举一反三（FMV-MECHANISM-FIRST-001）
动效基本单位是机制，不是组件；[跨场景迁移规约](../../design/shared/mechanism-first.md) · [机制索引](../../catalog/mechanisms.json) · [可执行机制推导层](../../packages/core/mechanism-transfer.mjs)。先明确不随场景改变的技术规律，再识别目标对象、实测输入、适配变量、组合依赖、真实通道、终态交接与反例。未知条件不得默认为成立；可运行计算不等于目标平台验证。原版/已确认 Stable 及历史目录不覆盖。

## P0 · 原理迁移优先（FMV-TRANSFER-WORKFLOW-001）
新开发默认 Transfer，不因已有相似组件而机械复制。先读 [全库迁移工作流](../../design/shared/transfer-workflow.md) 与 [机制索引](../../catalog/transfer-recipes.json)，分析对象、空间拓扑、真实布局、时序、业务约束，选用或组合 DNA 并适配参数。明确要求复刻才使用 Exact 原始参数。父子动画必须检查裁剪轴、实际可见顺序；横排共享裁剪带先逆序退场再缩高度。使用 [数值规划器](../../packages/core/transfer-planner.mjs) 辅助，不把规划或数值测试冒充真机验证。新旧资产的双模式证据遵守原契约；缺口先回源，未核验不得标 verified。


## P0 高频原理资产
共享元素优先阅读 [共享元素通用核心研究](references/motion/shared-element-core.md)，原版三案例与 Lexi 文字基线独立保留。通用 Web adapter 按 ID/几何/所有权/时间轴/材质/落位组织，可独立使用 surface、media、text、多轨或动态锚点。搜索读 [组合指南](references/motion/search-transfer.md)：入口下沉可省略、历史独立实测生长和逆序回收、文字交接可选；不照抄原始业务形态。实验室 examples/hero-transfer/index.html；新通用模块未经真机视觉验收，不覆盖原版。


## P0 · 连续生成式动效设计体系（全资产默认）
先读 [FMV-CONTINUOUS-MOTION-001](../../design/shared/continuous-motion-contract.md)，根据任务意图确定真正发生变化的对象与因果，选择笔画、生长、连续、物理、传递、材质六种运动语言；复用的是规律而非模板。知图的因果生长是核心范例：来源、传播前沿、目标显形和实测布局让位协同。只动画有语义的最小作用域，状态反馈即时，内容不等待指示器，真实笔画沿路径长度绘制，反向从当前可见状态开始；不强制 Hero、下沉或回弹。明确原版参数优先。使用 `packages/core/continuous-motion.mjs` 的独立数值工具或已成熟的资产；按规范验证无闪烁、准确终态、可中断、可访问性与真机性能。新收录必须补 Motion Brief、两种迁移场景与不适用反例。


## P0 · FMV Pro Agent 工作台
[FMV-AGENT-WORKSPACE-001](references/layout/agent-workspace.md)：完整 Agent 功能链的主路由；先复用运行核心、持久容器、方向锁、历史、真实工具进度、输入与文档阅读，再按宿主业务选择工具和渲染器。主题可变，语义不变。旧输出资产继续独立有效，Android/Web 分别适配；禁止把演示当成在线模型执行或真机验收。

## 粒子移除路由（UI Motion）

- 删除当前会话/文本详情、斜向纸屑 → [FMV-REMOVE-PAPER-001](references/motion/chat-paper-dissolve.md)。
- 删除图像/照片/封面、被风吹散的源色碎屑 → [FMV-REMOVE-WIND-001](references/motion/photo-particle-wind.md)。
- 两者均为真实已提交状态的视觉确认，不是后台粒子。先评估内容类型、授权、是否可合法取图像源像素、裁露边界、后台/取消收束；不复制私有业务，不把已验证 Web 算法当原生真机结果。可复用实现与固定 V1.0 Demo 在根目录 docs/transitions/particle-removal/v1.0/。
