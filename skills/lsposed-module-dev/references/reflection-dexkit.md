# 反射、混淆适配（DexKit）与资源 Hook 替代

本页依据 `LuckyPray/DexKit`（`2.3.1`）、`libxposed/api`（`102.0.0`）及框架 ClassLoader 实现核对，来源见 [sources-dexkit.json](sources-dexkit.json) 与 [sources.md](sources.md)。

## 目录

- [ClassLoader 隔离与反射纪律](#classloader-隔离与反射纪律)
- [DexKit 2.3.1 接入与打包注意](#dexkit-231-接入与打包注意)
- [DexKitBridge 高效查询实践](#dexkitbridge-高效查询实践)
- [DexKitCacheBridge 持久化缓存与多进程](#dexkitcachebridge-持久化缓存与多进程)
- [现代 API 中资源 Hook 移除后的替代方案](#现代-api-中资源-hook-移除后的替代方案)

## ClassLoader 隔离与反射纪律

现代框架为模块创建独立的 `ClassLoader`（加载模块 DEX，父加载器仅提供 `libxposed.api` 及系统框架类），与宿主 App 的 `param.classLoader` 相互隔离：

- 查找宿主类务必传入 **`param.classLoader`**（或 `onPackageLoaded` 的 `param.defaultClassLoader`），不要直接用 `Class.forName(name)`（否则会落在模块自己的 ClassLoader 上抛出 `ClassNotFoundException`）。
- 加载后仅作为 Hook 目标、或要 Hook 其 `<clinit>` 时，始终使用 `Class.forName(name, false, param.classLoader)` 避免提前触发静态初始化。
- 避免将目标 App 类硬编码进模块编译期类型引用中（会触发 `NoClassDefFoundError`）；所有宿主对象在模块侧通常以 `Any` / `Object` 持有并通过反射或 `XposedInterface.getInvoker(...)` 操作。
- 如前文所述，`io.github.libxposed:helper` 未发布于 Maven Central 且绑定过时 API 100；常规反射请直接使用标准 JDK 反射 + `XposedInterface.getInvoker(...)`，动态反混淆请使用 **DexKit**。

## DexKit 2.3.1 接入与打包注意

DexKit 是基于 C++ 的高性能运行时 DEX 解析库，适用于宿主类名/方法名/字段名随版本混淆变化的场景。

```kotlin
// gradle/libs.versions.toml
[versions]
dexkit = "2.3.1"

[libraries]
dexkit = { group = "org.luckypray", name = "dexkit", version.ref = "dexkit" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation("org.luckypray:dexkit:2.3.1")
}
```

Native `.so` 加载注意事项：

- 在模块进程或宿主进程中首次创建 `DexKitBridge` 前加载 `System.loadLibrary("dexkit")`。
- 注意 `libxposed` 模块自身 `minSdk = 26`，因此默认 `useLegacyPackaging = false`（APK 中 `.so` 不压缩对齐）即可被 `System.loadLibrary("dexkit")` 正常从 APK 中直接映射；如工程被显式改过低版本打包设置或兼容 <23 构建规则且遇到 `UnsatisfiedLinkError`，检查 `android.packaging.jniLibs.useLegacyPackaging`。
- **与 `native_init.list` 区分**：`libdexkit.so` 只是普通的 JNI 分析库，**不要**把它写入 `META-INF/xposed/native_init.list`（它没有导出 `native_init`）。
- **勿过度裁剪 APK 资源**：如使用 Kotlin 结合 DexKit，不要在 `packaging.resources` 中使用 `excludes += "**"` 误删依赖元数据。

## DexKitBridge 高效查询实践

`DexKitBridge` 底层维护原生内存索引，`create(...)` 开销较高，务必配合 `use { ... }`（或 `try-with-resources`）在查询完成后立即 `close()` 释放原生内存，避免长期驻留泄漏：

```kotlin
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.query.enums.StringMatchType
import java.lang.reflect.Modifier

fun resolveAndHook(module: XposedModule, param: PackageReadyParam) {
    System.loadLibrary("dexkit")
    val apkPath = param.applicationInfo.sourceDir

    DexKitBridge.create(apkPath).use { bridge ->
        // 1. 先定位类，再链式 findMethod，避免在 findMethod 内写重型 declaredClass 条件
        val targetMethodData = bridge.findClass {
            searchPackages("com.example.target")
            matcher {
                usingStrings("TargetTag", "onLoginSuccess")
                fields {
                    addForType("android.os.Handler")
                }
            }
        }.findMethod {
            matcher {
                modifiers = Modifier.PUBLIC
                returnType = "void"
                paramTypes("java.lang.String", null) // null 匹配任意混淆类型参数
                usingStrings(listOf("token="), StringMatchType.Contains)
            }
        }.singleOrNull() ?: return

        val method = targetMethodData.getMethodInstance(param.classLoader)
        module.hook(method).intercept { chain ->
            chain.proceed()
        }
    }
}
```

性能优化要点（依据 DexKit 官方优化文档）：

1. **先 `findClass` 再链式 `findMethod` / `findField`**：直接写 `findMethod { matcher { declaredClass { ... } } }` 会对 DEX 中**每一个**方法重复评估一次 `declaredClass` 条件（官方基准示例耗时从 `4310ms` 降至 `77ms`）。
2. **善用 `searchPackages` / `excludePackages`** 缩小扫描范围；多条字符串特征合并使用 `batchFindClassUsingStrings` / `batchFindMethodUsingStrings` 可一次扫描提取多组映射。
3. **区分 `modifiers` 与 `accessFlags`**：`modifiers` 遵循 Java 反射语义（`java.lang.reflect.Modifier`），`accessFlags` 保留 DEX 原始标志（`DexAccessFlags`，如 `CONSTRUCTOR`、`DECLARED_SYNCHRONIZED`）。
4. **注意 `Descriptor` 格式**：构造器在 Dalvik 描述符中方法名为 `<init>`，`<clinit>` 为静态块；而 `className` / `returnType` 等查询参数填 Java 写法（如 `int`、`java.lang.String`、`int[]`）。

## DexKitCacheBridge 持久化缓存与多进程

同一宿主版本每次冷启动重复扫描 DEX 会显著拖慢启动速度。推荐两类缓存策略：

- **方案 A（轻量、零依赖存储）**：将查到的 `MethodData.toDexMethod()` / `ClassData.toDexClass()` / `FieldData.toDexField()` 序列化字符串（`serialize()`）連同宿主 `versionCode` 存到标准 `SharedPreferences`（位于宿主数据目录私有文件，或通过自身设计写入），下次启动先校验 `versionCode` 一致再直接 `DexMethod(descriptor).getMethodInstance(param.classLoader)` 恢复，跳过加载 `libdexkit.so`！
- **方案 B（官方实验性 `@DexKitExperimentalApi`：`DexKitCacheBridge`）**：需要 `bridge` 自动复用、空闲超时释放（`idleTimeoutMillis`）和统一 Key 管理时使用：
  - 将 `appTag` 设为 `"${param.packageName}:${versionCode}"`，宿主升/降级会自动切换命名空间。
  - 每次进程内初始化阶段**仅调用一次** `DexKitCacheBridge.init(cache)`，使用 `DexKitCacheBridge.create(appTag, apkPath).use { ... }`。
  - **多进程警告**：`DexKitCacheBridge` 的对象池仅在当前进程内复用；真正跨进程共享的是你实现的 `Cache` 存储（不要只放内存 `ConcurrentHashMap`，若用 `SharedPreferences` 也不适合大批量序列化列表；多进程场景推荐支持多进程的存储如 MMKV 多进程模式或自定义 `ContentProvider` 数据库）。
  - 注意不要把大量 DexKit 查询结果硬塞进 `libxposed/service` 的 `RemotePreferences`，`RemotePreferences` 在被 Hook 进程是**只读**的，且官方明确不适合大体积内容。

## 现代 API 中资源 Hook 移除后的替代方案

`libxposed/api` **已正式且永久移除**传统 `XC_InitPackageResources` / `XResources` 资源 Hook（官方明确说明资源 Hook 维护成本过高且问题极多）。当需求涉及“修改宿主文案、颜色、图标、布局或资源值”时，不要臆造 `onInitPackageResources`，而应在 `onPackageReady` 中改用标准 Java/Kotlin 方法 Hook：

| 目标场景 | 现代 `libxposed` 替代 Hook 点 | 注意事项 |
| --- | --- | --- |
| 拦截特定字符串 / 布尔 / 颜色资源读取 | Hook `android.content.res.Resources` 的 `getString(int)`、`getText(int)`、`getBoolean(int)`、`getColor(int, Resources.Theme)`、`getInteger(int)` 等 | 通过 `Resources.getResourceEntryName(id)` 或 `getResourceName(id)` 匹配资源名（跨版本比硬编码 `0x7f...` ID 更稳），注意先检查 `id != 0` 并用 `try-catch (Resources.NotFoundException)` |
| 替换 Drawable / 图片资源 | Hook `Resources.getDrawable(int, Theme)` 或直接 Hook 目标业务控件的 `ImageView.setImageDrawable` / `setImageResource` | 若替换模块内置 Drawable，注意不同进程无法直接用宿主资源 ID 读取模块资源，需从模块 APK 路径（`moduleApplicationInfo.sourceDir`）自建 `AssetManager` / `BitmapFactory` 解码 |
| 修改 XML 布局 / View 树 | Hook 目标 `Activity.onCreate` / `Fragment.onViewCreated` / `LayoutInflater.inflate(...)` 或具体 View 的构造方法 / `onFinishInflate` | 根据 View ID 名称（`resources.getResourceEntryName(view.id)`）定位子控件并调整属性、显隐或点击监听，比全局替换布局 XML 更少受宿主混淆或资源表差异影响 |
| 宿主使用 Jetpack Compose | 资源 ID 仍走 `Resources` / `Context.getString`；纯 UI 组件结构需结合 DexKit 定位目标 Composable 函数或状态对象后 Hook | Compose 无运行时 XML View 树，`LayoutInflater` Hook 对 Compose 渲染区域无效 |
