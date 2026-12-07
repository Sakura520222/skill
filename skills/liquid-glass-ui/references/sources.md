# Liquid Glass UI 版本与来源

- 核对日期为 2026-12-07，技能版本为 `1.0.0`。
- 上游发布基线为 `bilalgursen/liquid-glass` `3.1.5`（对应 `package.json` 版本字段 `3.1.5` 与官方文档最新变更记录 `2026-12-06`），固定至提交 `6dedc5d0e7f54b04740bf250d82dab23f9f0a72e`。[固定源码](https://github.com/bilalgursen/liquid-glass/tree/6dedc5d0e7f54b04740bf250d82dab23f9f0a72e)
- 官方站点与注册表：[官方文档](https://liquidglass.onemorethink.dev/docs) · [中文文档](https://liquidglass.onemorethink.dev/zh/docs) · [Registry 索引](https://liquidglass.onemorethink.dev/r/registry.json)
- 来源文件、Git blob SHA、SHA-256 与对应参考文档映射见 [sources.json](sources.json)。

已逐一核对上述固定提交下的全部 19 个独立组件与底层引擎源码（`glass-layer.tsx`、`glass-popup.tsx`、`engine.ts`、`dom-snapshot.ts`、`controls/*`、`glass-sweep.ts`、`glass-gather.ts` 等）、`src/docs/content.ts` 文档正文及在线注册表清单 `https://liquidglass.onemorethink.dev/r/registry.json`，确认如下事实：

- 运行时组件通过 `shadcn` CLI 拉取或手工拷贝至项目 `components/liquid-glass/`，依赖 `@ui-sdk/core@0.1.0-beta.13` 与 `@ui-sdk/react@0.1.0-beta.13`（其中 `action-button`、`badge`、`slide-to-confirm`、`card`、`sweep` 5 项零第三方运行时依赖）；`controls/*` 自 `3.0.19` 起已迁至原生 WebGL2，不再依赖 `three`。
- 与同提交里略滞后的上游 `skills/liquid-glass/SKILL.md` 相比，本指南根据 `src/docs/content.ts` 与组件源码补齐了 `3.1.0` 新增的 `GlassInput` / `GlassInputError`、准确导入路径分离与 `three` 移除变更。

## 更新参考资料

在技能维护仓库根目录运行以下命令，将固定来源下载到新缓存目录并校验 Git blob：

```bash
python scripts/fetch_sources.py --manifest skills/liquid-glass-ui/references/sources.json --output .cache/liquid-glass-sources-6dedc5d
```

更新时可用 `--ref` 解析更新后的发布标签或提交，并指定新的缓存目录；核对新增/变更组件及依赖后，再同步更新 `sources.json`、技能文档与元数据。

上游版权与组件归属（含 `glass-wave-model.ts` / `glass-wave-renderer.ts` 中所包含的 Distortion Waves 归属）见 [NOTICE.txt](../NOTICE.txt)，原项目采用 [MIT](../LICENSE-MIT.txt)，本仓库重新整理的中文技能文档采用 [AGPL-3.0-or-later](../LICENSE.txt)。
