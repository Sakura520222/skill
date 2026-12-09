# 来源与版本边界

- 核对日期为 2026-12-08，技能版本为 1.7.0。
- 官方仓库：[compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix)。
- 固定参考 [v0.9.5-rc05 的提交 a5e9370f](https://github.com/compose-miuix-ui/miuix/tree/a5e9370f2d553ff5c5c2c559df088a4312b0eced)。
- 官方 [中文快速开始](https://compose-miuix-ui.github.io/miuix/zh_CN/guide/getting-started)。
- 精确源文件、Git blob SHA 与参考资料映射见 [sources.json](sources.json)。

稳定版为 `0.9.4`。`BuildConfig.kt` 的基础版本字段为 `0.9.5`，候选发布坐标带有 `-rc05` 后缀。已在 Maven Central 核对 UI、Preference、Nav、Glass、Icons Symbol、Blur、Material 和 Window；RC 4 起 iOS/macOS/js/wasmJs 构件以 Kotlin Archive 随根坐标发布，Android AAR 与 Desktop JAR 单独发布。RC 5 的 Glass Android AAR 声明最低 API 24，传递依赖的 Blur AAR 声明最低 API 33。 [稳定版](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.4) · [RC 5 发布](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc05) · [迁移说明](troubleshooting.md) · [Maven Central](https://repo.maven.apache.org/maven2/top/yukonga/miuix/kmp/miuix-ui/0.9.5-rc05/)

在线文档可能对应其他提交。进行迁移或查找缺失 API 时，通过来源清单打开固定源码，并用实际构件与目标平台的编译结果确认。

设置页示例已使用 Kotlin 2.5.0、Compose Multiplatform 1.13.0 与 Maven Central 的 `0.9.5-rc04` 构件完成 Desktop JVM 编译。Android、iOS 和实际交互尚未运行。

## 资料更新

本轮比较 RC 4 与 RC 5 的 54 项固定来源，10 项内容变化；补充两项破坏性迁移、统一 Monet 角色映射、玻璃标题模糊与宽屏动效、独立 JVM 的 `-desktop` 坐标说明。已核对 RC 5 的 UI、Preference、Nav、Glass、Material、Icons Symbol、Blur、Window 模块元数据均已在 Maven Central 发布，并实读 Glass / Blur Android AAR 清单（仍为 API 24 / 33）。设置页的历史编译记录仍对应 RC 4，本轮未重新执行 Gradle 或设备交互测试。

2026-12-09 复查：`main@16612b4c` 领先已采用的 [v0.9.5-rc05](https://github.com/compose-miuix-ui/miuix/commit/a5e9370f2d553ff5c5c2c559df088a4312b0eced) 十个提交，无新标签，稳定版仍为 `0.9.4`，Maven Central 最新发布仍为 `0.9.5-rc05`。其中 Glass / 模糊相关属未发布上游改进：Glass 对话框与弹窗动作改用平滑圆角（`b7c4c8b9`）、Glass 搜索顶栏改为按滚动状态渐隐 / 渐出模糊背景带而非线性跟随滚动偏移（`518d714e`）、背景采样跳过祖先捕获层与活跃录制以防 backdrop 自采样，`rememberLayerBackdrop` 移除 `onDraw` 参数改用 `backgroundColor` / `onDrawUnderlay`（`2ff508c5`，破坏性签名变更）、overscroll 层裁剪可通过 `MiuixOverscrollEffect(clipToBounds)` 配置（`fd606f8c`）、节点 detach 后跳过 backdrop 遍历（`aae541d3`）。其余为 Pager 无障碍分页动作修复（`7a8fb178`）、平台 getter 限制注解补齐（`edeec742`）、文档文本框示例迁移到 state-based API（`32fdf043`）、nucleus 3.0.4（`f44e2161`）与 dokka 2.3.1（`16612b4c`）。清单 54 项来源的上游对应文件在该区间有 11 项变化（中文文档页、`gradle/libs.versions.toml` 与 `LayerBackdrop.kt`）；按既定惯例保留 rc05 快照锁与示例依赖，以上改进不宣称 rc05 已包含。

在维护仓库中，现有抓取工具支持此技能的 manifest。以下命令将固定源文件下载到新的缓存目录并验证 blob；缓存不分发：

```bash
python scripts/fetch_sources.py --manifest skills/miuix-guidance/references/sources.json --output .cache/miuix-sources-a5e9370f
```

更新快照时用 `--ref` 指定发布标签或分支，并写入新的缓存目录。核对变更、实际发布坐标、Android AAR 和示例后，同步提交、日期与来源清单。安装后的技能可直接按清单访问固定源码。

## 许可

Miuix 原始资料和源码采用 Apache-2.0，原始作者保留权利；许可正文见 [LICENSE-APACHE-2.0.txt](../LICENSE-APACHE-2.0.txt)。本仓库重新整理的技能采用 AGPL-3.0-or-later，见 [LICENSE.txt](../LICENSE.txt) 和 [NOTICE.txt](../NOTICE.txt)。本包不包含上游字体、图标二进制或完整源码快照。
