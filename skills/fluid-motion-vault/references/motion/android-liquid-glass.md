# FMV-MATERIAL-ANDROID-GLASS-001 · Android 原生液态玻璃 / Native Liquid Glass Studio

父材质：`FMV-MATERIAL-LUME-GLASS-001`。同一光学材质族的 Android View 适配，不是新的物理材质分类。触发词：Lunaxy 液态玻璃、Android 液态玻璃、手机液态玻璃调控室、真实折射、厚度、薄白边、亚克力、背景雾化、Native Liquid Glass、AGSL、Fresnel、frost radius、Lume Android。

## 来源与证据
原例：Lunaxy V140 Lab 4 固定提交 [0ff54216651d](https://github.com/C666249/LunaxyMusic/tree/0ff54216651d2a349e3cfdd22eaf7421f04b3848)。用户要求完整收录当前真实源码与调控室。保留 [原始源码快照与 SHA 记录](../../../../packages/android/reference/lunaxy-v140-lab4/README.md)，以及 [16 参数 + 7 预设数据](../../../../packages/android/reference/lunaxy-v140-lab4/parameters.json)。用户截图已确认 Lab2 的折射视觉，用户认可 Lab4 收录；通用抽离和扩展范围尚需独立真机回归，目录标 `extracted-beta`，不能声称所有机型或极端值已验证。

## Material DNA（不可替换为 blur）
1. Android 13+：原生 View / RenderNode 记录真实星空与页面层；在同窗口坐标按镜片 bounds 采样，排除玻璃自身和前景，避免递归；不使用 CPU 截图轮询。
2. GPU 采样先按雾化半径 Gaussian blur，再以 AGSL RuntimeShader 在圆角 SDF 上执行 Snell 边缘偏折，RGB 分通道偏移，方向性双侧高光、Fresnel 和暗边。使用 `RenderEffect.createChainEffect(optical,frost)`；0 雾化则仅折射。保留中心清晰与真实背景光路。
3. 折射厚度、高光宽度、反射强度、染色、雾化必须独立，不能降低厚度代替减白边，也不能降低透明度代替雾化。文字图标独立绘制，不跟随背景模糊。
4. 原始调控室：右上收纳工具 → 液态玻璃调控室，真实引擎预览、16 个滑杆、7 个可编辑预设、参数持久化。通用 Studio 不依赖播放器，宿主自行决定入口和显示位置。

## 原版与拓宽范围
原版默认与预设逐项保留；扩展值是探索范围，不是新的默认值。ratio 0–1 对应 0–100%。

| 参数 | Lab4 原范围 | FMV 扩展范围 | 默认 |
|---|---:|---:|---:|
| 玻璃厚度 (`thickness`) | 3–30 | 0–64 | 20 dp |
| 折射率 (`index`) | 1–2.2 | 1–3 | 1.4  |
| 折射距离 (`travel`) | 0–45 | 0–90 | 28 dp |
| RGB 色散 (`dispersion`) | 0–10 | 0–25 | 7  |
| 高光强度 (`highlight`) | 0–0.9 | 0–1 | 0.32  |
| 染色浓度 (`tint`) | 0–0.7 | 0–1 | 0.08  |
| 白边宽度 (`rimWidth`) | 0.3–12 | 0–24 | 2.4 dp |
| 菲涅尔反射 (`fresnel`) | 0–0.35 | 0–1 | 0.065  |
| 光照角度 (`angle`) | 0–360 | 0–360 | 237 degree |
| 对侧高光 (`opposite`) | 0–1 | 0–1 | 0.55  |
| 玻璃色相 (`hue`) | 0–360 | 0–360 | 225 degree |
| 染色饱和度 (`saturation`) | 0–1 | 0–1 | 0.24  |
| 微柔化 (`softness`) | 0–1 | 0–1 | 0.18  |
| 暗边强度 (`darkEdge`) | 0–0.85 | 0–1 | 0.3  |
| 细边反光 (`glint`) | 0–0.7 | 0–1 | 0.17  |
| 背景雾化 / 清晰度 (`frostRadius`) | 0–24 | 0–48 | 0 dp |

色相/光照角度原先已经覆盖完整 360°，比例参数已覆盖全域者不做无意义扩大。默认「清透液态」保留 20dp 厚度、1.40 折射率、28dp 距离、7 色散、2.4dp 薄边和 0dp 雾化；七个预设为清透液态、经典厚边、轻雾玻璃、磨砂晶体、雾面亚克力、烟晶玻璃、冰蓝晶体。预设数据与 Java 实现均可进一步调节。

## 通用 Android View 接入
源文件 [NativeLiquidGlassDrawable.java](../../../../packages/android/src/main/java/dev/personalapp/forge/glass/NativeLiquidGlassDrawable.java)、[NativeBackdropFrame.java](../../../../packages/android/src/main/java/dev/personalapp/forge/glass/NativeBackdropFrame.java)、[NativeGlassStudio.java](../../../../packages/android/src/main/java/dev/personalapp/forge/glass/NativeGlassStudio.java)、[NativeGlassDemoActivity.java](../../../../packages/android/src/main/java/dev/personalapp/forge/glass/NativeGlassDemoActivity.java)。compileSdk >=33，Java 17（AGSL text block），运行 API33+；低版本/减透明度/着色器故障用实色降级，清楚标示非折射。示例仅绘制本 app 的同窗场景；Compose 可承载 AndroidView 或另写原生 adapter，Web/PC 不直接复制 AGSL。

```java
// root 内先放 NativeBackdropFrame source（背景/内容），再放独立 lens（不能成为 source 的孩子）。
lens.setBackground(new NativeLiquidGlassDrawable(lens,36f,
    source::drawCapturedInWindow, host));
// host 提供 backgroundColor(), lightAppearance(), reduceTransparency(), reduceMotion()
// 多个背景源可以在 Backdrop callback 中按绘制顺序分别回放到窗口坐标。
// Studio 可嵌到自己的设置容器；preview 必须是独立、同窗口真实镜片。
NativeGlassStudio studio = new NativeGlassStudio(context, preview,
    () -> { lens.invalidate(); }, ink, muted, accent, surface);
```

## GPU 边界与验收
扩展范围采用 4MP/4096px 单轴 crop 上限，极端值按照可用 padding 同比例缩减 travel 与 frost；折射厚度及白边受 48% 镜片高度限制。不是无限制显存分配。0 厚度关闭偏折，0 白边关闭亮 rim；如需无光边同时把暗边调零。宿主可读 getEffectiveOption() 观察实际值。前景不变、模糊不越界、不读自身，屏外/失焦/后台不持续刷新；真机检查参数极值、页面滚动、浅色、Reduced Transparency、低端 GPU、内存和帧率。样例只用于原生 API 验收，不将静态图或 CSS blur 声称为真机同款。现有 App 的包名、签名、播放链和数据不修改。
