# FMV-STUDY-DECK-360-001 · Lexi 360° 双向甩卡学习栈

状态：**documented**（FMV main）· 独立 Android View 实现位于 Lexi 开发分支，尚未经用户真机验证。

**参考**：用户 2026-11-15 上传的 5.82 秒录屏：前卡任意角度移动、后卡提前抬升、飞出后自然回弹。借鉴 FMV-CARD-SWAP-001 和 Wenku8 的 FMV-WK8-COVER-005/006；索引方向规则为本项目原创新增，不宣称 Wenku8 本身具有这套复习逻辑。

## Motion DNA

1. **360° Direct Manipulation**：任意角度跟手。dx/dy 驱动卡片平移，有限旋转及轻微缩放。
2. **主轴决定索引**：当 abs(dx) >= abs(dy)，右滑下一张、左滑上一张；否则上滑下一张、下滑上一张。对角线水平优先。**实际飞离路径始终沿松手前的二维向量**，而非强行归一到四条轴。
3. **双阈值**：distance > 92dp；或 distance > 24dp 且 velocity > 850dp/s。轻点只切换释义，未越阈值弹回。
4. **真实边界**：索引限定 0 至 size-1。第一页向左/下、最后一页向右/上，采用指数橡胶阻力后原位回弹，不允许无限回绕、虚假复制卡片或删除数据。
5. **背卡提前晋升**：拖动期间下层卡随 progress 从 scale .94、y=26dp、alpha .70 向最终槽位上升。离场与晋升时间重叠；可展示四层以上的错位纸边，真实词卡只绑定当前词与相邻词。
6. **沿释放向量飞出**：前卡飞行超出视窗边界，带少量 wobble，alpha 在后段衰减；背卡使用不越界的单调缓出曲线连续滑升。
7. **中断与重定向**：拖动中变方向时背卡重定向，放手后结算唯一索引。取消或未越阈值不得修改学习进度。
8. **卡面点击**：同一 TextView 轻触切换遮蔽／中文释义，有淡出换字淡入过程。滑动事件不能误判为点击。
9. **Reduced Motion / 无障碍**：关闭动画时仍可使用按钮上一张／下一张，词义仍可见；不以动画作为唯一状态反馈。

## Native Implementation

- Android View: apps/lexi/app/src/main/java/com/c666249/lexi/ReviewDeckView.java
- Pure direction and bounds: apps/lexi/app/src/main/java/com/c666249/lexi/DeckPhysics.java
- Java regression: apps/lexi/tests/DeckPhysicsTest.java

## Validation

- 8 个下一张方向和 8 个上一张方向；
- 首卡、末卡、单卡与空卡组不越界；
- 低速短拖回弹、长拖翻页、高速轻甩翻页；
- 快速拖动时背卡随主轴切换，保存复习位置；
- 真机动画性能、帧率和触觉仍需用户设备确认。

补充 FMV-CARD-SWAP-001 而不覆盖其自动轮换用途。不得整份复制第三方 GPL 代码或打包 Wenku8 素材。

完整原生实现：
- https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/ReviewDeckView.java
- https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/app/src/main/java/com/c666249/lexi/DeckPhysics.java
- https://github.com/C666249/personal-app-stack/blob/feature/lexi-cet6/apps/lexi/tests/DeckPhysicsTest.java

## v1.3 补充：流水式滑入连续性

旧实现的问题是离场结束时重新 render 整个卡堆，后卡虽然已经升起，却被瞬间销毁，下一张突然跳到前卡位。修正时应保留该后卡对象，动画化其 FrameLayout margin、translation、scale 和 rotation，按当前位移、倾角和缩放保持同一 View，沿单调缓出曲线持续上移并扶正，不允许越界弹回或二次反向；新背卡仅在旧后卡晋升后于后层补入。整段过程不改变纸张背景或字色，不用额外色彩闪烁模拟弹性。中途切换 Tab 要取消在途 Animator。用户反馈的“卡一下”通常是布局重建造成的，不能简单拉长 fade 修补。新增类型不替代原 FMV-CARD-SWAP-001。

## v1.4.1 修订：流水滑升，不是弹簧回弹

用户明确要求：甩走前卡后，后卡要像水面连续流动那样**从原来叠放位置滑升、渐渐扶正并填到前卡位**，不是弹上来。旧版的 spring/jelly overshoot、正反周期摆动、越过终点再倒退均不符合。此阶段采用 560ms 左右的单调缓出 PathInterpolator，从当前 presentation pose 开始的 margins、translationY、scale、rotation 同时平滑过渡终点，rotation 逐渐归零；补入的新背卡也采用同向无回摆滑入。**卡片甩出的惯性与首末边界阻尼是另一阶段，可以保留；不要把边界回弹误用于下一张卡上升。** 内容节点身份必须连续，纸张颜色不在动画中变化。减少动态效果时直接落位。


## v1.5 修订 · 顺时针扇形层叠 + 前后非对称翻页

**真实截图反馈**：原堆栈只有下一张纸的一小段下沿可见，纸张正正叠齐。目标是最上层笔直、下面至少三层可见，绕各自中心顺时针逐层偏转，像手里的一叠卡。

1. **可见层数**：正面卡 rotation=0；第一层真实相邻词卡约 +3.4°，其余无文字的纸层约 +5.45°、+8.1°、+10.75°、+13.4°，由内向外顺时针扇开。纸色/描边全程不变，利用偏角、平移和缩放显露边缘。装饰纸页不代表更多真实词条，索引严格绑定数据。
2. **向前（右/上）**：当前顶卡沿放手二维向量甩出，真实下一张从已有变换状态滑升，旋转角度单调收敛到0°，缩放单调收敛到1，不允许超过终点弹回。前卡始终保留同一 View 实例。
3. **向后（左/下）**：不能沿正向动画反向甩走当前顶卡。当前顶卡滑动下沉并旋转约+3.4°成为后层，同时上一张从背后连续升到最前并扶正。两卡复用原先存在的实例，旧当前卡成为新前卡的真实后层。
4. **背景扇层**：前后切换时均有轻微连续旋转和错层流动，结束回到标准扇形。禁止闪色、突然替换正面对象或弹簧式反向回摆。
5. **轻微触觉**：每次成功翻页仅触发一次系统 CLOCK_TICK 触觉反馈，尊重设备设置；拖动中、边界失败均不触发。不额外申请振动权限。
6. **效率**：同时只让两张真实内容卡参与完整排版，其他后层用轻量无文字纸片 View；小屏幕上保持外扇不被裁切、不遮挡底部导航。

此版仍只标记 Android 源码与自动构建验证，Honor/MagicOS 真实动画帧率和触觉强度需要真机确认。
