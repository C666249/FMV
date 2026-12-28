# FMV-AGENT-WORKSPACE-001 · FMV Pro Agent 全栈工作台

1.1.0 · 2026-12-09 · extracted-beta（核心及 Web 参考适配）；不是独立生产 SDK。既有输出、澄清、统计、文件、呼吸资产保留，PAGE-AGENT-001 为旧样板。

## 固定源码研究

- [Nexa Stable 1.0.72](https://github.com/C666249/Nexa/tree/5e3dfe213abe0bc8734eb3d0d7096f51bc76d8a2)，成功构建 48285966810。审计 ui/nexa-agent.js（579行）、nexa-agent-core.js（114）、nexa-agent-client.js（64）、nexa-agent-host.js（106）、nexa-agent-output.js（135）、nexa-agent-rich.js（53）、nexa.css、nexa-shell.js，Android AgentTwoFingerWake.kt、MainActivity.kt、AgentArtifactStore.kt。
- [LunaxyMusic Stable 143](https://github.com/C666249/LunaxyMusic/tree/0a443721a38c2622b8158e78657b2421df1c96f0)，app/src/main/java/com/xingyu/music/ui/AgentToolTimelineRow.java、AgentStatusMorphView.java、AgentAnswerReveal.java。真实 onToolStart / finish 独立 ID、elapsedRealtime、可展开参数/结果预览、耗时。实测高度展开340ms/收245ms、子项正逆序36ms、240/150ms；环1050ms、完成510ms环消退到真实路径勾叉；已解析文字揭示620–3800ms，保护代理对和组合字符，绝非网络 SSE。两源项目只读。

## A 直接复用与依赖

Core packages/core/agent-workspace.mjs（协议、运行循环、事件、历史、分页、方向锁、几何）；Web packages/web/agent-workspace.mjs/css；既有 agent-output.mjs/css、agent-choice.mjs/css、agent-breath.css、Android AgentArtifactStore.kt；Android AgentTwoFingerWake.kt 从固定 Nexa 原生源码提取并改包。示例 examples/agent-workspace-v1/index.html 明确使用本地 fixture transport，不是线上模型。原版完整页面复刻按上述 commit 读取文件与依赖，不能直接复制整个 Activity/Todo/Note/Agnes 配置。原生宿主需适配 MotionEvent/WindowInsets/FileProvider/SAF/CommonMark。原代码依赖自己的宿主，未做跨端真机验证。

API createAgent({transport,tools,validateOutput,validateClarify,confirm,clarify,systemPrompt,onEvent})。transport 接收 messages/signal/onDelta/onPhase、返回完整 JSON；只输出已确认安全的 reply 前缀，不显示推理或工具参数。tools 注册 kind/read|write、validate、references、prepare(guard,summary,rows)、execute、resultReferences、modelResult、uiResult、previewArgs/previewResult；默认不发原始宿主数据。写前用户确认、guard 重检、同轮尝试去重、失败未知时停机；生产事务必须原子验证版本/权限/幂等键，core guard 不是数据库锁。10步上限、1次格式修复、32条上下文、轮内读取缓存写后清除；已完成工具与后续回复失败分开。AbortSignal 不保证 native 已提交写可撤销。Trace 数据由宿主明确投影，正则脱敏仅纵深防御。历史只存展示语义，不存密钥/执行计划；生产宿主负责字段白名单与清除、加密、容量政策。

## B 原理迁移：完整能力图谱

| 模块 | 固定语义和来源 | 可适配变量 |
|---|---|---|
| 入口 | 同一持久 Agent、关闭不重建原页；Nexa 裸菱形渐变、44px触控、25px SVG | 图标、位置、快捷键 |
| 唤醒 | 1.0.72 Android Activity 在 WebView 前观察 raw MotionEvent；双指同向52dp、比1.25、间距24、350ms；确认后取消原流一次、末指释放才提交；IME/选区/模态时禁用 | 触屏/桌面、阈值、替代入口；不抢地图/图片捏合 |
| 面板 | 单一容器，78%默认，双击抓条全屏/回原高、连续高度、松手限32px惯性，260ms；不清空消息 | 底部 sheet、桌面 dock、独立全屏；真实安全区/IME |
| 侧栏 | 右滑方向锁1.35、排除横向分页与选字；82%宽上限340，340ms，单一 translate owner，外壳唯一裁剪，遮罩同拍；非焦点 div 避免白边；内容延后退休 | 侧栏方向、宽度、材质、桌面常驻 |
| 历史 | 20会话/100行/1.8M字符；稳定 ID、语义恢复、不回放写入；显式删除 | 本地存储/数据库、保留策略 |
| 聊天与IME | 发送不抢焦点；贴底才自动跟随；手动滚动不追尾；AI 原生选字；用户复制、编辑重发不改旧消息；两胶囊260ms/70ms | 字体、气泡、密度、可视 viewport、键盘同步 |
| 过程 | Nexa 九宫格/折叠工具轨迹；Lunaxy 每真实工具独立一行、耗时、运行/成功/失败/取消/未知；真实路径绘制勾叉，不显示内部推理 | 紧凑列表/展开轨迹、状态图标和材料 |
| 输出 | 复用 FMV-AGENT-OUTPUT/CLARIFY/ACTIVITY/ARTIFACT/BREATH，宿主注册 schema；真实业务卡片、图表、导图、表格、文件、确认选择 | 新领域记录和媒体卡，自定义渲染器 |
| 搜索 | 每页5项、容器内水平翻页、纵向照常；点卡用真实 ID；UI 分页与模型检索量分离 | snapshot/cursor revision、分页数、桌面网格 |
| 文档阅读 | 文件真实生成 ID/类型/体积；先内部预览，再显式保存/分享；MD、TXT、JSON、CSV、PNG；PDF/DOCX/HTML 源正文非精确版式 | 宿主原生阅读器、平台文件服务 |
| 安全和生命周期 | reader > history > menu > settings > sheet 层级返回；取消、过期回调、失败、断网、权限均真实反馈 | 运行后台策略、平台路由、数据源 |

### Motion DNA
稳定对象身份 → 实测几何 → 唯一运动 owner → 因果同步 → 当前 presentation state 重定向 → 稳定终态。仅新输出生长，旧消息不重播。遮罩禁矩形按压反馈，真实控件键盘焦点保留。系统手柄与工具栏实际顶边交集决定可视区；Nexa Note 的44 CSS px手柄余量、一次性补偿经验不应被聊天重构破坏。Reduced Motion、触摸/键盘无障碍与真实原生验收分开。功能图标真实 SVG/Canvas，非字符。

### 举一反三
FlowLedger 使用账单查询/预算和分类工具、真实金额图表；不接管支付监听。Lunaxy 接歌曲/歌单/播放控制、媒体结果与真工具耗时；播放器保持原样。Study Hub 接词汇、题目、语法、知识节点；桌面侧栏/并排文档，移动底部面板；不能自动上传私人学习数据。颜色/形状/排版通过 --aw-* token、入口/header/composer/messages/history/reader/trace/output slot 与宿主主题适配，不强制 Nexa 紫色。反例：把双指手势覆盖地图缩放，伪造工具进度，把模拟数据当真实业务。

## 已知缺口与验收
原版历史恢复部分交互降为文字、文件可能过期、模型上下文有限；分页实时数据可能变化；Compose 覆盖异步坐标曾导致重叠，默认安全 WebView 文本单一所有者。新适配应补 snapshot、可见 ID 锚点、过期提示；不能把历史当可执行命令。核心测试 tests/agent-workspace.test.mjs。实际 provider/导出需注入，源正文预览非精确 PDF 排版。Web shell 参考实现不等于完整 Nexa 高阶功能全部可即插即用，Android/Compose/iOS/Flutter 原生完整 UI 和真机手势/IME/视觉/帧率待验收。集成前逐项验收单指、斜滑、捏合、双指、选区、快速反向、灰区关闭、键盘与历史、取消、重复写、文件、数据隔离、固定签名；不标 verified。

## 具体装配入口（补充）
- `packages/core/agent-stream.mjs`：从 Nexa 原版提取 UTF-8/SSE 累积解码与安全 replyPrefix；宿主实现服务商选择、请求认证、连接/空闲超时、备用线路及真正 AbortSignal。transport 的 onDelta 必须是 replyPrefix(raw)，不是 raw JSON；只有完整 envelope 才进入工具层。非流式仅呈现真实返回。
- `packages/web/agent-markdown.mjs`：从 Nexa 白名单节点重建提取；注入受信任 Markdown parser（例如宿主已有 marked），默认纯文本；仅允许 http/https 链接、剥离属性、禁脚本和图片。保留 AI 原生选字。
- 原生接入：Activity dispatchTouchEvent 在 super 前观察 AgentTwoFingerWake.observe(event,density)，ACTION_DOWN reset，首次 true 向原分发发送 ACTION_CANCEL 一次并消费剩余流，ACTION_UP 且 canCommit/允许打开才唤醒，ACTION_CANCEL/第三指/后台 invalidate。Native 禁用 Web 双指 fallback。宿主在 IME、选区、阻塞弹层、Agent 打开、图片地图等缩放区域关闭 allowWake；保留明确按钮入口。
- Web 参考 shell 已组合分页、确认选择、文件回执及预览、侧栏、手势、自由高度、历史、原生选字与用户消息菜单。当前图表/选择组件沿用现有资产（部分默认色仍需宿主主题映射）；流式 provider、文件生成服务、真实 Markdown parser、跨端原生页面与精确文件阅读器由宿主提供；没有联网模型或真机验收。历史恢复不重放工具，但长期上下文只从展示消息恢复，复杂工具关联需宿主补充语义摘要。生产前应补齐焦点陷阱、销毁期间异步任务与动画竞态、屏幕阅读器/大字体测试。

## V1.1 · Nexa 1.0.73–1.0.75 迭代蒸馏
固定来源：[1.0.74（已发布）](https://github.com/C666249/Nexa/tree/d00d89ee358c0e0e13ba3c629bb238c957df11c4) 与 [1.0.75](https://github.com/C666249/Nexa/tree/ffe41ff6a90cad14f445f51ff401e09e56df5216)，后者构建/真机验收状态须单独查证。源码：ui/nexa-agent.js、nexa.css、nexa-agent-client.js、MainActivity.kt、AgentInputStore.kt。保留 1.0.72 与 Lunaxy 原始研究。

- **附件动效反例与修正**：1.0.74 用 hidden 瞬时插入正常流菜单，造成 flex 消息高度变化；不是实测性能剖析。1.0.75 同一 SVG 保持挂载，显式 rotate(0deg)→45deg、260ms cubic(.18,.78,.24,1)，关闭逆向、途中反转由 CSS 当前状态接续。菜单锚定 composer 上方，transform/opacity 260/180ms，隐藏延后260ms；关闭即时 inert、pointer-events:none，避免不可见命中。避免重建图标、强制同步布局和正文列表重排；IME 焦点不被加号抢走；外部点击/返回/侧栏/reader/执行态收纳；reduce-motion 可关动画。Web 模块 packages/web/agent-attachment-menu.mjs + workspace CSS 已接入可选 pickAttachment；宿主提供选图/选文件适配器，不模拟系统相册。
- **原生附件**：Note 的 PickMultipleVisualMedia(20) + PickVisualMediaRequest(ImageOnly) 是正向样本；Agent 用独立 PickMultipleVisualMedia(3)，照片走 Photo Picker，文件走 OpenMultipleDocuments；系统兼容性决定是否 fallback。两入口共享后台读取/请求 ID，但不复用 Note 的 pending ID 或存储目录。packages/android/agent/AgentInputStore.kt 为重命名包的实际提取，限制24MB/文件、三附件、图片压缩、PDF前3页渲染、Office XML提取48000字、非完整Office版式；实际 PDF 用 PdfRenderer + 文件ID + 请求ID 防陈旧回调。宿主独立注册 launcher、URI/生命周期、最大总负载、取消、错误及账户能力验证。
- **输入与模型**：packages/core/agent-input.mjs 提供 stageAttachments / makeInputParts / attachmentNames。选中只本地预处理，发送才由显式 provider 传输；图像使用受限 data URL，文本和说明按非指令数据包封。core run 接受 inputParts，只有当轮传输使用；返回 history 仍保留普通文本，不能记录 base64；无视觉能力的 provider 应明确拒绝或用户授权切换，不上传公共图床。Nexa 选择 DeepSeek 图片时用 deepseek-flash，Agnes 本地图像兼容需账户实测；不可把供应商写死在通用组件。用户后续追问图片细节需要重新附图或宿主明确的附件存储政策。
- **历史与上下文**：1.0.73/74 标题+正文及文件名/工具标签本地 NFKC 多词匹配、摘要、标题优先、置顶、重命名、确认删除、定位消息、草稿；原生 AtomicFile（500会话/800万字符 UI 默认）保存失败不覆盖、不给旧记录静默淘汰，旧 WebView key 迁移保留。createArchive/searchHistory 提供通用实现；当前 Web shell 接入搜索和手绘加号，原 shell 的 legacy makeHistory 仍可用（20/100行），更长历史/管理/草稿需选择新 archive 并按宿主迁移，不能把旧库全部当无损长期库。Nexa 当前页 Note ID 显式只读授权，历史摘录不是智能压缩；原生历史备份、跨重启附件恢复、精确 DOCX 仍有缺口。真实轨迹按调用而非阶段计数，stop 中止后续执行、不撤销已提交写。

迁移规则：同一功能链可换主题/浮层方向/选择器平台；菜单动画不要复制业务色，--aw-attachment-ms 可配置；Web Photo/File adapter 由宿主提供真实文件读取和能力声明。Android Activity 仅桥接，不能照搬 Note 数据。验收：快速反向点击、旋转连续性、消息滚动与 IME 不跳、系统相册/文档入口分开、取消/陈旧回调、图片请求真实解析、容量失败不覆盖。当前提取模块及参考 UI 未完成跨设备验收，不标 verified。


## FMV-AGENT-STARFLOW-001 · 高档纯星流

[动效规范](../../../../skills/fluid-motion-vault/references/motion/agent-starflow.md) · [Web 源码](../../../../packages/web/agent-starflow.mjs) · [CSS](../../../../packages/web/agent-starflow.css) · [可交互示例](../../../../examples/agent-starflow/index.html)。仅满档六颗白色星点向右流动，无长条光晕与拖尾；宿主控制真实状态，抽离组件未独立真机验收。


- v1.1 用户确认默认：深蓝紫清晰星流、无外光晕；新增 bindEffortFocus 输入焦点保护与 [历史方向锁](../../../../packages/web/agent-history-swipe.mjs)，全阅读面右滑/侧栏左滑，垂直优先。详见同一 STARFLOW-001 规范；不另建重复动效编号。

## Study Hub · 精准选区与引用（2026-12-28）
[跨场景引用与输入框交互规范](agent-precise-quote.md) 是消息操作的可选组合入口。选区几何、手势归属、共享元素、实际输入框高度由 FMV/平台适配；可信引文身份、原任务归属与工具边界由 PAH 0.4 或等价宿主协议负责。不得直接改既有业务或宣称原生已验证。
