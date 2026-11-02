# 资产目录（Vault Catalog）

Fluid Motion Vault 现在分为两类：

- **UI Motion / 交互动效**：控件、状态、导航、卡片等对象发生状态变化。
- **Background Visuals / 背景视觉**：持续运行的粒子场、GPU 场景、氛围背景。

---

# A. UI Motion｜交互动效

## FMV-STATUS-001 · 生命周期状态变形（Lifecycle Status Morph）
别名：Status Mark、任务完成变勾、progress-to-check。  
读取：[motion/status-mark.md](motion/status-mark.md)

## FMV-NAV-GOOEY-001 · 胶质导航凝聚（Gooey Selection Burst）
别名：GooeyNav、液态导航、气泡导航。  
官方网址：https://www.reactbits.dev/c/components/gooey-nav  
读取：[motion/gooey-nav.md](motion/gooey-nav.md)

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

## FMV-DISCLOSURE-TODO-001 · Todo 弹性展开箭头（Todo Disclosure Chevron）
别名：Todo Chevron、清单展开箭头、Accordion Arrow、Disclosure Arrow、下箭头旋转上箭头。  
读取：[motion/todo-disclosure-chevron.md](motion/todo-disclosure-chevron.md)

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


## FMV-GLASS-REFRACTION-001 · 光学折射玻璃
来源 AndroidLiquidGlass / Backdrop；读取：[motion/glass-refraction-backdrop.md](motion/glass-refraction-backdrop.md)
## FMV-GLASS-HAZE-001 · Haze 背景动态模糊
读取：[motion/glass-blur-haze.md](motion/glass-blur-haze.md)
## FMV-SPATIAL-PAGE-001 · 纸页透视翻转
参考 skydoves/compose-animations；读取：[motion/spatial-folded-photo.md](motion/spatial-folded-photo.md)
## FMV-PHOTO-DRAG-001 · FoldFrame 照片抬升排序
读取：[motion/foldframe-magnetic-grid.md](motion/foldframe-magnetic-grid.md)
