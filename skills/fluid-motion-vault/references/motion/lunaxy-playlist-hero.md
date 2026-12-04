# FMV-HERO-PLAYLIST-001 · Lunaxy 歌单卡片 ↔ 歌单详情

归属：[FMV 共享元素转场](shared-element-continuity.md#shared-element-projects)。来源为 Lunaxy Android Lab 10 的原生 View 实现，FMV 收录为源码案例和移植契约。

调用词：「FMV 共享元素转场 · Lunaxy 歌单」「Lunaxy 歌单到歌单详情」「歌单封面飞入详情」「歌单返回原卡片」「playlist card hero」。

## 保持的运动

1. **按歌单 ID 锁定同一张卡片**。分别测量卡片容器、封面、标题、副标题，以及文本字号。代理用一组进度在各自的起终几何之间插值，保持封面和文字的相对身份。
2. **先把代理画在源位置**，再在同一显示周期收走真实元素。正文按独立的裁切和细节揭示轨道出现，避免两个页面的密集文字同时叠在一起。
3. **返回按真实列表重测**。先恢复列表滚动位置，再重新找原歌单对应的行、封面和文字。Lab 10 给返回路径额外一个布局帧。仍未取得可用尺寸时在有限的 pre-draw 机会内重试，之后走宿主普通页面过渡。
4. **支持途中反向**。直接从现有进度反向，在归位时恢复正确的列表页和原歌单卡片。减少动态效果、卡片离屏或布局失效时，交接后仍要恢复可读内容，清空代理和临时裁剪。

Lab 10 使用 `max(170ms, round(840ms × 剩余进度距离))` 和 `cubic-bezier(.20,.48,.30,1)`。验收时测列表滚动后的推入、系统返回、途中返回、原卡片离屏和无障碍降级。重点看返回是否落在同 ID 的行，标题是否保持对齐，是否出现重复可见的标题或封面。

## 来源与互链

- [Lunaxy 原版编排](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/MainActivity.java#L4486) · [反向与交接](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/MainActivity.java#L4643) · [卡片、封面和文字代理](https://github.com/C666249/LunaxyMusic/blob/59a890016ade0348badd1784901f8753854cfede/app/src/main/java/com/xingyu/music/ui/PlaylistHeroMorphView.java)
- [Lunaxy 项目反链](https://github.com/C666249/LunaxyMusic/blob/lab/docs/FMV_SHARED_ELEMENT_TRANSITIONS.md#lunaxy-playlist) · [同类：迷你播放落位](lunaxy-player-landing.md) · [同类：签到数据飞行](web-crossflight.md)
