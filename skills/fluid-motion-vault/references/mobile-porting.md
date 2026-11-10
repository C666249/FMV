# 移动端移植规则（Mobile Porting Rules）

核心原则：**移植行为（Behavior），不要机械翻译 Web 实现细节。**

## 必须保留（Preserve）

- 状态图（State Graph）和触发条件（Trigger）
- 对象身份（Object Identity）与空间关系
- 时间性格：springy / inertial / restrained / elastic
- 动画被打断或重定向的方式（Interrupt / Retarget）
- 语义反馈与 Accessibility

## Web 机制到 Native 的替换（Replace Browser-only Mechanisms）

- `motion/react` → 原生动画系统，例如 Reanimated / SwiftUI animation / Compose animation / Flutter animations
- `GSAP timeline` → 原生 timeline / sequence / shared values
- `CSS transform/filter` → Native transform / Canvas / Shader / GPU effect
- 动态创建 DOM node → Native view / layer / particle objects
- `ResizeObserver` → layout callback / geometry reader
- `hover` → press / focus / long-press；只有平台真的支持 pointer hover 时才保留 hover

## React Native 推荐组合（Recommended Stack）

- 手势：`react-native-gesture-handler`
- 动画：`react-native-reanimated`
- SVG / Path：`react-native-svg`
- Goo / Metaball / Shader：`@shopify/react-native-skia`

## 性能规则（Performance）

- 高频动效优先 transform + opacity，避免频繁触发布局（Layout）。
- 移动端装饰粒子建议先从 **8–12 个**开始，而不是无脑照搬桌面 15+。
- 避免在大量同时存在的 Layer 上使用昂贵 blur / contrast / shader。
- 支持系统“减少动态效果（Reduced Motion）”。

## 平台迁移思路（Mental Model）

不要问：“这段 CSS 怎么改成 SwiftUI？”

应该问：“这个动效真正表达的状态变化是什么？”

例如 GooeyNav：

`点击新 Tab → 新选中状态立即成立 → 周围粒子向目标凝聚 → 粒子消失 → 只留下稳定选中胶囊`

只要这个行为保持一致，Web、React Native、SwiftUI、Compose、Flutter 的底层技术可以完全不同。


## 新增模式移动端提示（v2.3.0）

- `FMV-MENU-BRANCH-001`：用 SVG/Canvas Path + Disclosure/Accordion 重做，不依赖 DOM offset/ResizeObserver。
- `FMV-FOLDER-FLOAT-001`：移动端以 tap 代替 hover；优先预计算散布 + spring，只有确实需要碰撞时再引入物理引擎。
- `FMV-GAUGE-SLOSH-001`：保留 target/position/velocity 三层状态；液面倾斜由 velocity 驱动，Reduced Motion 下去掉过冲和 tilt。

## 新增模式移动端提示（v2.4.0）

- `FMV-SELECT-JELLY-001`：移动端用每个 Chip 的 `offsetX + scaleX + scaleY` 重做；宽度通过原生 layout callback 测量。新选择发生时从当前动画状态直接 Retarget，不要等上一轮 spring 完成。


## 背景视觉移植（Background Visual Porting）

背景资产与普通 UI Motion 的移植策略不同：

### Particles
- Web 的 OGL/WebGL 仅作为行为参考。
- React Native：优先 Skia / 原生 GPU View；轻量版可用少量 Reanimated 粒子。
- SwiftUI / iOS：优先 Metal/MetalKit 或 Canvas + TimelineView（简化版）。
- Android：OpenGL ES / Vulkan 或 Compose Canvas（简化版）。
- Flutter：CustomPainter / FragmentProgram / Impeller。
- 手机端默认降低粒子数量、DPR 和持续旋转开销。

### Aero Shards
- 属于高成本 GPU Background，不能按 DOM/CSS 组件思路移植。
- iOS：Metal/MetalKit；Android：Vulkan/OpenGL ES；RN：Skia/Native GPU View；Flutter：Fragment Shader/Impeller。
- 先保留 Motion DNA：流场、Shard 群体运动、pointer field、ripple、hold-to-gather、连续 morph。
- Bloom、ASCII、dither、chromatic aberration 属于可降级后处理。
- App 后台、页面离屏、Reduce Motion 或低电量模式下应冻结/降低更新频率。


### Rubber Segment
- React Native：Reanimated + Gesture Handler；优先使用原生 `velocityX` 判断 flick。
- SwiftUI：DragGesture + predictedEndTranslation + spring。
- Compose：VelocityTracker + Animatable/spring。
- Flutter：DragEndDetails.velocity + SpringSimulation。
- 必须保留 Direct Manipulation、Rubber Overdrag、Velocity-aware Release、Interruptibility。


## Todo Disclosure Chevron（v2.7.0）

- **唯一默认几何**：原 Nexa CSS 边框 8×8、2px 双线 Chevron（45°→225°）；跨平台必须保留相同线条、中心 pivot，不要用 `Text` 或字符图标兜底，系统 Vector 若形状不同需自绘 Path。
- 保留 `420ms` 与单次轻微 overshoot 的时间性格；可用支持越界的 cubic curve，或用低幅度 spring 逼近。
- 原 Web `translateY(-2px) → translateY(2px)` 是针对 8×8 边框 Chevron 的光学校正，不要盲目复制到视觉中心已经稳定的系统 Vector。
- 动画必须和 disclosure 内容 reveal 同时开始；快速反向从当前角度直接 Retarget。
- Reduced Motion 下近即时切到几何最终方向；**不得退化成 Unicode 字符、Emoji、文字字形或上下两个 glyph swap**。完整 [Icon Policy](icon-policy.md)。


## Progressive Disclosure Cascade（v2.8.0）

- `FMV-DISCLOSURE-CASCADE-001` 的核心不是 Web `scrollHeight` 或 WAAPI，而是 **Measured Drawer + Capped Stagger + Reverse Collapse + Live Retarget**。
- 父容器必须从当前动画高度改目标，不能在快速反向时重置到 0/满高。
- 展开子项正序、收起子项逆序；总 stagger 有上限，长列表要压缩 step 或只动画可见的少量行。
- Web 源的子项 DNA：展开 `245ms cubic-bezier(.18,.86,.25,1)`、首项延迟 `58ms`、单步最多 `42ms`、总 stagger `180ms`；收起 `175ms cubic-bezier(.36,0,.70,.34)`、单步最多 `32ms`、总 stagger `120ms`。
- Native 端可用 Layout/Animatable/shared value/AnimationController 重做；不要机械复制 `getBoundingClientRect()`、`scrollHeight` 或 `Element.animate()`。
- 与 `FMV-DISCLOSURE-TODO-001` 组合时箭头和抽屉同拍启动。


## Lattice Loader（v2.9.0）

- React Native：普通 View Grid + Reanimated 即可，不需要 GPU。
- 每个 Cell 根据 Pattern Phase 设置 Delay；避免每帧 React State 更新。
- Done/Error 继续复用同一 Grid，通过 opacity map 切换图案。
- Timer 应低频更新并使用 tabular digits。
- Reduced Motion 下统一为慢速呼吸，不做高频追逐和明显 Scale Morph。


## FlowLedger 2.1.14 原生动效（v3.1.0）
- Android View 首选现成的 `ElasticSegmentBar`、`LedgerSwipeRow`、`LedgerDeleteFlight`、`LedgerListReflow` Kotlin 原版实现，不要为 Compose/Flutter 直接粘贴 Java View 调用。
- `FMV-GESTURE-LEDGER-SWIPE-001`：dp 阈值与以 **finger travel** 为单位的卡片阻力分开。Compose 可用 `pointerInput`/`Animatable`，小心纵向滚动手势；触觉通过 `LocalHapticFeedback` 而非 JS vibrate。
- `FMV-CARD-LEDGER-FLIGHT-001`：在可溢出容器/overlay 创建快照，不能把 ListView 行缩小成 0 或暴露红底。Canvas Bitmap 需要释放，飞出完成回调幂等。
- `FMV-LIST-LEDGER-REFLOW-001`：新旧布局以稳定 ID 配对；RecyclerView/Compose 应使用自身的 ItemAnimator / `animateItem` 或共享坐标原理重做，避免重复位移动画。
- 开启 Android `ValueAnimator.areAnimatorsEnabled()` 与 Reduced Motion 降级；没有 Android 真机测试不得宣称 haptic/60fps/最终手感已验证。
