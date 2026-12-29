# AI / Agent 助手组件 · FMV-AGENT-UI-001

完整助手前端设计体系，不是单独聊天消息菜单。复用成熟的UI、动画和状态表达，把新项目精力留给真实Agent架构、模型适配与工具实现。

先读[演进与迁移分析](ANALYSIS.md)，按实际任务选模块；普通问答不强制工具轨迹。原件[Stable143](references/lunaxy-stable143/)、[历史说明](references/history/)、[跨端表现核心](core/presentation.mjs)、[Web消息操作](web/MESSAGE-ACTIONS.md)。执行 `node pro/components/ai-agent-assistant/core/presentation.test.mjs`，并进行实际渲染和设备测试。

| ID | 能力 | 原件与复用路径 |
|---|---|---|
| A01 | 助手入口、浮层、返回层级 | AgentPanel + R8说明 |
| A02 | 对话正文、富文本、渐显 | AgentPanel / AgentAnswerReveal |
| A03 | 真实执行过程、工具时间线 | AgentTraceCard / AgentToolTimelineRow / core事件reducer |
| A04 | 3×3 Lattice、真实耗时、完成/失败 | LatticeLoaderView / core latticeFrame |
| A05 | 工具抽屉逐联、逆序、弹性Chevron | AgentTraceCard / core disclosurePlan |
| A06 | 工具状态环→笔画勾叉、最新消息轨道→箭头 | AgentStatusMorphView / AgentLatestJumpView |
| A07 | 历史会话抽屉和自定义菜单 | AgentSessionDrawer |
| A08 | 消息长按复制/编辑回填 | Web JS/CSS + Lunaxy原件 |
| A09 | 输入区、键盘、建议收纳、阅读位置 | AgentPanel |
| A10 | 业务引用直达、继续执行/授权提示 | AgentPanel；宿主提供真实ID和确认 |
| A11 | 顶底渐隐、材质、语音状态 | AgentHeaderFog / EdgeGlassProfile / DockScrim / Orb |

## 统一事件合同（初版）
createTurn(id)，applyEvent(turn,{turnId,type,at,...})。宿主提供单调时间戳和脱敏预览。start/status(summary)/tool.start(callId,name,label,argsPreview)/tool.finish(callId,ok,resultPreview)/answer.delta(text)/finish(answer)/error(message)/cancel。独立callId区分同名并行工具；忽略旧轮或终态后事件，未完成行标interrupted，不伪造成功。模型输出和工具事件分开，真实耗时来自宿主。前端不发送模型请求、不决定工具、不修改业务状态。
思考展示仅限真实执行摘要、公开的解释摘要，不显示或模拟私有逐token思维链。UI不为了动画额外请求模型，不人为延迟业务，不隐藏失败。宿主负责网络、权限、持久化、导航、工具注册和参数验证。

## 复用与验证边界
12个Java原件固定快照保留package，依赖Android SDK、Ui、SpringMotion、Markdown、星空、对话存储、Song等宿主类，不是独立编译库。依赖按真实import和类引用补齐，许可证沿原仓库/第三方来源，未额外声明授权。不复制业务执行器。core纯JS数值及事件测试已在JS isolate执行，38项断言通过；Node测试文件已提供但本轮未实际运行Node。Web消息源码继承Study Hub固定提交1734214e8977a4d286e6e76a8948683be15c0824；完整跨端助手renderer、Android编译与真机验收未完成。按实际证据区分源码复核/数值验证/真实渲染。今后新项目默认先查此目录，原件与迁移实现分别版本化。不得自动修改既有App或FMV main。


## FMV-AGENT-STARFLOW-001 · 高档纯星流

[动效规范](../../../skills/fluid-motion-vault/references/motion/agent-starflow.md) · [Web 源码](../../../packages/web/agent-starflow.mjs) · [CSS](../../../packages/web/agent-starflow.css) · [可交互示例](../../../examples/agent-starflow/index.html)。仅满档六颗白色星点向右流动，无长条光晕与拖尾；宿主控制真实状态，抽离组件未独立真机验收。


- v1.1 用户确认默认：深蓝紫清晰星流、无外光晕；新增 bindEffortFocus 输入焦点保护与 [历史方向锁](../../../packages/web/agent-history-swipe.mjs)，全阅读面右滑/侧栏左滑，垂直优先。详见同一 STARFLOW-001 规范；不另建重复动效编号。

## A02 / A07 共用机制
富文本优先 [FMV-RICHTEXT-MARKDOWN-001](../markdown-renderer/README.md)，历史手势优先 [FMV-INTERACTIVE-TRANSITION-001](../../../design/shared/interactive-transition-contract.md)。保留宿主业务与原版参数，按需迁移。
