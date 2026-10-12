# FMV-LOAD-LATTICE-001 · 点阵任务加载器（Lattice Task Loader）

## 分类（Category）
UI Motion / Loading / Agent Status / Progress Feedback

## 效果（Effect）
一个由 3×3 或 4×4 小单元组成的任务状态加载器。

在 `working` 状态时，各 Cell 通过不同相位（Phase Offset）依次亮起，形成方向明确的微型点阵动画；旁边可同步显示处理文案与实时耗时。任务结束后，运行中的点阵层淡出，同一个点阵区域收束为完成或失败图案，并将文案切换到 `Done in` / `Failed after`。

## Motion DNA

1. **Lattice Identity｜点阵对象身份**
   - Working、Done、Error 都复用同一个 3×3 / 4×4 几何区域。
   - 不要工作时一个 Spinner、结束后突然替换另一枚图标。

2. **Phase-offset Wave｜相位传播**
   - 每个 Cell 根据 Pattern 获得不同 animation delay。
   - 主要通过 opacity / glow 建立方向，不需要大幅位移。

3. **Pattern = Timing Map｜模式是时间映射**
   - `arrow / dots / ripple / spiral / orbit / snake / sweep / spin / rain / pulse`
   - 这些是同一个组件的不同时间相位图，不应拆成十个独立 Loader。

4. **Status Resolution｜状态收束**
   - `working` 层淡出。
   - `done / error` Mark 层在原位置显现。
   - 视觉状态变化不能导致布局跳动。

5. **Live Timer｜实时耗时**
   - Working 时可持续显示计时。
   - Done/Error 后保留最终耗时。
   - 使用 tabular / monospace 数字，避免宽度抖动。

6. **Text Crossfade｜文字切换**
   - `Thinking` → `Done in` / `Failed after`
   - 可使用轻微 opacity + blur 过渡。
   - Reduced Motion 下取消 blur。

7. **Accessibility｜可访问性**
   - 外层保持 `role="status"`。
   - 屏幕阅读器需要得到进行中 / 完成 / 失败以及耗时的完整语义。

8. **Reduced Motion**
   - 不完全取消状态反馈。
   - 归零相位差并改成更慢、更统一的呼吸。
   - Done/Error 不再做明显 scale morph。
   - 文本不使用 blur。

## 内置模式（Patterns）

### 3×3
- `arrow`
- `dots`
- `ripple`
- `spiral`
- `orbit`
- `snake`

### 4×4
- `orbit`
- `snake`
- `sweep`
- `spin`
- `rain`
- `pulse`

默认：
- 3×3 → `orbit`
- 4×4 → `sweep`

## 状态（States）
- `working`
- `done`
- `error`

## 参考参数（Reference Parameters）
- `grid = 3`
- `pattern = "orbit"`
- `shape = "round"`
- `cellSize = 6`
- `gap = 2`
- `fontSize = 14`
- `step = 90ms`
- `idleOpacity = 0.15`
- `glow = false`
- `showTimer = true`

这些参数是原实现的节奏参考，不要求跨平台机械照搬。

## 触发词（Trigger Phrases）
- “Lattice Loader”
- “点阵加载动画”
- “AI 思考过程加载器”
- “3x3 loader”
- “4x4 loader”
- “Thinking 旁边用点阵动画”
- “加载完成后点阵变成勾”
- “失败后点阵变成叉”
- “带耗时的 Agent Status”
- “用 FMV-LOAD-LATTICE-001”

## 适用场景
- AI Agent / Copilot 正在思考、搜索、生成
- 工具调用状态行
- 上传、导出、分析、同步等异步任务
- 需要显示处理耗时的 Processing UI
- 希望替代普通 Spinner 的品牌化 Loading

## 不适合
- 已有明确 0–100% 的精确进度
- 全屏复杂 Loading 场景
- Toggle / Tab 等选择控件
- 只需瞬时点击反馈的小按钮

## 与 Status Mark 的区别
- `FMV-STATUS-001`：单个圆环/弧线 → Check/Cross，适合紧凑任务状态。
- `FMV-LOAD-LATTICE-001`：点阵相位动画 + 文案 + Timer → Done/Error，适合 AI/Agent 处理过程和等待可视化。

## 移动端移植（Mobile Port）

### React Native
- 普通 View Grid + Reanimated 即可，不需要 GPU。
- 每个 Cell 根据 Pattern Phase 设置 Delay。
- Done/Error 继续复用同一 Grid，通过 opacity map 切换图案。
- Timer 避免每帧触发 React re-render。

### SwiftUI
- Grid / LazyVGrid
- TimelineView / PhaseAnimator / animation
- AccessibilityLabel / AccessibilityValue

### Android Compose
- Row/Column/Grid
- InfiniteTransition
- `delayMillis` 按 Pattern Phase 偏移
- `semantics { stateDescription = ... }`

### Flutter
- Wrap / Grid
- AnimationController + Interval
- 每个 Cell 根据 Phase 计算 opacity
- Semantics 提供 working/done/error

## 验收标准（Acceptance）
- Working 时亮度传播方向清晰，不是所有点同时闪。
- 3×3 / 4×4 布局全过程不跳动。
- 切到 Done/Error 时运行层平滑消失，Mark 层在原位置出现。
- Timer 更新不引起明显宽度抖动。
- 新状态到来后旧循环停止。
- Reduced Motion 下仍表达“正在进行”，但动态强度显著降低。
- 屏幕阅读器可获知进行中、完成、失败和耗时。

## 来源（Source）
React Bits · Lattice Loader  
https://www.reactbits.dev/c/micro/lattice-loader
