# Liquid Glass UI 版本与来源

- 核对日期为 2026-12-17，技能版本为 `1.2.0`。
- 固定至 `bilalgursen/liquid-glass` 默认分支提交 `eb79ea775ff7f099145a2731c4468dc756337fbf`，文档 `src/docs/content.ts` 最新变更版为 `3.4.26`（2026-12-16）。上游无发布 tag，`package.json` 与 Registry JSON 均无版本字段，不能将文档号当成 npm 发布版。[固定源码](https://github.com/bilalgursen/liquid-glass/tree/eb79ea775ff7f099145a2731c4468dc756337fbf)
- 官方站点与注册表：[官方文档](https://liquidglass.onemorethink.dev/docs) · [中文文档](https://liquidglass.onemorethink.dev/zh/docs) · [Registry 索引](https://liquidglass.onemorethink.dev/r/registry.json)
- 来源文件、Git blob SHA、SHA-256 与对应参考文档映射见 [sources.json](sources.json)。

从前一源码锁 `54339a38` 到当前默认分支头共 98 个提交，原 43 项来源中 25 项内容变化；新增核对 `glass-carousel.tsx` 与 `glass-counter.tsx`，共 45 项。在线注册表经网页工具核对：整套 `liquid-glass.json` 现含 38 个源文件（新计入 `glass-counter.tsx`），`GlassCarousel` 未入注册表；Python 直连现场返回 403，未运行安装或浏览器交互，不能据此宣称现场所有文件与固定提交字节一致。主要变化如下：

- `3.4.0` 新增 `GlassCarousel`（横向 / 纵向滑片浏览，邻居片缩小变暗，圆点胶囊与玻璃前后钮，`interval` 自动播放），`3.4.7` / `3.4.8` 新增 `GlassCounter` 数字滚轮并接管 `RangeSlider` 读数，上游演示移除 `@number-flow/react`。`GlassCounter` 随整包注册表分发，`GlassCarousel` 仅在整目录拷贝的源码中。
- `RangeSlider` 新增 `lensScale` 并与方向键共用步进；`GlassMenu` 打开动画带 iOS 26 式速度感；`GlassSelect` 长列表更早进入滚动；`GlassTabs` / `GlassLens` 支持纵向列表拖拽；`sweepPage` 浅色页面自动换更亮着色、光带先聚拢再扫出且等待期间不再持续前倾页面；`dom-snapshot` 不再绘出关闭的 `<details>` 与 `content-visibility: hidden` 内容、单渐变 `mask` 可被识别。
- 运行时依赖仍为 `@ui-sdk/core@0.1.0-beta.13` 与 `@ui-sdk/react@0.1.0-beta.13`（`action-button`、`badge`、`slide-to-confirm`、`card`、`sweep` 5 项零第三方运行时依赖）；上游 README 宣布 Vue、Svelte、Solid、Angular 支持在途，均未可用。

## 更新参考资料

本轮按文档变更版 `3.2.5`–`3.4.26` 的变更清单与组件源码同步导入路径速查、依赖矩阵、组件 Props 表与 `dom-snapshot` 边界；上游 Skill 将 `shadcn` 固定为 `4.24.1` 并明确示例文案 / 数据 / URL 只是占位。本地保留中文结构、精确导入路径、依赖矩阵和运行验证边界，仅同步相关指导，不复制营销文案或整套英文 Skill。

在技能维护仓库根目录运行以下命令，将固定来源下载到新缓存目录并校验 Git blob：

```bash
python scripts/fetch_sources.py --manifest skills/liquid-glass-ui/references/sources.json --output .cache/liquid-glass-sources-eb79ea77
```

更新时可用 `--ref` 解析更新后的发布标签或提交，并指定新的缓存目录；核对新增/变更组件及依赖后，再同步更新 `sources.json`、技能文档与元数据。

上游版权与组件归属（含 `glass-wave-model.ts` / `glass-wave-renderer.ts` 中所包含的 Distortion Waves 归属）见 [NOTICE.txt](../NOTICE.txt)，原项目采用 [MIT](../LICENSE-MIT.txt)，本仓库重新整理的中文技能文档采用 [AGPL-3.0-or-later](../LICENSE.txt)。
