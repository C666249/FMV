# FMV-STATUS-001 · 生命周期状态变形（Lifecycle Status Morph）

## 效果（Effect）

同一个圆形状态图标在整个任务生命周期中保持对象身份（Object Identity）：

- `pending`：虚线 / 分段等待环。
- `running + determinate`：确定进度，圆弧长度直接映射 0–100%。
- `running + indeterminate`：不知道具体进度时，使用持续旋转的部分圆弧。
- `done`：圆环完成 → 原地绘制绿色 ✓ → 可选地延迟给标签加删除线。
- `failed`：错误色圆环 → 原地绘制 ×。
- `cancelled`：取消态 ×，视觉应比 failed 更弱、更中性，避免把“取消”误读成“失败”。

## 动效 DNA（Motion DNA）

- 不要把等待图标、进度图标、完成图标当成三个无关组件直接替换；应让圆环几何连续变化（Morph）。
- `progress` 更新时，继续重定向同一个圆弧（Retarget），而不是重新创建图标。
- Indeterminate 模式使用连续 travel / rotation。
- 任务结束后，结果 glyph（✓ / ×）在同一位置绘制出现。
- 参考实现的时间性格：Morph/Spring 约 `300ms`；勾/叉绘制约 `240ms`；删除线在结果绘制开始后再额外延迟约 `60ms`。

## 触发词（Trigger Phrases）

“任务完成变勾”、“进度环变勾”、“加载完成原地变 ✓”、“spinner morphs to check”、“progress circle to check”、“async task state”、“上传/发送/生成状态”。

## 适合（Use When）

上传、下载、AI 生成、邮件发送、保存、同步、导出等需要明确生命周期反馈的任务。

## 不适合（Avoid When）

普通页面跳转、Tab 切换、纯装饰 Loading、没有真实状态变化的背景动画。

## 移动端（Mobile）

圆环和 Path 动画非常适合原生化：

- React Native：`react-native-svg + Reanimated`
- SwiftUI：`Shape.trim + animation`
- Jetpack Compose：`Canvas / Path + Animatable`
- Flutter：`CustomPainter + AnimationController`

重点移植 `strokeDasharray / strokeDashoffset / glyph draw` 的行为，不需要复制 Web DOM。
