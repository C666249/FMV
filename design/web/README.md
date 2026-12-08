# Web Design Track · 网页版式与动效规范

本分支是 Personal App Stack 现有设计系统的**增量 Web 入口**。不是 FMV 的替代品，也不是独立重复动效库。

## P0 控件默认材质与反馈
遵循 [FMV-DEFAULT-UI-001](../shared/default-ui-contract.md)（勾号笔画、Study Hub 柔和渐变输入框、禁止默认业务系统框）。不破坏键盘焦点、语义与平台强制安全确认。

## 路由

- 跨端交互行为：`design/shared/interaction-feedback.md` 与 `skills/fluid-motion-vault/SKILL.md`
- 网页布局/主题/地图可视化：本目录 `design/web/`
- 可复用且显式启用的浏览器样式：`packages/web/clean-press.css`
- App/Android 入口：`design/app/README.md`，保留原 `packages/android/`、App Forge、Stable 源码
- 机器可读的 Web 新模式：`catalog/web-patterns.json`；其他旧目录保持原样

## 用户既定网页视觉偏好

1. **空间与信息密度**：主内容优先、信息紧凑、统一网格、克制留白；移动端 360–430px 不出现无意义的占位大卡片。
2. **清爽 iOS 式控件**：真实 SVG 图标；小型紧凑胶囊、统一圆角、共享 Thumb；物理按压或果冻复位，不存在点击后残留的矩形阴影。
3. **层次明确**：说明文字不以浮窗盖住主图；如必须解释，放在图外或折叠的报告区。
4. **主题真正一致**：深色模式不仅是外围深蓝，地图底板、坐标、轮廓、栅格、图例、图表背景均使用语义 Token 对应深色版本。禁止“深色外框+白色地图贴片”。
5. **动效语义优先**：视图切换、筛选、抽屉、月份拖动都用同一个状态源；可中断、减弱动画时可操作。
6. **按空间层级决定转场范围**：网站全局主题可采用从点击位置出发的全屏水波扩散；地图的 城市/标准网格/云图 三视图只在地图 Viewport 内局部扩散，不应整页闪烁。
7. **图表优先可读**：颜色标明数量或强度、单位与统计口径；桑基图不推断人员流动；时间选择近节点吸附，柱形点击高亮有连续位置过渡。
8. **离线优先**：用户明确要求双击可开时，HTML、样式、JS、图表库、必要地图数据均嵌入或本地相对路径；任何国外 CDN/底图都只能是非必要增强。
9. **地图严谨**：经纬度以 cos(纬度) 等比例缩放，0 值、缺失、精确网格计数与核平滑展示分开；标准作业视图不得显示地名、水系、道路或边界。

## 交互组件约定

| 用途 | FMV 跨端语义 | Web 适配 |
| --- | --- | --- |
| 胶囊/Tab | `FMV-SEG-RUBBER-001` 与 `FMV-NAV-LEDGER-TAB-001` | 单一 Thumb，点击弹性移位 |
| 展开抽屉 | `FMV-DISCLOSURE-TODO-001` + `FMV-DISCLOSURE-CASCADE-001` | 几何箭头 + 真高度 + capped stagger |
| 列表→详情 | `FMV-HERO-CONTINUITY-001` | `FMV-WEB-SHARED-FLIGHT-001` + `FMV-WEB-CROSSFLIGHT-001` |
| 主题扩散 | `FMV-WEB-RIPPLE-001`（Web documented） | 以点击位置为圆心，全屏遮罩，提交主题于过渡中段 |
| 地图视图扩散 | `FMV-WEB-MAP-RIPPLE-001`（Web documented） | 以点击位置为圆心，仅 Viewport 内剪裁 |
| 按压/反馈 | `FMV-WEB-PRESS-001`、`FMV-WEB-FOCUS-001` | 短缩放、回弹、无残留阴影；键盘焦点扁平 |
| 网格浮起 | `FMV-WEB-CELL-LIFT-001`（Web documented） | 独立 SVG overlay，鼠标 hover / 触摸选中，保持地图定位不变 |

以上 ID 为**设计规范和迁移入口**，不是已验证独立原生组件。不能因为有 Web Demo 就宣称 Android 完整适配。

## 验收

遵循 `design/quality-gates.md`；电脑 1280/1440px 和移动端 360/390/430px 分别截图；检查 Android 浏览器点击残留、焦点、长页滚动、暗色底图、跨月切换帧率，说明未验证项。

## 平台边界

Web 与 App 共用**相同的语义、Motion DNA、颜色角色与设计意图**，但 Web 不应把 CSS DOM 直接粘进 Compose/View；Native 不应使用 Web 指针行为替代 Haptic 或平台权限。任何涉及 Android Stable/支付监听/数据库/签名的源代码本次**不修改**。


## 实际投产经验案例 · Chicago V16

[FMV Real Case 001](cases/chicago-2011-v16.md) | [可运行演示](../../examples/chicago-heatmap-motion/index.html) | [Web JS 适配器](../../packages/web/fmv-chicago-motion.mjs) | [opt-in CSS](../../packages/web/fmv-chicago-motion.css)

新增可检索模式：

- `FMV-GAUGE-SLOSH-001`：固定柱形内的目标/模拟双状态 SVG 惯性液面，外形不变；由速度决定波峰和倾角。
- `FMV-WEB-GUIDE-GROW-001`：选中月纯白实线自底向上生长（520ms），不可退化成虚线/矩形包裹框。
- `FMV-WEB-REVEAL-ONCE-001`：首次滚到各分析图才入场，后续点击只改局部，不重放整图。
- `FMV-WEB-COUNT-001`：500ms 可中断数字增长，避免旧 rAF 叠帧。

注意：案例演示是原 V16 的源码蒸馏，不是原 7.5 MB 页面完整镜像。原 V16 仍是单文件离线作业成品；演示页采用 ES Module，需本地 HTTP server 或线上静态托管。


## FMV Motion Atlas · 所有动效总展厅

[打开自动生成的 HTML](../../docs/fmv-motion-gallery.html) · [目录生成脚本](../../scripts/build-fmv-motion-gallery.py)

App / Web / 跨端共用一个统一索引，通过编号、中文名、触发词和源码路径调用。索引从三份 catalogs + 独立 FMV 动效文档自动构建，推送 GitHub main 后自动更新。演示卡片中“微缩预览”对只有规范而无 Web 执行文件的模式属于**视觉原理示意**，不能当成已验证原生效果。生成后的 HTML 为单文件可离线查看；与原始 Chicago V16 完整作业网页分开维护。


## Real Case 002 / V21：图表色标在手机端零重叠

[真实问题与通用规则](cases/chicago-2011-v21-responsive.md) | [可调图卡宽度演示](../../examples/responsive-viz/index.html) | [纯 CSS 适配器](../../packages/web/responsive-viz.css)

- **FMV-WEB-VIZ-REFLOW-001**：以图卡容器的可用宽度决定布局，而不是识别手机型号；桌面可选择把图例放进预留空白区，窄屏须将其转移到绘图区下面，保证经纬度、数字和色块无重叠。
- **色度与事实一同保持稳定**：桌面竖排、手机横排只是图例方向变化；离散分级的数量区间和连续色条由低到高的对应关系不许改变。
- **坐标必须完整**：SVG viewBox 不可因放大而裁掉横纵轴；Canvas/ECharts/Plotly 在容器变化后触发其 resize API。
- **零侵入**：既有桌面布局维持基线；仅改窄图卡内图例，不重置月份/主题/模式状态。验证 360、390、430 和窄桌面侧栏。

V21 是「布局原则/有源码 CSS」，不是独立原生 App 动效组件。

## P0 网页交互：逐级返回、可逆侧栏、真实视口逐项入场（PDV 回归）

必须执行 [Web interaction contract](navigation-viewport-contract.md)。
- `FMV-WEB-BACK-STACK-001`：网页内返回、浏览器 Back/Forward 同一历史栈；详情/抽屉先退，根页才退出，保留滚动和筛选。
- `FMV-WEB-ADAPTIVE-SIDEBAR-001`：PC 真实宽度让位，手机双向抽屉、关闭按钮和遮罩；同一状态驱动触摸命中。
- `FMV-WEB-REVEAL-ONCE-001`：扩展到列表/卡片，按实际 viewport 首次可见触发，稳定 ID 去重，禁止首 N 项全量刷新或离屏预播。

优先参考 `packages/web/app-shell.mjs`（历史/滚动）和 `packages/web/fmv-chicago-motion.mjs`（onceVisible），不能只使用动效 ID 或曲线名。按质量门槛完成 PC+手机实际浏览器验收。

## P0 内容优先：减去解释性界面（PDV v0.4.1）

工具型网页的首屏优先展示真实可操作内容。全局导航已表明身份时，不重复使用大标题、宣传口号、长引言、说明性副标题、重复统计数字或无操作价值的状态条。资源库默认顺序：一行简洁模块标识 → 搜索 → Tab/筛选 → 内容。必要的许可、帮助、来源、计数放到详情、侧栏、辅助技术状态或按需展开区；不得删除必需的错误、权限、数据单位及无障碍信息。PC/手机都检查首屏内容占比，避免装饰和解释把真正素材推到下一屏。

## P0 网站发布与版本隔离

必读 [FMV-WEB-RELEASE-IMMUTABLE-001 · 三类更新与历史 URL 永久绑定](release-version-contract.md)。默认先判断 Version（UI、布局、动效、功能或交互逻辑的迭代，独立版本 URL 并冻结历史快照）、Content（新增学习题目、文章、作品或词汇等，独立内容 ID 与档案，更新内容索引而非复制网站）、Live（明确需要实时同步的目录，使用单独可变入口）。具体情况具体分析，用户当次明确要求优先；不得把已交付历史版本链接转向最新版。 历史地址、版本资源冻结；新内容独立归档，live 与快照分离。按变更类型执行发布检查。

## P0 Web 双端布局验收（Six V1.9）

- 手机、桌面响应式为所有网页默认要求，无需用户反复强调；能打开不等于双端适配。桌面应利用可用宽度，按任务重排多列/对照/侧栏，同时控制阅读行长；禁止将手机窄容器简单居中并留下无意义的大块空白。已有用户确认的手机样式不得因桌面优化退化。
- 全宽吸顶导航的背景覆盖视口左右边缘，不能露出底层色带或滚动正文；内部按钮的合理边距、圆角与动效保持独立。使用不造成横向溢出的背景延伸方式，区别于将所有控件硬拉满。
- 至少验证 360/390/430px 手机及 1280/1440/1920px 桌面，检查实际内容宽度、横向溢出、吸顶覆盖、滚动与交互、断点切换；记录真实浏览器截图/测试结果和未测试真机，不以 CSS 媒体查询或语法检查代替视觉验收。


## Real Case 003 · 列表详情共享元素与「一带一收」交叉转场

[真实案例](cases/workbuddy-checkin-v5.md) | [完整源码示例](../../examples/checkin-panel-motion/index.html) | [转场模块](../../packages/web/fmv-crossflight.mjs) | [模块最小示例](../../examples/crossflight-switch/index.html) | [动效规范](../../skills/fluid-motion-vault/references/motion/web-crossflight.md)

用户连续打回四轮才收敛的终态，每一条规则都对应一次真实可见的失败：

- `FMV-WEB-SHARED-FLIGHT-001`：飞行体是 `position:fixed` 的视觉代理，但**每帧重测**起点与落点的实时矩形。滚动、相邻卡片折叠、容器重排的位移自动并入轨迹（合速度），不需要监听 scroll 补偿。前提：起飞前把终点 `visibility:hidden`，落定瞬间交接。
- `FMV-WEB-CROSSFLIGHT-001`：点开另一项时，旧的带飞行收起与新的一起展开**同帧启动**；顺序必须是"先置新项状态、再收旧项"，并把旧卡收起造成的上移量 `shiftUp` 减进补滚预算。串行瞬收（先 190ms 收完再展开）安全但是更差的答案，不要因为怕乱飞就退回。
- `FMV-WEB-LIQUID-COLUMN-001`：柱高脚本驱动 + 上涨期圆顶液面与波光，落定后必须收回圆角矩形；每次静默轮询都重放液态是错的。
- **页面范式**：剩余高度由 `fitChart()` 迭代测量后分配给图表与行高（先图表 64→150px，再行内边距 25→34px，溢出回吐），不靠 `space-between` 均分空白。

实测：390/375px 下切换 150ms 时两卡同时在中间高度（189/219px）、6 个飞行体；动画中手动滚 ±70px、快速连点 A→B→C→A、飞行中反向，垂距均 ≤7px，结束态「恰好一项展开、零残留代理、零隐藏落点」。原件与模块均在真实浏览器验过，未做原生移植。
