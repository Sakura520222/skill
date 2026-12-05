# 接入与版本

## 配置依赖

Android 项目的依赖仓库需要 `google()`。在使用界面的模块添加 Material 3，沿用现有项目管理版本的方式。使用 Kotlin 2.x 时，Compose Compiler Gradle 插件 `org.jetbrains.kotlin.plugin.compose` 的版本与 Kotlin 对齐。Android 模块启用 `buildFeatures { compose = true }`。 [官方发布说明](https://developer.android.com/jetpack/androidx/releases/compose-material3) · [Compose BOM](https://developer.android.com/develop/ui/compose/bom)

已有 BOM 的项目，把 Material 3 交给 BOM 管理。以下实例中的 BOM 映射到 Material 3 `1.5.0`，并为其他 Compose 库选取相应版本：

```kotlin
dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.11.01"))
    implementation("androidx.compose.material3:material3")
}
```

未使用 BOM 的项目可以直接声明 `implementation("androidx.compose.material3:material3:1.5.0")`。用普通 `platform(...)` 时，可通过显式依赖选择不同的 Material 3 版本，再检查传递依赖是否整体升级。已有 `enforcedPlatform`、严格约束或依赖锁时，先核对其选版行为。BOM 管理库版本，Compose 编译器跟随 Kotlin 工具链。

## 选兼容版本

| 版本 | 用途 | 该 Android AAR 的发布要求 |
| --- | --- | --- |
| `1.5.0` | 本技能稳定基线，主题和多项 Expressive 组件已稳定 | `minSdk 24`、`compileSdk 37`、AGP `9.1.0` 或更高 |
| `1.6.0-alpha02` | 预览版，用于明确需要的新增能力 | `minSdk 24`、`compileSdk 37.2`、AGP `9.4.0` 或更高 |

这些是 Material 3 AAR 自身的声明。BOM 选中的其他组件与传递依赖可能要求更新的工具链。例如上面的 BOM 还选用 Compose UI `1.13.0`，其 Android AAR 要求 `compileSdk 37.1`。以消费模块的 AAR 检查和 Manifest 合并结果为准。版本调整涉及项目支持的设备范围时，保留项目当前约束并选兼容版本，除非任务明确要求改变支持范围。 [构件核对](sources.md)

用项目对应的变体检查实际解析结果。例如模块名为 `app` 且使用 `debug` 变体时：

```bash
./gradlew :app:dependencyInsight --configuration debugRuntimeClasspath --dependency androidx.compose.material3:material3
./gradlew :app:checkDebugAarMetadata :app:assembleDebug
```

## 相关模块

- `androidx.compose.material3:material3-adaptive-navigation-suite` 提供 `NavigationSuiteScaffold`，按需要单独添加。自适应窗格和窗口信息由 `androidx.compose.material3.adaptive` 下的相应模块提供，按各自发布版本及 BOM 映射选择。 [自适应导航](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation)
- Wear OS 使用 `androidx.wear.compose:compose-material3`。Compose Multiplatform 的共享模块从 JetBrains 发布的 Material 3 依赖中选择与其目标兼容的版本，再分别编译。AndroidX 手机端的版本号和 SDK 下限适用于这里核对的 Android 构件。 [Wear Compose Material 3](https://developer.android.com/jetpack/androidx/releases/wear-compose)
