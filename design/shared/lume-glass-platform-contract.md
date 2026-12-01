# 三端接入契约 · FMV-MATERIAL-LUME-GLASS-001

统一 JSON preset（29 字段）与 geometry（局部坐标、尺寸、圆角、平滑度、融合）。不要把网页 CSS 毛玻璃当作原生版本。

| 端 | 可共享的路径 | 原生路线 | 当前级别 |
|---|---|---|---|
| 浏览器 | V1 WebGL2 ES300 GLSL + MIT 几何函数 | GPU canvas + 显式背景纹理 | 未 GPU 实测 |
| Android/iOS | 将 V1 目录作为本地网页资源加载进 WebView/WKWebView（应用内背景） | Android AGSL/ES、Backdrop Compose；iOS Metal | 接入规范，未真机验证 |
| PC Windows/macOS | WebView2/WKWebView 或浏览器壳加载 V1 | Windows WGC+D3D11 原版 AGPL / 独立实现；macOS Metal | 接入规范，未原生验证 |

Android: 用 WebViewAssetLoader 将静态资源映射到 https://appassets.androidplatform.net/（不要开启通用 file URL 访问），JavaScript 仅对自有页面开启；硬件加速，传入应用内纹理，WebView pause/resume/destroy 与 Activity 生命周期匹配。原生 View 不能从 WebView 自动捕获；Compose 使用 Backdrop 时先锁版本并建立实际底图 layer，验证 API 与许可。不要改已有 App 签名或业务。

Windows: WebView2 SetVirtualHostNameToFolderMapping，将 V1 目录映射到应用内可信 origin，Navigate 到 index.html；不使用远程脚本、不开放无关 host object。若要折射真实桌面，遵循 Lume 原版 WGC per-HWND lease、D3D11 scene texture、shader uniforms 和系统要求，须另外验证窗口自捕获排除、DPI、多显示器、遮挡、捕获失败回退及许可证。不复制 AGPL 到闭源项目。

iOS: WKWebView loadFileURL(_:allowingReadAccessTo:) 仅允许本地组件资源；WebGL2 兼容性需真机。原生 Metal 端要使用明确的 offscreen backdrop，不可读取其他 App。macOS 同理，系统屏幕采集需用户授权。

后续原生移植必须提供独立源码、build/run 指令、测试报告及视觉基准，再升级各平台状态。此文件不是编译完成的 native adapter。
