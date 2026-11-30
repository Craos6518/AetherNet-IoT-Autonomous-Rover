package com.aethernet.aethercontrol.ui.screens

// =============================================================================
// HistoryScreen.kt — "Historial / Gráficas" (mockup Stitch screen
// 91504eec099c44459b05ec1f62ab3c68) — telemetría real GET /api/sensor-events
// (HistoryViewModel). Selector 24h/Semana, dropdown sensor (tipos reales:
// Distancia/Sonido/Bordes IR — el mockup pedía temp/humedad que no existen),
// gráfica línea Canvas (EMA vs tiempo), stats EMA reales (α + reducción ruido
// calculada de varianzas) y Exportar CSV (ACTION_SEND).
// =============================================================================

import android.content.Intent
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aethernet.aethercontrol.ui.components.StitchBottomNav
import com.aethernet.aethercontrol.ui.components.stitchColors
import com.aethernet.aethercontrol.ui.components.StitchHeader
import com.aethernet.aethercontrol.ui.viewmodel.HistoryViewModel

/**
 * HistoryScreen — "Historial / Gráficas" con datos reales del ViewModel.
 * Si vienes de React: `<TelemetryChart range={range} sensor={sensor} data={events} />`.
 */
@Composable
fun HistoryScreen(
    vm: HistoryViewModel,
    onBack: () -> Unit,
    onOpenAjustes: () -> Unit
) {
    val s by vm.uiState.collectAsStateWithLifecycle()
    val C = stitchColors() // paleta según tema claro/oscuro
    val context = LocalContext.current

    Scaffold(
        containerColor = C.Background,
        topBar = { StitchHeader("Historial", connected = !s.isLoading && s.error == null) },
        bottomBar = {
            StitchBottomNav(
                current = "historial",
                onInicio = onBack,
                onRover = {},
                onAcceso = {},
                onHistorial = {},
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
            // ---- Selector rango 24h / Semana (mockup segmented) ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RangeButton("24h", active = s.rangeHours == 24L, modifier = Modifier.weight(1f)) {
                    vm.selectRange(24L)
                }
                RangeButton("Semana", active = s.rangeHours == 168L, modifier = Modifier.weight(1f)) {
                    vm.selectRange(168L)
                }
            }

            // ---- Selector sensor (mockup select; opciones = tipos reales) ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardSurface, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HistoryViewModel.SENSOR_OPTIONS.forEach { opt ->
                    RangeButton(
                        label = opt.label,
                        active = s.sensor == opt,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.selectSensor(opt) }
                    )
                }
            }

            // ---- Card gráfica (mockup: título + rango + chart + stats) ----
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.CardWhite, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${s.sensor.label} vs Tiempo",
                        style = MaterialTheme.typography.titleLarge,
                        color = C.OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (s.rangeHours == 24L) "Últimas 24h" else "Última semana",
                        style = MaterialTheme.typography.bodySmall,
                        color = C.PrimaryBlue,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Gráfica línea real — Canvas con la serie (EMA si viene, si no raw)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(C.CardLow, RoundedCornerShape(8.dp))
                ) {
                    if (s.events.isEmpty()) {
                        Text(
                            text = if (s.isLoading) "Cargando datos..." else "Sin datos en este rango",
                            style = MaterialTheme.typography.bodySmall,
                            color = C.OnSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    } else {
                        val series = s.events.map { it.filtered_value ?: it.value }
                        LineChart(
                            values = series,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    }
                }

                // Stats EMA (reales: α del metadata, reducción calculada)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCell("FILTRO EMA", "α=${s.alpha}", Modifier.weight(1f))
                    StatCell(
                        "REDUCCIÓN RUIDO",
                        if (s.noiseReductionPct > 0) "${s.noiseReductionPct}%" else "—",
                        Modifier.weight(1f)
                    )
                }
            }

            s.error?.let { err ->
                Text(text = err, color = C.ErrorRed, style = MaterialTheme.typography.bodySmall)
            }
            if (s.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            // ---- Exportar CSV (real: ACTION_SEND con el CSV de la serie actual) ----
            OutlinedButton(
                onClick = {
                    val csv = buildString {
                        appendLine("timestamp,value,filtered_value,unit")
                        s.events.forEach { e ->
                            appendLine("${e.timestamp},${e.value},${e.filtered_value ?: ""},${e.unit}")
                        }
                    }
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "AetherControl ${s.sensor.label} CSV")
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    context.startActivity(Intent.createChooser(send, "Exportar CSV"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = C.OnSurface)
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Exportar",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Exportar CSV")
            }
        }
    }
}

/** Botón del segmented 24h/Semana: activo = fondo primario texto blanco. */
@Composable
private fun RangeButton(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val C = stitchColors()
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) C.PrimaryBlue else androidx.compose.ui.graphics.Color.Transparent,
            contentColor = if (active) androidx.compose.ui.graphics.Color.White else C.OnSurfaceVariant
        )
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

/**
 * Gráfica de línea mínima (mockup "placeholder style"): normaliza la serie al
 * viewport y dibuja polyline + relleno sutil bajo la curva (fade del mockup).
 */
@Composable
private fun LineChart(values: List<Float>, modifier: Modifier = Modifier) {
    val C = stitchColors()
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minV = values.min()
        val maxV = values.max()
        val range = (maxV - minV).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)
        fun y(v: Float): Float = size.height - ((v - minV) / range) * size.height * 0.9f - size.height * 0.05f

        val line = Path()
        val area = Path()
        values.forEachIndexed { i, v ->
            val x = i * stepX
            val py = y(v)
            if (i == 0) {
                line.moveTo(x, py)
                area.moveTo(x, size.height)
                area.lineTo(x, py)
            } else {
                line.lineTo(x, py)
                area.lineTo(x, py)
            }
        }
        area.lineTo(size.width, size.height)
        area.close()

        // Grid horizontal sutil (mockup ejes 100/50/0)
        for (f in listOf(0.25f, 0.5f, 0.75f)) {
            drawLine(
                color = C.OutlineVariant.copy(alpha = 0.5f),
                start = androidx.compose.ui.geometry.Offset(0f, size.height * f),
                end = androidx.compose.ui.geometry.Offset(size.width, size.height * f),
                strokeWidth = 1.dp.toPx()
            )
        }
        drawPath(area, C.PrimaryBlue.copy(alpha = 0.15f))
        drawPath(line, C.Primary, style = Stroke(width = 3.dp.toPx()))
    }
}

/** Celda de stats del mockup: label uppercase + valor con check verde. */
@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    val C = stitchColors()
    Column(
        modifier = modifier
            .background(C.CardSurface, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = C.OnSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = C.SecondaryGreen,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color = C.OnSurface
            )
        }
    }
}
