# Lexi · 六级个人生词本 · v1.6.0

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
- versionCode: 8, versionName: 1.6.0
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
