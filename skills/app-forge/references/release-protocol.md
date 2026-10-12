# 更新与版本协议

1. 将用户项目源码冻结为只读基线；记录版本、源路径、SHA-256 与许可证/保密性。
2. 新增一个 `catalog/components.json` 记录；新资产开始于 `candidate`。
3. 先写 FMV Motion DNA（时间、阈值、数学、对象身份、中断策略）再做平台移植。
4. App Forge 单独的源码文件 + `docs/` 可交互演示 + tests；不粘贴大段业务源码。
5. 桌面浏览器单测/交互测试和 Android 项目编译、真机触控分别登记；无设备验证不能标 verified。
6. 修改仅在 `feature/<id>` 分支，PR 对比，CI 通过后由用户合并。
7. 按 semantic versioning 发布 tag，说明 Breaking Changes 和逐步迁移方法；保留旧版 Skill 安装文件。
8. 后续更新：`git pull` → 更新分支 → 运行 `npm test` → commit → push → PR。不要直接用强制推送改写历史。

## 来源分类

- `documented`: 动效规则已收录，未提取复用实现。
- `candidate`: 生产源码里发现值得提取的功能，未完成隔离。
- `extracted-beta`: 独立源码及部分测试存在，跨设备稳定性未验证。
- `verified`: 已经过所声明的平台完整验收，并有证据/版本记录。

## GitHub 建议

仓库：`personal-app-stack`，**Private**。根目录包含三 Skill 的索引、实际组件与演示，并保留 `.github/workflows/validate.yml`。保密基线请确保私有仓库，避免未经授权公开分发。
