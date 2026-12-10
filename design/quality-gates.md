# Product Quality Gates · 禁止用“炫”代替品质

## P0 全程无弹跳、无闪烁门禁（FMV-NO-JUMP-FLICKER-001）
必读 [全程视觉连续规则](shared/continuous-motion-contract.md)。逐帧检查开始前、开始、途中、最后运动帧及停稳后至少两帧；任何闪白、图标单帧消失、重复显影、位置/尺寸/颜色突变、过冲和二次弹跳均判失败。验证真实像素交接和同一视觉所有权；源码检查与实际录屏验收分开。默认采用单调有界、无回弹轨道，旧案例弹性参数只作历史参考。

## P0 默认 UI 门禁
[FMV-DEFAULT-UI-001](shared/default-ui-contract.md)：所有勾号新出现时检查沿真实路径绘制而非瞬发；输入框检查柔和渐变、无硬描边圆角及常态轻柔阴影；业务弹窗检查自定义视觉与真实取消/错误/重试/焦点。平台强制权限、安装、UAC 等可信安全界面保留。记录未测试项，静态检查不等于真机。

## 交付等级
- **reference-only**：有来源、行为说明，未做独立可用组件。
- **web-demo / web-demo-simulated**：浏览器中可运行；可能用模拟数据，严禁当成真实生产服务。
- **extracted-beta**：有从原项目隔离的代码，尚未完整设备/业务回归。
- **verified**：给出设备/浏览器矩阵、日期、测试报告、性能记录与对应 SHA 才能宣称。

## 必过体验门槛（适用于所有新应用）
| 领域 | 检查项 |
| --- | --- |
| Information hierarchy | 主要动作一眼可见；题干与答案字重/颜色足够，长文章行宽宜 ≤ 68ch |
| Density & layout | Android 360–430dp、桌面 1280/1440 布局没有无意义的大块空白、横向滚动或文字截断 |
| Navigation | 底部操作栏固定，返回后滚动状态不丢失，浏览器前进/后退正确 |
| Motion | 运动可打断、容器高度连续、无突变/回弹/闪烁；Reduced Motion 不阻塞交互 |
| Accessibility | 控件可键盘操作，焦点可见，触控热区 ≥ 44dp，弹层具备焦点管理 |
| Performance | 常用页面和手势目标流畅；GPU 背景离屏/后台降频；记录实际设备测量数据，勿虚构 60fps |
| State | loading/done/error/cancelled 有真实语义，删除与危险操作可确认/恢复 |
| Isolation | Stable 的播放/记账/数据库/通知/无障碍链不在纯 UI 改造中被重构 |
| Verification | 单测 + 浏览器交互 + Android 真机，至少保留最小回归报告与未验证清单 |

## 推荐审查节奏
1. **设计准备**：选 Page Pattern → Apple Fluid 决定字体/层级/排版 → tokens 映射品牌；用 FMV 选交互而不是堆满动画。
2. **原型审查**：模拟 390×844、360×780、1440×900；覆盖滚动很长/数据为空/网络失败/字号增大。
3. **源码拆分**：不要直接复制 Lunaxy 超大 Activity 或 Nexa 超大 HTML；提炼成独立模块，保留来源与依赖信息。
4. **测试/验收**：`npm test` + 交互截图 + 真机验证；每一项把「通过 / 未测 / 失败」写清楚。
5. **发布前复核**：禁上传敏感数据、密钥、未经许可的第三方源码；GitHub 私有仓库保护。


## P0 Icon Geometry Gate（FMV 3.2.1）

- 所有功能图标不得是 Unicode/Emoji/字符、HTML 实体或 CSS `content` 字符；使用 CSS 双边框、SVG/Canvas/CustomPainter/VectorDrawable 或几何一致的 vector 资产。
- Nexa Disclosure 强制 8×8、2px 双边线、固定自身中心 180° 旋转、420ms 无回弹连续停稳；不允许字符箭头、两个上下字形互换。
- 展开箭头与抽屉同步；Reduced Motion 保留几何状态，aria-expanded/触控/焦点保持正确。
- 代码静态回归由 `tests/validate_icon_policy.py` 检查；真机视觉通过后方可标 verified。


## P0 Pointer Focus / Press Gate（Web 与 App 共用，2026-11-13）

- 鼠标点击和手机触摸后不得残留阴影矩形框；不得以 `box-shadow` 或 `filter:drop-shadow` 创建持久焦点光晕。检查 `:active`、`:focus`、`:focus-visible`、tap highlight、伪元素、共享 Thumb。
- 可选物理按压 0.95–0.98 缩放 + 160–240ms 复位，或共享选中胶囊连续形变并无回弹停稳；按压状态必须在释放后结束。
- 只移除鼠标/触摸引起的额外装饰；Tab 键焦点仍清楚可见，改为扁平下划线/单边界，不采用阴影框。
- 检查 390×844 手机 + 1440×900 桌面、日/夜模式、快速切换、Reduce Motion。见 `design/shared/interaction-feedback.md`。


## P0 视觉化布局与图例避让（Chicago V21）

- 图表与地图的图例、悬浮控件不得覆盖可读的数据、横纵轴、刻度或触控区；手机应优先把图例退出绘图区，进入正常文档流。
- 首选图卡容器宽度（CSS Container Queries），不要单凭 User-Agent 或手机型号。可选项减少后，分段控件必须同步收窄。
- 检查坐标完整、投影比例不拉伸、颜色区间顺序不变；横向与竖向连续色条必须维护相同「低蓝高红」语义。
- 验收 360/390/430px、桌面窄侧栏与 1280/1440/1536px、浅深主题、长文字、视图快切。静态检查：`document.documentElement.scrollWidth <= document.documentElement.clientWidth`；窄屏：`legend.top >= plot.bottom - 1`。
- 不通过叠加 `!important`、藏刻度或缩小地图来伪修复；宽度变化不得重播全图入场。

参考：`design/web/cases/chicago-2011-v21-responsive.md`，通用 CSS：`packages/web/responsive-viz.css`。

## P0 Web navigation / responsive sidebar / visible-only reveal（PDV v0.3.1）

- 必须遵循 [Web interaction contract](web/navigation-viewport-contract.md)，浏览器 Back/Forward 与网页内返回按实际层级工作，恢复滚动/查询；根页允许正常退出。
- PC 与手机分别测试侧栏开→关→快速反向、关闭控件/遮罩/Escape/Back、断点变化；关闭后不能拦截背景。
- 检查首屏及后续屏幕滚动：实际可见的稳定 ID 才入场，离屏不播放，局部更新/返回/缩放不重播；不要用前 N 项或全页面刷新模拟。
- 360×780、390×844、430×932、1280×800、1440×900，实际浏览器检查；记录通过/未测/失败、截图或录屏、SHA。静态语法检查不能代替运行验收。

## P0 Content-first Web layout

- 工具类网页首屏只保留必要标识、核心操作与真实内容；禁止把重复宣传文案、解释性副标题、统计和无行动价值状态占据大块首屏。计数/帮助/来源按需展示，不牺牲错误提示、单位和无障碍状态。
- 验证 360/390/430px 和 PC：无需先滑过巨大标题区才看得到实际资源；同步、搜索、滚动动效不应重建未变化内容。以首屏截图和浏览器实测作为验收证据。

## P0 Immutable Web Release Gate

- [FMV-WEB-RELEASE-IMMUTABLE-001](web/release-version-contract.md) 为所有 Web 发布的必过规则。默认先判断 Version（UI、布局、动效、功能或交互逻辑的迭代，独立版本 URL 并冻结历史快照）、Content（新增学习题目、文章、作品或词汇等，独立内容 ID 与档案，更新内容索引而非复制网站）、Live（明确需要实时同步的目录，使用单独可变入口）。具体情况具体分析，用户当次明确要求优先；不得把已交付历史版本链接转向最新版。 旧版目录和资源 tree SHA 不变；旧入口、hash 与深链不自动转向新版。
- Version 发布前核对版本登记及冻结路径差异；运行 `node scripts/verify-web-release.mjs <base-ref> <head-ref> <frozen-path>...` 或等价检查。上线后同时打开新旧独立 URL、检查最终 URL、资源依赖与刷新，并记录未验证项。明确授权的 live 入口单列，不充当历史版本。

- Content 验收：内容 ID、schema、索引、独立链接、旧档案兼容性；不复制整站。Live 验收：只更新明确授权的可变入口，检查同步及冻结快照未变化。

## P0 Web 双端布局验收（Six V1.9）

- 手机、桌面响应式为所有网页默认要求，无需用户反复强调；能打开不等于双端适配。桌面应利用可用宽度，按任务重排多列/对照/侧栏，同时控制阅读行长；禁止将手机窄容器简单居中并留下无意义的大块空白。已有用户确认的手机样式不得因桌面优化退化。
- 全宽吸顶导航的背景覆盖视口左右边缘，不能露出底层色带或滚动正文；内部按钮的合理边距、圆角与动效保持独立。使用不造成横向溢出的背景延伸方式，区别于将所有控件硬拉满。
- 至少验证 360/390/430px 手机及 1280/1440/1920px 桌面，检查实际内容宽度、横向溢出、吸顶覆盖、滚动与交互、断点切换；记录真实浏览器截图/测试结果和未测试真机，不以 CSS 媒体查询或语法检查代替视觉验收。


## P0 连续生成式动效验收（FMV-CONTINUOUS-MOTION-001）
- [全局设计契约](shared/continuous-motion-contract.md) 是所有新动效的默认审查入口；先确认实际任务收益，允许无动画。
- 逐帧检查起点、过程、停稳和反向；笔画只沿图形路径推进，不误动画框；布局变化以真实几何驱动，不能以透明空白或父裁剪提前遮掉子项。状态反馈即时且不残留 hover；未变对象稳定挂载。
- 手势、返回、连续点击必须可中断，过期回调不得改状态；内容和指示器可独立时序。Reduced Motion 呈现准确终态；同一属性只有一个控制者。
- 知图式因果生长检查真实锚点、可见传播前沿、节点显形顺序与周围布局避让；不得仅给完整节点添加淡入。
- 测试区分纯数值、模拟、浏览器、原生/真机；没有录屏与性能记录不标 verified。记录不适用例，例如无收益的 Hero、整页重绘和过度回弹。
