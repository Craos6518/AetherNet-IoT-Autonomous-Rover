# Manual Técnico — AetherNet

**AetherNet: Sistema IoT LAN-first para Control de Acceso y Rover Autónomo**
Universidad Tecnológica de Pereira — Proyecto Integrador de Software

---

## 1. Arquitectura de 3 capas

```
LAN LOCAL (misma subred, sin nube propietaria)

CAPA EDGE
  Rover UNO ─────RF nRF24L01───── Gateway ESP32
  (L298N, HC-SR04, 3×TCRT5000)

  Gateway ESP32 ────UART 38400────► MEGA 2560
  (keypad 4×4, servo MG90S, LED RGB, KY-008)

  MQTT/WS
  ▼
  ┌────────────────────────────────────────────────────────┐
  │ CAPA BACKEND (Docker, misma LAN)                       │
  │ FastAPI + Mosquitto + PostgreSQL                       │
  └────────────────────────────────────────────────────────┘

CAPA CLIENTE
  App AetherControl (Kotlin/Compose) ──── MQTT/WS
  Telegram Bot API ──── MQTT (única salida a Internet)
```

Latencias objetivo: RF <10 ms, MQTT <50 ms.

---

## 2. Topics MQTT

| Topic | Dirección | Payload ejemplo |
|-------|-----------|-----------------|
| `aethernet/rover/telemetry` | Rover→Gateway→Backend/App | `{"l":120,"r":120,"us":25.3,"ema":22.1,"ts":...}` |
| `aethernet/access/command` | App→Gateway | `{"pin":"1234"}` |
| `aethernet/access/event` | Gateway→App/Backend | `{"pin_hash":"7c78c98f","success":true,"ts":...}` |
| `aethernet/seguridad/intrusion` | MEGA→Gateway→Telegram | `{"type":"LASER","state":"CUT","led":"ROJO"}` |
| `aethernet/system/status` | Gateway→App | `{"wifi":"ok","mqtt":"connected","rf":"ok"}` |

ACL de Mosquitto: secretos fuera de Git (`secrets.h` y `.env.example` gitignoreados).

---

## 3. Firmware

### 3.1 Gateway ESP32 (`firmware/gateway-esp32/src/`)
- nRF24L01 (SPI) para enlace RF con el rover.
- UART 38400 a MEGA para control de acceso.
- WiFi LAN + MQTT broker local.
- `setKeepAlive(60)` para evitar desconexiones MQTT.

### 3.2 MEGA Acceso (`firmware/mega-access/src/`)
- Keypad 4×4 (pines R22,24,26,28 / C30,32,34,36).
- Servo MG90S en pin 9 (0° / 90°).
- LED RGB ánodo común en pines 44-46 (PWM).
- KY-008 láser en pin 8 + LDR en pin 7 (tubo negro).
- `DOOR_AUTO_LOCK_MS = 5000`.
- Serial2 16/17 a 38400 baudios hacia el Gateway.

### 3.3 Rover UNO (`firmware/rover-uno/src/`)
- L298N para 4 motorreductores TT 6V 1:48.
- HC-SR04 (Trig/Echo) para evasión de obstáculos.
- 3×TCRT5000 (A0-A2) para anti-caída.
- nRF24L01 #2 para enlace RF con el Gateway.
- Filtro EMA α=0.2: `S_t = α·Y_t + (1-α)·S_{t-1}`.
- Fail-safe: se detiene si pierde señal RF por >500 ms (fix a 2000 ms en la versión final).

---

## 4. Backend (Docker)

Servicios: FastAPI + PostgreSQL + Mosquitto.
- `docker compose up` levanta todo.
- `GET /health` → 200.
- 8 endpoints REST documentados en `openapi.json`.
- `POST /api/access-events` persiste `pin_hash` y `success`.
- `POST /api/sensor-events` almacena lecturas del rover.
- RNF-2.1: filtro EMA α=0.2 reduce error >85% en bench de 36.500 filas.

---

## 5. Estadística (RNF-2.1 / HU-03)

- Filtro EMA α=0.2 en firmware y Python (`stats/ema_filter.py`).
- KPI: >85% de reducción de ruido (MSE crudo vs filtrado).
- t-Student (Welch) para comparar latencia RF vs Wi-Fi — ⏳ pendiente con datos reales.
- Bench: 36.500 filas externas + 531 propias + barrido α 100×.

---

## 6. Despliegue y reproducibilidad

1. Clona el repositorio: `git clone https://github.com/Craos6518/AetherNet-IoT-Autonomous-Rover.git`
2. Backend: `cd backend && docker compose up`
3. Firmware: compila con `arduino-cli` (CI/CD en `.github/workflows/ci.yml`).
4. App: `./gradlew assembleDebug` e instala el APK.
5. Credenciales: copia `.env.example` a `.env` y `secrets.h.example` a `secrets.h`.

CI: ruff, mypy, pytest y arduino-cli en cada push (RNF-1.2).

---

## 7. Riesgos y mitigaciones (matriz de 14 riesgos)

| ID | Riesgo | Mitigación |
|----|--------|------------|
| R-02 | Retraso infraestructura | Cerrar DEVOPS-01..05 antes del Sprint 2 |
| R-03 | Calibración EMA α=0.2 | Bench 36.5k filas + Monte Carlo 100× |
| R-04 | Interferencia nRF24L01 | Entorno real, canal libre, antena U.FL |
| R-12 | Credenciales hardcodeadas | secrets.h y .env fuera de Git, rotación de claves |
| R-13 | IP LAN hardcodeada | MQTT_BROKER y BACKEND_HOST por variable de entorno + mDNS |

---

## 8. Costos

- Software: $0 (100% FOSS).
- Hardware: $0 desembolsable (inventario personal); ~$5.736.000 COP de reposición si se comprara nuevo.

---

**Responsable técnico:** Andrés Felipe Martínez Henao  
**Asesor:** Valentina Martinez Zapata  
**Fecha:** 30 de noviembre de 2026
