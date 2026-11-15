# Lexi · 六级个人生词本 · v1.2.0

原生 Android View，个人使用，无广告。包名 com.c666249.lexi。

## 已实现

- **中文离线优先**：构建时从 ECDICT CSV 生成 SQLite 中文词典。英文单词和词形交换表（plural, past tense, -ing 等）本地查询。
- **英文联网补充**：dictionaryapi.dev 免费无密钥接口，补充英文释义、音标、例句、近反义词；失败明确显示状态，不阻断离线中文查词。
- **生词本 + 收藏**：使用既有词表结构的本地 SQLite，避免升级丢失。
- **FMV-NAV-LEDGER-TAB-001**：原生 420ms 共享弹性 Tab，新增学习页。
- **FMV-DISCLOSURE-TODO-001 + FMV-DISCLOSURE-CASCADE-001**：真实几何 Chevron（Canvas） + 高度连续、限幅逐项释放的详情抽屉。
- **FMV-STUDY-DECK-360-001**：支持 360°任意角度拖卡；右/上下一张，左/下上一张；对角按主轴决定索引；沿放手实际角度飞走；底层卡提前抬升；首尾边界不能越界。
- **Wenku8 Editorial Archive**：暖纸色、墨字、克制墨绿提示，少大卡片；纸承载内容，玻璃承载操作。
- **图标**：专属 L 书页 adaptive icon；功能图标均 Canvas 真几何，不使用文本字符冒充 Chevron 或搜索图标。
- **悬浮查词**：系统悬浮权限后可显示。剪贴板的读取遵循 Android 后台限制，可能需主动点击粘贴，未在目标 MagicOS 设备确认。

## 源码与 FMV

- cards: app/src/main/java/com/c666249/lexi/ReviewDeckView.java
- motion math: app/src/main/java/com/c666249/lexi/DeckPhysics.java
- geometry icons: app/src/main/java/com/c666249/lexi/InkIcon.java
- tests: tests/DeckPhysicsTest.java
- specification: ../../skills/fluid-motion-vault/references/motion/lexi-study-deck-360.md
- FMV index: ../../catalog/components.json

## 覆盖安装和固定签名

- applicationId: com.c666249.lexi (不变)
- versionCode: 3, versionName: 1.2.0
- SQLite user table: words(word,meaning,ipa,saved,favorite,updated) (不变)
- 新词库另存 offline_v2.db，不删除旧数据
- 构建必须使用首版 release 证书，签名指纹核对后才允许出包。

重要：工作流暂支持从私有 Actions 首版签名附件恢复密钥（artifact ID 13639326074）。该附件终将过期，长期应下载签名备份并配置四项仓库 Actions Secrets：
LEXI_KEYSTORE_BASE64 / LEXI_STORE_PASSWORD / LEXI_KEY_ALIAS / LEXI_KEY_PASSWORD。
四项缺失时绝不自动生成新签名，避免无法覆盖安装。

## 验收边界

GitHub Actions 可验证编译、签名、包名、版本、纯算法测试与词库样本；
真实 Android 界面、抽屉中途反向、MagicOS 悬浮窗、发音、剪贴板、触感/帧率必须真机验收，未实测不标 verified。
