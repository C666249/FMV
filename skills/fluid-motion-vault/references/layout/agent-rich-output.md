# FMV-AGENT-OUTPUT-001 · Agent 多块结构化输出

固定来源：[Nexa Stable 69](https://github.com/C666249/Nexa/tree/7b2dd55cd5c9cdf55c01d92b333933ecb40fe724)。与 FMV-RICHTEXT-COMPOSE-001（原生 Markdown）、FMV-AGENT-CLARIFY-001（结构化选择）、FMV-AGENT-BREATH-001（真实等待）、FMV-AGENT-ARTIFACT-001（文件生成）、FMV-AGENT-ACTIVITY-001（真实数据聚合）组合成 Agent Output System。保留已有组件入口。音频/视频和任意代码沙箱不在本版范围。

## A 直接复用
`packages/web/agent-output.mjs` 为原 Nexa UMD 转 ESM 的零依赖模块，`packages/web/agent-output.css` 为原样式。HTTP 静态服务器上引入 renderVisual(block, {onImage,onTable})，返回一个 DOM section；validateBlock/validateOutput 先校验；svgPng(svg) 将宿主绘制的 SVG 转成 PNG base64；csvFor(block) 产生 CSV 文本并防御公式注入。纯模型数据不能直接注入 HTML/SVG/JS。1–6 块；图表 1–30 项，有限数字；表格 1–8 列、0–50 行；导图最多 48 节点、5 层深度；文件正文至多 18000 字符。模型输出对象 `{output:[...]}` 与旧 reply/tool/clarify 兼容。原生 Compose 回复仍用独立模块，不把 HTML 渲染称作原生。示例 `examples/agent-output-v1/index.html` 使用明确的演示数据；PNG 下载由浏览器完成，Nexa 的原生宿主处理真实文件。

## B 原理迁移
对象：每个输出块拥有单一数据和渲染器，业务真实记录、统计数值、模型归纳、文件 UUID 分开；接收时校验，随后宿主绘制。布局为受限视口中的 SVG / HTML 表格；导图树形布局、展开收起由稳定路径状态控制；长标签可截短，完整文字仍在数据表或节点 title。卡片 320ms 裁剪生长 + 渐显，减少运动时直接终态；图表/节点切换当前是局部重绘，不冒充知图完整笔画生长。迁移到 Compose 时独立使用 Canvas / LazyColumn，保留数据协议与交互语义。需要高阶动效时组合 FMV-INK-GROWTH-001、FMV-NUM-COUNTER-001、FMV-DISCLOSURE-CASCADE-001，必须根据真实几何和状态做独立适配，不能无条件套原效果。

应用例：Nexa 使用本地访问计数绘制排名/趋势，选周期重新聚合，不能让模型编数字；FlowLedger 以真实账单数据绘制分类占比、预算变化，金额由本地聚合；Study Hub 把模型整理的章节节点映射为导图，点击实际题目链接需要宿主 ID 校验。模型编排图表和节点，但宿主只运行已注册程序。

## 验收
检查未知字段/超限/非有限值、空统计、负数饼图、表格列对齐、展开后布局可读、导出按钮实际回调、窄屏横向滚动、快速切换不影响聊天、减少运动终态。当前为源码提取与数值/协议单测；Android 视觉、PNG/文件打开及真机帧率待验收。未迁移完整知图运行时。


## Stable 70 应用复盘：按信息职责设计，而非复制原界面
来源：[Nexa Stable 70 源码](https://github.com/C666249/Nexa/tree/5b541c0068957bceeda4f7ce6560e82cebee7ca8)。本次为生产应用适配记录，原始可复用模块及演示仍保留 69 版基线，不宣称已完成新模块的跨平台验收。

- **过程与产物分离**：过程只呈现真实可观察的工具阶段、查询、执行和格式修复，灰色单行折叠轨迹；不是伪造模型内部思考。普通正文用原生富文本，不套用过程卡。用户决策仍采用明确选项和确认卡，文件则按真实生成状态显示独立文件材质、类型、体积与打开/保存/分享。
- **单一结果所有权**：本地统计以真实查询和一个视图为准，同一轮重复只读调用复用当轮数据，重复的模型图表按数据签名去重；跨轮重新读本地最新数据，周期/排行/趋势是同一结果的状态切换。未记录的日期不应画成已记录的零；实际次数直接显示，不让模型猜。简单明确的本地统计可直接进入受控工具，复杂分析仍由模型编排。
- **失败分层**：工具成功与后续生成失败不是同一状态。格式修复至多一次，保留已成功结果，不自动重放写操作；仍失败显示真实未完成阶段。保留原有写确认与严格 schema。
- **导图语义与运动**：根、主分支、子节点区分视觉层次；同一分支颜色延续，长标签换行；节点使用稳定路径身份，运动时从当前几何采样，连线依赖真实端点并沿路径生长，PNG 从静态最终几何导出。模型偶尔输出完整 Unicode 树时仅解析受限树结构，绝不执行任意代码。收起节点的逆序回收、真机滚动与帧率仍需要后续验证。

迁移到音乐 Agent 时可以用同一原则而不是复制 Nexa 卡片：过程为小字状态，歌曲/播放列表才使用媒体卡；学习 Agent 以知识节点与来源为中心；统计 Agent 以真实数据为中心。参见 Nexa `ui/nexa-agent.js`、`ui/nexa-agent-output.js`、`ui/nexa-agent-output.css` 与 `dev-logs/nexa-stable70.md`。


## Stable 71：真实流式解码、局部生长、键盘同层运动
来源：[Nexa Stable 71](https://github.com/C666249/Nexa/tree/cf7a6cd1b01dc25b4949c0890aae872f37f9d73e)。对照 LunaxyMusic stable 的 `ui/AgentAnswerReveal.java`（已解析文本的 UI 揭示、安全 UTF-16 边界、620–3800ms）、`ui/AgentToolTimelineRow.java`（真实调用、紧凑折叠状态）与 FMV 运动契约。Nexa 增加真正 SSE/UTF-8 增量读取：仅普通 reply 字段可预览，工具与交互/图表/文件须完整解析校验才执行或绘制；不展示 reasoning_content，不伪造流式 API 支持，兼容非流式返回。新结果以真实高度从上边缘生长，保留已有聊天稳定；等待使用九宫格外围反馈（见 agent-breath.md），确认时停止。IME 期间暂停独立 Compose overlay，使用等高安全 Web 富文本随面板移动，停稳后交还 Compose，避免双坐标所有者；此为混合架构适配，并非全程原生渲染。模型只给等待承诺但未执行时触发有限重试，明确统计快捷入口直接本地执行。实际服务商流式支持、过渡字体差异和真机验收仍待验证。
