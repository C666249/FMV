# FMV Real Case 002 · Chicago V21 自适应图表与色标避让

**标识：** `FMV-WEB-VIZ-REFLOW-001`  
**来源：** 芝加哥涉毒时空热力图 V20 → V21 的真实桌面 / 手机适配反馈  
**模式：** Web 实现，可迁移布局原则（Native 需要单独实现）  
**源码：** [responsive-viz.css](../../../packages/web/responsive-viz.css) · [可调宽度演示](../../../examples/responsive-viz/index.html)  
**关联案例：** [Chicago V16 Motion DNA](chicago-2011-v16.md)

## V21 真实问题是什么

V20 桌面地图已经把经纬度绘图区做到较大，图例为了不浪费空间，靠在地图左下角空白处、竖排显示。**在手机 390px 的真实截图里，悬浮色标与经纬度数字、热力方块重叠。**

V21 的修复是移动端把图例移到 SVG 绘图区下面：离散色标变成 **4 列 × 2 行**，连续云图的竖向渐变变成横向渐变，底下排列数字。桌面版依旧维持 V20 的布局。V21 本质是**响应式布局修复**，不是新的动效；不要把一个微调包装成 App 通用动画。

## 真正值得长期复用的原则

1. **以可用内容宽度为先。** 不应判断“安卓/苹果/Windows”来决定布局，设备类型与浏览器可用宽度并不等价。实际 V21 按 viewport 断点修复；本次提炼的独立 CSS 更进一步使用 `container queries`，同一块组件放进窄侧栏时也可以自适应。
2. **能避让，就不硬挤。** 手机图表色标与图像发生交叠时，优先把色标从覆盖层切换为正常文档流中的独立一行，而不是不断缩小字体、调 z-index、提高透明度遮蔽重要数据。
3. **桌面精致布局是独立契约。** 桌面 overlay 只能在预留的非数据安全区域启用；不要为了修手机而使桌面的网格缩小/居中变化。这里默认采用「图表在上、图例在下」，只有显式 `fmv-viz--overlay-desktop` 才在宽图卡叠放。
4. **不能裁切轴、不能拉伸投影。** 放大 SVG 须同时核对 x/y 轴、刻度标签、经纬度比例以及 ViewBox。不能通过把图放大到容器外面并隐藏 overflow 来制造“地图更大”。
5. **图例与数据编码保持一致。** 8 个离散区间的排序和数值上下界不能因变两行而改变；连续色条桌面从下至上“低蓝高红”，窄屏从左至右“低蓝高红”。颜色只是布局转换，不意味着数据尺度重算。
6. **响应式不是一次性手机截图。** 验证 360/390/430 手机宽、窄桌面分栏、940px 左右的断点、1280/1440/1536 桌面；同时测亮/暗模式、文字放大、横向滚动、切换视图、悬停卡片、快进时间与减少动画。
7. **只改排版，不重置用户状态。** 图表切换宽度后，选中月份、当月/累计、当前地图模式、图例色标上限和横轴单位均不应变化；resize 不能每次重新播放所有入场动效。
8. **不要堆积 `!important` 临时补丁。** V21 原版作为既有单页的最终修补，使用窄屏覆盖规则；新项目应该建立布局层的清晰层级，用 Grid/Flex 和容器查询表达约束，而不是层层叠加 5 组互相覆盖的媒体查询。

## 最小接入示意

使用 [responsive-viz.css](../../../packages/web/responsive-viz.css)，显式增加 `fmv-viz` 类名。浏览器支持容器查询时图卡宽度在约 **620px** 内触发重排；这是组件宽度，不是屏幕宽度。若图表有密集标签，可提高断点或改图例列数。

```html
<link rel="stylesheet" href="packages/web/responsive-viz.css">
<figure class="fmv-viz fmv-viz--overlay-desktop">
  <div class="fmv-viz__body">
    <div class="fmv-viz__plot">
      <svg viewBox="0 0 880 530" preserveAspectRatio="xMidYMid meet">
        <!-- 真实图表绘制内容 -->
      </svg>
    </div>
    <div class="fmv-viz__legend fmv-viz__legend--discrete">
      <span class="fmv-viz__legend-unit">
        <i class="fmv-viz__swatch" style="--fmv-swatch:#1d769b"></i>6–10
      </span>
      <!-- 保持其他分级与颜色完全一致 -->
    </div>
  </div>
</figure>
```

连续色标使用 `fmv-viz__legend--continuous`，包含 `fmv-viz__scale` 与 `fmv-viz__ticks`。切换横排不必更换 DOM 顺序，视觉由 CSS 自适应，避免跨断点发生顺序错乱或重播动画。

**不要无条件使用桌面 overlay：** 当图表数据密集、不存在留白或需要在图面拖拽时，直接采用默认文档流图例即可。组件只管展示层，图表绘制仍交给 ECharts、Plotly、SVG 或 Canvas。

## 验收动作（可复现）

- 运行：`python3 -m http.server 8000`，打开 `http://localhost:8000/examples/responsive-viz/`。
- 拖动「图卡宽度」从 820px 到 390px：色标从绘图区覆盖层迁至图下；颜色和值一一对应且全部可见。
- 检查 DOM：`legend.top >= plot.bottom - 1`（窄屏时）、`document.scrollWidth <= document.clientWidth`（所有宽度时）。
- 检查桌面：图卡宽、SVG ViewBox、统计色阶、地图真实坐标、主题切换均不因适配逻辑改变。
- 检查其他布局：窄侧边栏即使出现在桌面浏览器，也应按容器宽度自动重排。
- 配合 `prefers-reduced-motion` 时，适配本身不依赖任何动画；用户可立即读图。

## 收录范围

仓库只收录 **一份抽象 CSS、一个可调宽度演示、真实问题与验收规则**。不复制 V21 的 7.5MB Plotly 依赖和完整作业数据，不擅自修改 V21 原始交付件，也不宣称此 CSS 已经自动适配所有图表库与 Android Native。

**状态：** Web CSS 参考适配器 / 有源码 / 浏览器需按各自项目验证；没有打包成“万能布局组件”。
