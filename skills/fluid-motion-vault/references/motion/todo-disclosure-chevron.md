# FMV-DISCLOSURE-TODO-001 · Todo 弹性展开箭头（Todo Disclosure Chevron）

## 效果（Effect）

Nexa Todo 的清单展开按钮不是“换一个向上的箭头”，而是让**同一个几何 Chevron 保持对象身份（Object Identity）**：收起时朝下，展开时围绕自身中心连续转过 180° 朝上；旋转末段带一次很轻的弹性越界再收住，同时箭头做极小的纵向光学校正，因此看起来像一个有重量、被内容抽屉带动的真实控件，而不是机械翻面。

这是 Vault 中标准的 **Disclosure / Accordion / Checklist 展开箭头**模式。除非产品已经有更强且一致的展开约定，否则以后遇到普通展开/收起箭头优先匹配本模式。

若用户描述的是“展开后下面的清单一项项出来/收回”，还必须读取并组合 `FMV-DISCLOSURE-CASCADE-001`。完整 Nexa Todo 展开 = 箭头旋转 + Measured Drawer + 子项 Cascade。

## 源码蒸馏（Source Distillation）

来源：用户提供的 `Nexa-V1.0.25-Stable(1).zip`，生产文件 `ui/todo.html`；同一文件镜像到 `android/app/src/main/assets/todo.html`。两份文件 SHA-256 均为：

`f255e6be152d3f41035d24a2f6620c21fc1b26fdf4bcec0a9e9b6dd760de1425`

与箭头本身直接相关的生产代码 DNA：

```css
.todo-checklist-toggle {
  width: 30px;
  height: 30px;
  display: grid;
  place-items: center;
  transition: background .18s ease, transform .18s ease;
}
.todo-checklist-toggle:active {
  transform: scale(.90);
}

.todo-checklist-toggle__icon {
  width: 8px;
  height: 8px;
  display: block;
  border-right: 2px solid currentColor;
  border-bottom: 2px solid currentColor;
  transform: translateY(-2px) rotate(45deg);
}

.todo-item.checklist-animating .todo-checklist-toggle__icon {
  transition:
    transform .42s cubic-bezier(.22, 1.35, .36, 1),
    color .2s ease;
}

.todo-item.checklist-expanded .todo-checklist-toggle__icon {
  transform: translateY(2px) rotate(225deg);
}
```

对应状态切换的关键顺序是：**先进入 animating 状态，再切 expanded 状态**。这样初始渲染不会无故播放一遍，而用户触发时才启用 transition；动画进行中反向切换时，浏览器会从当前插值角度继续 Retarget。

```js
const expanding = !todo.checklistExpanded;
todo.checklistExpanded = expanding;

row.classList.add('checklist-animating');
row.classList.toggle('checklist-expanded', expanding);
button.setAttribute('aria-expanded', expanding ? 'true' : 'false');
```

原生产实现还让内容抽屉从**当前实际高度**开始重定向，并根据子项数动态计算展开/收起时长；因此箭头和内容不是两个互不相干的动画。箭头立即开始转动，内容高度同时释放/收回，快速反向时都从当前 presentation state 继续。

## Motion DNA

- **Same Object**：只使用一个 Chevron；禁止 down/up 两张图互换、Crossfade、Path Morph。
- **Rotation**：几何上始终是 180° 状态差。原 CSS 边框箭头为 `45deg → 225deg`；若使用原生 `ChevronDown/ExpandMore` Vector，则等价为 `0° → 180°`。
- **Timing**：`420ms`。
- **Curve**：`cubic-bezier(.22, 1.35, .36, 1)`；末段允许一次轻微 overshoot，但不能变成多次弹跳或果冻摆动。
- **Optical Y correction**：原实现 `translateY(-2px) → translateY(2px)`，补偿 8×8 边框 Chevron 翻转后的视觉中心。使用光学中心已经稳定的系统 Vector 时可缩小或取消该位移。
- **Press feedback**：容器按压 `scale(.90)`，约 `180ms`；这是触点反馈，不是展开状态本身的缩放。
- **Color**：原实现展开后切到强调色，约 `200ms ease`。颜色只能作为辅助，不能承担唯一状态含义。
- **Sync**：箭头旋转与内容 reveal/collapse 同时开始；内容动画可以更长或按高度自适应，但不能先展开完再转箭头。
- **Interrupt / Retarget**：快速连点必须从当前角度和当前内容高度反向，不等待上一轮结束、不先跳回端点。
- **Mount discipline**：首次加载只呈现当前状态，不自动播放 disclosure 动画；只在真实用户状态变化时启用过渡。

## 可复用 Web 实现（Distilled Recipe）

下面保留 Nexa 的 Motion DNA，但把业务类名抽掉，适合普通 HTML / React/Vue 的 class 状态模型：

```css
.todo-disclosure {
  inline-size: 30px;
  block-size: 30px;
  display: grid;
  place-items: center;
  border: 0;
  background: transparent;
  transition: transform 180ms ease, background 180ms ease;
}
.todo-disclosure:active { transform: scale(.90); }

.todo-disclosure__chevron {
  inline-size: 8px;
  block-size: 8px;
  border-inline-end: 2px solid currentColor;
  border-block-end: 2px solid currentColor;
  transform: translateY(-2px) rotate(45deg);
}
.todo-disclosure.is-animating .todo-disclosure__chevron {
  transition: transform 420ms cubic-bezier(.22,1.35,.36,1), color 200ms ease;
}
.todo-disclosure[aria-expanded="true"] .todo-disclosure__chevron {
  transform: translateY(2px) rotate(225deg);
}

@media (prefers-reduced-motion: reduce) {
  .todo-disclosure.is-animating .todo-disclosure__chevron {
    transition-duration: 1ms;
  }
}
```

```js
function setDisclosure(button, expanded) {
  button.classList.add('is-animating');
  button.setAttribute('aria-expanded', String(expanded));
  clearTimeout(button.__todoChevronTimer);
  button.__todoChevronTimer = setTimeout(() => {
    button.classList.remove('is-animating');
  }, 500);
}
```

如果项目已有状态管理，不要复制这个 JS；只保留**同一对象 + 420ms overshoot curve + 同步展开 + 可反向**的语义。

## 原生平台映射（Native Porting）

### Jetpack Compose

使用一个 `ExpandMore` / `KeyboardArrowDown` Vector：

```kotlin
val rotation by animateFloatAsState(
    targetValue = if (expanded) 180f else 0f,
    animationSpec = tween(
        durationMillis = 420,
        easing = CubicBezierEasing(0.22f, 1.35f, 0.36f, 1f)
    ),
    label = "todoDisclosureChevron"
)
Icon(
    imageVector = Icons.Rounded.ExpandMore,
    contentDescription = null,
    modifier = Modifier.graphicsLayer { rotationZ = rotation }
)
```

若目标 Compose 版本/自定义 Easing 对 overshoot cubic 支持不理想，用一次低幅度 spring 逼近，**只允许单次轻微越界**。不要用无限/多次 bounce。

### SwiftUI

同一个 `chevron.down`：

```swift
Image(systemName: "chevron.down")
    .rotationEffect(.degrees(expanded ? 180 : 0))
    .animation(
        .timingCurve(0.22, 1.35, 0.36, 1.0, duration: 0.42),
        value: expanded
    )
```

必要时用小幅 spring 逼近，但仍应保持对象身份和 180° 连续旋转。

### React Native / Flutter

使用单一图标的 `rotate` shared value / AnimationController。插值 `0 → 180deg`，420ms，overshoot curve；新输入从当前 animated value 直接改 target。

## 触发词（Trigger Phrases）

“todo 箭头”、“清单待办展开箭头”、“展开箭头旋转”、“折叠箭头”、“accordion chevron”、“disclosure arrow”、“down arrow rotate up”、“ExpandMore rotate”、“箭头不要生硬”、“Todo-style chevron”。

## 适合（Use When）

- Checklist 子清单展开/收起
- Accordion / Disclosure group
- 设置项详情展开
- Tree node / 文件夹树折叠
- Agent 工具调用详情、思考过程、日志块折叠
- 卡片的二级内容 reveal

## 不适合（Avoid When）

- Back / Forward 导航箭头（它们表达方向，不是 disclosure 状态）
- Carousel 左右切换
- 下拉选择器在平台已有强原生约定且不应覆盖时
- 需要表达“排序升降序”的箭头；语义不同

## Accessibility

- 容器必须暴露 expanded/collapsed 语义，例如 Web `aria-expanded`、Compose stateDescription/semantics、SwiftUI accessibility value。
- Reduced Motion 下可以把 420ms 缩到近即时，但仍保留清晰的 down/up 最终状态。
- 触控命中区域按平台规范做大；8×8 只是视觉 Chevron，不是点击区域。

## 验证（Verification）

在提供的 Nexa V1.0.25 Stable 源码上运行：

- `tests/checklist-v1.30.7.test.js`：PASS
- `tests/checklist-v1.30.9.test.js`：PASS
- `tests/checklist-v1.30.10.test.js`：PASS
- `tests/checklist-v1.30.11.test.js`：PASS
- `ui/todo.html` 与 Android asset：SHA-256 一致

这些测试验证清单结构/高度动画/镜像一致性等生产约束；它们不是物理设备触控或辅助技术认证。箭头的视觉参数来自生产 CSS 源码审阅。
