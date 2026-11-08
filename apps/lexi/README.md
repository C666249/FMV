# Lexi · CET-6 / 六级生词本

**原生 Android、个人词典；中文释义离线优先，在线英英辅助。**

## v0.1 功能
- 搜索英语单词（英文、词组均可），优先使用 ECDICT 的离线中文解释、音标、四六级标签。
- 可选 Free Dictionary API 补充英英释义、例句、近反义词；网络异常不影响离线中文查词。
- 收藏库与生词本双状态独立，均写入 SQLite，卸载/清除数据会丢失；普通覆盖升级保留。
- 生词本释义遮蔽条单击展开，再次单击恢复；点击词头回查。
- 点击开启系统悬浮球，展开输入/剪贴板预填，点击搜索回到 App；关停入口在首页。
- 按系统安装语音引擎发音；不强制联网音频。

## Android SDK 限制
Android 10+ 不允许后台 App 随意读剪贴板。仅在 App 前台/用户主动展开悬浮可访问时读取，并保留手动粘贴。未申请无障碍权限、未读取整机剪贴板历史。

## 生成离线词库
`python3 scripts/build_dictionary.py` 会从 MIT 许可的 [ECDICT](https://github.com/skywind3000/ECDICT) 获取 CSV 并构建 `app/src/main/assets/ecdict.db`。默认在 GitHub Actions 自动生成。首次安装 App 可能需要复制数据文件到私有数据目录。

## 编译
需要 JDK 17 和 Android SDK 35。执行 `gradle assembleRelease`。Release 打包前必须提供以下环境变量：`LEXI_KEYSTORE_PATH`、`LEXI_SIGNING_PASSWORD`（固定别名 `lexi-stable`）。

## 固定签名（必须执行）
创建一次发布用 JKS，并**离线备份**。GitHub 仓库设置 > Secrets and variables > Actions 添加：
- `LEXI_KEYSTORE_BASE64`（对 JKS 做 base64 -w 0 后的完整文本）
- `LEXI_SIGNING_PASSWORD`（keystore 与 key 共用）

不要提交 JKS、Base64 内容或任何口令到仓库。CI 仅使用固定 JKS；缺少 Secrets 时 CI 直接失败，**不会使用临时 Debug 签名顶替**。

升级规则：永不改变 `applicationId=dev.lexi.cet6`；同一条 Stable 线重复使用同一签名 JKS/alias/password，递增 versionCode，用户数据随覆盖安装保留。真正可覆盖安装需在同一设备上验证签名证书、versionCode、数据库迁移。

## 数据与权限
- App 的已保存单词只保存在本机 SQLite，不上传服务器。
- 查询在线英文解释时，查询词会发送到 `api.dictionaryapi.dev`，可以离线不使用此能力。
- 开启悬浮模式需要悬浮显示权限和前台服务常驻通知；只有用户主动开启才启动。

## 开源数据归属
ECDICT MIT Copyright (c) 2025 Linwei; complete license in `THIRD_PARTY_NOTICES.md`.
