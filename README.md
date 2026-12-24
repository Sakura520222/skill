# skill

面向 Claude Code、Codex 等编码 Agent 的通用技能仓库，用于收集、维护和分发不同领域的可复用 Skill。

仓库地址：[CherrySakura0321/skill](https://github.com/CherrySakura0321/skill)。每个技能独立存放在 `skills/<技能名>/` 中，可按需安装和使用；后续新增技能也沿用这一结构。

## 技能目录

| 技能 | 用途 | 入口 |
| --- | --- | --- |
| `astrbot-plugin-dev` | 开发、修改和调试 AstrBot Python 插件 | [SKILL.md](skills/astrbot-plugin-dev/SKILL.md) |
| `coui-guidance` | 接入和迁移 Compose / KMP 的 COUI，开发设置页、弹层和导航 | [SKILL.md](skills/coui-guidance/SKILL.md) |
| `liquid-glass-ui` | 接入和使用 React 19 / Tailwind CSS v4 的 Liquid Glass UI WebGL2 组件与动效 | [SKILL.md](skills/liquid-glass-ui/SKILL.md) |
| `lsposed-module-dev` | 开发、改造和调试基于现代 `libxposed` API 的 LSPosed 模块 | [SKILL.md](skills/lsposed-module-dev/SKILL.md) |
| `material3-expressive` | 接入与迁移 Android Compose 的 Material 3 Expressive，开发主题、动效和组件 | [SKILL.md](skills/material3-expressive/SKILL.md) |
| `miuix-guidance` | 接入、使用、迁移和调试 Compose / KMP 的 Miuix UI | [SKILL.md](skills/miuix-guidance/SKILL.md) |
| `napcat-api-dev`（历史快照） | 查阅旧版 NapCat API、OneBot 对接、NapCat 插件与 WebUI | [SKILL.md](skills/napcat-api-dev/SKILL.md) |

## 安装

需要 **Node.js >=22.20**、npm/npx 和 Git。下列命令通过 [Vercel Skills CLI](https://github.com/vercel-labs/skills) 安装到用户级共享目录 `~/.agents/skills/`，其中 `~` 是当前用户目录。

### 安装全部技能

```bash
npx --yes skills add CherrySakura0321/skill --skill '*' --agent universal --global --yes
```

### 按名称安装

先查看可安装的技能：

```bash
npx --yes skills add CherrySakura0321/skill --list
```

按名称安装所需技能，以下以 `astrbot-plugin-dev` 为例；安装其他技能时，将 `--skill` 后的名称替换为技能目录中的对应名称：

```bash
npx --yes skills add CherrySakura0321/skill --skill astrbot-plugin-dev --agent universal --global --yes
```

`--agent universal` 只使用共享目录。需要接入其他智能体时，可自行将 `universal` 换成所选客户端的标识。 [Skills CLI 支持的智能体及安装路径](https://github.com/vercel-labs/skills/blob/main/docs/agents.md)

## 使用

在请求中指定技能名称，或描述任务让 Agent 按技能描述选择。以 `astrbot-plugin-dev` 为例，Claude Code 中输入：

```text
/astrbot-plugin-dev 为 AstrBot 开发一个带配置项的群聊指令插件。
```

Codex 中输入：

```text
使用 $astrbot-plugin-dev，修复当前插件的 LLM 工具参数解析，并验证兼容性。
```

各技能的适用任务、使用步骤和限制见对应 `SKILL.md`。安装后如客户端尚未刷新技能列表，重新打开会话。

## astrbot-plugin-dev

基于 AstrBot 官方插件开发文档，附带按任务查阅的参考资料、插件示例与固定来源清单。技能 **1.9.1** 于 **2026-12-17** 核对，固定到发布标签 `v4.30.5`。 [固定提交](https://github.com/AstrBotDevs/AstrBot/commit/153d3f119fbb090e3967e372856e661e30c23bc0)

包含插件间服务、版本化插件依赖、`Context.reload_star()`、独立视图的侧栏图标，以及 `get_astrbot_version()` 运行时版本读取和侧栏分组说明。示例插件同时提供消息指令与可被其他插件调用的问候服务。 [发布说明](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.5) · [来源与版本](skills/astrbot-plugin-dev/references/sources.md)

覆盖内容：

- 插件结构、metadata、开发环境与重载。
- 命令/指令组、事件过滤、权限和生命周期钩子。
- 被动回复、主动推送、富媒体、交互按钮与平台差异。
- 配置 Schema、用户/会话选择器、敏感字段、KV 和持久化文件。
- LLM 调用、Decision Provider、工具 schema、Agent、对话与人格。
- 多轮会话等待、取消、超时及会话隔离。
- 独立插件页面、ChatUI 消息卡片与工作台、bridge、Web API、SSE 和国际化。
- 文转图、平台专用接口及插件发布。

入口见 [SKILL.md](skills/astrbot-plugin-dev/SKILL.md)。资料包含 API 的版本边界、官方来源和运行验证要求；技能不会安装 AstrBot 本体或模型服务。

## coui-guidance

COUI 开发指南覆盖 Compose / KMP 依赖接入、主题、设置页、弹层、导航、模糊效果，以及从 Miuix 或旧版 COUI 迁移。技能 **1.1.0** 以已发布的 COUI `2.3.0` 为基线，覆盖 ColorOS 17 深色风格、系统字体与 `LocalPanelMaterialBlur`，附有设置页示例和可校验的来源清单。 [COUI 发布说明](https://github.com/suqi8/coui/releases/tag/v2.3.0) · [官方文档](https://suqi8.github.io/coui/) · [来源与版本](skills/coui-guidance/references/sources.md)

在仓库根目录从本地安装：

```bash
npx --yes skills add . --skill coui-guidance --agent universal --global --yes
```

在 Codex 中可以输入「使用 `$coui-guidance`，给现有 COUI 项目添加支持深色模式的通知设置页」。Claude Code 可使用 `/coui-guidance`。 [技能入口](skills/coui-guidance/SKILL.md)

## liquid-glass-ui

Liquid Glass UI 开发指南面向 React 19 与 Tailwind CSS v4 项目，涵盖 22 个组件 / 功能与底层原语的 Registry 安装、导入路径分离、光学定制、`dom-snapshot` 限制及排查。技能 **1.2.0** 固定于默认分支 `eb79ea77`，同步文档变更版 `3.4.26`，新增 `GlassCarousel` 轮播与 `GlassCounter` 数字滚轮；上游无 npm 发布版，不把文档号当作发布版。 [固定源码](https://github.com/bilalgursen/liquid-glass/tree/eb79ea775ff7f099145a2731c4468dc756337fbf) · [官方文档](https://liquidglass.onemorethink.dev/docs) · [来源与版本](skills/liquid-glass-ui/references/sources.md)

在仓库根目录从本地安装：

```bash
npx --yes skills add . --skill liquid-glass-ui --agent universal --global --yes
```

在 Codex 中可以输入「使用 `$liquid-glass-ui`，为当前 React 19 与 Tailwind CSS v4 应用接入 `GlassButton`、`GlassInput` 与 `GlassDialog` 并核对清晰的暗色背景对比度」。Claude Code 可使用 `/liquid-glass-ui`。 [技能入口](skills/liquid-glass-ui/SKILL.md)

## material3-expressive

面向 Android Jetpack Compose 的 Material 3 Expressive 开发指南，涵盖 BOM 和 SDK 兼容、动态配色、排版与动效、Expressive 组件、自适应布局及迁移。技能 **1.0.0** 以已发布的 AndroidX Material 3 `1.5.0` 为基线，附有同步状态页示例。 [官方发布说明](https://developer.android.com/jetpack/androidx/releases/compose-material3) · [来源与版本](skills/material3-expressive/references/sources.md)

在仓库根目录从本地安装：

```bash
npx --yes skills add . --skill material3-expressive --agent universal --global --yes
```

在 Codex 中可以输入「使用 `$material3-expressive`，把现有同步状态页迁移到 Material 3 Expressive，保留主题和同步逻辑」。Claude Code 可使用 `/material3-expressive`。 [技能入口](skills/material3-expressive/SKILL.md)

## miuix-guidance

提供 Miuix 的依赖选择、主题、设置页、弹层、导航、图标及模糊 / 玻璃 / 连续圆角指导。技能 **1.8.0** 于 **2026-12-10** 核对，固定到 `0.9.5-rc06`。 [固定提交](https://github.com/compose-miuix-ui/miuix/commit/5c732e1181e5d7d1d19b36fcd1c93fdc6cc5014e) · [RC 6 发布说明](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc06)

RC 6 指南更新 `rememberLayerBackdrop` 的参数和采样示例、底部导航栏安全区行为及玻璃组件说明。稳定版为 `0.9.4`，Android Blur 构件仍要求 API 33。 [来源与版本](skills/miuix-guidance/references/sources.md)

安装命令：

```bash
npx --yes skills add CherrySakura0321/skill --skill miuix-guidance --agent universal --global --yes
```

在本仓库尚未推送新技能时，先在仓库根目录把上述来源改为 `.`，即可从本地安装。

调用示例：

```text
使用 $miuix-guidance，为当前 Compose 项目实现支持深色模式的 Miuix 设置页，保留现有导航和状态管理。
```

Claude Code 可使用 `/miuix-guidance`。入口见 [SKILL.md](skills/miuix-guidance/SKILL.md)，来源与维护步骤见 [sources.md](skills/miuix-guidance/references/sources.md)。

## lsposed-module-dev

聚焦基于现代 `libxposed` API（API 101 / 102+）与 `libxposed/service` 的 Android LSPosed 模块开发，附带按需读取的专题参考资料与可编译的最小示例工程。技能 **1.0.0** 的快照于 **2026-12-03** 核对，Maven Central 发布基线为 `io.github.libxposed:api:102.0.0`、`io.github.libxposed:service:102.0.0` 与 `org.luckypray:dexkit:2.3.1`。 [来源与版本](skills/lsposed-module-dev/references/sources.md)

覆盖内容：

- 模块结构、`compileOnly` vs `implementation` 依赖边界、`META-INF/xposed/`（`module.prop`、`java_init.list`、`scope.list`）与 R8 规则。
- `XposedModule` 生命周期、OkHttp 风格 `Chain` 拦截链、`Invoker`、`deoptimize`、`<clinit>` Hook、API 102 热重载与 `detach`。
- ClassLoader 隔离与混淆适配、DexKit 2.3.1 查找与缓存、以及无 `XResources` 时的现代替代方案。
- `XposedServiceHelper`、Direct Boot 安全规范、`RemotePreferences`、`RemoteFile`、动态 Scope 与热重载触发。
- `native_init.list`、`NativeAPIEntries`、`JNI_OnLoad`、`system_server` native staging 与 Zygisk 边界。

安装命令：

```bash
npx --yes skills add CherrySakura0321/skill --skill lsposed-module-dev --agent universal --global --yes
```

调用示例：

```text
使用 $lsposed-module-dev，基于现代 libxposed API 为目标应用编写带 RemotePreferences 与热重载支持的模块。
```

Claude Code 可使用 `/lsposed-module-dev`。入口见 [SKILL.md](skills/lsposed-module-dev/SKILL.md)，最小示例工程见 [lsposed_module_example](skills/lsposed-module-dev/assets/lsposed_module_example/)。

## napcat-api-dev（历史快照）

截至 **2026-11-25**，NapCatQQ 官方仓库已宣布收尾，主分支仅保留 README，发布列表为空。原 NapCatDocs 仓库和 GitHub Pages 文档入口均已无法访问。Cloudflare 上的安装指南仍可查看，原版本化 OpenAPI 入口已失效。 [上游收尾提交](https://github.com/NapNeko/NapCatQQ/commit/105f38e3ecb1428c147e0f9165f65f854233d988) · [安装指南镜像](https://napneko.pages.dev/guide/start-install)

本仓库保留 **1.0.0** 作为历史资料，供已有 NapCat 部署查阅旧接口。资料整理于 **2026-11-12**，记录 NapCatDocs `90399c46`、NapCatQQ `72912f29` 和 OpenAPI `4.18.42`。这些记录分别对应文档、实现和 API 定义，使用时以实际部署版本为准。部分固定来源链接已失效。 [技能入口](skills/napcat-api-dev/SKILL.md) · [快照来源](skills/napcat-api-dev/references/sources.md)

## 更新与卸载

仓库上游核查范围、固定提交、差异与验证结果见维护报告（UPSTREAM-MAINTENANCE.md，不入库、仅本地保留）。该记录不修改用户级已安装技能。

以 `astrbot-plugin-dev` 为例，更新已安装的技能（用户级）：

```bash
npx --yes skills update astrbot-plugin-dev --global --yes
```

卸载指定技能（用户级）：

```bash
npx --yes skills remove astrbot-plugin-dev --global --yes
```

其他技能使用对应名称替换命令中的 `astrbot-plugin-dev`。

更新或卸载本仓库的全部技能时，显式列出技能名，只处理本仓库的技能，不影响 `~/.agents/skills/` 中的其他技能：

```bash
npx --yes skills update astrbot-plugin-dev coui-guidance liquid-glass-ui lsposed-module-dev material3-expressive miuix-guidance napcat-api-dev --global --yes
npx --yes skills remove astrbot-plugin-dev coui-guidance liquid-glass-ui lsposed-module-dev material3-expressive miuix-guidance napcat-api-dev --global --yes
```

不带 `--agent` 的 `remove` 会同时清理 `~/.agents/skills/` 中的技能本体和各智能体的软链；不要使用 `update` 不带名称或 `remove --all`，它们会作用于所有已安装的技能。仓库新增技能后，把新名称追加到命令中。

## 仓库结构与新增技能

```text
skills/
  <技能名>/
    SKILL.md       # 技能入口：名称、描述和操作指导
    agents/        # 可选的 Agent 元数据
    references/    # 可选的按需读取资料
    scripts/       # 可选的技能辅助脚本
    assets/        # 可选的模板、示例和其他资源
scripts/           # 仓库维护与分发工具
tests/             # 维护工具的测试
```

新增技能时：

1. 在 `skills/` 下创建独立目录，目录名使用小写字母、数字和连字符。
2. 编写 `SKILL.md`，在 YAML frontmatter 中设置与目录名一致的 `name`，并通过 `description` 说明何时使用该技能。
3. 将该技能所需的参考资料、脚本和资产放在自身目录内，使用可移植的相对路径，记录来源和许可。
4. 更新本 README 的技能目录，补充必要的验证，并检查技能发现和安装结果。

## 源码维护与分发包

维护脚本保留 `astrbot-plugin-dev` 为默认目标，也支持显式选择技能。CI 在 Windows 和 Linux 分别校验、安装及打包七个技能。Python 示例会做语法检查，Kotlin 示例的验证情况见各技能的来源说明。LSPosed 示例工程已在离线 Android SDK 环境完成 Gradle 编译与 Lint 检查（真机注入需在 Root/Zygisk 设备验证）。NapCat 技能的资料校验不代表完成真实 QQ 收发验证。Liquid Glass UI 技能的资料与导出核对基于固定提交源码与官方站点注册表，未在独立样本应用中执行浏览端 WebGL2 回归。

```bash
python -m pip install -r requirements-dev.txt
python scripts/validate_skill.py
ruff check scripts tests skills/astrbot-plugin-dev/assets
ruff format --check scripts tests skills/astrbot-plugin-dev/assets
python -m unittest discover -s tests -v
python scripts/build.py
python scripts/smoke_install.py
```

校验和打包 COUI 技能：

```bash
python scripts/validate_skill.py skills/coui-guidance
python scripts/build.py --skill skills/coui-guidance --output dist/coui-guidance
python scripts/smoke_install.py --skill skills/coui-guidance
```

校验和打包 Liquid Glass UI 技能：

```bash
python scripts/validate_skill.py skills/liquid-glass-ui
python scripts/build.py --skill skills/liquid-glass-ui --output dist/liquid-glass-ui
python scripts/smoke_install.py --skill skills/liquid-glass-ui
```

校验和打包 Material 3 Expressive 技能：

```bash
python scripts/validate_skill.py skills/material3-expressive
python scripts/build.py --skill skills/material3-expressive --output dist/material3-expressive
python scripts/smoke_install.py --skill skills/material3-expressive
```

校验和打包 Miuix 技能：

```bash
python scripts/validate_skill.py skills/miuix-guidance
python scripts/build.py --skill skills/miuix-guidance --output dist/miuix-guidance
python scripts/smoke_install.py --skill skills/miuix-guidance
```

校验和打包 LSPosed 技能：

```bash
python scripts/validate_skill.py skills/lsposed-module-dev
python scripts/build.py --skill skills/lsposed-module-dev --output dist/lsposed-module-dev
python scripts/smoke_install.py --skill skills/lsposed-module-dev
```

校验和打包 NapCat 技能：

```bash
python scripts/validate_skill.py skills/napcat-api-dev
python scripts/build.py --skill skills/napcat-api-dev --output dist/napcat-api-dev
python scripts/smoke_install.py --skill skills/napcat-api-dev
```

维护脚本要求 Python >=3.12。最后一条在临时项目中执行真实的 npx 安装，再比对两个客户端目录的全部文件，不改动用户级技能。CI 固定使用 Skills CLI 1.7.4 进行安装回归验证；日常安装命令使用 npm 当前版本。

打包命令在指定输出目录生成带单一技能名顶层目录的 ZIP、同内容的 `.skill` 文件和 `SHA256SUMS.txt`，包含技能正文、参考资料、该技能的资产及许可声明。默认仍打包 AstrBot 到 `dist/`；同时打包多个技能时，为每个技能指定独立输出子目录，避免校验清单互相覆盖。GitHub Actions 校验成功后提供各技能的分发包 artifact。直接克隆此仓库也可以使用 Skills CLI 从本地路径安装。

原始文档抓取和快照更新步骤见 [sources.md](skills/astrbot-plugin-dev/references/sources.md)，逐项来源与 Git blob SHA 见 [sources.json](skills/astrbot-plugin-dev/references/sources.json)。缓存不进入仓库或技能包；本仓库分发经过提炼的开发指导。

## 许可与来源

本仓库采用 **AGPL-3.0-or-later**，许可正文见 [LICENSE](LICENSE)。各技能引用或改写第三方资料时须保留原有来源归属和许可声明。

`astrbot-plugin-dev` 保留 AstrBot 原文及示例的来源归属，改写说明见 [NOTICE.txt](skills/astrbot-plugin-dev/NOTICE.txt)。这是社区整理的独立技能。

`coui-guidance` 保留 COUI 的 Apache-2.0 来源归属和许可正文，改写说明见 [NOTICE.txt](skills/coui-guidance/NOTICE.txt)。

`liquid-glass-ui` 保留 `bilalgursen/liquid-glass`（及其内嵌 Distortion Waves 归属）的 MIT 来源归属和许可正文（见 [LICENSE-MIT.txt](skills/liquid-glass-ui/LICENSE-MIT.txt)），说明见 [NOTICE.txt](skills/liquid-glass-ui/NOTICE.txt)。

`material3-expressive` 保留 AndroidX Compose Material 3 的 Apache-2.0 来源归属和许可正文，说明见 [NOTICE.txt](skills/material3-expressive/NOTICE.txt)。

`miuix-guidance` 保留 Miuix 的 Apache-2.0 来源归属和许可正文，改写说明见 [NOTICE.txt](skills/miuix-guidance/NOTICE.txt)。重新整理的技能遵循本仓库许可，不包含上游字体或图标二进制。

`napcat-api-dev` 保留 NapCatDocs 的 MIT 来源归属和许可正文，说明见 [NOTICE.txt](skills/napcat-api-dev/NOTICE.txt)。NapCatQQ 本体使用自定义及混合许可，技能未复制其实现，不能将本仓库许可视为上游源码的许可。

`lsposed-module-dev` 保留 `libxposed/*` 与 `LuckyPray/DexKit`（文档/客户端）的 Apache-2.0 来源归属和许可正文（见 [LICENSE-APACHE-2.0.txt](skills/lsposed-module-dev/LICENSE-APACHE-2.0.txt)），并以 `JingMatrix/Vector`（GPL-3.0）公开实现核对底层机制，未复制其源码；说明见 [NOTICE.txt](skills/lsposed-module-dev/NOTICE.txt)。
