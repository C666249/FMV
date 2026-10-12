# Personal App Stack · 个人 App 技术栈

> 从 Lunaxy Music V133、Nexa V1.0.25、LumiFloat V0.5.7 沉淀成的个人开发资产。**把优秀动效保存为真实可复用能力，而不是反复让 AI 模仿。**

## 组成

| 层 | 目录 | 当前状态 |
|---|---|---|
| 总入口 | [`AGENTS.md`](AGENTS.md) + [`catalog/components.json`](catalog/components.json) | 可检索/机器可读 |
| Motion 规则 | [`skills/fluid-motion-vault`](skills/fluid-motion-vault/SKILL.md) | **v3.0.0**，新增长按排序/弹性让位/双面翻转 |
| Design 规则 | [`baselines/apple-fluid-app-design-4.0.3.skill`](baselines/apple-fluid-app-design-4.0.3.skill) | 原样保留为基线 |
| 组件复用 | [`skills/app-forge`](skills/app-forge/SKILL.md) | **v1.0.0** |
| 跨平台计算 | [`packages/core`](packages/core/yield.mjs) | 纯 JS，可测试 |
| Android View | [`packages/android`](packages/android/README.md) | 抽离版本，待真机验收 |
| Web | [`packages/web`](packages/web/README.md) | 可独立运行 Demo |
| 视觉总入口 | [`docs/index.html`](docs/index.html) | 支持搜索、分类、交互演示 |

## 一分钟使用

**人类**：在仓库目录运行 `python -m http.server 8000`，浏览器打开 `http://localhost:8000/docs/`。

**Codex / Agent**：先读 [`AGENTS.md`](AGENTS.md)，再按 `catalog/components.json` 定位模块。禁止直接复制现有 App 的巨大 Activity 类。

**测试**：`node --test tests/*.test.mjs`。GitHub Actions 在 push/PR 时自动运行 JS 单测、Skill 路径与 catalog 一致性验证。Android 真机检查独立保留为必要人工验收，不伪装为已验证。

## 技术资产状态

`extracted-beta` 代表真实源码可访问、测试有覆盖，**不代表已在荣耀/小米/三星等设备完整验证**。未来模块遵循 `candidate → documented/extracted-beta → verified` 路线。

## 保护现有 Stable

- 从源压缩包取证并记录 SHA，**没有修改用户三份 Stable 源码**。
- 只保存精简模块，不整包公开播放器数据/密钥/账号配置。
- 涉及无障碍、悬浮窗、截图、支付事件等系统能力，不能通过美观 UI 适配顺便重构业务。
- `.skill` 基线含用户积累的第三方引用资料。仓库应设 **Private**；公开前需要重新审查版权与敏感信息。

## 版本发布

- `FMV v3.0.0`：基于 FMV 2.9.0 的**增量**升级，不重写既有 14 个模式。
- `App Forge v1.0.0`：首批三个 Lunaxy 模块（长按排序、连续让位、双面翻转）。
- `Stack v1.0.0`：总入口、源码目录、在线 Demo、版本维护规范与 CI。

每次新增控件走 `feature/*` 分支与 PR，使用 `CHANGELOG.md` 记录变更并打 tag；提交前确认 GitHub 仓库是私有仓库。
