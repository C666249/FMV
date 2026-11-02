---
name: fluid-motion-vault
description: UI 动效与动态背景模式库（Fluid Motion Vault）。用于选择、实现、适配和移植可复用的 UI 动效与背景视觉，包括控件状态变化、导航、卡片、数字、菜单、液体/果冻反馈，以及粒子场、GPU 环境背景等。Use for UI animation, micro-interactions, ambient backgrounds, particle fields, GPU visuals, and web-to-mobile motion porting.
metadata:
  version: "3.1.0"
  library: "Fluid Motion Vault｜流体动效库"
  language: "zh-CN + English terminology"
---

# Fluid Motion Vault｜流体动效库

这是一个**以中文为主、关键技术术语保留英文**的 UI 动效 + 动态背景模式库。现在明确分为 `references/motion/` 与 `references/backgrounds/` 两类。

使用本 Skill 时，不要只按“看起来很炫”来选动画，而要先判断：**哪个 UI 对象（Object）发生了什么状态变化（State Change），以及它在变化前后是否应该保持同一个对象身份（Object Identity）**。

## 使用流程（Workflow）

1. 识别 UI 对象、当前状态、目标状态和触发方式（Trigger）。
2. 先判断属于 **UI Motion** 还是 **Background Visual**，再到 [references/catalog.md](references/catalog.md) 中匹配最接近的模式。
3. 实现前先阅读对应模式文件，不要只根据名字猜效果。
4. 保留该模式的核心“动效语义（Motion Semantics）”：连续性、时间性格、对象身份、中断/重定向行为、可访问性。
5. 如果目标是移动端/原生 App，必须先读 [references/mobile-porting.md](references/mobile-porting.md)，**移植行为，不机械复制 Web CSS / DOM API**。
6. 平台或用户启用 Reduced Motion / 减少动态效果时，应提供降级方案。

## 快速路由（Routing Shortcuts）

- 异步任务、加载环、进度环、完成变勾、失败变叉 → `FMV-STATUS-001`
- 液态导航、气泡导航、选中胶囊像液体凝聚 → `FMV-NAV-GOOEY-001`
- 3D 卡片堆叠、前卡退出、后卡依次补位 → `FMV-CARD-SWAP-001`
- 数字上下滚动、机械里程表、KPI 数字滚轮 → `FMV-NUM-COUNTER-001`
- 层级菜单、树状导航、分支线展开、选中路径描边 → `FMV-MENU-BRANCH-001`
- 文件夹打开、标签/便签从文件夹弹出、漂浮碰撞 → `FMV-FOLDER-FLOAT-001`
- 液位仪表、液体晃动、惯性倾斜、拖动液位 → `FMV-GAUGE-SLOSH-001`
- 果冻单选、选中项膨胀、邻项让位、胶囊推挤 → `FMV-SELECT-JELLY-001`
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

## 质量规则（Quality Rules）

- **直接操控（Direct Manipulation）**：拖拽时尽量 1:1 跟手；松手后再使用 spring / snap。
- **可中断（Interruptible）**：新输入应尽量能打断或重定向正在进行的动画。
- **展开箭头默认规范**：标准 Disclosure / Accordion / 清单展开箭头优先使用 `FMV-DISCLOSURE-TODO-001` 的同一对象 180° 弹性旋转，不做 glyph swap 或生硬瞬时翻转。
- **逐项展开默认规范**：当展开的是多行子清单/设置组/工具调用明细时，优先使用 `FMV-DISCLOSURE-CASCADE-001`：先释放真实容器高度，再以有上限的 stagger 逐项 reveal；收起倒序回收；快速反向必须从当前高度与当前行状态 Retarget，不能重置后重播。
- **Todo 组合规范**：用户说“像 Nexa Todo 那样展开”时，默认同时组合 `FMV-DISCLOSURE-TODO-001`（箭头）+ `FMV-DISCLOSURE-CASCADE-001`（内容），除非用户明确只要其中一部分。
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


## FoldFrame / 光学玻璃与空间照片（候选）
- 光学折射玻璃、液态胶囊（AndroidLiquidGlass / Backdrop）→ `FMV-GLASS-REFRACTION-001`，见 [references/motion/glass-refraction-backdrop.md](references/motion/glass-refraction-backdrop.md)
- 照片背景上的固定玻璃工具栏（Haze）→ `FMV-GLASS-HAZE-001`，见 [references/motion/glass-blur-haze.md](references/motion/glass-blur-haze.md)
- 3D 相册页与纸张封面（Compose Animations 参考）→ `FMV-SPATIAL-PAGE-001`，见 [references/motion/spatial-folded-photo.md](references/motion/spatial-folded-photo.md)
- 长按抬升照片，稳定 ID 拖拽排序 → `FMV-PHOTO-DRAG-001`，见 [references/motion/foldframe-magnetic-grid.md](references/motion/foldframe-magnetic-grid.md)
以上均标记 candidate/extracted-beta；不得声称已手机实测。三份上游仓库仅作技术来源，未整仓拷入本 Skill。
