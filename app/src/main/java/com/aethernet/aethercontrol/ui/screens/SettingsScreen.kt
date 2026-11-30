package com.aethernet.aethercontrol.ui.screens

// =============================================================================
// SettingsScreen.kt — "Ajustes" (mockup Stitch screen
// 77aca3693fd84e76ad9c67a51ea88788).
// Real: campo RED = URL backend persistida (PreferencesManager.apiBaseUrl +
// ServiceLocator.updateBaseUrl/resetBaseUrl) con [Probar conexión] vía
// repo.getHealth(); fila BLUETOOTH navega a la pantalla HC-06 real
// (Dest.Bluetooth).
// Solo visual (no afectan al firmware): ROVER timeout fail-safe, velocidad
// máx, TEMA (usa isSystemInDarkTheme del sistema). Footer: "Ver logs MQTT" y
// "Versiones FW" sin fuente de datos aún.
// =============================================================================

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aethernet.aethercontrol.BuildConfig
import com.aethernet.aethercontrol.core.di.ServiceLocator
import com.aethernet.aethercontrol.ui.components.StitchBottomNav
import com.aethernet.aethercontrol.ui.components.stitchColors
import com.aethernet.aethercontrol.ui.components.StitchHeader
import com.aethernet.aethercontrol.util.Result
import kotlinx.coroutines.launch

/**
 * SettingsScreen — "Ajustes" (mockup Stitch) con lo real conectado:
 * RED guarda/prueba la URL backend; BLUETOOTH abre la pantalla HC-06.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenBluetooth: () -> Unit
) {
    // URL backend persistida — como `localStorage.getItem('apiBaseUrl')` en React (patrón Dashboard v1)
    val savedUrl by ServiceLocator.preferencesManager.apiBaseUrl.collectAsStateWithLifecycle(
        initialValue = ServiceLocator.getCurrentBaseUrl()
    )
    var urlInput by remember(savedUrl) { mutableStateOf(savedUrl) }
    var testMsg by remember { mutableStateOf<String?>(null) }
    var testOk by remember { mutableStateOf<Boolean?>(null) }
    // ROVER / TEMA — valores solo visuales (no modifican el firmware):
    var failSafeMs by remember { mutableStateOf(2000) } // FAILSAFE_TIMEOUT_MS rover-uno.ino:82 — visual
    var maxSpeedPct by remember { mutableStateOf(85) } // mockup 85% — visual
    var themeChoice by remember { mutableStateOf(2) } // 0 Claro, 1 Oscuro, 2 Sistema — visual (usa isSystemInDarkTheme)
    val scope = rememberCoroutineScope()
    val C = stitchColors() // paleta según tema claro/oscuro

    Scaffold(
        containerColor = C.Background,
        topBar = { StitchHeader("Ajustes", connected = testOk == true) },
        bottomBar = {
            StitchBottomNav(
                current = "ajustes",
                onInicio = onBack,
                onRover = {},
                onAcceso = {},
                onHistorial = {},
                onAjustes = {}
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ================= RED =================
            Text(
                text = "RED",
                style = MaterialTheme.typography.titleLarge,
                color = C.PrimaryBlue,
                fontWeight = FontWeight.Bold
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Broker / Backend URL",
                    style = MaterialTheme.typography.labelSmall,
                    color = C.OnSurfaceVariant
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it; testMsg = null; testOk = null },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Wifi, contentDescription = null, tint = C.OnSurfaceVariant)
                    },
                    label = { Text("http://host:8000/ (10.0.2.2 = emulador)") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    val normalized = ServiceLocator.updateBaseUrl(urlInput) // persiste + reconstruye API/MQTT
                                    urlInput = normalized
                                    when (val r = ServiceLocator.repository.getHealth()) { // prueba REAL
                                        is Result.Success -> {
                                            testMsg = "Conexión OK — v${r.data.version}"
                                            testOk = true
                                        }
                                        is Result.Error -> {
                                            testMsg = "Sin conexión: ${r.msg}"
                                            testOk = false
                                        }
                                        is Result.Loading -> {}
                                    }
                                } catch (e: Exception) {
                                    testMsg = "Error: ${e.message}"
                                    testOk = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = C.SecondaryContainer,
                            contentColor = C.SecondaryGreen
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Probar conexión", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val def = ServiceLocator.resetBaseUrl() // restaura 10.0.2.2 (emulador)
                                urlInput = def
                                testMsg = "Restaurado: $def"
                                testOk = null
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Restaurar", style = MaterialTheme.typography.labelMedium)
                    }
                }
                testMsg?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = when (testOk) {
                            true -> C.SecondaryGreen
                            false -> C.ErrorRed
                            null -> C.OnSurfaceVariant
                        }
                    )
                }
            }

            // ================= BLUETOOTH =================
            Text(
                text = "BLUETOOTH",
                style = MaterialTheme.typography.titleLarge,
                color = C.PrimaryBlue,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Bluetooth,
                        contentDescription = null,
                        tint = C.Outline,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HC-06",
                            style = MaterialTheme.typography.bodyMedium,
                            color = C.OnSurface,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Fallback SPP — PIN + presencia",
                            style = MaterialTheme.typography.labelSmall,
                            color = C.OnSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = onOpenBluetooth, // pantalla real de conexión HC-06 (Dest.Bluetooth)
                    colors = ButtonDefaults.buttonColors(
                        containerColor = C.PrimaryBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Conectar", style = MaterialTheme.typography.labelMedium)
                }
            }

            // ================= ROVER =================
            Text(
                text = "ROVER",
                style = MaterialTheme.typography.titleLarge,
                color = C.PrimaryBlue,
                fontWeight = FontWeight.Bold
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Timeout fail-safe — valor del firmware (config.h fija FAILSAFE_TIMEOUT_MS).
                // Slider deshabilitado: es solo visual, el firmware no se reconfigura desde la app.
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = C.OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Timeout fail-safe (ms): $failSafeMs",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        color = C.OnSurfaceVariant
                    )
                }
                Slider(
                    value = failSafeMs.toFloat(),
                    onValueChange = { failSafeMs = it.toInt() },
                    valueRange = 500f..5000f,
                    enabled = false // deshabilitado: solo visual, no modifica el firmware
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Velocidad máx (%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = C.OnSurfaceVariant
                    )
                    Text(
                        text = "$maxSpeedPct%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        color = C.OnSurfaceVariant
                    )
                }
                Slider(
                    value = maxSpeedPct.toFloat(),
                    onValueChange = { maxSpeedPct = it.toInt() },
                    valueRange = 0f..100f,
                    enabled = false // deshabilitado: solo visual, no modifica el firmware
                )
                Text(
                    text = "Nota: parámetros definidos en config.h del firmware (no editable desde la app).",
                    style = MaterialTheme.typography.bodySmall,
                    color = C.OnSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // ================= TEMA =================
            Text(
                text = "TEMA",
                style = MaterialTheme.typography.titleLarge,
                color = C.PrimaryBlue,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ThemeTab("Claro", 0, themeChoice, Icons.Default.Lightbulb, Modifier.weight(1f)) { } // deshabilitado: usa isSystemInDarkTheme
                ThemeTab("Oscuro", 1, themeChoice, Icons.Default.NightsStay, Modifier.weight(1f)) { } // deshabilitado: usa isSystemInDarkTheme
                ThemeTab("Sistema", 2, themeChoice, Icons.Default.Memory, Modifier.weight(1f)) { } // deshabilitado: usa isSystemInDarkTheme
            }
            Text(
                text = "Nota: el tema sigue el modo claro/oscuro del sistema Android (no editable desde la app).",
                style = MaterialTheme.typography.bodySmall,
                color = C.OnSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            // ================= Footer =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FooterButton("Ver logs MQTT", Modifier.weight(1f)) { } // sin fuente de logs aún
                FooterButton("Versiones FW", Modifier.weight(1f)) { } // info mostrada abajo
            }
            Text(
                text = "App v${BuildConfig.VERSION_NAME} — Gateway ESP32 + Rover UNO (docs/Firmware).",
                style = MaterialTheme.typography.bodySmall,
                color = C.OnSurfaceVariant
            )
        }
    }
}

/** Pestaña del segmented de tema: deshabilitada (usa isSystemInDarkTheme del sistema). */
@Composable
private fun ThemeTab(
    label: String,
    index: Int,
    selected: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val C = stitchColors()
    val active = selected == index
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) Color.White else Color.Transparent,
            contentColor = if (active) C.PrimaryBlue else C.OnSurfaceVariant
        ),
        enabled = false // deshabilitado: usa isSystemInDarkTheme del sistema
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

/** Botón footer del mockup (ícono sobre etiqueta). */
@Composable
private fun FooterButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val C = stitchColors()
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(12.dp),
        enabled = false // sin fuente de datos aún
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = C.OnSurfaceVariant)
        }
    }
}
