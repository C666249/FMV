# FMV-DISCLOSURE-CASCADE-001 · 逐项级联抽屉展开（Progressive Disclosure Cascade）

## 效果（Effect）

这是从用户提供的 **Nexa V1.0.25 Stable** Todo 清单生产源码中蒸馏出的多行 Disclosure 动效。它不是“给每一项随便加一点 delay”，而是一套完整 choreography：

1. **父容器先作为真实抽屉释放/回收布局高度**；
2. 子项在抽屉运动中按顺序逐项出现；
3. 展开从第一项向下级联，收起从最后一项向上倒序回收；
4. stagger 有总时长上限，列表越长单项间隔自动压缩；
5. 快速反向时从当前真实高度继续，不先跳到端点；
6. 正在运行的逐行动画会被取消并按新目标重新编排。

因此视觉上像内容从折叠缝里**一层层被释放出来**，而不是整块突然出现，也不是每行彼此无关地淡入。

这是 Vault 中标准的 **Checklist / Accordion / expandable group 多行内容展开**模式。出现展开箭头时，**强制**组合 `FMV-DISCLOSURE-TODO-001` 中 Nexa 原版 8×8 双边框几何 Chevron，禁止 Unicode 字符箭头或其它文字字形，参照 [全局图标规范](../icon-policy.md)。

## 源码蒸馏（Source Distillation）

来源：用户提供的 `Nexa-V1.0.25-Stable(1).zip`。生产文件：`ui/todo.html`；Android WebView 镜像：`android/app/src/main/assets/todo.html`。两份文件 SHA-256 相同：

`f255e6be152d3f41035d24a2f6620c21fc1b26fdf4bcec0a9e9b6dd760de1425`

### 1. 父容器：Measured Drawer

父容器不使用固定 `max-height` 猜测，也不在收起时先把内容清空。它从当前屏幕上**真实呈现的像素高度**开始：

```js
const currentHeight = Math.max(0, shell.getBoundingClientRect().height);
shell.style.transition = 'none';
shell.style.height = currentHeight + 'px';
void shell.offsetHeight;

const targetHeight = expanding ? shell.scrollHeight : 0;
shell.style.height = targetHeight + 'px';
```

核心意义：

- 展开一半又点击收起：从“一半高度”直接往回；
- 收起一半又点击展开：从当前高度继续释放；
- 不会先跳到 `0` / `auto` 再重新播放；
- 收起阶段继续保留内容，直到真实高度到 0，避免“空卡片闪一下”。

父容器 CSS：

```css
.todo-item.checklist-animating .todo-checklist-shell {
  transition:
    height var(--nexa-checklist-duration, 430ms)
    cubic-bezier(.18,.82,.22,1);
}
.todo-item.checklist-collapsing .todo-checklist-shell {
  transition-timing-function: cubic-bezier(.28,.62,.30,1);
}
```

### 2. 父容器时长按行数适配，但有上限

```js
const rowCount = el.querySelectorAll('.todo-subitem,.todo-checklist-add').length;
const motionDuration = expanding
  ? Math.min(535, 350 + Math.min(rowCount, 7) * 24)
  : Math.min(420, 270 + Math.min(rowCount, 7) * 18);
```

即：

- 展开：`350ms + 24ms × min(rowCount, 7)`，上限 `535ms`；
- 收起：`270ms + 18ms × min(rowCount, 7)`，上限 `420ms`。

行数增加会让抽屉稍微更从容，但不会无限变慢。

### 3. 子项：有上限的 Progressive Stagger

Nexa 的生产函数：

```js
function animateChecklistCascade(el, expanding, duration) {
  clearChecklistRowAnimations(el);
  const reduced = !!(window.NexaMotion && NexaMotion.reduced && NexaMotion.reduced());
  const rows = Array.from(el.querySelectorAll('.todo-subitem,.todo-checklist-add'));
  if (reduced || !rows.length || typeof rows[0].animate !== 'function') return;

  const maxStagger = expanding ? 180 : 120;
  const step = rows.length > 1
    ? Math.min(expanding ? 42 : 32, maxStagger / (rows.length - 1))
    : 0;
  const ordered = expanding ? rows : rows.slice().reverse();

  el.__checklistRowAnimations = ordered.map(function(row, index) {
    const delay = (expanding ? 58 : 0) + index * step;
    const frames = expanding
      ? [
          { opacity:0, transform:'translate3d(0,-9px,0) scaleY(.82)', transformOrigin:'top center' },
          { opacity:.72, offset:.62, transform:'translate3d(0,-1.5px,0) scaleY(.98)', transformOrigin:'top center' },
          { opacity:1, transform:'translate3d(0,0,0) scaleY(1)', transformOrigin:'top center' }
        ]
      : [
          { opacity:1, transform:'translate3d(0,0,0) scaleY(1)', transformOrigin:'top center' },
          { opacity:.22, transform:'translate3d(0,-6px,0) scaleY(.90)', transformOrigin:'top center' },
          { opacity:0, transform:'translate3d(0,-9px,0) scaleY(.84)', transformOrigin:'top center' }
        ];

    return row.animate(frames, {
      duration: expanding ? 245 : 175,
      delay,
      easing: expanding
        ? 'cubic-bezier(.18,.86,.25,1)'
        : 'cubic-bezier(.36,0,.70,.34)',
      fill:'both'
    });
  });
}
```

## Motion DNA

### 父容器（Drawer Geometry）

- **对象**：整个 checklist 内容容器。
- **状态**：`0 ↔ real content height`。
- **起点**：永远读取当前 `presentation height`，不假定处于端点。
- **展开曲线**：`cubic-bezier(.18,.82,.22,1)`。
- **收起曲线**：`cubic-bezier(.28,.62,.30,1)`。
- **展开时长**：`min(535ms, 350ms + 24ms × min(rows,7))`。
- **收起时长**：`min(420ms, 270ms + 18ms × min(rows,7))`。
- **布局语义**：它是真的释放/回收页面空间，不是只对视觉层 `scaleY`。

### 子项（Row Cascade）

#### 展开

- 顺序：第一项 → 第二项 → 第三项 → … → 添加按钮。
- 首项起步：父容器开始后 `58ms`。
- 每项最大间隔：`42ms`。
- 总 stagger 上限：`180ms`。
- 单项时长：`245ms`。
- 单项曲线：`cubic-bezier(.18,.86,.25,1)`。
- 起始：`opacity 0 + translateY(-9px) + scaleY(.82)`。
- 中段：`opacity .72 + translateY(-1.5px) + scaleY(.98)`，`offset .62`。
- 终点：`opacity 1 + translateY(0) + scaleY(1)`。
- `transform-origin: top center`，视觉上像从上方折叠缝向下舒展。

#### 收起

- 顺序：**倒序**，最后一项 → … → 第一项。
- 首项不额外等待：`0ms` base delay。
- 每项最大间隔：`32ms`。
- 总 stagger 上限：`120ms`。
- 单项时长：`175ms`。
- 单项曲线：`cubic-bezier(.36,0,.70,.34)`。
- 中段：`opacity .22 + translateY(-6px) + scaleY(.90)`。
- 终点：`opacity 0 + translateY(-9px) + scaleY(.84)`。
- 收起比展开短、更干脆，形成“生长慢一点、回收快一点”的方向性。

### Stagger 上限公式

```text
expandStep   = min(42ms, 180ms / (rows - 1))
collapseStep = min(32ms, 120ms / (rows - 1))
```

因此：

- 3–5 行时能明显感知逐项级联；
- 10+ 行时仍然不会拖成“瀑布播放”；
- stagger 是结构提示，不是强迫用户等待的队列。

## Interrupt / Retarget 规则

这是本模式的核心，不可省略：

- 每次切换先取消旧的 row animations；
- 用递增 sequence/token 防止旧 transitionend 回调误结束新动画；
- 父容器从 `getBoundingClientRect().height` 读取当前真实高度；
- 清除旧 transition 后锁住当前高度，再在下一绘制周期设新 target；
- 展开/收起可以在中途互相打断；
- **不允许**“先补完上一轮，再播放新一轮”；
- **不允许**先跳回 0/完整高度再反向。

## 与 Todo 箭头组合

完整的 Nexa Todo Disclosure 是两个独立但同步的模式：

```text
用户点击
  ├─ FMV-DISCLOSURE-TODO-001
  │    同一 Chevron 180° 弹性旋转
  └─ FMV-DISCLOSURE-CASCADE-001
       父容器真实高度变化
       └─ 子项有上限的逐项级联
```

两者**同一拍启动**。箭头不应等待列表结束，列表也不应等箭头转完才开始。

用户只说“像 Todo 那样展开”时，默认组合两者。

## 触发词（Trigger Phrases）

“逐项展开”、“逐级展开”、“一项一项出来”、“一条一条出现”、“Todo 清单展开”、“像抽屉一样展开”、“cascade reveal”、“staggered disclosure”、“accordion rows stagger”、“progressive disclosure cascade”、“列表逐项收起”、“倒序收起”。

## 适合（Use When）

- Todo / Checklist 子任务
- Accordion 中包含多行短条目
- 设置页的高级选项组
- Agent 工具调用明细 / 步骤列表
- 文件夹/树节点下面的少量同级子项
- 筛选台的二级选项组
- 需要让用户感知“这一组内容属于刚打开的父项”的场景

## 不适合（Avoid When）

- 只有一块连续正文：直接做普通 height reveal，不需要逐行 stagger。
- 超长虚拟列表：不要让几十/几百行参与 stagger；只动画首屏/少量新出现的可见项。
- 实时高速日志：逐行动画会阻碍扫描。
- 导航切页：这是 disclosure，不是页面 transition。
- 业务状态本身需要立即生效：stagger 只能延迟视觉呈现，不能延迟真实状态提交。

## Reduced Motion

- 取消子项 `translate/scale/stagger`；子项直接进入最终可读状态。
- 父容器可改为近即时高度切换或非常短的无 overshoot reveal。
- 保留 `expanded/collapsed` 语义、焦点顺序和可操作性。
- 不因为 Reduced Motion 而逐项 `display:none/block` 导致焦点或滚动跳变。

## Native Porting

### Jetpack Compose

不要照搬 DOM `scrollHeight` / WAAPI。推荐：

- 外层用 `AnimatedContent` / 自定义 `Layout` / `animateContentSize` 或 `Animatable` 驱动测得高度；关键是**从当前动画值 Retarget**。
- 子项用每行独立 `Animatable` / `Transition`，按索引计算 capped delay。
- 展开正序，收起逆序。
- 列表较长时只给可见的前若干行做 stagger，避免 Compose 大量协程/动画对象。
- `transformOrigin = TransformOrigin(0.5f, 0f)`，轻微 `translationY + scaleY + alpha`。

伪代码：

```kotlin
val maxStagger = if (expanded) 180f else 120f
val cap = if (expanded) 42f else 32f
val step = if (count > 1) min(cap, maxStagger / (count - 1)) else 0f
val visualIndex = if (expanded) index else (count - 1 - index)
val delayMs = (if (expanded) 58f else 0f) + visualIndex * step
```

### SwiftUI / UIKit

- 父容器优先通过 layout/height constraint 或自定义 `Layout` 做真实几何变化；不要只缩放整块内容。
- 子行使用基于 index 的 `.delay`，收起时将 index 反转。
- 长列表仍需总 delay cap；不要 `index * 50ms` 无限增长。
- 中途反向应从当前 presentation/layout state 继续；UIKit 可读取 presentation layer / 当前 constraint 状态，SwiftUI 用同一个状态源和可中断动画组织。

### React Native / Flutter

- 外层高度/clip 使用 shared value / AnimationController；从当前值改 target。
- 每行 alpha + Y + scaleY，按 capped stagger 计算 delay。
- 反向收起使用 reverse index。
- 长列表优先只动画 viewport 内少量子项。

## Accessibility / UX

- 展开按钮暴露 expanded/collapsed 状态。
- 子项视觉 stagger 不改变逻辑焦点顺序；键盘/读屏顺序仍按文档顺序。
- 如果展开后需要把焦点移入新内容，只在用户任务确实需要时移动；不要因为动画而自动抢焦点。
- 动画期间不要屏蔽用户再次点击父项；本模式要求可中断。

## Verification

在提供的 Nexa V1.0.25 Stable 上，`tests/nexa-motion-continuity-v1.0.22.test.cjs` 明确检查：

- `animateChecklistCascade()` 存在；
- `maxStagger = expanding ? 180 : 120`；
- 收起使用 `rows.slice().reverse()`；
- 展开起始 `translate3d(0,-9px,0) scaleY(.82)`；
- 父容器从 `getBoundingClientRect().height` 读取当前高度；
- WebView 运行资产与 `ui/` 版本保持字节镜像。

该测试是源码合同验证，不等同于真实设备视觉/辅助技术验证。
