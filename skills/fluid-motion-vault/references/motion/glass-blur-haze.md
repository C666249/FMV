# FMV-GLASS-HAZE-001 · Haze 背景动态模糊（Source-backed Blur）
来源：https://github.com/chrisbanes/haze · Apache-2.0。
依赖：`dev.chrisbanes.haze:haze` + `haze-blur`，两者同版本；`haze-blur-materials` 提供预设。

## Motion DNA
对象：相册底部固定操作栏；源：可滚动的照片墙。用户滚动，玻璃栏保持位置，底层取样平滑变化。
状态：源内容变化/滚动不改变前景对象身份；新相册切换时清除旧源缓存，避免出现上一相册照片。
视觉：`hazeSource(state)` 标记底图，`hazeBlur(input=HazeInput.Sources(state), style=HazeMaterials.thin())` 用于前景浮层。推荐提供无模糊的可访问性和省电降级。
避免：在每一张网格图片上叠加一层独立模糊，或未声明源区域却声称实时模糊。

## 验收
在滚动/弹窗/全屏查看时无隐私内容残留、没有黑闪；Android 官方减少动画或高成本场景下可关闭；选中状态仍以图标和文本区分。当前 FoldFrame Beta 因上游 2.0-alpha04 使用 Kotlin 2.4.x 且 AGP 9.1 以上依赖，实际集成 Kotlin 2.1 兼容的 Haze 1.6.10：
- Gradle：`dev.chrisbanes.haze:haze:1.6.10` + `haze-materials:1.6.10`。
- Native API：`Modifier.hazeSource(state)` 标记底图，`Modifier.hazeEffect(state=state,style=HazeMaterials.thin())` 添加底部模糊。
- Haze 2 `hazeBlur / HazeInput` 是单独的未来迁移接口，二者不可混淆。
验证仍为 candidate，不冒充已真机验证。