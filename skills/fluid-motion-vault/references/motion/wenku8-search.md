# Wenku8 Flutter v0.5.6 · 搜索展开、字段切换与结果连续性

**来源**：原作者 [mikufoxxx/Wenku8_Flutter](https://github.com/mikufoxxx/Wenku8_Flutter)，固定源码 commit `24a31d15093fbdab2131872fcfbd97d1801da98d`。这是 **documented reference**：只保存 Motion DNA / 映射 / 移植说明；没有在 FMV 中复刻或复制原项目源码；真机行为不标 verified。

**设计主张**：搜索是从顶栏延展出来的临时工作模式，而不是突然跳入另一张页面；搜索字段、键盘、结果与底栏必须按同一个状态机协调。

**共性约束**：保留 Object Identity；从当前 presentation state 中断并 Retarget；Reduced Motion 下保留功能但去掉空间性弹动；正文/按钮仍具可访问性；不要在独立胶囊/菜单/列表中重复采样造成性能浪费。

## FMV-WK8-SEARCH-001 · 搜索键横向生长（Search Icon → Full-width Jelly Bar）

- **对象 / 入口**：`_openSearch / _closeSearch`；**触发**：点击搜索按钮 → 顶栏全宽输入。
- **状态 / 变形**：宽度从 46 伸至父级宽度；expansion 曲线与 sin(3πt)(1−t)² wobble 叠加少量横纵逆向缩放；输入区通过 OverflowBox 维持稳定布局，不在中途反复重排文本。。
- **Motion DNA**：顶部轻量搜索入口
- **适用**：只对搜索框做 opacity 的伪展开；键盘先弹导致 UI 跳动；**避免**：延迟焦点到展开就绪，反向可关闭，动画降级则即时就绪。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/pages.dart:408-468](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L408-L468)。

## FMV-WK8-SEARCH-002 · 书名/作者/标签平滑切换（Search-field Segmented Selection）

- **对象 / 入口**：`_searchTabs / _selectSearchField`；**触发**：点击书名、作者、标签、ID。
- **状态 / 变形**：AppControls.segments<BookSearchField> 用原生 GlassSegments 选中胶囊从旧位置连续移到新位置；更改字段时结束输入法焦点并更新查询语义。。
- **Motion DNA**：搜索下方的分类条
- **适用**：每个按钮单独放大缩小却没有共享高亮；切换字段未同步输入提示；**避免**：把分类值作为唯一状态源，保留文字缩放测量与低延迟触觉反馈。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/pages.dart:937-966](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L937-L966)。

## FMV-WK8-SEARCH-003 · 历史查询回填（Search History Recall Without Route Jump）

- **对象 / 入口**：`_recallSearch`；**触发**：点击搜索历史条目。
- **状态 / 变形**：复用同一 TextEditingValue 与 search feed，不离开搜索工作模式；回填选择范围后隐藏键盘，让结果自然更新，保持顶栏对象身份。。
- **Motion DNA**：搜索历史、最近关键字、已筛选书名
- **适用**：点击历史项直接创建另一层搜索页面、遗失键盘/scroll 状态；**避免**：借用搜索状态模型，确保 back/清除与异步结果取消一致。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/pages.dart:469-503](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L469-L503)。

## FMV-WK8-SEARCH-004 · 保留主页的搜索叠层（Search Plane Overlay / Retained Home）

- **对象 / 入口**：`_buildWorkspace / ArchivePlaneTransition`；**触发**：展开搜索 → 展示筛选结果 → 收回。
- **状态 / 变形**：搜索结果使用独立 ScrollController 和 ArchivePlane，保留底层 Tab 状态；顶部搜索工具栏与结果层以统一时间线进场，底部 Dock 随模式交接不重复渲染。。
- **Motion DNA**：带常驻底栏的搜索/浏览应用
- **适用**：同时让主页和搜索页接受点击；展开/收起时滚动位置跳变；**避免**：用 IgnorePointer/ExcludeSemantics/HeroMode 控制两层可交互窗口，不延迟真实查询业务。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/pages.dart:599-819](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L599-L819)。

## 集成验收（Acceptance Criteria）

1. 使用原项目的实际入口验证触发对象、正反向动作和滚动中重入；不把源截图误当作动效录屏。
2. 连续点击两次、快速返回、切换方向、屏幕旋转和大字体下不跳点、不掉焦点、不丢内容。
3. Reduce Motion 开启后所有状态仍可到达；重复 30 次后无重复 Overlay、未释放 ticker、遮挡层或滚动重置。
4. 性能等级仅为源码分析，没有跨平台复刻与手机 FPS/电量实测；若要 App Forge 可执行组件，请另建源码/测试并提升 level。


## Arc Reader 搜索 Tab 四选项案例

改版 Arc Reader 录屏演示了「书名 / 作者 / 标签 / ID」切换时的选中胶囊平滑迁移、输入框 placeholder 更新，以及结果区短暂骨架加载状态。复用本组 `FMV-WK8-SEARCH-002` 和 `FMV-WK8-GLASS-008`，不要把加载 skeleton 或网络延迟写进 Tab 胶囊的动画曲线。详见 [Arc Reader 录屏分析](../case-studies/arc-reader-search-segment.md)。录屏不能确认具体源码参数与触觉反馈。
