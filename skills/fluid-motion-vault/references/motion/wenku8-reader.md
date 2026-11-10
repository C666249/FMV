# Wenku8 Flutter v0.5.6 · 阅读场景与浮动工具

**来源**：原作者 [mikufoxxx/Wenku8_Flutter](https://github.com/mikufoxxx/Wenku8_Flutter)，固定源码 commit `24a31d15093fbdab2131872fcfbd97d1801da98d`。这是 **documented reference**：只保存 Motion DNA / 映射 / 移植说明；没有在 FMV 中复刻或复制原项目源码；真机行为不标 verified。

**设计主张**：沉浸阅读时内容是主体；过渡只应该在书页、工具面板和位置栏等语义边界发生，不影响正文排版或滚动锚点。

**共性约束**：保留 Object Identity；从当前 presentation state 中断并 Retarget；Reduced Motion 下保留功能但去掉空间性弹动；正文/按钮仍具可访问性；不要在独立胶囊/菜单/列表中重复采样造成性能浪费。

## FMV-WK8-READER-001 · 阅读页抽屉与边距连续（Reader Sheet Motion / Margin Clip）

- **对象 / 入口**：`ReaderSheetMotion / ReaderPageMarginClipper`；**触发**：阅读器选项 Sheet 打开/关闭。
- **状态 / 变形**：利用 RenderProxyBox 将抽屉运动、背景页边距和裁剪协同；沿阅读页原来的坐标系运动，避免控制浮层压住正文焦点。。
- **Motion DNA**：字体/章节/行距工具抽屉
- **适用**：滚动正文跟随抽屉整体缩放而引起字符跳动；**避免**：保证正文真实可选中与朗读语义，动画完成后恢复静态 paint。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/reader_sheet_motion.dart:8-313](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/reader_sheet_motion.dart#L8-L313)。

## FMV-WK8-READER-002 · 同一书页的翻页分层（Reader Turn Part）

- **对象 / 入口**：`ReaderTurnPart / ReaderTurnScope`；**触发**：上一页→下一页。
- **状态 / 变形**：同一 page turn scope 管理可移动内容和暂存位；RenderProxyBox 按帧绘制转场，保持命中与语义窗口一致。。
- **Motion DNA**：横向/分栏翻页、沉浸阅读
- **适用**：对长正文文本每个字符施加 3D 翻折；**避免**：控制渲染边界与阅读位置，Reduced Motion 直切。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/reader_turn_motion.dart:154-430](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/reader_turn_motion.dart#L154-L430)。

## FMV-WK8-READER-003 · 阅读器跟随式浮动 Dock（Reader Follow Dock）

- **对象 / 入口**：`ReaderFollowDock / _ReaderFollowPlacement`；**触发**：读书时工具进入/退出。
- **状态 / 变形**：独立动画控制器+FlowDelegate 管理工具图标的进入、定位与逐项重排；父正文不受工具移动影响。。
- **Motion DNA**：听书、目录/进度小工具
- **适用**：在正文层插入绝对定位按钮导致排版震动；**避免**：工具是独立 overlay/chrome，离屏暂停 ticker，焦点可达。。
- **跨端移植**：undefined
- **Reduced Motion**：保留位置、标题、焦点、点击和状态更新，空间形变/错峰回弹退化为即时或短淡入；**源代码证据**：[Wenku8 原版 lib/reader_chrome.dart:652-801](https://github.com/mikufoxxx/Wenku8_Flutter/blob/24a31d15093fbdab2131872fcfbd97d1801da98d/lib/reader_chrome.dart#L652-L801)。

## 集成验收（Acceptance Criteria）

1. 使用原项目的实际入口验证触发对象、正反向动作和滚动中重入；不把源截图误当作动效录屏。
2. 连续点击两次、快速返回、切换方向、屏幕旋转和大字体下不跳点、不掉焦点、不丢内容。
3. Reduce Motion 开启后所有状态仍可到达；重复 30 次后无重复 Overlay、未释放 ticker、遮挡层或滚动重置。
4. 性能等级仅为源码分析，没有跨平台复刻与手机 FPS/电量实测；若要 App Forge 可执行组件，请另建源码/测试并提升 level。
