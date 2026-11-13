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
