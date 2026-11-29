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


## Portfolio V3 · 可视区动效

`fmv-portfolio-motion.mjs` + `fmv-portfolio-motion.css`：显式 data-fmv-reveal 角色、可重复实际视口入场、多方向渐显、同屏逐联、首页汇聚；调用 attachPortfolioMotion(root) 返回清理函数。参考 [案例](../../design/web/cases/lily-portfolio-v3.md) / [独立演示](../../examples/portfolio-motion/index.html)。Web adapter 尚待实机验收。
