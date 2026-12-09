# 来源与快照维护

本技能 **1.8.0** 于 **2026-12-08** 核对 AstrBot 官方插件开发文档与实现。文档站和代码仓库的发布时间有差异，可直接查固定提交的 Markdown。 [官方文档入口](https://docs.astrbot.app/dev/star/plugin-new.html)

来源清单固定到 `AstrBotDevs/AstrBot` 的 `master@a98b7b81`。该提交的项目版本为 `4.30.3`，Python 要求为 **>=3.12**。发布基线 `v4.30.3` 指向 `4942cf36c7f00f369486e58caff35780250d9b9f`。使用同一版本字符串的安装包或容器时，按实际提交判断接口。 [固定快照](https://github.com/AstrBotDevs/AstrBot/commit/a98b7b811fd066dc292e68a012320bc621a943b2) · [发布基线](https://github.com/AstrBotDevs/AstrBot/releases/tag/v4.30.3)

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
| [`master@a98b7b81`](https://github.com/AstrBotDevs/AstrBot/commit/a98b7b811fd066dc292e68a012320bc621a943b2) | waiter `start_wait` / `close`、依赖导入保护、补充模型选择器、Skill 专页与元数据整理；不等同发布标签 |
| [`master@119cd021`](https://github.com/AstrBotDevs/AstrBot/commit/119cd02121b71205e0dda9dd51958c5e63f7fa82) | 专职子代理声明的工具可从插件注册表补全解析（#11575）、仪表盘权限矩阵反映本机隔离不可用状态（#11755）；未发布，本清单 47 项来源在该区间无变化，快照锁未迁移 |

## 覆盖

本轮逐文件比对原清单 46 项，其中 15 项变化；新增 AI / Skill 专页来源。补充必填元数据、模型选择器、侧栏标题回退与 waiter 清理边界；实现中还修复依赖导入保护、对话消息序列化和空思考段处理。`v4.30.3` 已修复 QQ 官方 @全体，跨会话 `send_message_to_user` 始终要求管理员权限；模型参数入口移至高级设置，OpenAI Responses 自定义参数须使用 `max_output_tokens`。发布行为与随后主分支接口分开标注，未运行 AstrBot 实例回归。

2026-12-09 复核：主分支领先快照锁两个提交，[`6899ef70`](https://github.com/AstrBotDevs/AstrBot/commit/6899ef7063e3e9c1c4792bff571ec31a9e7341dd) 与 [`119cd021`](https://github.com/AstrBotDevs/AstrBot/commit/119cd02121b71205e0dda9dd51958c5e63f7fa82)，最新发布仍为 `v4.30.3`、无新标签。经 GitHub 比对接口（未截断）确认两提交触及的 10 个文件均不在本清单 47 项来源中，因此快照锁与发布基线均不移动。两提交属未发布行为修正：专职子代理声明的工具改为从插件注册表补全候选，仍以注册表为上限，同名保留父代理选择、跳过停用工具并在装配时按当前注册表再校验；`conversation.tools` 为 `None`（继承父代理）时行为不变（#11575）。仪表盘权限矩阵在本地隔离不可用时显示提示、置灰工作区执行并锁定联网开关展示（#11755）。技能所述把子 Agent 包装为 `FunctionTool` 传给 `tool_loop_agent()` 的插件级做法与人格工具绑定不经该解析路径，不受影响。

官方 AI 指南已拆分为模型、工具、Agent、对话和人格。原可视化视图入口已拆分为独立页面、消息组件、工作台、共享 Bridge 和 Web API。清单记录新旧入口、公开模块与实现路径，便于核对兼容性。

旧的单篇 `plugin.md` 仅作为历史兼容入口，不将其过时示例混入新 API 指导。没有抓取部署、模型接入、HTTP OpenAPI 或平台适配器开发的整站文档；需要这些任务时查看对应官方资料。

[sources.json](sources.json) 逐项记录原文路径、网页 URL、固定提交源码 URL、Git blob SHA 以及对应参考文件。参考文件是面向开发任务的摘要与改写，包含必要的代码示例，不是原文镜像。阅读某一个参考文件即可追溯到其页首列出的官方来源。

## 更新

在技能的 GitHub 源码仓库中，维护者可以运行：

```bash
python scripts/fetch_sources.py --output .cache/current-sources
python scripts/fetch_sources.py --ref master --output .cache/latest-sources
```

第一条按本技能的固定提交抓取并校验 Git blob；第二条将分支解析为提交后抓取同一组来源。脚本只写入指定的新缓存目录，不覆盖本技能参考资料。缓存中包含原始文件与新的来源清单，便于比较。

确认 API 变化后手工更新相关摘要、最低版本和示例，再同步来源清单、日期及技能版本，运行仓库检查。新增官方章节时也更新来源清单及路由；不要机械追加整本手册到 `SKILL.md`。

分发许可见 [LICENSE.txt](../LICENSE.txt) 和 [NOTICE.txt](../NOTICE.txt)。
