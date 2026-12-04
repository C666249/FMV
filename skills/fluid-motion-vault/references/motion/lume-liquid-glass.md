# FMV-MATERIAL-LUME-GLASS-001 · Lume 液态玻璃 / Material DNA

触发词：Lume 玻璃、Lume Desktop、液态玻璃、Liquid Glass、真实折射、透明玻璃、玻璃材质、色散、菲涅尔。
状态：documented（上游已静态核对；Web 独立移植实验版尚未 GPU 验收；Android/iOS/Windows/macOS 原生适配尚未完成）。不声称跨端像素一致。

## 固定来源与许可
- Lume 原版固定 commit 243917a0777ad82d3143ac3e0564cb18d6f923de：[材质引擎](https://github.com/HloongDev/Lumedesktop/tree/243917a0777ad82d3143ac3e0564cb18d6f923de/native-rebuild/platform/windows/material)，AGPL-3.0。原版 DLL/源码直接复用须满足其许可，不能混入闭源 App 冒称 MIT。
- Lume NOTICE 引用 Studio 4bc702044bb2718d61b8992b697a5cd051b58980；本 Web 组件选择较新的已固定 MIT 上游 36e8ef2e512886605c488ad760f1899b909b64ee，保留完整许可。二者不是同一提交；Lume 自有 HLSL、环形和阴影修改未复制。
- Android：[Backdrop / Kyant0](https://github.com/Kyant0/AndroidLiquidGlass)，Apache-2.0；Lume NOTICE 固定 65ab177e90e5c1d8c62e70cf7755841982da65f6。采用独立平台适配而非声称同一 shader。
- Web 原始 GLSL 及几何函数已收录到 docs/materials/lume-glass/v1/，可直接检查；WebGPU 对照源在上游 src/shaders-wgsl，尚未实现本地 WebGPU host。

## 完整收录范围
单独管理 material / geometry / backdrop / motion。光学：SDF 法线、Snell 折射、RGB 色散、LCH 高光与 Fresnel、暗边的弧长连续性、双向光照、Gaussian 双 pass、清晰边缘、染色、投影。轮廓：圆、胶囊、圆角矩形、连续曲率、圆形+矩形 smooth union、岛形、环形（后两项原版 Windows 参考，未移植）。Lume 旧版 classic liquid、frosted profiles 是独立材质分支，不能混用冒充当前 Studio liquid。原版 Studio shader 不实现旧版按压形变与阅读遮罩；结合 FMV 胶囊、拖拽、共享元素时保持独立 motion。纹理来源必须真实，不能用白色背景+blur 冒充折射。

## 固定默认值
完整 29 个光学字段见 [preset.json](../../../../docs/materials/lume-glass/v1/preset.json)。另有原版磨砂 frostTint=70、frostBlur=60、frostBrightness=50（本 Web adapter 不实现）。边缘暗度 30，而 Studio 当前默认 60。默认无染色，blur 1。保持设备像素与 CSS px 转换；Windows 原版使用参考高度1080和 mip Gaussian 近似，Web 使用上游画布坐标与双 pass，因此不保证相同像素。

## 三端调用
- Web：import {LiquidGlass,LUME_DEFAULTS} from './liquid-glass.mjs'；new LiquidGlass(canvas) → resize(cssWidth,cssHeight,dpr) → setBackdrop(Canvas/Image/Video) → setShape({x,y,width,height,radius,smoothing,merge,mergeRate}) → setSettings(preset) → draw()；dispose() 释放资源。Canvas 背景是调用方明确提供的纹理，不能任意读取 DOM 或其他应用画面。
- Android View / Compose、iOS：优先独立 GPU adapter；Android Compose 参考 Backdrop，View 可 ComposeView 嵌入；用同一个 WebGL2 内核在 WebView/WKWebView 中作为应用内画布时可共享源文件，但必须在目标设备检查 WebGL2 和纹理输入，不能自动折射原生 View。Android 原生使用离屏 layer 与 AGSL/OpenGL ES（AGSL API 33+），iOS 原生需 Metal；当前无已验收 native binary。
- Windows PC：原版 WGC + D3D11 依据固定版本 material_api.h、LumeGlass.dll 及 NOTICE；遵守 AGPL、系统捕获能力和授权，不绕过捕获提示。闭源 PC 优先 WebView2 承载共享 MIT WebGL2 组件或独立 D3D11/GLSL 转译，后者尚未完成。macOS WKWebView/Metal 同理。系统桌面采样与应用内部背景是两种不同能力。

## 质量关卡
视觉：原版与目标同背景、同尺寸、DPI、预设、位置的并排截图，检查边缘 RGB、中心透明、细线扭曲、亮暗反射、曲率、环形和多形状；像素差/色差仅在对齐条件下有意义。透明降级必须标明，不可伪称原版。
性能：静态页面按需渲染，视频输入主动逐帧更新，后台暂停；限制 DPR 和捕获面积，设备丢失时释放/重建；键盘/触摸反馈与原业务隔离。PC+360/390/430px、Android 真机、Windows WGC、iOS 真机分别验收。Web demo 只测试单个可拖动材质及可选融合形状，不宣称任意 DOM 多组件合成、系统桌面或原生 API 已完成。
预览：[V1 固定快照](https://c666249.github.io/FMV/materials/lume-glass/v1/)（取决于 Pages 配置和发布）。


## 原生 Android 分支（Lunaxy V140 Lab 4）
[FMV-MATERIAL-ANDROID-GLASS-001](android-liquid-glass.md) 已沉淀用户认可的实际 Android AGSL/RenderNode 源码、完整调控室和独立背景雾化。原生 Android 13+ 项目应优先该适配，不需要再从 PC WebGL/HLSL 重写。通用扩展版仍为 extracted-beta，不代表 iOS/Windows 或跨端像素等同。
