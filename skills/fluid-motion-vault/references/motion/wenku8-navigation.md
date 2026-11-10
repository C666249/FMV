# Wenku8 Flutter v0.5.6 · 底栏、顶部常驻与页面交换

**来源**：原作者 [mikufoxxx/Wenku8_Flutter](https://github.com/mikufoxxx/Wenku8_Flutter)，固定源码 commit `24a31d15093fbdab2131872fcfbd97d1801da98d`。这是 **documented reference**：只保存 Motion DNA / 映射 / 移植说明；没有在 FMV 中复刻或复制原项目源码；真机行为不标 verified。

**设计主张**：常驻导航处在独立的 Chrome 层；内容可以移动，但底部选择器、状态栏与触摸目标不可随内容飞走。

**共性约束**：保留 Object Identity；从当前 presentation state 中断并 Retarget；Reduced Motion 下保留功能但去掉空间性弹动；正文/按钮仍具可访问性；不要在独立胶囊/菜单/列表中重复采样造成性能浪费。

## FMV-WK8-NAV-001 · 弹性玻璃 Dock（Elastic Glass Dock Selection）

- **对象 / 入口**：`GlassDock / _position / _press / _stretch`；**触发**：底部 Tab 选中或重新选中。
- **状态 / 变形**：用 position、press、stretch 三个 unbounded controller 和 membership 时钟分离位移、压力、变形；新触摸打断旧 SpringSimulation，不冻结导航。。
- **Motion DNA**：2–5 栏主导航
- **适用**：无业务意义的长弹性轮播；目标改变时先回原点再启动；**避免**：Flutter 使用 SpringSimulation + AnimatedBuilder；移动端把选中和重选回到顶部视作不同事件。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/glass_dock.dart:43-215](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_dock.dart#L43-L215)。

## FMV-WK8-NAV-002 · 速度驱动液体尾流（Velocity Meniscus Stretch）

- **对象 / 入口**：`_move / _stretch`；**触发**：按住底栏滑动 → 放开。
- **状态 / 变形**：变形由瞬时速度而非累积位移驱动；target=(speed×.028) 限幅，停手后回零；换方向时液面尾流同步换向。。
- **Motion DNA**：需要拖拽预览的液态 Dock
- **适用**：纯点击 Tab 也强制播放夸张尾流；**避免**：保留速度采样/阻尼和短回位，长按取消/滚动冲突要可中断。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/glass_dock.dart:236-355](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_dock.dart#L236-L355)。

## FMV-WK8-NAV-003 · 选中项共用玻璃透镜（Shared Dock Selection Lens）

- **对象 / 入口**：`DockSelectionLens`；**触发**：Tab 指向另一项目。
- **状态 / 变形**：共用透镜覆盖在连续底面之上，位置随选中索引移动；触控在独立前景处理，别让折射层抢事件。。
- **Motion DNA**：底栏当前项提示
- **适用**：每个 Tab 内独立生成一个新的透镜；**避免**：布局中透镜的 motion value 与选中 ID 单源同步，透明材质实现可降级。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:808-833](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L808-L833)。

## FMV-WK8-NAV-004 · 保留页面的斜向换片（Retained Pane / Diagonal Archive Plane）

- **对象 / 入口**：`_tabPlane / RetainedPane / ArchivePlaneTransition`；**触发**：切换发现/书架/本地页。
- **状态 / 变形**：已访问页面保持 Element、滚动控制器和对象身份，incoming 使用带斜边 ClipPath + (-24,+12) 初始位移，outgoing 小幅移开；不是页面完全重建。。
- **Motion DNA**：大列表 Tab 切换和轻微晃动感
- **适用**：把整个页面都缩放、同时重置滚动位置或让玻璃层形变；**避免**：Flutter RenderProxyBox 仅改绘制/命中；Compose 保留 destination state 并跨屏协调。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/pages.dart:522-580](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L522-L580)。

## FMV-WK8-NAV-005 · 毛玻璃固定顶栏（Frosted Sticky Header + Feather Edge）

- **对象 / 入口**：`ArchiveHeaderBar / FrostedHeader / GlassHeaderLayout`；**触发**：正文滚动穿过顶栏。
- **状态 / 变形**：顶栏 56px 操作层配合状态栏填充与渐淡 feather；标题居中采用独立 MultiChildLayout，不受左右按钮数量影响；背景模糊不截断命中。。
- **Motion DNA**：读书详情、下载中心、长目录
- **适用**：顶栏跟随内容滚走、重复 Blur、横向操作挤掉标题；**避免**：把顶栏放 Stack 上层，SafeArea 与系统 insets 分开处理；保留 accessibility focus。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:410-559](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L410-L559)。

## FMV-WK8-NAV-006 · 底栏下沉边缘过渡（Dock Underlay / Bottom Safe-Area Feather）

- **对象 / 入口**：`DockUnderlay`；**触发**：内容滚至 Dock 后面或手势区域。
- **状态 / 变形**：渐变模糊在 Dock 下方做连续边缘过渡；不增加透明的点击阻挡层，主内容可以安全滚到 Dock 上方。。
- **Motion DNA**：常驻底栏的页面、沉浸阅读页
- **适用**：将底部直接盖一整块不透明白板，遮挡内容；**避免**：分层：视觉渐变 IgnorePointer，实际导航不被遮盖，按安全区计算保留高度。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/app_ui.dart:564-587](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L564-L587)。

## 集成验收（Acceptance Criteria）

1. 使用原项目的实际入口验证触发对象、正反向动作和滚动中重入；不把源截图误当作动效录屏。
2. 连续点击两次、快速返回、切换方向、屏幕旋转和大字体下不跳点、不掉焦点、不丢内容。
3. Reduce Motion 开启后所有状态仍可到达；重复 30 次后无重复 Overlay、未释放 ticker、遮挡层或滚动重置。
4. 性能等级仅为源码分析，没有跨平台复刻与手机 FPS/电量实测；若要 App Forge 可执行组件，请另建源码/测试并提升 level。
