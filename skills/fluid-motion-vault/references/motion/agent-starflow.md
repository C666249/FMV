# FMV-AGENT-STARFLOW-001 · FMV Star Flow / 纯星流能量条

extracted-beta · 2026-12-10。当前默认 v1.1 清晰版，固定来源 [Study Hub d71ec46](https://github.com/C666249/study-hub/commit/d71ec4675185bae715ef372c52e3225de9766caf)，其 Pages [48555352156](https://github.com/C666249/study-hub/actions/runs/48555352156) 成功。前版 4c4c0cc 保留在 Git 历史。宿主已有 Chromium 边界、粒子数量、速度差异、隐藏停机检查；抽离模块尚未做独立浏览器/Android 真机验收。不声称复刻 Codex Astra 源码。

## 直接复用
- `packages/web/agent-starflow.mjs` + `packages/web/agent-starflow.css`；零依赖，显式挂载，不接管业务。
- `createEnergyFlow(document)` 返回 aria-hidden 装饰节点；追加到 position:relative 或 absolute、圆角且 overflow:hidden 的进度填充层内，滑块位于其上。用 `setEnergyFlowActive(flow, isOpen && progress >= .995)` 更新，卸载调用 flow.remove()。非满档、收起时停止动画。Reduced Motion 禁用粒子动画。
- 六颗白色星点，1.2–2.3 CSS px，周期 1.36–2.45s，独立负延迟与纵坐标；从 -8% 移至 104%，14% 渐显、78% 后渐隐。仅 transform/opacity 循环。无长条流光、无亮纹、无拖尾、无高密度星尘。粒子不能越过填充层，更不能拦截滑条手势。
- 宿主参考：轨道高29px、内嵌圆形滑块20px，四周4.5px；低中高三档，连续预览与松手吸附；低中档静态。思考等级入口只显示文字，无箭头。保留目标项目色系。

## 原理迁移
对象是充满的填充槽，粒子沿其主轴同向输运；不是加载百分比或真实模型状态。可迁移到 Agent 推理等级、性能模式、能量满值指示。按目标槽宽缩放位移、调节周期和密度，避免引入整条高光或假进度；原生端用裁切圆角路径、同向位移与透明度插值，停止/销毁时释放动画，真机性能待验证。

## 验收
高档开启动画，低/中与关闭时停止；不同速度和相位；所有星点裁切、滑块完整包裹；快速切档不重建业务状态；减少动态效果时无循环；浅/深主题、浏览器和 WebView 分别验收。

## v1.1 · 用户确认清晰版
- 默认填充 `linear-gradient(110deg,#3468df 0%,#6543d3 44%,#5128c9 76%,#3915ae 100%)`，使用 `fmv-starflow-fill` 显式启用；满档设 data-full=true，仅有细内缘，无外部模糊发光。白星点 box-shadow:none，六颗粒子及原运动参数不变。
- `bindEffortFocus({composer,trigger,popover,rail,slider,preview,commit,cancel,isOpen,isBusy})`：输入框持有焦点时，按按钮和拖动滑条阻止默认抢焦；指针按下捕获、连续预览，松手提交最近档，取消恢复；其他情况下保留 native range 和键盘操作。宿主需在原 input/change 处理时跳过 isDragging()，收起弹层时调用 cancel()，不得在 composer focus 事件中关闭档位面板。真实文字和光标状态仍归宿主。
- `packages/web/agent-history-swipe.mjs`：独立历史手势适配器，提供 historyAxis/shouldCommitHistory/bindHistorySwipe。全对话阅读面右滑打开、侧栏左滑关闭；12px 意图阈值、18° 方向锥、56px 提交距离，纵向/反向锁不可重开；多指、文本选中、输入、链接、表格、代码、功能控件和模态排除。宿主阅读区/历史列表 touch-action:pan-y；调用 blocked() 保护生成中、模态和关闭动画，不拦截正常纵向滚动。
- 宿主 Study Hub 已通过 Chromium 的焦点/滑条/草稿/方向锁回归，用户已确认新版。FMV 抽离后的方向分类 JS 基础测试已通过；独立浏览器、WebView 真机及原生移植仍须分别验收。
