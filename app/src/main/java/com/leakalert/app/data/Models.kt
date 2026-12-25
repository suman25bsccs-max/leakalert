package com.leakalert.app.data

enum class SensorStatus(val label: String) {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    LEAK_DETECTED("Leak Detected")
}

enum class BlueprintFloor(val shortTitle: String, val fullTitle: String) {
    FLOOR_1("Floor 1", "Floor 1 • Basement"),
    FLOOR_2("Floor 2", "Floor 2 • Hall & Kitchen"),
    FLOOR_3("Floor 3", "Floor 3 • Bedrooms"),
    ROOFTOP("Rooftop", "Rooftop • Tank & Main Valve")
}

data class BlueprintRoom(
    val id: String,
    val name: String,
    val floor: BlueprintFloor,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val hasPlumbing: Boolean = true,
    val isWaterTank: Boolean = false
)

data class PipePoint(
    val x: Float,
    val y: Float
)

data class PipeSegment(
    val id: String,
    val label: String,
    val floor: BlueprintFloor,
    val points: List<PipePoint>,
    val isMainLine: Boolean = false,
    val isHotWater: Boolean = false
)

data class WaterSensor(
    val id: String,
    val name: String,
    val floor: BlueprintFloor,
    val roomId: String,
    val roomName: String,
    val locationLabel: String,
    val x: Float,
    val y: Float,
    val status: SensorStatus,
    val moisturePercent: Int,
    val flowRateLpm: Float,
    val batteryPercent: Int,
    val lastUpdatedMillis: Long
)

data class LeakEvent(
    val id: String,
    val sensorId: String,
    val sensorName: String,
    val roomName: String,
    val severity: String,
    val moisturePercent: Int,
    val timestampMillis: Long,
    val resolved: Boolean = false,
    val resolvedMillis: Long? = null,
    val valveAutoClosed: Boolean = false
)

data class AppSettings(
    val notificationsEnabled: Boolean = true,
    val autoShutoffOnLeak: Boolean = true,
    val soundAlertsEnabled: Boolean = true,
    val moistureThresholdPercent: Int = 45,
    val liveSimulationEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false
)

data class LeakAlertState(
    val sensors: List<WaterSensor> = emptyList(),
    val rooms: List<BlueprintRoom> = emptyList(),
    val pipes: List<PipeSegment> = emptyList(),
    val valveOpen: Boolean = true,
    val valveLastChangedMillis: Long = System.currentTimeMillis(),
    val leakHistory: List<LeakEvent> = emptyList(),
    val settings: AppSettings = AppSettings()
) {
    val activeLeaks: List<WaterSensor>
        get() = sensors.filter { it.status == SensorStatus.LEAK_DETECTED }

    val activeSensorCount: Int
        get() = sensors.count { it.status == SensorStatus.ACTIVE }

    val inactiveSensorCount: Int
        get() = sensors.count { it.status == SensorStatus.INACTIVE }

    val unresolvedAlertCount: Int
        get() = leakHistory.count { !it.resolved }
}
