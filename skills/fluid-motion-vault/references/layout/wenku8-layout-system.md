# Wenku8 页面设计系统｜Editorial Archive Layout DNA

**定位**：这是 FMV 的页面级版式参考，不是把 UI 用多个大玻璃卡片复刻。固定源码基线：[`mikufoxxx/Wenku8_Flutter@24a31d1`](https://github.com/mikufoxxx/Wenku8_Flutter/tree/24a31d15093fbdab2131872fcfbd97d1801da98d)。与现有 `design/page-patterns.md`、`FMV-WK8-*` 互补：版式负责「怎么组织」，Motion 负责「怎么运动」。

## 0. 原版视觉语法（Design Tokens as Evidence）

| Token | 原版观察 | 为什么有效 |
|---|---|---|
| `ArchiveDesign.background` | 暖纸色 `#F4F3EF` | 与内容墨字形成温和对比，弱化玻璃的冰冷数码感 |
| `ArchiveDesign.surface` | `#FDFCFA` | 卡片与底纸相近但不相同，边线而不是大阴影分层 |
| `panelRadius` | `4.0` | 偏出版/档案审美，而非所有卡片都 24px 大圆角 |
| `coverRadius` | `3.0` | 封面保持书本/纸品特征 |
| `ArchiveCode` | 单色小字号等宽字、字距约 1.05 | 为章节、目录、英文编号建立第二视觉通道 |
| `ArchiveMasthead` | 约 23px 粗标题 + 很小的 code | 核心内容永远先被看见 |
| `ArchiveSection` | code → 细线 → 小终止方块 → 18px 标题 | 小构件维持章节和进度，不依赖卡片堆叠 |
| `FrostedHeader` | 固定约 56px 主工具栏 + blur feather | 标题/返回键固定，内容滑动通过它 |
| `NovelMotion` | press `120ms` / enter `420ms` / exit `320ms` | 给所有小组件统一「短促但略弹」的节奏 |

[源码：配色、半径、标题、短编号](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_design.dart#L1-L237) · [源码：Header 与底部材质](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L410-L587) · [源码：全局运动节奏](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L17-L40)

**重要**：这些数值是原项目的案例值，不是跨 App 必须固定的 Token；先继承对象关系，再按品牌重新配色。

## 八条可以跨项目复用的布局原则

### L1 · 一本书 / 一个任务只设一个视觉主轴

图书详情把封面、书名、作者、在线/本地状态按阅读顺序组织；下方用「简介 / 目录」分区。不要把每一句元数据都包成不同大卡片。适用于小说阅读器，也适用于记账应用中的当日总额与流水详情。

### L2 · 出版型信息编排代替重复的装饰卡

顶层标题（masthead）→ 英文档案码（code）→ 细线和注册小方块（rule）→ 章节标题（section）→ 内容（body）。一个清晰的语义序列比四个无意义的大方框更高级。参考 [`ArchiveSection`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_design.dart#L154-L236)。

### L3 · 用「纸」承载内容，用「玻璃」承载操作

正文和书目使用不透明、强可读底面；Glass 主要用于顶部导航、底部 Dock、选中胶囊与模态菜单。不要在玻璃上叠玻璃，更不要给长文本加持续折射。参考 [`LiquidGlass`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L663-L808) 与 [`ContentPanel`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L1371-L1432)。

### L4 · 固定 Chrome 和滚动内容分离

`GlassHeaderLayout` 用 Stack 上层盖住可滚动页面；`FrostedHeader` 处理状态栏与下沿 feather；`DockUnderlay` 是 IgnorePointer 的视觉层。控制区不应被列表内容带着晃。参考 [`GlassHeaderLayout`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L473-L587)。

### L5 · 页面交换保留旧位置，不重建用户的阅读上下文

`RetainedPane` 持续保存 tab state；`LibraryWorkspace` 在宽屏复用同一浏览页的 Element，仅改变布局空间。页面动画是视觉叙事，不等同一次重新加载数据。参考 [`_tabPlane`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L522-L582) 与 [`LibraryWorkspace`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/library_workspace.dart#L79-L239)。

### L6 · 真正的连续动画必须改变几何，而不是只改变 opacity

搜索按钮打开为横向实体宽度变化；封面从源 Rect 飞向目标 Rect；玻璃菜单从正确的按钮 RenderBox 长成面板。视觉层的 `transform`、`clip`、`scale` 要与交互 hit test 一起变。参考 [`_expandedSearchHeader`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/pages.dart#L827-L902)、[`GlassMenuStretch`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L687-L877)。

### L7 · 统一时钟，不统一运动幅度

页面进入、标题短编号、分隔线和内容卡片使用同一总体时间轴，但分别用自己的窗口、行数和方向；不要让每个元素同时全幅飞入。参考 [`ArchivePart`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/archive_motion.dart#L31-L69) 和 [`LoadedContentSequence`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/motion_ui.dart#L1193-L1311)。

### L8 · 约束优先：大字号、狭屏、安全区和 Reduced Motion 不能成为例外

标题缩放适配有限宽度，search 的 segmented control 按系统 TextScaler 重算高度；Chrome 跟系统 insets 对齐，长内容滚动到 Dock 下保留空间；`MediaQuery.disableAnimationsOf` 关闭弹性但不关闭按钮功能。参考 [`ArchiveHeaderBar`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/app_ui.dart#L410-L469)、[`AppGlassSegments`](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/glass_controls.dart#L282-L371)。

## 页面骨架示例（从结构而非视觉照搬）

### 图书 / 作品详情

```text
固定顶部 Chrome（返回 · 标题 · 主要入口）
     ↓
实体主视觉（封面） 书名/作者/状态
     ↓
短编号 / 分割线 / 小方块
     ↓
简介（内容不透明、密度可扫描）
     ↓
目录（长列表，懒加载）
固定底部操作（加入书架 / 开始阅读）
```

### 搜索工作区

```text
原顶部搜索按钮 → 连续伸展成完整输入条
                  ↓
       Segmented (书名 作者 标签 ID)
                  ↓
       独立滚动结果页（保存浏览状态）
                  ↓
           底部 Dock 做模式交接
```

### 设置页面

```text
常驻 Header → Section Code / Title
            → 关键常改选项（直接可操作）
            → 依赖选项分组（需时原位展开）
            → 危险动作单独隔离
```

## 与已有 FMV Pattern 的边界

- `FMV-WK8-NAV-001`（原版 GlassDock）不直接替换 `FMV-SEG-RUBBER-001` 或 `FMV-NAV-LEDGER-TAB-001`；先比对是否需要可拖拽液体流动、仅点击或原生 Kotlin。
- `FMV-WK8-MOTION-003`（局部 dependent option）不是 Todo 的 `FMV-DISCLOSURE-CASCADE-001`（多行级联抽屉）。
- `FMV-WK8-COVER-001/002`（同一封面的空间飞行）不是 `FMV-CARD-FLIP-001`（卡片正反面常驻翻转）。
- 设计规则不替代动画源代码；跨端重做应先读 `references/mobile-porting.md`。

## 布局/性能验收

- 360–440dp 手机首屏能定位主动作；正常字号与 200% 字体缩放时标题和底栏操作不互相覆盖。
- 随机切换 5 次 Tab、触发 3 次搜索与快速返回，滚动、焦点与 Hero identity 都稳定。
- 动画执行期间无 duplicate blur surface、无 Overlay 滞留、无 skeleton 回闪、无重建全量数据列表。
- 降低动态效果时，视图不丢内容、按钮仍可操作；动画时长和刷新率不得凭静态源码宣称达标。
