# 生命周期、拦截链 Hook 与热重载

本页依据 `libxposed/api`（`102.0.0` / `master@79b75b49`）与 `libxposed/example` 编写，完整 API 签名来源见 [sources.json](sources.json)。

## 目录

- [XposedModule 入口与无参构造规范](#xposedmodule-入口与无参构造规范)
- [进程与包生命周期回调](#进程与包生命周期回调)
- [拦截链 Hook 模型与 HookBuilder](#拦截链-hook-模型与-hookbuilder)
- [Invoker 与 Deoptimize](#invoker-与-deoptimize)
- [静态初始化块 clinit Hook](#静态初始化块-clinit-hook)
- [API 102 热重载与 detach](#api-102-热重载与-detach)
- [异常处理与错误类型](#异常处理与错误类型)

## XposedModule 入口与无参构造规范

现代模块入口必须继承 `io.github.libxposed.api.XposedModule`（它继承自 `XposedInterfaceWrapper` 并实现 `XposedModuleInterface`），并提供 **`public` 无参构造器**（Kotlin 中即为 `class ModuleMain : XposedModule()`）。

与早期 API 100 草案不同：构造器**不再**接收 `(XposedInterface, ModuleLoadedParam)` 参数。框架会在实例化入口类后通过内部方法 `attachFramework` 绑定上下文，然后再调用 `onModuleLoaded(param)`。**严禁**在构造器或字段初始化期调用 `log()`、`hook()`、`getRemotePreferences()` 等任何 `XposedInterface` 方法，否则会抛出 `IllegalStateException("Framework not attached")`；也**禁止**模块代码调用 `@InternalApi` 的 `attachFramework`。

## 进程与包生命周期回调

`XposedModuleInterface` 定义了以下按阶段触发的回调：

| 回调 | 触发时机与前置条件 | 关键参数与注意事项 |
| --- | --- | --- |
| `onModuleLoaded(ModuleLoadedParam)` | 模块代际刚加载进目标进程时调用一次 | `param.processName`、`param.isSystemServer`；此时可查询 `frameworkName`、`frameworkVersionCode`、`apiVersion`、`frameworkProperties`（`PROP_CAP_SYSTEM`、`PROP_CAP_REMOTE`、`PROP_RT_API_PROTECTION`）。**热重载不会自动重放此回调** |
| `onPackageLoaded(PackageLoadedParam)` | **仅 Android Q（API 29+）**，带代码的包默认类加载器就绪且在 `AppComponentFactory` 实例化之前触发 | `param.packageName`、`param.applicationInfo`、`param.isFirstPackage`、`param.defaultClassLoader`。适用于需要在自定义 `AppComponentFactory`（如加壳框架）替换类加载器之前介入的场景 |
| `onPackageReady(PackageReadyParam)` | `AppComponentFactory` 已创建最终 `ClassLoader`、准备创建 `Application` 时触发 | `param.classLoader`（应用实际类加载器，可能与 `defaultClassLoader` 不同）、`param.defaultClassLoader`、`param.appComponentFactory`（API 28+）。**绝大多数应用层 Hook 应放在此回调** |
| `onSystemServerStarting(SystemServerStartingParam)` | `system_server` 准备启动关键系统服务时调用一次（替代 `system_server` 首个包的 `onPackageLoaded`/`onPackageReady`） | `param.classLoader`（系统服务类加载器）。需在 `scope.list` 中声明 `system` 且框架具备 `PROP_CAP_SYSTEM` |
| `onHotReloading(HotReloadingParam)` | **API 102+**，热重载前在**旧代码**中调用 | 默认返回 `false`（拒绝）；重写并返回 `true` 才允许切换 |
| `onHotReloaded(HotReloadedParam)` | **API 102+**，热重载完成后在**新代码**中调用 | 默认将 `param.oldHookHandles` 全部 `unhook()`；重写以按 `id` 原子替换旧 Hook |

**关键过滤习惯**：

- 一个进程内可能加载多个包（如 `sharedUserId` 或 `Context.createPackageContext(..., CONTEXT_INCLUDE_CODE)`），框架也会在进程启动后把作用域外同进程加载的包回调给模块。因此务必检查 `param.packageName` 和 `param.isFirstPackage`。
- 在 `system_server` 中，首个阶段触发 `onSystemServerStarting`，但随后在 `system_server` 内加载的其他带代码包（如 `com.android.providers.settings`）仍会触发 `onPackageLoaded` / `onPackageReady`（此时 `param.isFirstPackage` 为 `false`）。
- 若模块发现当前进程不是自己关心的进程或已完成一次性初始化，可调用 `detach()`（API 102+）停止后续所有生命周期回调。

## 拦截链 Hook 模型与 HookBuilder

`libxposed` 采用类似 OkHttp Interceptor 的拦截链模型，没有全局静态 `beforeHookedMethod` / `afterHookedMethod` 回调，也没有 `XC_MethodHook.MethodHookParam`。

```kotlin
import android.util.Log
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedInterface.ExceptionMode
import io.github.libxposed.api.XposedInterface.HookHandle
import io.github.libxposed.api.XposedInterface.Hooker
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam

class ModuleMain : XposedModule() {
    companion object {
        private const val TAG = "MyModule"
    }

    override fun onPackageReady(param: PackageReadyParam) {
        if (param.packageName != "com.example.target" || !param.isFirstPackage) {
            if (apiVersion >= XposedInterface.API_102) detach()
            return
        }

        val targetClass = Class.forName("com.example.target.Target", false, param.classLoader)
        val method = targetClass.getDeclaredMethod("compute", String::class.java, Int::class.javaPrimitiveType)

        val builder = hook(method)
            .setPriority(PRIORITY_DEFAULT)
            .setExceptionMode(ExceptionMode.PROTECTIVE)
        if (apiVersion >= XposedInterface.API_102) {
            builder.setId("target_compute")
        }
        val handle: HookHandle = builder.intercept { chain ->
            val input = chain.getArg(0) as String
            val count = chain.getArg(1) as Int
            // Chain.getArgs() 返回不可变 List；修改参数需传新数组给 chain.proceed(args)
            val result = chain.proceed(arrayOf("patched:$input", count + 1)) as String
            "$result!"
        }
    }
}
```

### `Chain` 行为要点（以 `XposedInterface.java` 源码为准）

- **不可变参数列表**：`chain.args`（`chain.getArgs()`）返回不可变 `List<Object>`，**不存在** `setArg(...)` 方法；修改参数必须构造新数组传给 `chain.proceed(newArgs)` 或 `chain.proceedWith(newThis, newArgs)`。
- **修改接收者 `proceedWith`**：仅改变当前执行链后续使用的 `this` 实例，**不会**改变 `chain.executable`，也**不会**切换到子类重写的实现或其他方法 Hook 链；到链尾时仍在 `newThis` 上调用 `chain.executable` 的原实现（`newThis` 必须兼容 `executable` 的声明类，静态方法禁止调用 `proceedWith`）。需要虚方法动态派发时改用 `Invoker`。
- **返回值契约**：不修改返回值时直接 `return chain.proceed()`；对于 `void` 方法和构造器，框架忽略拦截器返回值，Java 中返回 `null`，Kotlin 中返回 `Unit` / `null` 均可。
- **线程安全限制**：`Chain` 对象不得跨线程共享，也不得在 `intercept` 返回后保留复用。
- **`HookBuilder` 配置项**：
  - `setPriority(int)`：数值越大越先执行（`PRIORITY_HIGHEST = Integer.MAX_VALUE`、`PRIORITY_DEFAULT = 50`、`PRIORITY_LOWEST = Integer.MIN_VALUE`）。
  - `setExceptionMode(ExceptionMode)`：`DEFAULT`（遵循 `module.prop` 的 `exceptionMode`，默认 `PROTECTIVE`）、`PROTECTIVE`（拦截器本身抛出的异常会被记录并跳过该拦截器；原方法 `proceed()` 抛出的异常仍正常传播）、`PASSTHROUGH`（拦截器异常直接传播给调用方，适合调试）。
  - `setId(String)`（`@SinceApi(API_102)`）：为同一模块在同一 `Executable` 上的 Hook 指定唯一 ID；同模块对同一 `Executable` 注册相同 `id` 时会原子替换旧 Hook 并使旧句柄失效。

## Invoker 与 Deoptimize

### `Invoker`（绕过访问检查调用方法/构造器）

通过 `getInvoker(Method)` 或 `getInvoker(Constructor<T>)` 获取，无需手动 `setAccessible(true)`：

| 类型设置 | 作用 |
| --- | --- |
| `Invoker.Type.Chain.FULL`（默认） | 走完整 Hook 链 |
| `Invoker.Type.Chain(maxPriority)` | 从指定优先级中段开始走 Hook 链，跳过优先级高于 `maxPriority` 的 Hook |
| `Invoker.Type.ORIGIN` | 完全跳过所有 Hook，直接调用原方法 / 原构造器 |

除常规 `invoke(thisObj, args...)` 与 `newInstance(args...)` 外，还提供非虚调用：

- `invokeSpecial(thisObj, args...)`：等价于 JNI `CallNonVirtual<type>Method`，跳过子类重写直接调声明类方法（例如在已 Hook 的子类方法或构造器里调用 `super.xxx()`）。
- `newInstanceSpecial(subClass, args...)`：创建 `subClass` 实例但仅用父类构造器初始化（不会运行 `subClass` 构造器与字段初始化，需调用方自行处理状态）。

### `deoptimize(Executable)`（解决短方法被 ART 内联导致 Hook 失效）

当目标短方法 B 被调用方 A 内联时，Hook B 不会触发；调用 `deoptimize(methodA)` 可令 ART 对 A 退回非内联调用路径，从而让 B 上的 Hook 生效。若在系统框架内无法穷举所有调用方，优先考虑上移 Hook 点（直接 Hook 更大的外层方法）或结合 DexKit 查找所有调用方后再定向 `deoptimize`。

## 静态初始化块 clinit Hook

使用 `hookClassInitializer(Class<?>)` Hook 类的 `<clinit>`：

- `Chain.getExecutable()` 返回代表静态初始化块的合成 `Method`，`Chain.getThisObject()` 为 `null`，`Chain.getArgs()` 为空列表，`Chain.proceed()` 返回 `null`。
- **如果类在调用 `hookClassInitializer` 之前已经初始化完毕，Hook 永远不会被回调**。务必配合 `Class.forName(name, false, classLoader)`（`initialize = false`）获取 `Class<?>`，切忌传 `true`！

## API 102 热重载与 detach

### `detach()`

`XposedInterfaceWrapper.detach()`（`@SinceApi(API_102)`）会令框架移除对**当前入口实例**的引用，使其不再收到任何后续生命周期回调（包括 `onPackageLoaded`、`onPackageReady`、`onHotReloading`）；不影响已安装 Hook 与 `XposedInterface` API。若多入口模块检测到当前不是目标 App，或单入口完成全部 Hook 且不需要热重载，可调用 `detach()` 帮助释放引用。

### 热重载完整生命周期（API 102+）

满足前置条件：
1. `java_init.list` 仅声明**唯一** Java 入口类；
2. 该入口未调用 `detach()`；
3. `module.prop` 设为 `targetApiVersion=102`（应用更新自动触发时另需 `autoHotReload=true`）。

执行顺序：
1. 框架在冻结旧代码 Hook 注册后，在**旧代码**调用 `onHotReloading(param)`：
   - 可通过 `param.extras` 读取管理 App 传入的跨代 `Bundle`（仅允许基本类型、String、数组或系统 `Bundle`，**不可**放模块自定义 `Parcelable` / `Serializable`）。
   - 可通过 `param.setSavedInstanceState(...)` 保存跨代状态，同样**禁止**包含旧模块 `ClassLoader` 创建的对象（框架会做浅层检测并在命中时抛 `IllegalArgumentException`，导致强引用泄漏旧类加载器）。
   - 若包含线程、Native Hook（如 `unhook_func`）、外部监听回调或 JNI 全局引用，**必须**在返回 `true` 前全部停止、反注册并释放（框架**不会**替你调用 `UnregisterNatives`、`JNI_OnUnload` 或 `dlclose`）。若无法安全清理，返回 `false` 拒绝热重载。
2. 框架捕获旧代际的 `oldHookHandles` 并切换为**新代码**执行 `onHotReloaded(param)`：
   - **包生命周期回调不会重放**。
   - 默认实现会 `unhook` 所有旧 Hook；需要无缝保留并更新逻辑的 Hook，建议按 `handle.id` 调用 `handle.replaceHook(newHooker)` 完成快照级原子替换，不会打断正在飞行中的旧调用：

```kotlin
override fun onHotReloading(param: HotReloadingParam): Boolean {
    // 停止后台线程 / 反注册回调后允许重载
    return true
}

override fun onHotReloaded(param: HotReloadedParam) {
    for (handle in param.oldHookHandles) {
        when (handle.id) {
            "target_compute" -> handle.replaceHook { chain ->
                // 新一代拦截逻辑
                chain.proceed()
            }
            else -> handle.unhook()
        }
    }
}
```

## 异常处理与错误类型

- `XposedFrameworkError` 与其子类 `HookFailedError` 继承自 `java.lang.Error`（而非 `RuntimeException`），代表框架自身发生严重内部错误（如 ART 方法 Hook 底层失败）。
- **不要**用 `catch (HookFailedError)` 做业务吞错或降级掩盖，应让错误暴露并上报框架维护者；业务可恢复校验（如目标类/方法不存在、目标版本不匹配）使用常规 `ReflectiveOperationException` / `NoSuchMethodException` 捕获并记录日志即可。
