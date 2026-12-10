# FMV-CONTINUOUS-MOTION-001 · 连续生成式动效设计体系（P0）
2026-12-08 · 用户核心审美与通用设计能力。适用于全库所有平台、新页面/应用、现有组件适配与新增收录；不是新的一套固定 UI 模板。与 FMV-DUAL-USE-001、FMV-TRANSFER-WORKFLOW-001、原版复刻规范并行。用户明确指定原版或具体参数优先。不要为了满足本规范而修改已锁定的生产项目。

## P0 · 全程视觉连续与无弹跳、无闪烁（2026-12-10 用户确认）

**FMV-NO-JUMP-FLICKER-001**：所有动效和转场（Web、Android、桌面及其他平台）从起始、过程到终点及完成后的稳定帧，均不得出现非连续位移、突然缩放、亮暗闪变、空白帧、重复图层闪现、过冲、回弹或二次跳动。物理感来自连续速度、阻力、真实形变与空间让位，而不是弹跳。默认使用单调、无越界的运动轨道；从静止到静止可用 minimum-jerk，禁止把旧组件的 spring/overshoot 参数机械复用。用户明确要求特殊表现时才单独评估，仍不允许闪烁和意外跳动。本规则覆盖旧案例中默认推荐回弹/过冲的参数；保留原始档案作历史参考，不批量修改已锁定的生产项目。

- **起始**：先测量当前可见几何、颜色、透明度、裁剪、字形基线和变换矩阵，再改布局；首帧等于点击前的 presentation state。禁止先移除来源、重置进度、清空容器或从默认坐标闪现。
- **过程**：同一逻辑对象、同一视觉所有权、同一属性单一控制者；相关轨道共享时间，尺寸、旋转、染色、占位、标题让位逐帧连续。禁止重建稳定节点、瞬间换图标、重复触发、反向追赶或过冲回拉；允许真实手势控制改变方向。静止起步和落位使用连续速度，停稳速度趋零。
- **终点**：最后动画帧必须和第一静态帧的真实像素状态一致（位置、未旋转真实尺寸、角度、路径、填充、描边、颜色、透明度、裁剪和层级）。优先同一个实际 SVG/View/DOM 节点全程存活；不要在最后一帧删除代理再显示目标。必须跨层交接时，先验证目标已布局、已绘制且视觉完全匹配，再完成单一所有权交接；不得靠双层重叠或透明空帧掩盖不匹配。禁止动画完成后清除 transform、fill、opacity 或 class 导致重新绘制或跳回；仅清理不改变终态的资源。
- **中断与重定向**：从当前 presentation state 继续；旧回调无权重置新状态，返回/旋转屏幕/滚动/连续点击后不残留代理或隐藏目标。Reduced Motion 直接正确终态，不闪白。
- **验收**：逐帧检查触发前一帧、首帧、途中、最后运动帧、后续至少两帧稳定画面；检查连续点击、反向、滚动/键盘、深浅主题与低帧率。数值层检查 s(0)=0、s(1)=1、单调有界、静止端点速度为零；像素层检查图标中心、真实尺寸、色值、alpha、层级和空白帧。源码或单元测试通过不能替代实际设备录屏验收。

**真实反例：Nexa 1.0.96 历史置顶图钉**。用户反馈飞行结束只有图标闪一下。源码存在独立飞行 SVG 在结束时移除、静态 SVG 同步显现的双节点交接风险；之前还存在使用旋转后外接矩形作为尺寸造成落位瞬间缩小的问题。1.0.97 改为直接驱动最终可点击的 SVG，固定局部锚点、共享 620ms minimum-jerk 时间轴、原始 19→16px 尺寸连续缩放、渐进染色、结束保留同一节点及同一终态变换。[修复提交](https://github.com/C666249/Nexa/commit/976d9d5a6b1a17f7afd1431db9aaadfbe9762cd4)。这是源码已修复/专项检查通过的案例，尚未真机复验，不标记为视觉 verified。可迁移到 Tab 指示器、勾选、菜单展开、共享元素转场、卡片/封面落位、计数器及页面进出。

## P0 默认控件具体化
[FMV-DEFAULT-UI-001](default-ui-contract.md) 为本契约的强制默认控件子规范：勾号新选中沿真实路径画出、仅路径动画；输入框柔和渐变实体浮起；业务弹窗自定义材质（平台强制安全确认例外）。

## 1. 核心要求
用户偏好：动画有过程、有生长感、连续感、物理感，适合时具有真实笔画感，而不是瞬发、瞬间替换。目标是让变化的发生、因果与停稳可感知；不是把所有界面动起来。业务状态立即正确，视觉运动独立。无意义的动画、刻意的 Hero、阻塞读题和输入、重复播放、动效造成误判都不合格。非必要状态变化可即时；Reduced Motion 直接显示正确终态。

## 2. 现有资产归纳（代表性源码/档案复核，不是全库认证）
| 运动语言 | 核心不变量 | 证据与原资产 | 可迁移到 |
|---|---|---|---|
| Ink 笔画 | 沿真实路径前缀/弧长推进，笔尖位置连续，终点准确；反向缩回同一路径 | [知图笔画](../../skills/fluid-motion-vault/references/motion/ink-growth.md)、[独立绘制模块](../../packages/web/fmv-ink-growth.mjs)，本轮另读 Study Hub 多选 drawQuizMultiCheck | 勾号、收藏轮廓、路线、图表弧线、连线、进度环 |
| Growth 生长 | 明确来源/锚点，从零或当前形态扩展；真布局释放空间，内容与容器几何匹配 | [级项逐联](../../skills/fluid-motion-vault/references/motion/disclosure-cascade.md)、[搜索拆分](../../skills/fluid-motion-vault/references/motion/search-transfer.md)、[搜索几何](../../packages/core/search-transfer.mjs) | 展开菜单、输入框、卡片、筛选条件、树节点 |
| Continuity 连续 | 同一对象稳定身份，实测起终点，局部更新；无空白、跳位、重复视觉所有权 | [共享元素核心](../../skills/fluid-motion-vault/references/motion/shared-element-core.md)、[几何核心](../../packages/core/shared-element.mjs)、[标签让位](../../skills/fluid-motion-vault/references/motion/tag-yield-jelly.md) | 图片预览、导航指示、数值位、同页详情、移动目标 |
| Physics 物理 | 位移和速度有因果，跟手/阻力/阻尼匹配操作；需要时弹性，精确停稳 | [FlowLedger 运动源码](../../packages/core/flowledger-motion.mjs)、[橡胶阻力](../../skills/fluid-motion-vault/references/motion/ledger-rubber-swipe.md)、[拖拽让位](../../skills/fluid-motion-vault/references/motion/drag-yield.md)、[数字滚轮](../../skills/fluid-motion-vault/references/motion/counter.md) | 手势、滚动、数字、指示器、滑块、卡片回弹 |
| Propagation 传递 | 有真实依赖和传播顺序；有限错峰；退场遵循因果与裁剪几何 | [级项逐联](../../skills/fluid-motion-vault/references/motion/disclosure-cascade.md)、[历史幕布](../../packages/web/history-curtain.mjs)、[水波模式](../../skills/fluid-motion-vault/references/motion/wordbook-ripple-mask.md) | 历史、网格、节点、图表、模式切换 |
| Material 材质 | 对象材料响应与运动轨道分离，实际形态变化符合材质语义；不让材质吞没信息 | 目录中的 FMV-MATERIAL-LUME-GLASS-001、FMV-MATERIAL-ANDROID-GLASS-001、FMV-GAUGE-SLOSH-001、FMV-WEB-LIQUID-COLUMN-001（本轮仅目录映射，未重审 shader/液面源码） | 音量、亮度、进度、水位、玻璃容器 |

证据版本：本轮读取 fmv-ink-growth.mjs blob 9d3158752118c45ba266e080070178323396893d、flowledger-motion.mjs blob ffe9f175b6618126c1549da5107cd9c24cf3fe42、shared-element.mjs blob 84e53b6cd311c8cb7d07c49137f763c675ce53a6、search-transfer.mjs blob 4d3ab9b2c40bb7feddc444fec2acf36e4e4992f2。Nexa/Lexi/Lunaxy 既有源档案复用，不宣称本轮重新跑原生。
Study Hub 真实源码 [index.html](https://github.com/C666249/study-hub/blob/master/index.html)，本轮读取 blob 8dcf325a6c05e32a50ddec99d5c3b4905d6a0536：drawQuizMultiCheck 测量 SVG 长度、用 RAF 采样当前笔画、选中 420ms/取消 210ms、从当前进度反向；边框与 aria-pressed 即时同步，去掉移动端残留 hover。answerScrollEase 为五次 minimum-jerk；答题后等待 300ms、距离自适应滚动。本轮仅读取，不修改 Study Hub。用户明确认可勾号笔画效果，并曾否决强加章节卡片的 Hero：二者同为重要设计证据。

## 3. 可组合运动语法：先决定动什么，再决定怎么动
每次动效设计先写简短 Motion Brief（内部记录或交付说明，不要求用户填表）：
- intent：反馈确认、揭示、导航连续、空间重排、数值变化、手势、材料反馈等；无明确收益则 none。
- object：逻辑 ID、真正变化的属性、稳定外壳；从何处发生（笔尖、点击原点、边缘、手指、旧几何、真实目标）。
- mechanism：一项主运动语言，必要时辅以其他语言；不为了“高级”叠加动画。
- channels：业务状态、路径/几何、内容可见度、指示器、材质、邻项分别归属；同一属性一个 owner。可并行，不需要等待彼此完成。
- topology：空间方向、真实布局、裁剪轴、遮挡、坐标系、设备安全区；只用必要的运动范围。
- timing：触发反馈即时；起步/行程/停稳；选择有意义的速度曲线；时长和幅度按距离、频率、阅读成本适配。
- interruption：由当前 presentation state 重定向，过期回调无权提交新状态；用户输入、返回、切换优先。
- terminal：准确终态、无残留样式、无多余代理、不重播未变化对象；无障碍与 reduced motion。
- proof：来源、复刻/迁移、反例、实际设备与测试证据分开。

### 运动选择矩阵
确认某状态：仅局部图标笔画或小幅物理反馈，框与文字立即更新。展开新内容：实测几何＋必要级联；常驻搜索不强制下沉。已有同一对象换位置：共享元素（必须有真实身份和目标），否则快速正文过渡。拖动/滑动：手指驱动＋阻力和方向锁；用户放开才按需要惯性/回弹。连续数值：按语义选择 count-up、位滚轮、图表真实填充；无数据时不伪造进度。主题或空间状态传播：仅需要因果起点时水波。材质反馈：只作用在材质所在层，不能替代数据或交互。

### 动画最小作用域（强制）
勾号绘制只动 SVG path，不动画框的描边、背景或整题；Tab 指示器与正文分离，正文尽快出现；翻题不让稳定卡片和导航重绘、闪白；收藏只更新自身。共享元素仅在对象确实连续且对阅读/导航有益时使用，不为制造 Hero 新增无用目的地卡片（Study Hub 的反例）。新对象从无到有可使用生长、路径揭示；已有内容换数据不强制从完全透明重播。触屏 hover 不得冒充选中。非必要等待不得串行阻塞下一操作。

## 4. 运动曲线：速度而不是单纯时长
归一化进度 u=clamp(t/T,0,1)，状态 x=x0+(x1-x0)*s(u)，速度 v=(x1-x0)*s'(u)/T。
- 自主进入、展开：cubic-out s=1-(1-u)^3，迅速响应，柔和减速；初速度非零，不适合所有需要从静止起步的长位移。
- 自动定位/滚动：minimum-jerk s=10u³-15u⁴+6u⁵，s'=30u²(1-u)²，起终速度与加速度为零，中点速度峰值。时长根据距离和场景预算；不把 300ms 等待计入运动时长。用户输入随时取消。
- 局部笔画：路径弧长 L，显示长度 L*s；常规 smoothstep s=3u²-2u³，首尾速度零；可选快起慢收、笔压/粗细变化；短路径不需要过长。SVG 使用实际长度而非仅依赖 pathLength 归一化（移动 WebView 验收）；多子路径明确顺序与连接，Canvas/Native 使用 PathMeasure/trim。不要用整图 opacity 或缩放冒充笔尖移动。
- 真弹簧：m*x''+c*x'+k*(x-target)=0；重定向若需要惯性连续，应保留实际速度及位置，按阻尼比选无越位或受控回弹。普通 ease 模拟弹性感不宣称物理仿真。非弹性重定向最少位置连续，是否维持速度需按任务决定。
- 时间错峰：n 项间隔 min(单项上限, 总错峰预算/(n-1))，n≤1 间隔零。父容器必须保护仍需展示的子项；共享裁剪带先回收子项，后缩幕布。不要因条目增多而无限延迟。
- 参数建议仅作为新设计初值，非固定要求：局部反馈 120–220ms、图形笔画 220–420ms、布局/级联 250–550ms、长距过渡按距离/目标交互评估；用户已确认的参数优先。回收常可短于展开，但允许更从容的反向。

## 5. 跨端共用原则、平台实现分离
纯运动模型输出标量/路径长度/几何/速度，平台层消费，不绑定 UI 框架或业务。Web: SVG/Canvas/WAAPI/RAF，transform/opacity 优先但真实布局必须测量。Android: PathMeasure、Canvas、ValueAnimator/Animatable；Compose: 稳定 key、动画状态、Layout；Flutter: PathMetric、Ticker；iOS: CAShapeLayer strokeEnd、UIViewPropertyAnimator/SwiftUI animatable data；桌面按 DPI、窗口坐标与原生渲染适配。均为设计映射，不冒充已实现。不要以 60fps 为已验证事实；实际目标帧预算与耗时分别测试。

## 6. 质量门禁
每个有意义的动效验收：明确触发与因果；中间状态可感知；几何不突跳/无空白；初终态准确；连续点击与中途反向不闪回；业务状态不等待动画；视觉与真实选择一致；Reduced Motion；浅/深主题、触摸 hover、窄屏；读写分离、离屏停播；普通刷新/收藏不重播整页。对关键场景录屏逐帧核对（起、中、终、反向），数值测试不代表实际手感。视觉失败应反哺到规范与反例，不掩盖未验收。
所有新增收录都补 Motion Brief：原始完整复现入口 + 核心运动语言 + 可变项 + 至少两个适用迁移与一个不适用反例。旧资产按需复核，不批量标 verified。

## 7. 可复用数值工具
[continuous-motion.mjs](../../packages/core/continuous-motion.mjs) 提供三类缓动、实际长度笔画采样、有预算的正逆序 stagger 与按当前进度重定向时长；[回归测试](../../tests/continuous-motion.test.mjs)。优先复用原资产的成熟实现，新增模块不覆盖原始参数。其纯数值行为不代表 Web/Native 绘制器已完成。其他核心参考 [transfer-workflow.md](transfer-workflow.md)。

## 8. 核心范例：知图的因果生长（用户特别确认，2026-12-08）
[知图 V12 固定原件](https://github.com/C666249/study-hub/blob/8d70e51cbfd66378d98c23fc7a1b38c33019e5e5/management/chapter-03/v12/index.html)；[FMV 原始研究](../../skills/fluid-motion-vault/references/motion/ink-growth.md)；[可执行模块](../../packages/web/fmv-ink-growth.mjs)。本轮已读取该研究与模块，用户特别确认从无到有、连线生长的感觉；未重新做 V12 手机逐帧验收。
- 这是 Ink + Growth + Propagation + Continuity 的组合范例，不是仅仅给静态节点加淡入。父节点作为稳定来源，曲线的可见前缀向真实目标锚点推进，笔画粗细沿路径自然变化；笔尖接近目标时才开始揭示节点，内容跟随实际空间舒展；相邻节点按实测子树占位、稳定 ID 与同一时钟让位，线端持续附着于当前几何。
- 原通用模块默认 inkIn=235ms、lag=155ms、revealIn=245ms；目标显形与线的末段可重叠，不要求笔画全部画完才出现节点。退场先收节点、withdrawLag=105ms 后连线回收，逆序错峰有总预算。具体数字为已存基线，迁移时随空间、距离、条目数量重新选取，不一律照抄。
- 本质语法：稳定来源 → 传播前沿 → 目标形态显现，同时真实空间重新分配；反向从当前可见状态撤销因果。没有线的场景可用面边缘、遮罩前沿、液面或局部形变承担传播媒介，但必须保持来源、前沿与目标的空间/时间关系。不能将装饰线先画完后再无关联地弹出一整张卡片。
- 迁移示例：导航路线逐段生长并显现站点；筛选按钮长出相关选项；文件树分支展开；数据图表的趋势线触达关键点后标注出现；任务依赖图节点逐步展开；流程进度状态沿实际连接关系推进。对没有依赖关系的普通题目/长列表不强加连接线或共享元素，采用快速局部更新。
- 验收：连线前缀与笔尖清楚、节点并非预先完整出现、锚点不脱离、文字不被父容器拉伸、真实布局避让、快速展开/收起不跳回端点、无多余线残留；动态碰撞和真机帧率单独验收。用户认可视觉不等于所有平台 verified。
