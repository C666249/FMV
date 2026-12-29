# FMV Pro · 0.1 实验基线

- Stable: main；Pro: pro；继承提交 6def2ffa29a4e27a754beac03588f9cfcabf93cb；保护标签 fmv-pre-pro-baseline（首次 Pro CI 创建，不强推）。
- 完整继承原始源码、目录、Git 历史、案例及测试。原有 65 项核心目录和 57 项待源码复核的记录仍有效，不能把 Pro 的新总纲当作资产已验收。
- 使用顺序：设计总纲 → 与任务相关的旧规范 → 原理/组件检索 → 参数和时序适配 → 验收 → 记录实际效果。默认原理迁移，用户明确要求复刻则使用固定原件。
- 对目标项目仅做请求范围内变更；不能顺手改签名、数据库、学习记录、URL、锁定稳定实现。Pro 的试用不是自动迁移所有旧项目。
- [总纲](constitution/README.md) · [材料注册表](materials/registry.json) · [参数](materials/tokens.json) · [时序编排](orchestration/README.md) · [反例](anti-patterns/README.md) · [验收](verification/README.md) · [实验记录](TRIALS.md)。
- Pro 先独立测试，不自动覆盖 main 的展厅或公开镜像；没有用户确认不合并 Stable。回退只需在下一任务选择 Stable main 或固定提交，不需要重写 Git 历史。
- 0.1 范围：总纲路由、参数注册、可执行时序计划与数值测试、反例及隔离检查。尚非完整新渲染器、不是 57 项资产已复核，也不是原生真机通过。

## AI / Agent 助手组件
[FMV-AGENT-UI-001](components/ai-agent-assistant/README.md)：新建或升级助手前端先查此模块库，按需复用原件及通用表现核心，不复制业务执行器。

## 交互式转场与富文本
[跟手核心与全局契约](../design/shared/interactive-transition-contract.md) · [可运行 Markdown 组件与能力清单](components/markdown-renderer/README.md)。
