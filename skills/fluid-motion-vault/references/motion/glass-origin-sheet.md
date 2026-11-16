# FMV-GLASS-ORIGIN-SHEET-001 · 从触发点生长的真玻璃输入面板

状态：extracted-beta · 来源 Lexi v1.9.0；Android 12+ RenderEffect 原生真模糊，真机动态体验待验证。

## 核心原则
不是普通 AlertDialog 忽然出现，也不只是仿照 Wenku8 的弹出动画。几何连续性、玻璃透光与背层真模糊必须三者同时成立。

1. 以用户点击按钮的真实屏幕坐标为原点，单个面板从约 0.13 缩放形态沿单调缓出曲线移动、生长到屏幕中央（约490ms），绝不过冲再弹回。关闭沿逆向缩回。
2. Android 12+/API31 对背后的主容器做 RenderEffect.createBlurEffect，前面的玻璃面板与输入文字必须保持清晰。面板有半透明绿白梯度、浅描边、顶部柔白高光、轻微 elevation，非纯白不透明矩形。Android 8–11 退化为半透明材质，不宣称有真实背后模糊。
3. 标题、描述、输入、按钮依次延迟约40ms显示，输入焦点和键盘稍后出现；关闭时先回收状态、隐藏键盘，并恢复背景 RenderEffect=null。输入失败保留原内容，提示简短有效。
4. 创建/取消这种重要操作保留短字标签和读屏语义，不能为了“图标优先”隐藏关键交互。触控目标不小于44dp。
5. 禁止黑幕/玻璃叠加后无法恢复背景、输入层残留及双击重复创建。背景 blur 只能施加在背层，面板绝不能被 blur。

## Android 原生实现
主实现：feature/lexi-cet6 分支 apps/lexi/app/src/main/java/com/c666249/lexi/GlassBookSheet.java。
新建/批量收词书统一使用 GlassBookSheet.show(activity, stage, anchor, shell, ...)。

适配：FMV-HERO-CONTINUITY-001（空间身份）、FMV-SCOPE-GLASS-CASCADE-001（级项逐联）、FMV-ICON-SEMANTIC-FIRST-001（动作语义）。

真机验收前保持 extracted-beta，重点检查 MagicOS 后景模糊、对话框输入法、提交/取消后模糊是否完全消失。