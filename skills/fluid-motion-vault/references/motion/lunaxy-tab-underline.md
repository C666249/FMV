# FMV-TAB-ELASTIC-UNDERLINE-001 · 双端弹性下划线 v1

从 Lunaxy PC 1.4.4 的「新建歌单」提取。选项切换时保留同一个下划线元素。前沿用 320ms 的快速减速曲线，后沿用 500ms 的缓起步曲线。向左切换时交换两端角色。快速反向从当前线条中心判断方向，初次定位和尺寸变化直接对齐。系统减少动态效果时两端同步定位。

## 接入

加载 [CSS](../../../../packages/web/elastic-tab-underline.css) 和 [ES 模块](../../../../packages/web/elastic-tab-underline.mjs)。标签与线放在同一个 `position: relative` 容器里。线使用 `class="fmv-tab-underline" aria-hidden="true"`，颜色可用 `--fmv-tab-underline-fill` 设置。

```js
import { positionTabUnderline } from './elastic-tab-underline.mjs';

positionTabUnderline(tablist, underline, selectedButton);
// 用户切换标签时调用。容器或按钮尺寸变化时使用上面的无动画版本。
positionTabUnderline(tablist, underline, nextButton, { animate: true });
```

应用自己的选中状态、内容切换、箭头键和焦点由宿主维护。示例展示了完整的 ARIA 标签页接法。浏览器和 Electron 可直接使用，原生控件可以沿用两端时序。

- [可运行示例](../../../../examples/lunaxy-pc-reuse-v1/index.html) · [Lunaxy MIT 许可](../../../../packages/web/lunaxy-pc-MIT.txt)
- [Lunaxy PC 固定版实现](https://github.com/C666249/LunaxyMusic/blob/54926b3a9a652edbf494f31b95e6ef3a73120276/desktop-pc/renderer/library-panel.mjs) · [原始样式](https://github.com/C666249/LunaxyMusic/blob/54926b3a9a652edbf494f31b95e6ef3a73120276/desktop-pc/renderer/styles.css#L1054) · [项目反链](https://github.com/C666249/LunaxyMusic/blob/workbuddy/desktop-pc-v1/desktop-pc/README.md#fmv-组件复用)
