# Lunaxy Agent 前端演进与迁移分析（2026-12-09）
来源：Stable143 固定提交 0a443721a38c2622b8158e78657b2421df1c96f0，Lab17 06ce2f36ecc63ca496a32984bff62927cdc2516a 的历史记录。原文见 references/history；以下为源码复核，不代表真机验收。

| 版本 | 变化与保留价值 |
|---|---|
| R2 | 可审计执行摘要、工具参数和结果、原生 Markdown；不显示私有思维链。 |
| R4 | 移除冗长计划卡，只保留紧凑状态；超时后保留已成功工具结果。反例：只有状态不易判断长任务进度。 |
| R5 | 每轮恢复一个轻量处理过程卡，真实事件驱动、点开查看，零额外模型请求。 |
| R8 | 中央入口是任务浮层而非根 Tab；来源锚定弹性开合；3×3 Lattice 108ms步、864ms周期；冻结工具执行层。 |
| R9 | 加载器放在对应用户消息下；九格错峰全绿；紧凑右对齐用户气泡、无卡助手正文；输入可到四行、IME时收起建议。 |
| R10 | Header/composer浮层；真实歌曲引用点击直接播放，不重复请求模型。 |
| R11 | 真实Chevron 420ms弹性旋转；抽屉测高、级项逐联/逆序、快速反向从当前高度开始；歌名轻下划线、修复Android文本选择覆盖链接。 |
| R11-Hotfix2 | 禁止强制滚动。当前Stable143重新引入有条件followLatest，不能声称现版完全不自动滚动。 |
| V100 | 历史侧栏和自定义菜单；长按回填；继续执行卡片，真实授权。 |
| Lab11–17 | 模型与工具架构独立；Lab12弹性模型Tab；14–17边缘雾化参数、采样、正文裁剪与延长40px过渡。 |

## 当前源码 DNA
- LatticeLoaderView：ORBIT 0,1,2,7,-1,3,6,5,4；外围8点循环、中心弱；成功与失败均九点错峰渐变，34ms间隔、360ms单元收束；真实 elapsedRealtime。R8早期错误X与当前九格红不同。通用core的Reduced Motion使用静止而非原版呼吸，是有意迁移。
- AgentTraceCard：开 min(535,350+min(n,7)*24)ms，关 min(420,270+min(n,7)*18)ms；行开58ms起始、<=42ms步、总错峰<=180ms、245ms；关逆序<=32ms、<=120ms、175ms；实测高度及generation防旧回调。AgentToolTimelineRow 340/245ms高度、240/150ms内容、36ms错峰；AgentStatusMorphView 1050ms环、510ms收束勾/X。各层独立属性所有权，不要叠两套加载器。
- AgentAnswerReveal：先解析完整Spanned，按安全字符边界裁切；duration clamp(620,3800,round(length*2.25))。这是本地渐显，不是API真实流式；真流式以实际delta为准，避免半截Markdown重排。原safeEnd处理代理对和组合标记，不保证完整复杂emoji grapheme。
- AgentLatestJumpView：48dp触控区、约35dp视觉圆；1650ms轨道、480ms聚合/箭头笔画；离底22dp且非跟随时显示，主动点击跳最新，用户上滑停止跟随。项目可选Hotfix2更严格的无自动滚动。
- AgentSessionDrawer：宽min(354dp,窗口86%)；duration max(135,70+285*distance)，首18行18ms错峰、240ms显现；历史稳定ID和真实搜索/创建/重命名/删除回调。
- AgentPanel：运行状态、工具事件、答案渲染、键盘、引用、权限卡、语音状态各自独立；dock/底雾共280ms；IME打开建议120ms退场、关闭190ms恢复。原版消息菜单225ms出现、即时删除且字符图标；Study Hub共享菜单300ms生长、逆序、真实矢量更符合当前规则。
- AgentHeaderFog/EdgeGlassProfile：28dp blur、.73 mix、顶部 saturation .68、底部1.20；profile TOP 0→258dp/BOTTOM 122→258dp；实际HeaderFog另按实测clear boundary和EXTRA_FADE_PX构造遮罩，不能只抄常量冒充最终像素。保留操作区不透明平台、延长渐变而非提前遮住文字。按项目选实体/雾化，不强制玻璃。

## 原理迁移
过程卡：学习Agent检索→读节点→定位；Nexa查待办→预览→合并；记账Agent读账单→统计→候选分类。每行绑定真实callId与状态；不可伪造工具、计时或思维链。显示可观察执行摘要和允许公开的摘要，参数及结果由宿主脱敏。
引用：歌曲→播放、知识节点→画布、Todo→详情、账单→原记录，稳定对象ID+直接动作，无需重复请求模型。写操作预览/确认、权限、网络与音频全部由宿主负责。
不把Lunaxy整套界面照搬；提取状态、几何、节奏、依赖与边界。每个新案例保留来源、实际效果、最佳机制、反例，不覆盖原件。
