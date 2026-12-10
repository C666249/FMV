# FMV-ORBIT-MOTION-001 · 空间轨道运动引擎
来源：Nexa Agent 2026-12-10 多轮交互实验室 V4，用户选定三轴进动、三点环行、五点环行；拒绝的混沌三体、平面八字、星形换位、四面体不进入本组件默认轨迹库。三轴进动是参数化设计，不是引力模拟。

## Motion DNA
- precession：三条正交圆轨道，每轮局部转三圈，整体绕 Y 轴一圈并做 ±0.42rad 摆动，9.6s 闭合周期，初始相位差 120°。
- circle3：等边三角形三顶点，同圆周 120° 相位差，2.4s 周期。
- circle5：正五边形五顶点，同圆周 72° 相位差，3s 周期。
- 相位连续；切换状态从当前呈现值收束，0–.68 平滑聚拢，.48–1 笔画箭头。固定容器、无闪烁、无过冲。纯几何与材质、宿主状态分离。
- 几何参数：mode/yaw/pitch/depth/radius/point/trailLength（相位比例）/trailSamples/trailOpacity/direction。时间由宿主维护，speed 独立。输出 24×24 逻辑坐标、稳定点 ID、深度排序、拖尾采样和箭头揭示量。

## 直接复用
源码 `packages/core/orbit-motion.js`（UMD/CommonJS，浏览器全局 FMVOrbit），`packages/web/orbit-motion.js`（Canvas 适配）。引入两者后调用 FMVOrbit.frame(phase, morph, options)，绘图前按实际尺寸缩放至 24×24，FMVOrbitCanvas.paint(ctx, geometry, style)。不创建按钮、不请求网络、不伪造业务状态。演示：[V1 固定实验室](../../../../docs/orbit-motion/v1/index.html)，含完整离线源码。材质参数 dotColor（单色或数组）、dotStyle（solid/star）、trailColor、trailStyle（line/starlight/none）、trailWidth、arrowColor、contrastColor。黑点白星光拖尾可用细暗衬边确保浅底可见。

## 迁移复用
1. Agent 思考 / 检索：未知总量，只显示 Loading、耗时或真实状态；停止、完成、失败由业务提供。Nexa 悬浮回底部仅用户手动离开最新位置才显示；不可复用于全局固定浮窗。
2. 下载 / 安装：宿主传入实际已完成字节/总字节百分比；独立进度条，轨道只表达活跃；未知总量用不定进度，不按时间伪造百分比。
3. 页面加载 / 卡片骨架：可放大缩小、去外壳、换主题/材质；隐藏/离屏/销毁停止帧循环，Reduced Motion 使用静止几何，完成图标可按场景换勾或直接收纳。原生移植用相同数学、Canvas/CustomPainter 或 Android Canvas；未真机验收。
4. 进度与轨道必须独立；切换模式、材质时保持相位或显式重新启动，不重置宿主业务。不要用亮白大光晕覆盖文字。

## 证据
纯数学闭环、数量、等间距、形态收束和参数测试；Web 实验室源码可运行，浏览器视觉/原生设备性能尚未验收。Nexa 最终确认 preset（Stable 117）：precession，雾蓝 #587B9D / 灰紫 #796B9A / 青绿 #527F77，继承点色的短淡拖尾，箭头 #47596C。几何参数 trailLength=.018、trailSamples=11、trailOpacity=.25；渲染参数 trailColor='inherit'、trailStyle='line'、trailWidth=.40。此前黑点、白星光拖尾仅保留为可选材质实验，不是 Nexa 当前默认。三个运动模型与材质继续独立，可按场景选择。
