# 来源与快照维护

本技能 **1.9.1** 于 **2026-12-17** 核对 AstrBot 官方插件开发文档与实现。文档站可能随上游更新，可按源码链接查对应的 Markdown。 [官方文档入口](https://docs.astrbot.app/dev/star/plugin-new.html)

来源和发布基线均固定到 `v4.30.5@153d3f11`。该标签的 `pyproject.toml` 声明 Python **>=3.12**。 [固定快照](https://github.com/AstrBotDevs/AstrBot/tree/153d3f119fbb090e3967e372856e661e30c23bc0) · [发布说明](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.5)

| 上游版本 | 插件能力 |
| --- | --- |
| [v4.29.4](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.29.4) | 已有消息按钮、判断提供商和用户/会话选择器 |
| [v4.30.0-alpha.1](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.0-alpha.1) | 包含 Agent Runtime、对话事件存储、新公开导入、分组默认折叠、SSE `onClose` 与主题色 |
| [v4.30.0-beta.1](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.0-beta.1) | 包含 `view_result`、`ui_action`、消息卡片和工作台，内置执行器可在追加输入时将运行中的工具转入后台 |
| [v4.30.0-beta.2](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.0-beta.2) | `interactive_ui` 公开模块、Agent 追加输入重请求、异步会话和语言查询、`conversation_id`、会话等待提前退出修复、市场分类、QQ 官方主动消息默认为 Markdown |
| [v4.30.0](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.0) | 稳定版发布，包含 Beta 系列全部能力：插件详情 `contributors`/`links`、更新 Changelog 预览、MCP 工具命名空间、隔离对话的 `session_id`/`unified_msg_origin` 改写说明、视图声明接受纯字符串条目、`update_conversation_title`/`update_conversation_persona_id` 成为弃用包装、提供商健康检查快速失败并遵循 `request_max_retries`、知识库向量库资源复用 |
| [v4.30.2](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.2) | 加载失败的插件保留在已安装页并可原地修复更新，安装、上传和更新目录前校验 `astrbot_version` 兼容性，更新后重载失败会报错，Telegram 轮询恢复、仪表盘 JWT 校验收紧、Provider 错误脱敏 bearer token、QQ 官方群唤醒修复 |
| [`master@1d437343`](https://github.com/AstrBotDevs/AstrBot/commit/1d4373430fe6e7eefb8033485f6df511c048dbc8) | QQ 官方群聊发送支持 @全体（`allow_at_everyone`），群 `AT_MESSAGE_CREATE` 事件在平台未带内联标记时补发机器人 `At` 组件 |
| [v4.30.3](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.3) | QQ 官方群聊 / 频道 @全体修复、侧栏标题说明、跨会话工具管理员约束与配置保存保护 |
| [v4.30.4](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.4) | 插件服务与版本化依赖、`Context.reload_star()`、独立页面的侧栏图标，补齐模型选择器、waiter 显式清理、专职子代理声明工具解析和 QQ 官方 Webhook 拆分媒体发送 |
| [v4.30.5](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.5) | `get_astrbot_version()` 运行时版本读取、侧栏可按插件分组或平铺并消歧重复标题；工具调用重查询保留思考签名与调用元数据，`on_llm_response` 钩子移到写入历史前执行，历史改记 `result_chain` 富文本 |

## 覆盖

从前一源码锁 `a5fc0afe` 到新标签共有 62 个提交，原 50 项来源中 5 项内容变化，清单项数不变。插件文档新增运行时版本读取（`astrbot.api.util.get_astrbot_version()`）与侧栏分组 / 平铺的标题消歧说明。工具循环 runner 的重查询结果现在一并继承调用元数据和思考签名，`on_llm_response` 钩子移到写入历史之前执行，历史改用 `result_chain` 富文本而非纯 `completion_text`；`events.md` 所述"发送前修改回复"的用法不变。本轮未运行 AstrBot 实例回归。 [标签对比](https://github.com/AstrBotDevs/AstrBot/compare/a5fc0afea9277c586f21d366b618a239c438451d...v4.30.5)

2026-12-22 复查：`master@c42c945a` 比新标签多 54 个提交（12-18 ~ 12-22 有 35 个），无新标签，发布基线仍为 `v4.30.5`。其中 12 项清单来源有未发布变化：官方文档完成 v4.30 双语同步与内容修订——`plugin-new.md` 的元数据示例补上 `dependencies:` 依赖声明注释，`plugin-config.md` 新增 `select_providers` / `select_agent_configs` / `select_plugin_set` 三个 `_special` 选择器与 `condition`、`readonly`、`show_key` 通用字段，`ai/models.md` 记录 `get_using_provider_async` 等异步取实例方法（同步版本标记弃用）及按 ID / 类型枚举提供商的接口，`ai/tools.md` 记录异步 `activate_llm_tool_async` / `deactivate_llm_tool_async`，`ai/conversations.md` 新增 `fork_conversation()` 与 `create_event_writer()` 两个高级写入接口并把 `ContentPart` 导入路径改为 `astrbot.api.agents`，`ai/agent.md` 明确 `session_id` 仍是 `conversation_id` 的弃用别名（传入触发 `DeprecationWarning`，同时取值不同抛 `ValueError`）；`tool_loop_agent()` 不再把本地网络策略提示注入 system_prompt，改为仅在工具失败时上报（#12013）；`create_event_writer()` 支持独立追加跳过历史加载。另外 `c42c945a` 修正了本地权限矩阵的说明：文件访问范围只覆盖内置本地文件与代码执行工具，不覆盖 MCP 或插件工具（该说明位于清单外沙箱文档）。以上均为未发布内容，快照锁与发布基线不移动，指南仍按 `v4.30.5` 行为描述；技能参考文档未引用这些新接口，无需改写正文。 [标签后提交](https://github.com/AstrBotDevs/AstrBot/compare/v4.30.5...c42c945a)

官方 AI 指南已拆分为模型、工具、Agent、对话和人格。原可视化视图入口已拆分为独立页面、消息组件、工作台、共享 Bridge 和 Web API。清单记录新旧入口、公开模块与实现路径，便于核对兼容性。

旧的单篇 `plugin.md` 仅作为历史兼容入口，不将其过时示例混入新 API 指导。没有抓取部署、模型接入、HTTP OpenAPI 或平台适配器开发的整站文档；需要这些任务时查看对应官方资料。

[sources.json](sources.json) 逐项记录原文路径、网页 URL、固定提交源码 URL、Git blob SHA、SHA-256 和对应参考文件。各参考页按开发任务组织，并链接相关官方来源。

## 更新

在技能的 GitHub 源码仓库中，维护者可以运行：

```bash
python scripts/fetch_sources.py --output .cache/current-sources
python scripts/fetch_sources.py --ref master --output .cache/latest-sources
```

第一条按本技能的固定提交抓取并校验 Git blob；第二条将分支解析为提交后抓取同一组来源。脚本只写入指定的新缓存目录，不覆盖本技能参考资料。缓存中包含原始文件与新的来源清单，便于比较。

确认 API 变化后手工更新相关摘要、最低版本和示例，再同步来源清单、日期及技能版本，运行仓库检查。新增官方章节时也更新来源清单及路由；不要机械追加整本手册到 `SKILL.md`。

分发许可见 [LICENSE.txt](../LICENSE.txt) 和 [NOTICE.txt](../NOTICE.txt)。
