# 来源、版本基线与维护

快照核对日期：**2026-12-03**。技能版本：**1.0.0**。本技能聚焦**现代 `libxposed` API（API 101 / 102+）与 `libxposed/service` 体系**，不包含传统 `de.robv.android.xposed`（API 82）旧模块开发教程。

## 上游快照与版本基线

| 仓库 | 用途 | 固定提交 | 发布基线 / 说明 | 清单 |
| --- | --- | --- | --- | --- |
| [libxposed/api](https://github.com/libxposed/api) | 现代模块 API 规范与签名 | [`79b75b49`](https://github.com/libxposed/api/commit/79b75b49255a257d38f67bce2e928649dc2fc6c9) | Maven Central 已发布 [`102.0.0`](https://central.sonatype.com/artifact/io.github.libxposed/api/102.0.0)（`45e7c5cf`）；`master` 仅补充 `proceedWith` Javadoc 与入口说明 | [sources.json](sources.json) |
| [libxposed/service](https://github.com/libxposed/service) | 框架 IPC 服务、远程配置与热重载控制 | [`0cfe0a4c`](https://github.com/libxposed/service/commit/0cfe0a4cd099f030f47251a6d5b35e259ec219c8) | Maven Central 已发布 [`102.0.0`](https://central.sonatype.com/artifact/io.github.libxposed/service/102.0.0)（`33189408`）；`master` 含未发布的 `102.0.1` 与 Direct Boot `directBootAware="true"` | [sources-service.json](sources-service.json) |
| [libxposed/example](https://github.com/libxposed/example) | 官方示例模块工程与 R8 规则 | [`b94ee7e5`](https://github.com/libxposed/example/commit/b94ee7e5f53d7039d38446b61605d6fa2a393c8f) | 对应 API 102 示例 | [sources-example.json](sources-example.json) |
| [LuckyPray/DexKit](https://github.com/LuckyPray/DexKit) | 混淆类/方法/字段分析与缓存桥 | [`57701b7f`](https://github.com/LuckyPray/DexKit/commit/57701b7fb0c1d2c20e71c0e8d93ffadac393f145) | Maven Central 已发布 [`2.3.1`](https://central.sonatype.com/artifact/org.luckypray/dexkit/2.3.1) | [sources-dexkit.json](sources-dexkit.json) |
| [JingMatrix/Vector](https://github.com/JingMatrix/Vector) | 现代框架实现核对（加载、`native_init.list`、`system_server` staging） | [`7afa2b83`](https://github.com/JingMatrix/Vector/commit/7afa2b83a37c53403fb06b95045e5875344dd52c) | 仅作行为与 ABI 核对，未复制其 GPL-3.0 实现代码 | [sources-implementation.json](sources-implementation.json) |

### 关键版本与生态边界

- **API 100 已淘汰**：现代框架（如 Vector）已直接拒载声明 `targetApiVersion=100` 的模块（`UnsupportedApi`）；`libxposed/helper` 仓库仍停留在未于 Maven Central 发布的 `api:100` 阶段（`io.github.libxposed:helper` 在 Maven Central 为 404），请勿将其作为当前可用依赖推荐。
- **API 101 vs 102**：`API_101` 移除 Zygote 注入，模块仅加载到作用域进程；`API_102` 新增热重载（`onHotReloading` / `onHotReloaded`）、`detach()`、`HookBuilder.setId()`、`HookHandle.replaceHook()`，并禁止目标 API 102+ 模块访问旧版 `de.robv.android.xposed.*`。
- **Lint 检查**：`io.github.libxposed:api:102.0.0` 与 `service:102.0.0` 通过 `lintPublish` 自动附带 `io.github.libxposed:lint:1.0.0`，检查 `@SinceApi`（`XposedNewApi`）与 `@InternalApi`（`XposedInternalApi`）。

## 验证记录

- 技能内嵌的 [assets/lsposed_module_example/](../assets/lsposed_module_example/) 最小示例工程已使用 `Gradle 9.9.1`、`AGP 9.5.1`、`compileSdk 37` 与 Maven Central 已发布构件 `io.github.libxposed:api:102.0.0`、`io.github.libxposed:service:102.0.0` 通过 `:app:assembleDebug`、`:app:assembleRelease`（含 R8 压缩混淆）及 `:app:lintDebug`（无 `XposedNewApi` / `XposedInternalApi` 错误），并已核对 Release APK 中 `META-INF/xposed/java_init.list` 自动改写与元数据保留。
- 文档中的 C/C++ Native Hook 片段与 DexKit 查询片段依据各自固定上游源码与文档核对，尚未在 Root/Zygisk 真机环境运行测试；真机注入、热重载与 `system_server` 行为仍需在目标设备上验证。

## 资料复核与更新

在 `CherrySakura0321/skill` 仓库根目录使用维护脚本将各清单对应的上游源文件下载到新缓存目录并校验 Git blob SHA（缓存不进入分发包）：

```bash
python scripts/fetch_sources.py --manifest skills/lsposed-module-dev/references/sources.json --output .cache/lsposed-verify/api
python scripts/fetch_sources.py --manifest skills/lsposed-module-dev/references/sources-service.json --output .cache/lsposed-verify/service
python scripts/fetch_sources.py --manifest skills/lsposed-module-dev/references/sources-example.json --output .cache/lsposed-verify/example
python scripts/fetch_sources.py --manifest skills/lsposed-module-dev/references/sources-dexkit.json --output .cache/lsposed-verify/dexkit
python scripts/fetch_sources.py --manifest skills/lsposed-module-dev/references/sources-implementation.json --output .cache/lsposed-verify/impl
```

## 许可

- `libxposed/api`、`libxposed/service`、`libxposed/example` 及 `LuckyPray/DexKit` 文档与客户端 API 采用 **Apache-2.0**，原始作者保留权利，许可正文见 [LICENSE-APACHE-2.0.txt](../LICENSE-APACHE-2.0.txt)（DexKit `Core/` C++ 部分采用 LGPL-3.0，未随本技能分发）。
- `JingMatrix/Vector` 采用 **GPL-3.0**，仅作为公开实现核对依据，技能未包含其源码实现。
- 本技能正文与示例工程采用 **AGPL-3.0-or-later**，见 [LICENSE.txt](../LICENSE.txt) 和 [NOTICE.txt](../NOTICE.txt)。
