# FMV-RICHTEXT-COMPOSE-001 · Compose Markdown 富文本 + 词典清洗

状态：extracted-beta（Lexi v1.8 代码，真机布局尚需验收）。

### 全局硬规则
原始数据库字段、接口响应、用户文档不得在展示层直接输出字面量反斜杠 n / r / t 或未解析的 Markdown 标记。必须先判断实际数据格式，再正确清洗与渲染，避免过度替换合法斜杠。

### 数据与展示分层
1. 词典解码：ECDICT 的字面量反斜杠 n、反斜杠 t、CRLF 统一处理，按 n.、vt.、adj. 等词性标记切分中文释义。中文词性标签与释义紧邻排列，不混成一整段。
2. Markdown AST：CommonMark + GFM 删除线扩展，按语义节点交给 Jetpack Compose Text / ClickableText / Column / Row 原生布局。完整支持粗体、斜体、粗斜体、H1–H6、有序列表、无序列表、引用、删除线、行内代码、围栏代码块、链接文本和分隔线。
3. 代码块等宽且可横向滚动；链接点击需核验 http(s)；页面必须正确保留空行、段落间距、嵌套格式和读屏语义。
4. 在已有 Android View App 中可通过 ComposeView 局部嵌入 Compose 富文本岛，不必重新开发整个 Activity。禁止用普通 TextView 显示原始 Markdown 并声称支持 Compose。
5. 展开抽屉动画必须测真实高度，文档 AST 应缓存，避免每帧重新解析。

源码：LexiTextFormat.java + LexiMarkdown.kt + MainActivity.extraRow。词典无网也须能展示离线中文。
验收：逐项测试 Markdown 粗/斜/粗斜、标题、两种列表、引用、删除线、两种代码、链接及分隔线；用带字面转义的 ECDICT 词条验证多词性被分开。
## Agent 输出复用（Nexa Stable 67）
已补充实际 Compose 原生渲染模块 `packages/android/compose/AgentMarkdown.kt`：CommonMark 0.24.0 + GFM 删除线，Compose UI/Foundation 1.7.8，Kotlin Compose compiler plugin 与 Kotlin 同版。保留 Lexi 清洗规范，Agent 原始 Markdown 不做字面反斜杠的全局替换。提供原生 LinkAnnotation 与宿主回调。默认在 Android ComposeView 渲染；Web 宿主使用安全回退，不能称为原生。此版原生编译和真机验收仍待完成。
