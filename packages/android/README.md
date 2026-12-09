# Android View 组件（Lunaxy V133 提取适配版）

依赖：Android SDK / Android View 系统；无 Lunaxy 播放器依赖。包名：`dev.personalapp.forge`。可以按需复制 `NeighborYield.java`、`LongPressReorderController.java`、`DualFaceCardView.java` 到目标工程，或者后续独立发布 AAR。

> 验证等级：编写并静态核查了独立实现，**尚未在用户实际设备上运行真机回归**，不要无审查地替换 Lunaxy 原始实现。

## 排序控制器接入（ListView）

```java
LongPressReorderController reorder = new LongPressReorderController(this, listView,
    new LongPressReorderController.Callbacks() {
        @Override public int itemCount() { return songs.size(); }
        @Override public void commit(int from, int to) {
            if (from == to) return;
            Song moved = songs.remove(from);
            songs.add(to, moved);
            adapter.notifyDataSetChanged();
            // 由宿主自行提交持久化/撤销记录。
        }
    });
// 每次 getView() 或 Adapter.onBind 时：
// reorder.attachHandle(holder.dragGrip, convertView, position);
```

在 Activity 的 `dispatchTouchEvent` **已经存在的逻辑中**优先透传：

```java
@Override public boolean dispatchTouchEvent(MotionEvent event) {
    if (reorder != null && reorder.consumeTouch(event)) return true;
    return super.dispatchTouchEvent(event);
}
```

关闭页面或销毁窗口时调用 `reorder.cancel()`。不要将这个示例直接加入原版播放器；稳定工程应由局部安全迁移方式集成。

与 `RecyclerView` / Compose 不可假装完全兼容：需要开发独立适配器，不能直接使用此 `ListView` 控制器。

## 双面翻转接入

```java
DualFaceCardView card = new DualFaceCardView(context);
card.setFaces(coverImageView, lyricsScrollView);
card.flipToBack(true);  // 不销毁 lyricsScrollView，保留滚动位置
card.flipToBack(false); // 途中可以反向
```

若封面/歌词数据变了，更新各自 View，而非再次 `setFaces()`。无障碍可遍历性会在 0.5 进度处切换。


## 原生液态玻璃（Android 13+）
[FMV-MATERIAL-ANDROID-GLASS-001](../../skills/fluid-motion-vault/references/motion/android-liquid-glass.md)：原生 [glass Java 模块](src/main/java/dev/personalapp/forge/glass/) 与 [Lunaxy Lab4 原始源码档案](reference/lunaxy-v140-lab4/README.md)，含 16 项参数及 7 预设。独立宿主、真实同窗背景、宽范围 GPU 保护；不要整体复制业务 Activity。

## Agent 文件生成
[FMV-AGENT-ARTIFACT-001](../../skills/fluid-motion-vault/references/layout/agent-artifact-output.md)：`agent/AgentArtifactStore.kt` 负责实际 DOCX/PDF/HTML/MD/JSON/TXT/CSV/PNG，本地生成，无需 Python。宿主接 FileProvider 和系统保存/分享，不能直接运行模型代码。参考 Nexa 固定提交和当前验证状态。
