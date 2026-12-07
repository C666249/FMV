# FMV-INK-GROWTH-001 · 笔画生长与对象显形（Ink-to-object Growth）
来源：用户确认 V10 圆角/笔画风格，V12 完整案例；固定源 [V12 原始实现](https://github.com/C666249/study-hub/blob/8d70e51cbfd66378d98c23fc7a1b38c33019e5e5/management/chapter-03/v12/index.html)，blob 5c8ddb3330d53b5ee0a4260f81a6e82d849740e8。原始运行网页 https://c666249.github.io/study-hub/management/chapter-03/v12/index.html 。用户认可视觉，尚无真实 FPS/跨端验收。
 
## A · 直接使用（Exact reuse）
- 原版 152 节点案例：上游固定源，完整 HTML/CSS/JS；通用 V1 引擎见 study-hub/mindmap/engine/v1/，不复制管理学正文到新业务。
- 独立模块 [fmv-ink-growth.mjs](../../../../packages/web/fmv-ink-growth.mjs)：prefix / horizontalCurve / ribbon / sample / stagger / interpolateRect / duration；实验室 [可调 Demo](../../../../examples/ink-growth/index.html)；公开镜像 https://c666249.github.io/study-hub/fmv/ink-growth/ 。
- 默认参数（ms）：inkIn 235、lag 155、revealIn 245、fadeIn 180；revealOut 145、fadeOut 115、withdrawLag 105、inkOut 175；正序 stagger min(44,160/(n-1))、逆序 min(30,110/(n-1))。layoutMin 330、enterTotal 430、exitTotal 290。画笔宽度主线 4.8→2.6，分组 3.5→1.55，概念 2.8→1.55，正文 2.1→1.25。独立 module 默认 3.5→1.55，加入按局部切向法线偏移的通用轮廓；与原版垂直方向偏移轮廓并非逐像素相同。
- 模块输入 from 为**当前视觉状态** {ink,reveal,opacity}，不是旧业务状态；sample(from,enter,elapsed,{delay,...options}) 输出当前三个进度。stagger 返回逐项 delay；duration 考虑参数与延迟上限。循环只使用一套 requestAnimationFrame，停止旧 RAF 并采样当前状态再转向。布局单独从实测尺寸计算，禁止将卡片尺寸猜成固定。
- 原版用 calculate()/block()/span() 预计算子树占位，以稳定 id 对齐 from/to；同一帧 paint() 更新节点坐标及 ink()，父节点在屏幕上尽量锚定。脚注限制在父节点宽度内并计入 block 高度，不独立连线。模块保留数学和时序，复杂树布局由业务适配器提供。
 
## B · 举一反三（Transfer / Motion DNA）
核心不在“画思维导图”，而在 **起始对象 → 可见轨迹 → 目标对象显形 → 布局让位** 四者的因果连续性。对象可从无到有，也可保持旧身份 morph。目标可以是任意 DOM/View/Canvas 对象，不要求存在文字。
1. 几何：P0 为来源边缘，P3 为目标接触点；P1/P2 确定方向。用 De Casteljau 递归线性插值求 [P0,Q0,R0,T]，只画原曲线前缀，避免每帧重造小曲线导致端点漂移。参数 t 不是等弧长；需要匀速画笔时预采样弧长 LUT 后反解 t。粗细从起点到末端渐减，使用闭合填充轮廓，无圆点；高曲率、零长度、尖拐需限制宽度或分段采样法线，防自交。线的颜色/材质与目标解耦。
2. 时序：线先出现，目标在笔尖接近接触点时缩放/裁剪舒展，目标先收，线后退；不允许用单一 opacity 冒充。调节 inkIn、lag、revealIn、curve bend、stroke width；保留方向性与时序先后，场景无需固定毫秒数。
3. 布局：先计算最终几何，测量真实内容尺寸，按 ID 插值；周围对象以同一时钟让位，连接线每帧重算锚点。复杂布局可用 FLIP 或约束布局，不应从 DOM 重复强制读取每帧。目标尺寸可变时保持邻项间距；动画过程相交需另做避碰检测，原 V12 仅保证最终静态模拟无重叠。
4. 中断：事件更新逻辑状态，取消旧动画，以当前 presentation rect/ink/reveal/opacity 作为新起点；反向不先归零。相机、拖拽、缩放与布局动画分层，避免抢写变换。仅在结束移除 DOM；减少动态效果直接呈现终态。长列表/深树限制 stagger 总时长，离屏可不绘制。
5. 迁移矩阵：卡片→从来源边缘 scale 并露出内容；按钮→弹出任意容器，使用实测宽高/clip 而非缩放文字；图形→path prefix 后按 mask 显现图形；页面→共享来源 rect 到目标 rect（共享元素 + 避让），过渡线可在容器接管时消退，不强行保留一条线；导航→路线逐段激活；无连线场景可将 ink progress 改为遮罩、边缘描绘或位置轨迹。每次按对象、身份、空间关系选择，不照抄案例布局。
6. 跨端：Web SVG + CSS transform + RAF；Compose Canvas Path/Animatable（独立状态和 Layout 测量），Android View Canvas/ValueAnimator；Flutter CustomPainter/Ticker；iOS CAShapeLayer/SwiftUI Path + presentation state。不能直接复制 DOM API，Native 尚未验收。
 
## 验收及边界
已做核心数学数值测试：零长度、终点、线先行、当前值反向连续、stagger 上限、终态。Demo 是通用模块演示，不等同完整原树的自动避让；原树独立适配器有静态布局模拟检查，真机流畅度、动态碰撞、各端可达性待实际测试。禁止标 verified 或夸大平台状态。与 FMV-MENU-BRANCH-001、FMV-DISCLOSURE-CASCADE-001、FMV-HERO-CONTINUITY-001 为组合关系，不替代已有模式。

## 独立避让接口（补充）
`layoutForest(root,{visible,gapX,gapY,noteGap})` 接受已测量的 {id,w,h,side?,note?,children} 树，递归求 span 并为子树和脚注预留真实高度；顶层左右分区，返回 Map<id, centeredRect>。`reflowRects(before,after,t)` 按稳定 ID 对中心点与尺寸插值，避免整体重新挂载。用同一 progress 更新连接线锚点、目标表面和旁边对象。数值测试覆盖初始/展开可见性、脚注居中、静态矩形不重叠、兄弟让位及零进度连续。不是通用图布局或运动中严格避碰求解器；后者需约束求解。
