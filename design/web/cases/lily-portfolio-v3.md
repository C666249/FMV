# FMV Real Case 003 · Lily Portfolio V3 · 多方向渐显与首页汇聚

## 来源与归属
- 原项目由黄轩豪与练欣怡（LXY / Lily）共同参与制作；作品集属于 Lily，FMV 归黄轩豪维护。此处仅归纳双方共同打磨的 UI 动效，不转移个人简历、肖像、截图、项目数据或原页面资产。
- [可体验的 V3](https://lily1788.github.io/dreamscape/portfolio/v3/)；[固定 commit 原版 motion.js](https://github.com/Lily1788/dreamscape/blob/2c0487a617a5a1ce0cdb50f81e9b8ea0eb9a21dc/portfolio/v3/motion.js)，[styles.css](https://github.com/Lily1788/dreamscape/blob/2c0487a617a5a1ce0cdb50f81e9b8ea0eb9a21dc/portfolio/v3/styles.css)。
- 用户认可 V3；抽离的独立 Web adapter 仍需独立浏览器/真机验收，不能标 verified。V1/V2 保留在源仓库。

## 四个新组件
| ID | Motion DNA | 作用 |
| --- | --- | --- |
| FMV-WEB-REVEAL-REPEAT-001 | 每元素计算实际 visualViewport；可见高度达到 min(元素高×18%,视口高×12%,72px) 才入场；离开视口外40px重新武装 | 长页移动端不会提前播放；支持返回重播，非图表一次性入场 |
| FMV-WEB-REVEAL-DIRECTION-001 | opacity 0→1，独立 translate→0，手机横18px/纵36px、PC横38px/纵54px；1150ms，文案1250ms；cubic-bezier(.21,.74,.25,1) | 上浮、左入、右入；不旋转、不缩放、不液态变形 |
| FMV-WEB-STAGGER-VISIBLE-001 | 按可见元素行列排序，同父容器错峰145ms，上限290ms；未进入可视区的卡片保持待触发 | 不从整章启动；区别于 Nexa 真高度抽屉逐联 |
| FMV-WEB-HERO-CONVERGE-001 | 标题左下、人像右上、5张卡分别左右/左下/右下/底部；手机横30px/纵38px、PC横52px/纵58px；顶部850ms、介绍1200ms、卡1150ms；首屏卡延迟350ms，后续110/130ms错峰，上限520ms | 多方向开场，保持实际视口触发，手机与PC共用语义 |

## 已有组件与布局规范
- FMV-WEB-PRESS-001 / FMV-WEB-FOCUS-001：原页面按压位移4px、scale(.975,.965)、105ms，释放380ms；去除触摸高亮，键盘保留可见焦点。沿用已有 ID，不重复创建。
- FMV-WEB-REVEAL-ONCE-001：图表仅首次可见入场，与此案例需要反复滑入重播不同。
- FMV-DISCLOSURE-CASCADE-001：展开抽屉，不能拿它替代网页入场调度。
- 背景章节衔接：前一章节淡色至当前章节的纵向渐变在17%高度完成；静态连续背景，不是新动画组件。
- 避免父/子双层变换；严禁整页液态拉伸、旋转回弹、缩放叠加；图片静态构图倾斜与入场动画是不同属性。
- 尊重 reduced-motion、键盘访问、布局变化；不重置业务数据。抽离实现使用显式 data-fmv-reveal 角色和 opt-in CSS，并提供清理函数。原 V3 不改动。

## 复用与验收
[模块](../../../packages/web/fmv-portfolio-motion.mjs) / [CSS](../../../packages/web/fmv-portfolio-motion.css) / [中性素材独立演示](../../../examples/portfolio-motion/index.html) / [单测](../../../tests/portfolio-motion.test.mjs)。
在仓库根目录运行 python -m http.server 8000 后打开 examples/portfolio-motion/。测试 360/390/430/1280/1440px；滚过长截图、依次出现三张底部卡片、反向返回、调整浏览器高度、减弱动画、Tab 聚焦。没有逐帧或真机测试结果前保持 Web module available。
