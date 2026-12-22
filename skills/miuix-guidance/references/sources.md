# 来源与版本边界

- 核对日期为 2026-12-10，技能版本为 1.8.0。
- 官方仓库：[compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix)。
- 固定参考 [v0.9.5-rc06 的提交 5c732e1](https://github.com/compose-miuix-ui/miuix/tree/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e)。
- 官方 [中文快速开始](https://compose-miuix-ui.github.io/miuix/zh_CN/guide/getting-started)。
- 源文件、Git blob SHA、SHA-256 与参考资料映射见 [sources.json](sources.json)。

稳定版为 `0.9.4`。`BuildConfig.kt` 的基础版本为 `0.9.5`，当前候选发布坐标带 `-rc06` 后缀。Maven Central 的 UI、Preference、Nav、Glass、Material、Icons Symbol、Blur、Window 八个模块均有 RC 6 构件。RC 4 起 iOS/macOS/js/wasmJs 构件以 Kotlin Archive 随根坐标发布，Android AAR 与 Desktop JAR 单独发布。RC 6 的 Glass Android AAR 声明最低 API 24，传递依赖的 Blur AAR 声明最低 API 33。 [稳定版](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.4) · [RC 6 发布](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc06) · [Maven Central](https://repo.maven.apache.org/maven2/top/yukonga/miuix/kmp/miuix-ui/0.9.5-rc06/)

在线文档可能对应其他提交。进行迁移或查找缺失 API 时，通过来源清单打开固定源码，并用实际构件与目标平台的编译结果确认。

设置页和背景采样示例已在独立 Desktop JVM 工程中使用 Kotlin 2.5.0、Compose Multiplatform 1.13.0 与 Maven Central 的 `0.9.5-rc06` 构件编译通过。设备交互和 GPU 渲染请在目标平台验证。

## 资料更新

RC 5 到 RC 6 有 13 个提交，原 54 项固定来源中 12 项内容变化。新增普通底栏、玻璃底栏、共享 Insets 和越界回弹实现 4 项来源。主要变化包括 `rememberLayerBackdrop` 移除 `onDraw` 并避免背景自采样、底部导航栏 Insets 统一、Pager 无障碍操作恢复、`GlassTabRow` 边缘阴影修复，以及 `MiuixOverscrollEffect(clipToBounds)`。 [提交对比](https://github.com/compose-miuix-ui/miuix/compare/v0.9.5-rc05...v0.9.5-rc06) · [迁移](troubleshooting.md)

2026-12-17 复查：`main@25f832fc` 领先已采用的 [v0.9.5-rc06](https://github.com/compose-miuix-ui/miuix/commit/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e) 九个提交，无新标签，稳定版仍为 `0.9.4`，Maven Central 最新发布仍为 `0.9.5-rc06`。库代码为两项未发布改进：squircle 渲染平滑末端圆角（`b2c4c115`，清单 58 项中 `docs/zh_CN/guide/squircle.md` 与 `gradle/libs.versions.toml` 在该区间有变化）与图标新增 `InfoFill` 变量符号（`301cdfcc`）；其余为示例 About 图标平滑圆角、主题模式插图 Monet 预览、nucleus 3.0.7、Gradle 9.9.4 与 ktlint compose 规则 0.7.0 升级。按既定惯例保留 rc06 快照锁与示例依赖，以上改进不宣称 rc06 已包含。 [提交对比](https://github.com/compose-miuix-ui/miuix/compare/v0.9.5-rc06...main)

2026-12-22 复查：`main@b316aa37` 又领先 `25f832fc` 二十九个提交（12-18 ~ 12-21），无新标签，Maven Central 最新发布仍为 `0.9.5-rc06`。导航玻璃组件有一组未发布的 insets 修正：Glass 导航轨与玻璃顶栏 insets 对齐（`b377ea89`）、展开的 Glass 导航轨尊重底部 insets（`3f4bd3ec`）、导航栏底部间距对齐（`797f6c2e`）、底部间隙改由屏幕圆角半径推导（`ac88df87`，#546），对应清单 58 项中 7 项来源变化（`GlassNavigationBar.kt`、`GlassTopAppBar.kt`、四篇玻璃组件中文文档与 `gradle/libs.versions.toml`）。其余库代码：squircle 路径保证凸性并缓存角轮廓（#530）、颜色滑块支持点按选择与移动动画、`GlassSearchOverlay` 查询状态可提升（#540）、玻璃下拉组件统一构建（#543）、新增 miuix 图标（#545）、Android 对话框系统栏外观随主题（#534）；另修 Snackbar 关闭方向、NumberPicker 间距、滑块偏好值对齐，依赖升级 nucleus 3.0.9 与 activity-compose 1.13.1。rc06 指南所述底部导航栏 Insets 行为按发布构件仍然成立；以上修正不宣称 rc06 已包含，快照锁与示例依赖不动。 [提交对比](https://github.com/compose-miuix-ui/miuix/compare/25f832fc...main)

在维护仓库中，现有抓取工具支持此技能的 manifest。以下命令将固定源文件下载到新的缓存目录并验证 blob；缓存不分发：

```bash
python scripts/fetch_sources.py --manifest skills/miuix-guidance/references/sources.json --output .cache/miuix-sources-5c732e1
```

更新快照时用 `--ref` 指定发布标签或分支，并写入新的缓存目录。核对变更、实际发布坐标、Android AAR 和示例后，同步提交、日期与来源清单。安装后的技能可直接按清单访问固定源码。

## 许可

Miuix 原始资料和源码采用 Apache-2.0，原始作者保留权利；许可正文见 [LICENSE-APACHE-2.0.txt](../LICENSE-APACHE-2.0.txt)。本仓库重新整理的技能采用 AGPL-3.0-or-later，见 [LICENSE.txt](../LICENSE.txt) 和 [NOTICE.txt](../NOTICE.txt)。本包不包含上游字体、图标二进制或完整源码快照。
