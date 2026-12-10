# 主题、设置页与弹层

下列设置页已在独立 Desktop JVM 工程中使用 `0.9.5-rc06` 的发布构件编译通过。Android、iOS 和实际交互效果仍需在消费项目中验证。示例使用 `miuix-ui`、`miuix-preference` 和 Compose runtime / foundation。 [版本与来源](sources.md)

## 一个可交互的设置页

设置值由外部传入，方便连接现有 ViewModel / 持久化层。仅把临时弹窗状态保存在页面中。

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun SettingsPage(
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    mode: ColorSchemeMode = ColorSchemeMode.System,
) {
    val controller = remember(mode) { ThemeController(mode) }
    var aboutVisible by rememberSaveable { mutableStateOf(false) }

    MiuixTheme(controller = controller) {
        Scaffold(topBar = { SmallTopAppBar(title = "设置") }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                SwitchPreference(
                    title = "消息通知",
                    summary = "允许应用显示消息提醒",
                    checked = notificationsEnabled,
                    onCheckedChange = onNotificationsChange,
                )
                TextButton(text = "关于", onClick = { aboutVisible = true })
            }
            OverlayDialog(
                show = aboutVisible,
                title = "关于应用",
                onDismissRequest = { aboutVisible = false },
            ) {
                Text("使用 Miuix 构建的设置界面")
                TextButton(text = "关闭", onClick = { aboutVisible = false })
            }
        }
    }
}
```

已有应用级 `MiuixTheme` 时，通常复用它，把页面内容提取为主题内部的 Composable，不逐页新建主题控制器。系统通知权限仍由业务逻辑处理，这个开关只示范状态回调。

## 主题选择与更新

- `ColorSchemeMode.System` 跟随系统；`Light` / `Dark` 固定明暗；`MonetSystem` / `MonetLight` / `MonetDark` 启用动态配色。
- Monet 的 `keyColor` 可指定种子颜色；为空时走平台动态颜色实现。不要向非 Android 平台承诺 Android 壁纸取色行为。
- RC 5 让 Android 系统调色板与自定义种子色共用同一套 Miuix 色彩角色，同时调整 `surfaceContainerHigh`、底部弹层与部分控件的默认颜色。既有定制颜色不要机械替换，分别回归两种取色来源的明暗对比。
- 当前源码中 `ThemeController` 的配置属性是只读 `val`。用户切换模式或种子色时，用 `remember(mode, keyColor, ...) { ThemeController(...) }` 包含相关输入；不要写 `controller.colorSchemeMode = ...`，也不要无 key 地 remember 后期待输入自动刷新。
- 使用 `MiuixTheme.colorScheme` 和 `MiuixTheme.textStyles`。自定义配色可由 `ThemeController(lightColors = ..., darkColors = ...)` 提供，或使用 `MiuixTheme(colors = ...)` 重载；直接 colors 重载的 `colorSchemeMode` 为 null。
- Material 3 的 `MaterialTheme.colorScheme` 与 Miuix 的 `Colors` 不是可互换类型。逐项选择实际存在的颜色角色，不套用另一库的 token 名称。

## 组件选择

| 场景 | 起点 | 注意 |
| --- | --- | --- |
| 文本、按钮、卡片、输入框 | `basic.Text` / `TextButton` / `Card` / `TextField` | 不照搬 Material 的参数；例如 Miuix `TextButton` 可直接传 `text` |
| 设置页开关 | `preference.SwitchPreference` | `checked` 与 `onCheckedChange` 由调用方传入 |
| 设置页导航 / 单选 / 滑块 | `ArrowPreference` / `RadioButtonPreference` / `SliderPreference` | 在目标版本文档中确认参数与包 |
| 大标题 / 固定小标题 | `TopAppBar` / `SmallTopAppBar` | 只有需要折叠联动时接 scroll behavior |
| 页面内弹窗 | `overlay.OverlayDialog` | 需要 Miuix Scaffold 的弹层宿主 |
| 窗口级弹窗 | `window.WindowDialog` | 无需 Scaffold；它不等同于 Desktop 专用 `miuix-window` 模块 |

## 弹层生命周期

- `OverlayDialog(show = ...)` 的 `show` 在当前快照是 `Boolean`，不是 `MutableState<Boolean>`。从旧版本迁移时核对签名。
- 保持弹层 Composable 存在，用 `show` 驱动显隐，避免外层 `if (show)` 提前移除它而截断关闭动画。
- 在 `onDismissRequest` 中更新状态；只在确实需要关闭动画结束后执行工作时使用 `onDismissFinished`，该回调在关闭取消时不会执行。
- 嵌套或并列的 Miuix Scaffold 各自管理弹层状态。`renderInRootScaffold` 决定相关 Overlay 是否在最外层展示；局部覆盖需求应核对该选项，避免随意新建全局 host。
- `WindowDialog` 基于平台窗口显示，检查目标平台、焦点、输入法和返回行为，不能仅因省掉 Scaffold 就无条件替换所有 Overlay。

来源：[主题](https://compose-miuix-ui.github.io/miuix/zh_CN/guide/theme)、[Scaffold](https://compose-miuix-ui.github.io/miuix/zh_CN/components/basic/scaffold)、[SwitchPreference](https://compose-miuix-ui.github.io/miuix/zh_CN/components/extended/switchpreference)、[OverlayDialog](https://compose-miuix-ui.github.io/miuix/zh_CN/components/basic/overlaydialog)、[WindowDialog](https://compose-miuix-ui.github.io/miuix/zh_CN/components/basic/windowdialog)。

### Beta 04 显隐动效

`DialogMotion` 和 `SheetMotion` 位于 `top.yukonga.miuix.kmp.layout`。

- `OverlayDialog` 和 `WindowDialog` 接受 `motion = DialogMotion.Default` 或 `DialogMotion.Glass`。`GlassDialog` 内置玻璃预设。
- `OverlayBottomSheet` 和 `WindowBottomSheet` 接受 `motion = SheetMotion.Default` 或 `SheetMotion.Glass`，影响进入、退出及拖动回弹。`GlassBottomSheet` 内置玻璃预设。RC 2 默认关闭渐进模糊。传 `progressiveBlur = true` 时，标题覆盖主体，需使用内容 lambda 接收的 `innerPadding`，例如传给 `LazyColumn(contentPadding = innerPadding)`。用 `headerBottomContent` 固定标题下的操作或标签。外部控制滚动时可传以像素为单位的 `scrollOffset`，省略时跟踪嵌套滚动。 [GlassBottomSheet](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/components/glass/glassbottomsheet.md)
- 为已有 Overlay 添加玻璃时，可保留其状态和宿主，给 `surface` 传 `glassDialogSurface(backdrop = ...)` 或 `glassBottomSheetSurface(backdrop = ...)`，并选择对应的 `Glass` 动效。背景采样需要排除弹层宿主与遮罩。

动效参数见上游组件文档。 [OverlayDialog](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/components/basic/overlaydialog.md#dialogmotion) · [OverlayBottomSheet](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/components/basic/overlaybottomsheet.md#sheetmotion)

## 可滚动玻璃标签栏

RC 2 的 `top.yukonga.miuix.kmp.glass.GlassScrollableTabRow` 适合长标签和窄容器。把标签和选中状态交给调用方管理，保证列表非空时索引落在有效范围。

```kotlin
GlassScrollableTabRow(
    tabs = sectionTitles,
    selectedIndex = selectedSection,
    onSelect = onSectionSelected,
    backdrop = backdrop,
)
```

`minTabWidth`（默认 `GlassTabRowDefaults.MinTabWidth`）限制单个胶囊的最小宽度。等宽标签用 `GlassTabRow`。已有采样背景的顶栏或抽屉标题可在 `bottomContent` 或 `headerBottomContent` 放标签栏，复用标题区域的背景。RC 6 修复了可滚动标签栏两端阴影被裁切的问题。 [玻璃标签栏文档](https://github.com/compose-miuix-ui/miuix/blob/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/docs/zh_CN/components/glass/glasstabrow.md)
