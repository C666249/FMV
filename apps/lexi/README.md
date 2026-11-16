# Lexi · 六级个人生词本 · v1.10.1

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
- versionCode: 11, versionName: 1.9.0
- SQLite user table: words(word,meaning,ipa,saved,favorite,updated) (不变)
- 新词库另存 offline_v2.db，不删除旧数据
- 构建必须使用首版 release 证书，签名指纹核对后才允许出包。

重要：工作流暂支持从私有 Actions 首版签名附件恢复密钥（artifact ID 13639326074）。该附件终将过期，长期应下载签名备份并配置四项仓库 Actions Secrets：
LEXI_KEYSTORE_BASE64 / LEXI_STORE_PASSWORD / LEXI_KEY_ALIAS / LEXI_KEY_PASSWORD。
四项缺失时绝不自动生成新签名，避免无法覆盖安装。

## 验收边界

GitHub Actions 可验证编译、签名、包名、版本、纯算法测试与词库样本；
真实 Android 界面、抽屉中途反向、MagicOS 悬浮窗、发音、剪贴板、触感/帧率必须真机验收，未实测不标 verified。

## v1.5.0 交互修正

- **遮蔽条测量修复**：FrameLayout 的 match-parent 遮挡层在滚动布局中可能放大到整个屏幕。现在卡片内的释义遮挡容器固定 48dp 高，单行中文 ellipsize；仍使用相同遮挡片滑走/滑回，没有提示字符。完整释义可打开详情。
- **搜索简化**：主页不再重复写“查词”，搜索弹层顶部不再显示“查词/取消”，保留精细输入框和级联历史，关闭依赖空白幕布与系统返回。
- **共享元素飞行**：搜索词从当前输入位置通过 overlay ghost 沿弧线逐渐放大至详情标题，目标文本在动画期间隐藏，到达后才交接真实 TextView；查询历史也可从所在条目启动。
- **多层卡片栈**：真实下一张卡前方 + 三层装饰纸边（不虚构词条），从背后立体露出；前卡飞走后相同的下一张卡继续旋转抬升及果冻落位，不销毁重建、不随机换色。
- **FMV 分离资产**：搜索幕布生长 `FMV-SEARCH-GROW-CASCADE-001`，跨页物体身份连续 `FMV-HERO-CONTINUITY-001`；均遵循 Wenku8 已蒸馏的 Motion DNA，而非复制第三方 GPL 源码。

升级仍沿用 `com.c666249.lexi` 及首版 release 签名，SQLite 生词本结构未变。Cloud CI 核验版本、证书、卡片逻辑和 UI 回归锚点。真机动画手感需在 MagicOS 检查。


## v1.5.0 · 卡片扇形、双向不同动作、轻触震动

- 学习卡堆：正面卡 rotation=0°，真实相邻词卡约 +3.4°，外侧四张轻量纸层约 +5.45°、+8.1°、+10.75°、+13.4°，中心旋转显露纸边（装饰纸页不对应额外单词）。
- 下一张：顶卡保留360°放手矢量离开，后卡从当前背面位置沿单调缓出曲线滑升、扶正、放大，不越位、不回弹、不闪色。
- 上一张：顶卡下沉旋转到后层，真实上一张同时升到前层；当前单词卡保留作为下一张可见卡，避免销毁重建。
- 每次成功翻页仅一记系统 CLOCK_TICK 轻触反馈，尊重设备开关；到达边界不震动。
- 查询单词共享元素：取消负向弧线与缩放越位，改以单一非超调缓出路径，按目标文字基线准确交接，整个过程由快到慢。
- 仍保持原有包名/原签名/生词SQLite数据结构，Android设备实际触觉与动画帧率待 MagicOS 真机确认。


## v1.6.0 · 截图/视频反馈修复

- 主卡从旧版较窄边距放大到左右约 6dp / 16dp，学习画布高约 474dp；从 6 层密集纸堆改成总计 5 张可见（真实顶卡 0°、真实后卡 6°、三张装饰纸 10°/14°/18°），继续保持全程统一纸色。
- 修正共享元素的实际执行顺序：在搜索历史项消失以前创建文字 Proxy，从真实 TextView 获取文字基线、字号和屏幕坐标；源文字在代理飞行期间隐藏，历史逐项收起和键盘离场可同时发生。
- 目的词条页面先铺底，但目标文字在代理交接前隐藏。目的标题可能因免费词典接口回调和键盘变化而重布局，Proxy 每帧重新定位真实标题的 x 和 baseline，不再用一次性固定坐标、人工弧线或超调。
- 保留旧版包名、原始 release 密钥及本地生词/收藏 SQLite 数据。GitHub Actions 验证新动画代码锚点、versionCode 8、旧证书 SHA-256。

真实手机端需要验收搜索历史点选/键盘输入两条进入详情路径，尤其遮挡层消失时单词不可闪烁或飞到统计区。不能以构建成功替代实际录屏确认。

## v1.9.0 · 内置词书、自建词书、学习范围

- 默认内置词书「六级核心精选」1,400 词，由 MIT 的 CET6 1715 词候选库交叉 ECDICT 常见度及有效中文释义筛选生成，构建时写入 assets/cet6_core_1400.txt；不是官方1400榜单，详细来源见 THIRD_PARTY_SOURCES.md。
- 底部第二 Tab 改为「词书」，包含六级核心精选、我的生词本、全部自建词书。自建词书在原 lexi_user.db 新增 custom_books、custom_book_words 关系表，不修改原 words 表；支持创建、批量添加英文词、长按移除、删除单词本、从词条详情收录。
- 单词书列表按页展示，每次 45 词，避免 1400 词同时渲染；选择词书可直接进入学习页。
- 学习右上角使用 FMV/Wenku8 动效原理重新实现的半透明液态玻璃胶囊：选全部、生词本、默认六级及任意自建词书，选项逐项展开/收回，记住各书的上次学习位置。
- 学习卡支持真正循环：到末张继续向下一张返回首张；首张向上一张返回末张。单卡与空书禁止无意义翻页，保持合法成功翻卡一次轻触反馈和五张扇形纸卡。
- 查词重排为单一高级排版的白纸词条：主词及发音、独立词性中文释义行、收藏/生词本、收录到词书、级联可展开的英文解释/例句/近反义词。

兼容性：包名 com.c666249.lexi、首版签名及原 SQLite words 和 search_history 表均不改变。仅新增用户词书关系表；卸载仍会丢失本地数据，正常升级请直接覆盖安装。


## v1.9.0 · 图标化、富文本与词书遮蔽（2026-11-16）

- 查词卡三项高频操作改为 Android 原生矢量路径图标：书签=加入生词本、书堆=收录到自建词书、星标=收藏。50dp 触控区、长按 Tooltip、读屏可达，不再占用三大排文字按钮。
- ECDICT 中文释义先通过 LexiTextFormat 还原字面转义的换行与制表，再按 n./adj./vt./adv. 等词性切分为独立高亮词性标签和中文解释行。旧保存词条、词书列表、学习卡也统一解码展示。
- 新增 LexiMarkdown.kt：Jetpack Compose 原生富文本通过 CommonMark AST 和 GFM 删除线扩展，支持粗体/斜体/粗斜、标题、有序/无序列表、引用、删除线、行内代码、代码块、链接与分隔线。现有 Android View Activity 仅升级为 ComponentActivity，抽屉内嵌 ComposeView，不迁移用户数据库。
- 默认词书、个人生词本、用户自建词书详情都提供高质量眼睛矢量图标开关：普通/遮蔽两种模式。切换时以点击坐标为中心水波扩散，待纸幕覆盖后刷新页面，再逐渐露出新模式；遮蔽条固定 34dp，由原有 FMV-MASK-SLIDE 的同一层横向滑移揭示/遮回。
- 释义清洗与词性拆分提供 JVM 回归测试 LexiTextFormatTest；CI 检查原包名、versionCode 10、原版 SHA-256 签名与 1400 词离线书。

**升级注意：** Application ID、原版发布密钥、已有 SQLite words 表及自建词书关系表都不改变。正常安装可直接覆盖旧版，禁止卸载后再安装以免清空本地词书。

## v1.9.0 · 声波音标 + 真玻璃词书 + 双语例句 + 沉浸式卡片

- 去掉喇叭图标。直接点击音标触发 TTS，读音期间旁边两道 Canvas 括弧闪动；放音结束即停止。原喇叭区改为三枚 39dp 的书签/词书/星标矢量图标，点击带系统 CLOCK_TICK 轻震和形变。
- 英文释义按词性分组，每条例句编号、英文、中文一一对应；免费在线翻译 (MyMemory) 有限度获取配套中文译文，缓存到新加 lexi_sentence_zh 表。接口不可用时明确“中文翻译暂不可用”且不影响离线中文释义。
- 新建词书/批量收录使用原创真玻璃面板：从点击点生长到中心，半透渐变、高光描边和子项依次展开；Android 12+ 背层真实 RenderEffect Blur，旧系统采用材质降级。返回时逐步收合。
- 学习页删除学习标题及当前词书说明，增高卡片区域，词书选择胶囊保留；首页右上悬浮查词图标暂时隐藏。
- 原 app 包名、发布签名、所有生词及自建词书 SQLite 表维持不变，新增的翻译缓存不破坏覆盖升级；versionCode=11。


## v1.10.0 · 多词典引擎（ECDICT / Wiktionary / Tatoeba / Collins）

- 离线 ECDICT 仍是主释义，不改变已保存的中文释义、收藏、1400 核心词书和自建词书。
- 新增 Wiktionary 在线结构化英文释义，按词性分组独立列出，带来源/许可证链接。
- 新增 Tatoeba API v1 中英人工句对：优先选择与所查英文词匹配、并有直接中文翻译的真实原句；例句展示保留来源链接和 CC BY 2.0 FR 署名。没有可用句对时回退现有 Free Dictionary + MyMemory，并标示机器翻译。
- 新增可选的 Collins API：**未获得批准密钥前保持关闭**。在查词详情的“词典来源 → 配置 Collins API”录入来自官方的专属 API Key 和词典代码；通过 Android Keystore AES-GCM 加密存于本机，绝不公开到 GitHub。Collins 授权结果仅在查询时在线显示，不写入缓存/SQLite/词书。
- 在线端点失败时静默降级到 ECDICT，不影响打开词书或复习，不要求为所有词语预下载商业词典。
- 版本：versionCode 12 / versionName 1.10.0；沿用原包名和发布签名，支持覆盖旧版安装。

详情与官方许可说明见 THIRD_PARTY_SOURCES.md。尚无柯林斯正式 API Key，故 Collins 实际联通未验证，不能称之为“已连接”。

## v1.10.1 · 英文释义排版精修

- 修复 Wiktionary 及 Free Dictionary 两份相同英文义项重复展示：当柯林斯授权内容存在时优先该源，否则优先 Wiktionary，其次 Free Dictionary/ECDICT。
- 英文内容按词性和单条意义拆分：Noun、Verb 等只标注一次词性，各条编号、轻分隔线、段间留白。默认展示前三条，更多定义用平滑高度动画展开，不再是一大段连在一起的英文。
- 技术说明从查词详情正文移走。正文只提供小号可点来源署名（如 Wiktionary / Tatoeba），保留对应许可和原站访问入口。柯林斯密钥配置不再出现在末尾的技术性“词典来源”长区块里，改由词条标题栏旁的矢量信息图标打开。
- 不修改离线词典、1400 词书、词书学习记录及已有用户数据库。固定签名/包名不变，versionCode=13。
