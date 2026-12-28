# FMV-REMOVE-WIND-001 · 照片颗粒风散（Sampled-Color Photo Particle Wind）

**分类：UI Motion / 局部转场 / 图像对象移除。**  
触发词：朝夕日记照片删除、被风吹散、图片色块碎片、sampled-color shards、photo dissolve、wind field。不是持续性粒子背景，也不是普通分割 bitmap texture 或全屏吸入粒子。

## A · 固定原版与直接复用

已对朝夕日记私人 Android 0.13.11+39 固定源码 e3c79721925df430a9ff5a59d04c00457841b51a 只读审计：`PhotoParticleWind.java`（play/onDraw/finish）、`PhotoHero.java`（capture/screenBounds）、`PhotoViewer.java`（删除触发和切换）、`MemoryUi.java`（确认、本地写入与同步）。该私人应用不公开源码、照片、配置、账号、用户数据。本条是用户授权沉淀的**数学机制及独立通用实现**；不复制原类，不链接私有仓库访问材料。原版仍使用 Java Android View / Canvas / Bitmap / ValueAnimator / FrameLayout；不能把下面 Web 适配冒充原生已验证库。

原对象是照片详情 ImageView 中已可见的 BitmapDrawable；`capture` 借用 bitmap，通过 imageMatrix 与 padding 将 drawable 边界映射到可见 View，再裁与自身相交区域，用 screen bounds 减 stage 原点统一局部坐标。原方法非全屏截图，也没有逐帧采样或网络传输。Android 保留 Bitmap 原引用、一次采样降至 32×rows，临时采样 Bitmap 用后 recycle（与原始共享 bitmap 相同时不能释放；不得回收业务所有者的原图）。原始代码用 `drawBitmap(bitmap,null,photo,…)`，复杂 zoom/crop 需校正成真实可见 crop 再画，不能宣称所有布局都精确像素对应。

从 `MemoryUi.deletePhotos` 的真实确认开始，只对允许删除的照片持久化 `deleted=true` 墓碑；成功回调才启动视觉，阻止连点，随后隐藏原 ImageView；动画结束从 viewer 的数据集移除、刷新，余图存在则按合法索引显示下一张，否则关闭。云同步后续错误仍由业务报告；动画绝不等于对方设备已同步或系统原相册已删除。原版 ValueAnimator 取消/结束/脱离 View 和 1000ms 兜底均汇聚幂等 finish。

独立实现：[粒子几何核心](../../../../docs/transitions/particle-removal/v1.0/particle-core.mjs)（`windGrid/createWind/windFrame`）及 [Web Canvas 适配](../../../../docs/transitions/particle-removal/v1.0/particle-web.mjs)（`playCommittedRemoval`），[V1.0 实验室](../../../../docs/transitions/particle-removal/v1.0/index.html) 用本地 Canvas 合成风景，零用户照片、零 DOM 截图依赖、零上传。只接受业务已持有并显示的本机/同源 CanvasImageSource；Canvas taint 或采样失败直接降级，不尝试绕跨域或读受保护内容。

## Motion DNA · 原版公式与连续性约束

- **有序剥离代替整体淡出**：720ms 线性归一 `t∈[0,1]`；`sweep=min(1,t/.72)`，原图未扫部分以 clipRect 保留 `[left+w*sweep,right]` 精确画面。前 518.4ms 逐步从左往右清除原图，后约201.6ms 让剩余粒子散开。原始 surface 在 Overlay 起始覆盖后隐藏，确保只有一套原图像素。
- **网格采样而非贴图网格**：列=32，行=`clamp(round(32*h/w),10,48)`；总320…1536；在小 bitmap 一次 `getPixels`，每格仅保存局部 ARGB 平均近似颜色，非完整子纹理。粒子中心 `(left+(x+.5)*cellW, top+(y+.5)*cellH)`。每格 3 个 [0,1) 确定性随机量 `j0,j1,j2`（原 Android Random，以照片 ID hash 为 seed），动画每帧不重新抽样。
- **释放相位**：原 `delay=.68*(x+.35*j0)/columns`，`age=(t-delay)/(.32+.15*j1)`；仅 0<age<1。渐进释放，自然局部生命周期、左右时序不是随机爆炸。
- **风场**：`travel=age²` 加速；`x'=startX+w*(.12+.61*j1)*travel`，`y'=startY−h*(.07+.22*j2)*travel+sin(8*age+.34*y)*cellH*2*age`。整体向右上，行相关正弦扰动产生卷风，不假装是流体求解器。旋转 `(j0−.5)*150°*age`；宽高=`max(1, cellDimension*(1−.87*age))`；alpha=`1−age²`，末尾消失自然。
- **独立通用版的必要差异**：采用无依赖 32-bit 确定性 RNG，不声称与 Java Random 位序一致。保留原默认 720ms/32×10–48/尺度公式，释放延迟用 `max(原delay, .72*(x+.5)/columns)`，保证格心先被扫过，不在仍完整的区域叠一份同色碎屑；末 12% 全局淡去包络补齐晚释放碎屑，t=1 无 shard。支持透明采样颜色、画布局部像素预算、不读真实数据；此为 FMV 连续性交互迁移而非原 App 逐帧复刻。
 
## B · 多场景迁移与技术栈

- 删除相册图片或媒体封面：用已显示的正确裁切/方向 bitmap 作为唯一原图，粒子色必须来自局部像素，未扫描部分保持锐利，删除弹窗/工具栏不跟着风散；业务状态提交后再动画。
- 画板清除图层或图片编辑器确认移除某张合成贴纸：只有目标图层区域进入风场，底图继续显示；透明像素比重控制 alpha。保留设计师的光照/色彩，不能用整窗口截图造成私人信息进入临时缓存。
- 卡片/GPU 复杂贴图：只有已能合法访问的像素可采样；纹理过大先低分辨率合成一次，同步 GPU→CPU readback 需要预算。长列表批量删除用整体布局补位，不逐图放1536粒子。不是“删一张图＝物理销毁云数据”。
- **Web**：CanvasImageSource + sampler Canvas 2D `getImageData` 一次，overlay 由宿主 stage 管理；`playCommittedRemoval({stage,source,mode:'wind',bitmap,seed,onVisualEnd})`；原 source 不动不截图。**Android View**：Bitmap.createScaledBitmap/Canvas.clipRect + Paint + Canvas.rotate/drawRect，在主线程 ValueAnimator 单一 clock；截取实际可见区域，不能粗暴 capture 全 Activity。**Compose**：remember 局部采样数组 + Canvas/drawWithCache，FrameNanos / Animatable 共享时钟；Flutter CustomPainter/AnimationController；iOS Canvas/Metal 批绘。移植需单独验证 geometry、DPR、触摸屏、安全权限与生命周期。Web 不需要 WebGL、GPU compute 或第三方动画库；原版也不是 shader。
- **预算**：默认32列×最多48行（1536粒子）。可调网格1…48列、行1…48（最大2304），实际移动端建议低端16～24列；Canvas DPR≤2 且像素≤4MP；单帧无 IO、无 layout readback、无 per-frame 颜色分配；Canvas save/restore 对象成本高时换批次/实例化。用 frame time、heap 与 overlay 清理验收；暂停后台、窗口几何变化、取消、超时、reduced motion 时 finish exactly once。适配器不保留 bitmap 或 sampler canvas，外层业务自己管理原图引用。
- **状态**：确认取消或持久化失败不得播放；动画视觉取消并不撤销已经提交的墓碑。若业务后续同步失败，展示待同步/重试，不假造删除完成。独立业务 undo 才能插回真实项目。不允许 Host 重绘后旧遮罩覆盖新图，回调先隐藏旧 source 再撤掉 overlay 并替换最终视图。

验证入口：`node --test tests/particle-removal.test.mjs`，校验采样网格限额、种子稳定、格心释放次序、颜色/alpha、加速与寿命、末帧归零、finish 只一次。此模式仅 source-reviewed / 可执行 Web 参考；未重新测试朝夕日记真机、设备帧率、私人同步或真实照片删除。
