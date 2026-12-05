---
name: material3-expressive
description: 为 Android Jetpack Compose 应用接入、实现和迁移 Material 3 Expressive，涵盖 AndroidX Material 3 依赖、主题、动效、Expressive 组件、响应式导航和实验性 API。适用于明确采用 Material 3 Expressive 或开发其 Compose 组件的项目。
license: AGPL-3.0-or-later
metadata:
  version: "1.0.0"
  documentation_snapshot: "2026-12-05"
---

# Material 3 Expressive 开发指南

使用 AndroidX Compose Material 3 为 Android 手机、平板和折叠屏实现 Expressive 界面。保留项目的品牌色、导航、状态管理和文案资源，按目标页面选择主题、组件与动效。Wear OS 使用 Wear Compose Material 3。Compose Multiplatform 的共享代码按 JetBrains 的依赖和目标变体验证 API。

## 先确定实际解析的版本

- 查看模块的 Gradle 配置、版本目录、Compose BOM、Kotlin / Compose Compiler、AGP 和 SDK。现有项目以 `dependencyInsight` 显示的版本为准。
- 本指南以 Google Maven 稳定版 `androidx.compose.material3:material3:1.5.0` 为基线。该版已包含稳定的 `MaterialExpressiveTheme`、`MotionScheme` 和多类 Expressive 组件。个别组件与重载仍需按签名 opt-in。
- 在线参考会先于项目更新。遇到命名、参数或注解差异时，查项目版本的源码、构件与编译结果。升级前先检查完整依赖图和 AAR 的 SDK / AGP 下限。 [依赖与版本](references/setup.md) · [固定来源](references/sources.md)

## 按任务查资料

| 任务 | 资料 |
| --- | --- |
| 首次接入、BOM、依赖冲突、选择稳定版或预览版 | [接入与版本](references/setup.md) |
| 配色、排版、形状、动效和样例 | [主题与动效](references/theme-motion.md) |
| 按钮、列表、进度、搜索、导航、弹层与大屏 | [组件与布局](references/components.md) |
| 迁移现有 Material 页面、定位实验性 API 或运行问题 | [迁移与验证](references/migration.md) |

## 实现要点

1. 在应用或选定的功能区域接入 `MaterialExpressiveTheme`。传入项目的配色、字体和形状，动态配色按 Android 版本分支并提供亮暗回退。颜色与文字优先取主题的语义角色。
2. 根据交互语义选组件。互斥选项、可多选项、触发操作和进度展示使用对应组件或重载，调用方保留业务状态和事件。用内置状态反馈与 MotionScheme 驱动必要的自定义变化。
3. 有标题栏、导航或系统栏时，只消费一次对应区域的 Insets。按窗口尺寸和姿态调整导航外观，使用原有返回栈作为选中状态来源。
4. 只对当前调用点需要的实验性注解 opt-in。根据目标版本调整调用，避免把预览版参数或项目级全局 opt-in 当成通用接入方式。

## 验证

使用项目 Gradle wrapper 验证依赖解析、编译和相关测试。页面改动覆盖亮暗主题、动态色关闭时的回退、放大文字、布局过渡、TalkBack / 键盘语义和动画缩放。搜索或弹层改动检查 IME、系统返回和配置变化。交付时分别记录编译与实际运行验证。

官方入口 [AndroidX 发布说明](https://developer.android.com/jetpack/androidx/releases/compose-material3) · [Compose Material 3 指南](https://developer.android.com/develop/ui/compose/designsystems/material3) · [API 参考](https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary)
