# FMV-NAV-LEDGER-TAB-001 · FlowLedger 原生橡胶 Tab（Native Elastic Tab Thumb）

## 分类
UI Motion / Navigation / Shared Thumb / Directional Stretch

## 来源与可执行案例
- **精确来源**：`C666249/FlowLedger`，`main` commit `560e6579e2989b1773d70bed57b324918af61867`，`ElasticSegmentBar.kt`（v2.1.14）。
- 原生 Kotlin 源码副本：`packages/android/reference/flowledger-v2.1.14/ElasticSegmentBar.kt`（需同目录 `UiKit.kt` 提供 UI helper）。
- 交互参考：`examples/flowledger-motion/index.html`；离线单文件 `docs/flowledger-motion.html`。
- **关系**：是已有 `FMV-SEG-RUBBER-001` 在点击切换型底部 Tab 的一个**实测源码变体**，保留该模式的 ID/内容与 React Bits 拖拽型参数，不互相覆盖。

## Motion DNA
1. **Shared Thumb Identity**：同一个 `thumb: View` 沿槽位移动，无每次重新生成高亮节点。
2. **Stretched Travel**：移动过程 `sin(πp)` 形成中段横向鼓起，纵向略压缩。
3. **Recoil**：`sin(2πp) * (1-p)` 让高亮边缘产生轻微惯性晃动。
4. **End-State Accuracy**：结束后 `snapThumb()` 严格对齐目标槽位；无布局漂移。
5. **Live Retarget**：新点击取消前一 `ValueAnimator`，从当时的视觉 `left / width` 继续，不闪回源槽。
6. **Business Separation**：`onIndexSelected` 只报告索引；外部页面切换代码单独处理。

## v2.1.14 源码参数（精确）
- 容器 3 Tab：首页/统计/设置；每个选项等宽、单实例 Thumb；原生调用方底栏 `68dp`（`verticalInsetDp = 9`，实例化另有 `12dp` 水平外边距）。
- `ValueAnimator.ofFloat(0,1)`，`420ms`，线性时间采样，但在 update 内应用 `ease = 1-(1-p)^3`。
- `stretch = min(28dp, abs(travel) * .24)`；`bulge = sin(πp) * stretch`。
- `recoil = sin(2πp) * (1-p) * travel * .045`。
- `center = startCenter + travel * ease + recoil`。
- `width = lerp(startWidth,slotWidth,ease) + bulge`。
- `scaleY = 1 - .045 * sin(πp)`。
- 标签在进度 `p ≥ .60` 时更新选中态；在动画结束再统一设置。

## 使用与验收
用于 2–5 个项目的 Tab/分段导航；高亮物体应在过渡中有厚度与惯性而非线性左右移动，重复点击相邻/远端 Tab 不应从旧起点重播。Reduced Motion / Android 动画已禁用时直接跳转并同步标签。

## 不要误用
原生样例**只支持点击**，没有 `FMV-SEG-RUBBER-001` 原 React Bits 型完整 drag/flick/velocity overdrag；不能说 FlowLedger 原生已有拖拽 Tab。与下方卡片滑动是两种不同的物理曲线。
