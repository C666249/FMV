# FMV-NAV-GOOEY-001 · 胶质导航凝聚（Gooey Selection Burst）

## 效果（Effect）

用户选择新的导航项 / Tab / Pill 后，新目标不是简单“亮起来”，而是产生一段液态凝聚反馈：目标选中胶囊出现，同时若干小粒子从外围向目标附近运动、膨胀、收缩，并在视觉上与目标胶囊融合，最终只留下稳定的选中状态。

## 动效 DNA（Motion DNA）

- **状态先更新，粒子后反馈**：选中状态（Selection State）应立即成立，粒子只是次级反馈。
- 粒子从目标周围的外圈分布开始，向内运动。
- 运动过程中可以短暂放大（Swell），接近目标后再收缩消失。
- Web 版常用 `blur + high contrast + compositing` 制造 metaball / gooey 粘连，但这不是动效本体；真正的语义是“粒子向新选中项凝聚”。
- 参考默认值：基础动画约 `600ms`；粒子约 `15` 个；外/内半径约 `90 / 10px`；时间随机量约 `300ms`。

## 触发词（Trigger Phrases）

“液态导航”、“气泡导航”、“胶质 Tab”、“选中项像液体凝聚”、“gooey tab”、“liquid selected pill”、“GooeyNav”。

## 适合（Use When）

品牌化 Tab、模式选择、轻量主导航、音乐/创意类产品导航。

## 不适合（Avoid When）

高频密集操作、严肃数据后台、粒子会遮挡重要内容、低端设备同时存在大量粒子动画的场景。

## 移动端（Mobile）

如果需要接近 Web 的真实 goo / metaball：优先 GPU Canvas / Shader。

- React Native：`@shopify/react-native-skia`
- SwiftUI：`Canvas` 或 Metal-backed effect
- Compose：graphics layer / shader
- Flutter：`CustomPainter / FragmentShader`

轻量降级方案：把粒子数量从约 15 降到 **8–12 个**，只用普通圆形粒子 + spring scale + opacity，不做 metaball filter。


## 来源（Source）

React Bits · Gooey Nav  
https://www.reactbits.dev/c/components/gooey-nav

说明：该条目已经存在于 Vault，本次不是新增一个重复模式，而是补充/更新其明确来源地址与源码参考。
