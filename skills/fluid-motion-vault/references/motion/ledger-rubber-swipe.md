# FMV-GESTURE-LEDGER-SWIPE-001 · 双档橡胶阻力左滑（Two-Detent Rubber Swipe）

## 分类
UI Motion / Gesture / Haptics / Nonlinear Resistance / Thresholds

## 来源与源码
- FlowLedger **v2.1.14** `LedgerSwipeRow.kt`，固定 commit `560e6579e2989b1773d70bed57b324918af61867`。
- Kotlin 完整界面源码：`packages/android/reference/flowledger-v2.1.14/LedgerSwipeRow.kt`（依赖 `LedgerDeleteFlight.kt`、`UiKit.kt`；由宿主接入 `onEdit / onDelete / onOpen`）。
- 独立可运行 Web 手势案例：`docs/flowledger-motion.html`；可移植纯几何 `packages/core/flowledger-motion.mjs`。

## Motion DNA — 关键是手指运动而非卡片本身
1. **Finger-Space Detents**：编辑与删除阈值是手指的左滑行程 `travel=-dx`，不是卡片的 `translationX`。两阈值与几何曲线分离。
2. **One Card / One Continuous Rubber Curve**：编辑→删除不更换/闪跳卡片坐标；前段较快，过膝点后指数趋近上限。
3. **Intent Lock**：`dx < -touchSlop && |dx| > 1.16*|dy|` 才接管水平手势，保留垂直 ListView 滚动。
4. **Discrete Haptic Detents**：只在 `stage` 状态切换时反馈，不在每一帧触发振动；编辑阶段 `CLOCK_TICK`，删除阶段 `LONG_PRESS`。
5. **Delete Squash / Release**：进入删除档位时卡片 `scaleX 1.018, scaleY .978`（100ms）→ `1/1`（180ms、`OvershootInterpolator(.8f)`）；底部提示也 230ms 弹性缩放。
6. **Safe Commit**：松手时 stage=1 回弹到原位后调用编辑回调；stage=2 启动飞出后再调用删除回调；stage=0 240ms 回弹，取消也回弹。
7. **Recycling Safe**：复用 ListView row 时清除 translate/scale/opacity/标记，避免下一条记录继承旧卡片消失状态。

## v2.1.14 参数（原生 Kotlin）
```
editTravel(w)   = max(52dp, 0.16*w)
deleteTravel(w) = max(116dp, 0.37*w)
knee           = 0.17*w
cap            = 0.34*w
base           = 0.81*knee
if travel <= knee: offset = 0.81*travel
else: offset = base + (cap-base)*(1-exp(-(travel-knee)*0.72/max(1,cap-base)))
offset = clamp(offset, 0, cap)
surface.translationX = -offset
```
即使用户滑出半屏，卡片最多左移接近 34% 宽度；这正是“越拉越重”的手感。

## 状态图
`idle → dragging/0 → edit/1 → delete/2 → (release) flight → remove → reflow`。
用户可以在松手前从 2 返回 1 或 0；**阶段震动可以再次发生但仅在阶段变化时发生**，绝不能按 Move 频率连续震动。删除是风险操作，应同时有红色底层、明确文案和撤销策略（由宿主业务层决定）。

## 平台说明
Web 仅复现阻力曲线及视觉，`navigator.vibrate()` 不保证浏览器可用；Android 原生 `performHapticFeedback()` 才是源项目的触觉实现。JavaScript 的 px 需要按 Android 密度换算对应 dp；无设备授权的 Web 演示不能作为原版震感验收依据。
