package com.aethernet.aethercontrol.ui.screens

// =============================================================================
// JoystickScreen.kt — "Control del Rover" (mockup Stitch screen
// 449c922f193749fb84a497feadf994ef) + lógica MOV-05 RF-1.2 / MOV-06 (drag →
// X,Y -1..1 → JoystickMapper → PWM tank MQTT).
// Diseño: header fijo compartido (StitchHeader), barra telemetría RF, joystick
// Canvas (base 200dp + thumb 80dp), coordenadas monospace, [AUTO][MANUAL][PARAR],
// PARADA EMERGENCIA (vm.stop, fail-stop real), y bottom nav compartido.
// Se eliminó: slider Velocidad, Carga Motor y PWM L/R (no implementados en backend).
// Paleta: stitchColors() — claro/oscuro según el sistema (StitchUi.kt).
// Datos reales del VM: X/Y, isActive, error, MQTT, telemetría continua.
// =============================================================================

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aethernet.aethercontrol.data.mqtt.MqttConnectionState
import com.aethernet.aethercontrol.domain.model.JoystickMapper
import com.aethernet.aethercontrol.ui.components.StitchBottomNav
import com.aethernet.aethercontrol.ui.components.StitchHeader
import com.aethernet.aethercontrol.ui.components.stitchColors
import com.aethernet.aethercontrol.ui.viewmodel.JoystickViewModel
import kotlin.math.roundToInt

/**
 * JoystickScreen — "Control del Rover" (mockup Stitch) con el ViewModel real.
 * Si vienes de React: `<RoverControl onMove={vm.onPositionChanged} onStop={vm.stop} />`.
 */
@Composable
fun JoystickScreen(
    vm: JoystickViewModel,
    onBack: () -> Unit,
    onOpenPin: () -> Unit = {}, // nav "Acceso" desde bottom nav
    onOpenHistorial: () -> Unit = {}, // nav "Historial"
    onOpenAjustes: () -> Unit = {} // nav "Ajustes"
) {
    val s by vm.uiState.collectAsStateWithLifecycle()
    val mqtt by vm.mqttState.collectAsStateWithLifecycle()
    val telem by vm.roverTelemetry.collectAsStateWithLifecycle(initialValue = null) // 1Hz keep-alive
    val C = stitchColors() // paleta según tema claro/oscuro (StitchUi)

    val connected = mqtt is MqttConnectionState.Connected

    Scaffold(
        containerColor = C.Background,
        topBar = {
            // Header fijo compartido (logo + "Rover" + chip Conectado — MQTT real).
            StitchHeader(title = "Rover", connected = connected)
        },
        bottomBar = {
            // Nav inferior compartido 5 pestañas — Rover activo.
            StitchBottomNav(
                current = "rover",
                onInicio = onBack,
                onRover = {},
                onAcceso = onOpenPin,
                onHistorial = onOpenHistorial,
                onAjustes = onOpenAjustes
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---- Barra telemetría superior (mockup) ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "RF",
                        tint = C.Outline,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "RF: ████░░ 45ms",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyMedium,
                        color = C.OnSurface
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(C.SecondaryGreen, CircleShape)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "LINK ACTIVO",
                        style = MaterialTheme.typography.labelSmall,
                        color = C.OnSurfaceVariant
                    )
                }
            }

            // ---- Área principal: joystick + coordenadas ----
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardLow, RoundedCornerShape(12.dp))
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                JoystickCanvas(vm = vm, x = s.x, y = s.y, isActive = s.isActive, enabled = !s.autoMode)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "X: %+.1f  Y: %+.1f".format(s.x, s.y),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyMedium,
                    color = C.OnSurface,
                    modifier = Modifier
                        .background(C.CardSurface, RoundedCornerShape(6.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
                if (s.autoMode) {
                    // RF-3.2: indicador de navegación autónoma activa
                    Text(
                        text = "Modo AUTO — el rover se guía por sensores " +
                            "(evasión HC-SR04 + anti-caída TCRT5000). Joystick deshabilitado.",
                        style = MaterialTheme.typography.labelMedium,
                        color = C.SecondaryGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // ---- Fila de control AUTO / MANUAL / PARAR ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ControlButton(
                    label = "AUTO",
                    active = s.autoMode,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.setAutoMode(true) } // RF-3.2: navegación autónoma real (mode 2)
                )
                ControlButton(
                    label = "MANUAL",
                    active = !s.autoMode,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.setAutoMode(false) } // vuelve a manual + stop seguro
                )
                ControlButton(
                    label = "PARAR",
                    active = false,
                    icon = Icons.Default.PanTool,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.stop() } // real: apaga AUTO si activo + 0,0 mode 0 (fail-stop)
                )
            }

            // ---- PARADA EMERGENCIA (real: vm.stop() fuerza 0,0 inmediato + apaga AUTO) ----
            Button(
                onClick = { vm.stop() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = C.ErrorRed,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Emergencia",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "PARADA EMERGENCIA",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            s.error?.let { err ->
                Text(text = err, color = C.ErrorRed, style = MaterialTheme.typography.bodySmall)
            }

            // ---- Grid telemetría inferior (Distancia REAl, Bordes REAl) ----
            // Se eliminó Carga Motor y PWM L/R (no implementados en backend)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryCell(
                    "Distancia",
                    telem?.ultrasonic_cm?.let { "%.1f cm".format(it.toFloat()) } ?: "--",
                    Modifier.weight(1f),
                    valueColor = when {
                        (telem?.ultrasonic_cm?.toFloat() ?: 999f) < 15f -> C.ErrorRed // crítico
                        (telem?.ultrasonic_cm?.toFloat() ?: 999f) < 30f -> C.PrimaryBlue // obstáculo
                        else -> C.OnSurface
                    }
                )
                TelemetryCell(
                    "Sensores Borde",
                    if (telem == null || (telem?.ir_left == null && telem?.ir_center == null && telem?.ir_right == null)) {
                        "--"
                    } else {
                        val (l, c, r) = listOf(telem?.ir_left, telem?.ir_center, telem?.ir_right)
                        "[${if (l == true) "●" else "○"}][${if (c == true) "●" else "○"}][${if (r == true) "●" else "○"}]"
                    },
                    Modifier.weight(1f),
                    valueColor = C.PrimaryBlue
                )
            }
        }
    }
}

/**
 * Joystick Canvas (mockup: base 200dp gris borde blanco, thumb 80dp azul)
 * con la lógica de drag real: normalizeInCircle → vm.onPositionChanged;
 * onReleased → stop 0,0 (fail-safe). Anillo verde si isActive (feedback drag).
 */
@Composable
private fun JoystickCanvas(
    vm: JoystickViewModel,
    x: Float,
    y: Float,
    isActive: Boolean,
    enabled: Boolean = true // RF-3.2: false en modo AUTO — el drag no toca el VM
) {
    val C = stitchColors()
    val baseRadiusDp = 100.dp // mockup 200dp diámetro
    val thumbRadiusDp = 40.dp // mockup 80dp diámetro
    val basePx = with(LocalDensity.current) { baseRadiusDp.toPx() }
    val thumbPx = with(LocalDensity.current) { thumbRadiusDp.toPx() }
    val thumbOffsetX = x * basePx
    val thumbOffsetY = -y * basePx // Y canvas abajo; joystick Y+ adelante
    var boxCenter by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .size(baseRadiusDp * 2)
            .onGloballyPositioned { coords ->
                boxCenter = Offset(coords.size.width / 2f, coords.size.height / 2f)
            }
            // key = enabled: reinicia el detector al cambiar de modo
            .pointerInput(enabled) {
                detectDragGestures(
                    onDragStart = { offset ->
                        if (!enabled) return@detectDragGestures // AUTO: joystick ignorado
                        val (nx, ny) = JoystickMapper.normalizeInCircle(
                            offset.x - boxCenter.x,
                            offset.y - boxCenter.y,
                            basePx,
                            invertY = true
                        )
                        vm.onPositionChanged(nx, ny)
                    },
                    onDragEnd = { if (enabled) vm.onReleased() }, // en AUTO no enviar 0,0,0
                    onDragCancel = { if (enabled) vm.onReleased() },
                    onDrag = { change, _ ->
                        if (!enabled) return@detectDragGestures
                        change.consume()
                        val (nx, ny) = JoystickMapper.normalizeInCircle(
                            change.position.x - boxCenter.x,
                            change.position.y - boxCenter.y,
                            basePx,
                            invertY = true
                        )
                        vm.onPositionChanged(nx, ny)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            // Base + borde (mockup border-4 white)
            drawCircle(color = C.CardHigh, radius = basePx, center = center)
            drawCircle(
                color = Color.White,
                radius = basePx,
                center = center,
                style = Stroke(width = 4.dp.toPx())
            )
            // Marcas N/S/E/O (mockup 4 pills outline-variant)
            listOf(
                Offset(center.x, center.y - basePx + 16.dp.toPx()),
                Offset(center.x, center.y + basePx - 16.dp.toPx()),
                Offset(center.x - basePx + 16.dp.toPx(), center.y),
                Offset(center.x + basePx - 16.dp.toPx(), center.y)
            ).forEach { p ->
                drawCircle(color = C.OutlineVariant, radius = 3.dp.toPx(), center = p)
            }
            // Anillo verde mientras drag activo (feedback real del VM)
            if (isActive) {
                drawCircle(
                    color = C.SecondaryGreen,
                    radius = basePx,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            // Thumb azul (mockup bg-primary) + highlight blanco alpha 0.2
            val thumbCenter = Offset(center.x + thumbOffsetX, center.y + thumbOffsetY)
            drawCircle(color = C.PrimaryBlue, radius = thumbPx, center = thumbCenter)
            drawCircle(
                color = Color.White.copy(alpha = 0.2f),
                radius = thumbPx * 0.5f,
                center = thumbCenter
            )
        }
    }
}

/**
 * Botón de control del mockup: activo = fondo primario; inactivo = surface-variant.
 */
@Composable
private fun ControlButton(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val C = stitchColors()
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) C.PrimaryBlue else C.CardHigh,
            contentColor = if (active) C.OnPrimaryContainer else C.OnSurfaceVariant
        )
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/** Celda telemetría inferior: etiqueta uppercase + valor monospace. */
@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color(0xFF1A1C1C)
) {
    val C = stitchColors()
    Column(
        modifier = modifier
            .background(C.CardLow, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = C.OnSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor
        )
    }
}
