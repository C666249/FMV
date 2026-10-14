# FMV-LIST-LEDGER-REFLOW-001 · 删除后 FLIP 弹性补位（Stable-ID List FLIP Reflow）

## 分类
UI Motion / Layout / Stable Object Identity / FLIP

## 来源
FlowLedger v2.1.14 `LedgerListReflow.kt`，commit `560e6579e2989b1773d70bed57b324918af61867`。
原生参考 `packages/android/reference/flowledger-v2.1.14/LedgerListReflow.kt`，交互案例 `docs/flowledger-motion.html`。

## Motion DNA
1. **First**：删除前遍历可见子行，以交易 `stable ID` 为 Key 记录屏幕 Y 坐标（不是列表 position）。
2. **Last**：调用外部 `remove()` 修改列表数据；若删除失败、列表项数量未减少、View 未 attach，则停止。
3. **Invert**：在新布局开始绘制之前用 `OnPreDrawListener` 逐行比对新旧位置，对存活项赋初始 `translationY=oldY-newY`。
4. **Play**：每个存活项只动画 `translationY → 0`，不改变尺寸，不缩放空占位，不允许高频重建过渡。
5. **Retarget**：如果旧 row 正在运动先 `animate().cancel()`，避免多个位移动画叠加。
6. **Scope**：数据库删除、撤销与持久化由宿主承担。该组件只有读取 View 坐标、计算差值与执行 ViewPropertyAnimator 的权限。

## 原版参数
- 可见行、`Adapter.getItemId(position)` 标记的稳定 ID。
- 单项位移小于 `1px` 时跳过。
- `360ms`；`PathInterpolator(.18,.80,.24,1)`。
- **发生时机**：飞出结束 → 业务删除回调返回 true → ListView 新布局 `OnPreDraw` → FLIP；不是一触发手势就同时缩掉占位。

## 不要混淆
Nexa/Lunaxy 拖拽让位使用 `FMV-DRAG-YIELD-001`，本模式是**删除成功之后**剩余列表项从旧位置追赶新位置的 FLIP，动画语义不同。

## Web 与 Native
Web 先读旧 `getBoundingClientRect().top`，改 DOM，再读新 top，逆变换后播放；Native 原样保留 ListView 的 PreDraw 时序。必须处理稳定 ID、快速连续删除、回收与 reduced motion，不得假设“第 N 行仍是同一个对象”。
