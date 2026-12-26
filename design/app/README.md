# App Design Track · 原生应用入口（非迁移工程）

本目录仅新增路由说明，**保留原始 Android/App 规范和已验证 Stable 代码**，没有复制/重写/修改任何现有生产组件。

- 原有整体入口：`AGENTS.md` 与 `skills/app-forge/SKILL.md`
- 原生参考：`packages/android/` 与 `design/android-porting.md`
- 视觉与布局基线：`baselines/apple-fluid-app-design-4.0.3.skill`
- 跨端动效母库：`skills/fluid-motion-vault/SKILL.md`
- 跨端点击反馈新规范：`design/shared/interaction-feedback.md`
- 新增网页设计路由：`design/web/README.md`

## P0 原生与桌面控件默认
遵循 [FMV-DEFAULT-UI-001](../shared/default-ui-contract.md)。使用各端真实路径绘制、主题渐变软阴影、自定义弹层；强制权限、安装与 UAC 等安全确认保留。

## 与 Web 双向调用

- Web 中成熟的胶囊、水波、抽屉、网格浮起交互，可作为 Native **行为参考**；先匹配 Motion DNA，再使用 Compose / Canvas / View 实现。
- Native 中成熟的 Nexa 级联抽屉、FlowLedger 弹性胶囊、Lunaxy FLIP，可作为 Web **行为参考**；勿整份复制业务类、密钥和签名材料。
- 跨端共享：`Object Identity`、`State Transition`、触发方式、减弱动画行为、布局避让、颜色角色、反馈时长。
- 平台独有：Android Haptic/权限/通知/无障碍、Web PointerEvent/CSS/浏览器焦点与地图底图能力。

## 固定安全边界

- [App 发布与设计协作契约](release-and-preview-contract.md)适用于所有新建和升级的 App，覆盖 Stable、Lab 及其他发布渠道。
- 所有 App 默认开启启动自动检查更新、四线程下载。验收要求见 [FMV-APP-UPDATE-001](release-and-preview-contract.md)。
- [FMV-APP-NOTIFY-001 · 互动消息、横幅与系统通知](release-and-preview-contract.md#fmv-app-notify-001) 适用于有事件提醒的应用。

Stable/Beta/Cloud 固定 package/applicationId、签名连续性、递增 versionCode、默认保护数据库与升级兼容；纯 UI 设计升级不得顺手改动这些。原 Apple Fluid 基线与旧 FMV 模式 ID 不改动。


## 原生材质优先路由
Android 13+ 真实液态玻璃、光学折射、磨砂亚克力优先 [FMV-MATERIAL-ANDROID-GLASS-001](../../skills/fluid-motion-vault/references/motion/android-liquid-glass.md)。保留实际背景采样、AGSL 折射和独立雾化；提供调控室、七预设与宽范围，原 App 默认不被覆盖。
