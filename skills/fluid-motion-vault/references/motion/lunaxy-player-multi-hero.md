# FMV-HERO-PLAYER-MULTI-001 · Lunaxy 多元素共享转场

**一句话调用：**「做 FMV 的共享元素转场，像 Lunaxy Mini 到播放详情，所有能对应的元素分别落到自己的位置。」

- [交互演示 v1.0](../../../../docs/transitions/shared-elements/v1.0/index.html)（Web 独立示意，不是原生实现）
- **Android 原版：** Lunaxy V169 Stable，固定提交 `8dd2578d6560f8ca0a6c10637f4006bb7280a913`。[播放页与全局时钟](https://github.com/C666249/LunaxyMusic/blob/8dd2578d6560f8ca0a6c10637f4006bb7280a913/app/src/main/java/com/xingyu/music/MainActivity.java)（`startPlayerControlsHero` / `movePlayerControlsHero` / `clearPlayerControlsHero`）、[控件轨道](https://github.com/C666249/LunaxyMusic/blob/8dd2578d6560f8ca0a6c10637f4006bb7280a913/app/src/main/java/com/xingyu/music/ui/PlayerControlsHeroView.java)、[原胶囊视图](https://github.com/C666249/LunaxyMusic/blob/8dd2578d6560f8ca0a6c10637f4006bb7280a913/app/src/main/java/com/xingyu/music/ui/MiniResolverStatusView.java)。
- [Android 16 双向验收](https://github.com/C666249/LunaxyMusic/actions/runs/49843797406)验证中间位置、单一视觉所有权、归位后按钮仍能暂停、减少动态效果直达。普通模式的逐帧采样放慢模拟器时钟，不能据此宣称真机帧率；未验证所有滚动和极端字号。正式版[构建及签名验证](https://github.com/C666249/LunaxyMusic/actions/runs/49844976960)。

## 配对清单（先配对，后选动画）

| 同一对象 | 起点 → 终点 | 如何连续 |
| --- | --- | --- |
| 封面 | Mini 方圆封面 → 详情唱片 | 同一轨道测量矩形、半径、裁切与视觉中心 |
| 进度胶囊 | Mini 右上（起播确认态居中）→ 详情原「正在播放」位置 | 同一个活视图，保留玻璃、加载阶段和退场计时；没显示就不凭空创建 |
| 歌名 | Mini 左对齐小字 → 详情居中标题 | 对准真正的字形起点和基线，连续改变字号、颜色和可用行宽 |
| 歌手 | Mini 副标题 → 详情副标题 | 歌手在同一轨道；仅详情有的专辑信息晚些出现，不冒充共享对象 |
| 播放／暂停键 | Mini 操作键 → 详情主键 | 同一播放状态，插值按钮尺寸、中心和材质；代理仅绘制，真实点击仍交给原控件 |

## 通用做法

1. **默认扫描全部候选。** 以业务对象 ID + 语义角色建表，例如 `trackId:artist`、`trackId:transport`。凡是同一对象、两端可见且可测量、不会增加操作冲突的均建立配对；额外标签、不同实体、离屏/遮挡目标则留在局部进退场。不是让所有视图一起飞。
2. 从实际画面取端点，在同一根坐标系内各走自己的几何轨道。动的是字就量基线，动的是按钮就抓中心，动的是图就配裁切；材质用真实层或适配。避免逐帧量已变换的节点造成反馈漂移。
3. 一个主进度 `p` 决定各轨道的空间位置及外壳展开：一起减速、分别对准。返回复用轨道逆序；单对象不重复显现，不能用整体淡入代替路径。若允许中断，在当前显示状态反向或重定向，不先跳到起点。
4. 活进度优先保留同一节点；跨层代理只绘制、不抢焦点、不重复朗读。终点同帧归还原控件，异常、换歌或减少动态效果也必须恢复真实节点。不改变播放、同步、授权等业务流程。
5. 移植时至少验证开启、收回、取消/反向、端点移位、数据刷新和 Reduced Motion。证据应区分“通过状态测试”“看过实际画面”和“物理真机流畅度”。

**不同业务举例：** 列表→文章详情可共享同一篇的封面、标题、作者和收藏键；订单卡→订单详情可共享订单号、真实进度和金额，但不同语义的“待付款/实际付款”不能配对。单元素或可变滚动锚点另见[共享元素案例目录](shared-element-continuity.md#shared-element-projects)。
