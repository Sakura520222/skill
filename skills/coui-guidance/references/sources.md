# COUI 版本与来源

- 核对日期为 2026-12-05，技能版本为 `1.0.0`。
- 发布基线为 COUI `2.1.0`，固定至 `v2.1.0` 对应的提交 `b279caa210000b00ff011fe935cf3808d5147853`。 [发布说明](https://github.com/suqi8/coui/releases/tag/v2.1.0) · [固定源码](https://github.com/suqi8/coui/tree/b279caa210000b00ff011fe935cf3808d5147853)
- 官方文档 [中文快速开始](https://suqi8.github.io/coui/zh_CN/guide/getting-started) · [组件库](https://suqi8.github.io/coui/zh_CN/components/) · [在线示例](https://suqi8.github.io/coui/example/)
- 来源文件、Git blob SHA、SHA-256 与对应专题见 [sources.json](sources.json)。技能依据官方资料和发布源码重新整理，上游也提供面向 ColorOS 页面制作的 [`coui-app`](https://suqi8.github.io/coui/zh_CN/guide/ai)。

已核对 `2.1.0` 的各模块发布元数据、平台变体及 Android AAR 的最低 API 声明。UI 和 Preference AAR 自身为 23，Blur AAR 为 33。在线文档可能随默认分支更新，消费项目应以实际解析版本为准。 [UI 构件](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-ui/2.1.0/) · [UI Android AAR](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-ui-android/2.1.0/) · [Blur Android AAR](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-blur-android/2.1.0/)

[设置页示例](../assets/NotificationSettings.kt) 已使用 Kotlin `2.4.10`、Compose Multiplatform `1.11.1` 和 Maven Central 的 COUI `2.1.0` 完成 Desktop JVM 编译。设备交互及其他平台尚未运行验证。

## 更新参考资料

2026-12-08 复查：`v2.1.0` 仍指向上述固定提交，Maven Central `coui-ui/maven-metadata.xml` 的最新发布仍为 `2.1.0`。默认开发分支 `coui17@2a6ac5478295fee5f086f66da18f5ef770dd430f` 在本清单 35 项来源中只有 `TopAppBar.kt` 变化：导航 / 操作按钮持有手势时禁止标题栏拖拽，避免争抢手势。这是未发布实现修复，不宣称 `2.1.0` 已包含；因此保留发布基线和原清单，不把整个指南改绑开发分支。 [开发源码](https://github.com/suqi8/coui/blob/2a6ac5478295fee5f086f66da18f5ef770dd430f/coui-ui/src/commonMain/kotlin/io/github/suqi8/coui/kmp/basic/TopAppBar.kt)

在技能维护仓库根目录运行以下命令，将固定来源下载到新缓存目录并校验 Git blob：

```bash
python scripts/fetch_sources.py --manifest skills/coui-guidance/references/sources.json --output .cache/coui-sources-b279caa
```

更新时可用 `--ref` 解析发布标签或提交，并指定新的缓存目录。核对模块版本、变体和重要 API 后再同步来源清单、技能元数据和示例。分发包只包含技能文件。

COUI 与其上游 Miuix 的来源归属见 [NOTICE.txt](../NOTICE.txt)，原资料许可为 [Apache-2.0](../LICENSE-APACHE-2.0.txt)，重新整理的技能采用 [AGPL-3.0-or-later](../LICENSE.txt)。
