---
name: app-forge
description: 用户私有 App 源码复用中枢，按已有技术栈检索可执行组件；隔离 Stable 生产工程，进行跨平台移植、测试和版本化集成。
metadata:
  version: "1.0.0"
  ecosystem: "Personal App Stack"
  language: "zh-CN"
---

# App Forge｜真实组件复用 Skill

这是已有 FMV（动效规则）与 Apple Fluid（设计规范）**之外的第三个 Skill**。它不替代两者，负责定位可以实际安装/复制的成熟模块、识别业务依赖、输出接入代码和安全验收。仓库总入口见 `../../AGENTS.md`。

## 触发场景

用户提出“像 Lunaxy/Nexa/LumiFloat 那样实现”、“把现有动效移到另一个 App”、“开发新 App 复用现成能力”、“提炼/蒸馏/封装可复用控件”、“为 Stable 工程做最小范围迭代”时使用。

## 强制读取顺序

1. 总入口 `AGENTS.md`：识别目标平台、已锁定的业务链、Stable/Beta、原始基线。
2. 索引 `catalog/components.json`：搜索关键词，确认 `level`。**只有 extracted-beta 项有真实独立源码，documented 项只有模式文档，candidate 尚不可直接使用**。
3. 读对应 `skills/fluid-motion-vault/references/...`：Motion DNA、原版时长和触发；同时按情况使用 Apple Fluid 的布局与质感规范。
4. 读 `code[]` 对应源码及 README（不是复制用户生产项目整个目录）。
5. 做目标平台差异审计、最小改动、单测、真机或浏览器验证；未验证不得写“1:1 完全复刻”或“生产可用”。

## 三个已提炼模块

- `FMV-DRAG-REORDER-001`：长按悬浮拖拽排序。Android `LongPressReorderController.java` 是 ListView 适配器，不是 RecyclerView/Compose。
- `FMV-DRAG-YIELD-001`：连续弹性让位。共享纯几何规则 `packages/core/yield.mjs`；Android `NeighborYield.java`。
- `FMV-CARD-FLIP-001`：双面卡片翻转。Android `DualFaceCardView.java`，Web `flip-card.mjs/css`。

以上均为从 V133 提取/改编的 **extracted-beta**，并非用户现有 Lunaxy 原代码替换件。运行演示 `docs/index.html`，测试 `node --test tests/*.test.mjs`。

## 功能图标门禁（P0）

所有从 FMV 移植的按钮、导航、展开箭头都禁止 Unicode/Emoji/HTML 实体/文字符号作为图标；必须真实绘制路径或使用几何一致的矢量资源。Nexa Todo 的 Chevron 唯一默认规范见 [`FMV-DISCLOSURE-TODO-001`](../fluid-motion-vault/references/motion/todo-disclosure-chevron.md) 和 [Icon Policy](../fluid-motion-vault/references/icon-policy.md)。任何从旧示例拷来的字符箭头必须在集成前纠正。

## 源码隔离规则（必须遵守）

- **源项目永远只读**：不要修改 `LunaxyMusic-V133-Stable-Source.zip`、`Nexa-V1.0.25-Stable.zip`、`LumiFloat-V0.5.7-Stable-Source.zip` 或生产 GitHub 的 main/stable。
- `Stable` 的数据层、付费后记账链、播放器逻辑、无障碍、全局 Banner 等锁定链路不可为了一个表面动效而重构。
- 引入新组件前必须列依赖、耦合点、线程/权限、行为回滚方式；写单测，再有界集成；比对 UI、手势冲突、屏幕阅读器。
- 每个模块有独立源文件、可运行 Demo、测试、版本号、来源 SHA/路径与至少一个降级方案。
- 用户要求“保护与隔离”时，首选插件式或独立包接入，不动业务数据库/事件入口。
- `FMV` 存规则和精确参数；`App Forge` 存实际代码；`Apple Fluid` 存设计原则。三者同名资产通过 `id` 连接，禁止复制多套分叉实现而不登记。

## 增量更新工作流

见 `references/release-protocol.md`。新组件先进入 `candidate`，完成可移植源码 → `extracted-beta`，浏览器/Android 自动化 + 设备验证 → `verified`。后续更新通过新分支/PR，单组件版本号以及兼容说明，不静默覆盖旧版本。


## FMV Pro Agent 工作台（extracted-beta）
[FMV-AGENT-WORKSPACE-001](../fluid-motion-vault/references/layout/agent-workspace.md) 是完整 Agent 接入入口。Core + Web reference + Android 双指识别器，组合原有结构化输出及文件模块；先定义 host registry / provider / artifact / history / theme / gestures，再接入。未做完整原生 UI 或真机验收，不直接复制生产 Activity。测试 tests/agent-workspace.test.mjs。
