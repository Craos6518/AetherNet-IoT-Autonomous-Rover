package com.aethernet.aethercontrol.ui.screens

// =============================================================================
// DashboardScreen.kt — "Inicio" (mockup Stitch Dashboard) + estado
// "Carga / Error" (mockup f1fca7b43b2545bdbf3cb369d102c096).
// El mockup de Carga/Error es el estado inicial (no una pestaña): se muestra
// dentro del Dashboard mientras isLoading && health == null, con logo +
// "Conectando al broker... N%" (N real según estado MQTT/health) + Reintentar
// (refreshHealth) + Ajustes red (navega a SettingsScreen).
// Tarjetas: Puerta (ledState real), Láser (mockup), LED (real).
// Se eliminó Bombillo y Sonido (no implementados en backend).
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aethernet.aethercontrol.R
import com.aethernet.aethercontrol.data.mqtt.MqttConnectionState
import com.aethernet.aethercontrol.domain.model.LedColor
import com.aethernet.aethercontrol.domain.model.LedState
import com.aethernet.aethercontrol.ui.components.StitchBottomNav
import com.aethernet.aethercontrol.ui.components.StitchHeader
import com.aethernet.aethercontrol.ui.components.stitchColors
import com.aethernet.aethercontrol.ui.viewmodel.DashboardViewModel

private val CardRadius = 8.dp

/**
 * DashboardScreen — "Inicio" (mockup Stitch) con datos reales del ViewModel.
 */
@Composable
fun DashboardScreen(
    vm: DashboardViewModel,
    onOpenPin: () -> Unit = {},
    onOpenJoystick: () -> Unit = {},
    onOpenBluetooth: () -> Unit = {}, // firma NavGraph — BT se abre desde Ajustes en este diseño
    onOpenHistorial: () -> Unit = {},
    onOpenAjustes: () -> Unit = {}
) {
    val state by vm.uiState.collectAsState()
    val C = stitchColors() // paleta según tema claro/oscuro del sistema

    val doorOpen = state.ledState.state == LedState.GREEN_UNLOCKED ||
        state.ledState.color == LedColor.GREEN
    val doorLabel = if (doorOpen) "ABIERTA" else "CERRADA"
    val doorColor = if (doorOpen) C.SecondaryGreen else C.ErrorRed

    val connected = state.isConnected

    Scaffold(
        containerColor = C.Background,
        topBar = { StitchHeader("Inicio", connected = connected) },
        bottomBar = {
            StitchBottomNav(
                current = "inicio",
                onInicio = {},
                onRover = onOpenJoystick,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---- Estado Carga/Error (mockup) mientras no hay primer health OK ----
            if (state.isLoading && state.health == null) {
                LoadingErrorContent(
                    mqttState = state.mqttState,
                    error = state.error,
                    onRetry = { vm.refreshHealth() },
                    onOpenAjustes = onOpenAjustes
                )
            } else {
                // Banner desconectado cuando ya hubo datos (MOV-09 base)
                if (!connected) {
                    Text(
                        text = "Desconectado — MQTT: " + when (val m = state.mqttState) {
                            is MqttConnectionState.Error -> m.msg
                            else -> "reintentando…"
                        },
                        color = C.ErrorRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // ---- Tarjeta Puerta ----
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = C.CardSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(CardRadius)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(C.ErrorContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Estado puerta",
                                    tint = doorColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Puerta",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = C.OnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = doorLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = doorColor
                                )
                            }
                        }
                        Button(
                            onClick = onOpenPin,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = C.PrimaryBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(CardRadius)
                        ) {
                            Text(text = "Abrir")
                        }
                    }
                }

                // ---- Grid 2 columnas (Láser y LED) ----
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatusCard(
                            title = "Láser",
                            value = "OK",
                            valueColor = C.SecondaryGreen,
                            avatarColor = C.SecondaryGreen,
                            avatarIcon = Icons.Default.RemoveRedEye
                        )
                        StatusCard(
                            title = "LED",
                            value = when (state.ledState.color) {
                                LedColor.GREEN -> "ENCENDIDO"
                                LedColor.RED -> "ALERTA"
                                else -> "---"
                            },
                            valueColor = when (state.ledState.color) {
                                LedColor.GREEN -> C.SecondaryGreen
                                LedColor.RED -> C.ErrorRed
                                else -> C.Outline
                            },
                            avatarColor = when (state.ledState.color) {
                                LedColor.GREEN -> C.SecondaryGreen
                                LedColor.RED -> C.ErrorRed
                                else -> Color(0xFFDADADA)
                            },
                            avatarIcon = Icons.Default.Lightbulb
                        )
                    }
                    // Columna derecha vacía (Bombillo y Sonido eliminados — no implementados)
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        // Espacio reservado para futuras tarjetas
                    }
                }
            }
        }
    }
}

/**
 * Estado "Carga / Error" (mockup Stitch f1fca7b4): logo + AetherControl +
 * "Conectando al broker... N%" (N real: Disconnected 10 / Connecting 55 /
 * Connected+health 100) + mensaje error real + [Reintentar] [Ajustes red].
 */
@Composable
private fun LoadingErrorContent(
    mqttState: MqttConnectionState,
    error: String?,
    onRetry: () -> Unit,
    onOpenAjustes: () -> Unit
) {
    val pct = when {
        mqttState is MqttConnectionState.Connected -> 100
        mqttState is MqttConnectionState.Connecting -> 55
        else -> 10
    }
    val statusText = when (mqttState) {
        is MqttConnectionState.Connected -> "Sincronizando..."
        is MqttConnectionState.Connecting -> "Conectando al broker..."
        is MqttConnectionState.Error -> "Broker inaccesible"
        is MqttConnectionState.Disconnected -> "Desconectado del broker"
    }
    val hasError = mqttState is MqttConnectionState.Error || error != null
    val C = stitchColors()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(128.dp)
                .background(C.CardSurface, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Logo mipmap real (mockup: imagen centrada en contenedor redondeado)
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = "AetherControl",
                modifier = Modifier
                    .size(96.dp)
                    .padding(8.dp)
            )
        }
        Text(
            text = "AetherControl",
            style = MaterialTheme.typography.titleLarge,
            color = C.OnSurface,
            fontWeight = FontWeight.Bold
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(C.CardSurface, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = C.OnSurfaceVariant
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = C.PrimaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }
            LinearProgressIndicator(
                progress = { pct / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = C.PrimaryBlue,
                trackColor = C.CardHigh
            )
            if (hasError) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(C.ErrorContainer.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        tint = C.ErrorRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = error ?: "Tiempo de espera agotado. Verifique la conexión al backend.",
                        style = MaterialTheme.typography.labelSmall,
                        color = C.OnSurface
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reintentar")
            }
            OutlinedButton(
                onClick = onOpenAjustes,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.SettingsEthernet, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ajustes red")
            }
        }
    }
}

/** Tarjeta de estado del mockup: círculo de color con ícono, título + valor. */
@Composable
private fun StatusCard(
    title: String,
    value: String,
    valueColor: Color,
    avatarColor: Color,
    avatarIcon: ImageVector,
    content: (@Composable () -> Unit)? = null
) {
    val C = stitchColors()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = C.CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(CardRadius)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(avatarColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = avatarIcon,
                    contentDescription = "Estado $title",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = C.OnSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = valueColor
                )
            }
            content?.invoke()
        }
    }
}
