package com.leakalert.app.data

object DefaultHouseLayout {
    fun defaultRooms(): List<BlueprintRoom> = listOf(
        // Floor 1: Basement
        BlueprintRoom(
            id = "basement_storage",
            name = "Water Storage",
            floor = BlueprintFloor.FLOOR_1,
            x = 0.06f,
            y = 0.08f,
            width = 0.44f,
            height = 0.50f,
            hasPlumbing = true,
            isWaterTank = true
        ),
        BlueprintRoom(
            id = "basement_pump",
            name = "Pump & Sump Zone",
            floor = BlueprintFloor.FLOOR_1,
            x = 0.52f,
            y = 0.08f,
            width = 0.42f,
            height = 0.50f,
            hasPlumbing = true
        ),
        BlueprintRoom(
            id = "basement_utility",
            name = "Basement Corridor",
            floor = BlueprintFloor.FLOOR_1,
            x = 0.06f,
            y = 0.60f,
            width = 0.88f,
            height = 0.30f,
            hasPlumbing = true
        ),

        // Floor 2: Hall & Kitchen
        BlueprintRoom(
            id = "hall_f2",
            name = "Hall",
            floor = BlueprintFloor.FLOOR_2,
            x = 0.06f,
            y = 0.08f,
            width = 0.43f,
            height = 0.82f,
            hasPlumbing = false
        ),
        BlueprintRoom(
            id = "kitchen_f2",
            name = "Kitchen",
            floor = BlueprintFloor.FLOOR_2,
            x = 0.51f,
            y = 0.08f,
            width = 0.43f,
            height = 0.82f,
            hasPlumbing = true
        ),

        // Floor 3: Main Bedroom & Guest Bedroom with Bathrooms
        BlueprintRoom(
            id = "main_bedroom",
            name = "Main Bedroom",
            floor = BlueprintFloor.FLOOR_3,
            x = 0.06f,
            y = 0.08f,
            width = 0.43f,
            height = 0.50f,
            hasPlumbing = false
        ),
        BlueprintRoom(
            id = "main_bath",
            name = "Main Bath",
            floor = BlueprintFloor.FLOOR_3,
            x = 0.06f,
            y = 0.60f,
            width = 0.43f,
            height = 0.30f,
            hasPlumbing = true
        ),
        BlueprintRoom(
            id = "guest_bedroom",
            name = "Guest Bedroom",
            floor = BlueprintFloor.FLOOR_3,
            x = 0.51f,
            y = 0.08f,
            width = 0.43f,
            height = 0.50f,
            hasPlumbing = false
        ),
        BlueprintRoom(
            id = "guest_bath",
            name = "Guest Bath",
            floor = BlueprintFloor.FLOOR_3,
            x = 0.51f,
            y = 0.60f,
            width = 0.43f,
            height = 0.30f,
            hasPlumbing = true
        ),

        // Rooftop: Main Water Tank & Supply Manifold
        BlueprintRoom(
            id = "rooftop_deck",
            name = "Rooftop Terrace",
            floor = BlueprintFloor.ROOFTOP,
            x = 0.06f,
            y = 0.08f,
            width = 0.88f,
            height = 0.82f,
            hasPlumbing = false
        ),
        BlueprintRoom(
            id = "rooftop_tank",
            name = "Main Water Tank",
            floor = BlueprintFloor.ROOFTOP,
            x = 0.12f,
            y = 0.16f,
            width = 0.38f,
            height = 0.40f,
            hasPlumbing = true,
            isWaterTank = true
        ),
        BlueprintRoom(
            id = "rooftop_manifold",
            name = "Supply Manifold",
            floor = BlueprintFloor.ROOFTOP,
            x = 0.56f,
            y = 0.16f,
            width = 0.32f,
            height = 0.40f,
            hasPlumbing = true
        )
    )

    fun defaultPipes(): List<PipeSegment> = listOf(
        // Floor 1 (Basement) Pipes
        PipeSegment(
            id = "f1_main_storage",
            label = "Basement Storage Line",
            floor = BlueprintFloor.FLOOR_1,
            isMainLine = true,
            points = listOf(
                PipePoint(0.28f, 0.24f),
                PipePoint(0.28f, 0.75f),
                PipePoint(0.74f, 0.75f),
                PipePoint(0.74f, 0.32f)
            )
        ),
        PipeSegment(
            id = "f1_hot_boiler",
            label = "Basement Heater Line",
            floor = BlueprintFloor.FLOOR_1,
            isHotWater = true,
            points = listOf(
                PipePoint(0.74f, 0.50f),
                PipePoint(0.46f, 0.50f),
                PipePoint(0.46f, 0.84f)
            )
        ),

        // Floor 2 (Hall & Kitchen) Pipes
        PipeSegment(
            id = "f2_kitchen_main",
            label = "Kitchen Cold Supply",
            floor = BlueprintFloor.FLOOR_2,
            isMainLine = true,
            points = listOf(
                PipePoint(0.56f, 0.14f),
                PipePoint(0.56f, 0.68f),
                PipePoint(0.82f, 0.68f)
            )
        ),
        PipeSegment(
            id = "f2_kitchen_sink_branch",
            label = "Kitchen Sink Branch",
            floor = BlueprintFloor.FLOOR_2,
            points = listOf(
                PipePoint(0.56f, 0.30f),
                PipePoint(0.74f, 0.30f)
            )
        ),
        PipeSegment(
            id = "f2_kitchen_hot",
            label = "Kitchen Hot Water",
            floor = BlueprintFloor.FLOOR_2,
            isHotWater = true,
            points = listOf(
                PipePoint(0.59f, 0.14f),
                PipePoint(0.59f, 0.36f),
                PipePoint(0.74f, 0.36f)
            )
        ),

        // Floor 3 (Bedrooms & Bathrooms) Pipes
        PipeSegment(
            id = "f3_riser_spine",
            label = "Floor 3 Main Supply",
            floor = BlueprintFloor.FLOOR_3,
            isMainLine = true,
            points = listOf(
                PipePoint(0.48f, 0.56f),
                PipePoint(0.48f, 0.76f),
                PipePoint(0.26f, 0.76f)
            )
        ),
        PipeSegment(
            id = "f3_guest_branch",
            label = "Guest Bath Supply",
            floor = BlueprintFloor.FLOOR_3,
            points = listOf(
                PipePoint(0.48f, 0.76f),
                PipePoint(0.74f, 0.76f)
            )
        ),
        PipeSegment(
            id = "f3_hot_branch",
            label = "Master Bath Hot Line",
            floor = BlueprintFloor.FLOOR_3,
            isHotWater = true,
            points = listOf(
                PipePoint(0.45f, 0.56f),
                PipePoint(0.45f, 0.82f),
                PipePoint(0.26f, 0.82f)
            )
        ),

        // Rooftop Pipes
        PipeSegment(
            id = "roof_tank_to_valve",
            label = "Tank Outlet to Main Valve",
            floor = BlueprintFloor.ROOFTOP,
            isMainLine = true,
            points = listOf(
                PipePoint(0.31f, 0.48f),
                PipePoint(0.31f, 0.70f),
                PipePoint(0.74f, 0.70f),
                PipePoint(0.74f, 0.38f)
            )
        ),
        PipeSegment(
            id = "roof_downcomer",
            label = "Building Downcomer Riser",
            floor = BlueprintFloor.ROOFTOP,
            points = listOf(
                PipePoint(0.74f, 0.70f),
                PipePoint(0.86f, 0.70f),
                PipePoint(0.86f, 0.84f)
            )
        )
    )

    fun defaultSensors(now: Long = System.currentTimeMillis()): List<WaterSensor> = listOf(
        // Floor 1: Basement
        WaterSensor(
            id = "sensor_basement_storage",
            name = "Basement Storage Sensor",
            floor = BlueprintFloor.FLOOR_1,
            roomId = "basement_storage",
            roomName = "Basement • Water Storage",
            locationLabel = "Reserve Tank Base",
            x = 0.28f,
            y = 0.34f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 14,
            flowRateLpm = 0.6f,
            batteryPercent = 97,
            lastUpdatedMillis = now
        ),
        WaterSensor(
            id = "sensor_basement_sump",
            name = "Sump Pump Sensor",
            floor = BlueprintFloor.FLOOR_1,
            roomId = "basement_pump",
            roomName = "Basement • Pump Zone",
            locationLabel = "Sump Pit & Boiler",
            x = 0.74f,
            y = 0.34f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 16,
            flowRateLpm = 0.3f,
            batteryPercent = 92,
            lastUpdatedMillis = now
        ),

        // Floor 2: Hall & Kitchen
        WaterSensor(
            id = "sensor_kitchen_sink",
            name = "Kitchen Sink Sensor",
            floor = BlueprintFloor.FLOOR_2,
            roomId = "kitchen_f2",
            roomName = "Floor 2 • Kitchen",
            locationLabel = "Under Main Sink",
            x = 0.74f,
            y = 0.32f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 13,
            flowRateLpm = 1.1f,
            batteryPercent = 95,
            lastUpdatedMillis = now
        ),
        WaterSensor(
            id = "sensor_dishwasher",
            name = "Dishwasher Line Sensor",
            floor = BlueprintFloor.FLOOR_2,
            roomId = "kitchen_f2",
            roomName = "Floor 2 • Kitchen",
            locationLabel = "Behind Dishwasher",
            x = 0.82f,
            y = 0.68f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 11,
            flowRateLpm = 0.0f,
            batteryPercent = 90,
            lastUpdatedMillis = now
        ),

        // Floor 3: Main Bedroom & Guest Bedroom Bathrooms
        WaterSensor(
            id = "sensor_master_bath",
            name = "Main Bath Sensor",
            floor = BlueprintFloor.FLOOR_3,
            roomId = "main_bath",
            roomName = "Floor 3 • Main Bath",
            locationLabel = "Shower & Vanity Base",
            x = 0.26f,
            y = 0.76f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 17,
            flowRateLpm = 0.4f,
            batteryPercent = 88,
            lastUpdatedMillis = now
        ),
        WaterSensor(
            id = "sensor_guest_bath",
            name = "Guest Bath Sensor",
            floor = BlueprintFloor.FLOOR_3,
            roomId = "guest_bath",
            roomName = "Floor 3 • Guest Bath",
            locationLabel = "Toilet Supply Valve",
            x = 0.74f,
            y = 0.76f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 12,
            flowRateLpm = 0.0f,
            batteryPercent = 94,
            lastUpdatedMillis = now
        ),

        // Rooftop: Main Water Tank & Supply Manifold
        WaterSensor(
            id = "sensor_rooftop_tank",
            name = "Rooftop Tank Sensor",
            floor = BlueprintFloor.ROOFTOP,
            roomId = "rooftop_tank",
            roomName = "Rooftop • Water Tank",
            locationLabel = "Tank Overflow Tray",
            x = 0.31f,
            y = 0.44f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 10,
            flowRateLpm = 1.5f,
            batteryPercent = 98,
            lastUpdatedMillis = now
        ),
        WaterSensor(
            id = "sensor_rooftop_valve",
            name = "Main Manifold Sensor",
            floor = BlueprintFloor.ROOFTOP,
            roomId = "rooftop_manifold",
            roomName = "Rooftop • Manifold",
            locationLabel = "Main Riser Junction",
            x = 0.74f,
            y = 0.38f,
            status = SensorStatus.ACTIVE,
            moisturePercent = 11,
            flowRateLpm = 1.5f,
            batteryPercent = 96,
            lastUpdatedMillis = now
        )
    )

    fun defaultHistory(now: Long = System.currentTimeMillis()): List<LeakEvent> = listOf(
        LeakEvent(
            id = "evt_seed_1",
            sensorId = "sensor_basement_sump",
            sensorName = "Sump Pump Sensor",
            roomName = "Basement • Pump Zone",
            severity = "Moderate",
            moisturePercent = 64,
            timestampMillis = now - 86_400_000L * 2,
            resolved = true,
            resolvedMillis = now - 86_400_000L * 2 + 900_000L,
            valveAutoClosed = true
        ),
        LeakEvent(
            id = "evt_seed_2",
            sensorId = "sensor_kitchen_sink",
            sensorName = "Kitchen Sink Sensor",
            roomName = "Floor 2 • Kitchen",
            severity = "Critical",
            moisturePercent = 82,
            timestampMillis = now - 86_400_000L * 5,
            resolved = true,
            resolvedMillis = now - 86_400_000L * 5 + 1_200_000L,
            valveAutoClosed = true
        )
    )
}
