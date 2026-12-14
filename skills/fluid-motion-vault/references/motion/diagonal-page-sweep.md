# FMV-NAV-DIAGONAL-001 · 斜向柔边刷新转场 / Feathered Diagonal Page Sweep

## 来源与边界
固定来源：[Study Hub canonical index.html @ 705663f](https://github.com/C666249/study-hub/blob/705663f7d14b84024ce7c3c86d80033e9e12fb80/index.html)，函数 revealHubDiagonal / stopHubDiagonal，常量 HUB_TAB_TURN_MS=500。原版用于主 Tab 内容切换，不是主题圆形水波，也不是原版 openKnowledgeMap 的 240ms 轻微上浮。阅读器 V0.8 将其迁移至阅读/知图 Tab 和知图 iframe 路由。保留旧组件及项目源码。

## 技术核心
- 被揭示的实际页面是唯一动画目标，固定导航不进入遮罩；不是移动整页，也不是共享元素假变形。
- CSS mask-image + -webkit-mask-image，linear-gradient(135deg, #000 edge px, transparent edge+feather px)。黑色区域保留内容，透明区域显示下层。边界沿左上到右下连续扫过。
- 每帧读取可见视口与目标矩形，y0=max(0,visualViewport.offsetTop-rect.top)，y1=min(rect.height,offsetTop+height-rect.top)。对长文档只覆盖当前视口，不以整个滚动高度决定行程。
- feather=clamp(0.095*(width+viewportHeight),64,128) CSS px；起点 y0/sqrt(2)-feather-2，终点 (width+max(y0,y1))/sqrt(2)+2。
- p=elapsed/500，smoothstep=3p²-2p³；edge=start+(end-start)*smoothstep。渐变边缘的连续显形来自空间 alpha，时间缓动来自 smoothstep，两者独立。
- requestAnimationFrame 与 generation 令牌防旧回调污染；结束清除遮罩、裁剪及 opacity。支持 mask 时不用多边形；不支持时 clip-path 多边形降级，再降级为淡入。
- 抽离版提供 play(show,{restart,done}) 与 stop()，对同一目标可从当前 progress 反向收纳；不要将原版仅 reveal 的能力误称已经支持反向。Reduced Motion 直接结束。
- 真实内容/iframe 应先准备好；未 ready 时有明确加载层，不能把加载状态标为完成。结束后释放不可见层、恢复焦点和滚动。不得遮挡系统权限界面。

## 双模式
直接复用：packages/web/fmv-diagonal-sweep.mjs，入口 createDiagonalSweep(element,{duration:500})。元素需由宿主管理可见性，专用 mask/clip/opacity 由控制器独占；隐藏完成后宿主移除或 hidden，再 stop 清理。Demo: examples/diagonal-sweep/index.html。
原理迁移：用投影轴和屏幕可见范围定义边界、以柔边宽度确定物质感、用无过冲时间曲线推进。Android 可用渐变 alpha shader 与离屏层，Flutter 可用 ShaderMask/自定义 painter；均未原生验收。适用知识库 Tab、长文章切换、地图与详情切换；不适合逐字输入、每次滚动或原始 PDF 逐页高频手势。
配套 Tab 可复用 [FMV-NAV-LEDGER-TAB-001](ledger-elastic-tab.md)：Study Hub v1.2/src/elastic-tabs.js 同一胶囊、420ms、三次缓出、正弦拉伸、纵向压缩；不是邻项真实让位算法。

## 验收
同一方向扫过，柔边不能变为硬线；长文档任意滚动位置完成不延迟；快速切换/返回无残留 mask；固定 Tab 不参与扫掠；横竖屏和无 mask 降级；减少动态效果；iframe 加载失败仍可退出。当前为源码提取、Web 示例和阅读器接入，未进行独立真机帧分析。
