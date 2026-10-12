# 背景视觉库（Background Visuals）

这里存放的是**持续存在于页面/场景背后的视觉系统**，而不是按钮、Tab、状态标记之类的 UI 状态动效。

## 与 Motion 的区别

- `references/motion/`：控件、状态、导航、卡片、数字、菜单等对象的状态变化（State Change）。
- `references/backgrounds/`：粒子场、GPU 场景、环境动画、氛围视觉等持续背景（Ambient Visual System）。

背景可以响应指针/触摸，但它的第一职责仍然是**营造环境，不应抢占主 UI 的交互语义**。

## 通用规则

1. 背景层不能遮挡或劫持前景按钮、输入框、链接。
2. 默认优先 `pointer-events: none`；只有明确需要互动时才开放输入，并避开前景可交互控件。
3. 必须考虑 `prefers-reduced-motion` / Reduce Motion。
4. 必须有性能预算：粒子数量、DPR、后处理、帧率、后台/不可见时暂停。
5. 移动端不要机械照搬 WebGL/WebGPU 代码，先读 `../mobile-porting.md`。
