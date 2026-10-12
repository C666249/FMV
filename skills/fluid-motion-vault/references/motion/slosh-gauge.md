# FMV-GAUGE-SLOSH-001 · 惯性液体仪表（Inertial Slosh Gauge）

**来源 / Source：** React Bits · Slosh Gauge  
**官方网址 / URL：** https://www.reactbits.dev/micro/slosh-gauge

## 效果（Effect）
这是一个有“液体惯性”的纵向液位仪表。目标值变化时，液位不会僵硬跳到新高度，而是以阻尼弹簧方式追赶目标；运动速度会让液面向一侧倾斜，撞到 0% 或 100% 边界时还会根据 splash 参数产生反弹。开启 interactive 后，用户可以直接按压/拖动液位，也可用键盘调整。

## 动效 DNA（Motion DNA）
- **双状态模型（Target vs Simulated State）**：`L` 是目标液位，`x` 是当前模拟液位，二者不能混为一个值。
- **速度驱动液面（Velocity-driven Surface）**：液面倾角来自当前速度，而不是随机 wave。
- **阻尼与黏度（Damping / Viscosity）**：viscosity 改变响应速度、过冲和稳定时间。
- **边界反弹（Boundary Splash）**：撞击顶部/底部后按 splash 系数反向速度。
- **直接操控（Direct Manipulation）**：拖动时目标值跟随手指，松手后液面继续按物理惯性收敛。
- **读数连续性（Readout Continuity）**：文字读数与目标液位同步，视觉液体负责表达“响应过程”。

## 默认参数性格（Default Character）
- `viscosity ≈ 0.15`：响应快但仍有液体感。
- `tilt ≈ 0.45`：液面随速度明显倾斜但不夸张。
- `splash ≈ 0.42`：撞边后有可见回弹。
- 时间步长采用小步积分，防止低帧率下模拟爆炸。

## 触发词（Trigger Phrases）
“液位计”“液体仪表”“进度条像水一样晃”“容量变化有惯性”“能量槽液面倾斜”“Slosh Gauge”“liquid meter”“slosh animation”。

## 适用 / Use When
- 数值语义本身接近“容量/液位/能量/蓄积”。
- 希望用户感到数值变化有质量和惯性，而非纯数字跳变。
- 可作为可交互的纵向调节器。

## 不适用 / Avoid When
- 金融金额、精密计量或严肃告警，液体晃动会降低读数稳定感。
- 高频每秒几十次更新的 telemetry，除非做平滑/节流。
- 进度必须严格线性、不能出现视觉过冲的场景。

## 移动端（Mobile）
- React Native：用 Reanimated shared values 模拟 `target / position / velocity`；液面可用 `react-native-svg` polygon/path 或 Skia。
- SwiftUI：`TimelineView/Canvas` 或 `Shape` + 自定义 spring state；液面 path 根据速度倾斜。
- Compose：`Canvas` + `Animatable`/自定义 velocity integrator。
- Flutter：`CustomPainter` + `Ticker/AnimationController`。
- 触摸时使用绝对 Y → 0–100% 映射，并禁用父级滚动冲突区域。

## 可访问性（Accessibility）
- 非交互模式使用 meter/progress 语义；交互模式使用 slider 语义。
- Reduced Motion：取消倾斜与过冲，直接或临界阻尼地追到目标值。
- 不能只用液面高度传达数值，保留文本读数或语义值。
