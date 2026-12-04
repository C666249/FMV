# Lunaxy V140 Lab 4 · Android 原生液态玻璃真实源码档案

FMV ID: FMV-MATERIAL-ANDROID-GLASS-001，父材质 FMV-MATERIAL-LUME-GLASS-001。固定来源 [LunaxyMusic@0ff54216651d2a349e3cfdd22eaf7421f04b3848](https://github.com/C666249/LunaxyMusic/tree/0ff54216651d2a349e3cfdd22eaf7421f04b3848)，140-lab.4。用户认可该液态玻璃方向；Lab2 截图显示明显折射；Lab4 预览版获用户认可的收录请求。原版截图/设备与全部参数组合的独立回归没有在 FMV 重跑，状态 **extracted-beta**。

- [upstream](upstream/)：完整原始 renderer（AGSL + RenderNode + GPU blur）、页面捕获、星空捕获、FluidToolDock、Ui/Appearance/SpringMotion、AudioLevelProvider/IconView 相关源码，逐字保留；[原 Activity 接入与调控室完整方法摘录](upstream/MainActivity-glass-excerpts.java.txt) 不复制巨大业务 Activity。原始文件 Git blob SHA 及摘录行号在 [source-manifest.json](source-manifest.json)。
- [parameters.json](parameters.json)：16 项原版/拓宽范围、原始默认值和七种完整预设。
- [通用原生实现](../../src/main/java/dev/personalapp/forge/glass/)：NativeLiquidGlassDrawable、NativeBackdropFrame、NativeGlassStudio、NativeGlassDemoActivity。由原代码抽离宿主接口、扩大参数范围、增加采样预算；与原版分开，未改变 Lunaxy。
- [Material DNA 与移植说明](../../../../skills/fluid-motion-vault/references/motion/android-liquid-glass.md)。

注意：upstream 是原项目对照，不是可单独编译的完整 App。真实光学算法保留，原 7 种预设不改变；扩大范围不是把已认可的默认材质变浓。独立组件只采样当前 app 同窗由宿主显式提供的背景；不截取其他应用或系统桌面，不采样镜片自己；前景图标文字在镜片之后独立绘制。普通磨砂/透明渐变不能冒充此组件。Lume 上游许可和来源见父材质规范；这里保存用户自己项目中的 Android 适配，不复制 Lume 的 AGPL 原生桌面库。
