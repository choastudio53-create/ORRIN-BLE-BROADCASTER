"""
ORRIN BLE BROADCASTER
BLE Discovery Result Manager
"""

from ble_engine.device_model import BLEDevice


class DiscoveryManager:

    def __init__(self):
        self.devices = {}

    def add_device(self, device: BLEDevice) -> None:
        device.validate()
        self.devices[device.address] = device

    def get_devices(self) -> list:
        return list(self.devices.values())

    def get_device_count(self) -> int:
        return len(self.devices)

    def clear(self) -> None:
        self.devices.clear()

    def print_devices(self) -> None:
        print("\n====== DISCOVERED DEVICES ======")

        if not self.devices:
            print("No devices discovered.")
        else:
            for device in self.devices.values():
                print(
                    f"Name: {device.name} | "
                    f"Address: {device.address} | "
                    f"RSSI: {device.rssi}"
                )

        print("Total Devices:", self.get_device_count())
        print("===============================")
