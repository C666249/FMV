# FMV-SELECT-JELLY-001 · 果冻推挤单选（Jelly Barge Radio）

## 效果（Effect）

一组横向排列的 Radio / Chip 中，用户选择某一项时，**被选中的 Chip 先在宽度方向更明显地膨胀，再在高度方向跟进形成果冻感（Jelly）**；与此同时，左右邻项被向外推开，距离越远的项目响应越晚、弹性越弱，因此整排控件看起来像有一股“力”从选中项向两侧传播。

它不是普通 Segmented Control 的“高亮背景滑过去”，而是让**每个 Chip 自己保持对象身份（Object Identity）**，通过 `translateX + scaleX + scaleY` 改变空间关系。

## 动效 DNA（Motion DNA）

- **选中项膨胀（Swell）**：默认参考 `swell = 0.2`，即选中项目标缩放约 `1.2x`。
- **邻项收缩（Shrink）**：未选项可轻微缩小，默认参考 `shrink = 0.05`，即约 `0.95x`。
- **邻项让位（Barge）**：左右项目按方向被推开；基础推力由“选中项宽度 × swell / 2 + barge”决定，默认 `barge = 6px`。
- **传播错峰（Travelling Stagger）**：离选中项越远，延迟越大；默认参考 `stagger = 22ms / step`。
- **横纵双 Spring 不同步**：`scaleX` 和 `scaleY` 不用完全相同的 spring。横向可以更快、更有 bounce；纵向稍后约 `50ms × jelly` 跟进，形成“先宽后高”的果冻质感。
- **距离衰减（Distance Falloff）**：离目标越远，spring stiffness 逐步降低，让波动向外传播时自然减弱。
- **可打断（Interruptible）**：如果用户在上一次动画尚未结束时又选择另一项，应取消额外 stagger，直接从当前动画状态重新定向（Retarget）。
- **RTL 兼容**：推挤方向应尊重布局方向，不要把左右方向写死。

## 参考参数（Reference Parameters）

- `swell: 0.2`
- `barge: 6`
- `shrink: 0.05`
- `jelly: 1`
- `bounce: 0.25`
- `stagger: 22ms`
- `stiffness: 580`

这些不是必须逐字复制的常量，而是描述默认“性格”的参考。

## 触发词（Trigger Phrases）

“JellyRadio”、“果冻单选”、“果冻胶囊”、“选中项膨胀”、“邻项让位”、“选中一项把旁边挤开”、“胶囊推挤”、“segmented control with jelly”、“spring radio chips”、“jelly selection”。

## 适合（Use When）

音效强度、画质档位、模式选择、密度/级别选择、创意工具参数档位、音乐/视觉类 App 的局部模式切换。

## 不适合（Avoid When）

- 选项非常多、需要水平滚动的超长列表。
- 选项文本长度差异巨大，膨胀会明显破坏布局。
- 需要非常稳定、严肃的数据录入界面。
- 多选（Multi-select）场景；该模式语义是单选 Radio。

## 可访问性（Accessibility）

- Web 端保持 `radiogroup / radio / aria-checked` 语义。
- 键盘至少支持方向键、Home/End、Space/Enter。
- Disabled 项跳过导航。
- Reduced Motion 下不执行 spring 波动，直接跳到目标几何状态；按压缩放也可关闭。

## 移动端（Mobile）

移动端不要复制 `ResizeObserver` 或 DOM 测量方式，保留行为即可。

- React Native：`Reanimated SharedValue + withSpring`；Chip 宽度通过 `onLayout` 测量。
- SwiftUI：每个 Chip 保存 `offset + scaleX/scaleY` 状态，使用独立 spring；通过 Geometry/PreferenceKey 获得宽度。
- Jetpack Compose：`Animatable / animateFloatAsState` 驱动 offset 与 scale；宽度通过 Layout/coordinates 获取。
- Flutter：`AnimationController / SpringSimulation`，使用 `Transform.translate + Transform.scale`。

核心是：**Selected Chip 膨胀 → 邻项让位 → 距离错峰传播 → 新输入从当前状态直接 Retarget。**

## 来源（Source）

- React Bits：Jelly Radio
- 官方网址：https://www.reactbits.dev/micro/jelly-radio
- Web 参考实现：React + `motion/react` + CSS


## 子分支：GlassMatch 玻璃凝片果冻 Tab

- **FMV-TAB-GLASS-GEL-001**：[玻璃凝片果冻 Tab](glassmatch-glass-gel-tab.md)。一枚共享玻璃高亮片滑行，途中非对称圆角形变、细微柔化；SVG 图标微抬；内容页微滑入。
- **与本基础模式的边界**：此分支当前没有真实邻项物理推挤 / 距离衰减，不应把它错误地标为 `FMV-SELECT-JELLY-001` 的完全同构实现。它是 Jelly 视觉家族的**共享 Thumb 底栏变体**。
