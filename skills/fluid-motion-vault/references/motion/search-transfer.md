# 搜索组合与历史幕布 · 迁移指南
对应 FMV-WEB-SEARCH-MORPH-001、FMV-SEARCH-GROW-CASCADE-001、FMV-DISCLOSURE-CASCADE-001。
源：已读 PDV v0.4.6 [固定源码](https://github.com/C666249/PDV/blob/e614e56e72cc5ffb2fb26f4bcd35dd949385ad02/index.html)（blob 64dfd1b8f9793045df37eb11e013f5919989ccc0）；[原版 Web 模块](../../../../packages/web/search-morph.mjs)；Lexi MainActivity lookupWithSharedWord/openSearch/buildHistory/expandHistory（blob 2e5e690bb3c0f0703d45e89b3fd46f02a0d7cb5d）；Study Hub 固定适配 [复盘](../../../../design/web/cases/study-hub-transfer-20261207.md)。Nexa 历史档案见 disclosure-cascade.md，本轮未重新取得 Nexa zip。
 
## A 直接复现仍独立
PDV 原版下沉300+停顿30+生长350ms、回收1080ms；用户后来确认的模块档220/30/170/430ms为另一档，不改既有 search-morph.mjs。Lexi 右入420ms、历史延迟265ms、scrim 240ms、真实高度525+min(140,n×18)ms、行290ms/最大73ms、逆序190ms/37ms、父收415ms。Study Hub 原位非模态，不压暗、不移动输入，五条历史。按明确要求调用对应原案例，不能把所有搜索都做成下沉或右入。
 
## B 迁移拆分
- 入口轨道：icon→field 可以下沉+停稳+横向生长；也可同一行向左生长；常驻搜索框根本不需要形变，只展开历史。右侧 overlay 是另一种宿主入口，按需要保留或不保留。几何函数提供 sink/grow/inline 三种通用模式，不改变原阻尼版本。
- 历史轨道：独立实测容器，真实高度从0→内容高度，条目从无到有而不是先显示空卡片再浮字；全条目作为一个可动画对象。逆序收回，保证仍应可见的条目不会被父裁剪。通用保守策略先完成退出再缩幕布（Lexi 原并行策略保留独立）；可针对真实行高推演并行。条数0不生成空面板，默认五条去重可配置。历史层与输入保持同一个视觉锚点；顶层 portal 不阻挡其他功能，模态仅当任务确实需要。
- 结果轨道：查询即时提交，关闭历史不阻塞数据；若结果标题是同一个搜索词，可组合文字 Hero，先采源基线再收历史。没有身份映射时只更新内容，无需飞行。
- 返回轨道：先系统输入法，再历史，再可选搜索层，最后页面；宿主负责历史栈。非模态不抢焦点、不加 scrim；手动输入仍要真实输入焦点。
- 反向：从当前真实高度及当前子项 presentation alpha/transform 继续，结束 token 防止旧回调覆盖新状态。键盘、安全区、结果页与 Tab sticky 层独立处理。
 
## 代码与边界
[search-transfer.mjs](../../../../packages/core/search-transfer.mjs) 提供三种几何、历史去重、时序与退出裁剪预算；[history-curtain.mjs](../../../../packages/web/history-curtain.mjs) 是真实高度 Web 适配器，支持 mount、set、toggle、destroy，宿主决定 portal、事件、键盘和锚定。通用 profile 的曲线与时序是新参数，不宣称原件逐帧一致。入口几何需要宿主根据实际场景绘制；保留 PDV 独立可运行模块。
 
迁移：通讯录常驻搜索用 inline+history；素材库标题右侧图标用 sink/grow+history；命令面板使用模态或右入 + history；文件搜索可不显示历史，或直接结果页；Lexi 需要单词 Hero。逐项收纳适用于横向快捷操作、树节点、筛选标签等，但要按真实裁剪轴重算父子时序。验收必须包含快速反向、0/1/5历史、键盘变化、非模态触摸不受阻、前后路由正确和 reduced motion。当前为源码研究、数学与 Web adapter 模拟测试，设备未验收。
