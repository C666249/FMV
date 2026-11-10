# 来源说明（Source Notes）

本 Vault 的部分动效行为参考了外部 UI 示例，包括 React Bits 中的 Status Mark、GooeyNav、CardSwap、Counter，以及为本 Vault 重新整理的 Motion DNA、触发规则和跨平台移植规范。

React Bits 源仓库（Upstream Repository）：
https://github.com/DavidHDev/react-bits

## 收录原则（Inclusion Policy）

ChatGPT Skill 包主要保存：

- 动效语义（Motion Semantics）
- Motion DNA
- 触发词（Trigger Phrases）
- 使用/禁用场景
- 移动端移植规则
- 来源说明

它不会把第三方完整组件源码作为 Skill 本体重新分发。需要精确 Web 实现时，应查看上游仓库并确认其当前许可证（License）。

## 术语语言（Terminology）

为了兼顾中文可读性和 AI/开发工具检索准确性：正文中文优先，标准技术名、库名、API 名和模式 ID 保留英文。

## 新增来源（v2.3.0）

### Branched Menu
- React Bits 页面：https://www.reactbits.dev/micro/branched-menu
- Vault ID：`FMV-MENU-BRANCH-001`
- Web 参考实现使用 React、SVG path、CSS grid fold 与 `stroke-dashoffset`。

### Folder Float
- React Bits 页面：https://www.reactbits.dev/micro/folder-float
- Vault ID：`FMV-FOLDER-FLOAT-001`
- Web 参考实现使用 React + `matter-js`，用于展开后的漂浮/碰撞/拖拽。

### Slosh Gauge
- React Bits 页面：https://www.reactbits.dev/micro/slosh-gauge
- Vault ID：`FMV-GAUGE-SLOSH-001`
- Web 参考实现使用 React + CSS clip-path + 自定义阻尼/速度积分模拟液面。

## 新增来源（v2.4.0）

### Jelly Radio
- React Bits 页面：https://www.reactbits.dev/micro/jelly-radio
- Vault ID：`FMV-SELECT-JELLY-001`
- Web 参考实现使用 React + `motion/react`；核心不是某个 CSS 技巧，而是“Selected Chip 横向/纵向双 Spring 膨胀 + 邻项 Barge + 距离 Stagger + 可中断 Retarget”。


## 新增来源（v2.5.0）｜Backgrounds 分类

### Particles
- React Bits 页面：https://www.reactbits.dev/backgrounds/particles
- Vault ID：`FMV-BG-PARTICLES-001`
- 分类：`references/backgrounds/`
- Web 参考实现：React + `ogl` + WebGL/GLSL Point Sprites。

### Aero Shards
- React Bits 页面：https://www.reactbits.dev/backgrounds/aero-shards
- Vault ID：`FMV-BG-AERO-SHARDS-001`
- 分类：`references/backgrounds/`
- Web 参考实现：React + `vgpu` + WebGPU/WGSL，多 pass 后处理、pointer field、ripple、hold-to-gather 与运行时质量调节。

### 目录结构变更
从 v2.5.0 开始：
- UI/控件/状态动效 → `references/motion/`
- 环境/粒子/GPU 背景 → `references/backgrounds/`


## 来源补充（v2.5.1）

### Gooey Nav
- React Bits 页面：https://www.reactbits.dev/c/components/gooey-nav
- Vault ID：`FMV-NAV-GOOEY-001`
- 分类：`references/motion/`
- 说明：该模式此前已收录；本次补充明确组件页 URL，并确认它仍属于 UI Motion，不作为 Background 重复收录。


## 新增来源（v2.6.0）

### Rubber Segment
- React Bits 页面：https://www.reactbits.dev/micro/rubber-segment
- Vault ID：`FMV-SEG-RUBBER-001`
- 分类：`references/motion/`
- Web 参考实现：React + `motion/react`，包含可拖拽 Thumb、Rubber Overdrag、Release Velocity、Flick Projection、Stretch/Squash 与 Reduced Motion。


## 新增来源（v2.7.0）

### Todo Disclosure Chevron
- Vault ID：`FMV-DISCLOSURE-TODO-001`
- 分类：`references/motion/`
- 来源：用户提供的 `Nexa-V1.0.25-Stable(1).zip` → `ui/todo.html`，并镜像至 `android/app/src/main/assets/todo.html`。
- 来源文件 SHA-256：`f255e6be152d3f41035d24a2f6620c21fc1b26fdf4bcec0a9e9b6dd760de1425`。
- 核心生产参数：同一 8×8 几何 Chevron，`45° → 225°`（原生 Vector 等价 `0° → 180°`），`420ms cubic-bezier(.22,1.35,.36,1)`，`translateY(-2px) → translateY(2px)` 光学校正，容器按压 `scale(.90)`。
- 收录方式：保存用户项目源码中与该动效直接相关的**蒸馏代码、Motion DNA、跨平台移植规则与验证信息**，不复制整个 Todo 组件或业务逻辑。


## 新增来源（v2.8.0）

### Progressive Disclosure Cascade
- Vault ID：`FMV-DISCLOSURE-CASCADE-001`
- 分类：`references/motion/`
- 来源：用户提供的 `Nexa-V1.0.25-Stable(1).zip` → `ui/todo.html`，并镜像至 `android/app/src/main/assets/todo.html`。
- 来源文件 SHA-256：`f255e6be152d3f41035d24a2f6620c21fc1b26fdf4bcec0a9e9b6dd760de1425`。
- 生产入口：`animateChecklistCascade()` + `toggleChecklistExpanded()` + `.todo-checklist-shell` transition。
- 核心语义：Measured Drawer、展开正序/收起倒序、Capped Stagger、按行数自适应容器时长、快速反向从当前高度 Retarget。
- 收录方式：保存与该动效直接相关的少量蒸馏源码、Motion DNA 与跨平台规则，不复制整个 Todo 业务组件。


## 新增来源（v2.9.0）

### Lattice Loader
- React Bits 页面：https://www.reactbits.dev/c/micro/lattice-loader
- Vault ID：`FMV-LOAD-LATTICE-001`
- 分类：`references/motion/`
- Web 参考实现：React + CSS Phase-offset Lattice；支持 3×3/4×4、Working/Done/Error、实时 Timer、Glow、自定义 Pattern 与 Reduced Motion。
- 收录方式：保存 Motion DNA、触发规则、参数语义与跨平台移植策略，不在 Skill 本体重分发第三方完整组件源码。


## 新增来源（v3.0.0）｜Lunaxy V133 Stable

- 基线：用户提供 `LunaxyMusic-V133-Stable-Source.zip`；**只读输入**，此版本未修改 Lunaxy Stable。
- `FMV-DRAG-REORDER-001`：`app/src/main/java/com/xingyu/music/MainActivity.java` → `ReorderGestureController`、`resolveTarget`、`finish`。
- `FMV-DRAG-YIELD-001`：同文件 → `animateSpringReorderTarget()`、`smoothstep01()`；`app/src/main/java/com/xingyu/music/ui/SpringMotion.java` → `shiftYFollow()`。
- `FMV-CARD-FLIP-001`：`app/src/main/java/com/xingyu/music/ui/ArtworkFlipView.java`。
- 提取策略：保留参数和物理语义，先隔离业务依赖，再为独立 Demo 和 Android 应用适配；不将完整播放器源代码公开或复制到 Skill 中。
- 校验边界：此版完成基线参数比对与纯逻辑/静态 Demo 测试；Android 真机手感与所有 OEM 设备表现**仍需实际集成验证**。


## 新增来源（v3.1.0）｜FlowLedger 2.1.14
- 私有来源仓库：`C666249/FlowLedger`；冻结源码提交：`560e6579e2989b1773d70bed57b324918af61867`；版本由 `CHANGELOG_V2.1.14.md` 核定。
- 原版 Android Kotlin 文件：`ElasticSegmentBar.kt`、`LedgerSwipeRow.kt`、`LedgerDeleteFlight.kt`、`LedgerListReflow.kt`、依赖 `UiKit.kt`。仅从已有自有 App 中复用**UI-only 动效类**，不复制支付/监听/数据库业务链。
- 文档分别见 `motion/ledger-elastic-tab.md`、`motion/ledger-rubber-swipe.md`、`motion/ledger-delete-flight.md`、`motion/ledger-list-reflow.md`。
- 完整 Native 参考源码由 App Stack 的 `packages/android/reference/flowledger-v2.1.14/` 提供（原版包名，避免误当作独立依赖）；与当前 FMV Skill **同一套版本**。
- 特别区分：原生设备 Haptics 使用 `View.performHapticFeedback`，Web 只做有限设备模拟；Web 的弧长路径/流畅度属于近似移植而非真机 1:1 证据。

## Wenku8 Flutter v0.5.6｜官方原版专项研究（FMV v3.2.0）

- **官方仓库**：https://github.com/mikufoxxx/Wenku8_Flutter
- **固定审阅版本**：[`24a31d15093fbdab2131872fcfbd97d1801da98d`](https://github.com/mikufoxxx/Wenku8_Flutter/tree/24a31d15093fbdab2131872fcfbd97d1801da98d)，对照 v0.5.6 源码（不是 Arc Reader 的下载/书源逻辑）。
- **许可边界**：上游根 `LICENSE` 文件为 GNU GPL 许可文本；`third_party/` 还有分别授权的依赖。FMV 只做源码链接和原理蒸馏，不把原项目控件源码、版权图片、字体、图标、完整 UI 资产打包进 Skill。具体代码复用须按对应源码/依赖许可证处理。
- **原版图**：[发现页](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/discovery.png)、[阅读页](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/reader.png)、[设置页](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/settings.png)。此处引用的是静态截图，不能作为动效实测证据。
- **主参考报告**：[Wenku8 Flutter 学习报告](case-studies/wenku8-flutter-v056.md)；**八条布局准则**：[Editorial Archive Layout](layout/wenku8-layout-system.md)。
- **六组动效**：`motion/wenku8-glass.md`、`wenku8-navigation.md`、`wenku8-search.md`、`wenku8-cover-shelf.md`、`wenku8-content.md`、`wenku8-reader.md`。
- **级别**：`documented`（静态源码已经验证类/路径和关键数值；未做 Wenku8 真机动效逐帧录制，也未将 34 项移植为独立生产库）。
