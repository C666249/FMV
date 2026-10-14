# FlowLedger v2.1.14 · Android 原生动效源码案例

源仓库：`C666249/FlowLedger`，`main` 冻结 commit `560e6579e2989b1773d70bed57b324918af61867`。FlowLedger 的 `CHANGELOG_V2.1.14.md` 可核实此版本。以下 5 份 UI-only Kotlin 文件是**从上述 commit 直接复制**，保留包名 `com.monkeys.flowledger` 和原类名，便于逐字比对，不是重新实现的伪代码。

| 文件 | 原用途 | 可复用功能 |
|---|---|---|
| `ElasticSegmentBar.kt` | 底部 3 Tab | 420ms 共享 Thumb 伸缩/回摆，点击切换回调 |
| `LedgerSwipeRow.kt` | 交易行 | 原生 touch interception、橡皮筋曲线、档位震动、编辑/删除回调 |
| `LedgerDeleteFlight.kt` | 离场 | 截图成 Bitmap ghost，沿右上弧形轨迹飞出并在结束回调 |
| `LedgerListReflow.kt` | 删后补位 | ListView 稳定 ID `FLIP` 360ms |
| `UiKit.kt` | UI 工具依赖 | dp、圆角背景、TextView/LinearLayout 的辅助构建 |

## 按原版源码做独立案例

1. 在一个 Android View Kotlin 测试项目中复制上述五个文件至 `src/main/java/com/monkeys/flowledger/`，或统一变更 `package`，并处理相应 import。无需原版数据库、支付监听与权限。
2. `ElasticSegmentBar(context,listOf("首页","统计","设置")){ selected -> /* 仅切换视图 */ }` 加入页面底部，创建时要求有实际测量宽度；硬件动画关闭时自动 snap。
3. 用 `ListView` + 拥有**稳定 getItemId** 的演示 Adapter，行用 `LedgerSwipeRow(context)`；向它的 `surface` 插入实际展示内容，设置 `onEdit`、`onDelete`、`onOpen`。`LedgerSwipeRow` 自行调用 `LedgerDeleteFlight.launch()`；它只触发宿主 `onDelete` 回调，**不会调用任何数据库**。
4. 删除回调中调用 `LedgerListReflow.removeAndAnimate(list) { demoItems.removeById(id); adapter.notifyDataSetChanged(); true }`。该 API 只处理布局位置和动画，不维护数据。
5. 使用触屏测试操作：轻滑达到 16% 宽度/52dp 档位触发 Tick，继续到 37%/116dp 档位触发 Long Press 触觉，再松手体验右上抛出、剩余行 FLIP 补位。手势与 haptic 必须在 Android 设备亲测，不以浏览器的 `navigator.vibrate` 代替。

## 特别提醒
- `LedgerSwipeRow` 源码中的 `performHapticFeedback` 是 View API；Web 模拟不代表真机震感。
- `UiKit.kt` 含同名 helper，合入已有大型应用时勿直接复制覆盖同名方法；优先改 package 或给 helper 命名空间。
- 原源码目前针对 `ListView`，不能声称直接兼容 `RecyclerView` 或 Compose。
- 数据删除由调用方负责，必须实现 Undo / 删除确认等产品层业务规则；本库不碰锁定的 FlowLedger Stable 数据库与监听链。
- 当前标记 `extracted-beta`：源码可以比对、Web Demo 与 JS 纯模型可测试；没有替你完成 Android 真机兼容性/震感验证。
