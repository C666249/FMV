# FMV-FOLDER-FLOAT-001 · 浮动文件夹散开（Floating Folder Burst）

**来源 / Source：** React Bits · Folder Float  
**官方网址 / URL：** https://www.reactbits.dev/micro/folder-float

## 效果（Effect）
一个拟物文件夹先把前盖向前/下方打开，里面的纸张显露；随后多个胶囊形条目按顺序从文件夹中弹出并向上方散开。展开结束后可切换到轻微物理漂浮状态：条目会缓慢漂移、互相碰撞，并且可以被用户抓住拖动。选中条目时会短暂 pop，并可自动收回文件夹。

## 动效 DNA（Motion DNA）
- **容器释放（Container Release）**：文件夹是内容的来源，条目必须从同一空间锚点“出来”，不能随机从页面各处出现。
- **盖板先行（Flap First）**：前盖先旋转打开，建立“容器已打开”的因果，再释放条目。
- **错峰散开（Staggered Scatter）**：条目按 index stagger 上浮，避免同时爆开造成噪声。
- **弹性落位（Spring Settle）**：条目到达目标散布位置时允许轻微过冲。
- **物理余生（Physics Afterlife）**：表现性展开完成后，条目可进入弱漂移/碰撞状态；这是增强层，不应阻塞选择。
- **直接操控（Direct Manipulation）**：用户拖拽某条目时，物理引擎应把控制权交给手指/指针。

## 默认节奏（Timing）
- 文件夹打开 `openDuration ≈ 520ms`
- 条目 stagger `≈ 45ms/item`
- 选择 pop `≈ 320ms`
- 展开后再启动 physics，而不是从第一帧就开始乱漂。

## 触发词（Trigger Phrases）
“文件夹打开内容飘出来”“便签从文件夹弹出”“浮动文件夹”“标签散开”“可拖拽漂浮便签”“Folder Float”“physics notes”“folder burst”。

## 适用 / Use When
- 内容天然属于一个“文件夹/容器/收藏盒”。
- 条目数量少到中等，强调探索感和空间感。
- 允许用户拖拽、拨动或轻微摆弄内容。

## 不适用 / Avoid When
- 关键生产力列表、长列表、密集表格。
- 条目超过一屏且必须精确排序。
- 电量敏感或低端设备上持续开启大量物理对象。

## 移动端（Mobile）
- **不要把 `trigger='hover'` 搬到手机**：改为 tap 打开/关闭。
- React Native：Reanimated + Gesture Handler；如需真实碰撞，可用 Skia/轻量物理方案，或简化为预计算散布 + spring。
- SwiftUI/Compose/Flutter：先用预计算散布位置与 spring；只有确实需要“互相碰撞”时再引入物理引擎。
- 移动端默认建议减少条目数量与持续漂移幅度，避免耗电。

## 可访问性（Accessibility）
- 文件夹触发器保留展开/收起语义。
- 条目打开后必须可聚焦/可点击；关闭后不能仍在焦点顺序中。
- Reduced Motion：保留打开和显隐，但取消大幅弹跳、持续漂移与物理碰撞。

## Web 参考依赖（Reference Dependency）
原始 Web 实现使用 `matter-js` 处理展开后的碰撞、漂移和拖拽物理。
