# FMV Work 展厅

独立地址：https://c666249.github.io/FMV/workspace-work/

与 `workspace-chat/` 并行比较；不修改 PDV，不覆盖 Chat 页或旧展厅。此隔离规则来自用户 2026-11-30 的补充要求，取代之前替换根展厅的要求。

- `shell.template.html` 从 PDV `a749e28`（v0.4.7）真实 HTML 派生。保留其搜索几何、760ms GlassMatch Tab、视口渐显、侧栏、详情共享元素与 History 返回实现。
- `scenes.js/css` 从原 `docs/fmv-real-scenes.js/css` 提取 36 个按 ID 独立场景。参数直接进入各自算法。
- `real-adapters.js` 使用 FMV 的真实 `reorder.mjs` / `yield.mjs` 和 Chicago 的 SVG 液面运动模型、数字增长、线生长；增加共享元素、真实局部视口与按压实验室。
- `catalog-model.mjs` 合并三份索引，发现独立 Markdown；运行时固定同一 Git tree SHA 读取所有数据，失败保留发布快照。
- `lab.js` 登记每种算法各自的参数、默认与预设。导出 JSON 带组件 ID、实现路径、源码与证据等级。

生成：`python scripts/build-work-gallery.py`。核验：增加 `--check`，再执行 `node --test tests/work-catalog.test.mjs`。HTML 完整内嵌代码与快照，双击文件可验收。

`previews/` 是直接从本版实际实验室抓取的静态帧，用于辨认组件；进入详情后才挂载可操作算法。缩略图不代表原生真机录屏。生成器将这些帧嵌入 HTML，离线无需加载图片服务器。

剩余边界：无 adapter 的组件明确显示“未实现 Web adapter”；360 学习卡、逐位数字滚轮、原生飞行轨迹等保留原场景但标记“部分实现”。Web 有运行场景不代表 Android/Flutter 真机等价已验证。

Pages 当前为 main / 根目录。旧 sync-fmv-motion-gallery 工作流只写旧 docs HTML，不会写入此目录；Work 工作流只重建此目录的快照。禁止用 Work 流程覆盖 `workspace-chat/`。
