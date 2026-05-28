package com.example.data

enum class SourceCategory(val displayName: String) {
    PHONE("Phone"),
    ROUTER("Wi-Fi Router"),
    LAPTOP("Laptop/PC"),
    BLUETOOTH("Bluetooth Device"),
    SMARTWATCH("Smartwatch"),
    GAMING_CONSOLE("Gaming Console"),
    TV("TV/Monitor"),
    MICROWAVE("Microwave"),
    POWER_OUTLET("Power Outlet"),
    BREAKER("Electrical Breaker"),
    CHARGER("Charger"),
    CELL_TOWER("Cell Tower"),
    POWER_LINE("Power Line"),
    OTHER("Other");
    
    val isMagneticOnly: Boolean
        get() = this == MICROWAVE || this == POWER_OUTLET || this == BREAKER || this == CHARGER || this == POWER_LINE
}

enum class UsageState(val displayName: String) {
    IDLE("Standby/Idle"),
    ACTIVE("Active / Low Data"),
    HEAVY("Heavy / Streaming / Calling"),
    OFF("Off")
}
