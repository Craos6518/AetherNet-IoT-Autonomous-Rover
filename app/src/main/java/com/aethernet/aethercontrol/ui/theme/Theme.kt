package com.aethernet.aethercontrol.ui.theme

// =============================================================================
// Theme.kt — Tema Material3 con las PALETAS OFICIALES del proyecto Stitch
// (proyecto 7538952524136102056): claro = theme FIDELITY de las screens
// (overridePrimary #2196f3), oscuro = theme de las screens "(Oscuro)"
// (overridePrimary #90caf9, secondary #66bb6a, tertiary #ef5350, neutral #121212).
// dynamicColor = false por defecto: la paleta del proyecto aplica SIEMPRE
// (Material You del wallpaper la pisaría — se desactiva como en el mockup).
// Tokens de chrome (tarjetas/header/nav) viven en ui/components/StitchUi.kt
// (stitchColors()) — este archivo alimenta MaterialTheme.colorScheme (Switch,
// TextField, Card defaults, status bar, etc.).
// =============================================================================

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LIGHT = ColorScheme(
    // Primary — overridePrimaryColor #2196f3 (namedColors FIDELITY)
    primary = Color(0xFF0061A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF2196F3),
    onPrimaryContainer = Color(0xFF002C4F),
    inversePrimary = Color(0xFF9ECAFF),
    // Secondary — overrideSecondaryColor #4caf50
    secondary = Color(0xFF006E1C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF91F78E),
    onSecondaryContainer = Color(0xFF00731E),
    // Tertiary — overrideTertiaryColor #f44336
    tertiary = Color(0xFFBB1614),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFF5748),
    onTertiaryContainer = Color(0xFF5E0002),
    // Superficies — overrideNeutralColor #f5f5f5 (background #f9f9f9)
    background = Color(0xFFF9F9F9),
    onBackground = Color(0xFF1A1C1C),
    surface = Color(0xFFF9F9F9),
    onSurface = Color(0xFF1A1C1C),
    surfaceVariant = Color(0xFFE2E2E2),
    onSurfaceVariant = Color(0xFF404752),
    surfaceTint = Color(0xFF0061A4),
    inverseSurface = Color(0xFF2F3131),
    inverseOnSurface = Color(0xFFF1F1F1),
    surfaceBright = Color(0xFFF9F9F9),
    surfaceDim = Color(0xFFDADADA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F3F3),
    surfaceContainer = Color(0xFFEEEEEE),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFE2E2E2),
    outline = Color(0xFF707883),
    outlineVariant = Color(0xFFBFC7D4),
    // Error
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    scrim = Color(0xFF000000)
)

private val DARK = ColorScheme(
    // Primary — overridePrimaryColor dark #90caf9 (screen "Dashboard (Oscuro)")
    primary = Color(0xFFC5E3FF),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF90CAF9),
    onPrimaryContainer = Color(0xFF08557E),
    inversePrimary = Color(0xFF21638D),
    // Secondary — overrideSecondaryColor dark #66bb6a
    secondary = Color(0xFF83DA85),
    onSecondary = Color(0xFF00390E),
    secondaryContainer = Color(0xFF00631E),
    onSecondaryContainer = Color(0xFF87DD88),
    // Tertiary — overrideTertiaryColor dark #ef5350
    tertiary = Color(0xFFFFD7D3),
    onTertiary = Color(0xFF68000B),
    tertiaryContainer = Color(0xFFFFB0AA),
    onTertiaryContainer = Color(0xFFA0171F),
    // Superficies — overrideNeutralColor dark #121212
    background = Color(0xFF131313),
    onBackground = Color(0xFFE5E2E1),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE5E2E1),
    surfaceVariant = Color(0xFF353534),
    onSurfaceVariant = Color(0xFFC1C7CF),
    surfaceTint = Color(0xFF93CDFC),
    inverseSurface = Color(0xFFE5E2E1),
    inverseOnSurface = Color(0xFF313030),
    surfaceBright = Color(0xFF393939),
    surfaceDim = Color(0xFF131313),
    surfaceContainerLowest = Color(0xFF0E0E0E),
    surfaceContainerLow = Color(0xFF1C1B1B),
    surfaceContainer = Color(0xFF201F1F),
    surfaceContainerHigh = Color(0xFF2A2A2A),
    surfaceContainerHighest = Color(0xFF353534),
    outline = Color(0xFF444444),
    outlineVariant = Color(0xFF41474E),
    // Error
    error = Color(0xFFEF5350),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000)
)

/**
 * AetherControlTheme — aplica la paleta Stitch del proyecto según el modo
 * del sistema. `dynamicColor = false` por defecto: Material You pisaría la
 * identidad visual del mockup (los tokens de chrome viven en StitchUi.kt).
 */
@Composable
fun AetherControlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // paleta del proyecto SIEMPRE (no Material You)
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DARK else LIGHT

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
