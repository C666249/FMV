# FMV-BG-PARTICLES-001 · 三维漂浮粒子场（Interactive 3D Particle Field）

## 分类（Category）
Background / Ambient / Particle Field

## 效果（Effect）
一个使用 OGL + WebGL Point Sprites 绘制的三维粒子背景。粒子随机分布在三维球状体积中，并通过每粒子独立随机参数产生缓慢的正弦漂移；整个粒子云还可以做轻微三轴旋转。

可选开启 Hover/Pointer Parallax：指针移动时，整个粒子场相对指针产生反向位移，形成空间视差。

## Motion DNA
- 粒子不是 2D DOM 小圆点，而是一个三维点云（3D Point Cloud）。
- 初始位置应填充一个体积，而不是只分布在屏幕平面。
- 每个粒子拥有独立 phase / speed / size randomness，避免整齐同步。
- 环境运动应慢、连续、低注意力，不抢前景内容。
- 可增加整体缓慢 rotation，强化空间深度。
- Pointer interaction 应是弱视差（subtle parallax），不能像 UI 拖拽一样 1:1 跟手。
- Alpha 模式下粒子边缘使用 smooth falloff；非 Alpha 模式可使用硬圆形 discard。

## 关键参数（Reference Parameters）
- `particleCount = 200`
- `particleSpread = 10`
- `speed = 0.1`
- `moveParticlesOnHover = false`
- `particleHoverFactor = 1`
- `alphaParticles = false`
- `particleBaseSize = 100`
- `sizeRandomness = 1`
- `cameraDistance = 20`
- `disableRotation = false`
- `pixelRatio = 1`

这些值是原 Web 实现的参考起点，不要求跨平台照抄。

## 触发词（Trigger Phrases）
“粒子背景”、“星空粒子”、“漂浮粒子”、“3D particle background”、“ambient particle field”、“鼠标移动粒子视差”、“用 Particles 背景”。

## 适用场景
- 音乐播放器星空/氛围背景
- Hero / Landing Page
- 登录页、启动页
- 科技感、宇宙感、生成式产品背景

## 不适合
- 需要精确表达业务状态的控件
- 高密度信息列表的每个 Cell 内都常驻
- 低端设备上高 DPR + 大量粒子全开

## Web 实现参考
- React
- `ogl`
- WebGL / GLSL
- `requestAnimationFrame`

## 移动端
React Native 不应直接复制 OGL DOM Canvas：
- 优先：Skia / OpenGL / Metal-backed renderer
- 简化版：Reanimated + 少量绝对定位粒子
- Android/iOS 原生：GPU particle emitter / Metal / OpenGL ES / Vulkan 封装
- 手机端建议降低粒子数与 DPR，并在后台/不可见时暂停

## 来源（Source）
React Bits · Particles  
https://www.reactbits.dev/backgrounds/particles
