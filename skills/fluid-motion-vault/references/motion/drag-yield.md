# FMV-DRAG-YIELD-001 · 邻近卡片连续弹性让位

## 语义

**拖动项还未到邻项中心，邻项便提前缓慢让开**；被挤开的空间随指尖连续变化，而非瞬时整格跳跃。此模式独立于排序业务本身，可用于列表、桌面卡片、文件项、任务清单。

## 来源

Lunaxy V133 `MainActivity.java` 的 `animateSpringReorderTarget()`、`smoothstep01()`；`SpringMotion.java` 的 `shiftYFollow()`。

## Motion DNA（保留基线数值）

```text
smoothstep(t) = clamp(t,0,1)^2 × (3 − 2 × clamp(t,0,1))
activation = max(28dp, rowHeight × 0.88)
range = activation × 1.56
stride = rowHeight + max(0, dividerHeight)
下拖: progress = smoothstep((dragCenter − (rowCenter − activation)) / range)
      shiftY = −stride × progress
上拖: progress = smoothstep(((rowCenter + activation) − dragCenter) / range)
      shiftY = +stride × progress
```

注意方向和参与项取决于 `from/target`，远处行需要裁剪范围：下拖 `position > target+1`、上拖 `position < target-1` 时恢复 0；源行始终 `0`。方向未确认时用 `dragCenter` 与源中心比较。

`SpringMotion.shiftYFollow()`：目标位移变化小于 `.75px` 时免刷新；视觉缩放 `1 − .0026 × intensity`；非 Reduced Motion 跟随 `168ms`，原版插值为 `FOLLOW`；减少动态效果时 `80ms`。每帧请求允许 retarget，不要 `cancel()` 后闪回起点。运行中的位移**不得改变目标命中几何**。

## 与排序的组合

1. 拖动卡片用 1:1 Pointer 跟手。
2. 对当前可见的每一个非源行计算 `Yield(offset)`。
3. 仅更新 transform/visual scale（不触发列表重新布局）；索引命中依赖原始 layout top。
4. 松手/取消后所有行恢复零位移，先落地再数据提交。

## Performance & Accessibility

每帧 coalesce ；避免给离屏列表项创建 Animation；高速滚动时暂缓图片解码；减少动态效果时取消轻微缩放和持续跟随，但保留明确插入位置；不影响触屏命中、点击或读屏顺序。

## 验证

App Forge `packages/core/yield.js` 包含同一映射公式；`tests/yield.test.mjs` 验证方向、阈值、远端裁剪等。**逻辑单测不代表实际手感通过真机测试**。

## 触发词

让开动画、弹性让位、滑过挤开、neighbor yield、soft gap、drag displacement、continuous reorder field。
