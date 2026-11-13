# FMV Real Case 001 — Chicago 2011 V16

**Brand:** FMV = Fluid Motion Vault，现作为 GitHub personal-app-stack 的项目总称（Web + App + Motion）。
**来源：** 用户的芝加哥涉毒时空热力图 V16（单 HTML、离线、深色默认）。
**可运行源码：** [案例演示](../../../examples/chicago-heatmap-motion/index.html) / [可复用 JS 模块](../../../packages/web/fmv-chicago-motion.mjs) / [CSS](../../../packages/web/fmv-chicago-motion.css)。
**母库：** [FMV-GAUGE-SLOSH-001 惯性液体仪表](../../../skills/fluid-motion-vault/references/motion/slosh-gauge.md)。

## 溯源、内容、边界

这是一份真实作品的**动效蒸馏**，不是重新虚构的模板。
原始统计：2011 年 38,449 条涉毒数据，9 条缺失坐标；用于地图的有效空间记录 38,440 条。
真实 12 个月记录数为：3443、2885、3739、3183、3038、3166、3328、3512、3249、2968、3022、2907。
精简演示继续采用 V16 的月份数据和 12×4 固定纬度分带统计，不根据视觉效果虚构数据。

**版本边界：** 仓库收录精简交互网页 + 可复用模块 + 规范 + 测试，未把原 7.5 MB 作业页中的 Plotly 第三方打包依赖和原始网格数据整体复制到动效库；原始 V16 文件仍作为用户自己的独立离线交付件保存。这份案例不是 V16 完整镜像。

## 六条跨端可复用经验

| 模式 | 实现原则 | 禁止 |
| --- | --- | --- |
| FMV-GAUGE-SLOSH-001 | 目标液位与模拟液位分离；SVG path 表面随速度倾斜，阻尼回弹；容器尺寸/位置始终不变 | 用 CSS 缩放整根柱子伪装液面、叠加多层过渡引发卡顿 |
| FMV-WEB-GUIDE-GROW-001 | 图一图二当前月份纯白细线由底向上绘制 520ms | 虚线、半透明矩形框、随点击重播全图 |
| FMV-WEB-REVEAL-ONCE-001 | IntersectionObserver + 一次性标记，首次滚到每张图时入场；之后不再重播 | 悬停、点击、切换月份导致反复重播 |
| FMV-WEB-COUNT-001 | 数字从当前显示值平滑更新，500ms，取消过期 rAF | 数字多重跳动、被旧帧覆盖 |
| FMV-WEB-MAP-RIPPLE-001 | 地图内部的三模式切换只在 viewport 扩散 | 地图切换把全网页遮住 |
| FMV-WEB-RIPPLE-001 | 全局主题从点击处全屏扩散，地图/坐标/图例均使用主题 token | 外壳黑、地图白的割裂感 |

### 精确行为参数（来自 V16 网页经验）

- 液位春簧：spring≈8.2，damping≈0.67，撞顶速度回弹乘 0.29；固定积分微步不超过 1/120 秒，单帧 dt 上限 40ms，最长动画兜底 1.05s。
- 仅 SVG 液面 path 随 position / velocity / time 变化；不变更父级柱高、宽度或 transform。
- 白线：底点指向顶点的 SVG path，以 stroke-dasharray + stroke-dashoffset 展示，520ms。
- 数字：500ms；中途快速选择新值先取消旧任务。文字数据仍取业务模型的准确值。
- 每张分析图：只有首次滚动可见时入场 720–1000ms；后续选中只更新局部高亮/白线/文字。
- 累计或当月、色标上下限、每格单位/经纬度比例，必须在任何视觉更新后保持统计语义不变。

## 如何复用

模块为无第三方依赖的浏览器 ES Module，可单独和 ECharts、Plotly、SVG、Canvas 配合。
主要导出：
- createLiquidFill(container) → play()/cancel()/dispose()
- surfacePath(position, velocity, time, direction) → SVG path d
- growGuide(svg, coordinates) → show()/dispose()
- onceVisible(node, callback) → disconnect()
- countTo(node, target, {duration:500}) → cancel()
- snapMonth(value) → 1 到 12 的整数

运行演示（需要本地 HTTP，因浏览器 file:// 的模块跨源限制）：

1. 仓库根目录启动 python3 -m http.server 8000
2. 浏览器打开 http://localhost:8000/examples/chicago-heatmap-motion/

用户的原始 V16 作业网页是已打包的单 HTML，可以双击离线运行；两者部署用途不同，不要混淆。

## 验收闸门

1. 手机点击后无**残留矩形阴影框**；键盘焦点清晰但不发光。
2. 液体柱外形不形变，水面存在短暂高低差、收敛后水平；快速切换时旧动画可中断。
3. 图表白线是纯色细实线，向上生长；不能用透明竖框代替。
4. 每张图首次可见才生长一次，之后交互不重放；减少动画偏好直接给最终状态。
5. 深浅主题的底板、轮廓、色块、数字、坐标一致；所有数据编码跨月份一致。
6. 作业标准地图不得出现道路、水系、社区边界、地名或依赖网络的底图。

## 与 App 分支的关系

Web 与 App 共用 Motion DNA、触发语义、时间/中断机制；浏览器的 SVG/CSS/PointerEvent 不直接作为 Native 实现。原 Android Stable、包名、固定签名、数据库及已有组件**完全不动**。

**状态：** Web 模块和案例可复用；Android 原生仅具备移植规范，不宣称已上线适配。


## 后续作品迭代索引

V21 的重点是**保持桌面版完整布局，手机端将图例从叠层迁移至图下方**。这是独立的响应式布局案例，不是新增液体动效：见 [Real Case 002 · Chicago V21 Responsive Legend](chicago-2011-v21-responsive.md)。此文继续仅说明 V16 动效。
