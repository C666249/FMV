# Web 参考实现

- `reorder.mjs`：长按拖拽 + 邻项连续让位 + 键盘排序；宿主通过 `onCommit(from,to)` 保存数据，不在动画中持久化。
- `flip-card.mjs` / `flip-card.css`：原生双面 3D flip，保持歌词/详情 DOM 与内部滚动位置。
- `../core/yield.mjs`：按 Lunaxy V133 参数蒸馏的纯函数，支持独立测试；同时可移植到 Native。

本目录是可运行的 **Web adapter**，不意味着直接支持 Jetpack Compose 或 RecyclerView。参考完整交互页面见 [`docs/index.html`](../../docs/index.html)。

启动方式：在仓库根目录执行 `python -m http.server 8000`，然后打开 `http://localhost:8000/docs/`；无需 npm 安装。


## 清爽按压样式（增量，可选择引入）

- `clean-press.css`：通过 `fmv-press` 和 `fmv-clean-focus` **显式类名**启用的物理按压 / 扁平键盘焦点样式。不会全局覆盖已有 Demo。
- 规则与平台边界：[Shared Interaction Contract](../../design/shared/interaction-feedback.md) 与 [Web Design Track](../../design/web/README.md)。
- 源码中的 transform/transition、CSS `-webkit-tap-highlight-color` 只适用于浏览器；Android 原生通过对应手势/绘图 API 迁移。


## Chicago V16 网页动效蒸馏

- `fmv-chicago-motion.mjs`：提供固定容器液位、线条向上生长、数字计数、首次可见触发、月份吸附的零依赖 Web 原语。
- `fmv-chicago-motion.css`：CSS 只对显式 FMV 类名生效，不全局污染按钮焦点或旧页面。
- [案例与禁用规则](../../design/web/cases/chicago-2011-v16.md) / [真实月份数据交互演示](../../examples/chicago-heatmap-motion/index.html)

请在 HTTP 静态服务器上运行 ES Module 示例；原始用户作业的单文件 HTML 仍支持直接双击，不应把两者的运行前提混为一谈。


- [Motion Atlas / Web + App 总展厅](../../docs/fmv-motion-gallery.html) 通过仓库 catalogs 自动构建；每次入库后 GitHub Actions 同步，禁止手动维护重复组件列表。


## V21 图表/色标响应式避让

- `responsive-viz.css`：显式启用的零依赖 CSS（`fmv-viz`、`fmv-viz--overlay-desktop`），按图卡宽度将桌面竖排/悬浮图例转换为窄屏图下方横排，避免覆盖坐标轴。
- [真实案例与验收](../../design/web/cases/chicago-2011-v21-responsive.md) / [可拖动宽度演示](../../examples/responsive-viz/index.html)。
- 本组件是**布局适配器**，不是新动画；SVG 维持 viewBox 比例，Canvas/Plotly/ECharts 业务代码需要在容器变化后调用 resize。

- `search-morph.mjs`：PDV v0.4.6 用户确认版下沉生长，独立 Web adapter。[可调时长实验室](../../examples/search-morph/index.html)；真机验收待完成。


## 列表详情的共享元素与「一带一收」交叉开关

- `fmv-crossflight.mjs`：零依赖 ES Module，导出 `flyShared` / `drawerTo` / `cascade` / `revealScrollBy` / `createCrossSwitcher`。
- **每帧重测**：飞行体插值的是起点与落点的「实时」矩形，滚屏、相邻卡片折叠、容器重排引起的位移会自动成为轨迹的一部分（合速度），不需要监听 scroll 补偿。
- **一带一收**：`createCrossSwitcher` 让已展开项带飞行收起与新项带飞行展开在**同一帧**启动，并把旧卡收起造成的上移量预先计入补滚预算。
- 它只操作「高度抽屉 + 通道元素 + 状态类名」，业务状态仍归宿主；宿主通过 `channels()` 声明哪些元素是同一对象的两个实例。
- [真实案例 003](../../design/web/cases/workbuddy-checkin-v5.md) / [完整源码示例](../../examples/checkin-panel-motion/index.html) / [模块最小示例](../../examples/crossflight-switch/index.html) / [动效规范](../../skills/fluid-motion-vault/references/motion/web-crossflight.md)
- 浏览器实测（390/375px）：切换 150ms 时两卡同时在中间高度、6 个飞行体，垂距 ≤7px；动画中滚屏与快速连点后均为「恰好一项展开、零残留代理」。原生端需按同一 Motion DNA 独立实现，CSS 过渡不算适配证据。

- `agent-breath.css`：Agent 执行等待单球，显式 `.fmv-agent-breath` 类；[源码与迁移规范](../../skills/fluid-motion-vault/references/motion/agent-breath.md)、[演示](../../examples/agent-breath/index.html)。

- `agent-choice.mjs` / `agent-choice.css`：受控结构化澄清表单、单选/多选、确认/取消及笔画勾选。宿主负责执行。[示例](../../examples/agent-choice/index.html)。

- `agent-output.mjs` / `agent-output.css`：多块输出、图表、导图与表格、PNG/CSV 导出回调。[独立示例](../../examples/agent-output-v1/index.html)。
- `agent-activity.mjs`：真实本地计数与聚合，宿主明确事件、保留期限、历史覆盖；不将演示值当成真实数据。
