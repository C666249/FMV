# FMV 常用组件

常用页直接读取本表，按正式 ID 关联仓库组件；简称用于搜索与调用。

| 简称 | 正式编号 | 来源 | Motion DNA |
|---|---|---|---|
| 空间轨道（三轴进动 / 三点 / 五点） | `FMV-ORBIT-MOTION-001` | Nexa 实验室 V4 | 相位连续、透视、独立材质、真实进度组合 |
| [仿真翻页 / 纸张卷曲](../skills/fluid-motion-vault/references/motion/reader-page-curl.md) | `FMV-READER-PAGE-CURL-001` | 刑诉原书阅读器 V0.10 | 斜轴起折，正背共用纸面坐标，跟手完成或收回 |
| AI Agent 呼吸球 | `FMV-AGENT-BREATH-001` | Nexa Stable 65 | 单球呼吸，真实等待状态，1.2s 周期 |
| PDV 搜索生长 | `FMV-WEB-SEARCH-MORPH-001` | PDV | 放大镜下沉、横向生长、逆序收纳 |
| GlassMatch 凝胶 Tab | `FMV-TAB-GLASS-GEL-001` | GlassMatch | 共享高亮片凝胶回弹 |
| 级项逐联 | `FMV-DISCLOSURE-CASCADE-001` | Nexa / Lunaxy | 真实高度、逐项释放、倒序收起 |
| Lexi 搜索幕布 | `FMV-SEARCH-GROW-CASCADE-001` | Lexi | 历史抽屉和幕布联动 |
| [共享元素转场](../skills/fluid-motion-vault/references/motion/shared-element-continuity.md#shared-element-projects) | `FMV-HERO-CONTINUITY-001` | FMV | 用项目名选原版场景 |
| 共享元素转场、Lunaxy Mini 到详情的五个元素 | `FMV-HERO-PLAYER-MULTI-001` | Lunaxy V169 | 同身份全部配对，各自落位、同步逆转 |
| Lunaxy 迷你播放器到播放详情的转场框 | `FMV-HERO-PLAYER-LANDING-001` | Lunaxy | 框与封面一起移动，完整归位后交接 |
| Lunaxy 歌单到歌单详情 | `FMV-HERO-PLAYLIST-001` | Lunaxy | 卡片、封面、标题共享，恢复原行 |
| 签到网页展开收起数据飞 | `FMV-WEB-SHARED-FLIGHT-001` / `FMV-WEB-CROSSFLIGHT-001` | WorkBuddy | 跟随重排实时测量，旧项收起和新项展开同步 |
| 原点生长弹窗 | `FMV-GLASS-ORIGIN-SHEET-001` | Lexi | 点击原点生成玻璃幕布 |
| Nexa 展开箭头 | `FMV-DISCLOSURE-TODO-001` | Nexa | 中心旋转 |
| 下三分之一渐显 | `FMV-WEB-REVEAL-ONCE-001` | PDV | 真实可视区渐显 |
| FlowLedger 橡胶 Tab | `FMV-NAV-LEDGER-TAB-001` | FlowLedger | 拉伸回摆归槽 |
| 果冻推挤 | `FMV-SELECT-JELLY-001` | FMV | 邻项真实让位 |
| 标签让位果冻 | `FMV-TAG-YIELD-JELLY-001` | Lexi | 相邻标签弹性让位 |
| 惯性卡片栈 | `FMV-CARD-SWAP-001` | FMV / Lunaxy参考 | 前卡退出、后卡补位 |
| 360° 学习卡 | `FMV-STUDY-DECK-360-001` | Lexi | 多方向甩飞 |
| 封面翻歌词 | `FMV-CARD-FLIP-001` | Lunaxy | 双面翻转 |
| 长按悬浮排序 | `FMV-DRAG-REORDER-001` | Lunaxy | 抬升跟手 |
| 邻项弹性让位 | `FMV-DRAG-YIELD-001` | Lunaxy | 连续补位 |
| 双档左滑 | `FMV-GESTURE-LEDGER-SWIPE-001` | FlowLedger | 橡皮筋两档 |
| 卡片右上飞出 | `FMV-CARD-LEDGER-FLIGHT-001` | FlowLedger | 弧线抛出 |
| 删除后连续补位 | `FMV-LIST-LEDGER-REFLOW-001` | FlowLedger | 稳定 ID FLIP |
| 惯性液面 | `FMV-GAUGE-SLOSH-001` | FMV | 阻尼液面 |
| 数字弹簧 | `FMV-NUM-COUNTER-001` | FlowLedger | 数字增长 |
| 点击原点水波 | `FMV-MODE-RIPPLE-MASK-001` | Lexi | 原点扩散 |
| Lexi 遮蔽条 | `FMV-MASK-SLIDE-001` | Lexi | 纸片滑移 |
| 星空粒子 | `FMV-BG-PARTICLES-001` | FMV | 漂浮粒子 |

## 区别、组合与 PDV v0.4.7 参数

以下补充保留上表的简称，并登记易混淆的组件区别。两个展厅读取同一份 MD；单个 ID 可有多个检索简称。

| 简称 | 正式ID | 源项目 | 区别 |
| --- | --- | --- | --- |
| PDV 搜索生长 | FMV-WEB-SEARCH-MORPH-001 | PDV v0.4.7 | 下沉250ms、横向210ms、提前重叠210ms、逆序420ms；不同于旧版顺序220/30/170/430 |
| 凝胶 Tab | FMV-TAB-GLASS-GEL-001 | GlassMatch / PDV | 同一高亮片移动和非对称圆角回弹；PDV 760ms，不做邻项推挤 |
| 果冻推挤 | FMV-SELECT-JELLY-001 | Lunaxy | 选中项膨胀，邻项真实横移让位；区别于仅移动高亮片 |
| 橡胶 Tab | FMV-NAV-LEDGER-TAB-001 | FlowLedger | 共享胶囊拉长、压扁和回摆；区别于凝胶圆角变形 |
| 拖拽橡胶分段 | FMV-SEG-RUBBER-001 | FMV / Lunaxy | 高亮片可拖拽，速度预测归槽与边界阻力 |
| 级项逐联 | FMV-DISCLOSURE-CASCADE-001 + FMV-DISCLOSURE-TODO-001 | Nexa / Lunaxy | 父容器真实高度生长，子项依次进入、逆序退出，几何箭头同步旋转 |
| 搜索幕布 | FMV-SEARCH-GROW-CASCADE-001 | Lexi | 搜索条横入、历史抽屉真实高度生长、级联与逆序回收 |
| 共享元素生长 | FMV-HERO-CONTINUITY-001 | FMV / PDV | 保留视觉对象身份，测量起终位置，生长到详情再逆向归位 |
| 惯性卡片栈 | FMV-CARD-SWAP-001 | Lunaxy / FMV | 前卡退出，后卡弹性补位；区别于四向学习卡 |
| 360° 学习卡 | FMV-STUDY-DECK-360-001 | Lexi | 任意角度甩飞、方向决定前后卡、首末边界阻尼 |
| 惯性液面 | FMV-GAUGE-SLOSH-001 | Arc Reader / Chicago | 固定容器内液面高度与速度双状态；不可整体缩放柱形冒充 |
| 数字弹簧 | FMV-NUM-COUNTER-001 | FMV / FlowLedger | 数字滚动/弹性计数，区别于单纯淡入替换文字 |
| 点击原点水波 | FMV-WEB-RIPPLE-001 | FlowLedger / FMV Web | 全屏主题以点击点扩散；区别于局部地图水波 |
| 学习模式水波 | FMV-MODE-RIPPLE-MASK-001 | Lexi | 模式刷新水波，词条遮蔽片继续独立滑移 |
| 下三分之一渐显 | FMV-WEB-REVEAL-ONCE-001 | PDV v0.4.7 | 按真实视口下1/3的滚动进度渐显，稳定 ID 首次触发 |
| 长按悬浮排序 | FMV-DRAG-REORDER-001 + FMV-DRAG-YIELD-001 | Lunaxy / FMV | 长按拾起、邻项提前让位、落位后提交顺序 |

## 材质系统

| 简称 | 正式 ID | 来源 | 区别 |
|---|---|---|---|
| Lume 液态玻璃 | FMV-MATERIAL-LUME-GLASS-001 | Lume Desktop / Studio | 折射、色散、Fresnel、暗边、实时采样；[V1 实验室](../docs/materials/lume-glass/v1/index.html) |

| Android 液态玻璃 / Lunaxy 玻璃调控室 | FMV-MATERIAL-ANDROID-GLASS-001 | Lunaxy V140 Lab 4 | 真实 GPU 折射、独立雾化、薄边、16 项扩展参数、7 预设；Lume 材质族原生适配，优先复用真实源码。 |

## AI Agent 输出组件

| 组件 | ID | 核心 |
|---|---|---|
| 呼吸球 | FMV-AGENT-BREATH-001 | 实际等待状态 |
| Compose Markdown | FMV-RICHTEXT-COMPOSE-001 | 原生 AST 富文本、链接 |
| 结构化选择表单 | FMV-AGENT-CLARIFY-001 | 单/多选、确认、取消、结构化回复 |
| 多块输出 / 图表与导图 | FMV-AGENT-OUTPUT-001 | 类型校验、局部可视化、PNG/CSV |
| 本地文件生成 | FMV-AGENT-ARTIFACT-001 | DOCX/PDF/HTML/MD/JSON/TXT/CSV/PNG |
| 本地行为统计 | FMV-AGENT-ACTIVITY-001 | 真实事件、周期聚合、数据覆盖 |
