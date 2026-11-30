package com.aethernet.aethercontrol.ui.components

// =============================================================================
// StitchUi.kt — Chrome compartido de las pantallas (mockups Stitch proyecto
// 7538952524136102056): PALETAS claro/oscuro del proyecto, header fijo y
// bottom nav de 5 pestañas.
// Paletas extraídas de los themes Stitch: light = screens Dashboard/Ajustes
// (FIDELITY), dark = screens "(Oscuro)" (Dashboard Oscuro df36e98f...,
// overridePrimary #90caf9 / secondary #66bb6a / tertiary #ef5350).
// `stitchColors()` devuelve la paleta según isSystemInDarkTheme — usala en
// cada composable: `val C = stitchColors()`.
// =============================================================================

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aethernet.aethercontrol.R

/**
 * Tokens del design system Stitch. Nombres = uso en UI (no literal M3):
 * PrimaryBlue = contenedor de acciones/acentos; CardSurface/Low/High/White =
 * superficies de tarjetas (surface-container, -low, -high, -lowest).
 */
data class StitchColors(
    val Background: Color,
    val CardSurface: Color,
    val CardLow: Color,
    val CardHigh: Color,
    val CardWhite: Color,
    val PrimaryBlue: Color,
    val Primary: Color,
    val OnPrimaryContainer: Color,
    val ErrorRed: Color,
    val ErrorContainer: Color,
    val SecondaryGreen: Color,
    val SecondaryContainer: Color,
    val OnSurface: Color,
    val OnSurfaceVariant: Color,
    val Outline: Color,
    val OutlineVariant: Color
)

/** Paleta CLARO — theme Stitch FIDELITY (overridePrimary #2196f3). */
val LightStitchColors = StitchColors(
    Background = Color(0xFFF9F9F9),
    CardSurface = Color(0xFFEEEEEE), // surface_container
    CardLow = Color(0xFFF3F3F3), // surface_container_low
    CardHigh = Color(0xFFE8E8E8), // surface_container_high / surface_variant
    CardWhite = Color(0xFFFFFFFF), // surface_container_lowest
    PrimaryBlue = Color(0xFF2196F3), // primary_container (overridePrimaryColor)
    Primary = Color(0xFF0061A4),
    OnPrimaryContainer = Color(0xFF002C4F),
    ErrorRed = Color(0xFFBA1A1A),
    ErrorContainer = Color(0xFFFFDAD6),
    SecondaryGreen = Color(0xFF006E1C),
    SecondaryContainer = Color(0xFF91F78E),
    OnSurface = Color(0xFF1A1C1C),
    OnSurfaceVariant = Color(0xFF404752),
    Outline = Color(0xFF707883),
    OutlineVariant = Color(0xFFBFC7D4)
)

/** Paleta OSCURO — theme Stitch "(Oscuro)" (overridePrimary #90caf9). */
val DarkStitchColors = StitchColors(
    Background = Color(0xFF131313), // background dark
    CardSurface = Color(0xFF201F1F), // surface_container
    CardLow = Color(0xFF1C1B1B), // surface_container_low
    CardHigh = Color(0xFF2A2A2A), // surface_container_high / surface_variant
    CardWhite = Color(0xFF0E0E0E), // surface_container_lowest
    PrimaryBlue = Color(0xFF90CAF9), // primary_container (overridePrimaryColor dark)
    Primary = Color(0xFF93CDFC), // primary_fixed_dim — trazos/acento legible en oscuro
    OnPrimaryContainer = Color(0xFF08557E),
    ErrorRed = Color(0xFFEF5350), // error dark (overrideTertiaryColor #ef5350)
    ErrorContainer = Color(0xFF93000A),
    SecondaryGreen = Color(0xFF83DA85), // secondary dark (overrideSecondaryColor #66bb6a → token M3)
    SecondaryContainer = Color(0xFF00631E),
    OnSurface = Color(0xFFE5E2E1),
    OnSurfaceVariant = Color(0xFFC1C7CF),
    Outline = Color(0xFF444444),
    OutlineVariant = Color(0xFF41474E)
)

/** Paleta activa según modo del sistema — como `theme.palette` en MUI dark/light. */
@Composable
fun stitchColors(): StitchColors =
    if (isSystemInDarkTheme()) DarkStitchColors else LightStitchColors

/**
 * Header fijo de los mockups: logo mipmap + título + chip CONECTADO/DESCONECTADO.
 * `connected` viene del estado real de cada pantalla (health ok o MQTT Connected).
 */
@Composable
fun StitchHeader(title: String, connected: Boolean) {
    val C = stitchColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = "AetherControl",
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = C.OnSurface,
                fontWeight = FontWeight.Bold
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (connected) C.SecondaryGreen else Color.Gray,
                        CircleShape
                    )
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (connected) "CONECTADO" else "DESCONECTADO",
                style = MaterialTheme.typography.labelSmall,
                color = C.OnSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Bottom nav fijo de los mockups (5 pestañas). `current` selecciona la pestaña
 * activa ("inicio" | "rover" | "acceso" | "historial" | "ajustes").
 */
@Composable
fun StitchBottomNav(
    current: String,
    onInicio: () -> Unit,
    onRover: () -> Unit,
    onAcceso: () -> Unit,
    onHistorial: () -> Unit,
    onAjustes: () -> Unit
) {
    val C = stitchColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavItem(Icons.Default.Home, "Inicio", selected = current == "inicio", onClick = onInicio)
        NavItem(Icons.Default.DirectionsRun, "Rover", selected = current == "rover", onClick = onRover)
        NavItem(Icons.Default.Lock, "Acceso", selected = current == "acceso", onClick = onAcceso)
        NavItem(Icons.Default.BarChart, "Historial", selected = current == "historial", onClick = onHistorial)
        NavItem(Icons.Default.Settings, "Ajustes", selected = current == "ajustes", onClick = onAjustes)
    }
}

/** Ítem del nav inferior: ícono + etiqueta; activo en PrimaryBlue. */
@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val C = stitchColors()
    val color = if (selected) C.PrimaryBlue else C.OnSurfaceVariant
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onPress = { onClick() })
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
