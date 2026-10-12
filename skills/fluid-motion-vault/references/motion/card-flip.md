# FMV-CARD-FLIP-001 · 3D 双面卡片翻转（封面 ↔ 歌词）

## 语义

同一张卡片**围绕竖直轴旋转**，正面是封面，背面是可滚动歌词；反面不能在每次翻转时重新创建，否则会丢歌词滚动状态。可泛化为记忆卡片（问题/答案）、商品详情、照片背注等。

## 原始实现（Lunaxy V133）

`app/src/main/java/com/xingyu/music/ui/ArtworkFlipView.java`：

- 原生 `FrameLayout` 同时保有 `front` 和 `back` 两个 `View`，始终参与布局；中点时交换两面 `VISIBLE/INVISIBLE`，不 remove/add 视图。
- 两面摄像机距离均设为 `8000 × density`，避免近距离透视夸张。
- 动画进度 `p∈[0,1]`：`front.rotationY = −180°×p`；`back.rotationY = 180°×(1−p)`。
- 翻到背面时 `p≥0.5`，背面变可见，正面隐藏；不可见面标记为无障碍不可遍历。
- 时间：全程基准 `420ms`，使用 `AccelerateDecelerateInterpolator`；若途中反向：`max(100ms, round(420ms × |target−current|))`。原始 Reduced Motion 约 `100ms`。
- `showLyrics(boolean)` 可打断当前动画并**从正在显示的 progress 继续**，不是跳回 0。
- 离开 View 时取消动画/回初态；初次布局无需等待外部异步加载。

## 注意事项

翻面中点应避免出现两张可见面相互覆盖；两面 `backface` 规则跨 Web/Native 不同。前后内容需要同尺寸约束，歌词滚动容器保留在 back View；图像异步更新时不要调用 `setFaces()` 重置滚动位置。

## 平台

- Android View：App Forge `packages/android/..../DualFaceCardView.java` 独立实现，移除了 Lunaxy 的 `SpringMotion` 耦合，支持 Reduced Motion 参数和当前进度反向。
- Web：App Forge `packages/web/flip-card.css` 与 `flip-card.mjs`，`backface-visibility` + 同一 progress 目标；提供 keyboard / reduced-motion。
- Compose/SwiftUI：保持两面 identity，避免切换条件直接销毁背面内容；使用相同 progress 计算旋转。

## 测试

高速连点正反翻转、翻到一半反向、歌词滚动位置保持、屏幕旋转、Reduced Motion、前后面控件 focus/TalkBack、加载中新封面更新。

## 触发词

封面翻转、翻背面歌词、双面卡片、card flip、album lyrics back、3D rotateY、flip artwork。
