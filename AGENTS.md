# 个人 App 技术栈总入口 · Agent / Codex 路由文件

> 本文件应由 Codex、ChatGPT Work 和其他编码助手在开发用户 App 时首先读取。

## P0 全平台默认控件与弹层（2026-12-08 用户确认）
必读 [FMV-DEFAULT-UI-001](design/shared/default-ui-contract.md)：所有新出现的对勾默认沿真实路径画出（只动勾、取消沿原路径回收）；输入框默认采用 Study Hub 原版柔和浅渐变、圆角无硬边、两层同色柔影的轻浮实体质感；严禁可控业务弹窗直出 Android/Windows/浏览器系统样式，必须自定义项目材质或轻雾/液态玻璃。系统强制权限、安装、UAC 等可信安全界面例外，不伪造、不绕过。除明确指定其他风格外执行，不改已锁定生产逻辑。

**P0 全程无弹跳、无闪烁（2026-12-10）**：必读 [FMV-NO-JUMP-FLICKER-001](design/shared/continuous-motion-contract.md#p0--全程视觉连续与无弹跳无闪烁2026-12-10-用户确认)。所有动画/转场起始、过程、终点及交接帧必须连续、单调停稳；默认无过冲、回弹、闪白、尺寸突变。优先同一实际视觉节点，终态不可重置。此规则优先于历史组件中的轻弹性/回弹推荐；旧参考档案保留，不自动改旧项目。
## P0 全局动效审美与运动设计能力

**默认遵循 [FMV-CONTINUOUS-MOTION-001 连续生成式动效设计体系](design/shared/continuous-motion-contract.md)。** 用户核心要求：有过程、有生长感、连续感、物理感，适合时具有笔画感，而不是瞬发替换。每次设计先分析真实变化的对象、起点、因果、曲线、最小作用域与中断，选择 Ink / Growth / Continuity / Physics / Propagation / Material；业务状态立即正确、视觉轨道独立。知图连线生长→节点显形→布局让位是核心范例，Study Hub 勾号是局部笔画范例。不为用组件而强加动画；共享元素只有真实身份与体验收益才使用，勾号只画 path，稳定框和页面不得随局部状态重绘。明确用户参数与原版复刻优先；Reduced Motion、操作优先及真机证据不得省略。纯数值工具 `packages/core/continuous-motion.mjs`，已有组件仍保持独立。

## P0 共享元素转场默认入口
用户说「共享元素转场」：先读[共享元素案例目录](skills/fluid-motion-vault/references/motion/shared-element-continuity.md#shared-element-projects)与 [FMV-HERO-PLAYER-MULTI-001](skills/fluid-motion-vault/references/motion/lunaxy-player-multi-hero.md)。默认扫描并配对两端同一业务对象、语义一致、可见且可测量的所有元素，每个走自己的真实锚点，共用一个进度；不匹配的元素不强行飞行。动画应支持同步归位、逆序、清理及减少动态效果。已有单元素案例和历史参数保持不变。

## P0 机制优先 · 举一反三（2026-12-28 用户确认）
**动效的基本单位是机制，而不是组件。** 先读 [FMV-MECHANISM-FIRST-001](design/shared/mechanism-first.md)：识别真实对象/目标，再查独立[机制目录](catalog/mechanisms.json)与组合配方；把不变量、适配变量、对象/几何、通道所有权、依赖、交接、反例和实际验收写清。可调用 [机制迁移工具](packages/core/mechanism-transfer.mjs) 推导共享轨道、级联排序及时间轴冲突，不能把计算通过冒称真机通过。Exact保留原版，Transfer默认；复用后的案例反哺机制而非重复发明编号。未覆盖项回到原始来源，不自动匹配或假称全库覆盖。

## P0 全库双模式复用（直接复用 + 原理迁移）
**默认迁移，明确复刻才按原版复制。** 每个新页面/App 先执行 [原理迁移工作流](design/shared/transfer-workflow.md)，从任务目的、对象身份、几何拓扑、时间关系、业务约束检索 [机制配方](catalog/transfer-recipes.json)，而不是只按组件名匹配。已有实现需与目标场景匹配才直接使用；不得因相似而机械照抄。
任何组件、案例、材质、页面模式必须遵循 [FMV-DUAL-USE-001](design/shared/dual-use-contract.md)。直接复用必须固定来源、入口、默认参数、依赖和验证级别；迁移复用必须分析对象、几何、时序、布局、中断、可变形态、跨端及至少两个应用场景。不是看到相似效果就套原案例。历史待复核见 [补齐清单](catalog/dual-use-inventory.json)，未复核不得标已完成。

用户提笔画生长、连线带动容器显形、节点自动避让、页面从线端出现：优先读 [FMV-INK-GROWTH-001](skills/fluid-motion-vault/references/motion/ink-growth.md)，选择原版案例或通用 module，不限定于导图。

## P0 全局 App 开发、更新与设计协作

新建或升级任一 App 的任何渠道，先读 [App 发布与设计协作契约](design/app/release-and-preview-contract.md)。每次交付核对独立云端签名发布、应用内更新和安装包自动清理。需要用户确定动效或材质参数时，提供可交互预览和确认回传。
所有 App 默认实现启动自动检查更新和四线程下载，并提供手动检查、稍后更新、失败重试。遵循 FMV-APP-UPDATE-001，平台限制须在交付中说明。
有互动、消息或需要及时响应该事件的 App 同时遵循 FMV-APP-NOTIFY-001。默认配套应用内消息、前台横幅和可授权的系统通知，保持去重、隐私和深链一致。


## P0 全局网站迭代：旧 URL 永久绑定原版本

所有 FMV 网页发布/升级必须遵循 [FMV-WEB-RELEASE-IMMUTABLE-001](design/web/release-version-contract.md)。默认先判断 Version（UI、布局、动效、功能或交互逻辑的迭代，独立版本 URL 并冻结历史快照）、Content（新增学习题目、文章、作品或词汇等，独立内容 ID 与档案，更新内容索引而非复制网站）、Live（明确需要实时同步的目录，使用单独可变入口）。具体情况具体分析，用户当次明确要求优先；不得把已交付历史版本链接转向最新版。 首次设计交付与需要对照的功能迭代保留独立版本；内容更新仅添加数据及登记。历史冻结路径发布前核对 tree SHA；交付与变更类型相符的专属链接。

## 角色

- **FMV 3.2.1** (`skills/fluid-motion-vault/SKILL.md`)：怎么动？精确 Motion DNA、触发词、原版时间参数、跨端移植规则。
- **Apple Fluid 4.0.3** (`baselines/apple-fluid-app-design-4.0.3.skill`)：怎么设计？布局、视觉层次、iOS 风格、质量验收。该文件原样留作只读基线；不要自动升版。
- **App Forge 1.0** (`skills/app-forge/SKILL.md`)：怎么真正复用？源码、API、测试、依赖、版本化集成。
- **统一目录** (`catalog/components.json`)：用户需求 → 搜索资产 → 阅读 Skill → 选择独立实现 → 测试 → 集成。

## v2.0 页面级设计入口

- **先选页面 Pattern**：`catalog/page-patterns.json` + `design/page-patterns.md`。不仅要考虑单个动画，还要确定整体布局、触控密度、页面进入/退出与常驻操作区。
- **统一语义 Token**：`design/tokens.json` + `packages/web/design-system.css`，不同主题通过 role 映射，禁止在业务组件中到处写 HEX。
- **可运行四页面样板**：`examples/starter-web/`，离线打包为 `docs/showcase.html`，不要将演示数据/模拟 Agent 结果作为真实工具返回。
- **验证关卡**：`design/quality-gates.md` + `tests/validate_design.py`，视觉、性能、无障碍、真机都要分别报告。
- **Android 移植**：先读 `design/android-porting.md`，现成 Web Demo ≠ Compose/Android 已实现。

## P0：功能图标绝不使用文字字符

全项目禁止将 Unicode 字符、Emoji、HTML 实体、CSS `content` 或 `Text`／`span` 文本作为功能图标。**必须**是 SVG/Canvas/CustomPainter/VectorDrawable/CSS border 等真实几何图形，参考 [FMV 强制 Icon Policy](skills/fluid-motion-vault/references/icon-policy.md)。

遇到「Nexa 级项逐联、展开箭头旋转」，无条件采用 `FMV-DISCLOSURE-TODO-001` 的原版 8×8px 双边框几何，绕自身中心 180°、420ms 无过冲平滑过渡（旧弹性曲线仅历史参考），不能退回字符箭头、两种字符互换或随意换形状。配合 `FMV-DISCLOSURE-CASCADE-001` 同步展开。此规则高于旧 Demo 和默认设计模板。

## 选择流程

1. 先从 `catalog/page-patterns.json` 选择页面范式，确认用户目标平台与现有技术栈：Android View / Compose / Web / 其他。不要将 Java Android View 代码误当成 Compose 组件。
2. 明确“控件身份、变化状态、触发手势、期望反馈”，关键词检索 `catalog/components.json`。
3. 有可执行源码时先评估是否匹配目标场景；复刻保留原参数，迁移则优先复用可验证数学/状态逻辑，依据布局、用户偏好、可视性与时序独立适配。没有源码时按真实规范独立实现并注明限制。
4. 对页面分层/排版/玻璃质感等疑问再参照 Apple Fluid，不用装饰动效代替有意义的交互。
5. 集成前先做“业务隔离清单”：数据流是否改动？原监听器/事务/权限有没有变化？能否通过关掉模块回退？
6. 单测 + 浏览器交互/Android 真机验证 → 仅提交最小差异与回归报告，严禁声称未经验证的内容已通过。

## 锁定与隔离优先级

用户已经验证并 locked 的 Stable 支付捕获/记账链、全局通知、播放器数据、本地数据库，以及无障碍权限链等，不允许为了换一个动画做旁路重构。只读源项目压缩包不放在仓库中，使用 `catalog/source-manifest.json` 做来源核验。若目标源码版本更新，必须重新分析差异，不从旧版本盲拷代码。

## 用户示例

- “给新记账 App 加 Lunaxy 那种长按排序+让开” → `FMV-DRAG-REORDER-001` + `FMV-DRAG-YIELD-001`；目标为 Android View 时按 `packages/android` 调用并做手势冲突验收。
- “从页角掀起，像真书一样翻页” → [FMV-READER-PAGE-CURL-001](skills/fluid-motion-vault/references/motion/reader-page-curl.md)：先决定翻页、缩放与侧栏的手势所有权；用 [V1.0 实验室](docs/page-curl/v1.0/index.html) 对照正反面、回弹和高清交接。
- “像 Lunaxy 封面翻背面看歌词” → `FMV-CARD-FLIP-001`，两面都保持存活。
- “Nexa 那种级项逐联展开” → `FMV-DISCLOSURE-CASCADE-001`，目前文档模式可用，尚未升级到当前仓库的独立生产组件。
- “好看的 Agent 工具调用轨迹” → `FMV-AGENT-WORKSPACE-001`：真实事件轨迹与 Web 参考工作台；Lunaxy 原生完整面板仍按固定源码适配，不标 verified。


## FlowLedger v2.1.14 — FMV 3.2.1 专用路由

用户提“底部 Tab 橡胶”“卡片左滑有阻力、两档震动”“删账单右上斜飞”“删除后下面自动补齐”时，优先依次阅读：
1. `skills/fluid-motion-vault/references/motion/ledger-elastic-tab.md`
2. `skills/fluid-motion-vault/references/motion/ledger-rubber-swipe.md`
3. `skills/fluid-motion-vault/references/motion/ledger-delete-flight.md`
4. `skills/fluid-motion-vault/references/motion/ledger-list-reflow.md`

按 `catalog/components.json` 找精确原生 Kotlin 源、Demo 和纯运动模型。`FlowLedger` 项目的业务删除回调不得被 FMV 组件包代替，绝不可修改支付监听、原账本、数据库与通知；只读参考固定 commit。Web/Android Haptic 不等价，未做真机测试不标记 verified。


## FMV 3.2.1.0 · Wenku8 Flutter 原版 UI / Motion / Layout 路由

用户提「Wenku8 玻璃菜单从按钮长出来」「顶底栏 sticky 模糊」「页面切换小组件微晃」「封面飞向详情并弹性落位」「搜索栏下方书名/作者/标签切换」时，先读以下明确的参考文件：

- [Wenku8 原版案例学习报告](skills/fluid-motion-vault/references/case-studies/wenku8-flutter-v056.md)，34 个模式 + 原版截图、源码行链接；
- [Wenku8 Editorial Archive 8 条排版原则](skills/fluid-motion-vault/references/layout/wenku8-layout-system.md)；
- [FMV 34 项模式总索引](skills/fluid-motion-vault/references/catalog.md)，通过 `catalog/components.json` 用自然语言检索。

**证据等级严格区分**：`documented` 指静态源码归纳，不代表 34 个可直接执行的跨平台组件，更不代表真机 FPS 已测；只有 `code[]` 非空且有明确测试的 App Forge 条目才可列为 executable。不可把上游受 GPL 或第三方许可证约束的整份 Dart 源码及图片直接塞进私有闭源 App。原项目固定 `mikufoxxx/Wenku8_Flutter@24a31d1`，已有 Stable/签名/业务数据链不在 FMV 修改范围。


## Arc Reader 搜索页四段 Tab · 录屏实测案例（2026-11-12）

用户要求「Arc Reader 搜索页书名/作者/标签/ID 的 Tab 切换」时，**优先组合现有 `FMV-WK8-GLASS-008` + `FMV-WK8-SEARCH-002`**，阅读 [录屏观察与上游源码对照](skills/fluid-motion-vault/references/case-studies/arc-reader-search-segment.md)。胶囊选中运动、placeholder 变化、搜索结果骨架是三个独立状态过程。此条为观察案例，非 Arc v2.2.10 APK 的源码审计，不标 verified；不要创建与现有 Wenku8 Segments 重复的基础动效 ID。


## Web / App 双轨设计路由 · 2026-11-13 增量规范

用户任务为 HTML、网页、数据可视化、浏览器互动时，优先阅读 [Web Design Track](design/web/README.md) 与 [Shared Interaction Contract](design/shared/interaction-feedback.md)，再去原 FMV 选择动效。原生 Android/App 任务仍走 [App Design Track](design/app/README.md) → App Forge / Android Porting。

**P0 点击反馈规则**：用户明确禁止按钮点击后出现或残留任何“矩形阴影框”；允许物理按压连续缩小后单调复位；禁止弹跳、过冲及闪烁。区分触摸/鼠标点击后的持久焦点、CSS box-shadow、浏览器 tap highlight 与键盘可见焦点。不能以全局 outline:none 牺牲键盘无障碍；扁平焦点优先下划线或单边标记。Web 可选择性加载 `packages/web/clean-press.css`，不要全局覆盖旧项目。

**两类水波**：网页主题变化才用点击位置起点的**全屏**扩散；地图视图等局部组件只在对应 viewport 中扩散。分层避免挡住图表与按钮。界面上不得在主图之上叠放无意义“无底图”等说明卡。深色模式须同步地图底板、轮廓、坐标、图例与图表，不能只换外围背景。详见 [Web Patterns](catalog/web-patterns.json)。

**互通而不混码**：Web / App 共享 FMV Motion DNA、语义状态、交互偏好与验收方式；各端独立实现 CSS/PointerEvent 与 Canvas/View/Compose，保持原 Android Stable、签名、数据库、Apple Fluid 基线和既有 FMV 规则不变。本增量目录绝非新建第二个 FMV。


## FMV 三字母统一别名（2026-11-13，必读）

**FMV = Fluid Motion Vault = 此 GitHub 仓库 C666249/personal-app-stack 的整体 Web + App + Motion 设计系统。** 用户后续提到「FMV」「去 FMV 看看」「推送 FMV」，均优先定位此仓库；不要误认为只指 `skills/fluid-motion-vault/` 子库。Brand 在 README 中展示为 FMV；GitHub slug、package.json name 不重命名，以保护旧 Actions/项目引用和已发布 App。

用户新增 HTML、地图/统计图/交互网页时，优先查 `design/web/cases/chicago-2011-v16.md` 及 `catalog/web-patterns.json`，按需移植 `packages/web/fmv-chicago-motion.mjs`。固定容器惯性液位 / 白线自底生长 / 首次进入视口入场 / 500ms 数字增长都已有真实 Web 适配源码。禁止每次点击重放整图、禁止矩形阴影框、禁止用整体 scaleY 模拟水面。跨端移植要以 `FMV-GAUGE-SLOSH-001` 的物理语义独立 Native 实现，不能粘贴 CSS 代替。原有 APK Stable/Beta/Cloud 不修改。


## FMV Motion Atlas 自动同步入口（2026-11-13）

- 唯一总展厅：`docs/fmv-motion-gallery.html`，源模板 `docs/fmv-motion-gallery.template.html`，生成器 `scripts/build-fmv-motion-gallery.py`。
- 所有 App/Web Motion 资产均按唯一 ID 检索。新增组件先登记到 `catalog/components.json`、`catalog/web-patterns.json` 或 `catalog/page-patterns.json`；独立 Markdown FMV 规范文档也会被生成器扫描归档。
- **不要手改生成后的 HTML**。合并到 main 后 `.github/workflows/sync-fmv-motion-gallery.yml` 自动构建并更新总展厅。需要立即重建请执行 `python3 scripts/build-fmv-motion-gallery.py`。
- 预览里的“动效示意”只用于识别动作类型，严禁当成完全相同的原生实现；以编号、原始文档、source/code/upstream 为精确复用依据。
- GitHub 仓库继续私有；不未经同意开 GitHub Pages，不公开 App 源码或用户业务数据。


## FMV Real Case 002 / V21 响应式可视化

遇到「手机图例盖住坐标轴」「桌面正常、手机重叠」「地图色条要横排」时，先读取 `design/web/cases/chicago-2011-v21-responsive.md` 和 `catalog/web-patterns.json` 的 `FMV-WEB-VIZ-REFLOW-001`。推荐 opt-in `packages/web/responsive-viz.css`，但不要机械套用到没有安全留白的桌面图表。

复用准则：按图卡容器宽度适配；窄屏图例从覆盖层迁到图下；完整轴线、色度语义、坐标比例不变；桌面基线保留；resize 不清空业务状态、不重播全图入场。该 Web 布局模式不能冒称 Native 已适配。

## P0 Web 双端布局验收（Six V1.9）

- 手机、桌面响应式为所有网页默认要求，无需用户反复强调；能打开不等于双端适配。桌面应利用可用宽度，按任务重排多列/对照/侧栏，同时控制阅读行长；禁止将手机窄容器简单居中并留下无意义的大块空白。已有用户确认的手机样式不得因桌面优化退化。
- 全宽吸顶导航的背景覆盖视口左右边缘，不能露出底层色带或滚动正文；内部按钮的合理边距、圆角与动效保持独立。使用不造成横向溢出的背景延伸方式，区别于将所有控件硬拉满。
- 至少验证 360/390/430px 手机及 1280/1440/1920px 桌面，检查实际内容宽度、横向溢出、吸顶覆盖、滚动与交互、断点切换；记录真实浏览器截图/测试结果和未测试真机，不以 CSS 媒体查询或语法检查代替视觉验收。

## FMV-MATERIAL-LUME-GLASS-001 · Lume 液态玻璃
所有“Lume 玻璃/真实液态玻璃”任务先读 [材质 DNA](skills/fluid-motion-vault/references/motion/lume-liquid-glass.md) 和 [三端适配契约](design/shared/lume-glass-platform-contract.md)。浏览器使用实际 shader，原生平台分别实现和验收，禁止把 Web 试验当成 Android/PC 原生已验证组件。遵守上游 MIT 与 Lume AGPL 的区别。


## P0 高频动效路由 · 共享元素与搜索
用户说“共享元素转场 / 同一对象连续变化 / 卡片展开返回 / 数据飞行”时，优先读 [深度研究与通用核心](skills/fluid-motion-vault/references/motion/shared-element-core.md)，按稳定 ID、实测几何、单一视觉所有权、多轨同步、动态锚点、落位交接设计，不将整页缩放或淡入冒充 Hero。可执行 core + Web adapter 分别在 packages/core/shared-element.mjs、packages/web/shared-element.mjs；原版三个项目入口仍有效。搜索优先读 [组合指南](skills/fluid-motion-vault/references/motion/search-transfer.md)：下沉、原行生长、常驻输入、历史级联、词语 Hero 独立组合；按场景选，不强制下沉或聚焦。先验证身份和目标布局，再适配。通用适配器是 beta，原生/视觉验收不得省略。


## P0 · FMV Pro Agent 完整工作台（2026-12-09）
用户说“加 AI Agent / Nexa Agent / Lunaxy Agent / FMV Pro Agent”时，**先读 [FMV-AGENT-WORKSPACE-001](skills/fluid-motion-vault/references/layout/agent-workspace.md)**，再按功能依赖调用已有输出、表单、统计、文件和呼吸资产。默认复用整个功能链而不是只做输出卡片：入口、双指唤醒、可拖动全屏容器、历史侧栏、IME/滚动、消息操作、真实执行轨迹、结构化结果、文件预览和宿主工具适配。V1.1 增加连续旋转附件菜单、照片/文件选择器分流、显式发送的多模态输入、本地会话搜索和原子档案适配；详见同一技术档案。核心与 Web reference 使用 packages/core/agent-workspace.mjs、packages/web/agent-workspace.mjs，原生手势单独接入。先做目标业务与手势所有权审计、主题/布局适配，保持源项目和签名不变；真实模型、数据与文件生成由宿主提供，不把 fixture 或原理示意冒充生产能力。用户要求原版复刻时读固定源码；默认因地制宜迁移，保留功能语义、允许换排版和主题。当前 extracted-beta，不能省略真机和实际 provider 验收。

## P0 Agent 输出能力路由
先读 [Agent 多块输出](skills/fluid-motion-vault/references/layout/agent-rich-output.md)，根据任务选择原生 Markdown、结构化澄清、真实业务卡片、图表、导图、表格和真实文件。模型只输出已注册 schema，宿主负责执行、数据准确性及事件；对统计先读取真实数据，对生成文件必须以实际文件结果确认，禁止假链接和直接执行任意模型 JS。已有呼吸球、Compose Markdown、选择表单优先复用；新增三项资产按其源码/平台/验证状态使用。不要把 WebView 组件冒充 Compose；音视频与通用沙箱不属于当前基础输出集合。

## P0 · 粒子移除动效路由

「Nexa 删除当前会话，斜向纸屑消散」选 [FMV-REMOVE-PAPER-001](skills/fluid-motion-vault/references/motion/chat-paper-dissolve.md)；「朝夕日记删除照片，颗粒风散」选 [FMV-REMOVE-WIND-001](skills/fluid-motion-vault/references/motion/photo-particle-wind.md)。先按对象（文本 vs 可访问图像像素）选择机制，两者不能互相冒充。已确认删除、归档或其他真实业务状态成功后才播放视觉；取消动画只收束已提交状态，不作为撤销。只看目标内容，不截图整个 App；原生 Canvas 与 Web DOM/Canvas 独立适配，不复制私有数据。独立 [V1.0 实验室](docs/transitions/particle-removal/v1.0/index.html)、[计算核心](docs/transitions/particle-removal/v1.0/particle-core.mjs)、[适配器](docs/transitions/particle-removal/v1.0/particle-web.mjs)、[测试](tests/particle-removal.test.mjs) 可复用。手机原生帧率与业务同步必须另验。
