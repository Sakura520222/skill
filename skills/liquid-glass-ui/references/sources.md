# Liquid Glass UI 版本与来源

- 核对日期为 2026-12-08，技能版本为 `1.1.0`。
- 固定至 `bilalgursen/liquid-glass` 提交 `54339a38f2c8df4fd52243ece1e813cc4eeeaa86`，文档 `src/docs/content.ts` 最新变更版为 `3.2.4`（2026-12-08）。`package.json` 版本字段仍是 `3.1.5`，远端没有发布 tag，不能将文档号当成 npm 发布版。[固定源码](https://github.com/bilalgursen/liquid-glass/tree/54339a38f2c8df4fd52243ece1e813cc4eeeaa86)
- 官方站点与注册表：[官方文档](https://liquidglass.onemorethink.dev/docs) · [中文文档](https://liquidglass.onemorethink.dev/zh/docs) · [Registry 索引](https://liquidglass.onemorethink.dev/r/registry.json)
- 来源文件、Git blob SHA、SHA-256 与对应参考文档映射见 [sources.json](sources.json)。

本轮逐文件比较原清单 42 项，4 项变化，旧组件 / 引擎源码未变；新增核对 `glass-date-reel.tsx`，共 43 项固定来源。在线注册表经网页工具核对为 21 项（20 个组件 / 功能加整套入口），整套 37 个源文件；Python 直连现场返回 403，未运行安装或浏览器交互，不能据此宣称现场所有文件与固定提交字节一致。确认如下事实：

- 运行时组件通过 `shadcn` CLI 拉取或手工拷贝至项目 `components/liquid-glass/`，依赖 `@ui-sdk/core@0.1.0-beta.13` 与 `@ui-sdk/react@0.1.0-beta.13`（其中 `action-button`、`badge`、`slide-to-confirm`、`card`、`sweep` 5 项零第三方运行时依赖）；`controls/*` 自 `3.0.19` 起已迁至原生 WebGL2，不再依赖 `three`。
- 与同提交里略滞后的上游 `skills/liquid-glass/SKILL.md` 相比，本指南根据 `src/docs/content.ts` 与组件源码补齐了 `3.1.0` 新增的 `GlassInput` / `GlassInputError`、准确导入路径分离与 `three` 移除变更。

## 更新参考资料

`3.2.0` 新增日期 / 时间滚轮，`3.2.3` 修复页面语言同步与 iPhone 选区显示，`3.2.4` 仅改变演示按钮颜色。上游 Skill 将 `shadcn` 固定为 `4.24.1` 并明确示例文案 / 数据 / URL 只是占位。本地保留中文结构、精确导入路径、依赖矩阵和运行验证边界，仅同步相关指导，不复制营销文案或整套英文 Skill。

在技能维护仓库根目录运行以下命令，将固定来源下载到新缓存目录并校验 Git blob：

```bash
python scripts/fetch_sources.py --manifest skills/liquid-glass-ui/references/sources.json --output .cache/liquid-glass-sources-54339a38
```

更新时可用 `--ref` 解析更新后的发布标签或提交，并指定新的缓存目录；核对新增/变更组件及依赖后，再同步更新 `sources.json`、技能文档与元数据。

上游版权与组件归属（含 `glass-wave-model.ts` / `glass-wave-renderer.ts` 中所包含的 Distortion Waves 归属）见 [NOTICE.txt](../NOTICE.txt)，原项目采用 [MIT](../LICENSE-MIT.txt)，本仓库重新整理的中文技能文档采用 [AGPL-3.0-or-later](../LICENSE.txt)。
