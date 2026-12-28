"""
ORRIN BLE BROADCASTER
Runtime Environment Detector
"""

import os
import platform
import shutil
import sys


def detect_environment():
    android = "ANDROID_ROOT" in os.environ

    return {
        "operating_system": platform.system(),
        "platform": platform.platform(),
        "python_version": platform.python_version(),
        "architecture": platform.machine(),
        "android_environment": android,
        "termux_environment": "TERMUX_VERSION" in os.environ,
        "java_available": shutil.which("java") is not None,
        "ble_hardware_verified": False,
    }


def print_environment():
    info = detect_environment()

    print("\nORRIN BLE BROADCASTER")
    print("======================")
    print("Operating System:", info["operating_system"])
    print("Platform:", info["platform"])
    print("Python:", info["python_version"])
    print("Architecture:", info["architecture"])
    print("Android:", info["android_environment"])
    print("Termux:", info["termux_environment"])
    print("Java Available:", info["java_available"])
    print("BLE Hardware Verified:", info["ble_hardware_verified"])


if __name__ == "__main__":
    print_environment()
