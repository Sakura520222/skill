---
name: lsposed-module-dev
description: 开发、改造和调试基于现代 libxposed API（API 101/102+）与 libxposed/service 的 Android LSPosed 模块，覆盖工程脚手架、META-INF/xposed 元数据与 Scope 配置、XposedModule 拦截链 Hook、API 102 热重载与 detach、DexKit 混淆适配与反射、RemotePreferences/RemoteFile/动态 Scope IPC、以及 native_init.list Native Hook 与 Zygisk 联动边界。Use when building or debugging modern libxposed/LSPosed modules; 不用于传统 Xposed API 82（assets/xposed_init、XposedHelpers、XResources）开发、脱离 Xposed 的纯 Zygisk 模块或普通 Android 应用界面开发。
license: AGPL-3.0-or-later
metadata:
  version: "1.0.0"
  documentation_snapshot: "2026-12-03"
---

# LSPosed 现代模块开发指南（libxposed）

依据 `libxposed/api`、`libxposed/service`、`libxposed/example`、`LuckyPray/DexKit` 与现代框架实现核对结果，在项目中创建、修改或排障现代 LSPosed 模块。保留目标项目既有 Gradle / Kotlin / AGP 工具链与架构，只按需求引入最小依赖。

## 先确认版本与边界

- 先检查模块 `build.gradle.kts` / `libs.versions.toml`、`AndroidManifest.xml` 与 `META-INF/xposed/`：确认 `io.github.libxposed:api` 与 `service` 版本、`minSdk`（最低 26）、是否启用 R8/ProGuard，以及目标框架是否支持 API 101 / 102+。
- 发布基线：`io.github.libxposed:api` 与 `service` 在 Maven Central 的最新已发布版本均为 **`102.0.0`**（`service` 主分支另含未发布的 `102.0.1` 与 `directBootAware` 变更）；`org.luckypray:dexkit` 最新已发布版本为 **`2.3.1`**。现代框架已拒载 **API 100**（`UnsupportedApi`），`io.github.libxposed:helper` 未在 Maven Central 发布且停留在 API 100，不要推荐或引入。 [版本与来源](references/sources.md)
- **本技能仅覆盖现代 `libxposed` API**：传统 `de.robv.android.xposed`（`assets/xposed_init`、`XposedBridge`、`XResources`、`initZygote`）不在开发目标内；声明 `targetApiVersion=102` 及以上时，框架会直接在模块 `ClassLoader` 中阻止解析 `de.robv.android.xposed.*`。

## 按任务选读

| 任务 | 参考资料 |
| --- | --- |
| 新模块接入、Gradle 依赖、R8 规则、`META-INF/xposed/` 与 Scope | [quick-start.md](references/quick-start.md) |
| `XposedModule` 生命周期、拦截链 `Chain`、`Invoker`、`deoptimize`、热重载与 `detach` | [lifecycle-hooks.md](references/lifecycle-hooks.md) |
| 混淆适配、DexKit 2.3.1 查找与缓存、反射、无 `XResources` 时的替代方案 | [reflection-dexkit.md](references/reflection-dexkit.md) |
| `XposedServiceHelper`、Direct Boot、`RemotePreferences`、`RemoteFile`、动态 Scope 与热重载触发 | [service-ipc.md](references/service-ipc.md) |
| `native_init.list`、`NativeAPIEntries`、`JNI_OnLoad`、`system_server` staging 与 Zygisk 边界 | [native-zygisk.md](references/native-zygisk.md) |
| 模块不加载、API 100 拒载、内联漏 Hook、热重载崩溃、`UnsatisfiedLinkError` 排障 | [troubleshooting.md](references/troubleshooting.md) |

只读取当前任务所需的参考文件。新模块可从 [assets/lsposed_module_example/](assets/lsposed_module_example/) 复制最小可编译工程并替换包名、应用名、作用域与模块逻辑。

## 核心约束

1. **严格区分依赖方式**：`io.github.libxposed:api` 必须使用 `compileOnly`，框架在加载时会校验 `XposedModule` 的 `ClassLoader` 必须来自框架自身父加载器，若打入 APK 会被拒载；`io.github.libxposed:service` 必须在模块 App 中使用 `implementation` 以打包 `XposedProvider` 与客户端封装。
2. **元数据放在 `src/main/resources/META-INF/xposed/`**：使用 `module.prop`（Java Properties 格式，必填 `minApiVersion` 与 `targetApiVersion`）、`java_init.list`、`scope.list` 与可选 `native_init.list`，并在 `packaging.resources.merges += "META-INF/xposed/*"` 保留。模块名与简介改用 `AndroidManifest.xml` 的 `android:label` 与 `android:description`，不要混入旧版 `xposedmodule` / `xposedminversion` `<meta-data>`；若开启 `staticScope=true`，`scope.list` 不可为空。
3. **无参构造 + 生命周期初始化**：`XposedModule` 子类必须保留 `public` 无参构造器；在 `onModuleLoaded` 之前禁止做初始化或访问框架 API。API 101+ 不注入 `zygote`，系统框架通过 `scope.list` 中的 `system` 与 `onSystemServerStarting` 接入；不需要继续接收包加载回调的入口应及时调用 `detach()`。
4. **拦截链无就地改参方法**：在 `Hooker.intercept(chain)` 中，通过 `chain.proceed(newArgs)`、`chain.proceedWith(newThis)` 或 `chain.proceedWith(newThis, newArgs)` 传递新参数或接收者；若需跨重写方法动态派发或跳过 Hook 链直调原方法，使用 `getInvoker(executable)`。不要捕获 `HookFailedError` / `XposedFrameworkError` 做降级吞错。
5. **模块自身不再被自身 Hook**：配置读取与动态能力通过 `XposedServiceHelper`（模块 App 侧）和 `XposedInterface` 的 `getRemotePreferences` / `openRemoteFile`（被 Hook 进程侧只读）经框架中转。由于 `XposedProvider` 具备 `directBootAware` 能力，`Application` 与服务回调不得假定用户已解锁。
6. **热重载与 Native 生命周期纪律**：支持 API 102 热重载的模块必须**仅声明一个** Java 入口类；返回 `onHotReloading(...) == true` 前必须停止模块自建的 Java/Native 线程、反注册 Native Hook 与外部回调、释放指向旧模块类加载器对象的 JNI 全局引用。

## 验证与交付

1. 运行模块 Gradle 构建（如 `:app:assembleDebug`、`:app:assembleRelease` 及 `:app:lintDebug`），确认 R8 启用时 `-adaptresourcefilecontents META-INF/xposed/java_init.list` 与 keep 规则已保留入口类且未将 `io.github.libxposed.api.*` 打入 APK。
2. 在配置了目标作用域与现代 LSPosed / Vector 环境的设备（或模拟器）上验证模块加载日志、Hook 生效、进程隔离（`detach`）、远程配置同步、热重载及 `system_server` / Native `.so` 加载；如在无 Root/真机环境下完成开发，必须明确区分**已通过的 Gradle 编译 / Lint 检查**与**未执行的真机注入 / 热重载验证**。
3. 交付时列明修改的文件、声明的 `minApiVersion` / `targetApiVersion`、依赖版本、R8 规则变化与实际执行的验证命令及结果。
