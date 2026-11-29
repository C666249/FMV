# FMV Real Case 003 — Lily Portfolio V3

共同创作：Lily（练欣怡 / LXY）与黄轩豪（C666249）。案例来源为 [V3 固定页面](https://lily1788.github.io/dreamscape/portfolio/v3/)；[固定版本 JS](https://github.com/Lily1788/dreamscape/blob/2c0487a617a5a1ce0cdb50f81e9b8ea0eb9a21dc/portfolio/v3/motion.js) 与 [CSS](https://github.com/Lily1788/dreamscape/blob/2c0487a617a5a1ce0cdb50f81e9b8ea0eb9a21dc/portfolio/v3/styles.css)。不复制个人照片、作品截图、简历内容或原站点，不改变来源网站历史版本。

## Motion DNA

| 编号 | 真实行为 |
| --- | --- |
| FMV-WEB-REVEAL-REPLAY-001 | 独立内容块实际可见高度达到 min(元素高×18%, 可视高×12%, 72px) 才触发；离开视口上下各 40px 后重置；visualViewport 优先，scroll/resize/rAF 合并，ResizeObserver 处理重排。 |
| FMV-WEB-REVEAL-DIRECTION-001 | opacity 0→1 与独立 translate 归零；移动端横向 18px / 上浮 36px，桌面 38px / 54px；介绍 1250ms、其它 1150ms；cubic-bezier(.21,.74,.25,1)。禁止液态形变、旋转和缩放。 |
| FMV-WEB-REVEAL-STAGGER-001 | 同一父容器中仅本帧已达可见阈值的项按阅读顺序错峰 145ms、封顶 290ms；未可见的项不计入队列。不是 Nexa 展开抽屉。 |
| FMV-WEB-HERO-CONVERGE-001 | 顶栏由上方入场 850ms；介绍左下、人物右上 1200ms，延迟 90/180ms；五卡左、右、左下、右下、正下 1150ms，移动/桌面横向 30/52px、纵向 38/58px；首批与介绍同屏时延迟 350ms，再以 110/130ms 错峰，额外延迟封顶 520ms。 |

复用既有 FMV-WEB-PRESS-001 / FMV-WEB-FOCUS-001：案例按压下沉 4px、scale(.975,.965)、105ms 进入、380ms 恢复；无蓝色触摸高亮，保留键盘 focus-visible。案例渐变章节衔接为静态版式（相邻背景在前 17% 纵向混合），不是新增动画编号。人物换姿、弹窗和展示截图不属于此次新增入场组件。

## 复用

[模块](../../../packages/web/fmv-portfolio-reveal.mjs) · [案例独立演示](../../../examples/portfolio-reveal/index.html)。模块是从 V3 行为提炼的 opt-in Web 实现，不是原站代码逐字镜像；显式传入叶子节点，data-fmv-direction=left/right/up，data-fmv-hero=header/intro/pet/diary/music/motion/dream/love；不依赖业务数据或 CDN。调用 mountPortfolioReveal(nodes)，卸载调用 dispose()。

## 验收

360/390/430px 与桌面 1280/1440px：长页下方未见卡片不提前开始；返回重播；相邻卡片错峰；首屏多方向汇聚；无横向溢出；无液态形变或父子叠加；键盘可见焦点与 prefers-reduced-motion；卸载恢复。纯逻辑单测纳入 tests，手机/PC 实际浏览器与帧率待验证，不能标 verified。该模块不代表 Native 已适配。
