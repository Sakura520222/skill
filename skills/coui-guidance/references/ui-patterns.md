# 主题、设置页与弹层

## 主题

应用根节点用 `io.github.suqi8.coui.kmp.theme.COUITheme`。应用维护主题偏好时，用稳定的主题状态驱动控制器。

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController

@Composable
fun AppTheme(mode: ColorSchemeMode, content: @Composable () -> Unit) {
    val controller = remember(mode) { ThemeController(mode) }
    COUITheme(controller = controller, content = content)
}
```

系统、手动亮暗和 Monet 模式见 `ColorSchemeMode`。设置自定义 `keyColor` 时，把它和模式一同作为 `remember` 的 key。已有完整自定义色板时也可使用 `COUITheme(colors = …)`。深色页面的抬升风格由 `DarkStyle` 控制：`ThemeController(darkStyle = DarkStyle.Enhanced/Medium/Gentle)` 固定一种，传 `null` 跟随系统；Android 上文本经 `COUITheme.fontFamily` 使用系统字体，权重与 ColorOS 及主题商店字体一致。页面背景、卡片、面板与文字分别使用与用途匹配的 `COUITheme.colorScheme`、`COUITheme.textStyles`。例如设置页背景用 `backgroundWithCard`，浮层面板使用 `surface`，主要文字使用 `labelPrimary`。 [主题](https://suqi8.github.io/coui/zh_CN/guide/theme) · [颜色](https://suqi8.github.io/coui/zh_CN/guide/colors)

## 设置页

- `PreferenceCategory` 显示分组标题，`Card` 给分组提供表面与裁剪，`CardListGroup { item { … } }` 负责行位置和分隔线。ColorOS 风格的分组卡片通常由调用方留出外边距。长动态列表若拆成独立懒加载行，可用 `cardListPositionOf(index, count)` 为行传入位置。
- 开关使用 `SwitchPreference`，进入子页使用 `ArrowPreference`，单纯触发动作可用 `BasicComponent(onClick = …)`，少量互斥选项可用 `OverlayDropdownPreference`。把持久设置、选项 ID 和更新回调留在调用方，翻译文案时保持 ID 稳定。
- 同一个 `COUIScrollBehavior()` 传给 `TopAppBar(scrollBehavior = …)`，并把其 `nestedScrollConnection` 接到包含滚动内容的祖先。固定标题可用 `SmallTopAppBar`。消费 Scaffold 的 insets 后再处理子布局的键盘、底栏和安全区域。
- 需要 ColorOS 设置首页式的原地搜索时，用 `rememberTopAppBarSearchState` 和 `TopAppBar(searchState = …)` 联动 `TopAppBarSearchBar`。页面和结果列表分别接 `topAppBarSearchContent` 与 `topAppBarSearchResults`，退出搜索时保留原列表的滚动状态。 [顶栏文档](https://suqi8.github.io/coui/zh_CN/components/topappbar)

[设置页示例](../assets/NotificationSettings.kt) 可以放进使用 UI 与 Preference 的项目，在 `COUITheme` 下调用。调用方传入本地化文本、开关值与更新函数。示例包含可折叠标题、分组开关和可关闭的说明弹层。

## 弹层与锚点

- `OverlayDialog`、`OverlayListPopup`、`OverlayDropdownPreference` 等需要 COUI `Scaffold` 的 popup host。嵌套 Scaffold 默认可沿用根宿主。仅处理真正需要独立宿主的场景时再检查具体组件的 `renderInRootScaffold` 等参数。
- 页面级弹层放在 `Scaffold` 内容中并与列表并列。保留 `OverlayDialog(show = …)` 在组合中，让关闭状态驱动离场。背键、遮罩和按钮回调都应更新调用方的显示状态。使用 `DialogButtonBar` 在窄屏或长按钮文案时自动改为竖排。
- `OverlayListPopup` / `WindowListPopup` 与触发控件共用一个 `Box`，让弹窗相对按钮定位。放成带间距的 `Row` 的直接子级时，会改变该行的布局和菜单锚点。
- `Window*` 是窗口级变体。系统栏、焦点、输入法和返回行为要在目标平台运行确认。

[Scaffold](https://suqi8.github.io/coui/zh_CN/components/scaffold) · [OverlayDialog](https://suqi8.github.io/coui/zh_CN/components/overlaydialog) · [CardListGroup](https://suqi8.github.io/coui/zh_CN/components/cardlistgroup)
