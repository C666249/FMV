# FMV Pro 设计总纲（增量索引，不替代原规范）

## 权威与适用
平台安全、无障碍、真实业务与锁定数据优先；用户对当次项目的明确要求优先于可变默认值；已确认的原版特定参数优先于通用初值；其余按下列索引和原文执行。遇到矛盾说明影响，不默默弱化原规范。P0/P1/P2 是规则性质而非删除旧 P0：原文件明确的强制要求仍有效，P1 是用户未另行指定时必须采用的默认语言；P2 不是任意改掉确认参数的许可。

| ID | 层级 | 规则 | 原始权威 |
|---|---|---|---|
| P0-01 | P0 | 业务状态真实即时、稳定身份、最小动效作用域；不闪、不阻塞；操作可中断、减少动态效果 | [连续动效](../../design/shared/continuous-motion-contract.md) |
| P0-02 | P0 | 功能图标真实矢量，禁止字符冒充；保留键盘/读屏焦点，触控不得残留矩形框影 | [图标](../../skills/fluid-motion-vault/references/icon-policy.md)、[反馈](../../design/shared/interaction-feedback.md) |
| P0-03 | P0 | 禁止可控业务默认系统弹框，采用项目自定义样式；系统强制权限、安装、UAC、安全确认保留 | [默认控件](../../design/shared/default-ui-contract.md) |
| P0-04 | P0 | Stable、签名、渠道、数据、权限、历史 URL 保护，发布与验证分离 | [App](../../design/app/release-and-preview-contract.md)、[Web](../../design/web/release-version-contract.md) |
| P0-05 | P0 | 双端真实布局、逐级返回、输入/键盘/系统安全区与触控区可达；不遮挡摄像头或重要功能 | [Web 交互](../../design/web/navigation-viewport-contract.md)、[验收](../../design/quality-gates.md) |
| P0-06 | P0 | 真实证据、来源、许可证、直接复用与原理迁移，绝不虚标 verified | [双模式](../../design/shared/dual-use-contract.md)、[迁移](../../design/shared/transfer-workflow.md) |
| P1-01 | P1 | 勾号新出现沿真实路径绘制，只动笔画；已有终态不重播 | [默认控件](../../design/shared/default-ui-contract.md) |
| P1-02 | P1 | 输入框默认 Study Hub 柔和渐变、圆角、无硬边、双层柔影的轻立体质感 | 同上 |
| P1-03 | P1 | 展开/收纳按真实几何、级项逐联与逆序；适用时选择物理反馈而非瞬发；全屏水波限主题等适用模式 | [连续动效](../../design/shared/continuous-motion-contract.md)、[级联](../../skills/fluid-motion-vault/references/motion/disclosure-cascade.md) |
| P1-04 | P1 | 内容优先；多主题同步所有语义颜色；原生与 Web 背景连续，背景可延伸但控件避开安全区；材质有层次但不争夺正文 | [Web](../../design/web/README.md)、[质量](../../design/quality-gates.md) |
| P1-05 | P1 | 普通业务弹窗优先轻雾玻璃或符合项目材质的自定义层；液态玻璃必须真实光学取样，不伪称 | [默认控件](../../design/shared/default-ui-contract.md)、[玻璃三端](../../design/shared/lume-glass-platform-contract.md) |
| P1-06 | P1 | AI/Agent 已发送消息长按复制、编辑回填，完成的助手回答可复制；自定义生长菜单与逆序回收 | [AI / Agent 助手组件 A08](../components/ai-agent-assistant/README.md) |
| P1-07 | P1 | 新 AI/Agent 优先复用助手组件：真实事件驱动过程、局部加载、逐联展开、引用直达、阅读与输入控制；按需选择，不伪造思考或工具结果 | [FMV-AGENT-UI-001](../components/ai-agent-assistant/README.md) |
| P2-01 | P2 | 圆角、时长、阻尼、厚度、折射、渐变、布局密度按目标适配；原版复刻保留确认值 | [参数](../materials/tokens.json)、[原 tokens](../../design/tokens.json) |
| P2-02 | P2 | 根据对象和真实任务选择 Ink/Growth/Continuity/Physics/Propagation/Material，非必需动效不添加 | [连续动效](../../design/shared/continuous-motion-contract.md) |

## 新 AI 工作顺序（无需旧聊天）
1. 判断平台、页面任务、用户明确限制、Stable/Lab 与 Version/Content/Live。独立静态网页默认 C666249/pages；Study Hub 与知图继续 C666249/study-hub。已有独立项目原仓库。
2. 先锁定业务状态、页面层级、可视对象与真实几何；检索原版 catalog、transfer-recipes 与源码，分清原版、迁移和实验。
3. 建立最小设计方案：主题语义 token、材质、状态、运动机制、每属性唯一所有者、时序依赖、反向与失败降级。
4. 仅在适用场景采用增强参数；不因 FMV 的存在强制动效或玻璃。不强行同一种风格。
5. 验证实际操作、源文件、单测、浏览器/设备证据和发布结果。复核 Pro 与 Stable 同条件效果，记录未测。不得自动推广到 Stable。

## 新增研究方向（非既成能力）
手势仲裁、系统安全区、材质系统、跨层视觉连续、统一错误/离线/重试状态、动效编排；先在实际目标项目验证再扩大默认规则，保留反例。

## P0-07 跟手、可逆、可中断
[FMV-INTERACTIVE-TRANSITION-001](../../design/shared/interactive-transition-contract.md) 为适用手势场景的通用规则（Direct Manipulation）。

## P0-08 Agent 富文本
[FMV-RICHTEXT-MARKDOWN-001](../components/markdown-renderer/README.md)：成熟解析器、安全数学/换行、原文与显示分离、流式块稳定、跨平台适配，逐项验证。
