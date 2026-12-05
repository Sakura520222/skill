# 主题与动效

## 主题接线

在应用根节点或需要迁移的功能区域使用 `MaterialExpressiveTheme`。首次引入时默认采用 `expressiveLightColorScheme()`、`MotionScheme.expressive()`、`Shapes()` 和 `Typography()`。深色、动态色与品牌色需要按应用策略传入。已位于 Expressive 主题内部时，嵌套主题可继承未覆盖的参数。

- 已有 Material 3 主题时，复用它的字体、配色和形状，从功能区域或根主题逐步启用 Expressive。在使用手动主题设置时，把模式作为状态传给根主题，避免为每个组件单独判断。
- `dynamicLightColorScheme(context)` / `dynamicDarkColorScheme(context)` 在 Android 12（API 31）及以上使用。按应用的动态配色偏好启用，为旧 Android 和关闭动态色的场景传入完整的亮暗配色。搭配 `primaryContainer` / `onPrimaryContainer` 等成对角色，检查亮暗和动态配色下的对比度。
- 使用 `MaterialTheme.typography` 的字阶。强调状态可使用 `titleLargeEmphasized`、`bodyMediumEmphasized` 等同一级别的强调样式。需要品牌字体时，在主题层配置 `Typography`，并验证回退字体、放大字体和长文案。
- 普通组件形状优先使用 `MaterialTheme.shapes` 和组件的 `Defaults`。构造自定义形状时，`MaterialShapes` 的预设是 `RoundedPolygon`，可用 `toShape()` 作为 Compose `Shape`。`1.5.0` 的这些预设与转换扩展需 `ExperimentalMaterial3ExpressiveApi`。 [Material 3 指南](https://developer.android.com/develop/ui/compose/designsystems/material3)

## 动效选择

`MotionScheme.expressive()` 和 `MotionScheme.standard()` 都可以传给主题。内置控件沿用组件主题及默认状态反馈。定制动画时，从 `MaterialTheme.motionScheme` 取得适合变化语义的 spec：

| 变化 | 选择 |
| --- | --- |
| 尺寸、形状、位置或缩放 | `defaultSpatialSpec<T>()`，根据交互选择同类的 fast 或 slow |
| 颜色、透明度等不改变布局的效果 | `defaultEffectsSpec<T>()`，根据交互选择同类的 fast 或 slow |

规格随实际动画值选择类型。交互状态应在动画中断、关闭动画及快速反复操作时保持一致。使用 Toast、Snackbar 或页面状态表达结果时，保留可读文本与相应语义。

## 示例

[ExpressiveSyncScreen.kt](../assets/ExpressiveSyncScreen.kt) 可放入使用 Material 3 `1.5.0` 的 Android Compose 项目。用 `ExpressiveAppTheme` 包裹页面，把本地化文案、同步状态和触发回调交给 `ExpressiveSyncScreen`。同步中传 `null` 显示不定进度，传 0 到 1 的比例显示确定进度。标题栏与列表共享滚动行为，按钮使用 Material 3 的按压形状。
