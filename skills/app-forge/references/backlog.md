# 下一阶段蒸馏候选（尚非成品）

仅凭生产源码能确认存在，不代表已有独立版本。按价值优先级建议：

| 来源 | 候选 | 理想目标 |
|---|---|---|
| Nexa | 弹簧数字 + SVG 环形进度（`nexa-motion.js`） | 拆成两个独立模块 |
| Nexa | `noteMorph`、卡片/详情空间转场 | Shared-element 引擎 |
| Nexa | `createJellyRadio` / Tab 惯性滑动 | 控件包 |
| Lunaxy | `Starfield3DView`、`Starfield3DMath` | 2D / 3D / gyro / audio 逐级降级 |
| Lunaxy | `AgentPanel`、`AgentTraceCard`、`AgentToolTimelineRow` | Agent UI Kit（不混入音乐工具） |
| Lunaxy | `AgentRuntime`、`AgentToolRegistry` | 独立运行时，安全鉴权/工具调用边界 |
| Lunaxy | `LightSweepPainter`、`LightSweepMiniProgressView` | 动态进度绘制器 |
| Lunaxy | `PlaylistHeroMorphView`、`ArtworkMorphView` | Shared-element Motion Kit |
| LumiFloat | `OverlayService`、`OrbDismissGesture` | 独立的权限与浮窗能力模块 |
| LumiFloat | `SheetPhysics`、`SheetViewportGeometry` | Android 可中断抽屉物理 |
| LumiFloat | `ScreenCaptureService`、`OverlayCrop` | 单独系统权限包 |

**切忌一次性把这些都标为 extracted/verified；需要逐个提炼、Demo、单测及平台实际验证。**


资产登记：`APP-AGENT-PANEL-CANDIDATE`、`APP-OVERLAY-TOOLKIT-CANDIDATE`、`APP-LIGHT-SWEEP-CANDIDATE`。这些条目只有候选描述，**没有已提取的可调用源码**。
