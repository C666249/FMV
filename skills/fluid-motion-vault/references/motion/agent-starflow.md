# FMV-AGENT-STARFLOW-001 · FMV Star Flow / 纯星流能量条

extracted-beta · 2026-12-10。固定来源 [Study Hub 4c4c0cc](https://github.com/C666249/study-hub/commit/4c4c0ccd6f4549bfa26a17f65d9df4cfa786e192)，其 Pages [48552028185](https://github.com/C666249/study-hub/actions/runs/48552028185) 成功。宿主已有 Chromium 边界、粒子数量、速度差异、隐藏停机检查；抽离模块尚未做独立浏览器/Android 真机验收。不声称复刻 Codex Astra 源码。

## 直接复用
- `packages/web/agent-starflow.mjs` + `packages/web/agent-starflow.css`；零依赖，显式挂载，不接管业务。
- `createEnergyFlow(document)` 返回 aria-hidden 装饰节点；追加到 position:relative 或 absolute、圆角且 overflow:hidden 的进度填充层内，滑块位于其上。用 `setEnergyFlowActive(flow, isOpen && progress >= .995)` 更新，卸载调用 flow.remove()。非满档、收起时停止动画。Reduced Motion 禁用粒子动画。
- 六颗白色星点，1.2–2.3 CSS px，周期 1.36–2.45s，独立负延迟与纵坐标；从 -8% 移至 104%，14% 渐显、78% 后渐隐。仅 transform/opacity 循环。无长条流光、无亮纹、无拖尾、无高密度星尘。粒子不能越过填充层，更不能拦截滑条手势。
- 宿主参考：轨道高29px、内嵌圆形滑块20px，四周4.5px；低中高三档，连续预览与松手吸附；低中档静态。思考等级入口只显示文字，无箭头。保留目标项目色系。

## 原理迁移
对象是充满的填充槽，粒子沿其主轴同向输运；不是加载百分比或真实模型状态。可迁移到 Agent 推理等级、性能模式、能量满值指示。按目标槽宽缩放位移、调节周期和密度，避免引入整条高光或假进度；原生端用裁切圆角路径、同向位移与透明度插值，停止/销毁时释放动画，真机性能待验证。

## 验收
高档开启动画，低/中与关闭时停止；不同速度和相位；所有星点裁切、滑块完整包裹；快速切档不重建业务状态；减少动态效果时无循环；浅/深主题、浏览器和 WebView 分别验收。
