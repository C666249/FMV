# FMV-TAB-GLASS-GEL-001 · 玻璃凝片果冻 Tab（Glass Gel Slider Dock）

> **归属**：果冻 Tab / Jelly Selection 子分支。与 [FMV-SELECT-JELLY-001](jelly-radio.md) 同一视觉家族，复用“果冻形变”的感觉；与 [FMV-NAV-LEDGER-TAB-001](ledger-elastic-tab.md) 并列为特定应用的共享高亮底栏案例，**不覆盖**已有两种模式。

## 来源与状态

- 来源：用户自己的六级阅读网页 GlassMatch V3.1，`C666249/study-hub` → [glassmatch/index.html](https://github.com/C666249/study-hub/blob/master/glassmatch/index.html)。
- 固定可复核源码提交：`2053d89710c86848862093da3a3b912001b227f5`（GitHub Pages 网页端；后续变更须更新引用版本并重新核对）。
- 动效实现：`.dock`、`.dock-indicator`、`.gel-bounce`、`.tab.on`、`.page.pane-in`；`placeDockIndicator(animate)` 与 `showTab(name)`。
- 状态：**Web implementation available / source-reviewed；未做独立真机帧分析**。它是可复用行为和源码参考，不是已经抽成独立 npm 组件或 Android 原生 SDK。
- 使用场景：移动端 3–5 项固定玻璃底栏、知识库/阅读器/工具 App 的轻量一级导航。

## 为什么另起一个子分支

基础果冻单选 `FMV-SELECT-JELLY-001` 的核心是选中 Chip 膨胀并推动邻项，让位、距离衰减与错峰传播。**GlassMatch 当前版本不是那个算法**，它采用一枚真实共享的玻璃高亮片（Thumb）在各 Tab 背后平移，同步制造短暂果冻圆角偏心变形。它还有三处细节：

1. **一枚高亮片跨槽滑行**：同一个 `#dockIndicator` 常驻；依据当前 `.tab.on` 的 `offsetLeft` 与 `offsetWidth` 更新 `translate3d` 与宽度。不是每个 Tab 自己画一个新高亮块。
2. **形态在移动中改变**：`gel-bounce` 让圆角从均匀圆角 → 非对称圆角 → 反向非对称圆角 → 均匀圆角；运动中仅有很轻的 `blur(.5px)`，带内高光/边框/浅阴影。**不是流体粒子融合**，不能声称 `FMV-NAV-GOOEY-001` 的 metaball/粒子存在。
3. **图标上浮与页面过渡分时钟**：高亮移动约 510ms；选中标签的容器略放大（约 1.035），SVG 上抬 `1px`、放大约 `1.09`（420ms）；文字颜色在约 240ms 内变化；正文 `pane-in` 以约 420ms 轻微上浮/渐显。这些是不同层的响应，不是一整块 Tab 一起 scale。

## 当前源码参数（观察值，不当作所有平台默认值）

| 对象 | 当前行为 | 源码参数 |
|---|---|---|
| Dock 外壳 | 玻璃叠层与安全区 | 底部 `17px + safe-area`；容器 `border-radius:25px`；内边距 `6px` |
| Thumb | 选中项之间连续迁移 | CSS `transform,width` 过渡 `510ms cubic-bezier(.20,1.36,.33,1)` |
| Thumb 表面 | 圆角交替失衡，再复位 | `@keyframes gel-bounce` 0% / 35% / 70% / 100%，510ms |
| Thumb 模糊 | 极短柔化 | 35% 附近 `filter: blur(.5px)` |
| Tab | 选中态容器微抬/放大 | `scale(1.035)`、390ms |
| Tab 图标 | 轻微抬升与放大 | `translateY(-1px) scale(1.09)`、420ms |
| 文字 | 选中态颜色变化 | 240ms |
| 内容页 | 轻量进入而不是伴随高亮大幅位移 | `opacity .58→1, translateY(11px)→0, scale(.988)→1`、420ms |

### 真实关键代码的最小复现

```js
function placeDockIndicator(animate) {
  const nav = document.querySelector('#dock');
  const btn = nav.querySelector('.tab.on');
  const thumb = document.querySelector('#dockIndicator');
  if (!btn || !thumb) return;

  thumb.style.width = btn.offsetWidth + 'px';
  thumb.style.transform = 'translate3d(' + (btn.offsetLeft - 6) + 'px,0,0)';

  if (animate) {
    thumb.classList.remove('gel-bounce');
    void thumb.offsetWidth; // 重启圆角形变，平移仍由同一个节点承担
    thumb.classList.add('gel-bounce');
  }
}
```

```css
.dock-indicator {
  transition: transform 510ms cubic-bezier(.20,1.36,.33,1),
              width 510ms cubic-bezier(.20,1.36,.33,1);
}
@keyframes gel-bounce {
  0%   { border-radius:19px; filter:blur(0); }
  35%  { border-radius:24px 15px 25px 12px; filter:blur(.5px); }
  70%  { border-radius:15px 23px 14px 22px; }
  100% { border-radius:19px; filter:blur(0); }
}
```

**移植注意**：`offsetLeft - 6` 来自 GlassMatch 当前 `padding:6px` 布局，不能当成通用魔法值；应测量 thumb 所在坐标系。CSS `cubic-bezier` 有过冲，快速连续点击时几何可能轻微跃动；真机要检查，必要时改为读取当前 presentation transform 后再 retarget。

## 动效触发词

“玻璃凝片果冻 Tab”、“Glass Gel Slider Dock”、“一个高亮玻璃胶囊游走”、“果冻胶囊滑到下一项”、“圆角变形上浮图标”、“底栏弹性玻璃高亮片”、“GlassMatch 底部 Tab”。

## 与其它 FMV 动效的精确关系

- **同族** `FMV-SELECT-JELLY-001`：同为果冻选中视觉，但本例目前**没有计算邻项真实位移/推挤**，不可混淆。
- **近邻** `FMV-NAV-LEDGER-TAB-001`：同为共享 Thumb。Ledger 在行程中计算 `sin(πp)` 宽度隆起及 recoil；GlassMatch 使用 CSS 位置/宽度渐变 + 非对称圆角关键帧，算法不同。
- **不同** `FMV-NAV-GOOEY-001`：没有粒子向选中项凝聚，也没有 metaball 粘连。
- **同项但不同职责** `FMV-WK8-NAV-001`：玻璃导航视觉可参考；本条记录的是 GlassMatch Web 具体动画，而非 Wenku8 Flutter 的拖曳速度尾流。
- **特殊第四个入口**：GlassMatch 的“查词”是打开搜索叠层的命令，当前 `showTab('dictionary')` 不进入持久选中态，下面原 Tab 继续保留。不要错误地让高亮 thumb 固定停在“查词”上。

## 最低验收门槛

1. 同一个 `#dockIndicator` 在 4 Tab 间切换，移动过程中无双重高亮、无突然闪回原位。
2. 选中项同时表现 *圆角偏心 → 回圆*、*图标上浮*、*文字颜色变化*；页面切换不把正文整体摇飞。
3. 快速点击“题库 → 错题 → 我的 → 题库”5 轮，指示片不偏位；窄屏与大字号下仍按真实槽位测量。
4. 查词入口打开搜索工作区后，底栏高亮保留在先前选中项，不出现两个活动 Tab。
5. Reduced Motion 下取消多余形变、保留正确的高亮槽位与所有点击功能；图标采用 SVG/几何，禁止字符图标。
6. 与 `FMV-SELECT-JELLY-001` 的真实邻项推挤分开验证：**没有实现的效果不标已实现**。

## 关于这次 Lexi 搜索误移植的反例（不要混在 Tab 模式里）

GlassMatch 一度将 `FMV-SEARCH-GROW-CASCADE-001` 误写为“整个词典页从右侧占满屏幕”，并将共享**单词文字**飞行误写成“搜索框与结果卡片之间的矩形缩放”。Lexi 原版正确顺序是 **窄搜索栏右入 + Scrim → 历史撑大同一悬浮面板 → 历史正序展开 → 点击词条后逆序收回 → 词语自身以真实文本基线飞向标题 → 右侧退出幕布**。这属于应用实现违反现有 FMV 规范，**不是** FMV 文字规定错误。详见 [Lexi 组合动效原规范](search-sheet-grow-cascade.md) 与其 Android `lookupWithSharedWord()`。
