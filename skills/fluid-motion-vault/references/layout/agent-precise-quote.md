# Study Hub · 精准选区、引用胶囊与输入框共享元素（来源案例）
2026-12-28。用户要求以后 Agent 通用引用样式、UI 与动效统一，实际平台各自适配。此文不新建重复的基础动效编号，作为 [FMV-AGENT-WORKSPACE-001](agent-workspace.md) 的可选组合；[PAH 0.4 协议](https://github.com/C666249/Personal-Agent-Harness/blob/d1a90d1a4888b428aacbdee4758d5655b3376b95/docs/session-quote.md) 管任务归属、引文溯源和发送校验，不负责 UI。

## Exact：真实参考与边界
固定 Study Hub master [ab0c8319](https://github.com/C666249/study-hub/tree/ab0c8319dd32d933fb5ed8e7fc8c8d7c225c41f3)：
- [消息动作与自定义选区](https://github.com/C666249/study-hub/blob/ab0c8319dd32d933fb5ed8e7fc8c8d7c225c41f3/src/chat-message-actions.js)，Pointer Events、DOM Range 仅用于记号及文字几何，Intl.Segmenter 避免截断 grapheme，拖曳两端、跨行与边缘自动滚动。
- [图标、选区和工具胶囊样式](https://github.com/C666249/study-hub/blob/ab0c8319dd32d933fb5ed8e7fc8c8d7c225c41f3/src/chat-message-actions.css)；[引用、发送与跨页恢复](https://github.com/C666249/study-hub/blob/ab0c8319dd32d933fb5ed8e7fc8c8d7c225c41f3/mindmap/engine/agent-ui.js)；[工作区样式](https://github.com/C666249/study-hub/blob/ab0c8319dd32d933fb5ed8e7fc8c8d7c225c41f3/mindmap/engine/agent.css)。
- [Chrome 触屏选区和引用验收](https://github.com/C666249/study-hub/actions/runs/52277631349)；[布局样式补强](https://github.com/C666249/study-hub/actions/runs/52280698308)。生产为 Web；原生 Android/Flutter/Windows 引文交互适配和真实 IME 需独立验收。不得将业务笔记和题目逻辑直接复制到其他宿主。

## Transfer：一与反
- **选择域（不是动画）**：长按单条已完成的可选回答文字，依据真实换行与文本布局计算范围；以显示层坐标映射至规范化原文 UTF-16 范围并按 grapheme 对齐；禁止选中整个聊天、抢走原始滚动/输入/复制焦点。侧栏滑动、垂直滚动和双指手势先分配清晰所有权；保留键盘及无障碍的等效入口。
- **选区视觉**：连续高亮几何覆盖每行所选范围，而非为每字画矩形；左右端点精美、圆润下垂的对称滴形手柄，可在安全区翻转；不要出现系统选取菜单与自定义胶囊同时叠加。工具胶囊只显示「复制 / 引用」，跟随真实选区、避开键盘/输入区及屏幕边缘，UI 可按宿主材质及颜色主题调整。
- **引用胶囊**：附着输入框上方的窄栏，引用内容可精简显示而完整证据仍持有；最右侧仅矢量编辑与关闭图标，无额外文字。关闭仅取消待发送引用，不删除来源。多行输入占满一行，工具图标独立下排，真实输入容器按内容自然生长，至五行后内部滚动；键盘出现不能双重上移。
- **编辑交接**：组合 MECH-IDENTITY-FLIGHT（同一引文文字、真实起终点/多行文本布局、唯一视觉 owner）与 MECH-MEASURED-EXTENT（输入真实高度）；文字从窄栏移动到输入框，保留引号和原始证据身份，光标置于引号后；动画失败/减少动态效果直接完整交接。多行文本应有文字专用真实 renderer，不把整块卡片简单缩放。
- **发送协议**：宿主按 PAH 0.4 在真实发送前验证 actor/session/message/revision/offset，区分原文、编辑版和新提示词；选择错误或原始来源失效不得猜测业务目标。不把引用本身当作写入授权；正在运行的任务仍用自己的固定 owner，不能因为点击引用或浏览另一会话改变原轮。
- **各端适配**：Web 与 Android WebView 可复用 DOM 布局与 Pointer Events，但分别验证 visualViewport/IME、系统 ActionMode 和触屏；Compose/View 以真实 TextLayoutResult/Layout/字符边界与手势计算，Windows 原生按实际 text layout 与 DPI 实现。行为语义与验收共用，CSS/DOM 不是 Native API。

## 新场景与反例
Study Hub：选中三种案件/某段判例→整理知识点，原题来源另存。Nexa：选中几句回复→整理 Note 或询问，仍由既有确认与撤销负责真实写入。Lunaxy：选中推荐列表的一段→基于可核验 song IDs 提案，不能从文本猜歌单或绕开选择授权。以上后二者为适配推导，直到实际宿主验收才标具体证据。

最低验收：多行中英文/Emoji、正反向手柄、滚动边缘、侧栏与键盘手势、多个会话同字不同来源、关闭/编辑/返回、发送的原文与新提示词分别正确、不泄漏无关历史、任务在其他会话继续但不串写、减少动态效果；原生 UI 真实测试与合成模型验证分开。
