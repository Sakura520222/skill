# 组件与布局

下列组件名以 AndroidX Compose Material 3 `1.5.0` 的已发布签名为准。迁移时同时检查所用重载。

| 任务 | API 和接线 |
| --- | --- |
| 主操作和按压形状 | `Button(shapes = ButtonDefaults.shapes(), …)`；与操作优先级配合选 filled、tonal 或 outlined。用组件自己的点击反馈。 |
| 持续可见的开关、互斥选项、附加菜单 | 分别用 `ToggleButton` 或 `Switch`、`SingleChoiceSegmentedButtonRow`、`SplitButtonLayout`。互斥选项由调用方持有选中值；分裂按钮的主操作与菜单触发各有可访问名称。 |
| 紧邻操作、空间不足 | `ButtonGroup` 或 `HorizontalFloatingToolbar`。把高频操作放入可见区域，验证窄屏、长文本与溢出触发。 |
| 设置行、卡片分组 | 根据语义选择 `ListItem`、`SegmentedListItem` 的展示、点击、`selected` 或 `checked` 重载。用 `ListItemDefaults.segmentedShapes(index, count)` 计算分组形状，按可见行顺序传入位置。 |
| 加载与进度 | `LinearWavyProgressIndicator`、`CircularWavyProgressIndicator` 支持确定和不定进度。已知进度用 `progress = { fraction }` 并提供 0 到 1 的比例。形变加载可选 `LoadingIndicator` / `ContainedLoadingIndicator`，这些在 `1.5.0` 需 Expressive opt-in。 |
| 可折叠标题 | `MediumFlexibleTopAppBar` 或 `TwoRowsTopAppBar`。同一个 `TopAppBarScrollBehavior` 接到 app bar 和滚动内容的 `Modifier.nestedScroll` 祖先。 |
| 搜索 | `SearchBarState` 与 slot-based 搜索组件共享展开状态；紧凑窗口可用 `ExpandedFullScreenContainedSearchBar`，较宽时可用 `ExpandedDockedSearchBarWithGap`。`AppBarWithSearch` 在 `1.5.0` 仍需 `ExperimentalMaterial3Api`。调用方分开维护查询文本、结果与展开状态。 |
| 模态与非模态面板 | 模态场景用 `ModalBottomSheet`，静态非模态底部表面用 `BottomSheet`。两者在 `1.5.0` 需 `ExperimentalMaterial3Api`。显示状态由页面持有，程序关闭时等待 `hide()` 完成后再移除模态内容。 |

发布说明里的波浪进度条标题使用了另一种词序，源码和构件签名是 `LinearWavyProgressIndicator` 与 `CircularWavyProgressIndicator`。 [发布说明](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0) · [固定来源](sources.md)

## 大屏、Edge-to-edge 与可访问性

- 根据窗口大小和折叠姿态选择导航。已有导航宿主时，只改变导航栏或轨道的显示方式；让 selected 状态来自实际目的地。考虑使用 `NavigationSuiteScaffold` 自动切换窗口级导航 UI。内联筛选与页面导航分别建模。 [自适应导航](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation)
- 用 `Scaffold` 的 `innerPadding` 为正文保留标题栏、导航及系统栏空间。普通滚动容器可先 `padding(innerPadding)` 再 `consumeWindowInsets(innerPadding)`。懒加载列表可传 `contentPadding = innerPadding`，并根据子级需求消费对应 Insets。按输入区域的遮挡情况处理 IME。 [窗口 Insets](https://developer.android.com/develop/ui/compose/system/insets-ui)
- 保留 Material 的触点尺寸、选中/禁用语义与键盘焦点反馈。给只有图标的操作提供本地化可访问名称。状态与进度避免只用颜色表达。 [Compose 可访问性](https://developer.android.com/develop/ui/compose/accessibility)
