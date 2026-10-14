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
