# FMV-AGENT-OUTPUT-001 · Agent 多块结构化输出

固定来源：[Nexa Stable 69](https://github.com/C666249/Nexa/tree/7b2dd55cd5c9cdf55c01d92b333933ecb40fe724)。与 FMV-RICHTEXT-COMPOSE-001（原生 Markdown）、FMV-AGENT-CLARIFY-001（结构化选择）、FMV-AGENT-BREATH-001（真实等待）、FMV-AGENT-ARTIFACT-001（文件生成）、FMV-AGENT-ACTIVITY-001（真实数据聚合）组合成 Agent Output System。保留已有组件入口。音频/视频和任意代码沙箱不在本版范围。

## A 直接复用
`packages/web/agent-output.mjs` 为原 Nexa UMD 转 ESM 的零依赖模块，`packages/web/agent-output.css` 为原样式。HTTP 静态服务器上引入 renderVisual(block, {onImage,onTable})，返回一个 DOM section；validateBlock/validateOutput 先校验；svgPng(svg) 将宿主绘制的 SVG 转成 PNG base64；csvFor(block) 产生 CSV 文本并防御公式注入。纯模型数据不能直接注入 HTML/SVG/JS。1–6 块；图表 1–30 项，有限数字；表格 1–8 列、0–50 行；导图最多 48 节点、5 层深度；文件正文至多 18000 字符。模型输出对象 `{output:[...]}` 与旧 reply/tool/clarify 兼容。原生 Compose 回复仍用独立模块，不把 HTML 渲染称作原生。示例 `examples/agent-output-v1/index.html` 使用明确的演示数据；PNG 下载由浏览器完成，Nexa 的原生宿主处理真实文件。

## B 原理迁移
对象：每个输出块拥有单一数据和渲染器，业务真实记录、统计数值、模型归纳、文件 UUID 分开；接收时校验，随后宿主绘制。布局为受限视口中的 SVG / HTML 表格；导图树形布局、展开收起由稳定路径状态控制；长标签可截短，完整文字仍在数据表或节点 title。卡片 320ms 裁剪生长 + 渐显，减少运动时直接终态；图表/节点切换当前是局部重绘，不冒充知图完整笔画生长。迁移到 Compose 时独立使用 Canvas / LazyColumn，保留数据协议与交互语义。需要高阶动效时组合 FMV-INK-GROWTH-001、FMV-NUM-COUNTER-001、FMV-DISCLOSURE-CASCADE-001，必须根据真实几何和状态做独立适配，不能无条件套原效果。

应用例：Nexa 使用本地访问计数绘制排名/趋势，选周期重新聚合，不能让模型编数字；FlowLedger 以真实账单数据绘制分类占比、预算变化，金额由本地聚合；Study Hub 把模型整理的章节节点映射为导图，点击实际题目链接需要宿主 ID 校验。模型编排图表和节点，但宿主只运行已注册程序。

## 验收
检查未知字段/超限/非有限值、空统计、负数饼图、表格列对齐、展开后布局可读、导出按钮实际回调、窄屏横向滚动、快速切换不影响聊天、减少运动终态。当前为源码提取与数值/协议单测；Android 视觉、PNG/文件打开及真机帧率待验收。未迁移完整知图运行时。
