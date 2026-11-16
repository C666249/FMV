# Lexi · 离线词书的数据来源与许可

## 六级核心精选 1400

- 原始 CET6 词汇来源：[ismartcoding/endict](https://github.com/ismartcoding/endict/blob/main/vocabulary/cet6.json)（MIT License）。
- 原始文件收录 1,715 个单词，说明基于《全国大学英语四、六级考试大纲（2016 年版）》整理，**不是官方发布的“1400 词”榜单**。
- Lexi 构建时对这些候选词使用 [ECDICT](https://github.com/skywind3000/ECDICT) 的 `frq`、`bnc` 排序，剔除离线词典没有中文释义的项，提取 1,400 个，生成 `assets/cet6_core_1400.txt`。
- 词序是 Lexi 的频率近似排序，**不是精确的六级真题出现频数，也不代表必考或官方推荐顺序**。
- 两份原始词表与离线词典的第三方许可证应保留并遵守；单词本仅提供用户学习使用。

## ECDICT 离线中文词典

- 来源：[skywind3000/ECDICT](https://github.com/skywind3000/ECDICT)（MIT）。
- App 直接使用项目构建时生成的 SQLite 数据，包含中文释义、音标和部分英文解释。
- 在线补充来源：[Free Dictionary API](https://dictionaryapi.dev/)（需联网；不可保证所有例句/反义词均有返回）。
- 定制词书与生词本只存单词关联，不修改 ECDICT 原始数据。

## 发布注意

项目必须维持原 APK 固定签名、原包名 `com.c666249.lexi`、不删除用户本地 SQLite 数据；内置词书更新不应覆盖用户自建词书与学习记录。

## v1.10.0 可选词典多来源架构

- **ECDICT**（离线默认）：继续负责中文词义、词性、音标。即使没有网络、在线 API 失败、柯林斯未获授权，依然正常查询。
- **Wiktionary**（在线可选）：通过英文维基词典实验性结构化定义端点 `https://en.wiktionary.org/api/rest_v1/page/definition/<term>` 请求英语释义；返回的义项独立展示，并链接原始词条及 `CC BY-SA / GFDL` 授权说明。**不冒充中文释义**。
- **Tatoeba**（在线可选）：使用 2026 API v1 搜索 `https://api.tatoeba.org/v1/sentences`，`lang=eng`、`trans:lang=cmn` 和直接翻译要求，仅展示真实已有配对的中英句子，带原始句子链接及 `CC BY 2.0 FR` 署名。没有句对时回退到 Free Dictionary + MyMemory 的机器译文，并在 UI 明示来源。
- **Collins**（**仅在收到官方批准的应用专属 API Key 后启用**）：本地输入 API Key 和字典代码，Android Keystore AES-GCM 加密保存，**不注入 GitHub Actions Secrets，不内置 APK，不发送到自建服务器**。网络查询使用 Collins API；响应仅保存在当前屏幕的内存，不保存到 ECDICT、SQLite、永久离线词书或任何在线缓存；切换查询即清除。遵守其按应用申请授权和署名规定。可在查词详情的词典来源中配置或清除。
- **无授权时**：Collins 线路处于关闭状态，不产生请求，不伪称成功。商业词典官方申请表当前显示 COBUILD 和英语单语产品，不保证可取得英汉词典数据。

API 官方入口与许可：
- Collins 申请：https://blog.collinsdictionary.com/collins-api-apply-for-a-key/
- Collins 条款：https://blog.collinsdictionary.com/terms-conditions-collins-api/
- Collins API 文档：https://api.collinsdictionary.com/api/v1/documentation/html
- Wiktionary 结构：https://www.mediawiki.org/wiki/Wikimedia_REST_API
- Tatoeba API：https://api.tatoeba.org/
- Tatoeba 许可：https://en.wiki.tatoeba.org/articles/show/using-the-tatoeba-corpus

在线端点响应受第三方服务状态与配额影响；源码通过构建时的功能覆盖断言，实际数据格式及联通性仍需要联网设备回归验证。尤其 Collins 没有授权 Key 时无法实际测试该服务，绝不标为已成功连接。
