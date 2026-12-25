package com.leakalert.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LeakAlertStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveState(state: LeakAlertState) {
        val root = JSONObject().apply {
            put("valveOpen", state.valveOpen)
            put("valveLastChangedMillis", state.valveLastChangedMillis)
            put("settings", serializeSettings(state.settings))
            put("sensors", serializeSensors(state.sensors))
            put("leakHistory", serializeEvents(state.leakHistory))
        }
        prefs.edit().putString(KEY_STATE, root.toString()).apply()
    }

    fun loadState(): PersistedData? {
        val raw = prefs.getString(KEY_STATE, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val valveOpen = root.optBoolean("valveOpen", true)
            val valveLastChanged = root.optLong("valveLastChangedMillis", System.currentTimeMillis())
            val settings = deserializeSettings(root.optJSONObject("settings"))
            val sensors = deserializeSensors(root.optJSONArray("sensors"))
            val history = deserializeEvents(root.optJSONArray("leakHistory"))
            PersistedData(
                valveOpen = valveOpen,
                valveLastChangedMillis = valveLastChanged,
                settings = settings,
                sensors = sensors,
                leakHistory = history
            )
        } catch (_: Exception) {
            null
        }
    }

    fun clearAll() {
        prefs.edit().remove(KEY_STATE).apply()
    }

    data class PersistedData(
        val valveOpen: Boolean,
        val valveLastChangedMillis: Long,
        val settings: AppSettings,
        val sensors: List<WaterSensor>,
        val leakHistory: List<LeakEvent>
    )

    companion object {
        private const val PREFS_NAME = "leakalert_local_store"
        private const val KEY_STATE = "app_state_v2"

        fun serializeSettings(settings: AppSettings): JSONObject = JSONObject().apply {
            put("notificationsEnabled", settings.notificationsEnabled)
            put("autoShutoffOnLeak", settings.autoShutoffOnLeak)
            put("soundAlertsEnabled", settings.soundAlertsEnabled)
            put("moistureThresholdPercent", settings.moistureThresholdPercent)
            put("liveSimulationEnabled", settings.liveSimulationEnabled)
            put("darkModeEnabled", settings.darkModeEnabled)
        }

        fun deserializeSettings(obj: JSONObject?): AppSettings {
            if (obj == null) return AppSettings()
            return AppSettings(
                notificationsEnabled = obj.optBoolean("notificationsEnabled", true),
                autoShutoffOnLeak = obj.optBoolean("autoShutoffOnLeak", true),
                soundAlertsEnabled = obj.optBoolean("soundAlertsEnabled", true),
                moistureThresholdPercent = obj.optInt("moistureThresholdPercent", 45),
                liveSimulationEnabled = obj.optBoolean("liveSimulationEnabled", true),
                darkModeEnabled = obj.optBoolean("darkModeEnabled", false)
            )
        }

        fun serializeSensors(sensors: List<WaterSensor>): JSONArray {
            val arr = JSONArray()
            sensors.forEach { s ->
                arr.put(JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("floor", s.floor.name)
                    put("roomId", s.roomId)
                    put("roomName", s.roomName)
                    put("locationLabel", s.locationLabel)
                    put("x", s.x.toDouble())
                    put("y", s.y.toDouble())
                    put("status", s.status.name)
                    put("moisturePercent", s.moisturePercent)
                    put("flowRateLpm", s.flowRateLpm.toDouble())
                    put("batteryPercent", s.batteryPercent)
                    put("lastUpdatedMillis", s.lastUpdatedMillis)
                })
            }
            return arr
        }

        fun deserializeSensors(arr: JSONArray?): List<WaterSensor> {
            if (arr == null) return emptyList()
            val list = mutableListOf<WaterSensor>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val statusName = o.optString("status", SensorStatus.ACTIVE.name)
                val status = runCatching { SensorStatus.valueOf(statusName) }
                    .getOrDefault(SensorStatus.ACTIVE)
                val floorName = o.optString("floor", BlueprintFloor.FLOOR_2.name)
                val floor = runCatching { BlueprintFloor.valueOf(floorName) }
                    .getOrDefault(BlueprintFloor.FLOOR_2)
                list.add(
                    WaterSensor(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        floor = floor,
                        roomId = o.getString("roomId"),
                        roomName = o.getString("roomName"),
                        locationLabel = o.getString("locationLabel"),
                        x = o.getDouble("x").toFloat(),
                        y = o.getDouble("y").toFloat(),
                        status = status,
                        moisturePercent = o.optInt("moisturePercent", 12),
                        flowRateLpm = o.optDouble("flowRateLpm", 0.0).toFloat(),
                        batteryPercent = o.optInt("batteryPercent", 95),
                        lastUpdatedMillis = o.optLong("lastUpdatedMillis", System.currentTimeMillis())
                    )
                )
            }
            return list
        }

        fun serializeEvents(events: List<LeakEvent>): JSONArray {
            val arr = JSONArray()
            events.forEach { e ->
                arr.put(JSONObject().apply {
                    put("id", e.id)
                    put("sensorId", e.sensorId)
                    put("sensorName", e.sensorName)
                    put("roomName", e.roomName)
                    put("severity", e.severity)
                    put("moisturePercent", e.moisturePercent)
                    put("timestampMillis", e.timestampMillis)
                    put("resolved", e.resolved)
                    if (e.resolvedMillis != null) {
                        put("resolvedMillis", e.resolvedMillis)
                    }
                    put("valveAutoClosed", e.valveAutoClosed)
                })
            }
            return arr
        }

        fun deserializeEvents(arr: JSONArray?): List<LeakEvent> {
            if (arr == null) return emptyList()
            val list = mutableListOf<LeakEvent>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val resolvedMillis = if (o.has("resolvedMillis") && !o.isNull("resolvedMillis")) {
                    o.optLong("resolvedMillis")
                } else null
                list.add(
                    LeakEvent(
                        id = o.getString("id"),
                        sensorId = o.getString("sensorId"),
                        sensorName = o.getString("sensorName"),
                        roomName = o.getString("roomName"),
                        severity = o.optString("severity", "Critical"),
                        moisturePercent = o.optInt("moisturePercent", 75),
                        timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                        resolved = o.optBoolean("resolved", false),
                        resolvedMillis = resolvedMillis,
                        valveAutoClosed = o.optBoolean("valveAutoClosed", false)
                    )
                )
            }
            return list
        }
    }
}
