"""
ORRIN BLE BROADCASTER
Central Configuration Manager

Controlled, authorized BLE research only.
"""

from dataclasses import dataclass


@dataclass(frozen=True)
class BLEConfig:
    # Discovery configuration
    discovery_timeout: int = 10

    # Controlled advertising configuration
    advertising_interval_ms: int = 1000
    advertising_duration: int = 30

    # Safety limits
    max_concurrent_advertisers: int = 1
    max_advertising_duration: int = 60

    # Runtime configuration
    runtime_mode: str = "hybrid"
    simulation_mode: bool = True

    def validate(self) -> None:
        if not 1 <= self.discovery_timeout <= 60:
            raise ValueError("Invalid discovery timeout")

        if not 1000 <= self.advertising_interval_ms <= 10000:
            raise ValueError("Advertising interval outside safe limits")

        if not 1 <= self.advertising_duration <= 60:
            raise ValueError("Invalid advertising duration")

        if self.max_concurrent_advertisers != 1:
            raise ValueError("Only one concurrent advertiser is permitted")

        if self.runtime_mode not in {"hybrid", "simulation"}:
            raise ValueError("Unsupported runtime mode")


DEFAULT_CONFIG = BLEConfig()


def load_config() -> BLEConfig:
    DEFAULT_CONFIG.validate()
    return DEFAULT_CONFIG
