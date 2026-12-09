# FMV-AGENT-BREATH-001 · AI Agent 呼吸球

来源：[Nexa Stable 65 原版 CSS](https://github.com/C666249/Nexa/blob/2c0c7300c96165eccfdbbd2d962522d3a96a7bda/ui/nexa.css)；原始 `.nexa-agent-status:before` 调用 `todo.html` 的 `dotBounce`。用户确认喜欢该等待反馈。原版 7×7px 圆、#9b87af、1.2s 周期；0/80/100% scale .6 opacity .4，40% scale 1 opacity 1。保留原始节奏，不改成三点加载、进度条或大光晕。

## 直接复用
引入 `packages/web/agent-breath.css`，给真实等待状态的 DOM 加 `fmv-agent-breath`，文字使用 `role=status`。只有请求或真实工具执行中挂载；完成、失败、取消时移除，等待确认使用明确文案，不伪造执行。颜色用 CSS 变量 `--fmv-agent-breath-color`。Reduced Motion 为静止圆。运行时状态仍归宿主。

## 可迁移技术
单元素局部 transform/opacity 周期，固定布局尺寸，不逐帧重排；Android Native 用同样 keyframe 比例及 ValueAnimator，暂停/销毁时停止，实际设备验收后再标注 Native 已验证。可用于 Agent 思考、检索、执行、模型连接；不表示具体进度，不替代错误/成功状态。

## 复用组合
Agent 输入框采用 FMV-DEFAULT-UI-001，消息/工具展开用 FMV-DISCLOSURE-CASCADE-001，成功反馈可按 FMV-STATUS-001 做局部状态切换但不要强加大面积动画。键盘联动采用真实 viewport/insets，保持同一锚点及连续底边。源码与最小可运行示例已入库，Native 移植未验收。


## 九宫格外围运行反馈（Stable 71，独立变体）
用户在 Nexa Agent 中指定用小九宫格最外圈八格轮流亮起，而非整块旋转或大卡片。15px 固定布局、八格时钟、中心静止，1.12s 周期，单格相位间隔 140ms。源码 `packages/web/agent-grid-status.css`，宿主生成 9 个 i 元素，按外圈索引 [0,1,2,5,8,7,6,3] 设置 --step，中心 class=center。等待用户确认时暂停，不表示真实百分比。呼吸球原资产保留，按业务和阅读场景二选一。

来源：[Nexa Stable 71](https://github.com/C666249/Nexa/tree/cf7a6cd1b01dc25b4949c0890aae872f37f9d73e)。源码提取，设备帧率未验收。
