## 2026-12-28 · 两类粒子移除 Motion DNA

## 2026-12-28 · 机制优先 v1.0
- 新增 8 项机制索引，独立于既有组件/配方；明确不变量、输入、参数、反例、适配来源与证据。
- 推导层按事实匹配、实际 ID/role 配对 Hero、测量布局推导级联顺序、检查组合通道冲突/因果依赖。新增跨对象/跨布局实验室和测试。
- 补上此前漏登记的 Agent Workspace / Diagonal Sweep 双轨记录；泛化搜索歧义测试要求具体机制，Orbit UMD 测试正确装载原实现，不更改原运行动效。
- 保留全部历史资产、Exact 原参数及应用 Stable；原生未复验不得标 verified。

- 新收录 FMV-REMOVE-PAPER-001 / FMV-REMOVE-WIND-001，分别核实 Nexa 稳定版当前会话删除与朝夕日记原生照片删除源码；形式、采样方式、时间、方程、业务提交和中断边界均独立记录。
- 新增不可变 V1.0 实验室 / 纯几何模型 / Web adapter 和 8 项 Node 测试，合成数据、种子、终态淡出包络、幂等清理、减少动态效果；不传播私有 App 源码及照片。不修改源项目 Stable。

## 2026-12-03 · Real Case 003 · 共享元素转场与「一带一收」交叉开关

- 新增真实案例 `design/web/cases/workbuddy-checkin-v5.md`：用户线上运行中的 WorkBuddy 多账号签到面板 v5.2，连续四轮返修后收敛的转场终态，逐条记录每次失败对应的规则。
- 新增完整源码示例 `examples/checkin-panel-motion/`（真实投产前端源码按 html/css/js 拆为 7 个文件，只做顶层块搬移，代码一字未改；比对 `#app` 文本与柱高数组确认与原 58KB 单文件一致。不比对截图——两次加载的时钟与轮询时间戳不同，像素必然有差异；仅数据层替换为脱敏快照并跳过访问码门）、可复用模块 `packages/web/fmv-crossflight.mjs`、模块最小示例 `examples/crossflight-switch/index.html`、动效规范 `skills/fluid-motion-vault/references/motion/web-crossflight.md`。
- 登记三个 Web 模式并升至 `catalog/web-patterns.json` 1.4.0：`FMV-WEB-SHARED-FLIGHT-001`（每帧重测两端的共享元素飞行，滚动位移自动成为合速度）、`FMV-WEB-CROSSFLIGHT-001`（旧项带飞行收起与新项带飞行展开同帧启动，串行瞬收方案废弃）、`FMV-WEB-LIQUID-COLUMN-001`（上涨期圆顶液面，落定必须收回圆角矩形）。
- 记录三个真实踩坑：坐标只算一次导致滚屏后飞行体留在旧位置；详情高度仍为 0 时测落点导致"先落错位置再跳一下"；旧卡折叠使新卡及其落点上移导致互斥切换乱飞（解法：先置新项状态再收旧项，并把 `shiftUp` 计入补滚预算）。
- 浏览器实测（390/375px）：切换 150ms 时两卡同时在中间高度、6 个飞行体；动画中滚屏 ±70px、快速连点、飞行中反向，飞行体相对两端连线垂距 ≤7px，结束态「恰好一项展开、零残留代理、零隐藏落点」。未做 Android 原生移植，不标 verified；未修改任何 App Stable / 支付 / 数据库 / 签名源码。

## 2026-11-30 · P0 Web 三类更新机制

- 根据用户确认，细化 Version / Content / Live 默认分类；纯内容增量不创建完整网站版本，新题独立档案、稳定 ID 与内容索引。UI/功能迭代保留冻结版本链接，实时同步单列。
- 同步 Agent、Skill、Web Track、发布与质量规范，原历史版本保护不变；按实际项目决定，无需每次新建仓库。


## 2026-11-30 · P0 网站版本不可变发布规范

- 新增 `FMV-WEB-RELEASE-IMMUTABLE-001`：每次网页迭代独立 URL，历史 HTML/CSS/JS/资源及入口冻结；禁止默认最新版重定向。用户明确授权的实时目录作为独立 live 入口保留。
- Agent 入口、Web Track、Skill、质量门槛与发布指南同步；提供 Git 冻结路径差异检查工具及单测。旧版恢复以真实 Git 提交为依据，不猜测重复 URL 对应历史。仅改发布规则，不修改既有动效或无关项目。

## 2026-11-13 · Chicago V21 响应式图表避让提炼

- 新增 `FMV-WEB-VIZ-REFLOW-001`，整理真实 V21 手机色标覆盖坐标轴问题。
- 新增 `packages/web/responsive-viz.css` 与 `examples/responsive-viz/index.html`，按容器宽度将色标从图面叠层切换至图下方。
- 增补浏览器视觉布局检查、色标方向一致性、禁止裁切坐标轴、宽度变化不重播动画等准则；AI 路由和 Web 索引更新。
- 增加 Python 验证并接入 CI；修正 FMV Motion Atlas 的 demo 链接优先逻辑；未修改 Android 或原 V21 HTML。

## 2026-11-13 · FMV 品牌统一 + Chicago V16 Web Motion Real Case

- 统一简称 **FMV / Fluid Motion Vault**，指现有 C666249/personal-app-stack 整体；**没有改 GitHub slug、npm package name、Android 工程**，保护兼容性。
- 新增 `design/web/cases/chicago-2011-v16.md`、`examples/chicago-heatmap-motion/index.html`、`packages/web/fmv-chicago-motion.{mjs,css}` 和测试。
- 登记真实网页动效：固定容器惯性液位、白实线向上生长、首次可见入场一次、数字 500ms 增长；数据夹具来自芝加哥 2011 真实月度统计。
- 大型 V16 HTML 的 Plotly vendor / 原始数据未纳入通用库；仅收录精选独立源码/真实案例；旧 App Stable 和原有 FMV 文件未改写。

## 2026-11-13 · Web / App 双轨 + 零残留矩形阴影反馈

- 增量创建 `design/web/`、`design/app/`、`design/shared/` 入口；共享原 `skills/fluid-motion-vault/` 和 App Forge，**未修改原 Android Stable 源码、签名、业务逻辑、旧 FMV 模式**。
- 新增网页交互模式索引 `catalog/web-patterns.json` 与 opt-in 样式 `packages/web/clean-press.css`。
- 根据芝加哥可视化页面反馈：禁止点击后残留矩形焦点阴影框；允许瞬态物理按压与果冻回弹，保留键盘的扁平可见焦点；区分局部/全屏水波、暗色地图一体化、无意义浮卡不得遮挡主图。
- 这些规则为 documented / Web CSS adapter，不宣称已对原生 Android 全量验收；无隐式全局 CSS 覆盖。

## FMV 3.2.1 补充案例 · Arc Reader 搜索四段 Tab · 2026-11-12

- 新增 Arc Reader 搜索页面录屏案例，对照 `FMV-WK8-GLASS-008` / `FMV-WK8-SEARCH-002`，记录四段共享胶囊、搜索 placeholder 切换、异步结果骨架交接的独立行为。
- 更新 SKILL 路由、AGENTS 和机器目录关键词，搜索 ArcReader 时直接定位已有模式与案例，不重复注册新的 Segmented 算法。
- 来源分级：用户视频为观察证据，Wenku8 v0.5.6 为官方源码基线；Arc Reader v2.2.10 APK 不视为可编辑源码。未修改 Arc Reader 业务 App 或安装签名。

## FMV 3.2.1 · Nexa disclosure glyph regression guard · 2026-11-10

- 唯一推荐 Nexa 8×8px、2px 双线几何 Chevron，固定中心旋转 180°、420ms 一次轻越界；不允许 Unicode 字符/Emoji/默认字体图标替代。
- 原 FMV Starter Showcase 的错误 Unicode 展开箭头已删除，改用 CSS 实体绘制；清理其它 Demo、Portal、FlowLedger Lab 的字符图标并换为 SVG。
- 新增跨 FMV、App Forge、AGENTS 的 P0 icon policy 与代码级回归检查；提高版本号至 3.2.1。
- 无更改原稳定版 App、业务逻辑、原有 FMV 模式 ID。

## FMV 3.2.0 · Wenku8 Flutter v0.5.6 原版组件与布局研究 · 2026-11-10

- 原 FMV Skill 原地升级：新增 **34 个**官方源码链接的 documented 模式：Glass 8、Navigation 6、Search 4、Cover/Shelf 7、Content 6、Reader 3。
- 新增中文版详尽学习报告、官方发现/阅读/设置页截图链接、八条 Editorial Archive 布局思想与迁移优先级；全量 pinned commit 来源及 Reduced Motion/交互约束。
- `catalog/components.json` 机器索引拓展至 47 项；新增 `FMV-WK8-*` 专项来源字段。更新 AGENTS/Skill 导航、验证脚本，提供可重复打包的 `.skill`（ZIP）工件。
- 此次不拷贝官方完整 Dart 源码、不把其截图或版权图像打包进 Skill；未做 Android 真机 1:1 动效验证，统一登记为 `documented`。
- FMV 3.1、App Forge、Apple Fluid 基线和 Arc Reader/FlowLedger/Lunaxy 稳定业务源码均不修改。

## 2.1.0 · FlowLedger Motion DNA · FMV 3.1.0

- **原有 FMV Skill 原地迭代**：新增 4 个 FlowLedger 原生动画模式：底部弹性 Tab、双档手势阻力/触觉、卡片弧形右上飞出、稳定 ID FLIP 补位。
- GitHub FlowLedger v2.1.14 源码冻结在 commit `560e6579e2989b1773d70bed57b324918af61867`，原样归档 5 个 UI-only Kotlin 文件作为源码案例，不涉及数据库/支付路径。
- Web Motion Lab（移动端 Pointer 交互 + 浏览器可选 Vibrate）与纯几何模块、离线 HTML、四项核心单测。
- 保留 FMV 3.0 已有模式与 Apple Fluid、原项目 Stable；Android 真机触感与掉帧尚未验收，不标为 verified。

## 2.0.0 · Page-level Design System

- 新增两套 semantic tokens、Web design-system CSS、可复用导航/滚动/焦点 shell。
- 新增 6 个页面范式（4 个 Web demo，2 个原生参考），以及质量验收与 Android 移植指南。
- 新增 Atelier 四页交互模板，完整离线单文件 Showcase，追加入口到原 Portal。
- 新增 route/stagger 单测、设计目录和展示产物一致性检查；Stable 与历史 Skill 原样保留。
- **限制**：Agent 为本地模拟，Android 原生与帧率尚需设备验证，不标记 verified。

# Changelog

## Stack v1.0.0 · 2026-10-12

- 创建统一技术栈入口（AGENTS.md / catalog）和 App Forge v1.0.0 Skill。
- FMV 2.9.0 **增量升级为 3.0.0**：增加 `FMV-DRAG-REORDER-001`、`FMV-DRAG-YIELD-001`、`FMV-CARD-FLIP-001`。
- 添加 Lunaxy V133 衍生的 Android View 组件与纯逻辑 / Web 适配；保留原版数值。
- 添加可搜索主页、手势/翻转交互 Demo、测试与 GitHub CI。
- 明确源码状态为 extracted-beta，尚未声明经过目标 Android 真机验收。


## 2026-12-07 · Principle transfer workflow
- 默认原理迁移，明确复刻才 Exact；新增机制检索与可执行级联、权重几何规划。
- 复核 Study Hub 横向幕布、非模态搜索、四槽科目 Tab，保留原版参数与现有 Stable。
- 增加六组数值/规则回归测试；未做原生或完整真机验证。
