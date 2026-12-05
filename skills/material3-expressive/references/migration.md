# 迁移与验证

## 已有 Material 应用

1. 看清项目现在用的是 Compose Material 2（`androidx.compose.material`）还是 Material 3（`androidx.compose.material3`），定位版本管理、颜色、排版、形状和页面容器。Material 2 可按功能区域逐步迁移，显式导入同名组件并在对应主题下使用。 [Material 2 到 3](https://developer.android.com/develop/ui/compose/designsystems/material2-material3)
2. 更新依赖前先确认支持的 Android 版本、SDK、AGP 及 Kotlin 工具链。先接 Expressive 主题并保留已有的亮暗模式与品牌 token，再按需求换组件。复用原有导航、选择、表单和加载状态。
3. 按目标版本重新核对组件签名。Material 3 `1.4.0` 稳定版没有沿用 `1.4.0-alpha` 中带 Expressive 实验注解的公开 API。稳定版 `1.5.0` 已发布多项 Expressive 能力。遇到旧教程中的签名，先确认其对应版本。 [版本历史](https://developer.android.com/jetpack/androidx/releases/compose-material3)
4. 检查按钮、列表、焦点、弹层、进度和边到边布局的行为。升级默认样式时复查亮暗、动态色、长文本和放大字体；导航改动验证返回栈及旋转、窗口变化后的状态。

## 版本与 opt-in

- `1.5.0` 的 `MaterialExpressiveTheme`、`MotionScheme`、波浪进度条和本文示例中的按压形状按钮可直接使用。遇到特定重载要求 opt-in 时，按目标源码的注解处理。
- `LoadingIndicator`、`ContainedLoadingIndicator` 和 `MaterialShapes` 在 `1.5.0` 需 `@OptIn(ExperimentalMaterial3ExpressiveApi::class)`；`AppBarWithSearch`、`BottomSheet` 与 `ModalBottomSheet` 需 `@OptIn(ExperimentalMaterial3Api::class)`。把 opt-in 放在实际使用的函数或边界组件。
- 明确使用预览版时另查对应发布说明。例如 `Shapes.full` 和 `Shapes.none` 是 `1.6.0-alpha02` 新增；带 `value` / `onValueChange` 的 `TextField` 和 `OutlinedTextField` 重载从 `1.6.0-alpha01` 开始标记废弃。仅迁移已有项目的相关调用。

## 常见问题

| 现象 | 排查 |
| --- | --- |
| IDE 或编译器找不到组件 | 核对 Gradle 已解析版本、导入包、重载参数、API 注解与官方版本源码。 |
| AAR 或 Manifest 校验失败 | 确认报错构件要求的 compile SDK、AGP 和最低 Android API。检查 BOM 是否提高了传递依赖的版本。 |
| Expressive 改动在深色下不可读 | 检查是否提供深色回退和对应的 `on*` 文本颜色，是否有固定颜色覆盖了主题。 |
| 搜索或面板被键盘或系统栏盖住 | 查看 `innerPadding`、IME Insets、模态窗口自身的 Insets 与焦点处理，避免多次补同一块边距。 |
| 交互状态随旋转、窗口变化或返回丢失 | 核对项目状态持久化与导航作用域，保存必要的查询文本、选择及编辑状态，让窗口布局切换复用同一状态。 |

用 Preview 检查代表性窗口、浅色与深色，运行时确认手势、输入法、键盘、TalkBack 和系统动画缩放。报告实际编译的版本与已运行的平台。
