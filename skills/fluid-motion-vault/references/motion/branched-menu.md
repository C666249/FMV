# FMV-MENU-BRANCH-001 · 分支轨迹菜单（Branched Trace Menu）

**来源 / Source：** React Bits · Branched Menu  
**官方网址 / URL：** https://www.reactbits.dev/micro/branched-menu

## 效果（Effect）
这是一个把“层级关系”直接画出来的菜单。父级分组展开时，子项区域从 0 高度平滑展开；树干与分支线随区域出现。选择某个子项后，一条高亮路径沿树干、圆角弯头和横向分支绘制到当前项，同时左侧短 marker 会滑到当前所属分组的位置。

## 动效 DNA（Motion DNA）
- **结构先于装饰（Structure First）**：树干/分支的几何关系就是信息层级，不只是背景装饰。
- **展开连续性（Fold Continuity）**：分组使用高度/网格折叠展开，避免瞬间插入整块内容。
- **路径描绘（Path Draw）**：当前项的高亮线通过 `stroke-dashoffset` 从树干向目标分支连续绘制。
- **所属关系（Ownership）**：active marker 表示“当前选中项属于哪个父级分组”，并在分组间滑动。
- **圆角分支（Rounded Branch）**：分支转角使用圆弧而非硬折线，视觉更连续。

## 默认节奏（Timing）
- 路径绘制 `drawDuration ≈ 400ms`
- 分组折叠/展开 `foldDuration ≈ 300ms`
- marker 位移约 `220ms`

## 触发词（Trigger Phrases）
“分支菜单”“树状导航”“层级菜单”“目录展开有连接线”“选中路径沿树枝亮起来”“Branched Menu”“branch trace”“tree nav”。

## 适用 / Use When
- 设置/文档侧边栏有 2–3 层清晰分组。
- 用户需要快速看懂“这个子项属于哪个父级”。
- 当前选中项的路径关系比单纯背景高亮更重要。

## 不适用 / Avoid When
- 只有两个平级 Tab。
- 层级非常深且条目很多；此时更适合常规 Tree View。
- 高频切换且空间极窄的底部导航。

## 移动端（Mobile）
- 可用原生 `DisclosureGroup/Accordion + Canvas/SVG Path` 重现。
- iOS SwiftUI：`Path.trim` / `stroke` + `DisclosureGroup`。
- Android Compose：`Canvas.drawPath` + `animateFloatAsState/Animatable`。
- React Native：`react-native-svg` 的 path + Reanimated。
- 保留 44–48pt 以上触控行高，不能只依赖 hover。

## 可访问性（Accessibility）
- 父级使用 `aria-expanded` / 平台等价语义。
- 子项保留明确选中状态，不要只靠线条颜色表达。
- Reduced Motion 下取消路径“绘制过程”，直接显示最终路径即可。
