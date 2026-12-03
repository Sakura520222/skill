# 接入、结构与元数据配置

本页依据 `libxposed/api`（`102.0.0`）、`libxposed/service`（`102.0.0`）、`libxposed/example` 与现代框架实现核对，来源清单见 [sources.md](sources.md)。

## 目录

- [最小模块结构](#最小模块结构)
- [Gradle 依赖与打包配置](#gradle-依赖与打包配置)
- [R8 / ProGuard 规则与内置 Lint](#r8--proguard-规则与内置-lint)
- [META-INF/xposed/ 元数据文件](#meta-infxposed-元数据文件)
- [AndroidManifest 与作用域声明](#androidmanifest-与作用域声明)

## 最小模块结构

新建纯现代 LSPosed 模块工程可直接使用 [assets/lsposed_module_example/](../assets/lsposed_module_example/) 作为起点，替换 `namespace`、`applicationId`、入口类名、包作用域及业务逻辑：

```text
app/
├── build.gradle.kts
├── proguard-rules.pro
└── src/main/
    ├── AndroidManifest.xml
    ├── res/values/strings.xml
    ├── resources/META-INF/xposed/
    │   ├── module.prop
    │   ├── java_init.list
    │   ├── scope.list
    │   └── native_init.list      # 仅需要 Native Hook 时添加
    └── kotlin/.../
        ├── App.kt                # 注册 XposedServiceHelper（模块 App 侧）
        ├── MainActivity.kt       # 模块管理界面（可选）
        └── ModuleMain.kt         # 继承 XposedModule（Hook 入口）
```

不要在现代模块中创建旧版 `assets/xposed_init`、`assets/native_init` 或在 `AndroidManifest.xml` 中写入 `xposedmodule` / `xposedminversion` / `xposeddescription` / `xposedscope` `<meta-data>`（现代解析优先按 `targetApiVersion >= 101` 走 `META-INF/xposed/*`；混用旧元数据会造成维护误判）。

## Gradle 依赖与打包配置

`libxposed/api` 与 `libxposed/service` 要求 **`minSdk >= 26`**（Android 8.0），发布在 Maven Central：

```kotlin
// gradle/libs.versions.toml
[versions]
xposed-api = "102.0.0"
xposed-service = "102.0.0"

[libraries]
libxposed-api = { group = "io.github.libxposed", name = "api", version.ref = "xposed-api" }
libxposed-service = { group = "io.github.libxposed", name = "service", version.ref = "xposed-service" }
```

在 `settings.gradle.kts` 的 `dependencyResolutionManagement.repositories` 确保包含 `google()` 与 `mavenCentral()`，并在模块 `app/build.gradle.kts` 配置：

```kotlin
android {
    defaultConfig {
        minSdk = 26
        // ...
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging {
        resources {
            merges += "META-INF/xposed/*"
        }
    }
}

dependencies {
    // 必须使用 compileOnly：API 类在运行时由框架父 ClassLoader 提供
    compileOnly(libs.libxposed.api)
    // 若模块需要配置页、RemotePreferences、RemoteFile 或动态请求 Scope，引入 service
    implementation(libs.libxposed.service)
}
```

**关键提醒**：

- **不要把 `libxposed:api` 写成 `implementation`**：现代框架（如 `VectorModuleManager`）在加载模块后会检查 `moduleClassLoader.loadClass(XposedModule::class.java.name).classLoader === initLoader`。若 API 类被打包进模块 APK，框架会直接拒载并报错 `The Xposed API classes are compiled into <pkg>`。
- **谨慎使用 `packaging.resources.excludes += "**"`**：官方 `libxposed/example` 因只用纯 Java/Android SDK 而排除了全部其他资源以缩减 APK；若你的模块使用了 Kotlin 反射、协程、DexKit 或其他依赖 `META-INF/services/*` / `.kotlin_builtins` 的库，不要无条件写 `excludes += "**"`，只保留 `merges += "META-INF/xposed/*"` 即可。
- **不要引入 `io.github.libxposed:helper`**：该库未发布到 Maven Central（HTTP 404），且其源码仍依赖已被现代框架淘汰的 API 100。混淆查找与反思辅助请改用 [reflection-dexkit.md](reflection-dexkit.md)。

## R8 / ProGuard 规则与内置 Lint

开启 `isMinifyEnabled = true` 的 Release 构建时，**必须**在模块 `proguard-rules.pro` 加入以下规则（来自 `libxposed/api` 官方说明）：

```proguard
-dontwarn io.github.libxposed.annotation.**
-dontwarn androidx.annotation.**
-adaptresourcefilecontents META-INF/xposed/java_init.list
-keep,allowoptimization,allowobfuscation public class * extends io.github.libxposed.api.XposedModule {
    public <init>();
}
```

规则作用：

- `-dontwarn androidx.annotation.**`：由于 `libxposed:service` 仅 `compileOnly` 依赖 `androidx.annotation`，若精简模块未引入其他 `androidx.*` 依赖且开启 R8，需补充该规则（或显式引入 `androidx.annotation:annotation`）以避免 `Missing class androidx.annotation.NonNull/Nullable` 报错。

- `-keep ... public class * extends io.github.libxposed.api.XposedModule { public <init>(); }` 保留所有模块入口类及其 `public` 无参构造器（同时允许混淆与优化类名）。
- `-adaptresourcefilecontents META-INF/xposed/java_init.list` 在 R8 混淆重命名入口类后自动同步改写 `META-INF/xposed/java_init.list` 中的类名。
- `io.github.libxposed:api:102.0.0` 与 `service:102.0.0` 已通过 `lintPublish` 自动打包 `io.github.libxposed:lint:1.0.0`（无需手动添加依赖），运行 Android Lint 会自动触发两条 `ERROR` 级别检查：
  - `XposedNewApi`（`SinceApiDetector`）：调用 `@SinceApi(102)` API 但 `module.prop` 中 `minApiVersion < 102` 且未用 `if (getApiVersion() >= 102)` 保护时报错。
  - `XposedInternalApi`（`InternalApiDetector`）：模块工程（含 `META-INF/xposed/module.prop`）中调用了 `@InternalApi`（如 `attachFramework`）时直接报错。

## META-INF/xposed/ 元数据文件

所有现代元数据放在 `src/main/resources/META-INF/xposed/`，由 Gradle 自动打入 APK 的 `META-INF/xposed/` 目录：

### `module.prop`

使用标准 **Java `.properties`** 格式（由框架用 `java.util.Properties.load()` 读取，支持 `#` 或 `!` 注释）：

```properties
minApiVersion=101
targetApiVersion=102
staticScope=true
exceptionMode=protective
autoHotReload=true
```

| 属性名 | 类型 / 取值 | 必填 | 说明 |
| --- | --- | --- | --- |
| `minApiVersion` | `int`（`101` / `102`） | 是 | 模块所需的最低 Xposed API 版本。不要再写 `100`，现代框架已直接拒载 API 100 |
| `targetApiVersion` | `int`（`101` / `102`） | 是 | 目标 API 版本。设为 `102` 及以上时，框架会在模块 ClassLoader 禁止访问 `de.robv.android.xposed.*` |
| `staticScope` | `boolean`（默认 `false`） | 否 | 设为 `true` 时锁定作用域，管理器与 CLI 不允许用户对 `scope.list` 之外的应用启用该模块；**注意**：若设 `staticScope=true` 但 `scope.list` 为空，框架会忽略 `staticScope` 以防模块静默失效 |
| `exceptionMode` | `protective` / `passthrough`（默认 `protective`） | 否 | 为 `ExceptionMode.DEFAULT` 指定模块级默认异常模式 |
| `autoHotReload` | `boolean`（API 102+，默认 `false`） | 否 | 模块 App 更新后是否自动触发热重载（仍需旧代码 `onHotReloading()` 返回 `true` 才会真正执行） |

### `java_init.list`

每行一个继承 `io.github.libxposed.api.XposedModule` 的全限定类名（支持 `#` 注释与空行）：

```text
io.example.lsposedmodule.ModuleMain
```

**重要限制**：若希望支持 API 102 热重载，`java_init.list` **必须且只能声明一个 Java 入口类**；0 个或多个入口类的模块在热重载时会返回 `HotReloadResult.Status.UNSUPPORTED`。

### `scope.list`

每行一个默认目标包名（支持 `#` 注释与空行）：

```text
com.android.settings
```

特殊作用域规则（依据 `package-info.java`）：

- **`system`**：虚拟包名，代表 `system_server` 进程。所有运行在 `system_server` 中的系统组件（以及声明 `android:process="system"` 且 `android:sharedUserId="android.uid.system"` 的包，如 `com.android.providers.settings`）**必须**在 `scope.list` 中写 `system`，写包名本身不会触发注入。
- **`android`**：仍是合法的真实包名作用域，用于 Hook 运行在独立进程（如 `android:process=":ui"`）的系统组件。

### `native_init.list`

需要由框架拦截 `dlopen` 并回调 `native_init` 的模块 `.so` 文件名列表，每行一个文件名（例如 `libexample_native.so`）。完整 Native ABI 与注意事项见 [native-zygisk.md](native-zygisk.md)。

## AndroidManifest 与作用域声明

在 `AndroidManifest.xml` 中，模块名称与描述直接读取 `<application>` 的标准属性：

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:name=".App"
        android:label="@string/app_name"
        android:description="@string/module_description">
        <!-- 若需要桌面入口，声明 MAIN/LAUNCHER Activity；纯无界面模块可省略 launcher Activity -->
    </application>
</manifest>
```

注意事项：

- 仅使用纯无界面模块时也不要遗漏 `android:label` 与 `android:description`，它们就是管理器列表展示的模块标题和简介。
- 若使用 `libxposed:service`，`service` AAR 会通过 Manifest Merger 自动合入导出且带 `android:directBootAware="true"`（在 `master@0cfe0a4c`；已发布 `102.0.0` 的合并清单行为见 [service-ipc.md](service-ipc.md)）的 `XposedProvider`（authority 为 `${applicationId}.XposedService`）。模块不需要手动重复声明该 `ContentProvider`。
- 使用 `System.loadLibrary()` 加载 Native `.so`（如 DexKit 或自定义 Native Hook 库）且部署到 `minSdk >= 26` 时，确保 APK 打包对 `.so` 未压缩对齐（AGP 默认 `useLegacyPackaging = false` 即满足；详见 [native-zygisk.md](native-zygisk.md)）。
