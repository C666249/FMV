# Shared Interaction Contract · 物理反馈与零残留框影

> 适用：网页、Android View、Compose、Flutter 等。2026-11-13 用户反馈；此规范是跨平台语义契约，不是机械复用代码。

## P0 默认输入材质、勾号及弹窗
参见 [FMV-DEFAULT-UI-001](default-ui-contract.md)。输入框正常态柔和渐变与轻柔投影是材质，不是禁止的点击后残留矩形阴影。勾号路径独立绘制；业务弹窗自定义，系统强制安全界面除外。

## P0：禁止点击后残留矩形阴影框

- 禁止把点击/选中反馈实现为持久的矩形 `box-shadow`、蓝色发光方框、带阴影的焦点覆盖层、默认触摸高亮或不会自动消失的按钮投影。
- 禁止误把 :focus / :focus-visible / :active 三种状态视作同一种状态；尤其不要让触摸事件产生点击后长期停留的聚焦光晕。
- 允许**短暂的物理按压感**：触摸/鼠标按下时控件自身轻微下沉并缩小（推荐 0.95–0.98），松开后 160–240ms 连续复位。
- 允许**果冻 / 橡胶弹性**：共享高亮胶囊连续移动、轻微越界、回弹至原位；不得平白添加一个半透明矩形阴影。
- 按钮**选中状态**可用实色块、颜色、轮廓几何、下划线等表达；不以阴影单独承担状态语义。
- 对键盘/辅助技术用户，**不能隐藏可见焦点**。优先改为简洁的下划线/边缘标记、无阴影的高对比边线，不对所有输入方式粗暴执行 `outline:none`。
- 图标仍必须遵守 `skills/fluid-motion-vault/references/icon-policy.md`：真正 SVG/CSS 几何，禁用字符图标。

## 根因排查：按钮下方为什么出现一个框

并非总是浏览器 bug。逐项核查：`box-shadow`、`outline`、`:focus`/ `:focus-visible`、`-webkit-tap-highlight-color`、`filter:drop-shadow`、伪元素 `::before/::after`、选中态共享 Thumb 的阴影、`transform` 后未清理的 ghost。不同原因须分别修复；不能简单抹掉所有控件的焦点语义。

## 浏览器适配（opt-in）

参考 `packages/web/clean-press.css`。仅对选择使用该契约的按钮加 `fmv-press` / `fmv-clean-focus`，**不要全局覆盖旧 Demo 或 Stable App WebView**。示意：

```css
.fmv-press { -webkit-tap-highlight-color:transparent; box-shadow:none; transition:transform 180ms cubic-bezier(.22,1,.36,1); }
.fmv-press:active { transform:translateY(1px) scale(.965); }
.fmv-clean-focus:focus:not(:focus-visible) { outline:none; box-shadow:none; }
.fmv-clean-focus:focus-visible { box-shadow:none; outline:none; text-decoration:underline; text-underline-offset:5px; }
```

## Native 适配（语义一致，实现分开）

Android Ripple/StateListAnimator/Compose interaction source 可以用，但不能残留矩形按压蒙层；区分触控、键盘、读屏焦点。Flutter/SwiftUI 同样使用清晰的临时反馈、保留辅助技术焦点。Haptic 是否存在由平台决定；Web 不冒充原生震动。

## 验收

1. 手机触摸后松手：约 300ms 内复位、无阴影矩形残留；连续快速点击/反向操作正常。
2. 鼠标点击后指针离开：无焦点阴影残留；Hover 与 Press 的几何反馈不重叠。
3. 键盘 Tab 定位：依然能清楚知道当前焦点，**但不能是阴影框**。
4. 普通/深色主题均检查；输入框、选择器、滑块、胶囊、图表按钮、地图工具键都检查。
5. Reduced Motion 降级为立即状态切换；在 Android Chromium/WebView、桌面 Chromium/Firefox/Safari 分别记录实际验证情况。
6. 不重写已验证的 App 业务与签名；仅迁移 Motion DNA。

证据等级：`documented`（浏览器实现已在芝加哥离线地图 V7 单独测试），**未验证通用 Android 原生库**。
