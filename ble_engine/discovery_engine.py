"""
ORRIN BLE BROADCASTER
BLE Discovery Engine

Simulation-only discovery engine.
No real Bluetooth scanning is performed.
"""

from ble_engine.device_model import BLEDevice
from ble_engine.discovery_manager import DiscoveryManager


class BLEDiscoveryEngine:

    def __init__(self):
        self.manager = DiscoveryManager()
        self.running = False

    def start_simulation(self):
        if self.running:
            raise RuntimeError("Discovery is already running")

        self.running = True

        try:
            sample_devices = [
                BLEDevice(
                    name="ORRIN-LAB-01",
                    address="AA:BB:CC:DD:EE:01",
                    rssi=-60,
                ),
                BLEDevice(
                    name="ORRIN-LAB-02",
                    address="AA:BB:CC:DD:EE:02",
                    rssi=-72,
                ),
            ]

            for device in sample_devices:
                self.manager.add_device(device)

            return self.manager.get_devices()

        finally:
            self.running = False

    def stop(self):
        self.running = False

    def get_status(self):
        return {
            "running": self.running,
            "mode": "simulation",
            "device_count": self.manager.get_device_count(),
            "real_ble_scan": False,
        }
