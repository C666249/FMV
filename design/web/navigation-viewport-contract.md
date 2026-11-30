# P0 Web interaction contract · 分层返回、侧栏与真实可视范围动效

2026-11-30 · PDV v0.3.1 反馈回归。适用所有响应式网页、静态站、SPA 和 WebView；独立于品牌/内容风格。状态：documented，PDV 有 Web 实现，跨浏览器与真机待测。

## FMV-WEB-BACK-STACK-001 · 逐级返回与浏览器历史
- 内部导航、详情、移动端抽屉和二级文件预览必须绑定同一个路由状态。使用 History API（pushState/replaceState + popstate）或等价框架路由；不要只改变 DOM class。根入口 replaceState，用户主动进入新层级 pushState；打开菜单后选路由可 replace 菜单层，避免返回到已关闭菜单。
- 浏览器 Back / Forward、网页内返回按钮、系统返回（支持的 WebView）和 Escape 共同遵循最内层优先：关闭详情/抽屉、回到上一级文件或模块、恢复先前筛选/查询与滚动位置。仅到站点入口后才交还浏览器退出；不得用循环 pushState 阻止退出。
- popstate 不再 push 新历史，快速返回要防止重入、过期 async 渲染和残留 overlay。恢复路由后再恢复滚动；打开/关闭弹层还要恢复焦点与背景交互。
- 深链接和刷新应有明确初始状态；不把临时筛选/滚动事件都塞进历史。支持键盘和减少动画模式。

## FMV-WEB-ADAPTIVE-SIDEBAR-001 · 可逆侧栏
- 桌面：侧栏占据真实布局宽度；收起时内容区自然扩展，展开时平滑让位。切换使用当前容器宽度而非 UA。
- 手机：侧栏从边缘进入/退出，主页面保持；同一状态源驱动位移、遮罩、aria-expanded、焦点和触摸命中。必须具有持续可达的菜单开关、内部关闭按钮、遮罩点击、Escape、浏览器 Back 等关闭入口。收起后遮罩和侧栏不可拦截点击，不能只变透明。
- 双向使用约 280–420ms 减速曲线；快速反向从当前呈现位置继续，禁止先跳终态。可视区域内的子项级联应有时差上限，不阻塞主要导航。断点变化时归一化状态，不能留下遮罩或滚动锁。
- Reduce Motion 直接到终态，交互入口与层级保持不变。侧栏控制 ≥44px 触控目标（空间确有限时说明并验收）。

## FMV-WEB-REVEAL-ONCE-001 · 通用真实视口入场（强化）
- 旧模式仍适用于图表，现扩展到卡片、列表、媒体、目录组等。不能用 DOM 首 N 项、全局 index、页面加载 setTimeout 代替实际可见检测。
- 使用 IntersectionObserver（有效 root 为实际滚动容器/viewport，扣除固定头部、底部与遮挡区域；通常 threshold .08–.15），按可见区域批次排列 top/left。仅在首次真实可见时触发，后续滚动到新内容继续播放；不预先消耗离屏内容的动画。
- 保持稳定业务 ID 与 seen set；筛选、收藏、局部内容更新、回退、旋转、桌面缩放时复用节点或至少复用 ID 状态，禁止全页重建/重放入场。离开视图的待观察节点 unobserve，重新进入时继续。断点调整 observer 的 rootMargin 不清空 seen。
- 推荐 280–360ms，批内 stagger 35–46ms，手机建议 cap 126–160ms；不跨屏累积延时，不创建长队列。离屏或断开节点取消待执行动画；减少动画或不支持观察器时内容立即可读。
- 有粘性顶部/底部时应使用真实 measured bounds；嵌套滚动区使用正确 root。观察器不能自动处理所有遮挡，必要时增加遮挡检查。按需加载，不因动效导致页面横向溢出、滚动卡顿或大面积空白。

## 交付硬门槛
PC 1280×800/1440×900，手机 360×780/390×844/430×932：每个断点实际打开网页并验证：
1. 首页→模块→详情→返回→模块→返回首页；菜单打开→系统 Back 关闭；Forward 恢复；滚动位置及筛选保持。
2. 手机菜单连续开关、内关/遮罩/返回、旋转到桌面宽度，关闭后点击背景有效；PC 侧栏收起/展开真实重排。
3. 慢速及快速滚动，只有真正进入可视范围的元素第一次动；离屏未播放。收藏、筛选、窗口尺寸改变与返回不重播已有 ID；新可见项正常入场。
4. 360/390/430px 无横向溢出；键盘焦点、减少动画正常；记录实际 browser/device/viewport、SHA、截图或录屏。仅静态语法检查不得称为 verified。
5. 必须先读现有 app-shell.mjs、fmv-chicago-motion.mjs 和本契约，再迁移具体实现，不得只引用 FMV ID。未通过测试明确标注 pending，不将源码提交当作上线或真机验证。

## 可选视觉档案：Lower-third Scroll-linked Reveal（PDV v0.3.3）

用户要求明显的下方三分之一渐显级联时，不把 Lily portfolio 的可见阈值照搬为范围，也不把 H/3 作为单一触发点。对滚动新内容，将实际有效可视高度 H（visualViewport.height，扣除固定头部/底部遮挡，缺失时 innerHeight）划出下方 H/3。用未被动画 translate 改变的元素布局顶部计算 p = clamp((viewportBottom - elementTop)/(H/3),0,1)。按同一可视行的 sibling lag 错峰，归一化保证到带上缘时全部 p=1；opacity 0→1 与向上位移（PDV 36px mobile / 54px desktop）随 p 连续变化，而非固定时长提前播完。首屏或跳转已过带上缘的项目可采用独立时间驱动入场，避免突现。visualViewport resize/scroll、窗口 resize、横竖屏变更重算；稳定 ID 不重播，焦点/Reduced Motion 立即完成，离屏不继续排队。该档案用于强调视觉叙事的页面，可按用户要求选用，并不强制所有普通工具列表采用 1/3 动画。公式与语法已核验，真实浏览器和设备效果待测。

## Mobile drawer scroll isolation & optional left-third swipe (PDV v0.3.4)

When a mobile overlay drawer is open, its own scroll container must use overflow-y:auto and overscroll containment; freeze the document at the exact current scroll offset (fixed-body fallback for mobile browsers, root overflow hidden, background inert). Preserve the fixed header and reserve its original layout height. Scrim must not pass through touch/wheel scrolling; pause background entrance motion. Release the lock and restore scroll position on close, back, or desktop breakpoint. Desktop persistent sidebar must not lock the main page. Optional right-swipe activation: start in left HORIZONTAL one-third of actual visualViewport width, reserve system edge gesture area, exclude text inputs/horizontal scroll controls, lock only after horizontal intent is established; normal vertical scrolling and taps remain native. Use adaptive distance/velocity threshold, cancel multitouch and interrupted gestures, and call the same history-backed open action as the menu button. Do not add invisible hit-blocking overlays. Test drawer top/bottom overscroll, exact scroll restoration, ordinary vertical scroll, horizontal controls, system back, resize, keyboard, reduced motion; actual device verification required.

## Lower-third reveal regression · PDV v0.4.1

首屏与后续滚动统一：位于真实下方 H/3 的卡片必须采用位置驱动渐显，不得因为 first scan 就提前耗尽动画。首屏已超过带上缘的卡片可用时间入场。使用未变换的布局坐标、真实 visualViewport 和 header bounds；根据 viewport 比例适配垂直位移，透明度从 0 到 1 并同一行错峰归一化。作为可选增强档案，可以在用户真实向上滚动、已显示元素完全退到屏幕下方（例如 48px 滞回）后重新 armed，下一次向下滚动再次展现，不能将筛选、目录同步、旋转、返回弹层误当重播条件。未改变的资源同步不得重绘网格；保留节点和动画状态。文档末尾不能让最后一行卡片永久半透明；必要时在到达底部完成动画。检查慢滚、快滚、停留、反向滚动和动态数据同步。实际设备测试仍是交付必要条件。
