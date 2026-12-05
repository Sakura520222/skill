# 接入与平台

先看消费模块的 `build.gradle.kts` 和版本目录。已有项目沿用它解析出的版本。多个 COUI 模块使用同一版本，并在管理依赖仓库的位置配置 `mavenCentral()`。

## 选坐标

Compose Multiplatform 把依赖加到使用它的 source set。共享界面通常位于 `commonMain`，由 Gradle 通过根坐标解析平台变体。

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.suqi8.coui.kmp:coui-ui:2.1.0")
            implementation("io.github.suqi8.coui.kmp:coui-preference:2.1.0")
        }
    }
}
```

单 Android 项目可用 `coui-ui-android`、`coui-preference-android` 等；单 JVM 可用 `coui-ui-desktop` 等。必须写具体平台坐标时，从该版本的 Gradle Module Metadata 核对 artifact 名称。例如 `2.1.0` 的 Wasm 变体发布为 `coui-ui-wasm-js`，快速开始里示例写的是 `coui-ui-wasmjs`。 [快速开始](https://suqi8.github.io/coui/zh_CN/guide/getting-started) · [2.1.0 模块元数据](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-ui/2.1.0/coui-ui-2.1.0.module)

## 按需添加模块

| 模块 | 用途 |
| --- | --- |
| `coui-ui` | 主题、Scaffold、基础控件与弹层，传递依赖 `coui-core` 和 `coui-squircle` |
| `coui-preference` | 设置项与分组标题，传递依赖 `coui-ui` |
| `coui-icons` | 扩展图标，传递依赖 `coui-core`；基础图标可用随 UI 引入的 Core |
| `coui-blur` | 背景采样、材质模糊和渐进模糊，传递依赖 `coui-shader` |
| `coui-squircle` | 平滑圆角，独立绘制形状时可单独引入 |
| `coui-nav` | COUI 独立导航运行时 |
| `coui-navigation3-ui` | 使用 AndroidX Navigation3 Runtime 的 COUI 转场，见 [导航说明](advanced.md#导航) |

`2.1.0` 的 UI、Preference、Icons 与两个导航 AAR 自身声明最低 API 23，Blur AAR 自身为 33。应用能支持的版本还受 Compose、导航和其他依赖约束。低于 API 33 的 Android 应用使用实色回退时，应确保其运行时依赖树未引入 Blur AAR。运行时版本判断无法改变 Android Manifest 合并要求。 [固定版本及构件来源](sources.md)

发布基线使用 Kotlin `2.4.10` 和 Compose Multiplatform `1.11.1`。遇到 Kotlin 元数据不兼容或 Android AAR 校验失败时，先看实际解析版本和 AAR 的约束，再决定调整消费项目的工具链还是改用兼容的 COUI 版本。

共享 Kotlin 代码可使用 COUI 的公共 API。Android 系统栏、窗口及平台能力的配置沿用应用的宿主与平台 source set。确认任务名称后执行实际消费模块的编译。依赖选择有疑问时，使用相应配置的 `dependencies` 或 `dependencyInsight` 追踪。
