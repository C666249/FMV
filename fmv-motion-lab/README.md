# FMV Motion Lab v1.2 — Native Android Motion Catalog

白色极简 Android 动效实验室，包名 `dev.lunaxy.fmvmotionlab`。Android 8.0+；完全离线，独立安装。

## 收录范围与来源

**34 个可操作目录项**，包含 4 个 v1 原生核心示例及从 FMV Fluid Lab v2.0.0（16 个场景组，约 28 种交互机制）迁移整理的 30 个可操作实验项。不要将数字等同为“34 份独立已审计原始 Kotlin 文件”；它们来自不同资源：

- **FlowLedger 2.1.14** 原生 Android: `ElasticSegmentBar.kt`，橡胶阻力与斜飞删除参考实现，420ms 弹性移动与形变机制。
- **FMV / Fluid Lab**: Selection/Chips、菜单/日期/Toggle、Snap Slider、进度/Step Push、Accordion、Tree、Swipe/Context/Reorder、Skeleton、Numeric、Burst/Draw、3D Flip、Sheet/Drawer/Split、Staggered Checks、文本展开、加载更多、Sticky Stack。
- **本版新增 Hourglass Liquid Tabs**: 五个轻连接胶囊，源胶囊排空 → 细颈流动 → 目标充盈，包含连续点按时重新定向。

按分类浏览：全部、手势、转场、组件、反馈。目录、预览、实时参数与收藏均在本机运行。已经在真实 Kotlin Compose 中实现交互（部分为源自 HTML 示例的 Compose 移植，不应误认作一模一样的原生源码）。

## Kotlin 导出

4 个核心效果导出参数化 Kotlin 示例。扩展动效通过 assets 导出原生 `ExtendedDemos.kt` 参考实现，其中包含全部扩展效果的实现入口；移植到其他工程时需携带 `MotionSettings` 以及公共主题/依赖，并按索引提取具体分支。这里**不是**对全部效果声称一键独立编译的组件包。

## 构建

GitHub Actions：`.github/workflows/fmv-motion-lab-build.yml`。
需要 JDK17、Android SDK35、Gradle8.9。构建命令：

```bash
gradle -p fmv-motion-lab :app:assembleDebug
```

安装包是 Android Debug 签名，正式发布应使用独立私钥签名。部署分离：私有源码分支 `fmv-motion-lab-v1.2`；公开 Nexa 独立分支仅保留编译二进制文件，不公开源码。
