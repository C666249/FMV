# Wenku8 Flutter v0.5.6 · 封面飞行、书架深度与物理滚动

**来源**：原作者 [mikufoxxx/Wenku8_Flutter](https://github.com/mikufoxxx/Wenku8_Flutter)，固定源码 commit `24a31d15093fbdab2131872fcfbd97d1801da98d`。这是 **documented reference**：只保存 Motion DNA / 映射 / 移植说明；没有在 FMV 中复刻或复制原项目源码；真机行为不标 verified。

**设计主张**：把书封面当作物理上同一本书；封面从原位置飞到详情而非消失后换一张，图片解码与页面路径互不打断。

**共性约束**：保留 Object Identity；从当前 presentation state 中断并 Retarget；Reduced Motion 下保留功能但去掉空间性弹动；正文/按钮仍具可访问性；不要在独立胶囊/菜单/列表中重复采样造成性能浪费。

## FMV-WK8-COVER-001 · 封面同一身份飞向详情（Shared Cover Hero Rect Flight）

- **对象 / 入口**：`PaperCoverRectTween / CoverHeroTag`；**触发**：点一本书 → 进入详情。
- **状态 / 变形**：保留来源书封 identity、路径按当前和目标的 Rect 插值；终点从实际 RenderBox 坐标计算，openDetail 只传选中封面的 tag。入场 1000ms、返回 840ms 为原版全局 motion 值。。
- **Motion DNA**：书架、搜索结果、收藏→图书详情
- **适用**：把封面缩小成中心点或只做 fade；多个同书封面互相匹配错误；**避免**：Flutter Hero(createRectTween) + stable tag；其他平台用 shared-element/overlay，但要能处理返回。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/motion_ui.dart:105-168](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L105-L168)。

## FMV-WK8-COVER-002 · 封面纸张弯曲与落位（Paper Cover Bend / Landing Settle）

- **对象 / 入口**：`PaperCoverFlight / PaperCoverBend / PaperCoverRender`；**触发**：封面飞行接近落位 → 微弯回弹。
- **状态 / 变形**：不仅插值外框：在 RenderProxyBox 以约 17 条采样列模拟平面弯折和边沿接触；起止位置恢复平坦，视觉上的轻微抖动来自空间弯折/收敛，而非随机 shake。。
- **Motion DNA**：高品质书封入详情、专辑封面
- **适用**：把 live text 和 glass 一并做高耗费 3D 网格变形；**避免**：只对封面位图层弯折，静止后不保留 ticker；低性能和 Reduced Motion 退化为平面 Hero。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/motion_ui.dart:264-682](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L264-L682)。

## FMV-WK8-COVER-003 · 斜视角与遮挡同轨（Cover Plane & Occlusion Continuity）

- **对象 / 入口**：`PaperCoverPlane / occlusionFromHero`；**触发**：从倾斜书架封面飞向平面详情。
- **状态 / 变形**：源封面的四角、缩放/透视和裁剪遮挡投影均由当前 transform 推导，避免飞行第一帧突然变成平板矩形。。
- **Motion DNA**：3D 书架 → 2D 详情、边缘裁切卡片
- **适用**：仅测封面尺寸却忽略父层矩阵与安全区；**避免**：先计算全局坐标变换和 clip，再做目标插值；Web 使用 DOMMatrix 或统一 overlay coordinate space。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/motion_ui.dart:173-263](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L173-L263)。

## FMV-WK8-COVER-004 · 图片真正解码后才入场（Decoded Cover Arrival / No Skeleton Flash）

- **对象 / 入口**：`CoverArrival`；**触发**：封面图片加载完成 → 替代占位。
- **状态 / 变形**：先等真实 decode frame；首帧到达后 420ms 斜向 plane/fade，已呈现的同一 bytes 使用 Expando 标记避免复活 skeleton；若页面 Hero 尚未完成则延后。。
- **Motion DNA**：网络封面、列表复用、详情首开
- **适用**：每次滚出再滚回都重新播放从 0 到 1 的封面动画；**避免**：Flutter frameBuilder/listenable 与 route status 联动，保留 gapless playback；禁止闪回占位图。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/cover_arrival.dart:9-165](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/cover_arrival.dart#L9-L165)。

## FMV-WK8-COVER-005 · 立体书架波浪与轮播（3D Shelf Wave / File Carousel）

- **对象 / 入口**：`ArchiveFileCarousel / _WavePose`；**触发**：横向浏览书封 → 中心书本抬升/偏转。
- **状态 / 变形**：场景用稳定 index 与选中位置计算每本书的 offset、depth 和可见面；倾斜摆放由渲染层统一处理，不把每本封面重排成独立新卡。。
- **Motion DNA**：封面密集的媒体库、实体书架视觉
- **适用**：普通统计表/信息列表套 3D 书架妨碍扫描；**避免**：移动端优先预计算可见几何，只重绘 RenderObject；轻性能模式退化 Flat Carousel。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/archive_wave.dart:24-770](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_wave.dart#L24-L770)。

## FMV-WK8-COVER-006 · 惯性滑行与精准停格（Friction → Detent Snap）

- **对象 / 入口**：`ArchiveScrollSimulation`；**触发**：滑动书架后松开。
- **状态 / 变形**：先按惯性速度 coast，再用保持同一位移/速度的有限 cubic landing 到精确书位，参数 dragRate=4.4、ω=12；阻止过冲再逆向回跳。。
- **Motion DNA**：书架按书本停格、横向照片排
- **适用**：每次松手硬触发与手指无关的居中动画；**避免**：保留 release velocity 与 pitch，轴向和触摸阻尼要随 DPR/屏幕调整。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/archive_scroll_simulation.dart:7-93](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_scroll_simulation.dart#L7-L93)。

## FMV-WK8-COVER-007 · 封面可视区预热（Viewport-Aware Cover Prewarm）

- **对象 / 入口**：`_LazyArchiveCover`；**触发**：临近下一本封面进入可视区。
- **状态 / 变形**：封面图按当前可见区预热解码；控制器在生命周期变化时更新，避免连续滑动中大量同步加载造成帧抖。。
- **Motion DNA**：封面较多的书架/专辑库
- **适用**：把整库大图一次性解码进内存；**避免**：视窗预取 + 尺寸受控 cache；优先保证转场用到的源图已解码。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/archive_wave.dart:948-1089](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_wave.dart#L948-L1089)。

## 集成验收（Acceptance Criteria）

1. 使用原项目的实际入口验证触发对象、正反向动作和滚动中重入；不把源截图误当作动效录屏。
2. 连续点击两次、快速返回、切换方向、屏幕旋转和大字体下不跳点、不掉焦点、不丢内容。
3. Reduce Motion 开启后所有状态仍可到达；重复 30 次后无重复 Overlay、未释放 ticker、遮挡层或滚动重置。
4. 性能等级仅为源码分析，没有跨平台复刻与手机 FPS/电量实测；若要 App Forge 可执行组件，请另建源码/测试并提升 level。
