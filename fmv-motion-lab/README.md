# FMV Motion Lab · Android v1.0

独立安装的原生 Kotlin + Jetpack Compose 动效实验室，包名 `dev.lunaxy.fmvmotionlab`。不覆盖任何现有 App。

## 原生示例
1. **橡胶阻力**：按 FMV 3.1 / FlowLedger 参数实现两段滑动阻尼，阈值反馈，松手弹簧回位。
2. **斜飞删除**：拖动超过阈值后沿斜上方向飞出，旋转/缩小/淡出；列表收缩补位，支持重置。
3. **果冻 Tab**：单一选中胶囊，弹簧跟随，基于运动进度拉伸，快速点击可重定向。
4. **水波转场**：点击预览任意位置，以触点为圆心向四角扩散揭示新页面，可配置时长。

## 参数与导出
- 滑块实时调节弹簧刚度、阻尼、滑动阻力、飞出时长与角度、Tab 拉伸量、水波时长。
- 参数保存在 Android SharedPreferences。
- 「导出 Kotlin」使用系统文件选择器将当前模式的 Kotlin 参考代码保存为 `.kt` 文件；可通过分享菜单复制/发送。
- 支持触觉反馈开关；尊重 Android 系统禁用动画的设置（预览降级）。
- 无需网络、账户、服务器或额外权限。

## 构建
需要 JDK17、Android SDK 35 和 Gradle 8.9：

```shell
cd fmv-motion-lab
gradle :app:assembleDebug
```

输出：`app/build/outputs/apk/debug/app-debug.apk`。仓库 `fmv-motion-lab-v1` 分支的 GitHub Actions 工作流也可构建并上传同一 APK。

## 技术说明
参考 FMV Skill 的 Motion Semantics、FlowLedger Motion Lab FMV3.1 的几何参数（tabMs=420、swipeKnee=.17、cap=.34、flightMs=640、turn=-12°），但没有将 HTML/CSS/DOM 直接嵌入安卓。导出的 Kotlin 是可移植的参考组件；界面和业务层需按具体工程适配。

本项目当前为个人实验原型。发布版 APK 若未经用户自己的发布签名，将使用 Android 默认 Debug 签名；不要将 Debug APK 当成生产发布签名包。
