"""
ORRIN BLE BROADCASTER
Unified Runtime Inspector
"""

from config.settings import load_config
from core.environment import detect_environment
from ble_engine.capabilities import get_ble_capabilities


def inspect_runtime():
    config = load_config()
    environment = detect_environment()
    ble = get_ble_capabilities()

    return {
        "project": "ORRIN BLE BROADCASTER",
        "runtime_mode": config.runtime_mode,
        "simulation_mode": config.simulation_mode,
        "operating_system": environment["operating_system"],
        "python_version": environment["python_version"],
        "termux": environment["termux_environment"],
        "java_available": environment["java_available"],
        "ble_verified": ble["verified"],
        "ble_status": ble["status"],
    }


def print_runtime():
    data = inspect_runtime()

    print("\n========== ORRIN RUNTIME ==========")

    for key, value in data.items():
        print(f"{key.replace('_', ' ').title():24}: {value}")

    print("===================================")


if __name__ == "__main__":
    print_runtime()
