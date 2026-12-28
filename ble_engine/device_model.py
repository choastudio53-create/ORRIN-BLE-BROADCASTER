"""
ORRIN BLE BROADCASTER
BLE Device Data Model

Stores BLE discovery results.
"""

from dataclasses import dataclass
from typing import Optional


@dataclass
class BLEDevice:
    name: Optional[str]
    address: str
    rssi: Optional[int] = None
    manufacturer: Optional[str] = None
    service_uuids: tuple = ()
    connectable: Optional[bool] = None

    def to_dict(self) -> dict:
        return {
            "name": self.name,
            "address": self.address,
            "rssi": self.rssi,
            "manufacturer": self.manufacturer,
            "service_uuids": list(self.service_uuids),
            "connectable": self.connectable,
        }

    def validate(self) -> None:
        if not self.address:
            raise ValueError("Device address is required")

        if self.rssi is not None and not -127 <= self.rssi <= 20:
            raise ValueError("Invalid RSSI value")
