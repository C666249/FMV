# FMV-AGENT-ACTIVITY-001 · Agent 真实本地行为统计

固定来源：[Nexa Stable 69](https://github.com/C666249/Nexa/tree/7b2dd55cd5c9cdf55c01d92b333933ecb40fe724) 的 nexa-agent-activity.js；`packages/web/agent-activity.mjs` 转成 ESM，并将 storage key 变为通用 FMV 名称。现有 Nexa 应保留其原始 key，勿用新 key 覆盖已积累的数据。

## A 直接复用
零依赖，宿主传入有 getItem/setItem 的 storage。init(storage,now) 建立记录起始日期；record(storage,recordId,now) 仅在真实打开成功时调用；summarize(storage,period,records,now) 聚合 today/week/month，返回 total、unique、daily、最多30项排名、started、partial。自然日本地日期、90天留存，升级前无数据不可恢复；当起始日期与周期开始重合也保守显示可能不完整。实际 ID 与标题由本地记录对应，已删除项不假装可跳转。储存失败 record 返回 false；宿主可记录/提示失败，不伪造数据。协议不发送整份数据库，模型仅在用户请求统计时读取必要聚合结果。

## B 原理迁移
记录行为事件与业务写入分离。对阅读器统计打开书籍次数、对学习站统计答题/复习次数、对音乐播放器统计主动播放次数，均要明确事件语义、去重、时间窗口与样本覆盖；不得把所有 UI 重绘或内部查询计为点击。宿主可用 SQLite/Room 代替 localStorage，通过相同聚合 schema 交给 FMV-AGENT-OUTPUT-001 渲染。统计不是用户画像上传，不含音视频或设备追踪。原生数据采集及跨端同步未实现。

## 验收
同一日三次真实事件、跨日/时区边界、零数据、删除条目、历史覆盖不足、读取不改变计数、存储失败、90日清理。已验证纯函数计数与覆盖逻辑；设备事件采集、长期容量及性能待验收。
