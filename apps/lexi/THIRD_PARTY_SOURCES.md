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
