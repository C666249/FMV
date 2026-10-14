# FMV-CARD-LEDGER-FLIGHT-001 · 删除卡片右上斜飞（Curved Up-Right Delete Flight）

## 分类
UI Motion / Exit Transition / Overlay Snapshot / Cubic Path

## 来源
FlowLedger v2.1.14 `LedgerDeleteFlight.kt`，commit `560e6579e2989b1773d70bed57b324918af61867`。
原生参考 `packages/android/reference/flowledger-v2.1.14/LedgerDeleteFlight.kt`，交互 Demo `docs/flowledger-motion.html`。

## Motion DNA
1. **Snapshot Proxy**：原位卡片先 `draw(Canvas(Bitmap))` 拍下自身渲染，再放入窗口 `DecorView` 的全屏 overlay；不是用小列表容器本身做飞出，避免被父列表裁切。
2. **Hide the Whole Row**：截图完成后，**整行**连红色 underlay 都设为不可见；不可只缩小卡片内层留下红框。
3. **Momentum Handoff**：手指释放时卡片原本向左的速度，飞出起点的第一控制点先短暂向左；接着明显向**右上方**划弧。
4. **Arc Length**：使用 Android `PathMeasure` 按弧长均匀推进路径。独立 Web 案例用折线累计弧长查表近似，不把 Bezier 参数 t 错当成距离比例。
5. **Readable First Half**：转角和缩放贯穿全程，alpha 从 48% 的动画进度之后才开始 S 曲线淡出，前半程可辨认。
6. **Exactly Once**：无论完成/取消/异常，清理 bitmap/ghost 以及完成回调必须只发生一次。
7. **Adapter Safety**：删除业务交由 `onFinish` 外部回调，在主线程 Handler 下一轮执行，避免 ListView 布局阶段直接改 adapter。

## 精确原始参数
```
carry = min(16dp, cardWidth * .045)
endX  = startX + max(cardWidth * .88, 300dp)
endY  = startY - max(275dp, cardHeight * 3.5)
Path.cubicTo(startX - carry*2.2, startY-6dp,
             startX + cardWidth*.24, startY-cardHeight*1.95,
             endX, endY)
duration = 640ms
interpolator = PathInterpolator(.19,.47,.25,1)
rotation = -12° * progress
scale = 1 - .20 * progress
fade = clamp((progress-.48)/.50,0,1)
alpha = 1 - (3*fade² - 2*fade³)
clearOnce() starts at progress >= .40 (in original, no-op clearSpace callback)
```

## 与补位动画的关系
此飞出只负责 ghost。**真正删行**发生在 flight 完成后的业务回调，随后由 `FMV-LIST-LEDGER-REFLOW-001` 接管剩余卡片的 FLIP 运动。不要在飞出开始时把原行高度从 74dp 缩到 0，原项目已明确修复过这种红框闪动和错乱。

## Reduced Motion
直接移除 ghost 并触发唯一完成回调，列表直接重新排版（或仅很短的微弱位移）；不延迟交易删除的业务回调。
