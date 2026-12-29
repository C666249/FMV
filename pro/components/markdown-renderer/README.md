# FMV-RICHTEXT-MARKDOWN-001 · Markdown / 富文本解析（Web beta）

直接复用：独立 ES module index.mjs + opt-in CSS；Markdown-it 15.2.2（MIT），KaTeX 0.19.4（MIT，MathML），依赖精确版本，运行时无 CDN。安装 npm ci --prefix pro/components/markdown-renderer --ignore-scripts；执行 npm test --prefix pro/components/markdown-renderer；npm run build --prefix pro/components/markdown-renderer 生成独立 ESM dist/fmv-markdown.mjs。

    import {createMarkdownRenderer} from './dist/fmv-markdown.mjs';
    const renderer=createMarkdownRenderer();
    container.replaceChildren(renderer.render(rawMarkdown,document));

能力清单：CommonMark 标题、段落、强调、嵌套列表、引用、分割线、代码围栏/行内代码；GFM 风格表格/对齐、删除线、只读任务复选框、链接、实体；安全 br/br/、编码 br、sup/sub/kbd/mark，==高亮==；美元分隔、反斜线括号/方括号及多行数学公式（分式、根号、上下标、箭头、希腊字母等 KaTeX 支持语法）。代码标记保留字面，非法数学回退原文。图片默认显示 alt，不联网；脚注、Mermaid、任意 HTML/JS/CSS、全部未知 TeX 扩展并不在承诺范围。

安全：html:false、仅识别极小无属性标签；KaTeX trust:false、maxExpand/maxSize、公式 4000 字；输入 200000 字；惰性 template 解析、重建允许节点属性，不添加模型原始 HTML；禁脚本/iframe/事件、任意 class/style 及危险 URL；去隐藏 annotation 防复制重复。未知语法不能删内容。主题由宿主变量负责。流式按完成块与变化尾部更新，稳定块不重绘；历史保留原始 Markdown。模块不接管工具、业务执行或历史存储。

原理迁移：Web/PWA/WebView 可用构建后的 ESM；Android Compose/Windows 原生独立 AST 和 MathML/数学排版适配，不机械拷 JS。按能力清单逐项核对，并检验选择复制、宽公式/表格局部滚动、深浅主题、IME、无障碍、流式稳定块；不得用 Web 测试代替原生真机。

案例：[Study Hub 共享 renderer](https://github.com/C666249/study-hub/blob/ac61221676d8f532ef13f8f1cdffb50f16e11214/mindmap/engine/agent-rich.js)，[QA](https://github.com/C666249/study-hub/actions/runs/52539868517)：320 light/390 dark/1280 ice，各 6 个公式、4 个表格换行；历史原文不变、SSE、结构化显示、10 笔记契约及 1593 链接检查通过。为真实前身案例，未集成本组件；Nexa 是否支持所有扩展需逐项另验。组件的独立验证见 test.mjs，Android 真机未验。

规范来源：[CommonMark](https://spec.commonmark.org/spec)、[GFM](https://github.github.com/gfm/)、[Markdown-it](https://github.com/markdown-it/markdown-it)、[KaTeX 安全](https://katex.org/docs/security)。本安全子集故意不执行原始 HTML、外部 URL，不宣称所有扩展全兼容。

第二个 API renderer.update(container, rawMarkdown) 重新解析、对比顶层节点，保留完全相同的 DOM 前缀，只替换变化尾部，返回 reused/changed 计数。若后续内容真实改变前方引用定义等结构，则从最早变化处更新；不得声称任何输入都只改最后一行。宿主仍负责节流、滚动锚定与任务状态。

Nexa stable 实际参考 [ui/nexa-agent-rich.js](https://github.com/C666249/Nexa/blob/stable/ui/nexa-agent-rich.js)，审计 blob 469dc048b0413e2579f34d43503f69e313d4297a：marked GFM + inert template 白名单；自建 texTree MathML 2200 字/900 节点/深度 28，支持常用分式根号箭头，未知命令保留原式；提取公式跳过代码、语义色高亮、callout、本地矢量图标。默认单 DOM，native island opt-in；复杂矩阵未见实现，不能当作全语法支持。新的模块不是将 Nexa 全量复制。

CI 产生可直接复用的离线 ESM bundle、样式、许可和依赖清单；可从 [Actions](https://github.com/C666249/FMV/actions/workflows/fmv-rich-markdown-qa.yml) 对应通过记录下载 fmv-markdown-bundle artifact（有保留期限）；长期以仓库锁文件和构建命令重建。示例 browser.test.html 由本地 HTTP 服务打开，需先 build。
