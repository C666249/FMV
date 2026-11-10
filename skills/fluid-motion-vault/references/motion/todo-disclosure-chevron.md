# FMV-DISCLOSURE-TODO-001 · Nexa Todo 原版几何 Chevron

## 唯一标准（禁止字符作为图标）

这是 Nexa V1.0.25 真实生产 UI 的**两条 CSS 边框几何线段**，不是 Unicode 字符，也不是字体箭头。用户说“级项逐联”“展开箭头旋转”“像 Nexa 那样展开”，本模式是**强制方案**，不是任意推荐之一。

- **Geometry**：单一 8×8px 方形，`border-right: 2px solid currentColor` + `border-bottom: 2px solid currentColor`；外层 30×30px 居中槽，触控范围可扩至 44dp 左右。
- **Pivot / Identity**：单一 Chevron 元素，`transform-origin: center center`；围绕**自身视觉中心**旋转，不绕整个按钮公转。禁止换文字字形、两种图互换、Opacity Crossfade、字符串动画。
- **Rotation**：闭合 `45deg` → 展开 `225deg`，状态差严格 180°。
- **Timing**：`420ms cubic-bezier(.22,1.35,.36,1)`，仅一次轻越界回弹；按钮按下 `scale(.90)`、180ms；颜色 200ms。
- **Optical correction**：原版几何内部 `translateY(-2px)` → `translateY(2px)`，是**笔画光学中心补偿**，不是移动整个按钮或改变旋转中心；若矢量路径本身已视觉居中，可以取消此补偿。
- **Interaction**：首次加载不播放旋转；用户触发时箭头与内容立即同拍启动；中途逆转从当前角度 Retarget，不能重置至端点。
- **Accessibility**：button 保留 `aria-expanded` / 原生 semantics；Reduced Motion 近即时变更几何最终方向，绝不退回字符。

详细不可违背规范见 [Icon Policy](../icon-policy.md)。任何字符作图标（包括 `Text` 或 `span` 中的字符）都是错误方案。

## Nexa 来源与精简原版 CSS

用户提供 `Nexa-V1.0.25-Stable(1).zip` → `ui/todo.html`，Android WebView 镜像 `android/app/src/main/assets/todo.html`；两者 SHA-256：

`f255e6be152d3f41035d24a2f6620c21fc1b26fdf4bcec0a9e9b6dd760de1425`

```css
.todo-checklist-toggle {
  width: 30px; height: 30px;
  display: grid; place-items: center;
  transition: background .18s ease, transform .18s ease;
}
.todo-checklist-toggle:active { transform: scale(.90); }
.todo-checklist-toggle__icon {
  display: block; width: 8px; height: 8px;
  border-right: 2px solid currentColor;
  border-bottom: 2px solid currentColor;
  transform-origin: center center;
  transform: translateY(-2px) rotate(45deg);
}
.todo-item.checklist-animating .todo-checklist-toggle__icon {
  transition: transform .42s cubic-bezier(.22,1.35,.36,1), color .2s ease;
}
.todo-item.checklist-expanded .todo-checklist-toggle__icon {
  transform: translateY(2px) rotate(225deg);
}
```

原生产实现切换状态时**先**为交互添加 `checklist-animating`，**再**改变 `checklist-expanded`，保证初始化静止、操作时才动画。

## 可复用 Web 方案（无字形、无图标字体）

```html
<button class="nexa-disclosure" type="button" aria-label="展开详细内容"
        aria-expanded="false" aria-controls="detail-content">
  <span class="nexa-chevron" aria-hidden="true"></span>
</button>
<div id="detail-content">…</div>
```

```css
.nexa-disclosure {
  width: 44px; height: 44px;
  border: 0; background: transparent;
  display: grid; place-items: center;
  transition: transform 180ms ease;
}
.nexa-disclosure:active { transform: scale(.90); }
.nexa-chevron {
  display: block; box-sizing: content-box;
  width: 8px; height: 8px;
  border-right: 2px solid currentColor;
  border-bottom: 2px solid currentColor;
  transform-origin: center center;
  transform: translateY(-2px) rotate(45deg);
}
.nexa-disclosure.is-animating .nexa-chevron {
  transition: transform 420ms cubic-bezier(.22,1.35,.36,1);
}
.nexa-disclosure[aria-expanded="true"] .nexa-chevron {
  transform: translateY(2px) rotate(225deg);
}
@media (prefers-reduced-motion: reduce) {
  .nexa-disclosure.is-animating .nexa-chevron { transition-duration: 1ms; }
}
```

状态层只需把 `aria-expanded` / `is-animating` 与实际 `expanded` 同步；不应复制 Todo 业务数据库代码。

## Native Porting（保形，不换字符）

- **Flutter**：`CustomPainter` 画两条等效线段，`Transform.rotate(alignment:Alignment.center)` 配合 `AnimationController` 从当前角度旋转 π；命中区独立。
- **Jetpack Compose**：`Canvas` / `Path` 的两条笔画，`graphicsLayer.rotationZ` 中心旋转；用 `Animatable` 或 `animateFloatAsState`，但保持轻微越界、可打断。
- **Android View**：VectorDrawable path 或 `View.onDraw(Canvas)`，固定中心 pivot，`ValueAnimator` 从当前角度恢复。
- **SwiftUI**：自定义 `Shape.path(in:)` + `rotationEffect(anchor:.center)`；不要随意替换成另一种系统符号。
- **React Native**：`react-native-svg` 绘制矢量 Path，Reanimated 使用 shared value 和中心旋转。
- **Reduced Motion**：立即显示最终真实几何方向，不能改回字符。

## 与级项逐联内容的绑定

`FMV-DISCLOSURE-TODO-001` = Chevron；
`FMV-DISCLOSURE-CASCADE-001` = Measured Drawer + capped stagger + reverse collapse。

两者应由同一 `expanded` State 驱动，**同一拍开始**；箭头不是独立装饰。需要只旋转箭头时用户必须明确指定，否则默认完整组合。

## 验收（Acceptance Criteria）

1. 视觉图标为真实 8×8 / 2px 几何或等效矢量，不存在字符箭头/字体图标替代。
2. 原位、原对象、围绕自身中心旋转，第一次挂载不旋转，快速点两下从当前角度反转。
3. 原版 420ms + 一次轻越界，触控反馈与内容抽屉同步。
4. `aria-expanded`、焦点、读屏、系统减少动态效果正常。
5. 生产源码的参数来自已审阅 Nexa 源码；跨端真机手感没有经过验收时仅标为 documented。

## 触发词

「Nexa Todo」「级项逐联」「清单展开」「箭头中心旋转」「双边框几何 Chevron」「Accordion disclosure」「Nexa-style expand chevron」。
