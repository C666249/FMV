# FMV-BG-AERO-SHARDS-001 · 气动金属碎片流（Aero Shards Wind Sculpture）

## 分类（Category）
Background / GPU Visual / Procedural / Interactive Ambient

## 效果（Effect）
GPU 驱动的“折叠金属/箔片碎片风雕”背景。大量小型折面 Shards 沿可配置路径持续流动，可在 `stream / vortex / ribbon` 等流场之间变形，并支持 `pearl / chrome / satin` 材质。

它不只是一个循环视频：指针可以对碎片产生 repel / attract 场；点击可触发向外传播的 ripple；长按可把远处碎片逐步 gather 到指针附近，再释放回流。

## Motion DNA
- 这是一个持续运行的环境场（Ambient Field），不是单个 UI 对象动画。
- 每个 shard 有独立 phase / lane / depth / scale，沿同一流场形成有秩序但不机械的群体运动。
- 流场切换必须连续 morph，不应瞬间重排。
- 指针影响使用平滑场（field）而非刚性碰撞。
- Click Ripple 可叠加，多次点击不应重置已经在传播的波。
- Hold-to-Gather 应延迟启动：短点击仍是 ripple，长按才开始聚拢。
- 材质与光照属于视觉层；交互语义不能依赖 bloom / glow 才能被理解。
- 需要自适应质量和可见性调度，避免背景长期满负载运行。

## 核心维度（Core Axes）
- Placement：`right / left / center / full`
- Flow：`stream / vortex / ribbon`
- Material：`pearl / chrome / satin`
- Interaction：`none / repel / attract`
- Stylization：`none / dither / ascii`
- Post：bloom / grain / chromatic aberration
- Quality：low / medium / high + runtime degradation

## 典型参数
`backgroundColor, shardColor, accentColor, placement, flow, material, detail, effect, scale, spread, depth, speed, spin, interaction, density, shardSize, stretch, turbulence, glow, bloom, grain, chromaticAberration, interactionRadius, interactionStrength, rippleIntensity, holdToGather`

## 触发词（Trigger Phrases）
“Aero Shards”、“金属碎片背景”、“GPU 风雕”、“漂浮箔片”、“碎片流场”、“stream/vortex/ribbon 背景”、“互动科技背景”、“用 FMV-BG-AERO-SHARDS-001”。

## 适用场景
- 高级产品 Hero
- 音乐/创意产品动态背景
- 科技品牌视觉
- 全屏 Landing / Splash
- 需要轻量 pointer interaction 的沉浸背景

## 不适合
- 普通列表 Cell
- 电量/进度等功能性状态反馈
- 低端移动设备直接照搬 high preset
- 背景需要覆盖大量输入控件但没有 pointer pass-through 规则的页面

## Web 实现参考
- React
- `vgpu`
- WebGPU / WGSL
- 多 Render Pass
- Bloom / Blur / Dither / ASCII 后处理
- IntersectionObserver + ResizeObserver + 自适应运行时质量

## 移动端
这是高成本背景，不应该把 WebGPU 代码直接移植到 RN：
- iOS：Metal / MetalKit 或成熟 GPU 框架
- Android：Vulkan / OpenGL ES
- React Native：Skia / 原生 GPU View / 平台模块
- Flutter：Fragment Shader / Impeller 可行时优先
- 移动端默认减少 shard count、关闭或减弱 bloom / chromatic aberration / ASCII，降低 DPR
- App 进入后台、页面离屏或 Reduce Motion 时必须暂停/冻结

## 来源（Source）
React Bits · Aero Shards  
https://www.reactbits.dev/backgrounds/aero-shards
