# 共享元素转场 · 通用核心研究（FMV-HERO-CONTINUITY-001）
2026-12-07。保留原来三个项目的完整档案和原版参数；本研究是增量抽象，默认用于新场景迁移，不覆盖已认可的旧版手感。

## A. 回源与证据：三个典型案例 + 文字与封面扩展
| 案例 | 固定来源、已读实现 | 真正提供的能力 | 不应直接搬用的业务特例 |
| --- | --- | --- | --- |
| Lunaxy mini → Now Playing | [MainActivity 开启](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/MainActivity.java#L15383)、[关闭](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/MainActivity.java#L15681)、[PlayerSurfaceMorphView](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/ui/PlayerSurfaceMorphView.java)、[ArtworkMorphView](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/ui/ArtworkMorphView.java) | 分离框、图像、页面内容；真实边界与圆角；终态清晰度；关闭先归位、下一帧再交接材质 | 唱片、播放条、液态玻璃、播放器布局 |
| Lunaxy playlist → detail | [主编排](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/MainActivity.java#L4486)、[PlaylistHeroMorphView](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/ui/PlaylistHeroMorphView.java) | 容器、封面、标题、元信息四轨；逻辑 ID；共同进度；预布局、恢复滚动、有限帧重试；反向 | 11dp 上抬弧线、歌单标题省略、特定卡片色 |
| WorkBuddy 签到 v5.2 | [原件 motion.js](../../../../examples/checkin-panel-motion/motion.js)（已读 blob 869953e1ff4cfce148482365ebd321b4266ff7a4）、[模块](../../../../packages/web/fmv-crossflight.mjs)（blob 4fd4bbd7a2cb1134f7a55811f36a67b516c74c0a） | 两端实时测量、合速度、双组同帧收放、独立飞行和布局轨道、补滚预算 | 余额数字、账号互斥、620/430ms、78px 留白 |
| Lexi 搜索词 → 词条 | [MainActivity](https://github.com/C666249/FMV/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/MainActivity.java) 已读 blob 2e5e690bb3c0f0703d45e89b3fd46f02a0d7cb5d，lookupWithSharedWord | 文字基线锚点、先捕获后折叠、目标实例可重建、目标字号变化、单个代理 | 查词业务、搜索幕布和键盘时序 |
| Wenku8 封面 | 既有 WK8-COVER-001/002/003 蒸馏档案（此次未重读上游代码，不算新复核） | 图片跨容器的同一身份与裁切 | GPL 代码不能直接搬用 |

原版差异不可抹平：播放器 770ms 默认、位置与半径同一时钟、返回保留55ms落位材质交接；歌单的原绘制器额外 smooth(progress) 和浅弧线，840ms×剩余距离、最少170ms；签到采用 c=6.4 归一化阻尼且两端逐帧测量；当前 Lexi 实际读取函数使用850ms PathInterpolator(.16,.76,.27,1)，旧规范曾写610ms，不将两者混成同一版本。泛用 text 默认610ms只是新适配初始档，不代表 Lexi 此源码的精确复刻。

## B. 本质：视觉身份在几何连续的路径上转移所有权
共享元素不是某个卡片动画，也不是把页面整体缩放。它可以是任何对象在两种状态间的连续表示，甚至两个状态在同一页。业务状态切换和视觉所有权转移是两件事。
1. Identity：稳定业务键 + 轨道键（例如 document:42/surface、document:42/title），匹配业务身份而非位置、索引或文字相同。目标仅是相似对象时，不强行 Hero。
2. Geometry：把来源、目标映射至同一个根坐标系；矩形四边、圆角、裁切、基线、字号、图片内容裁切分别测量。目标先完成真实布局（不能拿 height=0 的外层当最终几何）。
3. Proxy：不可交互、不可聚焦的独立视觉对象。来源即将销毁时必须先采样并创建代理；转场期间隐藏对应真实对象但保留其布局。单轨同一时刻只有一个视觉所有者。多轨可共享同一时钟、不可把父框及所有子文字压扁成截图。
4. Renderer：几何只输出 pose；表面、图像、文本、矢量图标、实时玻璃由各自绘制器消费。矩形边界插值不等于内容非等比拉伸；图像保持 cover/focal point 裁切，字体按基线和真实字号插值，玻璃材质不能被纯色替换后冒充复刻。
5. Timeline：一个群组的多轨共用主进度，独立内容可以更早刷新；曲线无越位是文本/归位的默认，弧线和回弹只在语义需要时选用。对同页互斥展开，不串行旧收新开，两组不同逻辑 ID 可同时运行。
6. Handoff：最终一帧真实矩形、圆角、基线必须和目标一致，提交一帧后交接给真实对象，源页由宿主最终卸载/隐藏。落点在移动时持续重测；目标缺失/离屏/权限失效走有限等待或普通过渡，不能飞到 (0,0)。
7. Retarget：连续点击时保留最新显示的 pose，不重置到旧源位置；切换对象必须换 ID，快速返回或换目标重新发计划，过期回调不提交路由；取消及 Reduced Motion 恢复所有隐藏状态。业务始终可操作。

## C. 数学与运动语义
矩形用四边或 x,y,w,h 表示（均为线性等价）；同一进度 s=E(t) 插值。静态端点 R=(1-s)A+sB。移动端点 A(t),B(t) 时，R'=(1-s)A'+sB'+s'(B-A)：滚动和布局的速度天然合入轨迹，而不是另做一遍补偿。连续移动用 live measurement；突然切换布局/目标实例可能跳变，应从上一帧 pose 重基、而不是无条件沿用旧端点。目标仍变化时最后一帧重新测量。字体采用 baseline=(1-s)baselineA+s baselineB；字号独立插值，不能只对盒子做非等比 scale。图像 cover scale=max(w/iw,h/ih)，按真实目标裁切。圆角限制到短边的一半。通用模块支持静态、动态、文本基线和多轨；曲线单调并不保证移动端点在屏幕空间单调，不能夸大。

## D. 可执行接口与宿主责任
- [core/shared-element.mjs](../../../../packages/core/shared-element.mjs)：矩形、坐标原点、圆角、基线、图片 cover、曲线、动态端点、剩余时长、群组采样、落位误差；不依赖 DOM。
- [web/shared-element.mjs](../../../../packages/web/shared-element.mjs)：单 RAF 读/写分离、多群组、显式 track ID、当前 pose 重定向、目标 resolver、独占真实元素、末帧交接和取消清理；surface/image/text renderer 示例。
- [实验室](../../../../examples/hero-transfer/index.html)：新对象演示，不是三个原件的复刻。先 HTTP serve 仓库根目录，打开 examples/hero-transfer/。
- [原版精确入口](shared-element-continuity.md#shared-element-projects) 仍然有效。原版曲线、材质、预布局和逐帧参数在各原始资产中保存；新 core 不替换那些文件。
- host 负责先捕获来源，建立目标真实布局，指定稳定逻辑 ID、源/目标 resolver、原内容最终可见状态和返回栈；从 sourceElement/targetElement 读到的必须是同一逻辑对象。done 同步提交目标状态（landed / reduced / fallback / cancelled 分开处理）；superseded 不执行旧 done。宿主必须同步隐藏/卸载非活动页面，否则恢复 inline visibility 后可能同时看见两份。不能把通用代理当真实控件。若希望先落位再55ms材质交叠，原播放器接口仍是精确实现；当前通用 Web adapter 只做一显示周期交接，未实现玻璃 shader/任意跨层透明材质混合。动态目标重建须通过 resolver 并由宿主移除旧实例。突然跳变显式调用同 ID start 重定向。图像应先解码，复杂多行/RTL/字距文字应使用专用 renderer；textProxy 只覆盖单行已测基线，避免全屏多 canvas 大量并发。当前不自动测字基线或跨 iframe/native view；fixed overlay 要求 viewport 坐标且无变换祖先。手动返回/滚动由宿主管理，不劫持用户输入。

## E. 新场景推演矩阵（不是照抄播放器）
| 新场景 | 轨道 | 关键变量/边界 |
| --- | --- | --- |
| 头像 → 人物资料 | image + 可选 text | 圆→圆或圆角；目标先布局、同用户 ID |
| 相册缩略图 → 大图预览 | image | cover→contain 需要专用裁切轨道，保持清晰，恢复原滚动位置 |
| 通知条 → 消息详情 | surface + icon + title | 独立正文快显，返回精确落位 |
| 日历单日 → 日程详情 | surface + date text | 日历格可移动，按日期 ID，动态坐标 |
| 账单数值 → 图表重点 | text/shape | 单位和数值语义相同；变化数值需另做数字插值 |
| 搜索建议 → 结果标题 | text | 点击当帧先捕获基线，键盘变化重测目标 |
| 桌面 Dock 图标 → 窗口 | icon + surface | 图标与窗口不同身份则需因果生长而非硬说同一对象；原生窗口坐标另适配 |
| Study Hub 章节 → 答题页 | surface + title | 正文另轨道；下一题可中断，绝不影响作答 |
| 多账户/设置详情互斥 | 多群组 + measured drawer | 同帧收放、动态锚点、滚动预算 |
当不存在身份映射时，应选普通页面过渡/笔画生长/级联而不是 Hero。使用多个组件时同一 transform/opacity/height 不得被两个控制器争用。

## F. 跨端与性能
Web：固定 overlay + RAF、DOMRect、必要时 FLIP；所有几何读先于写。Android View：getLocationOnScreen 减 root、Canvas/ValueAnimator、pre-draw；BitmapShader/Matrix/Path 尽量复用，高清图代理按最终尺寸；Compose：LookaheadLayout/SharedTransitionLayout 或自定义 overlay + LayoutCoordinates/Animatable；Flutter：Hero flightShuttleBuilder + RectTween/自定义 Overlay；UIKit：transitionContext/containerView + presentation layer；SwiftUI：matchedGeometryEffect 或明确代理。桌面 native 按真实 DPI 和窗口客户区。上述 Native 是移植设计，并非已运行代码。
验证：0/1 精确终点、移动端点、不同圆角/字号、两组并发、快进快退、源消失、目标替换、失败、滚动、缩放、安全区、键盘、Reduced Motion。数值与模拟生命周期测试不能代替录屏和实际设备测试。真实图像、跨字体、布局变化、截图像素及帧耗时（60Hz预算约16.7ms）需在目标宿主测量。不能宣称原生或通用浏览器视觉 verified。
