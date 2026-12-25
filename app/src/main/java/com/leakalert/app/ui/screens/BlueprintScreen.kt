package com.leakalert.app.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leakalert.app.data.BlueprintFloor
import com.leakalert.app.data.LeakAlertState
import com.leakalert.app.data.SensorStatus
import com.leakalert.app.ui.components.CleanCard
import com.leakalert.app.ui.components.SectionHeader
import com.leakalert.app.ui.components.SensorStatusBadge
import com.leakalert.app.ui.components.StatusPill
import com.leakalert.app.ui.theme.LocalIsDarkTheme
import com.leakalert.app.ui.theme.PrimaryBlue
import com.leakalert.app.ui.theme.PrimaryBlueDark
import com.leakalert.app.ui.theme.PrimaryBlueLight
import com.leakalert.app.ui.theme.StatusAmber
import com.leakalert.app.ui.theme.StatusAmberBg
import com.leakalert.app.ui.theme.StatusAmberBgDark
import com.leakalert.app.ui.theme.StatusGray
import com.leakalert.app.ui.theme.StatusGreen
import com.leakalert.app.ui.theme.StatusRed
import com.leakalert.app.ui.theme.SurfaceWhite
import kotlin.math.hypot

@Composable
fun BlueprintScreen(
    state: LeakAlertState,
    onToggleValve: () -> Unit,
    onSimulateLeak: (String) -> Unit,
    onResolveLeak: (String) -> Unit,
    onToggleSensorActive: (String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var selectedFloorName by rememberSaveable { mutableStateOf(BlueprintFloor.FLOOR_1.name) }
    val selectedFloor = runCatching { BlueprintFloor.valueOf(selectedFloorName) }
        .getOrDefault(BlueprintFloor.FLOOR_1)

    val floorRooms = remember(state.rooms, selectedFloor) {
        state.rooms.filter { it.floor == selectedFloor }
    }
    val floorPipes = remember(state.pipes, selectedFloor) {
        state.pipes.filter { it.floor == selectedFloor }
    }
    val floorSensors = remember(state.sensors, selectedFloor) {
        state.sensors.filter { it.floor == selectedFloor }
    }

    var selectedSensorId by remember { mutableStateOf(floorSensors.firstOrNull()?.id) }
    LaunchedEffect(selectedFloor, floorSensors) {
        if (floorSensors.none { it.id == selectedSensorId }) {
            selectedSensorId = floorSensors.firstOrNull()?.id
        }
    }
    val selectedSensor = floorSensors.find { it.id == selectedSensorId } ?: floorSensors.firstOrNull()

    val infiniteTransition = rememberInfiniteTransition(label = "blueprintAnim")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
    val flowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 32f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow"
    )

    val textMeasurer = rememberTextMeasurer()

    val canvasBg = if (isDark) Color(0xFF0E1726) else Color(0xFFF8FBFF)
    val gridColor = if (isDark) Color(0xFF1D2D44) else Color(0xFFE2EEF9)
    val outerWallColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF1E3A5F)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "House Blueprint",
                subtitle = selectedFloor.fullTitle,
                trailing = {
                    StatusPill(
                        text = if (state.valveOpen) "Valve ON" else "Valve OFF",
                        textColor = if (state.valveOpen) {
                            if (isDark) Color(0xFF7DD3FC) else PrimaryBlueDark
                        } else StatusAmber,
                        backgroundColor = if (state.valveOpen) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            if (isDark) StatusAmberBgDark else StatusAmberBg
                        }
                    )
                }
            )
        }

        // Clickable Floor & Rooftop Navigation
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BlueprintFloor.entries.forEach { floor ->
                    val isSelected = floor == selectedFloor
                    val hasFloorLeak = state.sensors.any {
                        it.floor == floor && it.status == SensorStatus.LEAK_DETECTED
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                hasFloorLeak && !isSelected -> StatusRed
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier.clickable { selectedFloorName = floor.name }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasFloorLeak) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) SurfaceWhite else StatusRed)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = floor.shortTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 2D Floor Plan Canvas Card
        item {
            CleanCard {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.05f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(canvasBg)
                ) {
                    val rooftopValvePos = Offset(0.54f, 0.70f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(selectedFloor, floorSensors) {
                                detectTapGestures { tapOffset ->
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()

                                    // Interactive main valve on Rooftop
                                    if (selectedFloor == BlueprintFloor.ROOFTOP) {
                                        val valvePx = Offset(rooftopValvePos.x * w, rooftopValvePos.y * h)
                                        if (hypot(tapOffset.x - valvePx.x, tapOffset.y - valvePx.y) < 58f) {
                                            onToggleValve()
                                            return@detectTapGestures
                                        }
                                    }

                                    // Check closest sensor on current floor
                                    val hit = floorSensors.minByOrNull { s ->
                                        hypot(tapOffset.x - s.x * w, tapOffset.y - s.y * h)
                                    }
                                    if (hit != null) {
                                        val dist = hypot(tapOffset.x - hit.x * w, tapOffset.y - hit.y * h)
                                        if (dist < 68f) {
                                            selectedSensorId = hit.id
                                        }
                                    }
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height

                        // Blueprint Grid
                        val gridStep = w / 16f
                        for (i in 1..15) {
                            drawLine(
                                color = gridColor,
                                start = Offset(i * gridStep, 0f),
                                end = Offset(i * gridStep, h),
                                strokeWidth = 1f
                            )
                        }
                        var y = gridStep
                        while (y < h) {
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1f
                            )
                            y += gridStep
                        }

                        // Outer floor boundary
                        drawRoundRect(
                            color = outerWallColor,
                            topLeft = Offset(w * 0.03f, h * 0.04f),
                            size = Size(w * 0.94f, h * 0.90f),
                            cornerRadius = CornerRadius(12f, 12f),
                            style = Stroke(width = 5f)
                        )

                        // Draw Rooms for current floor
                        floorRooms.forEach { room ->
                            val roomHasLeak = floorSensors.any {
                                it.roomId == room.id && it.status == SensorStatus.LEAK_DETECTED
                            }
                            val roomFill = when {
                                roomHasLeak -> if (isDark) Color(0xFF450A0A) else Color(0xFFFEE2E2)
                                room.isWaterTank -> if (isDark) Color(0xFF0C4A6E) else Color(0xFFDBEAFE)
                                room.hasPlumbing -> if (isDark) Color(0xFF162742) else Color(0xFFEFF6FF)
                                else -> if (isDark) Color(0xFF131E31) else Color(0xFFF8FAFC)
                            }
                            val roomBorder = when {
                                roomHasLeak -> StatusRed
                                room.isWaterTank -> PrimaryBlue
                                else -> if (isDark) Color(0xFF475569) else Color(0xFF64748B)
                            }

                            val topLeft = Offset(room.x * w, room.y * h)
                            val roomSize = Size(room.width * w, room.height * h)

                            drawRoundRect(
                                color = roomFill,
                                topLeft = topLeft,
                                size = roomSize,
                                cornerRadius = CornerRadius(8f, 8f)
                            )

                            // Water level visual inside tanks / storage
                            if (room.isWaterTank) {
                                val waterTop = topLeft.y + roomSize.height * 0.35f
                                drawRoundRect(
                                    color = PrimaryBlue.copy(alpha = if (isDark) 0.35f else 0.22f),
                                    topLeft = Offset(topLeft.x + 6f, waterTop),
                                    size = Size(roomSize.width - 12f, roomSize.height * 0.65f - 6f),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }

                            drawRoundRect(
                                color = roomBorder,
                                topLeft = topLeft,
                                size = roomSize,
                                cornerRadius = CornerRadius(8f, 8f),
                                style = Stroke(width = if (roomHasLeak) 3.5f else 2f)
                            )

                            drawBlueprintLabel(
                                textMeasurer = textMeasurer,
                                text = room.name,
                                topLeft = Offset(topLeft.x + 12f, topLeft.y + 10f),
                                color = when {
                                    roomHasLeak -> if (isDark) Color(0xFFFCA5A5) else StatusRed
                                    isDark -> Color(0xFFE2E8F0)
                                    else -> Color(0xFF0F172A)
                                }
                            )
                        }

                        // Draw Water Pipes for current floor
                        floorPipes.forEach { pipe ->
                            if (pipe.points.size >= 2) {
                                val path = Path().apply {
                                    moveTo(pipe.points.first().x * w, pipe.points.first().y * h)
                                    for (i in 1 until pipe.points.size) {
                                        lineTo(pipe.points[i].x * w, pipe.points[i].y * h)
                                    }
                                }
                                val pipeColor = when {
                                    !state.valveOpen -> Color(0xFF64748B)
                                    pipe.isHotWater -> Color(0xFFF97316)
                                    pipe.isMainLine -> PrimaryBlue
                                    else -> Color(0xFF38BDF8)
                                }
                                val strokeWidth = if (pipe.isMainLine) 8f else 5.5f

                                drawPath(
                                    path = path,
                                    color = pipeColor.copy(alpha = 0.35f),
                                    style = Stroke(
                                        width = strokeWidth,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )

                                if (state.valveOpen) {
                                    drawPath(
                                        path = path,
                                        color = pipeColor,
                                        style = Stroke(
                                            width = strokeWidth,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                            pathEffect = PathEffect.dashPathEffect(
                                                floatArrayOf(16f, 16f),
                                                phase = -flowOffset
                                            )
                                        )
                                    )
                                }
                            }
                        }

                        // Draw Interactive Main Water Supply Valve on Rooftop
                        if (selectedFloor == BlueprintFloor.ROOFTOP) {
                            val vCenter = Offset(rooftopValvePos.x * w, rooftopValvePos.y * h)
                            drawCircle(
                                color = if (state.valveOpen) PrimaryBlue else StatusAmber,
                                radius = 22f,
                                center = vCenter
                            )
                            drawCircle(
                                color = SurfaceWhite,
                                radius = 12f,
                                center = vCenter
                            )
                            drawBlueprintLabel(
                                textMeasurer = textMeasurer,
                                text = if (state.valveOpen) "MAIN VALVE: ON" else "MAIN VALVE: OFF",
                                topLeft = Offset(vCenter.x - 46f, vCenter.y + 26f),
                                color = if (state.valveOpen) {
                                    if (isDark) Color(0xFF7DD3FC) else PrimaryBlueDark
                                } else StatusAmber
                            )
                        }

                        // Draw Sensor Nodes for current floor
                        floorSensors.forEach { sensor ->
                            val center = Offset(sensor.x * w, sensor.y * h)
                            val isSelected = sensor.id == selectedSensor?.id

                            if (sensor.status == SensorStatus.LEAK_DETECTED) {
                                drawCircle(
                                    color = StatusRed.copy(alpha = (1f - pulseProgress) * 0.45f),
                                    radius = 18f + pulseProgress * 26f,
                                    center = center
                                )
                            }

                            if (isSelected) {
                                drawCircle(
                                    color = if (isDark) Color(0xFF7DD3FC) else PrimaryBlueDark,
                                    radius = 22f,
                                    center = center,
                                    style = Stroke(width = 3f)
                                )
                            }

                            val nodeColor = when (sensor.status) {
                                SensorStatus.ACTIVE -> StatusGreen
                                SensorStatus.INACTIVE -> StatusGray
                                SensorStatus.LEAK_DETECTED -> StatusRed
                            }

                            drawCircle(
                                color = SurfaceWhite,
                                radius = 15f,
                                center = center
                            )
                            drawCircle(
                                color = nodeColor,
                                radius = 11f,
                                center = center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Legend Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendDot("Main Pipe", PrimaryBlue)
                    LegendDot("Hot Pipe", Color(0xFFF97316))
                    LegendDot("Active", StatusGreen)
                    LegendDot("Inactive", StatusGray)
                    LegendDot("Leak", StatusRed)
                }

                if (selectedFloor == BlueprintFloor.ROOFTOP) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onToggleValve,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.valveOpen) StatusAmber else PrimaryBlue
                        )
                    ) {
                        Text(
                            if (state.valveOpen) "Close Rooftop Main Water Valve"
                            else "Open Rooftop Main Water Valve"
                        )
                    }
                }
            }
        }

        // Selected Sensor Inspection Card
        if (selectedSensor != null) {
            item {
                CleanCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedSensor.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${selectedSensor.roomName} • ${selectedSensor.locationLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SensorStatusBadge(selectedSensor.status)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Moisture: ${selectedSensor.moisturePercent}%", style = MaterialTheme.typography.bodyLarge)
                        Text("Flow: ${selectedSensor.flowRateLpm} L/m", style = MaterialTheme.typography.bodyLarge)
                        Text("Battery: ${selectedSensor.batteryPercent}%", style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedSensor.status == SensorStatus.LEAK_DETECTED) {
                            Button(
                                onClick = { onResolveLeak(selectedSensor.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Clear Leak")
                            }
                        } else {
                            Button(
                                onClick = { onSimulateLeak(selectedSensor.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusRed),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Simulate Leak Here")
                            }
                        }
                        if (selectedSensor.status != SensorStatus.LEAK_DETECTED) {
                            OutlinedButton(
                                onClick = { onToggleSensorActive(selectedSensor.id) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    if (selectedSensor.status == SensorStatus.ACTIVE) "Set Inactive" else "Set Active"
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBlueprintLabel(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    color: Color
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    )
    drawText(
        textLayoutResult = result,
        topLeft = topLeft
    )
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
