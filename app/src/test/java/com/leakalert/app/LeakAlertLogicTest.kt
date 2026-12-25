package com.leakalert.app

import com.leakalert.app.data.AppSettings
import com.leakalert.app.data.BlueprintFloor
import com.leakalert.app.data.DefaultHouseLayout
import com.leakalert.app.data.LeakAlertState
import com.leakalert.app.data.LeakAlertStorage
import com.leakalert.app.data.SensorStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LeakAlertLogicTest {

    @Test
    fun defaultHouseLayout_hasThreeFloorsAndRooftopWithSensorsAndPipes() {
        val rooms = DefaultHouseLayout.defaultRooms()
        val pipes = DefaultHouseLayout.defaultPipes()
        val sensors = DefaultHouseLayout.defaultSensors(1000L)

        BlueprintFloor.entries.forEach { floor ->
            assertTrue("Missing rooms for $floor", rooms.any { it.floor == floor })
            assertTrue("Missing pipes for $floor", pipes.any { it.floor == floor })
            assertTrue("Missing sensors for $floor", sensors.any { it.floor == floor })
        }

        assertEquals(8, sensors.size)
        assertTrue(sensors.all { it.status == SensorStatus.ACTIVE })
    }

    @Test
    fun storageSerialization_roundTripsSensorsEventsAndDarkModeSetting() {
        val sensors = DefaultHouseLayout.defaultSensors(12345L)
        val events = DefaultHouseLayout.defaultHistory(12345L)
        val settings = AppSettings(
            notificationsEnabled = false,
            autoShutoffOnLeak = true,
            soundAlertsEnabled = false,
            moistureThresholdPercent = 60,
            liveSimulationEnabled = false,
            darkModeEnabled = true
        )

        val sensorsJson = LeakAlertStorage.serializeSensors(sensors)
        val decodedSensors = LeakAlertStorage.deserializeSensors(sensorsJson)
        assertEquals(sensors.size, decodedSensors.size)
        assertEquals(sensors[0].name, decodedSensors[0].name)
        assertEquals(BlueprintFloor.FLOOR_1, decodedSensors[0].floor)
        assertEquals(BlueprintFloor.ROOFTOP, decodedSensors.last().floor)

        val eventsJson = LeakAlertStorage.serializeEvents(events)
        val decodedEvents = LeakAlertStorage.deserializeEvents(eventsJson)
        assertEquals(events.size, decodedEvents.size)
        assertEquals(events[0].roomName, decodedEvents[0].roomName)

        val settingsJson = LeakAlertStorage.serializeSettings(settings)
        val decodedSettings = LeakAlertStorage.deserializeSettings(settingsJson)
        assertFalse(decodedSettings.notificationsEnabled)
        assertTrue(decodedSettings.autoShutoffOnLeak)
        assertTrue(decodedSettings.darkModeEnabled)
        assertEquals(60, decodedSettings.moistureThresholdPercent)
    }

    @Test
    fun stateCounts_reflectActiveLeaksAndUnresolvedAlerts() {
        val sensors = DefaultHouseLayout.defaultSensors(1000L).toMutableList()
        sensors[0] = sensors[0].copy(status = SensorStatus.LEAK_DETECTED)
        sensors[1] = sensors[1].copy(status = SensorStatus.INACTIVE)

        val state = LeakAlertState(
            sensors = sensors,
            leakHistory = DefaultHouseLayout.defaultHistory(1000L)
        )

        assertEquals(1, state.activeLeaks.size)
        assertEquals(6, state.activeSensorCount)
        assertEquals(1, state.inactiveSensorCount)
        assertEquals(0, state.unresolvedAlertCount)
    }
}
