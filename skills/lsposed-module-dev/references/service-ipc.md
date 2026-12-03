# Service IPC：远程配置、文件、动态 Scope 与热重载触发

本页依据 `libxposed/service`（`102.0.0` / `master@0cfe0a4c`）与 `libxposed/example` 核对，完整源码来源见 [sources-service.json](sources-service.json)。

## 目录

- [版本与权限模型](#版本与权限模型)
- [在模块 App 中绑定 XposedService](#在模块-app-中绑定-xposedservice)
- [Direct Boot 安全规范](#direct-boot-安全规范)
- [RemotePreferences（跨进程配置）](#remotepreferences跨进程配置)
- [RemoteFile（共享文件描述符）](#remotefile共享文件描述符)
- [动态 Scope 管理](#动态-scope-管理)
- [API 102 热重载控制](#api-102-热重载控制)

## 版本与权限模型

- Maven Central 最新已发布版本为 `io.github.libxposed:service:102.0.0`（`master@0cfe0a4c` 将版本字段升至 `102.0.1` 并新增 `directBootAware="true"`，尚未发布至 Maven Central）。
- 与旧版 Xposed 不同，现代模块**不再被自身 Hook**。模块 App 与被 Hook 进程之间不直接建立 IPC，而是分别通过框架中转：
  - **模块 App 侧**（`implementation("io.github.libxposed:service:102.0.0")`）：使用 `XposedServiceHelper` 获取 `XposedService`（具备读写权限）。
  - **被 Hook 进程侧**（`XposedModule` / `XposedInterface`）：使用 `getRemotePreferences`、`listRemoteFiles`、`openRemoteFile`（**只读**权限）。
- 在嵌入式（非完整框架）环境中，`frameworkProperties` 可能不含 `PROP_CAP_REMOTE`，调用远程配置/文件方法可能抛出 `UnsupportedOperationException`；调用前应检查 `(frameworkProperties and PROP_CAP_REMOTE) != 0L`。

## 在模块 App 中绑定 XposedService

`service` 库自带导出的 `XposedProvider`（authority 为 `${applicationId}.XposedService`）。框架在模块 App 启动时通过 `ContentProvider.call("SendBinder", ...)` 把 Binder 投递给 `XposedServiceHelper`。

在自定义 `Application.onCreate()` 中注册监听器，并通过观察者转发给 UI 页面（注意 `onServiceBind` 在多框架共存时可能触发多次；`onServiceDied` 由 `Binder.linkToDeath` 回调，不保证运行在主线程）：

```kotlin
package io.example.lsposedmodule

import android.app.Application
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper
import java.util.concurrent.CopyOnWriteArraySet

class App : Application(), XposedServiceHelper.OnServiceListener {
    companion object {
        @Volatile
        var service: XposedService? = null
            private set

        private val listeners = CopyOnWriteArraySet<(XposedService?) -> Unit>()

        fun addListener(listener: (XposedService?) -> Unit) {
            listeners.add(listener)
            listener(service)
        }

        fun removeListener(listener: (XposedService?) -> Unit) {
            listeners.remove(listener)
        }
    }

    override fun onCreate() {
        super.onCreate()
        XposedServiceHelper.registerListener(this)
    }

    override fun onServiceBind(service: XposedService) {
        App.service = service
        listeners.forEach { it(service) }
    }

    override fun onServiceDied(service: XposedService) {
        if (App.service === service) {
            App.service = null
            listeners.forEach { it(null) }
        }
    }
}
```

## Direct Boot 安全规范

依据 `libxposed/service` `master@0cfe0a4c` 的 `XposedProvider`（`android:directBootAware="true"`）与文档：

- 设备重启后**首次解锁前**，框架就可能拉起 `XposedProvider` 并调用 `Application.onCreate()` 与 `onServiceBind()`。
- 因此 `Application.onCreate()` 与服务监听回调**不得**无条件访问凭据加密存储（CE，如默认 `SharedPreferences`、默认 `filesDir`、Room 默认路径），否则会崩溃。
- 若启动早期确需本地存储，改用 `context.createDeviceProtectedStorageContext()`（DE 存储）；常规配置直接走 `XposedService.getRemotePreferences` 或用 `UserManager.isUserUnlocked()` 判定后再读写 CE 存储。

## RemotePreferences（跨进程配置）

| 侧 | 方法 | 权限与行为 |
| --- | --- | --- |
| 模块 App 侧 | `service.getRemotePreferences(group)` / `service.deleteRemotePreferences(group)` | 返回可读写 `SharedPreferences`（`RemotePreferences`），`commit()` / `apply()` 同步回写框架数据库 |
| 被 Hook 进程侧 | `module.getRemotePreferences(group)` | 返回**只读** `SharedPreferences`，支持 `registerOnSharedPreferenceChangeListener` 实时监听模块配置变更 |

要点与陷阱：

- **不要用热重载同步配置**：`XposedService.hotReloadModule` 注释明确指出，配置修改应走 `getRemotePreferences` + `OnSharedPreferenceChangeListener`。
- **避免存入大体积数据**：`RemotePreferences` 底层通过 Binder `Bundle` 传输 `Serializable` `Map`，不适合存储大列表（如 DexKit 缓存结果）；大内容应走 `RemoteFile` 或模块自行序列化到宿主私有目录。
- **注意 `targetSdk >= 30` 清空监听差异**：`RemotePreferences` 在 `clear()` 时会根据 `targetSdk` 决定是否触发 `key == null` 的 `onSharedPreferenceChanged`，监听器中对 `key` 应判空。
- **保留监听器强引用**：`RemotePreferences` 内部使用 `WeakHashMap` 保存 `mListeners`；在宿主或模块端注册 `registerOnSharedPreferenceChangeListener` 时，将监听器保存为模块实例成员，避免匿名捕获 lambda 被 GC 回收导致监听失效。

## RemoteFile（共享文件描述符）

适合在模块 App 与被 Hook 进程间共享较大的只读配置、规则或资源文件（底层由框架管理存储在模块共享目录，返回 `ParcelFileDescriptor`）：

- **文件名约束**：`name` **不得**包含路径分隔符（`/`、`\`）以及 `.` 或 `..`，否则直接拒绝或抛 `FileNotFoundException` / `RemoteException`。
- **模块 App 侧**：`service.listRemoteFiles()`、`service.openRemoteFile(name)`（文件不存在时自动创建，可写）、`service.deleteRemoteFile(name)`。
- **被 Hook 进程侧**：`module.listRemoteFiles()`、`module.openRemoteFile(name)`（只读，不存在抛 `FileNotFoundException`）。使用完务必通过 `.use { ... }` 关闭描述符避免 fd 泄漏。

## 动态 Scope 管理

当模块需要让用户从模块内置 UI 申请激活目标包名时（且 `module.prop` 未设置 `staticScope=true` 锁定作用域）：

```kotlin
service.requestScope(listOf("com.example.target"), object : XposedService.OnScopeEventListener {
    override fun onScopeRequestApproved(approved: List<String>) {
        // 可能在 Binder 线程回调，更新 UI 需切回主线程
    }

    override fun onScopeRequestFailed(message: String) {
        // 用户拒绝或受 staticScope 限制
    }
})
```

还可调用 `service.getScope()` 查询当前已勾选包名，或 `service.removeScope(packages)` 移除作用域（注意：若 `staticScope=true` 且 `scope.list` 非空，框架服务端会拒绝越界申请）。

## API 102 热重载控制

在模块 App 升级安装后，如需手动向运行中的目标进程触发代码热重载（而非等待重开目标应用）：

1. 必须先用 `if (service.apiVersion >= XposedService.API_102)` 保护调用（否则触发 `XposedNewApi` Lint 错误或低版本框架抛出 `UnsupportedOperationException`）。
2. 调用 `service.runningTargets` 获取 `List<HookedTarget>`：每个对象含 diagnostic 字段 `uid`、`pid`、`processName`、`loadedVersionCode` 以及状态 `state`（`UP_TO_DATE`、`STALE`、`RELOADING`、`FAILED`）。**不要用 `pid` 自己构造标识**，直接把取到的 `HookedTarget` 传给 `hotReloadModule`。
3. 调用 `service.hotReloadModule(target, extrasBundle, callback)`：
   - `extrasBundle` 只允许放无类加载器依赖的值（基本类型、String、数组、系统 `Bundle`），禁止放模块自定义 `Parcelable` / `Serializable`。
   - `HotReloadCallback.onHotReloadResult(target, result)` 可能在 Binder 线程运行，更新 UI 前切回主线程。
   - 结果状态 `result.status`：`SUCCEEDED`、`FAILED`（`result.message == null` 表示旧代 `onHotReloading` 返回了 `false`；非空为异常诊断信息）、`UNSUPPORTED`（例如多 Java 入口类或全部入口已 `detach`）、`IN_PROGRESS`、`PROCESS_DIED`。
