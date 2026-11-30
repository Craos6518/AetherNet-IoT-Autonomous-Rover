package com.aethernet.aethercontrol.ui.viewmodel

// =============================================================================
// HistoryViewModel.kt — ViewModel Historial/Gráficas (mockup Stitch screen
// 91504eec099c44459b05ec1f62ab3c68) — telemetría HC-SR04 real vía
// GET /api/sensor-events (RNF-2.1 EMA). Selector rango 24h/Semana + sensor,
// stats EMA (α del metadata; reducción ruido = 1 - var(ema)/var(raw)).
// Patrón parseTs espejo LedStateMapper (try/catch, fallback 0).
// =============================================================================

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aethernet.aethercontrol.data.mqtt.MqttConnectionState
import com.aethernet.aethercontrol.data.remote.dto.SensorEventOut
import com.aethernet.aethercontrol.data.repository.AetherRepository
import com.aethernet.aethercontrol.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

/** Sensores seleccionables (tipos reales del sistema; el mockup pedía temp/humedad que no existen aún). */
data class SensorOption(val label: String, val sensorType: String)

class HistoryViewModel(
    private val repo: AetherRepository
) : ViewModel() {

    data class HistoryUiState(
        val events: List<SensorEventOut> = emptyList(), // eventos filtrados por sensor+rango
        val isLoading: Boolean = false,
        val error: String? = null,
        val rangeHours: Long = 24L, // 24h | 168 (Semana) — mockup selector
        val sensor: SensorOption = SENSOR_OPTIONS.first()
    ) {
        /** α EMA real desde metadata del primer evento que lo traiga (fallback 0.2 firmware). */
        val alpha: String
            get() = events.firstNotNullOfOrNull { it.metadata["alpha"] } ?: "0.2"

        /** Reducción de ruido real: 1 - var(ema)/var(raw) en % (mockup: 87%). */
        val noiseReductionPct: Int
            get() {
                val pairs = events.mapNotNull { e -> e.filtered_value?.let { e.value to it } }
                if (pairs.size < 2) return 0
                fun variance(sel: (Pair<Float, Float>) -> Float): Float {
                    val vs = pairs.map(sel)
                    val mean = vs.average().toFloat()
                    return vs.fold(0f) { acc, v -> acc + (v - mean) * (v - mean) } / vs.size
                }
                val rawVar = variance { it.first }
                val emaVar = variance { it.second }
                if (rawVar <= 0.0f) return 0
                return (((1 - emaVar / rawVar).coerceIn(0.0f, 1.0f)) * 100).toInt()
            }
    }

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    // Estado MQTT real — para el chip CONECTADO del header (no confundir con el fetch de sensores)
    val mqttState: StateFlow<MqttConnectionState> get() = repo.mqttConnectionState

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val r = repo.getSensorEvents(limit = 50)) { // límite conservador para evitar 422
                is Result.Success -> _uiState.update {
                    it.copy(events = filterEvents(r.data, it.sensor, it.rangeHours), isLoading = false)
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = r.msg) }
                is Result.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    fun selectSensor(sensor: SensorOption) {
        _uiState.update { it.copy(sensor = sensor, events = filterEvents(it.events, sensor, it.rangeHours)) }
    }

    fun selectRange(hours: Long) {
        _uiState.update { it.copy(rangeHours = hours) }
        refresh() // re-filtra con cutoff correcto (y refresca del backend)
    }

    private fun filterEvents(all: List<SensorEventOut>, sensor: SensorOption, rangeHours: Long): List<SensorEventOut> {
        val cutoff = System.currentTimeMillis() - rangeHours * 3_600_000L
        return all
            .filter { it.sensor_type.equals(sensor.sensorType, ignoreCase = true) }
            .filter { parseTs(it.timestamp) >= cutoff }
            .sortedBy { parseTs(it.timestamp) } // ascendente para la línea temporal
    }

    /** Parse ISO-8601 tolerante — espejo LedStateMapper.parseTs (fallback 0, no crashea). */
    private fun parseTs(iso: String): Long = try {
        val normalized = if (iso.endsWith("Z") || iso.contains('+')) iso else iso + "Z"
        Instant.parse(normalized).toEpochMilli()
    } catch (_: Exception) {
        try {
            Instant.parse(iso + "Z").toEpochMilli()
        } catch (_: Exception) {
            0L
        }
    }

    companion object {
        val SENSOR_OPTIONS = listOf(
            SensorOption("Distancia", "ultrasonic"), // HC-SR04 real
            SensorOption("Sonido", "sound"), // KY-037 real
            SensorOption("Bordes IR", "ir") // TCRT5000 real
        )
    }
}
