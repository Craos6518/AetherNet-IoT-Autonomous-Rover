package com.aethernet.aethercontrol.ui.screens

// =============================================================================
// PinScreen.kt — "Control de Acceso" (mockup Stitch screen
// 59b8c7fe0126451c9dc92264a9b1dd6d) + lógica MOV-04 HU-01 RF-2.2 (PinViewModel:
// sendPin → MQTT aethernet/access/command).
// Diseño: header/nav compartidos (StitchUi), card puerta grande (CERRADA/
// ABIERTA según confirmación real), card PIN con cajas estilo OTP (BasicTextField
// invisible con teclado numérico del sistema → onPinDigit), botón DESBLOQUEAR
// (sendPin real) y "Historial Reciente" REAL vía GET /api/access-events limit 5.
// Paleta: stitchColors() — claro/oscuro según el sistema (StitchUi.kt).
// Keypad 4x4 físico MEGA sigue activo en paralelo (keypad_control.cpp:51).
// =============================================================================

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aethernet.aethercontrol.data.mqtt.MqttConnectionState
import com.aethernet.aethercontrol.data.remote.dto.AccessEventOut
import com.aethernet.aethercontrol.ui.components.StitchBottomNav
import com.aethernet.aethercontrol.ui.components.StitchHeader
import com.aethernet.aethercontrol.ui.components.stitchColors
import com.aethernet.aethercontrol.ui.viewmodel.PinViewModel

/**
 * PinScreen — "Control de Acceso" (mockup Stitch) con ViewModel real.
 */
@Composable
fun PinScreen(
    vm: PinViewModel,
    onBack: () -> Unit,
    onOpenRover: () -> Unit = {}, // nav "Rover" desde bottom nav
    onOpenHistorial: () -> Unit = {}, // nav "Historial"
    onOpenAjustes: () -> Unit = {} // nav "Ajustes"
) {
    val s by vm.pinState.collectAsStateWithLifecycle()
    val mqtt by vm.mqttState.collectAsStateWithLifecycle()
    val C = stitchColors() // paleta según tema claro/oscuro (StitchUi)

    val connected = mqtt is MqttConnectionState.Connected
    // Puerta ABIERTA solo mientras la confirmación real (push access success) está viva (3s, cooldownJob).
    val doorOpen = s.lastResultSuccess == true

    Scaffold(
        containerColor = C.Background,
        topBar = {
            // Header fijo compartido (logo + "Acceso" + chip Conectado — MQTT real).
            StitchHeader(title = "Acceso", connected = connected)
        },
        bottomBar = {
            // Nav inferior compartido 5 pestañas — Acceso activo.
            StitchBottomNav(
                current = "acceso",
                onInicio = onBack,
                onRover = onOpenRover,
                onAcceso = {},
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---- Card estado puerta (mockup: lock grande + título + subtítulo) ----
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Estado puerta",
                    tint = if (doorOpen) C.SecondaryGreen else C.PrimaryBlue,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = if (doorOpen) "Puerta: ABIERTA" else "Puerta: CERRADA",
                    style = MaterialTheme.typography.titleLarge,
                    color = C.OnSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Sistema de Acceso Seguro",
                    style = MaterialTheme.typography.labelSmall,
                    color = C.OnSurfaceVariant
                )
            }

            // ---- Card entrada PIN (mockup: 4 cajas + DESBLOQUEAR) ----
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardWhite, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ingrese PIN de 4 a 6 dígitos",
                    style = MaterialTheme.typography.labelSmall,
                    color = C.OnSurface
                )
                // Cajas OTP — BasicTextField invisible captura el teclado numérico del
                // sistema sobre la zona de cajas; cada dígito va al VM (onPinDigit),
                // backspace del sistema → onPinBackspace.
                Box {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // El mockup muestra 4; si el input crece a 5-6 (VM permite hasta 6)
                        // se dibujan cajas extra para no ocultar dígitos.
                        repeat(maxOf(4, s.pinInput.length)) { i ->
                            PinBox(filled = i < s.pinInput.length)
                        }
                    }
                    BasicTextField(
                        value = s.pinInput,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }
                            when {
                                digits.length > s.pinInput.length ->
                                    digits.drop(s.pinInput.length).forEach { vm.onPinDigit(it.toString()) }
                                digits.length < s.pinInput.length -> vm.onPinBackspace()
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        textStyle = TextStyle(color = Color.Transparent),
                        cursorBrush = SolidColor(Color.Transparent),
                        modifier = Modifier.fillMaxSize(),
                        decorationBox = { inner -> inner }
                    )
                }
                Button(
                    onClick = { vm.sendPin() },
                    enabled = !s.isLoading && s.pinInput.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = C.PrimaryBlue,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Desbloquear",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "DESBLOQUEAR",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                // Feedback real (error validación/throttle/MQTT y confirmación push)
                s.error?.let { err ->
                    Text(text = err, color = C.ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                s.lastMessage?.let { msg ->
                    val c = when (s.lastResultSuccess) {
                        true -> C.SecondaryGreen
                        false -> C.ErrorRed
                        null -> C.OnSurfaceVariant
                    }
                    Text(text = msg, color = c, style = MaterialTheme.typography.bodySmall)
                }
                // Spinner mientras espera confirmación del MEGA (loading real)
                if (s.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = C.PrimaryBlue
                    )
                }
            }

            // ---- Divider (mockup h-px outline-variant/30) ----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(C.OutlineVariant.copy(alpha = 0.3f))
            )

            // ---- Historial Reciente (REAL: GET /api/access-events limit 5) ----
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "HISTORIAL RECIENTE",
                    style = MaterialTheme.typography.labelSmall,
                    color = C.OnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                if (s.history.isEmpty()) {
                    Text(
                        text = "Sin eventos aún — desbloquea o espera actividad del teclado físico",
                        style = MaterialTheme.typography.bodySmall,
                        color = C.OnSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
                s.history.forEach { ev ->
                    AccessHistoryRow(ev)
                }
            }
        }
    }
}

/** Caja del PIN (mockup w-12 h-14 surface-container, bullet si llena). */
@Composable
private fun PinBox(filled: Boolean) {
    val C = stitchColors()
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 56.dp)
            .background(C.CardSurface, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (filled) "•" else "·",
            style = MaterialTheme.typography.titleLarge,
            color = if (filled) C.OnSurface else C.OnSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Fila del historial (mockup): círculo verde check / rojo cancel + motivo
 * "PIN correcto (App)" + hora "10:23" extraída del ISO timestamp (solo
 * presentación, sin java.time para no depender de desugaring en API 24-25).
 */
@Composable
private fun AccessHistoryRow(ev: AccessEventOut) {
    val C = stitchColors()
    val (reason, icon) = if (ev.success) {
        "PIN correcto" to Icons.Default.CheckCircle
    } else {
        "PIN incorrecto" to Icons.Default.Cancel
    }
    val sourceLabel = when (ev.source.lowercase()) {
        "app" -> "App"
        "keypad" -> "Teclado"
        "bluetooth" -> "Bluetooth"
        else -> ev.source.replaceFirstChar { it.uppercase() }
    }
    val time = if (ev.timestamp.length >= 16) ev.timestamp.substring(11, 16) else ev.timestamp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(C.CardSurface, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (ev.success) C.SecondaryContainer else C.ErrorContainer,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = if (ev.success) "Éxito" else "Fallo",
                tint = if (ev.success) C.SecondaryGreen else C.ErrorRed,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$reason ($sourceLabel)",
                style = MaterialTheme.typography.bodyMedium,
                color = C.OnSurface
            )
            Text(
                text = time,
                style = MaterialTheme.typography.bodySmall,
                color = C.OnSurfaceVariant
            )
        }
    }
}
