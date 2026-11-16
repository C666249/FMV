# FMV-TAG-YIELD-JELLY-001 · 标签让位果冻切换

状态：extracted-beta · Lexi v1.11.0，原生 Android View 实现；真机动态验收待进行。

## 用途与相邻组件

该组件用于词典内部二级内容标签（释义 / 英文 / 例句 / 拓展）、卡片式详情分段选择。复用 FMV-SELECT-JELLY-001 的材质和选中胶囊身份、FMV-DRAG-YIELD-001 的邻项让位语义，并加入真正的数据内容页同步过渡。它**不是**整体页面导航 Tab，也不替代已收录的卡片栈与分段控制。

## Motion DNA

1. **同一枚高亮胶囊**：活动胶囊从旧标签 x/width 移动到目标 x/width，途中宽度允许约 +9.5% 的单峰拉伸，但中心位置严格单调趋近，不可越过终点再弹回。
2. **邻项真实让位**：宽度权重选中项 1.30、其它三个各 0.90（四项之和固定为 4.0），每项中心位置按实时动画进度更新，周围标签真实平移并最终稳定；禁止仅改变颜色模拟让位。
3. **图标/文字稳定身份**：所有标签 View 长期存在，动画中不重新 inflate 标签，文字字重和色彩随选中进度变化；不使用 emoji 或字符箭头作为控制。
4. **内容分层切换**：标签先动，内容约 70–130ms 后启程。旧内容轻微上移约 9dp、渐隐；新内容从约 +11dp 滑入并渐显；父容器高度以真实测量值 310ms 平滑变化，结束恢复 wrap-content。不要将四组释义拼接在同一栏里。
5. **标签配置**：Lexi 释义、英文、例句、拓展分别绑定不同内容；英文按词性义项分组，例句逐条中英对应；缺资料时明确少字空态，不把 API 技术日志写到正文。
6. **重定向**：若尚未切完用户再次点击，先保留当前屏幕可见的新标签内容，取消旧的高度动画及旧 View 的淡入淡出，然后以当下显示的标签中心为新起点，平滑移动至下一目标。
7. **手感**：标签运动约 365ms，单调缓出 PathInterpolator(.16,.77,.23,1)；内容高度约 310ms；不采用过强 Overshoot，精致但克制。
8. **无障碍/降低动态效果**：每个标签独立可聚焦，有阅读标签；Reduce Motion 时直接切到目标内容，不在视图中留下透明的旧页面。所有标签均不依赖颜色单独传达选择。

## 实现引用

- [Lexi YieldJellyTagBar.java](https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/YieldJellyTagBar.java)
- [可单独验证的 YieldJellyGeometry.java](https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/YieldJellyGeometry.java)
- [Lexi MainActivity 中的 createDictionaryTabContent / switchDictionaryTab](https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/MainActivity.java)

## 验收动作

- 四个标签来回快速点击，不出现胶囊瞬间跳位、双重高亮、邻项错位、重复英文释义或页面闪白。
- 分别切到不同长度内容（多段英文 / 空例句 / 多行中文），容器高度连续跟随，没有突然大块空白。
- 将系统减少动态效果打开后再切换，每项仍可点、文本仍可读。
- 离线/在线刷新词义后维持用户当前标签，不强制重置到“释义”。

暂未通过 MagicOS 真机录屏验收前，不宣称动画已经正式稳定。