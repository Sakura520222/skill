# 按需进阶

以下描述来自 [固定发布快照](sources.md)，按任务选择相关小节并核对项目版本。

## 大标题与滚动

`TopAppBar` 与滚动容器共享一个 `MiuixScrollBehavior()`；将其传给标题栏的 `scrollBehavior`，再把 `scrollBehavior.nestedScrollConnection` 连接到滚动容器的 `Modifier.nestedScroll(...)`。只创建行为而不绑定内容不会产生联动。

使用 `LazyColumn(contentPadding = paddingValues)` 等方式处理 Scaffold 内容边距；根据是否需要滚动内容穿过透明顶栏决定 padding 放在内容还是容器上。不要同时重复应用同一 Insets。若另用官方 `overScrollVertical()`，官方示例要求它位于 nested scroll 绑定之前；同时核对所用版本的默认 overscroll，避免重复效果。

列表可向 `GlassTopAppBar` 传 `isContentScrolled = listState.canScrollBackward` 和共享的 `scrollBehavior`。负向越界也会触发玻璃材质与背景。需要显式越界联动时，将 `overScrollVertical(onOffsetChanged = ...)` 放在 `nestedScroll` 之前，由回调写入 `scrollBehavior.state.overscrollOffset`，`contentOffset` 记录实际滚动。列表已绑定该行为时，外层 `PullToRefresh` 无需再绑定。

迁移较早的 Glass 示例时，将 `largeTitleBlurRadius` 改为 `titleBlurRadius`。当前 `GlassTopAppBar` 通过滚动行为和 `isContentScrolled` 获取滚动状态，`visualContentOffset` 仍可用于 `GlassTopAppBarDefaults.collapseRamp`。

RC 2 的 `GlassTopAppBar` 开启 `progressiveBlur` 时，渐进模糊会覆盖非空的 `bottomContent`，并随插槽高度和标题折叠变化。模糊半径默认 `32.dp`，背景带默认向下延伸 `10.dp`。 [TopAppBar](https://compose-miuix-ui.github.io/miuix/zh_CN/components/basic/topappbar) · [GlassTopAppBar](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/components/glass/glasstopappbar.md) · [越界回弹](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/guide/utils.md)

`0.9.5-beta02` 起可给滚动容器加 `Modifier.verticalScrollBar(state = listState, topAppBarScrollBehavior = scrollBehavior)`，确保拖动滚动条时也联动顶栏。横向容器用 `Modifier.horizontalScrollBar(state = ...)`。迁移旧适配器时，使用接受 `ScrollableState` 的 `rememberScrollBarAdapter`。 [滚动条源码](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/miuix-ui/src/commonMain/kotlin/top/yukonga/miuix/kmp/basic/ScrollBar.kt)

## 图标

RC 3 使用 `miuix-icons-symbol`。从 `top.yukonga.miuix.kmp.icon.symbol` 导入所选图标的扩展属性。`Symbol` 接受 `150f..700f` 的连续字重，也可用 `SymbolWeights` 的命名预设。

```kotlin
import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights

@Composable
fun SearchSymbol() {
    Symbol(MiuixIcons.Symbol.Search, contentDescription = "搜索", weight = SymbolWeights.Medium)
}
```

接入只收 `Painter` 的 API 时，用 `rememberSymbolPainter(MiuixIcons.Symbol.Search, weight = 420f)`。需要 `ImageVector` 时调用 `MiuixIcons.Symbol.Search.toImageVector(weight = SymbolWeights.Regular)`。两个函数都从 `top.yukonga.miuix.kmp.symbol` 导入。交互图标提供有意义的 `contentDescription`，装饰图标可传 `null`。 [RC 3 图标系统](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/guide/icons.md)

RC 5 移除了重复的 `AddWithCircleBottom`，圆圈加号使用 `AddCircle` 并更新 import。官方图标页已改为可按名称或别名搜索的交互式浏览器，支持字重预览和复制导入；图标名仍须按项目实际依赖核对。

## 导航

RC 6 统一 `NavigationBar`、`FloatingNavigationBar` 及 Glass 版本的底部 Insets。默认保留完整的系统安全区，固定底栏在底部 inset 较大时降低导航项高度。只有父级已处理底栏所需的 Insets 时才关闭组件的 `defaultWindowInsetsPadding`。列表继续使用 Scaffold 提供的内容 padding，避免叠加系统底部边距。 [普通底栏源码](https://github.com/compose-miuix-ui/miuix/blob/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/miuix-ui/src/commonMain/kotlin/top/yukonga/miuix/kmp/basic/NavigationBar.kt) · [玻璃底栏源码](https://github.com/compose-miuix-ui/miuix/blob/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/miuix-glass/src/commonMain/kotlin/top/yukonga/miuix/kmp/glass/GlassNavigationBar.kt)

使用 Miuix 组件并不要求引入 `miuix-nav`。保留现有 Navigation / Decompose / 自建路由，除非用户需要 Miuix 导航或特定转场能力。

本次快照的 `miuix-nav` 是独立导航运行时，不是 `androidx.navigation3` 包的别名。选择它时：

- 路由实现 `top.yukonga.miuix.kmp.nav.core.NavKey`，使用可序列化的路由层级；按项目方式启用 Kotlin serialization 插件与依赖。
- 显式指定超类型，如 `rememberNavBackStack<Route>(Route.Home)`；只用具体 Home 类型推断可能导致整个路由层级的序列化不正确。
- 使用同包的 `NavDisplay` 和其 `entry<RouteType>` DSL。不要混入另一导航库的同名类型。
- 返回动作明确处理根路由策略；UI 自定义返回按钮不应随意弹空根栈。验证配置变更、恢复、重复 push/pop、返回取消和确认。
- 本次快照页面内 swipe dismiss 默认为关闭，预设转场也不自动开启。需要时按路由配置 `NavSwipeDirection`；它表示物理屏幕方向，不自动随 RTL 镜像。系统返回与页面内滑动是不同输入来源，分别验证。

复杂转场、导航栏状态同步、生命周期 / ViewModel 作用域等按目标版本查官方导航页及 `miuix-nav` 源码，不复制旧版 Navigation3 集成教程。

### 从卡片展开到路由

`0.9.5-beta04` 起，在 `NavDisplay` 或对应 `entry` 上使用 `NavTransitions.Expansion`。在同一窗口内，将来源组件的 `Modifier.navTransitionSource(destination, containerColor = ...)` 绑定到将要压入栈的路由实例。两项 API 均在 `top.yukonga.miuix.kmp.nav.transition`。

- 将来源 modifier 放在外边距之后、背景和裁剪之前，并按实际卡片传入不透明颜色及轮廓。目标页面用一致的不透明背景，可通过 `NavTransitions.expansion(containerColor = ...)` 指定容器色。
- 来源无法捕获或没有不透明容器色时，打开页面回退到 `MiuixDefault`。已展开的页面返回时，来源需仍有可见区域才能缩回。来源可能重建时，为同一目标的各个入口分别传稳定的 `sourceKey`。
- RC 3 在主题切换后会更新展开转场的来源色。使用主题色的页面可验证展开后切换主题、再返回来源卡片的过渡。

来源：[导航指南](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/guide/miuix-nav.md)。

## 模糊与玻璃

Android 实际玻璃和纹理模糊需要 API 33。Glass 在较低版本提供纯色回退，传递依赖 Blur 仍触发 API 33 的清单合并检查。使用低版本回退前按 [接入指南](setup.md) 处理构件约束。

在支持模糊的设备上，将背景捕获区域与效果组件作为同级节点。下例用纯色填充采样缓冲区的透明区域，父容器也绘制同色背景。

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SampledPanel(
    background: @Composable BoxScope.() -> Unit,
    panel: @Composable BoxScope.() -> Unit,
) {
    val surface = MiuixTheme.colorScheme.surface
    val backdrop = rememberLayerBackdrop(backgroundColor = surface)

    Box(Modifier.fillMaxSize().background(surface)) {
        Box(Modifier.matchParentSize().layerBackdrop(backdrop), content = background)
        Box(
            Modifier.align(Alignment.Center).size(160.dp)
                .textureBlur(backdrop = backdrop, shape = RoundedCornerShape(20.dp)),
            content = panel,
        )
    }
}
```

RC 6 移除了 `onDraw` 参数和原有尾随 lambda 的用法。仅需在采样层绘制底图时传命名参数 `onDrawUnderlay = { ... }`。需要让自定义背景同时可见时，在捕获区域内用 `Canvas` 或 `drawBehind` 绘制，例如替换上例的 `background` 插槽内容。采样不会自动包含父级背景；RC 6 还会跳过由祖先捕获或正在录制的采样源。 [模糊指南](https://github.com/compose-miuix-ui/miuix/blob/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/docs/zh_CN/guide/blur.md)

Beta 将 `GlassStyle`、`GlassMaterial`、`GlassShape` 等定义放在 `top.yukonga.miuix.kmp.material`。`Modifier.glassPanel` 在 `fallback = null` 时只裁剪回退表面。需要纯色时显式传入填充；为 Overlay 的 `surface` 插槽提供玻璃表面时，可用 `glassSurface(backdrop, visuals)`，它从 `visuals.containerColor` 取回退色。

宽屏玻璃侧栏可用 `GlassNavigationRail`。父容器已处理安全区时，传 `defaultWindowInsetsPadding = false`。展开动画中可在布局阶段读取 `railState.progress` 给内容让出空间，同时保持采样背景铺满。工具栏和主操作分别见 `GlassFloatingToolbar` 与 `GlassFloatingActionButton`。这些组件属于 `top.yukonga.miuix.kmp.glass`。

`GlassTextField` 支持 `TextFieldState` 和受控值重载，RC 6 文档示例使用状态式 API。`GlassSearchOverlay` 的标题模糊在列表稍作滚动后淡入，回到顶部后淡出；关闭时传 `blurEnabled = false`。 [输入框](https://github.com/compose-miuix-ui/miuix/blob/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/docs/zh_CN/components/glass/glasstextfield.md) · [搜索浮层](https://github.com/compose-miuix-ui/miuix/blob/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/docs/zh_CN/components/glass/glasssearchoverlay.md)

`0.9.5-beta04` 新增 `GlassCard`。把它放在 `GlassDialog` 或 `GlassBottomSheet` 等玻璃表面内部用于内容分组。玻璃表面持有 `backdrop`，卡片只绘制半透明填充，可用 `GlassCardDefaults.colors()` 调整颜色。 [GlassCard](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/components/glass/glasscard.md)

`GlassPopup`、`GlassTransformPopup` 和 `GlassIconDropdownMenu` 可用 `horizontalAlignment` 控制相对锚点的水平对齐，默认 `Alignment.End`。`GlassPopup` 在 `BoxScope` 内调用，`anchorBounds` 使用触发控件的窗口坐标，例如 `boundsInWindow()`。RC 2 会将弹窗和 Tooltip 限制在窗口安全区。 [GlassPopup](https://github.com/compose-miuix-ui/miuix/blob/02da384033196e9e26cf1e2c663634e848383c5a/docs/zh_CN/components/glass/glasspopup.md) · [RC 2 发布说明](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc02)

RC 3 将渐进模糊裁剪到可见范围，并回收离屏的背景效果分块。按实际滚动表现调整渐进模糊面积和层数。`BlurDefaults.MaxBlurRadius` 是 `100f`（dp）。各接口参数仍要区分 `Dp` 与像素。 [RC 3 发布说明](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc03)

RC 4 修正背景模糊的采样边界与残留内边距，并让玻璃着色器与裁剪后的背景纹理对齐；浅色和深色背景的按压、悬停、焦点反馈强度分别取默认值。排查旧版本的模糊偏移或反馈观感问题时，先对齐该版本再观察。 [RC 4 发布说明](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc04)

来源：[模糊、玻璃与材质指南](https://github.com/compose-miuix-ui/miuix/tree/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/docs/zh_CN/guide) · [Glass 组件](https://github.com/compose-miuix-ui/miuix/tree/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/docs/zh_CN/components/glass)。

RC 5 的 `GlassTopAppBarDefaults.buttonFill()` 统一使用 `surfaceContainerHigh`；在不支持背景模糊的浅色或动态配色场景中，`GlassBottomSheet` 内的 `GlassCard` 会用不透明背景。RC 6 的玻璃对话框按钮和菜单操作项使用平滑圆角。

RC 6 恢复了 Pager 的无障碍翻页动作。若自定义越界效果有阴影需要越出边界，创建并复用 `MiuixOverscrollEffect(clipToBounds = false)`，传给支持 `overscrollEffect` 的滚动组件。默认仍裁剪。 [RC 6 发布说明](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc06) · [越界效果源码](https://github.com/compose-miuix-ui/miuix/blob/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e/miuix-ui/src/commonMain/kotlin/top/yukonga/miuix/kmp/utils/OverscrollFactory.kt)

## 连续圆角

`squircleBackground` 只填充，`squircleClip` 只裁剪，`squircleSurface` 组合填充与裁剪。按需要选择，不为同一表面叠加不必要的离屏裁剪层。

本次快照基于 shader 的圆角 modifier 在低于 Android API 33 时自动回退普通圆角。单独使用 Squircle 时无需引入 Blur。Path API 与 shader API 的能力也不同，具体版本中查对应实现。RTL 逻辑圆角使用 start/end；需要固定物理角时查 `absoluteSquircle*`。

来源：[平滑圆角](https://compose-miuix-ui.github.io/miuix/zh_CN/guide/squircle)。
