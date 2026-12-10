"""Configurable greeting command and plugin service."""

from astrbot.api import AstrBotConfig
from astrbot.api.event import AstrMessageEvent, filter
from astrbot.api.star import Context, Star

from .service_protocol import GreetingService


class ConfiguredGreeting(GreetingService):
    def __init__(self, config: AstrBotConfig):
        self.config = config

    async def greet(self, name: str) -> str:
        greeting = self.config.get("greeting", "你好")
        return f"{greeting}，{name}！"


class ExamplePlugin(Star):
    def __init__(self, context: Context, config: AstrBotConfig):
        super().__init__(context)
        self.greeting = ConfiguredGreeting(config)

    async def initialize(self) -> None:
        self.context.service.provide((GreetingService, self.greeting))

    @filter.command("skill_ping")
    async def ping(self, event: AstrMessageEvent):
        """回复可配置的问候语，用于确认插件已加载。"""
        result = await self.greeting.greet(event.get_sender_name())
        yield event.plain_result(result)
