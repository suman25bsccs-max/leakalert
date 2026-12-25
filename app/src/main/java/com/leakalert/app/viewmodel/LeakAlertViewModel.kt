package com.leakalert.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.leakalert.app.data.AppSettings
import com.leakalert.app.data.DefaultHouseLayout
import com.leakalert.app.data.LeakAlertState
import com.leakalert.app.data.LeakAlertStorage
import com.leakalert.app.data.LeakEvent
import com.leakalert.app.data.SensorStatus
import com.leakalert.app.notifications.LeakNotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class LeakAlertViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LeakAlertStorage(application.applicationContext)
    private val notifier = LeakNotificationHelper(application.applicationContext)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<LeakAlertState> = _state.asStateFlow()

    init {
        startTelemetrySimulation()
    }

    private fun loadInitialState(): LeakAlertState {
        val persisted = storage.loadState()
        val rooms = DefaultHouseLayout.defaultRooms()
        val pipes = DefaultHouseLayout.defaultPipes()
        return if (persisted != null && persisted.sensors.isNotEmpty()) {
            LeakAlertState(
                sensors = persisted.sensors,
                rooms = rooms,
                pipes = pipes,
                valveOpen = persisted.valveOpen,
                valveLastChangedMillis = persisted.valveLastChangedMillis,
                leakHistory = persisted.leakHistory,
                settings = persisted.settings
            )
        } else {
            val initial = LeakAlertState(
                sensors = DefaultHouseLayout.defaultSensors(),
                rooms = rooms,
                pipes = pipes,
                valveOpen = true,
                valveLastChangedMillis = System.currentTimeMillis(),
                leakHistory = DefaultHouseLayout.defaultHistory(),
                settings = AppSettings()
            )
            storage.saveState(initial)
            initial
        }
    }

    private fun startTelemetrySimulation() {
        viewModelScope.launch {
            while (true) {
                delay(4000L)
                val current = _state.value
                if (!current.settings.liveSimulationEnabled) continue

                val now = System.currentTimeMillis()
                val updatedSensors = current.sensors.map { sensor ->
                    when (sensor.status) {
                        SensorStatus.ACTIVE -> {
                            val delta = Random.nextInt(-1, 2)
                            val newMoisture = (sensor.moisturePercent + delta).coerceIn(8, 22)
                            val newFlow = if (current.valveOpen) {
                                ((sensor.flowRateLpm + Random.nextFloat() * 0.2f - 0.1f)
                                    .coerceIn(0f, 1.8f) * 10f).toInt() / 10f
                            } else {
                                0.0f
                            }
                            sensor.copy(
                                moisturePercent = newMoisture,
                                flowRateLpm = newFlow,
                                lastUpdatedMillis = now
                            )
                        }
                        SensorStatus.LEAK_DETECTED -> {
                            val newFlow = if (current.valveOpen) {
                                ((sensor.flowRateLpm + Random.nextFloat() * 0.4f - 0.2f)
                                    .coerceIn(3.5f, 8.5f) * 10f).toInt() / 10f
                            } else {
                                0.2f
                            }
                            sensor.copy(
                                flowRateLpm = newFlow,
                                lastUpdatedMillis = now
                            )
                        }
                        SensorStatus.INACTIVE -> sensor
                    }
                }
                _state.update { it.copy(sensors = updatedSensors) }
                // Persist periodically without heavy churn
            }
        }
    }

    private fun commitState(transform: (LeakAlertState) -> LeakAlertState) {
        _state.update { current ->
            val next = transform(current)
            storage.saveState(next)
            next
        }
    }

    fun toggleValve() {
        setValveOpen(!_state.value.valveOpen)
    }

    fun setValveOpen(open: Boolean) {
        val now = System.currentTimeMillis()
        commitState { current ->
            val updatedSensors = current.sensors.map { sensor ->
                if (!open && sensor.status != SensorStatus.INACTIVE) {
                    sensor.copy(flowRateLpm = 0.0f, lastUpdatedMillis = now)
                } else {
                    sensor
                }
            }
            current.copy(
                valveOpen = open,
                valveLastChangedMillis = now,
                sensors = updatedSensors
            )
        }
    }

    fun toggleSensorActive(sensorId: String) {
        val now = System.currentTimeMillis()
        commitState { current ->
            val updated = current.sensors.map { sensor ->
                if (sensor.id != sensorId) sensor
                else {
                    when (sensor.status) {
                        SensorStatus.ACTIVE -> sensor.copy(
                            status = SensorStatus.INACTIVE,
                            flowRateLpm = 0.0f,
                            lastUpdatedMillis = now
                        )
                        SensorStatus.INACTIVE -> sensor.copy(
                            status = SensorStatus.ACTIVE,
                            moisturePercent = 12,
                            lastUpdatedMillis = now
                        )
                        SensorStatus.LEAK_DETECTED -> sensor
                    }
                }
            }
            current.copy(sensors = updated)
        }
    }

    fun simulateLeakOnSensor(sensorId: String) {
        val now = System.currentTimeMillis()
        val current = _state.value
        val target = current.sensors.find { it.id == sensorId } ?: return

        val moisture = Random.nextInt(76, 95)
        val autoClose = current.settings.autoShutoffOnLeak
        val severity = if (moisture >= 82) "Critical" else "Moderate"

        val newEvent = LeakEvent(
            id = "evt_${now}_${Random.nextInt(100, 999)}",
            sensorId = target.id,
            sensorName = target.name,
            roomName = target.roomName,
            severity = severity,
            moisturePercent = moisture,
            timestampMillis = now,
            resolved = false,
            valveAutoClosed = autoClose
        )

        commitState { state ->
            val updatedSensors = state.sensors.map { s ->
                if (s.id == sensorId) {
                    s.copy(
                        status = SensorStatus.LEAK_DETECTED,
                        moisturePercent = moisture,
                        flowRateLpm = if (autoClose) 0.4f else 6.4f,
                        lastUpdatedMillis = now
                    )
                } else s
            }
            state.copy(
                sensors = updatedSensors,
                valveOpen = if (autoClose) false else state.valveOpen,
                valveLastChangedMillis = if (autoClose) now else state.valveLastChangedMillis,
                leakHistory = listOf(newEvent) + state.leakHistory
            )
        }

        if (current.settings.notificationsEnabled) {
            notifier.showLeakNotification(
                roomName = target.roomName,
                sensorName = target.name,
                moisturePercent = moisture,
                valveAutoClosed = autoClose
            )
        }
    }

    fun simulateRandomLeak() {
        val current = _state.value
        val candidates = current.sensors.filter { it.status == SensorStatus.ACTIVE }
            .ifEmpty { current.sensors.filter { it.status != SensorStatus.LEAK_DETECTED } }
            .ifEmpty { current.sensors }
        val picked = candidates.randomOrNull() ?: return
        simulateLeakOnSensor(picked.id)
    }

    fun simulateRoomLeak(roomId: String) {
        val target = _state.value.sensors.firstOrNull { it.roomId == roomId }
        if (target != null) {
            simulateLeakOnSensor(target.id)
        }
    }

    fun resolveSensorLeak(sensorId: String) {
        val now = System.currentTimeMillis()
        commitState { current ->
            val updatedSensors = current.sensors.map { s ->
                if (s.id == sensorId && s.status == SensorStatus.LEAK_DETECTED) {
                    s.copy(
                        status = SensorStatus.ACTIVE,
                        moisturePercent = 14,
                        flowRateLpm = if (current.valveOpen) 0.4f else 0.0f,
                        lastUpdatedMillis = now
                    )
                } else s
            }
            val updatedHistory = current.leakHistory.map { evt ->
                if (evt.sensorId == sensorId && !evt.resolved) {
                    evt.copy(resolved = true, resolvedMillis = now)
                } else evt
            }
            current.copy(sensors = updatedSensors, leakHistory = updatedHistory)
        }
    }

    fun resolveEvent(eventId: String) {
        val now = System.currentTimeMillis()
        val event = _state.value.leakHistory.find { it.id == eventId } ?: return
        commitState { current ->
            val updatedHistory = current.leakHistory.map { evt ->
                if (evt.id == eventId && !evt.resolved) {
                    evt.copy(resolved = true, resolvedMillis = now)
                } else evt
            }
            val stillHasUnresolvedForSensor = updatedHistory.any {
                it.sensorId == event.sensorId && !it.resolved
            }
            val updatedSensors = if (!stillHasUnresolvedForSensor) {
                current.sensors.map { s ->
                    if (s.id == event.sensorId && s.status == SensorStatus.LEAK_DETECTED) {
                        s.copy(
                            status = SensorStatus.ACTIVE,
                            moisturePercent = 14,
                            flowRateLpm = if (current.valveOpen) 0.4f else 0.0f,
                            lastUpdatedMillis = now
                        )
                    } else s
                }
            } else current.sensors

            current.copy(sensors = updatedSensors, leakHistory = updatedHistory)
        }
    }

    fun resolveAllLeaks() {
        val now = System.currentTimeMillis()
        commitState { current ->
            val updatedSensors = current.sensors.map { s ->
                if (s.status == SensorStatus.LEAK_DETECTED) {
                    s.copy(
                        status = SensorStatus.ACTIVE,
                        moisturePercent = 14,
                        flowRateLpm = if (current.valveOpen) 0.4f else 0.0f,
                        lastUpdatedMillis = now
                    )
                } else s
            }
            val updatedHistory = current.leakHistory.map { evt ->
                if (!evt.resolved) evt.copy(resolved = true, resolvedMillis = now) else evt
            }
            current.copy(sensors = updatedSensors, leakHistory = updatedHistory)
        }
    }

    fun clearResolvedHistory() {
        commitState { current ->
            current.copy(leakHistory = current.leakHistory.filter { !it.resolved })
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        commitState { current ->
            current.copy(settings = transform(current.settings))
        }
    }

    fun sendTestNotification() {
        notifier.showTestNotification()
    }

    fun resetDemoData() {
        storage.clearAll()
        val now = System.currentTimeMillis()
        val fresh = LeakAlertState(
            sensors = DefaultHouseLayout.defaultSensors(now),
            rooms = DefaultHouseLayout.defaultRooms(),
            pipes = DefaultHouseLayout.defaultPipes(),
            valveOpen = true,
            valveLastChangedMillis = now,
            leakHistory = DefaultHouseLayout.defaultHistory(now),
            settings = AppSettings()
        )
        storage.saveState(fresh)
        _state.value = fresh
    }
}
