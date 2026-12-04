# FMV-HERO-PLAYER-LANDING-001 · Lunaxy 迷你播放 ↔ 播放详情

归属：[FMV 共享元素转场](shared-element-continuity.md#shared-element-projects)。来源为 Lunaxy Android Lab 10，用户确认了实际手感。FMV 收录为源码案例和移植契约。

调用词：「FMV 共享元素转场 · Lunaxy 播放条」「Lunaxy 的迷你播放器到播放详情的转场框」「迷你播放器收回完整落位」「Mini Player to Now Playing」。

## 保持的运动

1. **两个连续对象**。一个外框从真实播放条矩形向播放器全屏边界展开，一个封面代理从小封面移动到大唱片的实际绘制区域。两者共用一个单调减速时钟。文本、背景与控制按钮各自按时间线出现。
2. **对齐同一套坐标**。把两端的屏幕坐标减去根容器原点，单独测量框和封面的矩形。返回前恢复播放条布局，在 pre-draw 后测它的真实位置。保持代理封面清晰，可按结束尺寸栅格化，再缩放到起点。
3. **完整收回再交接**。返回时外框在运动全程保持材质可见。末帧写入准确的目标矩形和圆角。让这个落位帧先绘制，再在原地把代理框交给真实控件。封面一路只有一份视觉所有权。不要在距目标只差一点时随位移淡掉框。
4. **材质可替换**。几何层只负责边界、圆角、行进进度和到达交接。绘制层可以用液态玻璃、实色、带描边卡片或其他材质，读取同一组几何。源控件、代理与目的控件使用对应材质，避免途中突然改色。
5. **安全结束**。减少动态效果或无有效几何时直接完成落位。取消、退出与重复操作要清理代理、恢复真实元素的显示状态，并用代次阻止过期交接。代理只负责画面，播放、队列和焦点由宿主管理。

## Lab 10 对照参数

| 轨道 | 原版值 |
| --- | --- |
| 开合时长设置 | 默认 770 ms，范围 300–970 ms |
| 位置、尺寸和裁切圆角 | 单调 `cubic-bezier(.20,.48,.30,1)`，无越位 |
| 返回的材质交接 | 运动时长减去 55 ms。准确落位并提交一帧后，代理在原地用 55 ms 淡出 |
| 开启时详情内容 | 进度约 0.34–0.90 渐显，大封面留到落位再交接 |

移植时可传入 `drawFrame(rect, radius)`。按「测量 → 代理接管 → 同步移动 → 提交目标帧 → 原地交接 → 清理」执行。验证最后几帧时，同时记录代理四条边和真实框的边界，确认相等后才发生材质交接。另测一版非玻璃材质，验证几何和交接不依赖玻璃着色器。

## 来源与互链

- [Lunaxy Lab 10 原版包](https://github.com/C666249/LunaxyMusic/releases/tag/lunaxy-lab-140210) · [原版展开](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/MainActivity.java#L15383) · [原版返回与终帧交接](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/MainActivity.java#L15681)
- [外框绘制](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/ui/PlayerSurfaceMorphView.java) · [封面绘制](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/ui/ArtworkMorphView.java) · [Lunaxy 项目反链](https://github.com/C666249/LunaxyMusic/blob/lab/docs/FMV_SHARED_ELEMENT_TRANSITIONS.md#lunaxy-player)
- [同类：歌单卡片 ↔ 歌单详情](lunaxy-playlist-hero.md) · [同类：签到数据飞行](web-crossflight.md)
