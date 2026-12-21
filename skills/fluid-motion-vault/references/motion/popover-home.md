# FMV-POPOVER-HOME-001 · 四向归钮 / Trigger-Anchored Popover Fold

归类：**UI 交互动效 → 局部转场 → 面板展开与收纳**。它不切换页面，也不是让面板里的一整块内容缩向中心；这里改变容器范围与可见裁口；入口附近可以给动效层收尾渐隐，不影响真实按钮。

## A · 原版复用
- [Study Hub 固定源码](https://github.com/C666249/study-hub/blob/dde597d1116c0b9b1b3fb3249dd1d98d4db1c84d/mindmap/engine/agent-ui.js#L483-L609)：刷题 AI 答疑中，加号与思考等级各自控制一个面板。保持原项目依赖和许可；不搬运其业务代码。
- [独立 Web 几何模块](../../../../packages/web/popover-home.mjs) · [双入口独立演示](../../../../docs/transitions/popover-home/v1.0/index.html)。演示通过本目录静态服务加载模块，不需要依赖框架。演示只涵盖开合；双面板的斜角交接用原版。
- 开 330ms，关 500ms，互换 450ms（双掩膜斜扫 345ms，延迟 75ms）；曲线 cubic-bezier(.20,.72,.21,1)。入口取真实中心，默认 6px 小圆；按布局空间调整，不能硬编码屏幕坐标。
- 独立演示复用模块，不等于原生组件。几何测试：双入口正反向、不同宽度、无效坐标与遮罩端点。Study Hub 本身以知识笔记 Chromium QA 检验，不用几何测试代替视觉验收。

- [Study Hub 末段渐隐变体](https://github.com/C666249/study-hub/blob/1bab6233be5918fc2e388eb31c1d868eaea26bf6/mindmap/engine/agent-ui.js#L517-L625)：整个收起仍为 500ms；先保持不透明，让轮廓收拢，后半段只淡出独立动效层，到入口中心时透明度已是 0。保留 v1.0 无渐隐演示作为历史对照。

## B · 原理迁移
面板 ID 与触发元素成对。开启从自己的入口开始，退出仍用刚关闭面板的入口；就算业务选择先清空，也不能丢掉动画归属。入口若不可测量，直接结束，不借别的按钮。将真实按钮、面板边界换算到同一坐标系；玻璃轮廓和圆角裁口同一时钟，四边退向锚点；文字、图标、列表不跟缩放，不用反向 transform 补偿。切换模式采用同一外壳、两张固定内容平面和互补斜角遮罩；关闭只用四边裁口，不播放斜扫。快速反向从当前绘制边界起步；结束/取消撤销渲染副本，保留真实业务状态。Reduced Motion 直接落稳；控制裁切层面积，不要给全屏持续做玻璃采样。

- **AI 输入栏**：添加面板归加号，思考控制归等级键；保持键盘焦点与聊天布局。
- **播放器工具栏**：播放顺序归模式键，更多菜单归更多键；关闭不移动封面、歌名和播放控制。
- **原生实现**：用平台绘制路径／裁剪与独立内容层重建，按容器局部坐标；不复制 DOM/CSS。真机与应用适配要另验。
- **验收**：每个入口的中心误差小于 1.5 CSS px；比较中间帧文字锚点而不是只看最终帧；检查重复快速点击、减少动态效果、键盘和背景页面不跳。
- **入口叠层处理**：如果缩小的玻璃在按钮上像第二个轮廓，不改入口键透明度或叠层顺序；让关闭动画的临时外壳在到达前渐隐。切换面板时不套用退出渐隐；快速反向时从当前不透明度继续。

## C · Study Hub 迭代归档：揉纸与液态坍缩

此处是同一资产的局部转场变体，而非整页转场。以下演示是固定版本副本；不覆盖旧「四向归钮」示例，也不重定向原地址。

| 版本 | 保留的动效 | 线上原版 |
|---|---|---|
| [v1.0](../../../../docs/transitions/popover-home/study-hub-lab/v1.0/index.html) | 固定入口与四向裁口 | [Study Hub Lab v1.0](https://c666249.github.io/study-hub/lab/paper-fold/v1.0/) |
| [v1.1](../../../../docs/transitions/popover-home/study-hub-lab/v1.1/index.html) | 揉纸与液态双向版 | [Study Hub Lab v1.1](https://c666249.github.io/study-hub/lab/paper-fold/v1.1/) |
| [v1.2](../../../../docs/transitions/popover-home/study-hub-lab/v1.2/index.html) | 每次开合换轮廓 | [Study Hub Lab v1.2](https://c666249.github.io/study-hub/lab/paper-fold/v1.2/) |
| [v1.3](../../../../docs/transitions/popover-home/study-hub-lab/v1.3/index.html) | 3px 定径渐隐 | [Study Hub Lab v1.3](https://c666249.github.io/study-hub/lab/paper-fold/v1.3/) |
| [v1.4](../../../../docs/transitions/popover-home/study-hub-lab/v1.4/index.html) | 同一外壳斜向切换 | [Study Hub Lab v1.4](https://c666249.github.io/study-hub/lab/paper-fold/v1.4/) |

**正式刷题适配**：[固定生产源码](https://github.com/C666249/study-hub/blob/033e56d49d3cea0128c2c88e931ea6e0092813a9/mindmap/engine/agent-ui.js)。选择液态边缘，不采用锯齿揉纸作为默认。开合默认 250ms、斜角交接约 230ms；配置中可将开合调为 120–650ms，切换按其 92% 计算。先收至按钮中心的约 3px 轮廓，再渐隐；路径随机只用于边界，不改变文字坐标、触发器身份或焦点管理。一次动作内部中断沿用当前轮廓和已选随机形态，减少动态效果直达终态。生产浏览器与原生移植分别验收，不把实验页当成 Android 实现。

**生产移植反例与验收**：[修正源码](https://github.com/C666249/study-hub/blob/674e50895c78d687fceb0b44853181aa1463ce68/mindmap/engine/agent-ui.js) · [浏览器中段画面](https://github.com/C666249/study-hub/actions/runs/50769174932)。不能用「矩形缩放 + 轻微凹痕」代替液态边缘位移，否则白底上只剩裁切文字的观感。将 v1.4 的外轮廓用于一张不缩放的玻璃绘制平面，并与内容层共用同一掩膜；留足描画余量，独立保留阴影和对比。检查中段真的画出了不规则玻璃边缘，而不只是时长、收尾坐标或 DOM 存在。
