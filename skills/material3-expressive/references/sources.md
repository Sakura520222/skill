# 版本与来源

- 核对日期为 2026-12-17，技能版本为 `1.0.0`。
- AndroidX Compose Material 3 稳定基线 `1.5.0`（发布提交 `919e948eaa351c590e7e6fc89d4014fad7a6e78c`，此前为稳定清单的固定源码）。 [发布说明](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0)
- 2026-12-17 起 `sources.json` 与 `sources-alpha.json` 都改锁 `androidx-main` 当前提交 `cfbc9e055c7827d5b30008d3999ab783ffef4b02`：上游自 12-05 快照以来 `compose/material3/material3` 路径有 40 个新提交、无新发布，源码快照随开发分支推进，发布基线仍为 `1.5.0` 与 `1.6.0-alpha02`。 [AndroidX 固定源码](https://android.googlesource.com/platform/frameworks/support/+/cfbc9e055c7827d5b30008d3999ab783ffef4b02/compose/material3/)
- Git blob 与 SHA-256 校验值见 [稳定版来源清单](sources.json) 和 [预览版来源清单](sources-alpha.json)。在线 API 参考可能包含更新版本，消费项目以实际构件和同版本源码为准。

已检查 Google Maven 的 Material 3 Android AAR Manifest、AAR metadata 和发布源码包，并核对 BOM `2026.11.01` 及其选中的 Compose UI `1.13.0` 的 compile SDK 要求。 [Material 3 1.5.0 模块元数据](https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3-android/1.5.0/material3-android-1.5.0.module) · [1.6.0-alpha02 模块元数据](https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3-android/1.6.0-alpha02/material3-android-1.6.0-alpha02.module) · [BOM POM](https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.11.01/compose-bom-2026.11.01.pom)

2026-12-17 刷新：两份清单全部 22 + 3 项来源在 `androidx-main` 新提交下重新抓取并校验 Git blob，稳定清单 19 项、预览清单 0 项内容变化。开发分支值得注意的 API 变化（均未进入已发布版本，指南仍以 `1.5.0` 已发布签名为准）：新增 `FloatingNavigationBarItem`；`FilledNavigationItem` 更名为 `FullIndicatorNavigationItem`；`SearchBar` 新增 `SearchBarWidth.adaptive` 并修复 docked 弹出 RTL 对齐、收起宽度与展开期间尺寸；material-ripple 余留 API 标记弃用；`CarouselParallaxScrollEffect` 提升为稳定 API；新增 `ComponentStyleScope` 基础样式作用域。上述名称未出现在本技能参考文档中，无需改写指南正文。 [提交列表](https://github.com/androidx/androidx/commits/cfbc9e055c7827d5b30008d3999ab783ffef4b02/compose/material3/material3)

[同步状态页示例](../assets/ExpressiveSyncScreen.kt) 使用 Google Maven 上的 Material 3 `1.5.0`，已在独立 Android 消费模块通过 Debug 构建、AAR 元数据检查和 Lint。配置使用 AGP `9.5.1`、Compose Compiler 插件 `2.4.21` 和 `compileSdk 37`。设备上的交互、辅助功能和外观尚未运行验证。

## 更新参考资料

在维护仓库根目录，用固定提交下载源文件并验证 Git blob：

```bash
python scripts/fetch_sources.py --manifest skills/material3-expressive/references/sources.json --output .cache/material3-expressive-androidx-main
python scripts/fetch_sources.py --manifest skills/material3-expressive/references/sources-alpha.json --output .cache/material3-expressive-androidx-main-alpha
```

更换版本时，用 AndroidX 发布说明或 `androidx-main` 分支头确定提交，通过 `--ref` 指定该提交并写入新的缓存目录。核对发布构件、函数签名和注解后同步参考资料、示例和快照元数据。缓存和上游源码包留在维护环境。

AndroidX 源码采用 [Apache-2.0](../LICENSE-APACHE-2.0.txt)。本技能的整理文档和示例采用 [AGPL-3.0-or-later](../LICENSE.txt)。 [来源声明](../NOTICE.txt)
