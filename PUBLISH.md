# 发布到 GitHub：一次部署，以后长期维护

## 首次部署

1. 在 GitHub 新建一个空的仓库，建议 `personal-app-stack`，**Visibility 选 Private**。不要勾选 README、License 或 .gitignore，避免与已有提交冲突。
2. 从本交付的 `Personal-App-Stack-v1.0.0.git.bundle` 克隆：

   ```bash
   git clone Personal-App-Stack-v1.0.0.git.bundle personal-app-stack
   cd personal-app-stack
   git branch --show-current  # 应输出 main
   bash scripts/publish.sh https://github.com/你的GitHub用户名/personal-app-stack.git
   ```

3. 若不使用 bundle，只解压源码 ZIP，请在解压后的目录执行 `git init -b main`、`git add .` 和 `git commit -m "Initial stack v1.0.0"`，随后运行发布脚本。
4. 日后 Codex 使用 GitHub 仓库时，先读取根目录 `AGENTS.md`，再阅读对应 SKILL 文件。

## 后续迭代

```bash
git checkout main
git pull --ff-only
git checkout -b feature/fmv-new-effect
# 按 references/release-protocol.md 增量改动
npm test
git add .
git commit -m "feat: add new reusable motion"
git push -u origin feature/fmv-new-effect
```

然后在 GitHub 上创建 Pull Request，检查 CI 与影响范围后合并。不要直接 force push、不要覆盖 Stable 源项目。

## GitHub Pages / 网站

技术资产包含用户私有代码，优先把仓库保持 Private。如果将 `docs/` 发布成公共网站，意味着至少演示源码及元数据会公开；**未经确认不要开启 GitHub Pages**。本地可以直接打开 `docs/portal-standalone.html`，不需要服务器。


## FMV Motion Atlas V2 · 独立静态发布（2026-11-23）

- FMV 正式源仓库 `C666249/personal-app-stack` 保持 **Private**，其 `has_pages=false`，仓库内 HTML 的 GitHub blob 地址只会展示源文件，不是网页。
- 唯一手机可直开的发布入口：[FMV Motion Atlas](https://c666249.github.io/study-hub/fmv/)（来源于已启用 Pages 的公开仓库 `C666249/study-hub` 的 `fmv/index.html`）。
- 正式单文件由 `scripts/build-fmv-motion-gallery.py` 读取三个目录并生成到 `docs/fmv-motion-gallery.html`；不要手工编辑生成结果，设计修改在 `docs/fmv-motion-gallery.template.html`。
- 展厅使用 84 个脱敏/非密钥的公开可理解目录字段，**不发布任何 Android 原生工程、付费密钥、私有源码及用户资料**；可交互 Web 预览是视觉复刻，不能被标为生产组件或原版逐帧复制。
- FMV main 每次新收录时，私有仓库 CI 可自动刷新内部 HTML，但**公开镜像目前需要再同步该生成 HTML 到 study-hub/fmv/index.html**。跨仓库自动化需要额外配置只具备目标目录写入权限的凭据，当前没有配置，不得声称已经自动双向同步。


## V2 修复：禁止通用动画冒充独立资产（2026-11-23）

- `docs/fmv-real-scenes.js` 以 **精确 FMV ID** 绑定 35 个独立可运行交互场景；`docs/fmv-real-scenes.css` 储存专用样式。前版 `demoKind` 按 `family` 或模糊字符串分类，制造大量重复的粗糙卡片与 Tab，现已废弃。
- HTML 不再将缺少实现的条目画成假动效，而是展示「规范已收录」说明；默认筛选可操作场景，可切换「全部档案」浏览其余目录。
- 发布静态站点应同时同步这三个文件：`docs/fmv-motion-gallery.html` → `study-hub/fmv/index.html`、`docs/fmv-real-scenes.js` → `study-hub/fmv/fmv-real-scenes.js`、`docs/fmv-real-scenes.css` → `study-hub/fmv/fmv-real-scenes.css`。三个文件 SHA/内容必须逐一核对，否则会再次展示空白或错误场景。
- 35 个场景以源码审阅和规范复现为标准；严格区别来自现有生产源码的几何参数与为了 Web 演示实现的教学场景。

## P0 GitHub Pages 版本管理（全局）

按 [FMV-WEB-RELEASE-IMMUTABLE-001](design/web/release-version-contract.md) 发布。默认先判断 Version（UI、布局、动效、功能或交互逻辑的迭代，独立版本 URL 并冻结历史快照）、Content（新增学习题目、文章、作品或词汇等，独立内容 ID 与档案，更新内容索引而非复制网站）、Live（明确需要实时同步的目录，使用单独可变入口）。具体情况具体分析，用户当次明确要求优先；不得把已交付历史版本链接转向最新版。 版本、内容、live 分开登记并验证；已交付历史根入口保持固定。此前自动生成、公开镜像同步的内容仅适用于明确授权的 live 入口。
