# FMV-SPATIAL-PAGE-001 · 纸页翻转与浮动封面（3D Page / Cover）
参考：https://github.com/skydoves/compose-animations；需遵循单个源码文件原始许可。FoldFrame 使用**自写 Compose 动效**，没有重新打包该示例集。

## Motion DNA
- 对象：实体封面、书页、照片；翻页前后照片 ID 与当前页身份必须保留。
- 手势：横向滑动，指尖先改变页的角度和离轴透视；结束时按速度/位移决定落到前/后页。
- 动画：`rotationY`、`cameraDistance`、`TransformOrigin`，相邻页必须在合理空间中连续移动；不允许瞬间切图再播放假的翻页。
- 高光：轻微阴影在中点加深，平面归零恢复；方向反转从当前角度续接。
- 减少动态效果：取消透视旋转，用短时间横向移动/透明度取代，保留当前页指示和翻页动作。
- 声画隔离：纯 UI，不要求照片音频上传或请求外部服务。

## 接入/验收
参考 `androidx.compose.animation.core.animateFloatAsState` 和 `spring`；原型可通过 HorizontalPager + 3D graphicsLayer 实现，但这**不等于完整物理卷页模拟**。实现完整翻页必须另行实现进度驱动的双页翻折及纹理裁剪。FoldFrame v0.1 首版是透视页切换，等级 candidate。