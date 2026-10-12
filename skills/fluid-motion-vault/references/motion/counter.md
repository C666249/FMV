# FMV-NUM-COUNTER-001 · 弹簧里程表数字（Spring Odometer Counter）

## 效果（Effect）

数字的每一位都拥有独立的裁剪窗口（Clipped Digit Column），窗口内部排列 `0–9`。当数值改变时，每一位数字独立上下滚动到目标数字，看起来像机械里程表 / 翻滚计数器，而不是整段文本瞬间替换。

## 动效 DNA（Motion DNA）

- 保留个位、十位、百位、小数位各自的“位身份（Place Identity）”。
- 每一位独立使用 spring 动画。
- 如果存在循环滚动，优先走到目标数字的最短路径（Shortest Wrap Path）。
- 使用 tabular / monospaced numeric width，避免数字宽度不同导致横向抖动。
- 顶部/底部可加渐变遮罩（Gradient Mask），让裁剪边缘更自然。

## 触发词（Trigger Phrases）

“数字滚动”、“里程表数字”、“KPI 数字滚轮”、“机械计数器”、“odometer”、“rolling digits”、“Counter”。

## 适合（Use When）

KPI、播放量、余额、计数、实时指标、统计卡片、价格/评分变化。

## 不适合（Avoid When）

大段文本、数字变化频率极高导致持续滚动影响阅读、仅需要从 0 缓动到目标值的普通 CountUp。

## 移动端（Mobile）

每一位数字做一个 `overflow:hidden / clip` 的窗口，在其中放置 0–9 数字带，然后只动画 `translateY / offset`：

- React Native：Reanimated
- SwiftUI：`offset + spring`
- Compose：`Animatable / AnimatedContent`
- Flutter：`SlideTransition / Transform`
