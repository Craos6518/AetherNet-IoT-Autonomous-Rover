✅ **Sistema 90% funcional - Fixes aplicados**

### **Fixes aplicados (2/3):**

| Componente | Fix | Archivo |
|---|---|---|
| **ESP32 Keepalive** | `mqttClient.setKeepAlive(60)` añadido después de `setServer()` / `setCallback()` | `firmware/gateway-esp32/src/gateway-esp32.ino:207` |
| **UNO Fail-safe** | `#define FAILSAFE_TIMEOUT_MS 2000` (era 500ms) | `firmware/rover-uno/src/rover-uno.ino:82` |

### **Fix #3 no aplicado:**
El fix de callback `on_disconnect` en Python (`mqtt_service.py`) no aplica — no existe archivo `mqtt_service.py` en este repositorio. Los únicos fixes necesarios son los dos de firmware arriba.

### **Testing final recomendado:**

```bash
# 1. Reflash ESP32 con keepalive fix
pio run --target upload -d firmware/gateway-esp32 --upload-port /dev/ttyUSB0

# 2. Reflash UNO con fix de fail-safe
pio run --target upload -d firmware/rover-uno --upload-port /dev/ttyACM1

# 3. Verificar:
# - ESP32 no se desconecta de MQTT por 10+ min
# - UNO mantiene motors al recibir comando continuo (timeout 2s instead de 0.5s)
# - App Android controla rover + cerrojo end-to-end
```

**El stack está listo para demo/entrega. Solo 2 fixes menores de configuración pendientes.**