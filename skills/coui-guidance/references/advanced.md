# 导航、图标与视觉效果

## 导航

已有应用可保留导航运行时并在目的地中使用 COUI 组件。需要 COUI 自带转场时，根据现有返回栈和 `NavKey` 选择模块：

- `coui-nav` 使用 `io.github.suqi8.coui.kmp.nav.core` 中的 `NavKey`、`rememberNavBackStack` 和 `NavDisplay`。可序列化的密封路由使用 `rememberNavBackStack<Route>(Route.Home)` 显式传父类型，否则可能只推断出首个目的地类型，导致保存其他目的地失败。自定义返回回调需保护根页面。 [coui-nav 文档](https://suqi8.github.io/coui/zh_CN/guide/coui-nav)
- `coui-navigation3-ui` 保留 AndroidX Navigation3 Runtime。它提供同包名 `androidx.navigation3.ui.NavDisplay`，可替换原版 Navigation3 UI。检查 Gradle 依赖图，避免同时解析两个 UI 实现导致重复类。 [发布源码中的模块依赖](https://github.com/suqi8/coui/blob/4b87ffbfca58a8d5faa3952a9c34304c3afc0bf5/coui-navigation3-ui/build.gradle.kts)

导航改动验证页面切换、快速连续入栈和出栈、根页面返回、恢复，以及目标平台支持的预测返回提交和取消。

## 图标和圆角

- COUI 内置图标与扩展图标都使用 `io.github.suqi8.coui.kmp.icon.COUIIcons`。使用扩展属性时显式导入，例如 `io.github.suqi8.coui.kmp.icon.extended.Settings` 对应 `COUIIcons.Settings`。`2.1.0` 的扩展图标统一为单权重。沿用组件推荐尺寸，并用可访问名称描述可操作图标。 [图标文档](https://suqi8.github.io/coui/zh_CN/guide/icons)
- 自定义形状时用 `coui-squircle` 确认目标版本的圆角 API。已有 `Card` 等组件会应用自己的形状，额外裁剪可能切掉阴影或按压反馈。 [平滑圆角](https://suqi8.github.io/coui/zh_CN/guide/squircle)

## 背景模糊

页面上的材质浮层要在正确的位置获得已录制的页面背景。用 `rememberLayerBackdrop` 创建背景采样对象，用 `Modifier.layerBackdrop` 记录页面内容，再让页栏或浮层通过 `couiMaterialBlur` 采样。采样层与记录层分开，避免控件采样自身；`2.3.0` 起 `rememberLayerBackdrop(backgroundColor = …)` 自绘不透明捕获背景，录屏与页面共享一次录制，采样自身导致栈溢出的问题也已修复。切到其他页面时，要让组件读到那一页的背景。

- 列表弹窗、级联菜单和下拉弹窗的 `materialBlur` 默认允许模糊。应用仍需通过 `LocalPopupMaterialBlur` 提供 `MaterialBlurProvider`；缺少提供者时使用实色表面。对话框和底部面板可根据其签名传入适配的 `backgroundModifier`、背景色和材质描边。要让库自带的 `ListPreference`、`EditTextPreference` 及下拉 / 选择器对话框、Overlay 底部面板也吃 COUI 17 窗口模糊时，`2.3.0` 起在页面外层提供一次 `LocalPanelMaterialBlur`，可直接复用 `LocalPopupMaterialBlur` 的同一提供者；`materialBlur = false` 保持单块不透明。
- `isRuntimeShaderSupported()` 用于运行时能力判断。缺少着色器或采样背景时，让提供者返回空，保留主题背景色和对比度。Android 最低版本约束见 [接入与平台](setup.md)。
- 禁用特定菜单的模糊时用 `materialBlur = false`。全局或局部关闭材质效果可用 `LocalCOUIMaterialEffectEnabled`，具体参数显式传值时检查对应组件的实现。

[模糊效果指南](https://suqi8.github.io/coui/zh_CN/guide/blur) · [上游页面和模糊接线示例](https://github.com/suqi8/coui/blob/4b87ffbfca58a8d5faa3952a9c34304c3afc0bf5/.claude/skills/coui-app/references/scaffold.md)
