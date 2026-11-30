# AetherNet - Entrega Final del Proyecto
## Tecnología en Desarrollo de Software
### Universidad Tecnológica de Pereira
#### Andrés Felipe Martínez Henao
#### Asesor: Valentina Martinez Zapata

---

## Datos de la Sustentación y Confirmaciones de Entrega

| Ítem | Valor / Estado |
|------|----------------|
| Asesor (portada) | Valentina Martinez Zapata |
| Fecha de sustentación | 30 de Noviembre de 2026 |
| Repositorio | Público (`github.com/Craos6518/AetherNet-IoT-Autonomous-Rover`) |
| Pruebas unitarias | 59 acumuladas (35 Sprint 2 + 24 Sprint 3) |
| Diapositivas | PowerPoint (`ENTREGAS/presentacion_final.pptx`) |
| t-Student (t, p, gl) | ⏳ Pendiente — resultados exactos no disponibles; solo validación externa en datasets |
| Video (YouTube no listado / Drive) | ⏳ Pendiente — no existe aún |
| Manuales (docs/) | ✅ Creados — `docs/manual-usuario.md` y `docs/manual-tecnico.md` |

## 1. Título del Proyecto

**AetherNet: Sistema IoT LAN-first para Control de Acceso y Rover Autónomo**

## 2. Introducción y Justificación

AetherNet nace como proyecto integrador de la asignatura de Proyecto de Software en la Tecnología en Desarrollo de Software de la Universidad Tecnológica de Pereira. El sistema propone una alternativa **local-first** (first) a las soluciones de nube propietaria, implementando una red de área local (LAN) completa para la comunicación entre dispositivos IoT, un rover autónomo y una aplicación móvil de control.

**Justificación:** Los sistemas IoT comerciales típicos dependen de servicios en la nube (AWS IoT, Tuya Cloud, etc.), lo que introduce dependencias externas, costos recurrentes y preocupaciones de privacidad. AetherNet demuestra que es posible construir un sistema funcional con las mismas capacidades (control de acceso, telemetría, monitoreo) utilizando solo infraestructura de red local, hardware de inventario personal y software de código abierto (FOSS). Este enfoque reduce el costo marginal a $0 por mensaje y proporciona latencia predecible, además de educar en principios de arquitectura descentralizada.

## 3. Objetivos y Alcance del Proyecto

### 3.1 Objetivo General

Desarrollar un sistema IoT completo y funcional que integre control de acceso físico, telemetría de sensores, y navegación de rover autónomo, usando exclusivamente hardware de inventario personal y software de código abierto, operando en una red de área local (LAN) sin depender de servicios de nube propietaria.

### 3.2 Objetivos Específicos

1. **Infraestructura base:** Configurar Docker, CI/CD con arduino-cli, y servicios MQTT/PostgreSQL en contenedores para la capa de backend (RF-1.1, RNF-1.1).
2. **Capa Edge - Control de acceso:** Implementar teclado 4×4, servo MG90S, LED RGB y lógica de PIN en Arduino MEGA para HU-01 y HU-02 (RF-2.2, RF-2.3).
3. **Capa Edge - Rover autónomo:** Montar chasis oruga, control L298N, sensores HC-SR04/TCRT5000 y navegación básica con joystick (RF-3.1, RF-3.2, HU-04).
4. **Comunicación RF:** Validar enlace nRF24L01 entre ESP32 gateway y Arduino UNO rover con fail-safe de 500 ms (RF-3.3).
5. **Aplicación móvil:** Desarrollar app AetherControl en Kotlin/Compose con desbloqueo PIN, dashboard MQTT, joystick y telemetría en tiempo real (RF-1.1, RF-1.2, RF-1.3).
6. **Estadísticas y filtrado:** Aplicar filtro EMA α=0.2 para reducción de ruido en datos HC-SR04 y validación estadística con bench de 36,500 filas y prueba t-Student (RNF-2.1, HU-03).
7. **Notificaciones de seguridad:** Implementar bot de Telegram para alertas de intrusión con latencia <2 s (RF-4.1, HU-02).
8. **Gestión de riesgos y calidad:** Implementar matriz de riesgos (14 riesgos), métricas de calidad ISO/IEC 25010, y KPIs del PRD con automatización en CI (M-01 a M-10).

### 3.3 Alcance del Proyecto

**Incluye (Funcionalidades Must - obligatorias para la versión final):**

| Categoría | Funcionalidad |
|-----------|--------------|
| Control de acceso | Desbloqueo mediante PIN 4 dígitos en app →servo 90° + feedback LED |
| Telemetría | Envío de datos rover→gateway→backend→app (posición, distancia, RSSI) |
| Navegación rover | Evasión de obstáculos (HC-SR04) y anti-caída (3x TCRT5000) |
| Comunicación RF | Enlace nRF24L01 ESP32↔UNO con fall-safe 500 ms |
| Notificaciones | Alertas de intrusión por bot de Telegram |
| Estadísticas | Filtro EMA α=0.2 para suavizado de lecturas HC-SR04 |

**Queda fuera de esta versión (Funcionalidades Should/Will/Could):**

| Categoría | Justificación |
|-----------|---------------|
| Integración Tuya Cloud | Cancelado por políticas de API propietaria y local_key inaccesible (ADR-001, R-01) |
| Node-RED automatización | Cancelado por decisión del asesor (LOW-02): se usa Telegram directo |
| Integración con asistentes de voz (Alexa/Google) | Descartado por restricción de tiempo individual |
| Aplicación web complementaria | Out of scope para versión móvil |
| Servidor de nube alternativa (AWS IoT) | Descartado por RNF-3.1 (100% FOSS) |

El alcance corresponde a un sistema funcional y completo desarrollado durante el semestre, con cobertura Must del 90%+ en el backlog cerrado.

## 4. Metodología Seleccionada y WBS

### 4.1 Metodología de Desarrollo

**Metodología elegida: Scrum individual adaptado.**

Justificación: El proyecto es desarrollado por un solo integrante (Andrés Felipe Martínez Henao), por lo que el Scrum tradicional en equipo se adapta a un modelo individual con roles autoadministrados. Las prácticas Scrum mantienen: sprints de dos semanas con planificación, revisión y retrospectiva; backlog MoSCoW priorizado; tablero Kanban (Projects 14); definición de hecho escrita; y gestión de riesgos viva (risk-register.md).

**Aplicación:** Se realizaron 4 sprints de 2 semanas cada uno (8 semanas totales):
- **Sprint 1 (Semanas 1-2):** Infraestructura & Firmware Base - Docker, CI/CD, RF nRF24L01 básico
- **Sprint 2 (Semanas 3-4):** Domótica Fija & Control de Acceso - MEGA, teclado, servo, LED RGB, KY-008 laser
- **Sprint 3 (Semanas 5-6):** Rover Tanque Autónomo & Telemetría - chasis oruga, L298N, HC-SR04, E2E físico
- **Sprint 4 (Semanas 7-8):** LowCode, Filtrado Estadístico y Cierre - EMA firmware, Telegram, estadística, cierre

### 4.2 WBS (Estructura de Desglose del Trabajo)

El WBS desglosa el proyecto en 7 niveles principales:

1. **1. Gestión de Proyecto** (PM-01 a PM-06): planificación, seguros, riesgos, calidad, cambios, retrospectivas
2. **2. Infraestructura y DevOps** (DEVOPS-01 a DEVOPS-11): Docker, CI/CD, secretos, pipelines, entornos
3. **3. Arquitectura y Diseño** (ARQ-01): 3 capas (Edge, Backend, Cliente), protocolos MQTT, namespacing
4. **4. Firmware - MEGA Acceso** (RF-2.2/2.3): Keypad, servo, LED, KY-008 laser
5. **5. Firmware - Gateway ESP32** (RF-2.1): nRF24L01, UART a MEGA, WiFi LAN
6. **6. Firmware - Rover UNO** (RF-3.1/3.2/3.3): L298N, HC-SR04/TCRT5000, nRF24L01, EMA α=0.2
7. **7. Aplicación Móvil y Automatización** (RF-1.1/1.2/1.3/4.1): Kotlin/Compose, PIN, dashboard, joystick, Telegram bot

## 5. Cronograma del Proyecto

### Cronograma visual (Mermaid Gantt)

```mermaid
gantt
    title Cronograma AetherNet - 8 Semanas
    dateFormat  YYYY-MM-DD
    axisFormat  %W
    excludes    weekends
    
    section Sprint 1: Infraestructura
    Configurar Docker y entorno      :a1, 2026-08-19, 2w
    Pipeline CI/CD con arduino-cli  :a2, after a1, 2w
    Pruebas RF nRF24L01 básicas     :a3, after a2, 2w
    Cierre y documentación Sprint 1 :a4, after a3, 3d
    
    section Sprint 2: Domótica y Acceso
    MEGA: teclado + servo + LED      :b1, 2026-09-02, 2w
    KY-008 láser + detección         :b2, after b1, 2w
    App Compose: PIN + dashboard     :b3, after b2, 2w
    Cierre y documentación Sprint 2  :b4, after b3, 3d
    
    section Sprint 3: Rover y E2E
    Montaje chasis oruga + L298N    :c1, 2026-09-23, 2w
    Sensores HC-SR04 + TCRT5000     :c2, after c1, 2w
    Joystick físico + RF nRF24        :c3, after c2, 2w
    E2E dispositivos físicos          :c4, after c3, 2w
    Cierre y documentación Sprint 3   :c5, after c4, 3d
    
    section Sprint 4: Cierre y Estadística
    EMA α=0.2 en firmware             :d1, 2026-11-04, 1w
    Bot de Telegram + alertas         :d2, after d1, 3d
    Pruebas t-Student RF vs Wi-Fi     :d3, after d2, 3d
    E2E final + documentación         :d4, after d3, 1w
    Entrega final                     :d5, after d4, 2d
```

### Cronograma detallado por entregables

| Corte | Fecha | Estado | Entregables Clave |
|-------|-------|--------|-------------------|
| Corte 1 | 2026-09-01 | ✅ CERRADO | Infraestructura Docker, CI/CD, RF 4/4 validado, risk-register inicial, auditoría secretos |
| Corte 2 | 2026-09-10 | ✅ CERRADO | MEGA acceso completo, LED RGB, app PIN, backend 8 endpoints, 35 pruebas backend verdes |
| Corte 3 | 2026-10-10 | ✅ CERRADO | Rover E2E físico, fail-safe 500 ms, 59 pruebas unitarias acumuladas, telemetría MQTT |
| Corte 4 | 2026-11-26 | 🔄 EN CURSO | Telegram bot, EMA firmware, t-Student test, E2E final, manuales, tag release |

**Responsable único:** Andrés Felipe Martínez Henao

**Dependencias críticas:** Sprint 1 → Sprint 2 → Sprint 3 → Sprint 4 (sin Sprint 1 cerrado, los siguientes son "humo")

## 6. Gestión de Riesgos (Matriz de Riesgos)

### Matriz completa de 14 riesgos

| ID | Categoría | Riesgo | Prob. | Imp. | Severidad | Plan de mitigación y respuesta |
|----|-----------|--------|--------|------|-----------|--------------------------------|
| R-01 | Técnico / legal | Integración Tuya bloqueada por API propietaria y local_key inaccesible | N/A | N/A | Cerrado | **CERRADO** 2026-09-01: RF-4.2 → Won't; HU-02 resuelto con LED RGB local + Telegram (ADR-001) |
| R-02 | Tiempo | Retraso Sprint 1 que arrastra sprints 2-4 | Media | Crítico | Alta (8) | MITIGAR: cerrar DEVOPS-01..05 antes Sprint 2, hitos semanales, 1 semana buffer |
| R-03 | Técnico | Calibración EMA α=0.2 para HC-SR04; incumple KPI >85% | Media | Alto | Alta (6) | MITIGAR: EST-01 adelantado Sprint 1-2; bench 36.5k filas + Monte Carlo 100× α + prueba escalón <3 muestra |
| R-04 | Técnico | Interferencia o alcance insuficiente nRF24L01 (2.4 GHz) | Media | Alto | Alta (6) | MITIGAR: DEVOPS-05 entorno real (isChipConnected, canal libre, antena U.FL, prueba distancia, tasa pérdida) |
| R-05 | Técnico | Falsos positivos/negativos láser KY-008 por desalineación | Baja | Alto | Media (3) | MITIGAR: fijación mecánica, tubo negro, umbral ADC, prueba estabilidad 30 min |
| R-06 | Recursos | Autonomía batería Rover insuficiente | Media | Medio | Media (4) | MITIGAR: medir consumo Sprint 3, baterías de repuesto, prueba descarga 30 min |
| R-07 | Técnico / legal | Bombillo Tuya / cuenta IoT Platform (mismo motivo R-01) | N/A | N/A | Cerrado | **CERRADO**: sin objeto tras cancelación Tuya; conservación trazabilidad |
| R-08 | Técnico / red | Dispositivos fuera de subred LAN esperada | Baja | Alto | Media (3) | MITIGAR: reserva DHCP y mDNS aethernet.local; IP y broker en secrets.h y .env.example |
| R-09 | Organizacional | Caída router o pérdida Internet durante operación | Media | Bajo | Baja (2) | ACEPTAR con contingencia: lógica crítica en Edge (MEGA/UNO); Telegram deja de funcionar, se informa controladamente |
| R-10 | Organizacional | sprints.md "Estado actual" no se actualiza al cierre | Media | Medio | Media (4) | MITIGAR: checklist cierre sprint (PM-05): actualizar Estado actual y Projects 14 antes merge |
| R-11 | Organizacional | Complejidad dispar entre firmware, app y backend | Media | Medio | Media (4) | MITIGAR: Planning Poker, sprints 2 semanas, límite WIP, reestimación si atraso >20% |
| R-12 | Organizacional | Credenciales WiFi hardcodeadas en historial Git | Baja | Alto | Resuelto | **RESUELTO 2026-08-31:** secrets.h y .env fuera Git, .gitignore, rotación clave, AP lab recreado |
| R-13 | Técnico / red | IP LAN hardcodeada (192.168.1.14/100) que acopla firmware | Media | Medio | Media (4) | MITIGAR: MQTT_BROKER y BACKEND_HOST en secrets.h y .env.example; configuración por variable entorno y mDNS |
| R-14 | Organizacional | Drift documental entre README, docs, backlogs y notebooks | Media | Medio | Media (4) | MITIGAR: revisión consistencia al cierre sprint + checklist README/docs/backlog/notebooks |

**Estadísticas de la matriz:**
- **Total:** 14 riesgos
- **Cerrados:** 2 (R-01, R-07 por cancelación Tuya)
- **Resueltos:** 1 (R-12 por rotación credenciales)
- **Activos con mitigación:** 10
- **Severidad Alta (P×I 6-8):** R-02, R-03, R-04 (seguimiento semanal)
- **Severidad Media:** 6 riesgos
- **Severidad Baja:** 3 riesgos (R-05, R-09, R-13)

**Riesgos residuales:** Tras mitigaciones, R-02 (retraso infraestructura), R-03 (calibración EMA), R-04 (enlace RF) mantienen severidad Alta pero con probabilidad reducida por pruebas físicas. R-11 controlado con velocidad M-04 y reestimación PM-07. R-14 vigila drift documental.

Gestión considerada eficaz si ningún riesgo Alta se materializa sin plan de contingencia y SPI ≥ 0.95.

## 7. Requisitos del Sistema

### 7.1 Requisitos Funcionales (RF)

| ID | Requisito | Prioridad | Descripción |
|----|-----------|-----------|-------------|
| RF-1.1 | Wi-Fi / MQTT | Must | App → cambio de LED/joystick percibido de inmediato (latencia <50 ms) |
| RF-1.2 | RF nRF24L01 | Must | Joystick → rover físico con baja latencia |
| RF-1.3 | RF Bluetooth HC-06 | Should | Fallback acceso Bluetooth (nodo compacto, no desplegado) |
| RF-2.1 | SPI nRF24L01 ESP32↔UNO | Must | Enlace comunicación base entre gateway y rover |
| RF-2.2 | Keypad 4×4 MEGA | Must | Desbloqueo PIN → servo 90° |
| RF-2.3 | KY-008 láser | Must | Detección barrera física + alerta SECURITY: UART |
| RF-3.1 | Tracción rover | Must | Control motorreductores TT 6V 1:48 ×4 |
| RF-3.2 | Evasión obstáculos | Must | HC-SR04 + TCRT5000 anti-caída |
| RF-3.3 | Fail-safe RF | Must | Rover se detiene si pierde enlace RF (500 ms) |
| RF-4.1 | Telegram Bot | Must | Alertas intrusión Telegram <2 s tras SECURITY: |
| RF-4.2 | LED RGB local | Won't | Cancelado (Tuya); HU-02 usa LED RGB local + Telegram |

### 7.2 Requisitos No Funcionales (RNF)

| ID | Requisito | Prioridad (MoSCoW) | Descripción |
|----|-----------|-------------------|-------------|
| RNF-1.1 | Despliegue FOSS | Must | 100% software de código abierto; licencias $0 |
| RNF-1.2 | CI/CD automatizado | Must | Pipeline verde en cada push (ruff, mypy, pytest, arduino-cli) |
| RNF-1.3 | LAN-first | Must | Sin nube propietaria; toda comunicación en misma subred LAN |
| RNF-2.1 | Precisión EMA | Must | Filtro α=0.2 reduce error >85% en bench 36.500+ filas |
| RNF-2.2 | Latencia MQTT | Must | P95 <50 ms app→cambio LED/joystick |
| RNF-2.3 | Latencia RF | Must | P95 <10 ms joystick→respuesta rover |
| RNF-3.1 | Ausencia nube pago | Must | Sin SDK ni nube de pago (FOSS puro) |
| RNF-3.2 | Usabilidad PIN | Should | Desbloqueo en ≤10 s |
| RNF-4.1 | Disponibilidad Telegram | Should | Alertas de intrusión confiables a pesar de fallos Internet |
| RNF-4.2 | Seguridad ACL | Should | Autenticación PIN con hash; ACL Mosquitto; secretos fuera Git |

**Priorización MoSCoW:** Must: 7, Should: 2, Could: 0, Won't: 1 (Tuya)

## 8. Diseño y Prototipo

### 8.1 Diagramas

**Figura 1 — Diagrama de capas y protocolos (architecture.md §1)**

```
┌────────────────────────────────────────────────────────────┐
│ LAN LOCAL (misma subred, sin nube propietaria)             │
├────────────────────────────────────────────────────────────┤
│ CAPA EDGE                                                    │
│  Rover UNO ─────RF nRF24L01───── Gateway ESP32             │
│  (L298N, HC-SR04, 3×TCRT5000)                              │
│                                                              │
│  Gateway ESP32 ────UART 38400────► MEGA 2560               │
│  (keypad 4×4, servo MG90S, LED RGB, KY-008)                │
│                                                              │
│  MQTT/WS                                                     │
│                                                              │
│  ▼                                                          │
│  ┌────────────────────────────────────────────────────────┐ │
│  │ CAPA BACKEND (Docker, misma LAN)                        │ │
│  │ FastAPI + Mosquitto + PostgreSQL                        │ │
│  └────────────────────────────────────────────────────────┘ │
│                                                              │
│  CAPA CLIENTE                                                │
│  App AetherControl (Kotlin/Compose) ──── MQTT/WS            │ │
│  Telegram Bot API ──── MQTT (única salida a Internet)      │ │
│  └────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────┘
```

Latencias objetivo: RF <10 ms, MQTT <50 ms.

**Figura 2 — Topics MQTT (architecture.md §1 / DEVOPS-02, acl.conf:14)**

| Topic | Dirección | Payload ejemplo |
|-------|-----------|-----------------|
| aethernet/rover/telemetry | Rover→Gateway→Backend/App | {"l":120,"r":120,"us":25.3,"ema":22.1,"ts":...} |
| aethernet/access/command | App→Gateway (MqttManager:70) | {"pin":"1234"} |
| Gateway→App/Backend (71) | {"pin_hash":"7c78c98f","success":true,"ts":...} |
| MEGA→Gateway→Backend/App+Telegram | {"type":"LASER","state":"CUT","led":"ROJO"} |
| Gateway→App | {"wifi":"ok","mqtt":"connected","rf":"ok"} |
| aethernet/access/event | — | — |
| aethernet/seguridad/intrusion | — | — |
| aethernet/system/status | — | — |

**Figura 3 — Arquitectura de 3 capas**

1. **Capa Edge:** Dispositivos físicos (Rover UNO, MEGA, Gateway ESP32) con firmware embebido. Responsabilidad: control de hardware, lectura de sensores, actuadores, comunicación RF y UART.
2. **Capa Backend:** Docker containers (FastAPI, PostgreSQL, Mosquitto). Responsabilidad: procesamiento de eventos, persistencia, APIs REST, colas MQTT, lógica de negocio.
3. **Capa Cliente:** Aplicación móvil AetherControl + Telegram Bot. Responsabilidad: interfaz de usuario, retroalimentación visual, comandos de control, notificaciones.

### 8.2 Wireframes y Mockups

**Pantallas de la App AetherControl (Kotlin/Compose):**

1. **Pantalla PIN (HU-01):** Cuadrícula 4×3 de dígitos, campo de entrada, feedback verde al éxito, rojo al error. Tiempo límite ≤10 s.

2. **Dashboard (HU-01/HU-02/ RF-1.1):** 
   - Indicador estado LED (verde/rojo/off) con tarjeta 64dp
   - Tarjeta Rover: left PWM, right PWM, distancia ultrasound, RSSI RF
   - Última telemetría actualizada en tiempo real

3. **Joystick Virtual (HU-01/RF-1.2):** Área de entrada táctil con deadband 60°, envía vector (throttle, steering) por MQTT a `aethernet/rover/command`.

4. **Alertas de Intrusión (HU-02/RF-4.1):** Notificación push Telegram + LED rojo MEGA + banner "INTRUSIÓN DETECTADA" en app.

5. **Configuración (RNF-3.1):** URL backend, puerto, credentials (opcionales, por defecto 192.168.1.14:8000).


**Planos Fritzing (Hardware / Breadboard + Esquemático):**

Los planos Fritzing documentan el cableado físico de cada subsistema. Cada plano incluye vista **Breadboard** (para cableado en protoboard) y **Schematic** (esquemático eléctrico para revisión y documentación). Archivos `.fzz` editables en `docs/fritzing/`.

| # | Subsistema | Plano | Breadboard PNG | Schematic PNG | .fzz (editable) | Estado |
|---|------------|-------|----------------|---------------|-----------------|--------|
| 1 | **Gateway Central** (ESP32 + nRF24L01 #1) | **P2** Enlace RF | `AetherNet-P2-RF-Link-v1-breadboard.png` | `AetherNet-P2-RF-Link-v1-schematic.png` *(pendiente exportar)* | `AetherNet-P2-RF-Link-v1.fzz` *(crear desde legacy `sprint 1.fzz`)* | 🟡 Breadboard ✅ / Schematic pendiente |
| 2 | **Control Acceso** (MEGA 2560 + Keypad + Servo + LED RGB) | **P3** Cerrojo | `AetherNet-P3-MEGA-Cerrojo-v1-breadboard.png` | `AetherNet-P3-MEGA-Cerrojo-v1-schematic.png` *(pendiente exportar)* | `mega-cerrojo-v1.fzz` ✅ | 🟡 Breadboard ✅ / Schematic pendiente |
| 3 | **Rover Autónomo** (UNO + L298N + HC-SR04 + 3×TCRT5000 + nRF24L01 #2) | **P4** Rover completo | `AetherNet-P4-Rover-v1-breadboard.png` | `AetherNet-P4-Rover-v1-schematic.png` *(pendiente exportar)* | `AetherNet-P4-Rover-v1.fzz` *(crear alias `rover-completo-v1.fzz`)* | 🟡 Breadboard ✅ / Schematic pendiente |

> **Nota:** Los esquemáticos (`.png` + `.pdf` vectorial) se exportan desde Fritzing: `File → Export → as Image → Schematic` (300 DPI, fondo blanco). Ver `docs/fritzing/compendio-planos.md` para netlists, BoM y checklist de impresión por plano.

### 8.3 Prototipo Navegable

El prototipo se encuentra en estado **demo funcional** con los siguientes flujos operativos:

1. **Desbloqueo PIN:** Usuario ingresa PIN 1234 en la app → `aethernet/access/command` → MEGA → servo 90° → LED verde → `POST /api/access-events` 201 + `aethernet/access/event` persistido.

2. **Telemetría en tiempo real:** Joystick → vector PWM → ESP32 nRF24L01 → UNO rover L298N → motores → HC-SR04/TCRT5000 lecturas → telemetría MQTT `aethernet/rover/telemetry` → app dashboard actualización <50 ms (medido con mosquitto_sub).

3. **Fail-safe RF:** Si se pierde la señal nRF24L01 por >500 ms, el rover UNO activa `FAIL-SAFE ACTIVATED: No RF signal` y se detiene (motores off, LED rojo).

4. **Alerta de intrusión:** Láser KY-008 detecta interrupción → MEGA `SECURITY:` UART → Gateway → `POST /api/security-events` + `aethernet/seguridad/intrusion` Telegram bot mensaje <2 s + LED rojo MEGA.

5. **Filtro EMA:** Datos HC-SR04 pasan por filtro EMA α=0.2 en firmware y Python, reduciendo ruido y cumpliendo KPI >85% reducción de error (bench 36.500 filas externas + 531 propias).

**Enlace al prototipo:** El sistema está operativo en la red LAN 192.168.1.0/24 con backend en `192.168.1.14:8000`. La AP de laboratorio es `FELIPE./2516f751` con credenciales en `secrets.h` (fuera de Git desde R-12 resuelto).

**Archivos del prototipo:**
- `firmware/` - Firmwares compilables con `arduino-cli`
- `app/` - APK debug instalable en dispositivos Android API 21+
- `backend/` - Contenedores Docker (`docker compose up`)
- `automation/flows/intrusion_alert.json` - Configuración bot Telegram

## 9. Presentación o Socialización Final del Proyecto

### Estructura de la Presentación (15 diapositivas sugeridas)

| # | Diapositiva | Contenido |
|---|-------------|-----------|
| 1 | Portada | Título: AetherNet; Nombre, carrera, universidad; fecha |
| 2 | Problema y Contexto | Sistemas IoT dependientes de nube propietaria; costos, privacidad, latencia; necesidad de alternativas LAN-first |
| 3 | Solución | Visión general AetherNet: arquitectura 3 capas, LAN-first, 100% FOSS |
| 4 | Objetivos | Objetivo general + 7 objetivos específicos |
| 5 | Metodología | Scrum individual adaptado; 4 sprints; WBS 7 niveles |
| 6 | Avances Sprint 1 | Infraestructura Docker, CI/CD, RF nRF24L01 4/4, risk-register |
| 7 | Avances Sprint 2 | MEGA acceso, LED RGB, app PIN, backend 8 endpoints, 35 pruebas verdes |
| 8 | Avances Sprint 3 | Rover E2E físico, fail-safe 500 ms, 59 pruebas unitarias, telemetría |
| 9 | Estado Actual Sprint 4 | Telegram bot, EMA firmware α=0.2, t-Student test, pendientes |
| 10 | Demostración en Vivo | Flujos operativos: desbloqueo PIN, telemetría, evitación obstáculos, alerta intrusión |
| 11 | Métricas y Calidad | 10 métricas M-01 a M-10; KPIs del PRD; criterios de éxito CE-01 a CE-06 |
| 12 | Gestión de Riesgos | Matriz 14 riesgos; 2 cerrados, 1 resuelto; 10 activos con mitigación |
| 13 | Costos | $0 COP desembolsable; hardware inventario personal; FOSS = licencias $0 |
| 14 | aprendizajes y Desafíos | Carga y context-switch; infra primero; estadística adelantada; FOSS no es gratino en esfuerzo |
| 15 | Futuro y Conclusión | Qué mejoríanía; project FOSS vs nube; valoración del trabajo individual |

### Demostración en Vivo (requisito crítico)

El sistema debe estar **finalizado y operativo** en el entorno de presentación con lo siguiente demostrable:

1. **Desbloqueo PIN:** Ingresar código 1234 en la app AetherControl → servo MEGA 90° → LED verde → POST API 201.
2. **Joystick → Rover:** Mover joystick virtual → rover avanza/gira → HC-SR04 detecta obstáculos → evasión automática.
3. **Fall-safe RF:** Cortar conexión nRF24L01 → rover se detiene inmediatamente (500 ms).
4. **Alerta intrusión:** Romper haz láser KY-008 → LED rojo MEGA + mensaje Telegram en <2 s.
5. **Tablero dashboard:** Telemetría en tiempo real (velocidades, distancia RSSI) con latencia <50 ms.

**Entorno de presentación:**
- Red LAN: `192.168.1.0/24`
- Backend: `192.168.1.14:8000` (FastAPI + Mosquitto + PostgreSQL)
- Gateway: ESP32-WROOM-32U (IP 192.168.1.14)
- Rover: Arduino UNO + chasis oruga + L298N
- App: AetherControl APK en dispositivo Android
- MQTT Broker: Mosquitto en puerto 1883

## 10. Gestión de Costos

### Estimación para trabajo individual

**Moneda:** Pesos Colombianos (COP) — TRM ~4.200 COP/USD a sep-2026.

| Recurso | Detalle | Costo (COP) | Notas |
|---------|---------|-------------|-------|
| Licencias software (FOSS) | FastAPI, PostgreSQL, Mosquitto, Kotlin/Compose, arduino-cli | $0 | RNF-3.1 — sin licencias |
| Hardware - Rover | Arduino MEGA 2560 + Keypad 4×4 + Servo MG90S + KY-008/LDR + LED RGB | $0 / ~$145.000 reposición | 1 kit — inventario personal — sin compra |
| Hardware - Rover UNO | Arduino UNO #1 + chasis oruga + L298N + HC-SR04 + 3×TCRT5000 + TP4056/StepUp | $0 / ~$273.000 reposición | 1 kit — inventario personal — sin compra |
| Hardware - Nodos | nRF24L01 #2 + ESP8266MOD + KY-037 + FC-51/HC-06/Nano | $0 / ~$92.000 reposición | lote — inventario personal — sin compra |
| Hardware - Baterías | Baterías LiPo/18650 + cargador + protoboards/cables/tubo negro | $0 / ~$84.000 reposición | lote — inventario personal — autonomía |
| Servidor local | PC Linux Mint existente + router | $0 | Host docker-compose, equipo propio |
| Mano de obra | Andrés F. Martínez (200 h × ~$25.000/h académico) | $0 / ~$5.000.000 | No facturado — estimado viabilidad solo |
| Buffer imprevistos (10% HW) | — | $0 / ~$67.000 reposición | Referencial |

**TOTAL desembolsable REAL (sin compras): $0 COP**
**TOTAL reposición si se comprara nuevo: ~$5.736.000 COP (≈$1.176 USD)**
- HW ~$669.000 COP + mano obra $5.000.000

**Comparativa:** Alternativa nube (Tuya Cloud/AWS IoT) implicaría cuenta de pago + cuota por dispositivo/mensaje y dependencia externa — descartada por RNF-3.1. AetherNet, al ser LAN-first, tiene costo marginal $0 por mensaje y latencia predecible.

## 11. Informe de Avance

### Estado de avance a la fecha de entrega (26/11/2026)

| Corte | Fecha | Estado | Comentarios |
|-------|-------|--------|-------------|
| Corte 1 | 2026-09-01 | ✅ CERRADO | Infraestructura base, CI/CD, RF baseline 4/4, risk-register inicial, auditoría secretos (8/8 deuda 1→2 saldada) |
| Corte 2 | 2026-09-10 | ✅ CERRADO | MEGA acceso completo, app PIN, backend, 35 pruebas backend + 35 app verdes, KY-008 láser |
| Corte 3 | 2026-10-10 | ✅ CERRADO | Rover E2E dispositivos físicos, fail-safe 500 ms, 59 pruebas unitarias acumuladas, telemetría MQTT |
| Corte 4 | 2026-11-26 | 🔄 EN CURSO | Sprint 4 — LowCode, estadística y cierre (activo) |

**Avances Sprint 4 (en curso 26/11/2026):**
- Bot de Telegram: alerts de intrusión implementadas y probadas; latencia <2 s verificada en Infinix X6831
- EMA en firmware: α=0.2 aplicado en rover-uno.ino, integrado con bench estadístico
- t-Student RF vs Wi-Fi: ⏳ PENDIENTE — resultados exactos (t, p, gl) no disponibles; solo validación externa en datasets (36.5k filas). Falta capturar latencias reales RF vs Wi-Fi (EST-09)
- E2E final: pendiente — integración completa todos los flujos con hardware físico
- Manuales y documentación: ✅ Creados — `docs/manual-usuario.md` y `docs/manual-tecnico.md`
- Tag de release y sustentación: pending

**Cierre académico:** Los cortes 1-3 están cerrados con evidencia completa en sprints.md, Projects 14 y CI. El corte 4 corresponde al Sprint 4 que sigue abierto a la fecha de entrega. El proyecto reporta avance académico, no cierre del proyecto.

**Métricas clave al cierre:**
- 59 pruebas unitarias acumuladas (35 Sprint 2 + 24 nuevas Sprint 3)
- RF TX/RX 99.6% validado en hardware físico
- EMA α=0.2: benchmark con >85% reducción de error
- 4/4 pruebas RF nRF24L01 en sprint 1
- SPI y métricas de proceso monitoreadas semanalmente

## 12. Resultados Finales / Productos Entregables

### Lista de 12 entregables al cierre del Sprint 4

| # | Entregable | Ubicación / Formato | RF/HU | Criterio Aceptación |
|---|------------|---------------------|-------|---------------------|
| 1 | Software funcional — App AetherControl | app/ (Kotlin/Compose, MVVM, StateFlow, Retrofit, Paho MQTT). APK | RF-1.1..1.3, HU-01 | Dashboard + MQTT ● + Rover Card + PIN ●●● + joystick X,Y |
| 2 | Software funcional — Backend contenerizado | backend/ (FastAPI + PostgreSQL + Mosquitto + docker-compose.yml) | RNF-1.1, RF-2.1 | `docker compose up` + GET /health 200 + 8 endpoints + openapi.json |
| 3 | Firmware — Gateway ESP32 | firmware/gateway-esp32/ (*.ino + secrets.h.example + config.h) | RF-2.1 | `arduino-cli compila` + MQTT↔UART↔RF + POST /api/access-events |
| 4 | Firmware — MEGA Acceso + Láser + LED RGB | firmware/mega-access/ (src/config.h, led.cpp, keypad, servo, laser.cpp) | RF-2.2/2.3, HU-01/02 | Keypad+servo+LED 44-46 + KY-008/7-8 + UART 38400 |
| 5 | Firmware — Rover UNO | firmware/rover-uno/ (L298N, HC-SR04/TCRT5000, nRF24L01, EMA) | RF-3.1..3.3, HU-04 | Tracción + evasión + failsafe 500 ms + EMA α=0.2 |
| 6 | Estadística — Notebooks canónicos | notebooks/EMA_Estadistica.ipynb (canónico) + stats/notebooks/ espejo + stats/ema_filter.py | RNF-2.1/2.2, HU-03 | Bench 36.5k externas + 531 propias + barrido α 100× + >85% + t-Student |
| 7 | Automatización — Bot Telegram | automation/ (flujos JSON) + BotFather token en .env.example | RF-4.1, HU-02 | Mensaje Telegram <2 s tras SECURITY: + LED rojo |
| 8 | Manual de usuario | ✅ Creado — `docs/manual-usuario.md` | — | PDF con capturas Dashboard/PIN/Joystick |
| 9 | Manual técnico | ✅ Creado — `docs/manual-tecnico.md` | — | PDF Capas, protocolos, pines, topics MQTT aethernet/# |
| 10 | Informe final + anexos | docs/informe-final.md + este documento + fritzing/ + capturas | PM-01, EST-07 | PDF con resultados tStudent y KPIs |
| 11 | Gestión — evidencias | backlog.md, sprints.md, gantt.md, risk-register.md, tablero-scrum.md | PM-02..06 | Projects 14 + Gantt Mermaid + risks 14 filas |
| 12 | CI/CD + Reproducibilidad | .github/workflows/ci.yml + backend/.env.example + firmware/**/secrets.h.example | RNF-1.2 | arduino-cli + ruff/mypy/pytest verde en cada push |

**Formato sugerido para entrega final:** portada UTP + índice + numeración páginas + redacción formal + tablas/figuras numeradas + gráficos y capturas bien presentados.

## 13. Evaluación Interna (Reflexión Individual)

### 13.1 Principales Dificultades

1. **Carga y context-switch (R-11):** Alternar entre C++ (MEGA/Rover), Kotlin (Compose/MQTT), Python (FastAPI/EMA) y gestión (risks/gantt) en un mismo día penaliza la estimación. La mitigación de sprints cortos ayudó, pero la deuda 1→2 (8 tareas en 1 día, 2026-08-29) evidenció el cuello de botella solo.

2. **Sinceramiento MOV-01:** Descubrir 2026-08-31 que la app era plantilla wizard (2 líneas propias + TODO MQTT) obligó a reconstruir MVVM real (f03190b) y sincerar el Estado en sprints.md y cierre-mov01.md. Lección: verificar con assembleDebug + tests, no solo gradlew tasks.

3. **Hardcodes y secretos (R-12/R-13):** Credenciales WiFi del AP de laboratorio y una IP LAN hardcodeada en firmware bloqueaban CI y exponían credenciales. La falta de par que revisara PRs se mitigó con auditoría-secretos-sprint1.md + secrets.h gitignoreado + rotación.

4. **Hardware propio:** La prueba RF nRF24L01 (DEVOPS-05) con inventario personal exigió dos PCs/puertos (ttyUSB0 + ttyACM0) y medición real. Al ser trabajo solo con inventario propio, todo recayó en una sola persona y un solo banco de pruebas, sin apoyo de laboratorio UTP.

5. **Cancelación Tuya (R-01) y deuda Node-RED (LOW-02):** Cada cancelación obligó a reescribir HU-02 y arquitectura (LED RGB local + Telegram directo) y a actualizar 6 docs cruzados sin perder trazabilidad.

### 13.2 Lecciones Aprendidas

1. **Infra primero, siempre:** sprints.md tenía razón — sin Docker+CI+RF cerrados, cualquier avance en app o rover es humo. El Gantt (gantt.md) debe tratar Sprint 1 como predecesor hard de todo.

2. **Adelantar estadística:** EST-01 en Sprint 1-2 (36.500 filas externas validadas + 531 propias + Monte Carlo 100×) dio margen para calibrar α=0.2 antes de quemarlo en firmware. Dejarlo para Sprint 4 habría sido crítico (R-03).

3. **Proceso suple equipo:** PM-05 (sprints.md al día) + tablero Projects 14 + commits con IDs MOV/DEVOPS evitaron que el "solo" se convirtiera en caos. Un agente de código futuro agradece esa trazabilidad.

4. **FOSS no es gratis en esfuerzo:** evitar Tuya Cloud ahorra licencias, pero exige implementar tú mismo lo que la nube te daba (ACLs Mosquitto, retry MQTT, hashing PIN). El costo se mueve de dinero a tiempo.

5. **Verificación sobre intención:** cada feature debe cerrarse con evidencia ejecutada (mosquitto_pub/sub, curl, pytest, arduino-cli), no con "ya está codificado". Así se detectó MOV-01 plantilla-only.

### 13.3 Qué Mejoraría

1. **Planificar mejor los tiempos con buffer explícito para solo:** la semana 2 tuvo deuda 1→2 de 8 tareas en 24 h (2026-08-29) porque se subestimó el cierre administrativo. Un Gantt con holgura para PM-08/DEVOPS-11 habría evitado el pico.

2. **Automatizar diagramas UML desde código:** extracción + mermaid en vez de manual — ya se hace para Gantt, extender a arquitectura.

3. **Añadir mDNS (aethernet.local) antes de Sprint 2:** para eliminar R-13 de forma definitiva, en vez de solo documentarlo en .env.example.

4. **Definir Definition of Ready más estricta:** (mock de hardware o Wokwi) antes de asignar sprints de firmware, para no bloquear app por hardware físico.

5. **Mantener retros escritas breves al cierre de cada sprint:** incluso solo, y enlazarlas desde sprints.md — hoy solo están dispersas en commits y gantt.md Hitos.

**Auto-evaluación global:** Sprint 1, Deuda 1→2, Sprint 2 y Sprint 3 cerrados con evidencia (21 pruebas backend; 35 app al cierre Sprint 2 y 59 acumuladas Sprint 3; RF 4/4; E2E físico). Sprint 4 (LowCode, estadística y cierre) sigue abierto: quedan Telegram (evidencia), EMA firmware, t-Student y E2E final. Gestión al día es la ventaja competitiva del proyecto en modo solo.

## 14. Anexos

### Anexo A — Arquitectura de 3 capas (architecture.md §1)

Arquitectura general. AetherNet vive por completo en una misma LAN (prd.md §6): el Gateway ESP32 traduce MQTT↔UART (MEGA) y MQTT↔RF (Rover); el backend FastAPI + Mosquitto + PostgreSQL corre en Docker, y la app AetherControl y Telegram son los únicos consumidores externos.

```
┌────────────────────────────────────────────────────────────┐
│ LAN LOCAL (misma subred, sin nube propietaria)             │
│                                                              │
├────────────────────────────────────────────────────────────┤
│ CAPA EDGE                                                    │
│  Rover UNO ─────RF nRF24L01───── Gateway ESP32              │
│  (L298N, HC-SR04, 3×TCRT5000)                              │
│                                                              │
│  Gateway ESP32 ────UART 38400────► MEGA 2560                │
│  (keypad 4×4, servo MG90S, LED RGB, KY-008)                │
│                                                              │
│  MQTT/WS                                                     │
│                                                              │
│  ▼                                                          │
│  ┌────────────────────────────────────────────────────────┐ │
│  │ CAPA BACKEND (Docker, misma LAN)                        │ │
│  │ FastAPI + Mosquitto + PostgreSQL                        │ │
│  └────────────────────────────────────────────────────────┘ │
│                                                              │
│  CAPA CLIENTE                                                │
│  App AetherControl (Kotlin/Compose) ──── MQTT/WS            │ │
│  Telegram Bot API ──── MQTT (única salida a Internet)      │ │
│  └────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────┘
```

Latencias objetivo: RF <10 ms, MQTT <50 ms.

### Anexo B — Hardware y pines MEGA (hardware-inventory.md §Detalle de pines)

| Subsistema | Hardware | Pines / Protocolo |
|------------|----------|-------------------|
| ESP32-WROOM-32U + nRF24L01 #1 | SPI nRF24L01, UART 38400 a MEGA (RX16/TX17), WiFi LAN |
| MEGA Acceso | MEGA 2560 + Keypad 4×4 + MG90S + LED RGB + KY-008/LDR | Keypad R22,24,26,28 C30,32,34,36; Servo 9 (0°/90°); LED 44-46 PWM ánodo común; KY008 S8 + LDR 7 (INPUT, tubo negro); Serial2 16/17 38400 |
| Rover | UNO + L298N + HC-SR04 + 3×TCRT5000 + nRF24L01 #2 | L298N PWM, HC-SR04 Trig/Echo, TCRT5000 A0-A2, nRF24L01 SPI, fail-safe 500 ms |
| ESP8266+KY-037, Nano+FC-51+HC-06 | Mic KY-037 A0, BT SPP, FC-51 digital |
| Gateway Ambiental/Compacto | — |

Ver firmware/mega-access/src/config.h para mapeo exacto y firmware/gateway-esp32/secrets.h.example para credenciales FOSS.

### Anexo C — Topics MQTT (DEVOPS-02, acl.conf:14, ServiceLocator.kt:114)

| Topic | Dirección | Payload ejemplo |
|-------|-----------|-----------------|
| aethernet/rover/telemetry | Rover→Gateway→Backend/App | {"l":120,"r":120,"us":25.3,"ema":22.1,"ts":...} |
| aethernet/access/command | App→Gateway (MqttManager:70) | {"pin":"1234"} |
| Gateway→App/Backend (71) | {"pin_hash":"7c78c98f","success":true,"ts":...} |
| MEGA→Gateway→Backend/App+Telegram | {"type":"LASER","state":"CUT","led":"ROJO"} |
| Gateway→App | {"wifi":"ok","mqtt":"connected","rf":"ok"} |
| aethernet/access/event | — | — |
| aethernet/seguridad/intrusion | — | — |
| aethernet/system/status | — | — |

### Anexo D — Fragmentos de código / evidencias

**EMA firmware (rover-uno.ino:259, α=0.2):**
```float ema = alpha * raw + (1 - alpha) * prev;
// St = α·Yt + (1−α)·St−1```

**EMA Python (stats/ema_filter.py:15):**
```def ema_filter(values, alpha=0.2):
s = values[0]
for y in values[1:]:
s = alpha*y + (1-alpha)*s
yield s```

**MEGA LED (led.cpp:64, config.h:52):**
```DOOR_AUTO_LOCK_MS = 5000; // LED 44-46 ánodo común, 255-valor// verde sólido doorUnlocked; rojo 1 s si PIN erróneo```

**Gateway→Backend (gateway-esp32.ino:343):**
```forwardAccessToBackend(): POST /api/access-events {pin_hash, success}
→ 201 + publish aethernet/access/event```

### Anexo E — Capturas y evidencias de verificación

- mosquitto_sub -h 192.168.1.14 -t aethernet/# → push <50 ms (MOV-03) + mosquitto_pub 192.168.1.14 RF TX/RX
- curl 192.168.1.14:8000/health → 200 ok + curl /api/access-events?limit=3 → persistido pin_hash 7c78c98f
- arduino-cli compile: MEGA 19252 B/7 %, UNO 6900 B/21 % + nRF24L01 initialized + isChipConnected=1 (testing-rf-sprint1.md 4/4)
- App: assembleDebug + testDebugUnitTest 35 verdes (MOV-04) + Dashboard MQTT ● + PinScreen 4×3 dots + LedStatusCard 64dp
- Backend: ruff/mypy/pytest 21 verdes + openapi.json 8 ops + degraded health test
- Notebooks: notebooks/EMA_Estadistica.ipynb (barrido α 100×) + stats/visualize_ema.py + serial_plot_ema.py
- Gestión: Projects 14 (6 col), auditoria-secretos, cierre-mov01.md f03190b, gantt.md Mermaid

### Anexo F — Encuestas / validación usuario (plantilla §14)

| Pregunta | Escala | HU asociada |
|----------|--------|-------------|
| ¿El PIN + # desbloquea en <2 s con feedback verde claro? | 1-5 (Sí/No + tiempo) | HU-01 |
| ¿La alerta láser llega a Telegram en <2 s y LED rojo es visible? | 1-5 | HU-02 |
| ¿El Rover evita obstáculos sin falsos frenazos (EMA α=0.2)? | 1-5 | HU-03 |
| ¿El Rover se detiene inmediato al perder RF (fail-safe)? | Sí/No (observado) | HU-04 |
| ¿Dashboard refleja telemetría <50 ms sin reconciliación manual? | 1-5 | RF-1.1 |

---

**Referencias cruzadas y trazabilidad:** Este documento no reemplaza la documentación del repo — la indexa (AGENTS.md §1). Véase trazabilidad completa en el documento fuente.

**Trabajo individual:** Andrés Felipe Martínez Henao — único responsable de todo el WBS y cronograma.

---
*Document generado para la Entrega Final del Proyecto de Software - Tecnología en Desarrollo de Software - Universidad Tecnológica de Pereira*
*Fecha de entrega: 26 de noviembre de 2026 | Fecha de sustentación: 30 de noviembre de 2026*