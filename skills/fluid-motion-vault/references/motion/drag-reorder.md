# FMV-DRAG-REORDER-001 · 长按抬升拖拽排序

## 语义

长按**专属拖拽把手**开始排序，源行保留稳定占位，浮起的代理卡片与手指坐标直接对齐；其它卡片由 `FMV-DRAG-YIELD-001` 控制让位；松手后**先视觉落位、后业务数据提交**。用稳定 ID 保存排序；不要在每帧 MOVE 中重新排序整个 Adapter。

## Lunaxy V133 原始证据

`MainActivity.java` 的 `ReorderGestureController`：`attach()` 注册长按，`begin()` 建立高 24dp 的浮层代理，开始时缩放 `.988` → `1.025`、`120ms SNAPPY`，手指移动时代理实时设置 `Y`；`resolveTarget()` 使用 `8dp` hysteresis 过滤来回抖动；`scheduleReorderFrame()` 每帧 coalesce 模型刷新。拖到列表上/下 `58dp` 边缘开始滚动，滚动 tick 约 `42ms`（实际步进依赖 `Player926Policy.edgeStep`）。`finish()` 在 `165ms LAND` 落地动画之后调用 `callbacks.commit(from,to)`，布局 pre-draw 后移除拖拽代理。

## 操作状态（State Machine）

`idle → long-press → lifting → dragging ↔ edge-scrolling → landing → commit → idle`。任何阶段 `CANCEL` / 窗口离开 → 恢复 placeholder / 清除代理 / 复位位移；紧急异常也不得留下不可点击的浮层。

- 按下未达到长按阈值：**普通点击和滚动仍可正常发生**。
- 长按激活后：保持源行稳定不可回收；只有视觉代理跟手，列表绝不频繁整体重建。
- 命中计算读取行原始 `top + height/2`，**不读取已被动画 translation 的视觉中心**，避免反馈环。
- 越过目标中心加减 `8dp` 才切换目标索引（hysteresis）；变化时轻量 haptic tick。
- 落位过程屏蔽外层 sheet 的 outside tap，以免误关闭容器。
- 动画取消不提交业务数据；提交失败恢复原顺序，由宿主掌控持久化、事务与撤销。

## Motion DNA

- 起手：视觉代理 `0.988 → 1.025`，120ms，较清脆的 spring-like 插值。
- 跟手：位移始终依据原始手指坐标，不对手指路径做滞后 easing。
- 邻项：复用 `FMV-DRAG-YIELD-001`，不能离散 `notifyDataSetChanged()` 再闪跳。
- 落位：代理 165ms 插值，对齐目标位置后原子地提交顺序。
- Reduced Motion：不做放大/晃动，但仍需显示被拖动行的边界和目标位置，立即完成排序。

## 平台移植

- **Android View**：原生实现参考 App Forge `packages/android/`；透明代理+占位、`ListView` / `RecyclerView` 都能做，但不可直接将 `ListView` Adapter 索引用到 Compose。
- **Compose**：以 `pointerInput` + stable keys + overlay + Animatable 编排；与 `LazyColumn` 的可见项 offset 解耦。
- **Web**：`pointer events` + `setPointerCapture`、可访问的上/下移动操作；用 CSS transforms 做邻项，不用频繁修改真实 DOM；提交后才排序 DOM。

## 测试

长按失败、快速换向、从首行拖到末行、滚动到底端、拖拽途中切页、背后列表变更、低帧率、重复拖拽、TalkBack/键盘排序、存储失败回滚。必须在目标 App 真机跑回归。

## 触发词

Lunaxy 歌单排序、长按排序、拖拽排序、浮起卡片、reorder list、lifted drag、drop landing。
