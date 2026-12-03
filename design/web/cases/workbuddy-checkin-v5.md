# FMV Real Case 003 — WorkBuddy 签到面板 v5.2

**Brand:** FMV = Fluid Motion Vault，仓库整体（Web + App + Motion）。
**来源：** 用户线上运行中的 WorkBuddy 多账号签到面板，2026-12-03 v5.2 前端源码。
**可运行源码：** [完整源码示例（双击即开）](../../../examples/checkin-panel-motion/index.html) / [可复用转场模块](../../../packages/web/fmv-crossflight.mjs) / [模块最小示例](../../../examples/crossflight-switch/index.html)。
**母库：** [FMV-WEB-CROSSFLIGHT-001](../../../skills/fluid-motion-vault/references/motion/web-crossflight.md) + [FMV-HERO-CONTINUITY-001](../../../skills/fluid-motion-vault/references/motion/shared-element-continuity.md) + [FMV-DISCLOSURE-CASCADE-001](../../../skills/fluid-motion-vault/references/motion/disclosure-cascade.md)。

## 这份案例为什么值得留

它是**同一个交互被用户连续打回四轮后收敛出来的终态**，每一条规则都对应一次真实可见的失败：

| 轮次 | 用户看到的问题 | 落到的规则 |
| --- | --- | --- |
| 1 | 点开详情后数字"先落错位置，再跳一下" | 起飞前把抽屉临时撑到最终高度量准落点（[DNA 2]） |
| 2 | 滚屏时飞行体乱飞，停手也乱飞 | 每帧重测两端 rect，滚动位移自动成为合速度（[DNA 2]） |
| 3 | 不滚屏、只是展开一张再点另一张也乱飞 | 旧卡折叠使新卡与落点上移 → 同帧双轨 + `shiftUp` 预算（[DNA 5]） |
| 4 | 不乱了，但旧卡是"瞬间收起"，像两段动画 | 旧的带飞行收起与新的一起展开，串行瞬收方案废弃（[DNA 4]） |

用户原话：「旧的共享元素转场收起（而不是瞬间收起）的同时新的共享元素转场展开，收起和展开同步，不过铁律原则是千万不能造成乱飞。」这就是本条规范的验收基线。

## 页面构成（原件收录范围）

单页移动端面板，390×844 一屏铺满：合计卡（余额 / 今日收入·消耗·净变化 / 近 7 天收支）→ 账号列表（3 行，行高约 94px）→ 底部「一键签到 · 刷新」。展开任一账号：详情抽屉高约 290px，含大号余额、状态胶囊、4 块统计、本账号近 7 天收支。

**收录边界**：只收前端，且只做文件划分。线上原件是 58KB 单文件；仓库版按结构拆成 `index.html` + `styles.css` + `core.js` + `motion.js` + `charts.js` + `app.js` + `data.js`，**代码未改一行**——拆分只按顶层块整体搬移，不做格式化和改写。验证方式不是对比截图：两次加载的时钟与轮询时间戳不同，截图必然有像素差异；实际比对的是 `#app` 的 `innerText` 与 14 根柱高数组，结果 `TEXT IDENTICAL`、柱高 `[45,0,46,0,127,0,42,0,85,0,85,0,127,108]` 一致。后端 `server.js`（凭证解密、签到调用、余额聚合、快照留底）不在仓库内；数据层替换为脱敏快照（uid/名称/手机号/头像已替换，金额保留真实量级），并跳过访问码门。双击 `index.html` 即可运行。

## 可复用模式

| 模式 | 实现原则 | 禁止 |
| --- | --- | --- |
| FMV-WEB-SHARED-FLIGHT-001 | 代理 `position:fixed`，但每帧重测起终点中点；起点字号按行高比例给初始 `scale` | 只测一次坐标；用 fade-out→fade-in 冒充共享元素 |
| FMV-WEB-CROSSFLIGHT-001 | 先置新项状态再收旧项，同帧启动；补滚预算减掉 `shiftUp` | 先瞬收再展开；先收旧再开新（丢 `openUid`） |
| FMV-DISCLOSURE-CASCADE-001 | 真实像素高度抽屉 + 子项正序进 / 倒序出，错峰有总预算上限 | 用 `max-height` 猜高度；子项与抽屉同曲线同节奏 |
| FMV-DISCLOSURE-TODO-001 | 8×8 双边框 chevron，绕中心 420ms 转 180°，收起开始即回位 | 字符箭头、两种字符互换 |
| FMV-WEB-LIQUID-COLUMN-001 | 柱高由脚本设定，涨的过程加 `.lq` 圆顶液面 + 波光，落定后移除 → 回到圆角矩形 | 定格态保留圆顶；每次轮询都重放液态 |
| 布局（页面范式） | `fitChart()` 迭代测量剩余高度，先给图表（64→150px）再给行内边距（25→34px），溢出回吐 | 用 `space-between` 均分空白；固定高度写死机型 |

## 精确参数

- 展开 620ms / 收起 430ms（飞行比抽屉晚 30ms）；抽屉曲线展开 `(.18,.82,.22,1)`、收起 `(.38,0,.44,1)`。
- 飞行：临界阻尼 c=6.4 的 `1-(1+cp)e^{-cp}` 归一化；**单调减速不越位**，不加正弦弧线。
- 级联：展开正序（错峰 180ms 预算 / 单项上限 42ms），收起倒序（120 / 32ms）。
- 补滚：340ms easeOutCubic，逐帧按当前 `scrollHeight` 夹取；判定线为视口底部 78px。
- 液柱：高度 840ms `cubic-bezier(.2,.86,.26,1)`，列间错峰 16ms；`.lq` 圆顶 `50% 50% 2px 2px / 11px 11px 2px 2px`，落定后 90ms 移除，圆角用 420ms 收回 4px。
- 数字滚动：520ms easeOutCubic，差值 <0.005 直接落位（避免 30s 静默轮询每次都跳一次）。

## 数据口径（原件里可读的真实经验）

- **收入**可逐笔读到：额度包列表每条带 `grantReason` / `CreateTime`，按天聚合即"今天这 300 是怎么来的"。
- **消耗**没有逐笔接口，只能用「同一天内余额每次下降累加」推算；页面明确标注"消耗为余额差推算"，不伪装成账单。
- **额度包用尽后会从上游列表消失**，历史会倒退。服务端把见过的每日收支按天写入 `state.json` 留底，取值 `max(上游, 留底)`，历史不再回退。
- 这三个口径凡有改动，必须同步更新图例与说明文字，否则图表会撒谎。

## 如何复用

转场部分可直接引模块（原件里的 `motion.js` 是同一套逻辑的未抽象版本，两者可对照阅读）：

```js
import { createCrossSwitcher } from '../../packages/web/fmv-crossflight.mjs';

const switcher = createCrossSwitcher({
  items: () => [...list.querySelectorAll('.item')],
  detail: el => el.querySelector('.detail'),
  rows: el => [...el.querySelectorAll('.detail-in > *')],
  channels: el => [
    { src: el.querySelector('.bal'), dst: el.querySelector('.d-bal') },
    { src: el.querySelector('.n'),   dst: el.querySelector('.t-streak') }
  ],
  foldMs: 430,
  unfoldMs: 620
});
```

宿主只需保证：`.row` 是点击目标、`.detail` 是 `height:0;overflow:hidden` 的抽屉、`.detail-in` 的直接子元素参与级联、容器用 `data-expanded` 表示状态。模块自己维护 `open / closing / anim` 三个类名。

运行示例（ES Module 需 HTTP）：

1. 仓库根目录 `python -m http.server 8000`
2. 打开 `http://localhost:8000/examples/crossflight-switch/`
3. 需要看真实业务页面（含 7 天双柱、液柱、自适应铺满）→ `http://localhost:8000/examples/checkin-panel-motion/`（同样支持双击直接打开，无需 server）

## 验收闸门

1. 展开：起飞点等于列表数字位置、落点等于详情大字位置，全程只有一份可见数字。
2. 切换：150ms 处两卡同时在中间高度（实测 189 / 219px），飞行体 6 个；结束恰好一项展开。
3. 动画中滚屏 ±70px、快速连点 A→B→C→A、飞行中反向：飞行体相对两端连线垂距 ≤7px，结束 0 残留代理、0 隐藏落点。
4. 360/390/430px 各测：`scrollHeight == innerHeight`（无溢出）、无横向滚动。
5. Reduced Motion：直接落位，内容可见，`aria-expanded` 正确，键盘仍可展开。
6. 点击后无残留矩形阴影框；chevron 是几何图形，不是字符。

## 与 App 分支的关系

Web 与 App 共用 Motion DNA、状态语义与验收方式。本案例的 Rect 逐帧重测、双轨时间线、`shiftUp` 预算在原生端同样成立，但必须用平台自己的测量与动画 API 重写；`Web Animations API`、CSS 过渡、`getBoundingClientRect` 的结果不能作为 Compose/View 已适配的证据。

**状态：** Web 原件 + 模块 + 案例可复现，浏览器实测通过（本地与线上）；原生移植规范已具备，未做真机验收，不标 verified。
