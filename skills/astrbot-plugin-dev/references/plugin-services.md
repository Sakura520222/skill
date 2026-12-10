# 插件间服务与依赖

AstrBot 4.30.4 在同一实例内提供插件间服务（Beta）。提供方通过 `self.context.service` 注册契约和实现，消费方使用服务句柄调用。`plugin_id` 用提供方 `metadata.yaml` 中的 `author/name` 转小写，`service_id` 取 `service_contract` 中的小写连字符 ID。 [固定服务指南](https://github.com/AstrBotDevs/AstrBot/blob/a5fc0afea9277c586f21d366b618a239c438451d/docs/zh/dev/star/guides/plugin-services.md)

## 提供服务

[示例插件](../assets/astrbot_plugin_example/) 提供 `example-author/astrbot_plugin_example` 的 `greeting` 服务。`service_protocol.py` 用 `Protocol` 和 `service_contract` 声明公开异步方法。在契约类和每个公开方法上写 docstring，参数和结果应可序列化。`main.py` 在 `initialize()` 中通过 `provide((GreetingService, implementation))` 登记，初始化成功返回后服务才可用。配置更新由提供方处理，调用方只依赖契约。发布后若变更破坏既有调用，提升提供方插件的主版本。

## 调用服务

事件触发的调用在 handler 中获取句柄并处理服务失效。若插件运行环境必须带该服务，另在消费方声明依赖：

```yaml
astrbot_version: ">=4.30.4"
dependencies:
  example-author/astrbot_plugin_example: ">=1.0,<2"
```

此处的版本范围是提供方插件版本。框架按依赖顺序加载，并检查缺失、禁用、不兼容与循环依赖。功能可降级时可省略插件依赖声明，按需获取并处理异常。

```python
from astrbot.api.event import AstrMessageEvent, filter
from astrbot.api.star import ServiceUnavailableError, Star


class GreetingConsumer(Star):
    @filter.command("partner_ping")
    async def partner_ping(self, event: AstrMessageEvent):
        try:
            greeting = await self.context.service.require(
                plugin_id="example-author/astrbot_plugin_example",
                service_id="greeting",
                timeout=0,
            )
            result = await greeting.greet(event.get_sender_name())
        except ServiceUnavailableError:
            result = "问候服务暂不可用"
        yield event.plain_result(result)
```

`require()` 默认最多等待 5 秒；`timeout=0` 立即尝试。插件生命周期回调中，服务尚未发布时会立即报不可用。提供方卸载或重载会使旧句柄失效，下次调用重新获取。需要类型补全时，在 `TYPE_CHECKING` 下导入提供方的协议存根。

长期依赖用 `requires_services` 与 `ServiceRequirement` 声明，在 `initialize()` 中调用 `self.context.service.attach(component)`。在 `on_services_ready()` 里启动依赖后台工作，在 `on_services_lost()` 中停止。框架会在服务恢复后重新注入句柄。
