"""
ORRIN BLE BROADCASTER
BLE Capability Detection Interface

Native Android BLE capability must be verified
through the Android application layer.
"""


def get_ble_capabilities():
    return {
        "bluetooth_le_supported": None,
        "ble_advertising_supported": None,
        "bluetooth_enabled": None,
        "runtime_permissions_granted": None,
        "native_android_bridge": False,
        "verified": False,
        "status": "AWAITING_ANDROID_NATIVE_BRIDGE",
    }


def print_ble_capabilities():
    capabilities = get_ble_capabilities()

    print("\n====== BLE CAPABILITIES ======")

    for key, value in capabilities.items():
        print(f"{key.replace('_', ' ').title():32}: {value}")

    print("==============================")


if __name__ == "__main__":
    print_ble_capabilities()
