# FMV-SEG-RUBBER-001 · 橡胶惯性分段选择器（Rubber Momentum Segment）

## 分类（Category）
UI Motion / Segmented Control / Direct Manipulation / Momentum

## 效果（Effect）
一个带“橡胶质感”高亮 Thumb 的分段选择器。

点击其他分段时，高亮 Thumb 不会普通平移，而是先沿移动方向被拉长（Stretch / Dilate），跨过槽位间距，再在目标槽位压缩（Squash）并回弹到正常形状。

如果允许拖拽，用户可以直接抓住高亮 Thumb：
- 拖动时 1:1 跟手；
- 超出左右边界后进入 Rubber Overdrag，越拉阻力越大；
- 松手时结合当前位置和释放速度决定最终槽位；
- 快速 Flick 可以推进到相邻槽位；
- 落点后保留 Momentum Spring，再做轻微 Squash / Relax。

## Motion DNA
1. **Shared Thumb Identity**：始终是同一个高亮 Thumb 在槽位之间移动。
2. **Directional Stretch**：Leading Edge 先到，Trailing Edge 稍晚跟进，形成方向性拉伸。
3. **Landing Squash**：落点略微压缩，再快速 Relax。
4. **Direct Manipulation**：拖拽时停止旧动画，Thumb 与指针直接绑定。
5. **Rubber Overdrag**：越界采用递减增益，越拉越难。
6. **Velocity-aware Release**：目标槽位由位置 + 释放速度共同决定。
7. **Interruptibility**：新的点击/拖动应立即接管当前动画。
8. **Reduced Motion**：直接跳到目标槽，禁用惯性和形变。

## 参考参数（Reference Parameters）
- `DILATE = 0.19s`
- `HANDOFF = 0.15s`
- `FLICK = 110 px/s`
- `MAX_VELOCITY = 2000`
- `DEADZONE = 4px`
- `SLOP = 10px`
- `RUBBER = 0.55`
- `stretch = 100`
- `squash = 3`
- `speed = 1`
- `glide = 75`
- `draggable = true`

## 触发词（Trigger Phrases）
“Rubber Segment”、“橡胶分段选择器”、“高亮块拉长再吸附”、“segmented control 带弹性”、“Tab 高亮可以拖”、“选择条可以甩动”、“滑块越界有橡皮筋”、“用 FMV-SEG-RUBBER-001”、“flick between slots”。

## 适用场景
- 多档位模式切换
- 播放器音质/循环模式/视图模式
- 相机模式切换
- 小规模 2–5 项 Segmented Control
- 需要直接操控感的 Tab / Filter

## 不适合
- 项目很多、需要滚动的 Tabs
- 连续数值 Slider
- Loading / Progress
- 不适合误触 Flick 的高风险操作

## 移动端移植（Mobile Port）
### React Native
推荐 `react-native-reanimated` + `react-native-gesture-handler`：
- `edgeL / edgeR` → SharedValue
- pointer history → Pan Gesture 的 `velocityX`
- Rubber Overdrag → 非线性 resistance
- Release → projected target slot + `withSpring()`

### SwiftUI
`DragGesture` + `predictedEndTranslation` + spring。

### Android Compose
`VelocityTracker` + `Animatable` / spring。

### Flutter
`DragEndDetails.velocity` + `SpringSimulation`。

## 验收标准（Acceptance）
- 点击远处槽位时有“先拉长再收回”的方向感。
- 拖拽时 Thumb 与手指直接绑定。
- 越界有渐进阻力。
- Flick 能基于速度跨槽，慢拖吸附最近槽。
- 落点轻微 Squash，最终精确对齐。
- 新输入可打断旧动画。
- Reduced Motion 下禁用惯性与形变。

## 来源（Source）
React Bits · Rubber Segment  
https://www.reactbits.dev/micro/rubber-segment


## FlowLedger 原生点击型变体（v3.1）
FlowLedger v2.1.14 `ElasticSegmentBar.kt` 使用同一个 thumb 的 `420ms` 方向性伸缩，但只支持**点击**选择，没有 React Bits 参考实现的拖拽、速度 Flick 与 Rubber Overdrag。针对底部三 Tab 复用原生 Kotlin 时，优先参照 [`FMV-NAV-LEDGER-TAB-001`](ledger-elastic-tab.md) 的具体数值，不能把上面的拖拽参数误认成原版 FlowLedger 参数。
