# FMV-CARD-SWAP-001 · 弹性卡片栈轮换（Elastic Card Deck Swap）

## 效果（Effect）

一个有 3D 深度感的卡片栈持续轮换空间顺序：最前面的卡片先向下退出；后面的卡片以略带错峰（Stagger）的方式依次向前补位；原来的前卡随后回到最深层卡位。

视觉重点不是“换了一张卡”，而是**同一批卡片在空间中的顺序发生了变化**。

## 动效 DNA（Motion DNA）

- 保持每一张卡片的对象身份（Object Identity），不要通过替换内容伪装轮换。
- 每个卡位（Slot）通常包含：`x`、`y`、`z / depth`、`z-index`，以及可选 `skew / rotation / scale`。
- 前卡退出和后卡晋升应该有时间重叠（Overlap），否则会像三个动作排队执行，失去连续性。
- Elastic 模式允许 spring / overshoot；克制模式可以使用 smooth ease-in-out。
- 自动轮换可以用计时器，但用户直接操作卡组时，应暂停、打断或重定向自动时间线。

## 触发词（Trigger Phrases）

“卡片堆叠轮换”、“弹性卡片栈”、“前卡飞走后回到底层”、“3D card deck”、“front card exits and returns to back”、“CardSwap”。

## 适合（Use When）

产品卖点展示、专辑/作品卡组、推荐内容、视觉型 Hero、需要明显空间层级的轮播。

## 不适合（Avoid When）

普通信息列表、必须快速扫描大量数据、卡片内容差异很小但动画成本很高的场景。

## 移动端（Mobile）

给每张卡保存一个 `slotIndex`，再根据卡位计算 translation、scale/depth、rotation/skew 与 z-order：

- React Native：Reanimated `SharedValue + withSpring / sequence`
- SwiftUI：`offset / scale / rotation3DEffect + spring`
- Compose：`Animatable / updateTransition`
- Flutter：`AnimationController + Transform`

不需要 GSAP。移动端还可以增强为**手指拖拽前卡 → 根据位移/速度决定是否换卡**，这比纯自动播放更符合直接操控（Direct Manipulation）。
