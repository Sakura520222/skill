# 排障与兼容性检查

排查现代 `libxposed` 模块问题时，先收集：目标框架名称与版本（含支持的最高 Xposed API）、模块 `META-INF/xposed/module.prop` 内容、模块及宿主 `logcat`（含 `Xposed` / `LSPosed` / `Vector` 标签）以及是否启用了 R8/混淆。来源依据见 [sources.md](sources.md)。

| 现象 / 报错 | 优先核查 | 处理方向 |
| --- | --- | --- |
| 模块在管理器中不显示或无法加载（`UnsupportedApi` / `Unusable`） | `module.prop` 的 `minApiVersion` / `targetApiVersion`、`java_init.list`、APK 目录结构 | 检查文件是否位于 APK 的 `META-INF/xposed/`（源码 `src/main/resources/META-INF/xposed/`）而非 `assets/`；确认 `minApiVersion >= 101`（API 100 已被现代框架拒载）；确认 `java_init.list` 非空且类继承 `XposedModule` 并保留 `public` 无参构造器 |
| 日志报错 `The Xposed API classes are compiled into <pkg>` | `app/build.gradle.kts` 依赖配置 | 将 `implementation("io.github.libxposed:api:...")` 改为 **`compileOnly`**；重新打包检查 APK 内不应包含 `io/github/libxposed/api/**` |
| Debug 正常，Release（开启 R8）后模块不生效或找不到入口类 | `proguard-rules.pro` 与 `packaging.resources` | 补全 `-keep,allowoptimization,allowobfuscation public class * extends io.github.libxposed.api.XposedModule { public <init>(); }` 与 `-adaptresourcefilecontents META-INF/xposed/java_init.list`；确认 `packaging.resources.merges += "META-INF/xposed/*"` |
| R8 报错 `Missing class androidx.annotation.NonNull` / `Nullable` | `libxposed:service` 与精简无 AndroidX 工程的 ProGuard 规则 | `libxposed:service` 仅 `compileOnly` 引用 `androidx.annotation`；在 `proguard-rules.pro` 添加 `-dontwarn androidx.annotation.**`（或引入 `androidx.annotation:annotation`） |
| `ClassNotFoundException: de.robv.android.xposed.* is unavailable` | `targetApiVersion` 与旧代码残留 | 目标 API 102+ 严禁调用传统 `de.robv.android.xposed` API（框架在 ClassLoader 层拦截，即使开启 Dex 混淆亦同）；迁移到 `XposedModule` 与 `XposedInterface` |
| `IllegalStateException: Framework not attached` | 构造器或属性初始化时机 | 不要在 `XposedModule` 构造器或类字段初始化时调用 `log()`、`hook()`、`getRemotePreferences()`；全部移入 `onModuleLoaded` 及后续回调 |
| `XposedNewApi` / `XposedInternalApi` Android Lint 报错 | `@SinceApi` 版本守卫与 `@InternalApi` 调用 | 调用 API 102 新增方法（如 `setId`、`replaceHook`、`detach`、`getRunningTargets`、`hotReloadModule`）前检查 `apiVersion >= 102` 或提高 `minApiVersion=102`；删除对 `attachFramework` 的任何调用 |
| 方法 Hook 编译通过且无报错，但运行时完全不触发 | 传入的 `ClassLoader`、方法签名、ART 内联、`AppComponentFactory` | 确认在 `onPackageReady` 中用 `param.classLoader` 查找业务类（`onPackageLoaded` 的 `defaultClassLoader` 早于加壳/自定义 `AppComponentFactory`）；短方法被调用方内联时对调用方执行 `deoptimize(caller)` 或上移 Hook 点 |
| Hook `<clinit>`（`hookClassInitializer`）永不触发 | `Class.forName` 第二个参数 `initialize` | 获取 `Class<?>` 时必须传 `Class.forName(name, false, param.classLoader)`；若传 `true` 或提前访问静态成员，类在 Hook 前已完成初始化 |
| 修改了 `chain.args` 列表报错或改参无效 | `Hooker.intercept` 调用方式 | `chain.args` 是不可变 `List`，且不存在 `chain.setArg(...)`；必须传入新数组 `chain.proceed(newArgs)` 或 `chain.proceedWith(newThis, newArgs)` |
| 设置了 `staticScope=true` 但仍可被用户或 CLI 改 Scope，或 `requestScope` 失败 | `META-INF/xposed/scope.list` | 若开启 `staticScope=true` 但 `scope.list` 为空，框架会忽略 `staticScope`；需绑定 `system_server` 时必须写虚拟包名 `system`，不要写 `com.android.providers.settings` 等运行在 `system_server` 内的共享进程包名 |
| 模块 App 刚重启设备时崩溃（Direct Boot）或 `service` 为空 | `Application.onCreate` 存储访问与监听线程 | `XposedProvider` 在用户解锁前即可投递 Binder（`directBootAware`）；解锁前避免访问 CE 存储（改用 DE 存储或等 `UserManager.isUserUnlocked()`）。同时 `onServiceDied` / `HotReloadCallback` 不保证在主线程，更新 UI 切回主线程 |
| 热重载返回 `UNSUPPORTED` 或 `FAILED`，或重载后进程崩溃 | `java_init.list`、`detach`、`onHotReloading`、Native/线程清理 | `UNSUPPORTED`：检查 `java_init.list` 是否**唯一**入口类、是否已调用 `detach()`、或框架不支持。`FAILED` 伴 `message == null` 表示 `onHotReloading` 返回了 `false`。若重载后崩溃，检查是否未停止旧线程/未 `unhook_func`/跨代传了旧类加载器对象 |
| `UnsatisfiedLinkError`（DexKit 或模块自研 `.so` 加载失败） | `useLegacyPackaging`、ABI、`system_server` SELinux | 确认打包进对应 ABI（如 `arm64-v8a`）；`minSdk >= 26` 保持默认未压缩页对齐 `.so`（`useLegacyPackaging = false`）；在 `system_server` 加载需依赖框架 staging 支持；`libdexkit.so` 不要写入 `native_init.list` |
| `dexkit` 或 Kotlin 库在 Release 构建运行异常 | `app/build.gradle.kts` 资源排除规则 | 检查是否误抄了示例工程的 `packaging.resources.excludes += "**"`，删掉通配排除，仅保留 `merges += "META-INF/xposed/*"`（或针对冲突精准排除单个文件） |

## 排障顺序建议

1. **先看模块是否成功加载**：检查 `onModuleLoaded` 日志是否输出 `frameworkName`、`apiVersion` 与 `frameworkProperties`；若完全无日志，优先核对 `META-INF/xposed/*` 路径、`compileOnly` 与 R8 规则。
2. **再看作用域与生命周期到达**：在 `onPackageLoaded` / `onPackageReady` / `onSystemServerStarting` 入口打印 `packageName` 与 `isFirstPackage`，确认目标进程确实被注入且未提前 `detach()`。
3. **最后排查 Hook 点、反射与 IPC**：若进入生命周期但 Hook 不生效，核对类加载器（`defaultClassLoader` vs `classLoader`）、反射/DexKit 签名与方法内联（`deoptimize`）；若远程配置无效，检查 `PROP_CAP_REMOTE`、只读约束与 Direct Boot 时序。
