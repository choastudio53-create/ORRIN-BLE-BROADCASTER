"""
ORRIN BLE BROADCASTER
Automated Discovery Tests
"""

import unittest

from ble_engine import (
    BLEDevice,
    DiscoveryManager,
    BLEDiscoveryEngine,
)


class TestBLEDevice(unittest.TestCase):

    def test_valid_device(self):
        device = BLEDevice(
            name="ORRIN-LAB",
            address="AA:BB:CC:DD:EE:01",
            rssi=-65,
        )
        device.validate()
        self.assertEqual(device.rssi, -65)

    def test_invalid_rssi(self):
        device = BLEDevice(
            name="INVALID",
            address="AA:BB:CC:DD:EE:02",
            rssi=-200,
        )
        with self.assertRaises(ValueError):
            device.validate()


class TestDiscoveryManager(unittest.TestCase):

    def test_add_device(self):
        manager = DiscoveryManager()
        device = BLEDevice(
            name="ORRIN-LAB",
            address="AA:BB:CC:DD:EE:03",
            rssi=-60,
        )

        manager.add_device(device)

        self.assertEqual(manager.get_device_count(), 1)

    def test_clear_devices(self):
        manager = DiscoveryManager()
        manager.add_device(
            BLEDevice(
                name="ORRIN-LAB",
                address="AA:BB:CC:DD:EE:04",
            )
        )

        manager.clear()
        self.assertEqual(manager.get_device_count(), 0)


class TestBLEDiscoveryEngine(unittest.TestCase):

    def test_simulation(self):
        engine = BLEDiscoveryEngine()
        devices = engine.start_simulation()

        self.assertEqual(len(devices), 2)
        self.assertFalse(engine.running)

    def test_simulation_mode(self):
        engine = BLEDiscoveryEngine()
        engine.start_simulation()

        status = engine.get_status()

        self.assertEqual(status["mode"], "simulation")
        self.assertFalse(status["real_ble_scan"])


if __name__ == "__main__":
    unittest.main(verbosity=2)
