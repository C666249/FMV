# Android Design Porting · Web 视觉 → 原生能力

本仓库 `packages/web/` 是可复用 Web 样板，**不能直接冒充 Android Compose / RecyclerView 代码**。

| 视觉职责 | Web | Android Compose | Android View |
| --- | --- | --- | --- |
| Semantic colors | CSS custom properties | Material `ColorScheme` / design tokens | `ColorStateList` + theme resources |
| Typography | CSS `font-size` / line-height | `TextStyle` sp + fontScale | sp + TextAppearance |
| Motion | WAAPI / CSS / RAF | `Animatable`, `updateTransition`, gesture nested scroll | `ValueAnimator`, `SpringAnimation` |
| Sticky controls | `position:fixed` + safe area | `Scaffold` bottomBar + WindowInsets | ConstraintLayout overlay + WindowInsets |
| Scroll memory | Scroll container keyed by route | `rememberLazyListState` per screen / SavedStateHandle | RecyclerView LayoutManager state |
| Modal sheet | dialog + trap focus | ModalBottomSheet with lifecycle | BottomSheetDialog with window insets |

## 移植顺序
1. 先保证尺寸、行高、标题、safe area、键盘与滚动恢复。
2. 再实现对象身份连续性和手势可中断性，按照 `FMV` 保留运动行为；不要照搬 Web easing 毫秒数而忽视 Android velocity。
3. 最后调校阴影、模糊、背景粒子，后台必须暂停高开销渲染。
4. 变更只作用于 UI 组件；业务数据与系统权限事件接入通过宿主提供接口。

## 验证边界
当前唯一提炼的 Android 独立 Java View 组件位于 `packages/android/`，状态仍是 `extracted-beta`。Compose 版、Android Studio 可直接导入的完整设计系统 AAR 尚未交付，不能宣传为已实现。
