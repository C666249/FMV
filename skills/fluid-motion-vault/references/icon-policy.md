# FMV 强制图标规则 · Icon Geometry Contract (v3.2.1)

**优先级：P0 / MUST。** 本文件适用于 FMV 动效、App Forge 移植、所有新 UI 与示例代码，优先于旧 Demo / 旧设计模板。文字本身可正常使用符号，**禁止的是拿符号充当图标**。

## 绝对禁止（MUST NOT）

- Unicode 字符、Emoji、特殊符号、HTML 实体、字体字形作为导航／按钮／Disclosure／搜索／状态的功能图标。
- 通过 `Text('⌄')`、`<span>⌄</span>`、`element.textContent='⌄'`、CSS `content:'⌄'` 伪装图标；字符向下箭头、三角形、Unicode 图形或交换上/下字符均违规。
- 为省事把原版几何箭头改成系统字体中的“差不多”的字符；不能以「已存在旧案例」作为复用理由。

## 必须做（MUST）

1. 按原版设计规定重现**真实几何**：CSS border／SVG path／Canvas／CustomPainter／VectorDrawable／明确图标资源。
2. 原项目已有指定几何时，不用随意的系统 Icon 替换；只有外形、线宽、中心和落位实际等价时才能选现成 vector。
3. 图标视觉几何与触控区域分离，视觉可以是 8×8，按钮命中区通常至少约 44dp。提供正确 aria-label、aria-expanded 或平台 semantics。
4. 同一图标状态变化须保留 Object Identity，从**当前动画角度** Retarget，不替换不同的字符或两套字形。
5. 尊重 Reduced Motion：关闭多余弹性但仍绘制真实几何最终形态。

## Nexa 展开箭头的唯一默认实现

参照 [`FMV-DISCLOSURE-TODO-001`](motion/todo-disclosure-chevron.md)：**CSS 8×8px box，border-right/border-bottom 2px solid，中心旋转 45°→225°（180°），420ms cubic-bezier(.22,1.35,.36,1)**，原版内部笔画可作 Y 轴 ±2px 光学校正，按钮/容器本身不许偏移。和 [`FMV-DISCLOSURE-CASCADE-001`](motion/disclosure-cascade.md) 的 Measured Drawer + capped stagger 同时启动。

**如果图标是字符，即使箭头也能转 180°，仍判定不合格。** 如果只有字符可用，必须先画出两条线再交付。

## Agent / Code Review 门禁

- 搜索 `class="chevron"`、`Text('…')`、`.textContent`、`::before` 的字符图标使用；遇到一律修正为几何。
- 确认旋转轴为箭头自身中心，而非行中心/按钮左上角；多次快速点击、滚动、返回不会跳帧。
- 查验 8×8/2px/420ms/双边几何及 aria-expanded；不得只口头写「Nexa 风格」。
- 所有 FMV 示例也需遵守；新增检测脚本 `tests/validate_icon_policy.py` 在 CI 中拒绝字符箭头回归。

**范围**：技术讲解中的箭头符号与文档正文不是 UI 图标，不受禁令限制。
