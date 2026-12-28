# FMV-REMOVE-PAPER-001 · 斜向纸屑消散（Diagonal Paper Dissolve）

**分类：UI Motion / 局部转场 / 删除、归档后的视觉确认。**  
触发词：Nexa 删除当前聊天、斜向消散、纸屑擦拭、paper dissolve、diagonal mask、deterministic confetti。不是整页切换、背景粒子、真正的图像碎片。

## A · 固定原版与直接复用

从 Nexa 1.0.169 Stable 的真实源码（f09af9c58db84f48ecb48ebcd9cabb94b21fdf99）核实：[ui/nexa-agent.js · deleteHistorySession](https://github.com/C666249/Nexa/blob/f09af9c58db84f48ecb48ebcd9cabb94b21fdf99/ui/nexa-agent.js#L2324-L2360)、[ui/nexa.css](https://github.com/C666249/Nexa/blob/f09af9c58db84f48ecb48ebcd9cabb94b21fdf99/ui/nexa.css)。原实现是当前会话删除特效；非当前历史会话直接刷新列表，不播放整个聊天区。真实归档持久化成功才更新会话 ID 并关闭菜单；原会话附件与历史引用清理；动画期输入禁用、消息 inert、富文本渲染 suspend，结束仅清理临时样式、创建新欢迎语、恢复输入和滚动。任务进行中不允许删除。原业务逻辑所有权不能被 FMV 取代。

通用实现是独立编写的 [粒子几何核心](../../../../docs/transitions/particle-removal/v1.0/particle-core.mjs)（`createPaper` /`paperFrame`）与 [Web 适配器](../../../../docs/transitions/particle-removal/v1.0/particle-web.mjs)（`playCommittedRemoval`），共享固定参数但**并非原 App 逐帧同版**。 [V1.0 双案例实验室](../../../../docs/transitions/particle-removal/v1.0/index.html) 只含合成文本和风景，运行时无需网络第三方依赖。原 Nexa 是 WebView / HTML+CSS+Canvas 2D，Web adapter 无依赖；Android Compose、Flutter、iOS 为迁移参考，未做物理设备验证。

## Motion DNA · 时间、坐标、遮罩

1. **Identity**：真实消息容器保持一个，按钮、输入区和顶栏不随粒子缩放。记录消息区相对 sheet 的实测矩形 (x,y,w,h)，Canvas 覆盖同一坐标系。没有截图、OCR 或文本像素采样，纸屑只是合成矩形；用户文字不会进入粒子颜色、日志或资源。
2. **Timing**：提交后延迟 95ms，再播放 760ms。时间归一 `t=clamp((now-start)/760,0,1)`，`p=t²(3−2t)`（smoothstep），无回弹。软边进度 `e=−9+118p`%，CSS `linear-gradient(135deg,transparent (e−7)%,#000 (e+5)%)` 实际对 DOM 做 alpha mask。初帧 mask 完整可见，末帧已完全透明；原容器只微移 `(7p,5p)px`、不重排内容，原始 opacity 为 `1−.18p`。
3. **分布**：112 个碎屑，`u=((73i+19) mod113)/113`，`v=((47i+31) mod127)/127`，固定低成本伪均匀位置 `(u*w,v*h)`。触发相位 `at=(u+v)/2` 是对斜向擦拭的近似（不等于 CSS 渐变法向的严格投影，极端宽高比应投影校正）。
4. **局部生命周期**：`age=(p−at+.08)/.30`，仅 0<age<1 才显示；`dx=12+(11i mod31)`、`dy=9+(17i mod35)`（CSS px），位置按局部 age 偏移至右下，角度初始 1.7i rad、增量 1.8age rad；尺寸 1.2…3.52px、高为宽 72%；三种中性纸色；alpha=`0.58*sin(pi*age)`，出生与衰亡自然，非一次性爆炸。
5. **通用适配的明确改进**：冻结终态仍存活的晚释放粒子以全局尾包络 `1−smoothstep((t−.88)/.12)` 连续归零；末帧不可重新显示原内容。原版未单列尾包络，不能宣传两者逐帧一致。默认 95/760/112 保持，实验只允许速度调整；改宽高时先保证单调遮罩而非放大颗粒。

## B · 原理迁移

- 聊天会话、笔记正文（已确认删除）、已归档的文本详情：合成纸屑配合实际 DOM/原生文字层剪裁，不读用户文字像素。结束后新会话/空状态与之前真实提交绑定。
- 清理编辑器草稿或历史对话的单张内容卡：仅裁露出目标卡片，不全页 wipe；先让旧节点消失，再用独立 FMV 列表补位处理邻项，避免两套动画同时写同一 transform。频繁删除缩短时长或只用淡出。
- **照片不直接用本模式**：真实图像破碎优先 [FMV-REMOVE-WIND-001](photo-particle-wind.md)，保留未消散原图和局部源色，不把纸屑当作图像。
- 跨平台：Android View/Compose Canvas 或 Flutter CustomPainter 使用同一局部坐标、实测区域与渐变 alpha mask（离屏时 applyMask/DstIn，透明后 compositing），碎屑独立只读层 drawRect，避免每帧截图。iOS SwiftUI Canvas/CoreAnimation 同理。不能机械移植 CSS mask。
- 参数预算：纸屑默认112，硬上限256；Canvas DPR≤2 且≤4MP 像素；单 RAF/同一 clock；避免每帧 DOM 测量和同步读取布局。超大容器或降级设备降低 DPR/粒子数，系统减少动态效果、页面隐藏或源不可捕获直接结束；处理无 Alpha-mask 支持。压测低端机真实帧耗时、布局无闪跳与内存。
- 业务状态与视觉独立：只有确认并真实持久化成功后 `playCommittedRemoval({stage,source,mode:'paper',onVisualEnd})`；持久化失败不播放成功动画。Stage 固定定位，source 为独立目标内容节点；回调同步换成最终状态（DOM 已隐去/不可交互）。取消、卸载、窗口变更、超时均**收束至已提交状态**，不是撤销删除；想撤销只能由业务独立版本恢复。精确一次回调、销毁 Canvas，复位临时 mask 不闪现旧节点。

验证入口：`node --test tests/particle-removal.test.mjs` 检查起止、确定性、单调、粒子预算、终态包络与视觉生命周期。实验室使用合成数据；未宣称原版手机逐帧 FPS、跨端渲染一致或真实账户删除/同步已重新测试。
