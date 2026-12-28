# 资产目录（Vault Catalog）

Fluid Motion Vault 现在分为两类：

- **UI Motion / 交互动效**：控件、状态、导航、卡片等对象发生状态变化。
- **Background Visuals / 背景视觉**：持续运行的粒子场、GPU 场景、氛围背景。

---

# A. UI Motion｜交互动效

## FMV-REMOVE-PAPER-001 · 斜向纸屑消散
Nexa 当前会话；渐进斜角遮罩 + 合成中性纸屑，不截图或取文字像素。读取：[motion/chat-paper-dissolve.md](motion/chat-paper-dissolve.md)。

## FMV-REMOVE-WIND-001 · 照片颗粒风散
朝夕日记照片；裁剪未扫原图 + 一次取样颜色，碎屑向右上风散；不能当作真实图像纹理碎片。读取：[motion/photo-particle-wind.md](motion/photo-particle-wind.md)。

## FMV-ORBIT-MOTION-001 · 空间轨道运动引擎
三轴进动、三点与五点圆周、可调星光拖尾/材质/速度；可组合 Loading 与真实进度。读取：[motion/orbit-motion.md](motion/orbit-motion.md)。

## FMV-HERO-CONTINUITY-001 · 共享元素转场

[按项目调用](motion/shared-element-continuity.md#shared-element-projects)收录 Lunaxy 播放条完整落位、Lunaxy 歌单卡片到详情，以及 WorkBuddy 签到网页的数据飞行。选定案例后使用对应平台的原版参数。

## FMV-POPOVER-HOME-001 · 四向归钮（Trigger-Anchored Popover Fold）
**交互动效 → 局部转场 → 面板展开与收纳**：[原理、源码与双入口演示](motion/popover-home.md)。内容留在原位，四边裁切回自己的入口；切换可组合斜角擦拭。

## FMV-STATUS-001 · 生命周期状态变形（Lifecycle Status Morph）
别名：Status Mark、任务完成变勾、progress-to-check。  
读取：[motion/status-mark.md](motion/status-mark.md)

## FMV-NAV-GOOEY-001 · 胶质导航凝聚（Gooey Selection Burst）
别名：GooeyNav、液态导航、气泡导航。  
官方网址：https://www.reactbits.dev/c/components/gooey-nav  
读取：[motion/gooey-nav.md](motion/gooey-nav.md)

## FMV-SEARCH-GROW-CASCADE-001 · 搜索幕布右滑入场、历史真实生长与级项逐联
别名：Lexi 搜索动效组合、Right-entry Search Curtain、Search History Cascade。  
**什么时候用**：搜索入口需要保留底层页面、先让细搜索条从右侧出现，再让历史区域随真实内容高度向下生长，一行行级联露出；关闭时逆序收回，系统返回分层处理。  
**与 Wenku8 区别**：不是只做输入框横向展开，必须把幕布入场 + 父容器增高 + 子项级联作为一个有相位的交互。  
读取：[完整时序、Android 源码索引与验收标准](motion/search-sheet-grow-cascade.md)。

## FMV-CARD-SWAP-001 · 弹性卡片栈轮换（Elastic Card Deck Swap）
别名：CardSwap、3D card deck、卡片堆叠轮换。  
读取：[motion/card-swap.md](motion/card-swap.md)

## FMV-NUM-COUNTER-001 · 弹簧里程表数字（Spring Odometer Counter）
别名：Counter、数字滚轮、odometer。  
读取：[motion/counter.md](motion/counter.md)

## FMV-MENU-BRANCH-001 · 分支轨迹菜单（Branched Trace Menu）
别名：Branched Menu、树状菜单、分支导航。  
读取：[motion/branched-menu.md](motion/branched-menu.md)

## FMV-FOLDER-FLOAT-001 · 浮动文件夹散开（Floating Folder Burst）
别名：Folder Float、便签浮出、physics notes。  
读取：[motion/folder-float.md](motion/folder-float.md)

## FMV-GAUGE-SLOSH-001 · 惯性液体仪表（Inertial Slosh Gauge）
别名：Slosh Gauge、液位计、液体进度。  
读取：[motion/slosh-gauge.md](motion/slosh-gauge.md)

## FMV-SELECT-JELLY-001 · 果冻推挤单选（Jelly Barge Radio）
别名：JellyRadio、果冻单选、spring radio chips。  
读取：[motion/jelly-radio.md](motion/jelly-radio.md)

### 果冻 Tab 子分支 · FMV-TAB-GLASS-GEL-001「玻璃凝片果冻 Tab」
原例：GlassMatch 六级阅读静态网页；**共享玻璃高亮片平移 + 非对称圆角果冻形变 + 图标上浮 + 内容微滑入**。不是 Jelly Radio 的真实邻项推挤，也不是 GooeyNav 粒子融合。  
读取：[motion/glassmatch-glass-gel-tab.md](motion/glassmatch-glass-gel-tab.md) · [GlassMatch 源码](https://github.com/C666249/study-hub/blob/master/glassmatch/index.html)。

## FMV-DISCLOSURE-TODO-001 · Todo 弹性展开箭头（Todo Disclosure Chevron）
别名：Todo Chevron、清单展开箭头、Accordion Arrow、Disclosure Arrow、下箭头旋转上箭头。  
**唯一合规方案：Nexa 双线几何 Chevron，中心旋转，禁止字符图标。** 读取：[motion/todo-disclosure-chevron.md](motion/todo-disclosure-chevron.md) · [Icon Policy](icon-policy.md)

## FMV-DISCLOSURE-CASCADE-001 · 逐项级联抽屉展开（Progressive Disclosure Cascade）
别名：Todo Checklist Cascade、逐项展开、逐级展开、一项项出来、Accordion Stagger、Drawer Cascade、Progressive Reveal。  
读取：[motion/disclosure-cascade.md](motion/disclosure-cascade.md)

---

## FMV-SEG-RUBBER-001 · 橡胶惯性分段选择器（Rubber Momentum Segment）
别名：RubberSegment、橡胶分段选择器、可拖拽 Segmented Control、flick selector。  
官方网址：https://www.reactbits.dev/micro/rubber-segment  
读取：[motion/rubber-segment.md](motion/rubber-segment.md)

---

## FMV-LOAD-LATTICE-001 · 点阵任务加载器（Lattice Task Loader）
别名：LatticeLoader、点阵加载、AI Thinking Grid、3×3/4×4 Loader。  
官方网址：https://www.reactbits.dev/c/micro/lattice-loader  
读取：[motion/lattice-loader.md](motion/lattice-loader.md)

---

## FMV-DRAG-REORDER-001 · 长按抬升拖拽排序（Lifted Long-Press Reorder）
别名：Lunaxy 歌单长按排序、drag proxy、raised draggable row。  
读取：[motion/drag-reorder.md](motion/drag-reorder.md)

## FMV-DRAG-YIELD-001 · 邻近卡片连续弹性让位（Continuous Elastic Neighbor Yield）
别名：Lunaxy 让开动画、magnetic gap、push-aside rows。  
读取：[motion/drag-yield.md](motion/drag-yield.md)

## FMV-CARD-FLIP-001 · 3D 双面卡片翻转（Dual-Face Artwork Flip）
别名：封面翻转成歌词、3D card flip、flip to lyrics。  
读取：[motion/card-flip.md](motion/card-flip.md)

---

## FMV-NAV-LEDGER-TAB-001 · FlowLedger 原生弹性底部 Tab
参考：[motion/ledger-elastic-tab.md](motion/ledger-elastic-tab.md)；原生 Kotlin 源码案例 + Web Demo。

## FMV-GESTURE-LEDGER-SWIPE-001 · 双档橡胶阻力与震动
参考：[motion/ledger-rubber-swipe.md](motion/ledger-rubber-swipe.md)；手指阈值、非线性位移、双触觉档位。

## FMV-CARD-LEDGER-FLIGHT-001 · 删除卡片右上抛出
参考：[motion/ledger-delete-flight.md](motion/ledger-delete-flight.md)；窗口 Ghost、弧长路径、晚段淡出。

## FMV-LIST-LEDGER-REFLOW-001 · 删除后稳定 ID 补位
参考：[motion/ledger-list-reflow.md](motion/ledger-list-reflow.md)；360ms FLIP 连续重新排布。

---

## Arc Reader 改版搜索页的已观察使用案例

用户提供的 Arc Reader 搜索页录屏中，四个搜索字段 Tab「书名 / 作者 / 标签 / ID」以同一个圆角胶囊连续切换，搜索框 placeholder 联动，结果区可短暂进入骨架态。**不是新的基础算法 ID**：优先复用 `FMV-WK8-GLASS-008` + `FMV-WK8-SEARCH-002`。详见 [Arc Reader 搜索 Tab 录屏案例](case-studies/arc-reader-search-segment.md)。录屏只证明可见行为，不证明 Arc 源码参数等同 Wenku8。

---

# B. Background Visuals｜背景视觉


## FMV-BG-PARTICLES-001 · 三维漂浮粒子场（Interactive 3D Particle Field）
**别名：** Particles、粒子背景、星空粒子、particle field、3D particles。  
**什么时候用：** 需要持续、低注意力的空间粒子氛围，可选轻微 pointer parallax。  
**典型场景：** 音乐播放器星空、Hero、登录页、科技/宇宙视觉。  
**官方网址：** https://www.reactbits.dev/backgrounds/particles  
读取：[backgrounds/particles.md](backgrounds/particles.md)

## FMV-BG-AERO-SHARDS-001 · 气动金属碎片流（Aero Shards Wind Sculpture）
**别名：** Aero Shards、GPU 风雕、金属碎片背景、shard flow、foil shards。  
**什么时候用：** 需要更高级的 GPU 环境视觉，碎片沿 stream/vortex/ribbon 流动并响应 pointer / ripple / hold。  
**典型场景：** 高级 Hero、音乐/创意产品、科技品牌、全屏沉浸背景。  
**官方网址：** https://www.reactbits.dev/backgrounds/aero-shards  
读取：[backgrounds/aero-shards.md](backgrounds/aero-shards.md)

---

# C. Wenku8 Flutter v0.5.6 · 34 个官方源码案例（FMV 3.2.0）

固定源码 `mikufoxxx/Wenku8_Flutter@24a31d15093fbdab2131872fcfbd97d1801da98d`。以下统一标为 `documented`，各文件包含具体 ID、中文触发词、Motion DNA、适用/禁用、Reduced Motion、跨端策略和原版源码永久链接。

| 类别 | ID 范围 | 数量 | 分组说明 |
|---|---|---:|---|
| 玻璃与控件 | `FMV-WK8-GLASS-001…008` | 8 | [按钮按压、菜单形变、Glass Sheet、Segmentation](motion/wenku8-glass.md) |
| 导航与 Chrome | `FMV-WK8-NAV-001…006` | 6 | [液态 Dock、滑动速度尾流、斜向换片、Sticky 顶底栏](motion/wenku8-navigation.md) |
| 搜索 | `FMV-WK8-SEARCH-001…004` | 4 | [横向展开、书名/作者/标签/ID 切换、结果保留](motion/wenku8-search.md) |
| 封面和书架 | `FMV-WK8-COVER-001…007` | 7 | [Hero 飞行、纸张弯折、3D 书架、精准停格](motion/wenku8-cover-shelf.md) |
| 内容微动效 | `FMV-WK8-MOTION-001…006` | 6 | [段落入场、分批错峰、FLIP 重排、骨架交接](motion/wenku8-content.md) |
| 阅读器 | `FMV-WK8-READER-001…003` | 3 | [阅读抽屉、翻页、跟随工具栏](motion/wenku8-reader.md) |
| **合计** | | **34** | 全局机器索引在 `catalog/components.json` |

**阅读路线**：[完整学习报告](case-studies/wenku8-flutter-v056.md) → [整体布局排版思想](layout/wenku8-layout-system.md) → [原版 Motion 实现](motion/wenku8-navigation.md)。原版 [发现页](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/discovery.png) / [阅读页](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/reader.png) / [设置页](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/docs/images/settings.png) 均链接到上游原版。

## FMV-WEB-SEARCH-MORPH-001 · 搜索图标下沉生长与逆序收纳
别名：PDV 搜索生长 搜索下沉 下沉搜索 放大镜下沉 逆序收纳。读取：[motion/web-search-morph.md](motion/web-search-morph.md)。默认 220/30/170/430ms；调用时提供可调时长的交互预览。

## FMV-MATERIAL-LUME-GLASS-001 · Lume 液态玻璃材质
[完整 Material DNA](motion/lume-liquid-glass.md) · [三端契约](../../../design/shared/lume-glass-platform-contract.md) · WebGL2 实验代码，native 适配未验收。


## FMV-MATERIAL-ANDROID-GLASS-001 · Android 原生液态玻璃调控室
[Material DNA / 完整原始源索引](motion/android-liquid-glass.md) · Lume 材质族 Android 13+ 原生适配 · 16 维参数、7 预设、宽范围探索。


## FMV-INK-GROWTH-001 · 笔画生长与对象显形
[双模式 Motion DNA](motion/ink-growth.md) · [原版案例](../../../design/web/cases/knowledge-map-v12.md) · [独立核心模块](../../../packages/web/fmv-ink-growth.mjs) · [可调实验室](https://c666249.github.io/study-hub/fmv/ink-growth/)；extracted-beta，原生未验收。

## FMV-AGENT-BREATH-001 · AI Agent 呼吸球
别名：Agent 执行中、Thinking Dot、呼吸等待。读取：[motion/agent-breath.md](motion/agent-breath.md)。

## Agent 输出组件
- FMV-RICHTEXT-COMPOSE-001：默认原生 Compose Markdown，读取 `layout/compose-markdown-richtext.md`。
- FMV-AGENT-CLARIFY-001：结构化交互选择表单，读取 `layout/agent-interactive-output.md`。

## Agent 输出系统扩展
- FMV-AGENT-OUTPUT-001：图表、表格、树图、多块协议，`layout/agent-rich-output.md`。
- FMV-AGENT-ARTIFACT-001：实际文件生成、保存打开分享边界，`layout/agent-artifact-output.md`。
- FMV-AGENT-ACTIVITY-001：真实本地行为统计，`layout/agent-activity-analytics.md`。

## FMV-READER-PAGE-CURL-001 · 真实纸张卷曲与斜角翻页

[机制、集成与迁移](motion/reader-page-curl.md) · [独立源码](../../../docs/page-curl/v1.0/page-curl.js) · [实验室](https://c666249.github.io/FMV/docs/page-curl/v1.0/#inspect)。单页阅读、画册与装订式笔记；不是卡片翻面或斜向遮罩。

## 转场动画（Page Transitions）

[公开入口](https://c666249.github.io/FMV/docs/transitions/) · [纸张卷曲翻页](motion/reader-page-curl.md)保持纸张身份与跟手形变；[Study Hub 斜向柔边刷新](motion/diagonal-page-sweep.md)用渐变遮罩切换完整页面。两者独立复用，不互相替代。
