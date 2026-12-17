---
name: coui-guidance
description: 为 Kotlin Jetpack Compose / Compose Multiplatform 项目接入、使用、迁移和调试 suqi8/coui（ColorOS 风格的 COUI），用于 COUI 依赖、主题、设置页、弹层、导航和模糊效果，以及从 Miuix 或旧版 COUI 迁移。
license: AGPL-3.0-or-later
metadata:
  version: "1.1.0"
  documentation_snapshot: "2026-12-17"
---

# COUI 开发指南

使用 `io.github.suqi8.coui.kmp` 的真实组件与项目选定版本实现 Compose 界面。这个技能适用于消费 COUI 的应用和迁移工作。开发 COUI 库本身时，使用上游仓库的组件开发说明。

## 先确认版本与目标

- 查看项目的版本目录、Gradle 依赖、导入与 source set，确认已解析的 COUI 版本、Kotlin / Compose 工具链、目标平台和 Android `minSdk`。保留现有主题、导航、状态存储和版本管理方式，按任务调整。
- 本指南以 Maven Central 上发布的 `2.3.0` 为基线。`2.2.0` 起深色页面用 `DarkStyle` 校准 ColorOS 深色风格、Android 文本改用系统字体；`2.3.0` 移除 Chip 家族的 `materialEffect` 参数并新增 `LocalPanelMaterialBlur`。在线文档随默认分支更新，签名或发布坐标有疑问时，核对与消费版本对应的源码和实际 Gradle 构件。新接入或明确升级时再检查可选版本。 [版本与固定来源](references/sources.md)

## 按任务查阅

| 任务 | 资料 |
| --- | --- |
| 添加依赖、选择模块、处理 KMP 或 Android 的依赖兼容 | [接入与平台](references/setup.md) |
| 主题、设置页、滚动标题、搜索和弹层 | [界面实现](references/ui-patterns.md) |
| 导航、图标、圆角、背景模糊与降级 | [导航与视觉效果](references/advanced.md) |
| 从 Miuix / COUI 旧版迁移，排查编译或运行问题 | [迁移与排障](references/migration.md) |

## 实现时优先确认

1. 在 `COUITheme` 中使用 COUI 颜色与文本样式。主题模式改变时，用选定模式及种子色重建 `ThemeController`。混用 Material 或 Miuix 时显式导入或给同名组件取别名。
2. 使用 COUI 的 `basic.Scaffold` 承载 `Overlay*`，保留可用的 popup host，把内容的 `PaddingValues` 应用一次。弹层开关放在页面状态中，弹层放在滚动列表项之外。
3. 设置分组用 `PreferenceCategory`、`Card` 和 `CardListGroup`，让分组管理行位置和分隔线。将设置值和更新回调交给调用方，接入项目的持久化层。
4. 先确认模糊需求是否需要 `coui-blur`。Android 的 `coui-blur-android:2.3.0` AAR 声明最低 API 33。无着色器或无可采样背景时保留组件的实色回退；库自带的对话框与底部面板要吃 COUI 17 窗口模糊时，在外层提供一次 `LocalPanelMaterialBlur`。

## 验证

用项目 Gradle wrapper 编译受影响的目标。验证改动涉及的浅色与深色、长文本和 Insets，以及弹层关闭、键盘或系统返回、状态保存与恢复。导航与模糊需要在目标平台确认交互和降级。交付时分别记录已验证的编译目标和运行场景。

官方入口 [GitHub](https://github.com/suqi8/coui) · [中文文档](https://suqi8.github.io/coui/zh_CN/) · [在线示例](https://suqi8.github.io/coui/example/) · [上游 `coui-app`](https://suqi8.github.io/coui/zh_CN/guide/ai)
