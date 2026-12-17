# COUI 版本与来源

- 核对日期为 2026-12-17，技能版本为 `1.1.0`。
- 发布基线为 COUI `2.3.0`，固定至 `v2.3.0` 对应的提交 `4b87ffbfca58a8d5faa3952a9c34304c3afc0bf5`。 [发布说明](https://github.com/suqi8/coui/releases/tag/v2.3.0) · [固定源码](https://github.com/suqi8/coui/tree/4b87ffbfca58a8d5faa3952a9c34304c3afc0bf5)
- 官方文档 [中文快速开始](https://suqi8.github.io/coui/zh_CN/guide/getting-started) · [组件库](https://suqi8.github.io/coui/zh_CN/components/) · [在线示例](https://suqi8.github.io/coui/example/)
- 来源文件、Git blob SHA、SHA-256 与对应专题见 [sources.json](sources.json)。技能依据官方资料和发布源码重新整理，上游也提供面向 ColorOS 页面制作的 [`coui-app`](https://suqi8.github.io/coui/zh_CN/guide/ai)。

已核对 `2.3.0` 的各模块发布元数据、平台变体及 Android AAR 的最低 API 声明。UI 和 Preference AAR 自身为 23，Blur AAR 为 33。在线文档可能随默认分支更新，消费项目应以实际解析版本为准。 [UI 构件](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-ui/2.3.0/) · [UI Android AAR](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-ui-android/2.3.0/) · [Blur Android AAR](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-blur-android/2.3.0/)

[设置页示例](../assets/NotificationSettings.kt) 已使用 Kotlin `2.4.10`、Compose Multiplatform `1.11.1` 和 Maven Central 的 COUI `2.1.0` 完成 Desktop JVM 编译。示例未使用 `2.2.0` / `2.3.0` 新增或移除的 API，本轮未随 `2.3.0` 重新编译。设备交互及其他平台尚未运行验证。

## 更新参考资料

从前一源码锁 `b279caa2` 到 `v2.3.0` 共 71 个提交，跨越 `v2.2.0` 与 `v2.3.0` 两个发布，原 35 项来源中 22 项内容变化，清单项数不变。`2.2.0` 按 ColorOS 17 校准：Android 文本改用系统字体、深色风格由 `DarkStyle` 控制、阴影按 libhwui 方式绘制；`2.3.0` 移除 Chip 家族的 `materialEffect`（`ChipTab` 保留），新增 `LocalPanelMaterialBlur`、`rememberLayerBackdrop(backgroundColor)`、`TopAppBarGlow(scrollOffsetPx)` 与 `LocalMaterialPageColor`，页面模糊录制与滚动性能有明显优化。上轮记在 `coui17` 开发分支的标题栏手势修复已随发布进入快照。本轮未运行设备回归。 [提交对比](https://github.com/suqi8/coui/compare/b279caa210000b00ff011fe935cf3808d5147853...v2.3.0)

在技能维护仓库根目录运行以下命令，将固定来源下载到新缓存目录并校验 Git blob：

```bash
python scripts/fetch_sources.py --manifest skills/coui-guidance/references/sources.json --output .cache/coui-sources-4b87ffb
```

更新时可用 `--ref` 解析发布标签或提交，并指定新的缓存目录。核对模块版本、变体和重要 API 后再同步来源清单、技能元数据和示例。分发包只包含技能文件。

COUI 与其上游 Miuix 的来源归属见 [NOTICE.txt](../NOTICE.txt)，原资料许可为 [Apache-2.0](../LICENSE-APACHE-2.0.txt)，重新整理的技能采用 [AGPL-3.0-or-later](../LICENSE.txt)。
