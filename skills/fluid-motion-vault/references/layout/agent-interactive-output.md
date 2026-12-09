# FMV-AGENT-CLARIFY-001 · Agent 结构化交互输出

来源：[Nexa Stable 67](https://github.com/C666249/Nexa/tree/1b5525581da6e58779185d563845ae035d729632)。与呼吸球、Compose Markdown 组成 Agent 基础输出组件。术语：Structured clarification / Human-in-the-loop input / Interactive form / Generative UI。不是让模型任意生成可执行 HTML 或 JavaScript。

## 协议与状态
模型输出三类互斥对象：`reply`（Markdown 文本）、`tool/args`（注册工具）、`clarify`（表单）。表单为 title + questions；每题 id、label、multiple、options，选项 id、label、可选 detail。1–4 题，每题 2–12 个选项，拒绝重复标识、未声明字段。单选/多选、明确确认、取消、完成后锁定，提交结构化 answers 给宿主；不直接执行写操作。真实候选记录必须由本地工具提供，不能信任模型编造 ID；确认时重新校验。清晰唯一的打开目标不弹框；模糊匹配展示选择。敏感写操作保持独立确认。

## 复用
[Web 模块](../../../../packages/web/agent-choice.mjs) 与 [CSS](../../../../packages/web/agent-choice.css)，输入经 validateClarify 后 createChoiceForm，onConfirm/onCancel 由宿主提供。原生可用 Compose Column/Row/RadioButton/Checkbox 实现同一协议，禁止直接复用 Web DOM；Native 表单尚未实现。进场 320ms 生长；勾选 SVG 笔画 220ms，反向取消恢复，减少运动时取消动画。选项及模型文字必须用文本节点。示例为纯本地交互；无网络、无模型、无业务写入。

## 与富文本协同
默认 Android 回复用 FMV-RICHTEXT-COMPOSE-001 的 CommonMark AST + Compose 原生文本；Web 适配使用受限 Markdown 渲染，不能冒充 Compose。保持源 Markdown 用于复制。工具确认、执行回执、记录跳转、澄清表单为独立类型，不塞入 Markdown 字符串。Native Compose 与 WebView 混合承载时测量实际高度，保持可见区裁剪、滚动、IME 与遮罩边界，真实设备验证后再标为稳定。

## 69 版多块输出扩展
新增第四个互斥响应类型 `{output:[...]}`；保留 reply / tool / clarify。统一协议读取 `agent-rich-output.md`，实际文件 `agent-artifact-output.md`，真实本地统计 `agent-activity-analytics.md`。结构化 UI 与原生 Markdown 可在同一消息中组合。
