# FMV-MATERIAL-LUNAXY-GLASS-001 · Lunaxy PC 薄边液态玻璃 v1

这是用户确认的 Lunaxy PC 玻璃案例。主页播放条和详情迷你条使用同一套折射和预设，轮流取样应用内星河。Lunaxy 1.2.0 的高光为 44%、边缘宽度为 13px。1.3.0 起分别收窄到 14% 和 6px，厚度由 12px 降为 10px，染色保留 28%。当前预设还包含折射系数 1.40、色散增益 1.0×。透明感来自屏幕空间折射和 RGB 分离，薄边主要由边缘宽度和高光控制。

## 直接复用

复制 [渲染模块](../../../../packages/web/lunaxy-glass-pass.mjs) 和 [生产着色器与预设](../../../../packages/web/lunaxy-glass-material.mjs)，并传入已有的 Three.js **0.160.1** 实例和渲染器。 [可运行示例](../../../../examples/lunaxy-pc-reuse-v1/index.html) · [Lunaxy MIT 许可](../../../../packages/web/lunaxy-pc-MIT.txt)

```js
import * as THREE from 'three';
import { createLunaxyGlassPass } from './lunaxy-glass-pass.mjs';

const glass = createLunaxyGlassPass(THREE, renderer);
glass.setParameters({ highlight: 0.14, rimWidth: 6 });

// 放在自己的渲染循环里。先画背景，随后在同一帧画玻璃。
renderer.render(background, camera);
const applied = glass.draw(player.getBoundingClientRect());
player.toggleAttribute('data-glass-active', applied);

// 宿主组件卸载时调用 glass.dispose()。
```

- 使用默认帧缓冲、完整画布视口，并关闭 scissor。目标 DOM 矩形必须落在画布内。模块按设备像素比定位和采样，会恢复调用前的视口及清屏配置。
- DOM 层继续承载文字、按钮和焦点。先给面板配置半透明底色，`draw()` 返回 true 后再将底色透明化。自定义壁纸、WebGL 不可用、上下文丢失或绘制失败时由宿主显示半透明底色。运行中的参数通过 `setParameters()` 更新，省略字段使用默认值。
- 只在面板可见时绘制。复用已有渲染器，每帧用 `FramebufferTexture` 复制当前面板的背景区域，无需 Canvas2D 读回。Lunaxy 的悬浮交互、参数持久化和 180ms 延后启用逻辑可按宿主需求接入。
- 适用于 Electron 或 Web 画布里的背景。系统窗口背后和原生 Android/iOS 的材质需要各自的取样接口。

## 来源与反链

- 生产来源 Lunaxy PC 1.4.5。 [原版着色器](https://github.com/C666249/LunaxyMusic/blob/380ee55b046e1fff9e4233ea3c20ef774516a70e/desktop-pc/renderer/glass-material.mjs) · [原版渲染接法](https://github.com/C666249/LunaxyMusic/blob/380ee55b046e1fff9e4233ea3c20ef774516a70e/desktop-pc/renderer/mini-glass.mjs) · [项目反链](https://github.com/C666249/LunaxyMusic/blob/workbuddy/desktop-pc-v1/desktop-pc/README.md#fmv-组件复用)
- Lume Desktop 提供轮廓和亮边的视觉参考，Liquid Glass Studio 提供更广泛的边缘遮罩、法线和独立参数参考。这里的着色器来自 Lunaxy 的应用内实现。 [FMV Lume 材质与上游来源](../../../../skills/fluid-motion-vault/references/motion/lume-liquid-glass.md)

验证范围为 Windows Electron 浏览器的 1280/360 CSS 像素宽度、同上下文着色、参数实时调整及恢复默认。示例使用锁定的 Three.js 0.160.1，验证时从本地提供相同版本。示例状态为 `extracted-beta`。
