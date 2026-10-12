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
