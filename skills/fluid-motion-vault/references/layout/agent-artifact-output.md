# FMV-AGENT-ARTIFACT-001 · Agent 本地文件生成

固定来源：[Nexa Stable 69](https://github.com/C666249/Nexa/tree/7b2dd55cd5c9cdf55c01d92b333933ecb40fe724) 的 AgentArtifactStore.kt 和 MainActivity.kt 的 createAgentFile / agentFileAction 桥。独立源码 `packages/android/agent/AgentArtifactStore.kt` 只修改了 package。Android SDK 26+，Kotlin/JVM 17，CommonMark 0.24.0 及 GFM 删除线扩展；不需要 Python、服务端或 Office 应用运行环境。生成器供宿主在后台工作线程调用。

## A 直接复用
`AgentArtifactStore(context).create(payload)` 接受 JSON 字符串 `{title,format,content}`，返回真实 `{ok,id,name,format,size}`；支持 DOCX、PDF、HTML、MD、JSON、TXT、CSV、PNG。DOCX 是实际 OOXML ZIP（基本标题、段落、粗体斜体、删除线、列表与代码），PDF 由 Android PdfDocument 与 StaticLayout 分页生成（基础排版），HTML 是经过 CommonMark 安全渲染的静态报告，禁止活动脚本及远程图片；MD/TXT 为 UTF-8，JSON 经解析，CSV 用 BOM，PNG 验证图像签名与尺寸。PNG 由已注册渲染器生成，不是模型绘画。私有 `agent_exports/UUID/filename`；文件名清洗、扩展名白名单、UUID/规范路径检查，200 份/100MB 容量门限，普通文本 24k 字符、CSV 200k、PNG 2.8M base64 字符。失败删除临时目录；不改业务数据。宿主将 `lookup(id)` 与 `mime(file)` 接入 FileProvider 专用路径；保存用 ACTION_CREATE_DOCUMENT，打开 ACTION_VIEW，分享 ACTION_SEND，用户主动点击后才执行。生成成功与保存成功须分开报告。不要把 model 给出的路径交给系统。

## B 原理迁移
模型提供内容和格式，宿主负责模板、分页、编码、文件格式、容量、安全以及回执。组件以真实文件 UUID 为身份，等待可复用呼吸球；真实完成后换成文件名/大小和操作，不展示伪造链接。Nexa 可把笔记整理为 Word、PDF；Study Hub 可将练习题/解析整理成 MD、DOCX；FlowLedger 可导出真实 CSV/JSON。Web 宿主改用浏览器 Blob/下载及成熟文档生成库；iOS/Compose 宿主按系统文件接口独立实现，不等于已验证移植。复杂 Office 表格、PPTX、XLSX、高保真模板、任意网页脚本或沙箱不属于本版。

## 验收
实际生成并用 Office/PDF 阅读器打开；验证多页中文文本、合法 JSON、CSV 防公式注入、图片签名、保存取消/失败、容量上限、路径穿越和 UI 回执一致。当前编译和设备验证以 Nexa 对应 CI 及真机记录为准；FMV 仅登记提取源码，不标为 verified。
