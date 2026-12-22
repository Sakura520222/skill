# 收录 Skill 上游维护报告

本报告按轮次累积记录收录 skill 的上游核查、锁定变化与验证结果，随维护提交入库；README「更新与卸载」一节链接到本文件。当前收录项与固定来源以各技能 `references/sources*` 元数据为准。

## 2026-12-22 轮（三仓增量）

检查基线：12-17 同步后的 `origin/main@4a0f1f2`。本轮只触及有新提交的三项；coui-guidance、liquid-glass-ui、lsposed 五仓确认无更新，napcat-api-dev 按约定继续跳过（上游文档源 404）。

| 技能 | 上一轮状态 | 本轮动作 | 说明 |
| --- | --- | --- | --- |
| astrbot-plugin-dev | 锁 `v4.30.5@153d3f11`，master@9959dd5d 领先 19 提交 | 锁不动，sources.md 复查段更新 | master 又 35 提交（12-18 ~ 12-22，现头 `c42c945a`，无新 tag）；12/50 项清单来源有未发布变化 |
| material3-expressive | 两份清单锁 `androidx-main@cfbc9e05` | 快照推进到 `androidx-main@4b2fdd84`（2026-12-22） | material3 路径 20 提交；稳定清单 5/22 项内容变化，预览 0/3；版本 1.0.0 不变 |
| miuix-guidance | 锁 `v0.9.5-rc06@5c732e11`，main@25f832fc 领先 9 提交 | 锁不动，sources.md 追加复查段 | main 又 29 提交（12-18 ~ 12-21，现头 `b316aa37`，无新 tag，Maven Central 仍 rc06）；7/58 项清单来源有未发布变化 |

### astrbot-plugin-dev（仅记录，锁不动）

- 按未发布提交的既有惯例（bf2f7b9、12-17 复查），快照锁与发布基线均不移动；sources.md 的「标签后提交」注记改写为 12-22 复查段。
- 未发布的清单来源变化集中在官方文档：`plugin-new.md` 元数据示例补 `dependencies:` 注释、`plugin-config.md` 新增三个 `_special` 选择器与 `condition` / `readonly` / `show_key` 字段、`ai/models.md` 异步取提供商实例（同步版弃用）、`ai/tools.md` 异步启停工具、`ai/conversations.md` 新增 `fork_conversation()` / `create_event_writer()` 并修正 `ContentPart` 导入路径、`ai/agent.md` 明确 `session_id` 弃用别名行为。
- 行为变化：`tool_loop_agent()` 不再预注入本地网络策略提示，改为工具失败时上报（#12013）。`agent-runtime.md` 既有表述不受影响。
- 上次标记的文档影响已评估：`c42c945a` 的文件访问范围修正位于清单外的 `docs/zh/use/astrbot-agent-sandbox.md`（含 WebUI 权限矩阵文案），技能参考文档未引用文件访问范围概念，无需改写；320e3bcf 的 v4.30 文档双语同步未引入与已发布行为矛盾的表述。技能参考文档未引用本轮新增接口，指南正文不改，SKILL.md / NOTICE.txt / README 技能节均不动（校验器要求 SKILL.md 快照日期与清单快照一致，清单锁未动则保持 2026-12-17）。

### material3-expressive（快照推进）

- 两份清单在 `androidx-main@4b2fdd84` 重新抓取并校验 Git blob：稳定清单 5 项变化（`build.gradle`、`ListItem.kt`、`SearchBar.kt`、`BottomSheet.kt`、`ModalBottomSheet.kt`），预览清单 0 项。
- 20 个提交的开发分支变化（均未发布，指南按 1.5.0 已发布签名不变）：`SearchBarScrollState.overlappedFraction`、`LocalWindowInfo` 替换 `Configuration`、`IconButtonDefaults` 间距修复、`ComposeMaterial3Flags` 移除 BottomSheet / DraggableAnchors / 两个 TimePicker 开关、已发布库对齐 Compose 1.13.1、BottomSheet `predictiveBackProgress` 延迟到 graphicsLayer。新名称未出现在技能参考文档中，组件文档不改。
- 清单格式沿用既有约定：剥离 fetch 生成的空 `url` 字段、LF 行尾；SKILL.md 仅更新 documentation_snapshot 为 2026-12-22。

### miuix-guidance（仅记录，锁不动）

- sources.md 在 12-17 复查段之后追加 12-22 复查段（12-17 段的 9 个提交仍未发布，保留）。
- 玻璃组件 insets 修正（`b377ea89`、`3f4bd3ec`、`797f6c2e`、`ac88df87`）评估结论：rc06 指南所述底部导航栏 Insets 行为按发布构件仍然成立，修正属未发布改进，只记录不宣称。
- 其余未发布变化：squircle 凸性与角轮廓缓存（#530）、颜色滑块点按选择与动画、`GlassSearchOverlay` 查询状态提升（#540）、玻璃下拉统一构建（#543）、新增图标（#545）、对话框系统栏外观（#534）、nucleus 3.0.9 / activity-compose 1.13.1。

### 其他

- README「更新与卸载」一节的维护报告链接锚文本由 2026-12-08 更新为 2026-12-22（本报告随本轮维护首次入库）。
- 提交信息：`docs: record unreleased AstrBot and Miuix changes and advance androidx snapshot`；推送 `Sakura520222/chore-sync-skill-upstreams` 并快进 `origin/main`。

### 验证结果（全部通过）

- `python scripts/validate_skill.py`（默认 + 7 个技能逐个）：全绿。
- `ruff check` / `ruff format --check`：通过。
- `python -m unittest discover -s tests`：15 个测试通过。
- `python scripts/build.py --skill …`（astrbot / m3 / miuix）：3 个包生成。
- `python scripts/smoke_install.py --skill …`（3 个触及技能，真实 npx skills@1.7.4 安装 claude-code + codex 并逐文件比对）：全部通过（astrbot 23 / m3 13 / miuix 11 个文件）。

### 未尽事项

1. napcat-api-dev 维持现状，待上游恢复或 owner 重新决策。
2. material3 清单继续跟随 `androidx-main`；如后续发布 1.6.0-alpha03+，建议把锁定语义迁回发布提交。
3. astrbot / miuix 的未发布增量（会话写入高级接口、异步提供商方法、玻璃 insets 修正等）待随下个发布标签进入快照时并入指南。

---

## 2026-12-17 轮（五仓同步）

在 Orca 工作树 `Sakura520222/chore-sync-skill-upstreams`（基于当时的 `origin/main@a39c6b0`）完成，提交 `4a0f1f2`。

### 锁定变化一览

| 技能 | 旧锁 | 新锁 | 说明 |
| --- | --- | --- | --- |
| astrbot-plugin-dev | `v4.30.4@a5fc0afe`（2026-12-10） | `v4.30.5@153d3f11`（tag 发布 2026-12-16） | 技能 1.9.0 → 1.9.1；快照 2026-12-17 |
| coui-guidance | `b279caa2`（2.1.0 时代，快照 12-05） | `v2.3.0@4b87ffbf`（tag object `21c4129a` 指向提交 `4b87ffbf`，发布 2026-12-16；中间还经过 v2.2.0，12-15） | 技能 1.0.0 → 1.1.0 |
| liquid-glass-ui | `54339a38`（快照 12-08，文档版 3.2.4） | 默认分支 HEAD `eb79ea77`（2026-12-15，文档版 3.4.26） | 技能 1.1.0 → 1.2.0；无发布流程，锁分支头 |
| material3-expressive（sources.json） | `919e948e`（1.5.0 发布分支提交，2026-11-10） | `androidx-main` HEAD `cfbc9e05`（2026-12-17） | 版本 1.0.0 不变，仅快照日期更新 |
| material3-expressive（sources-alpha.json） | `5086ec67`（androidx-main，2026-11-27） | `androidx-main` HEAD `cfbc9e05`（2026-12-17） | 同上 |
| miuix-guidance | `v0.9.5-rc06@5c732e11`（不变） | 不变 | 仅在 sources.md 记录未发布增量（沿用 bf2f7b9 惯例） |
| napcat-api-dev | 未动 | 未动 | NapCatDocs 404，owner 待决策 |
| lsposed-module-dev | 未动 | 未动 | 五个上游仓库与锁定一致（任务前已核实） |

### 各项上游变化与本次同步

#### 1. astrbot-plugin-dev（v4.30.4 → v4.30.5）

- 标签间 62 个提交 / 204 个文件；清单 50 项中 5 项内容变化，项数不变（`plugin-new.md`、`plugin-page.md`、`pyproject.toml`、`astrbot/api/util/__init__.py`、`tool_loop_agent_runner.py`）。
- 插件相关新能力：`astrbot.api.util.get_astrbot_version()`（PEP 440、无 `v` 前缀、不含 WebUI 版本）；独立页面侧栏可按插件分组或平铺，重复标题依次用展示名、视图目录名 + 插件 id 消歧。
- runner 行为变化：重查询结果一并继承调用元数据与思考签名；`on_llm_response` 钩子移到写入历史之前执行，历史改记 `result_chain` 富文本。`events.md` 的"发送前修改回复"表述不受影响，未改写。
- 更新文件：sources.json（fetch + release_baseline 手改 4.30.5）、sources.md（表格行、覆盖段、`master@9959dd5d` 领先 19 提交注记）、SKILL.md、NOTICE.txt、quick-start.md（版本读取 API）、web-views.md（分组说明 + 固定链接）、plugin-services.md / publishing.md（固定链接）、README。
- 核对时 master 领先新标签 19 个提交（`9959dd5d`，2026-12-17）。

#### 2. coui-guidance（2.1.0 时代 → v2.3.0，跨 2.2.0 + 2.3.0）

- `b279caa2` → `v2.3.0` 共 71 提交 / 283 文件；清单 35 项中 22 项变化，项数不变。Maven Central `latest/release = 2.3.0`（含 2.2.0）已核对。
- 2.2.0（无 API 删除）：Android 文本改系统字体（`COUITheme.fontFamily`）、深色风格 `DarkStyle`（Enhanced/Medium/Gentle，`ThemeController(darkStyle=…)`）、阴影按 libhwui 绘制且外扩更远、Chip 家族新增 `materialEffect`、`FloatingNavigationBar` 高系统导航栏 8dp。
- 2.3.0（一处删除）：**移除** Chip / SuggestionChip / IconChip / ChipGroup 的 `materialEffect`（ChipTab 保留）；新增 `LocalPanelMaterialBlur`（库自带对话框 / 底部面板吃 COUI 17 窗口模糊）、`rememberLayerBackdrop(backgroundColor)`、`TopAppBarGlow(scrollOffsetPx)`、`LocalMaterialPageColor`；滚动 / 页面模糊性能优化；drawBackdrop 自采样栈溢出修复。
- AAR 声明已在 2.3.0 构建配置核对：UI/Preference/Icons/Nav/navigation3-ui 用 `BuildConfig.MIN_SDK = 23`，Blur 固定 33。Kotlin 2.4.10 / CMP 1.11.1 工具链未变。
- 设置页示例 `NotificationSettings.kt` 未用任何新增/移除 API，保持 2.1.0 历史编译记录，未重新编译。
- 上轮 `coui17` 开发分支的 TopAppBar 手势修复已随发布进入快照，sources.md 注记已替换。

#### 3. liquid-glass-ui（`54339a38` → 默认分支头 `eb79ea77`）

- 98 提交 / 73 文件；原 43 项中 25 项变化，新增 `glass-carousel.tsx`、`glass-counter.tsx`，共 45 项。
- 新组件：`GlassCarousel`（3.4.0，横/纵滑片浏览；**不在 Registry `liquid-glass.json` 内，仅整目录拷贝可用**）、`GlassCounter`（3.4.7，数字滚轮，替代上游演示的 `@number-flow/react`，已入整包 Registry）。
- 组件变化：RangeSlider 新增 `lensScale`、拇指与方向键同步进、读数改 `GlassCounter`；Menu 打开动画带 iOS 26 式速度感；Select 长列表更早滚动；Tabs/GlassLens 纵向拖拽；sweepPage 浅色页更亮着色、光带先聚拢、等待期不再前倾页面；dom-snapshot 不再绘制关闭 `<details>` 与 `content-visibility: hidden` 内容、单渐变 mask 可识别（上游 SKILL.md 同步）。DateReel 减弱动效下滚轮可用；Search 异步竞态修复。
- 版本口径修正：上游 `package.json` 与 Registry JSON 均无版本字段（此前记的 "package.json 仍为 3.1.5" 实为文档 changelog 序号），本轮改为"文档变更版 3.4.26 + 无 npm 发布版"。`shadcn@4.24.1`、`@ui-sdk/*@0.1.0-beta.13` 不变。整包 Registry 文件 37 → 38（新计入 `glass-counter.tsx`）。上游 README 宣布 Vue/Svelte/Solid/Angular 在途（未可用）。
- manifest 新增条目不带 `url` 字段（两组件无独立文档页，`/docs/carousel`、`/docs/counter` 均 404），与既有条目格式一致。

#### 4. material3-expressive（两份清单 → androidx-main 当前头）

- 上游无新发布：稳定 1.5.0 / 预览 1.6.0-alpha02（页面 Latest Update 2026-12-02），纯开发分支推进。
- `compose/material3/material3` 路径自 12-05 以来 40 提交，与任务描述一致：新增 `FloatingNavigationBarItem`；`FilledNavigationItem` 更名 `FullIndicatorNavigationItem`；SearchBar 修复（docked RTL 对齐、收起宽度、展开保持尺寸）并新增 `SearchBarWidth.adaptive`；material-ripple 余留 API 弃用；`CarouselParallaxScrollEffect` 转稳定；新增 `ComponentStyleScope` 样式作用域。
- blob 级核对：稳定清单 19/22 项、预览清单 0/3 项内容变化。
- 参考文档判定：上述新 API/行为均未进入任何发布版本，且本技能参考文档明确以 1.5.0 已发布签名为准、未引用这些名称 → 组件文档不改，变化全部记入 sources.md 复核段。技能版本保持 1.0.0，仅更新 documentation_snapshot。
- 顺带修正：fetch 生成的空 `url` 字段已剥离，两份清单保持与既有格式一致（LF、无空 url）。

#### 5. miuix-guidance（仅记录，锁不动）

- `main@25f832fc`（12-14）领先 `v0.9.5-rc06` 九提交，无新 tag；Maven Central `latest/release` 仍为 `0.9.5-rc06`，稳定版 `0.9.4`。
- 清单 58 项中 2 项在区间内有上游变化：`docs/zh_CN/guide/squircle.md`、`gradle/libs.versions.toml`。
- 库代码未发布改进：squircle 平滑末端圆角（`b2c4c115`）、`InfoFill` 变量符号（`301cdfcc`）；其余为示例改进与依赖升级（nucleus 3.0.7、Gradle 9.9.4、ktlint compose 规则 0.7.0）。
- 按 12-09（bf2f7b9）惯例：只在 sources.md 增加一段日期注记，不动 sources.json、SKILL.md、NOTICE.txt、README。

### 验证结果（全部通过）

- `python scripts/validate_skill.py`（默认 + 7 个技能逐个）：全绿（astrbot 50 项来源；liquid-glass 45 项）。
- `ruff check` / `ruff format --check`（scripts tests astrbot assets）：通过。
- `python -m unittest discover -s tests`：15 个测试通过。
- `python scripts/build.py`（默认 + 7 技能独立输出）：8 个包全部生成。
- `python scripts/smoke_install.py --skill …`（5 个本轮触及技能，真实 npx skills@1.7.4 安装到 claude-code + codex 并逐文件比对）：全部通过（验证文件数 astrbot 23 / coui 12 / liquid-glass 11 / m3 13 / miuix 11）。

### 未尽事项 / 备注

1. **napcat-api-dev**：NapCatDocs 仍 404，按任务要求一字未动，等待 owner 对上游策略的决策。
2. **lsposed-module-dev**：五个上游仓库与锁定一致（任务方已核实），一字未动。
3. material3 的 `androidx-main` 是移动目标（本次 HEAD `cfbc9e05` 为 2026-12-17）；下次维护如已出 1.6.0-alpha03+，建议把锁定语义迁回发布提交。
4. coui 设置页示例的 Desktop JVM 编译记录仍对应 COUI 2.1.0（示例未用新旧 API，本轮未重跑 Gradle）。
5. liquid-glass 的浏览端 WebGL2 回归（真实浏览器交互）未运行，与此前轮次口径一致；本次核对基于固定提交源码与官方站点注册表。
6. 提交与推送：`docs: sync AstrBot 4.30.5, COUI 2.3.0 and upstream snapshots` 推送到 `Sakura520222/chore-sync-skill-upstreams`，随后把 `origin/main` 快进到该提交（本轮报告未入库）。
