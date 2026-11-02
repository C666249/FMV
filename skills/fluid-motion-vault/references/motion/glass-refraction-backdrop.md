# FMV-GLASS-REFRACTION-001 · 光学折射玻璃（Backdrop）
来源：https://github.com/Kyant0/AndroidLiquidGlass · Apache-2.0 · `io.github.kyant0:backdrop:2.0.1`
级别：candidate；不等于已在 FoldFrame 集成或真机验收。

## Motion DNA
- 对象：浮动工具栏、分段按钮及悬停在照片前方的胶囊；始终是**同一对象**，不重建 DOM / Composable。
- 状态：Idle → Pressed → Dragging / Selected → Released；按压时凹陷、高光向触点移动，边缘折射跟随形状变化。
- 视觉：真实 backdrop 捕获 → blur → lens/refraction → vibrancy；保持底图可辨，文字与图标不参与模糊。
- 目标：相册纸张上方轻量光学玻璃，禁止整页泛滥，尤其避开高密度网格缩略图。
- 手势：指尖跟随优先，弹簧回弹，选择切换可逆、可中断；连续滑动不反复播放入场动画。
- 性能：仅前景一个或两个光学层；离屏暂停，高温/低电量/Reduced Motion 降级为半透明不透明浮层。

## Compose 原生接入方式
上游 API：`rememberLayerBackdrop()`、`Modifier.layerBackdrop(backdrop)`、`Modifier.drawBackdrop(backdrop, shape={...}, effects={ blur(...); lens(...) })`。
先确认目标 Compose/Kotlin 与 Backdrop 的 Kotlin metadata 兼容：2.0.1 使用更高的 Kotlin 编译器；不能因为好看破坏可编译性。来源的 LiquidButton 是示例组件，并非直接安装即可用的高层组件库。

## 验收
背景移动时折射应动态变化；低端设备/系统 Reduce Motion 有降级；触摸不拦截相册拖拽，边缘没有黑框；完成设备实测后才可标记 verified。