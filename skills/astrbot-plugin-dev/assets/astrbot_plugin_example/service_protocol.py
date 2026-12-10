"""Public contract for this example plugin's greeting service."""

from typing import Protocol

from astrbot.api.star import service_contract


@service_contract("greeting")
class GreetingService(Protocol):
    """Produce a text greeting using the provider's configured salutation."""

    async def greet(self, name: str) -> str:
        """Return a greeting addressed to the supplied display name."""
        ...
