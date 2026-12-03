# Native Hook（native_init.list）、JNI 与 Zygisk 边界

本页依据 `libxposed/api`（`package-info.java`、`XposedModuleInterface.java`）与 `JingMatrix/Vector` 现代框架实现（`native_api.h`、`native_api.cpp`、`FileSystem.kt`）核对，来源见 [sources-implementation.json](sources-implementation.json) 与 [sources.md](sources.md)。

## 目录

- [现代 Native Hook 机制](#现代-native-hook-机制)
- [META-INF/xposed/native_init.list 与加载时机](#meta-infxposednative_initlist-与加载时机)
- [NativeAPIEntries ABI 与 C++ 最小示例](#nativeapientries-abi-与-c-最小示例)
- [JNI_OnLoad、打包与 system_server SELinux 限制](#jni_onload打包与-system_server-selinux-限制)
- [热重载（API 102+）下的 Native 清理纪律](#热重载api-102-下的-native-清理纪律)
- [与 Zygisk 模块的边界与配合](#与-zygisk-模块的边界与配合)

## 现代 Native Hook 机制

现代 `libxposed` 模块同样支持由框架提供的进程内 Native Inline Hook 基础设施（底层通常由 Dobby 驱动）。框架在目标进程中 Hook 动态链接器的 `do_dlopen`：

1. 框架在实例化模块入口类**之前**记录 `native_init.list` 中的 `.so` 文件名；
2. 当你的模块 Java/Kotlin 代码通过 `System.loadLibrary(...)` 加载该 `.so` 时，框架拦截到 `do_dlopen`；
3. 框架通过 `dlsym(handle, "native_init")` 找到并调用你导出的 `native_init(const NativeAPIEntries *entries)`；
4. 你的 `native_init` 保存 `hook` / `unhook` 函数指针，对已加载的系统库执行 Hook，并返回一个 `NativeOnModuleLoaded` 回调；
5. 之后目标应用每次通过 `dlopen` 加载新 `.so` 时，框架都会调用该回调，传入库路径 `name` 和句柄 `handle` 供 `dlsym` 后置 Hook。

**重要限制**：如果目标应用绕过系统 `dlopen` 自行实现动态库映射，框架的 `do_dlopen` 回调不会收到该自定义加载事件。

## META-INF/xposed/native_init.list 与加载时机

- **现代路径**：将需要触发 `native_init` 的 `.so` 文件名放在 **`src/main/resources/META-INF/xposed/native_init.list`**（每行一个带前缀和后缀的文件名，例如 `libmymodule.so`），**不要**使用旧版 `assets/native_init`。
- **仍需显式加载**：仅仅把文件名写进 `native_init.list` **不会**自动加载你的 `.so`。你必须在模块 Java/Kotlin 代码（如 `onModuleLoaded`、`onPackageReady` 或 `onSystemServerStarting`）按目标进程筛选后显式调用 `System.loadLibrary("mymodule")`。
- **只需普通 JNI 时不要加进 `native_init.list`**：如果你的 `.so` 只提供普通 JNI 函数（如 `libdexkit.so`）而不需要框架的 `NativeAPIEntries` 并未导出 `native_init`，不要把它写进 `native_init.list`，否则不仅白白增加 `do_dlopen` 检查开销，还会触发警告日志。

## NativeAPIEntries ABI 与 C++ 最小示例

根据框架实现（`version = 2`），传给 `native_init` 的结构体按 C ABI 布局为 3 个成员（模块侧头文件可定义等价结构体，成员名如 `hook_func` / `unhook_func` 或 `hookFunc` / `unhookFunc` 不影响 C ABI 偏移）：

```cpp
#include <cstdint>
#include <cstring>
#include <dlfcn.h>
#include <jni.h>

// 返回 0 表示成功
using HookFunType = int (*)(void *func, void *replace, void **backup);
using UnhookFunType = int (*)(void *func);
using NativeOnModuleLoaded = void (*)(const char *name, void *handle);

struct NativeAPIEntries {
    uint32_t version;
    HookFunType hook_func;
    UnhookFunType unhook_func;
};

static HookFunType g_hook_func = nullptr;
static UnhookFunType g_unhook_func = nullptr;

static int (*orig_target_fn)(int) = nullptr;
static int fake_target_fn(int x) {
    return orig_target_fn(x) + 1;
}

static void on_library_loaded(const char *name, void *handle) {
    if (name == nullptr || handle == nullptr) return;
    const size_t len = std::strlen(name);
    const char *suffix = "/libtarget.so";
    const size_t slen = std::strlen(suffix);
    if (len >= slen && std::strcmp(name + len - slen, suffix) == 0) {
        if (void *sym = dlsym(handle, "target_fn")) {
            g_hook_func(sym, reinterpret_cast<void *>(fake_target_fn),
                        reinterpret_cast<void **>(&orig_target_fn));
        }
    }
}

extern "C" [[gnu::visibility("default")]] [[gnu::used]]
NativeOnModuleLoaded native_init(const NativeAPIEntries *entries) {
    if (entries == nullptr || entries->hook_func == nullptr) {
        return nullptr;
    }
    g_hook_func = entries->hook_func;
    g_unhook_func = entries->unhook_func;
    // 在此处可立即 Hook 已在进程内的系统库（如 libc）；注意不要修改 entries 指向的内存（只读保护）
    return on_library_loaded;
}
```

注意点：
- 框架将 `NativeAPIEntries` 所在内存页设为**只读**（`PROT_READ`），绝对不要尝试写入 `entries` 指针指向的结构体成员。
- `native_init` 必须带 `extern "C"` 与 `[[gnu::visibility("default")]] [[gnu::used]]`，防止链接器裁剪或 C++ 名称修饰导致 `dlsym(handle, "native_init")` 失败；CMake 开启版本脚本（version script）隐藏符号时也必须保留 `native_init` 和 `JNI_OnLoad` 导出。

## JNI_OnLoad、打包与 system_server SELinux 限制

- **`native_init` 与 `JNI_OnLoad` 的先后顺序**：框架在 `do_dlopen` 内部拦截并调用 `native_init`，此时 ART 尚未走完 `LoadNativeLibrary` 的 `JNI_OnLoad` 回调，所以 `native_init` 中还没有 `JavaVM*` / `JNIEnv*`。应在 `native_init` 保存 `g_hook_func`，若需获取 `JavaVM*` 或 Hook `JNIEnv` 函数表，在随后触发的 `JNI_OnLoad(JavaVM *vm, void *)` 中处理。
- **APK 打包与 ABI**：`libxposed` 要求 `minSdk >= 26`，保持 AGP 默认 `useLegacyPackaging = false`（不压缩、页对齐打包 `.so`），`AndroidManifest.xml` 的 `<application>` 按需配置 `android:extractNativeLibs="false"`；若模块可能加载进与自身主 ABI 不同的兼容进程，按需随模块打包对应 ABI（`arm64-v8a` / `armeabi-v7a` 等）或配置 `android:multiArch="true"`。
- **`system_server` 加载 `.so` 的 SELinux 陷阱**：普通应用进程可以直接从 `/data/app/...`（`apk_data_file`）`dlopen` 未压缩的 `.so`，但 **`system_server` 被 AOSP SELinux 禁止将 `apk_data_file` 映射为可执行内存**。现代框架（如 Vector `FileSystem.stageNativeLibraries`）会在注入 `system_server` 时把模块 `.so` 复制到 `/data/adb/lspd/.../lib/<pkg>` 并打上 `u:object_r:xposed_data:s0` 标签放到 `librarySearchPath` 首位。若目标框架较旧且未实现 `system_server` native staging，在 `onSystemServerStarting` 中调用 `System.loadLibrary` 会因 `avc: denied` 失败。

## 热重载（API 102+）下的 Native 清理纪律

根据 `XposedModuleInterface.onHotReloading` / `onHotReloaded` 官方规范与框架源码：

- 框架在热重载时**不会**调用 `UnregisterNatives`、`JNI_OnUnload` 或 `dlclose`，也**不会**从内部列表注销已记录的 `native_init.list` 回调。
- 一旦旧Java类加载器引用清空，但旧模块启动的 Native 线程仍在运行、Native Hook 未通过 `unhook_func` 还原、或 `JNIEnv` 全局引用仍指向旧类加载器对象，后续运行时卸载 `.so` 或回调旧函数指针将**直接导致进程崩溃或未定义行为**。
- **硬性准则**：
  - 若模块能在 `onHotReloading(param)` 返回 `true` 前完整停止所有自建 Native 线程、调用 `g_unhook_func` 卸载所有 Native Hook、注销自研回调并释放所有指向旧模块对象的 JNI `GlobalRef`，才允许热重载；
  - **否则，模块必须在 `onHotReloading` 返回 `false`（或禁用 `autoHotReload`）**，明确拒绝热重载并让用户通过重启目标进程更新 Native 逻辑。

## 与 Zygisk 模块的边界与配合

- **API 101+ 不再注入 Zygote**：现代 `libxposed` 模块仅加载于 `scope.list` 指定的目标应用进程与（在声明 `system` 且框架支持时）`system_server`，不存在传统 `IXposedHookZygoteInit`。
- **何时需要独立 Zygisk 模块**：只有需要在 `zygote` fork 前注入、`nativeSpecializeAppProcess` / `postAppSpecialize` 原生拦截、或面向未被 Xposed 注入的底层原生进程时，才属于独立 **Zygisk C++ 模块**（由 Magisk / KernelSU + Zygisk 加载，通过 `module.prop` + `zygisk/*.so` 分发）的职责。
- **协同方式**：若项目同时包含 Zygisk 模块与 LSPosed Java 模块，两者属于**两个独立分发单元**（Root 模块 ZIP vs 模块 APK），可通过模块自有通信信道（如本地文件/Socket/属性，注意 SELinux 上下文与作用域隔离）协作，不要试图在 `libxposed` 模块的 `java_init.list` 中假定 Zygote 阶段可用。
