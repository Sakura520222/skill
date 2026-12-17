# 迁移与排障

## 从 Miuix 或 COUI 1.x 迁移

先盘点模块、导入、主题 token、Overlay 宿主、图标、导航与平台最低版本。按模块调整 Gradle 坐标及 Kotlin 包，例如 Miuix 的 `top.yukonga.miuix.kmp` 与旧 COUI 项目的历史导入需要映射到目标版本的 `io.github.suqi8.coui.kmp`。完成主题和宿主接线后，再按组件的实际签名迁移调用。 [从 Miuix 迁移](https://suqi8.github.io/coui/zh_CN/guide/migration)

- **1.x 到 2.x**。主题槽重新命名且部分同名槽含义改变。旧 `onBackground` 映射为 `labelPrimary`，旧页面背景色 `surface` 对应 `backgroundWithCard`，旧面板色 `background` 在对话框、菜单和底部面板中对应新的 `surface`，其他位置按用途选 `backgroundElevated`。旧 `textStyles.main` 用 `bodyXL`。逐处检查亮暗主题并使用命名参数构建自定义色板。
- **Tooltip、TabRow 与行分隔线**。旧 Tooltip 家族改为 `TooltipBox` 配合 `Tooltip`、`IconTooltip` 或 `ImageTooltip`。`TabRow` 是滑动标签栏，分段样式继续用 `TabRowWithContour`。`CardListGroup` 默认绘制行分隔线，清理迁移后重复的分隔线。
- **2.0 到 2.1**。扩展图标把 `COUIIcons.Light.Settings` 等改成 `COUIIcons.Settings`，并更新扩展属性导入。导航轨颜色使用 `NavigationRailDefaults.itemColors()`；`FloatingAccessoryNavigationBar` 新增 `visible`，检查受影响的位置参数。弹层、按压反馈、标题栏和预测返回有行为变化，升级后在目标设备验证。 [升级指南](https://suqi8.github.io/coui/zh_CN/guide/upgrading) · [2.1.0 发布说明](https://github.com/suqi8/coui/releases/tag/v2.1.0)
- **2.1 到 2.3**。`2.2.0` 无 API 删除但视觉随 ColorOS 17 校准：Android 文本改用系统字体，深色面板用 `DarkStyle` 抬升，悬浮元素阴影改按 libhwui 方式绘制且外扩更远（浮动内容周围留出空间），Chip 家族短暂获得 `materialEffect` 参数，`FloatingNavigationBar` 位于系统导航栏上方 8dp。`2.3.0` 移除 Chip、`SuggestionChip`、`IconChip`、`ChipGroup` 的 `materialEffect`（`ChipTab` 保留材质）；新增 `LocalPanelMaterialBlur`、`rememberLayerBackdrop(backgroundColor)`、`TopAppBarGlow(scrollOffsetPx)` 与 `LocalMaterialPageColor`。升级后核对芯片外观、深色页面亮度与页面模糊效果。 [2.2.0 发布说明](https://github.com/suqi8/coui/releases/tag/v2.2.0) · [2.3.0 发布说明](https://github.com/suqi8/coui/releases/tag/v2.3.0)

## 从症状定位

| 症状 | 检查 |
| --- | --- |
| API 或构件找不到 | 确认当前解析的 COUI 版本和平台变体，检查是否误导入了 Material / Miuix 或使用了默认分支中尚未发布的 API。 |
| Android 合并 Manifest 失败 | 检查实际运行时依赖和 AAR 声明，尤其是意外引入了最低 API 33 的 Blur。 |
| 弹层无法打开或滚动后消失 | 检查对应的 COUI host、`show` 回调与弹层组合位置。页面级弹层移到懒加载项外。 |
| 菜单浮现在错误位置 | 检查弹层和触发控件是否位于同一个独立锚点容器中。 |
| 深色模式不生效 | 检查 app 状态是否更新、`remember` 的 key 是否遗漏模式，以及当前控件读取的是哪个主题。 |
| 模糊不可见、只在首页有效 | 检查当前页是否录制了背景、提供者作用域、着色器能力和回退色。 |
