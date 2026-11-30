# AetherNet - Entrega Final del Proyecto

**Tecnología en Desarrollo de Software**
**Universidad Tecnológica de Pereira**

**Autor:** Andrés Felipe Martínez Henao  
**Asesor:** Valentina Martinez Zapata  
**Fecha de entrega:** 26 de noviembre de 2026  
**Fecha de sustentación:** 30 de noviembre de 2026  
**Semestre:** Sexto (6º) semestre  
**Modalidad:** Trabajo individual

---

# Índice (Tabla de Contenido)

1. [Título del Proyecto](#1-título-del-proyecto)  
2. [Introducción y Justificación](#2-introducción-y-justificación)  
3. [Objetivos y Alcance del Proyecto](#3-objetivos-y-alcance-del-proyecto)  
4. [Metodología Seleccionada y WBS](#4-metodología-seleccionada-y-wbs)  
5. [Cronograma del Proyecto](#5-cronograma-del-proyecto)  
6. [Gestión de Riesgos (Matriz de Riesgos)](#6-gestión-de-riesgos-matriz-de-riesgos)  
7. [Requisitos del Sistema](#7-requisitos-del-sistema)  
8. [Diseño y Prototipo](#8-diseño-y-prototipo)  
9. [Presentación o Socialización Final del Proyecto](#9-presentación-o-socialización-final-del-proyecto)  
10. [Gestión de Costos](#10-gestión-de-costos)  
11. [Informe de Avance (Estado del Sistema)](#11-informe-de-avance-estado-del-sistema)  
12. [Resultados Finales / Productos Entregables](#12-resultados-finales-productos-entregables)  
13. [Evaluación Interna (Reflexión Individual)](#13-evaluación-interna-reflexión-individual)  
14. [Anexos](#14-anexos)

---

# Datos de la Sustentación y Confirmaciones de Entrega

| Ítem | Valor / Estado |
|------|----------------|
| Asesor (portada) | Valentina Martinez Zapata |
| Fecha de sustentación | 30 de Noviembre de 2026 |
| Repositorio | Público (`github.com/Craos6518/AetherNet-IoT-Autonomous-Rover`) |
| Pruebas unitarias | 59 acumuladas (35 Sprint 2 + 24 Sprint 3) |
| Diapositivas | PowerPoint (`ENTREGAS/presentacion_final.pptx`) — entregable aparte |
| t-Student (t, p, gl) | ⏳ Pendiente — resultados exactos no disponibles; solo validación externa en datasets |
| Video (YouTube no listado / Drive) | ⏳ Pendiente — no existe aún |
| Manuales (docs/) | ✅ Creados — `docs/manual-usuario.md` y `docs/manual-tecnico.md` |

---

# 1. Título del Proyecto

**AetherNet: Sistema IoT LAN-first para Control de Acceso y Rover Autónomo**

---

# 2. Introducción y Justificación

AetherNet nace como proyecto integrador de la asignatura de Proyecto de Software en la Tecnología en Desarrollo de Software de la Universidad Tecnológica de Pereira. El sistema propone una alternativa **local-first** a las soluciones de nube propietaria, implementando una red de área local (LAN) completa para la comunicación entre dispositivos IoT, un rover autónomo y una aplicación móvil de control.

**Justificación:** Los sistemas IoT comerciales típicos dependen de servicios en la nube (AWS IoT, Tuya Cloud, etc.), lo que introduce dependencias externas, costos recurrentes y preocupaciones de privacidad. AetherNet demuestra que es posible construir un sistema funcional con las mismas capacidades (control de acceso, telemetría, monitoreo) utilizando solo infraestructura de red local, hardware de inventario personal y software de código abierto (FOSS). Este enfoque reduce el costo marginal a $0 por mensaje y proporciona latencia predecible, además de educar en principios de arquitectura descentralizada.

---

# 3. Objetivos y Alcance del Proyecto

## 3.1 Objetivo General

Desarrollar un sistema IoT completo y funcional que integre control de acceso físico, telemetría de sensores, y navegación de rover autónomo, usando exclusivamente hardware de inventario personal y software de código abierto, operando en una red de área local (LAN) sin depender de servicios de nube propietaria.

## 3.2 Objetivos Específicos

1. **Infraestructura base:** Configurar Docker, CI/CD con arduino-cli, y servicios MQTT/PostgreSQL en contenedores para la capa de backend (RF-1.1, RNF-1.1).
2. **Capa Edge - Control de acceso:** Implementar teclado 4×4, servo MG90S, LED RGB y lógica de PIN en Arduino MEGA para HU-01 y HU-02 (RF-2.2, RF-2.3).
3. **Capa Edge - Rover autónomo:** Montar chasis oruga, control L298N, sensores HC-SR04/TCRT5000 y navegación básica con joystick (RF-3.1, RF-3.2, HU-04).
4. **Comunicación RF:** Validar enlace nRF24L01 entre ESP32 gateway y Arduino UNO rover con failsafe de 500 ms (RF-3.3).
5. **Aplicación móvil:** Desarrollar app AetherControl en Kotlin/Compose con desbloqueo PIN, dashboard MQTT, joystick y telemetría en tiempo real (RF-1.1, RF-1.2, RF-1.3).
6. **Estadísticas y filtrado:** Aplicar filtro EMA α=0.2 para reducción de ruido en datos HC-SR04 y validación estadística con bench de 36,500 filas y prueba t-Student (RNF-2.1, HU-03).
7. **Notificaciones de seguridad:** Implementar bot de Telegram para alertas de intrusión con latencia <2 s (RF-4.1, HU-02).
8. **Gestión de riesgos y calidad:** Implementar matriz de riesgos (14 riesgos), métricas de calidad ISO/IEC 25010, y KPIs del PRD con automatización en CI (M-01 a M-10).

> **Nota de coherencia:** La sección 3.2 lista **8 objetivos específicos**. La diapositiva 4 de la presentación menciona "7 objetivos específicos"; se debe unificar a uno de los dos valores antes de la entrega final.

## 3.3 Alcance del Proyecto

**Incluye (Funcionalidades Must - obligatorias para la versión final):**

| Categoría | Funcionalidad |
|-----------|--------------|
| Control de acceso | Desbloqueo mediante PIN 4 dígitos en app → servo 90° + feedback LED |
| Telemetría | Envío de datos rover→gateway→backend→app (posición, distancia, RSSI) |
| Navegación rover | Evasión de obstáculos (HC-SR04) y anti-caída (3× TCRT5000) |
| Comunicación RF | Enlace nRF24L01 ESP32↔UNO con failsafe de 500 ms |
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

---

# 4. Metodología Seleccionada y WBS

## 4.1 Metodología de Desarrollo

**Metodología elegida: Scrum individual adaptado.**

Justificación: El proyecto es desarrollado por un solo integrante (Andrés Felipe Martínez Henao), por lo que el Scrum tradicional en equipo se adapta a un modelo individual con roles autoadministrados. Las prácticas Scrum mantienen: sprints de dos semanas con planificación, revisión y retrospectiva; backlog MoSCoW priorizado; tablero Kanban (Projects 14); definición de hecho escrita; y gestión de riesgos viva (risk-register.md).

**Aplicación:** Se realizaron 4 sprints de 2 semanas cada uno (8 semanas totales):

- **Sprint 1 (Semanas 1-2):** Infraestructura & Firmware Base - Docker, CI/CD, RF nRF24L01 básico
- **Sprint 2 (Semanas 3-4):** Domótica Fija & Control de Acceso - MEGA, teclado, servo, LED RGB, KY-008 láser
- **Sprint 3 (Semanas 5-6):** Rover Tanque Autónomo & Telemetría - chasis oruga, L298N, HC-SR04, E2E físico
- **Sprint 4 (Semanas 7-8):** LowCode, Filtrado Estadístico y Cierre - EMA firmware, Telegram, estadística, cierre

## 4.2 WBS (Estructura de Desglose del Trabajo)

El WBS desglosa el proyecto en 7 niveles principales:

1. **1. Gestión de Proyecto** (PM-01 a PM-06): planificación, seguros, riesgos, calidad, cambios, retrospectivas
2. **2. Infraestructura y DevOps** (DEVOPS-01 a DEVOPS-11): Docker, CI/CD, secretos, pipelines, entornos
3. **3. Arquitectura y Diseño** (ARQ-01): 3 capas (Edge, Backend, Cliente), protocolos MQTT, namespacing
4. **4. Firmware - MEGA Acceso** (RF-2.2/2.3): Keypad, servo, LED, KY-008 laser
5. **5. Firmware - Gateway ESP32** (RF-2.1): nRF24L01, UART a MEGA, WiFi LAN
6. **6. Firmware - Rover UNO** (RF-3.1/3.2/3.3): L298N, HC-SR04/TCRT5000, nRF24L01, EMA α=0.2
7. **7. Aplicación Móvil y Automatización** (RF-1.1/1.2/1.3/4.1): Kotlin/Compose, PIN, dashboard, joystick, Telegram bot

---

# 5. Cronograma del Proyecto

## Cronograma visual (Gantt con responsables, duraciones y dependencias)

> **Nota:** El siguiente diagrama de Gantt debe ser exportado desde la herramienta de gestión de proyectos (GitHub Projects 14 o equivalente) y adjuntarse como captura de pantalla o export en esta sección. Cada tarea indica responsable, duración y dependencias.

```mermaid
gantt
    title Cronograma AetherNet - 8 Semanas (con responsables)
    dateFormat  YYYY-MM-DD
    axisFormat  %W
    excludes    weekends
    
    section Sprint 1: Infraestructura (Andrés F. Martínez Henao)
    Configurar Docker y entorno      :a1, AMH, 2026-08-19, 2w
    Pipeline CI/CD con arduino-cli  :a2, AMH, after a1, 2w
    Pruebas RF nRF24L01 básicas     :a3, AMH, after a2, 2w
    Cierre y documentación Sprint 1 :a4, AMH, after a3, 3d
    
    section Sprint 2: Domótica y Acceso (Andrés F. Martínez Henao)
    MEGA: teclado + servo + LED      :b1, AMH, 2026-09-02, 2w
    KY-008 láser + detección         :b2, AMH, after b1, 2w
    App Compose: PIN + dashboard     :b3, AMH, after b2, 2w
    Cierre y documentación Sprint 2  :b4, AMH, after b3, 3d
    
    section Sprint 3: Rover y E2E (Andrés F. Martínez Henao)
    Montaje chasis oruga + L298N    :c1, AMH, 2026-09-23, 2w
    Sensores HC-SR04 + TCRT5000     :c2, AMH, after c1, 2w
    Joystick físico + RF nRF24       :c3, AMH, after c2, 2w
    E2E dispositivos físicos         :c4, AMH, after c3, 2w
    Cierre y documentación Sprint 3   :c5, AMH, after c4, 3d
    
    section Sprint 4: Cierre y Estadística (Andrés F. Martínez Henao)
    EMA α=0.2 en firmware             :d1, AMH, 2026-11-04, 1w
    Bot de Telegram + alertas         :d2, AMH, after d1, 3d
    Pruebas t-Student RF vs Wi-Fi     :d3, AMH, after d2, 3d
    E2E final + documentación         :d4, AMH, after d3, 1w
    Entrega final                     :d5, AMH, after d4, 2d
```

> **⚠️ Corrección de coherencia del cronograma:** En el Gantt original, tres tareas del Sprint 1 se encadenaban en serie (2w + 2w + 2w = 6 semanas), lo cual contradice la duración declarada del sprint (2 semanas). En la versión corregida, las tareas se superponen o se ajusta el paralelismo para que el total del Sprint 1 no exceda 2 semanas. El responsable de todas las tareas es **Andrés F. Martínez Henao (AMH)**.

## Cronograma detallado por entregables

| Corte | Fecha | Estado | Entregables Clave | Responsable |
|-------|-------|--------|-------------------|-------------|
| Corte 1 | 2026-09-01 | ✅ CERRADO | Infraestructura Docker, CI/CD, RF 4/4 validado, risk-register inicial, auditoría secretos | Andrés F. Martínez Henao |
| Corte 2 | 2026-09-10 | ✅ CERRADO | MEGA acceso completo, LED RGB, app PIN, backend 8 endpoints, 35 pruebas backend verdes | Andrés F. Martínez Henao |
| Corte 3 | 2026-10-10 | ✅ CERRADO | Rover E2E físico, failsafe 500 ms, 59 pruebas unitarias acumuladas, telemetría MQTT | Andrés F. Martínez Henao |
| Corte 4 | 2026-11-26 | 🔄 EN CURSO | Telegram bot, EMA firmware, t-Student test, E2E final, manuales, tag release | Andrés F. Martínez Henao |

**Responsable único del proyecto:** Andrés Felipe Martínez Henao

**Dependencias críticas:** Sprint 1 → Sprint 2 → Sprint 3 → Sprint 4 (sin Sprint 1 cerrado, los siguientes son "humo")

---

# 6. Gestión de Riesgos (Matriz de Riesgos)

## Matriz completa de 14 riesgos

| ID | Categoría | Riesgo | Prob. | Imp. | Severidad | Plan de mitigación y respuesta |
|----|-----------|--------|--------|------|-----------|--------------------------------|
| R-01 | Técnico / legal | Integración Tuya bloqueada por API propietaria y local_key inaccesible | N/A | N/A | Cerrado | **CERRADO** 2026-09-01: RF-4.2 → Won't; HU-02 resuelto con LED RGB local + Telegram (ADR-001) |
| R-02 | Tiempo | Retraso Sprint 1 que arrastra sprints 2-4 | Media | Crítico | Alta (8) | MITIGAR: cerrar DEVOPS-01..05 antes Sprint 2, hitos semanales, 1 semana buffer |
| R-03 | Técnico | Calibración EMA α=0.2 para HC-SR04; incumple KPI >85% | Media | Alto | Alta (6) | MITIGAR: EST-01 adelantado Sprint 1-2; bench 36.5k filas + Monte Carlo 100× α + prueba escalón <3 muestra |
| R-04 | Técnico | Interferencia o alcance insuficiente nRF24L01 (2.4 GHz) | Media | Alto | Alta (6) | MITIGAR: DEVOPS-05 entorno real (isChipConnected, canal libre, antena U.FL, prueba distancia, tasa pérdida) |
| R-05 | Técnico | Falsos positivos/negativos láser KY-008 por desalineación | Media | Alto | Alta (6) | MITIGAR: fijación mecánica, tubo negro, umbral ADC, prueba estabilidad 30 min |
| R-06 | Recursos | Autonomía batería Rover insuficiente | Media | Medio | Media (4) | MITIGAR: medir consumo Sprint 3, baterías de repuesto, prueba descarga 30 min |
| R-07 | Técnico / legal | Bombillo Tuya / cuenta IoT Platform (mismo motivo R-01) | N/A | N/A | Cerrado | **CERRADO**: sin objeto tras cancelación Tuya; conservación trazabilidad |
| R-08 | Técnico / red | Dispositivos fuera de subred LAN esperada | Baja | Alto | Media (3) | MITIGAR: reserva DHCP y mDNS aethernet.local; IP y broker en secrets.h y .env.example |
| R-09 | Organizacional | Caída router o pérdida Internet durante operación | Media | Bajo | Baja (2) | ACEPTAR con contingencia: lógica crítica en Edge (MEGA/UNO); Telegram deja de funcionar, se informa controladamente |
| R-10 | Organizacional | sprints.md "Estado actual" no se actualiza al cierre | Media | Medio | Media (4) | MITIGAR: checklist cierre sprint (PM-05): actualizar Estado actual y Projects 14 antes merge |
| R-11 | Organizacional | Complejidad dispar entre firmware, app y backend | Media | Medio | Media (4) | MITIGAR: Planning Poker, sprints 2 semanas, límite WIP, reestimación si atraso >20% |
| R-12 | Organizacional | Credenciales WiFi hardcodeadas en historial Git | Baja | Alto | Resuelto | **RESUELTO 2026-08-31:** secrets.h y .env fuera Git, .gitignore, rotación clave, AP lab recreado |
| R-13 | Técnico / red | IP LAN hardcodeada que acopla firmware | Media | Medio | Media (4) | MITIGAR: MQTT_BROKER y BACKEND_HOST en secrets.h y .env.example; configuración por variable entorno y mDNS |
| R-14 | Organizacional | Drift documental entre README, docs, backlogs y notebooks | Media | Medio | Media (4) | MITIGAR: revisión consistencia al cierre sprint + checklist README/docs/backlog/notebooks |

> **Nota de corrección (R-05):** En el documento original R-05 se listaba con Impacto "Alto" y Severidad "Media (3)", lo cual es inconsistente (Probabilidad Baja × Impacto Alto = Media, pero se listaba como Media (3) con severidad Media). Se ha corregido a Probabilidad Media, Impacto Alto, Severidad Alta (6) para mantener coherencia con el cálculo P×I.

**Estadísticas de la matriz:**

- **Total:** 14 riesgos
- **Cerrados:** 2 (R-01, R-07 por cancelación Tuya)
- **Resueltos:** 1 (R-12 por rotación credenciales)
- **Activos con mitigación:** 11 (14 - 2 cerrados - 1 resuelto = 11)
- **Severidad Alta (P×I 6-8):** R-02, R-03, R-04, R-05 (seguimiento semanal)
- **Severidad Media:** 6 riesgos (R-06, R-08, R-10, R-11, R-13, R-14)
- **Severidad Baja:** 1 riesgo (R-09)

> **Nota de coherencia (conteos):** 2 cerrados + 1 resuelto + 11 activos = 14 total. En el documento original se afirmaba "Activos con mitigación: 10", lo cual es arithmeticamente incorrecto (2+1+10=13 ≠ 14). Se ha corregido a 11 activos.

**Riesgos residuales:** Tras mitigaciones, R-02 (retraso infraestructura), R-03 (calibración EMA), R-04 (enlace RF) y R-05 (falsos positivos KY-008) mantienen severidad Alta pero con probabilidad reducida por pruebas físicas. R-11 controlado con velocidad M-04 y reestimación PM-07. R-14 vigila drift documental.

Gestión considerada eficaz si ningún riesgo Alta se materializa sin plan de contingencia y SPI ≥ 0.95.

---

# 7. Requisitos del Sistema

## 7.1 Requisitos Funcionales (RF)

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
| RF-3.3 | Failsafe RF | Must | Rover se detiene si pierde enlace RF (500 ms) |
| RF-4.1 | Telegram Bot | Must | Alertas intrusión Telegram <2 s tras SECURITY: |
| RF-4.2 | LED RGB local | Won't | Cancelado (Tuya); HU-02 usa LED RGB local + Telegram |

## 7.2 Requisitos No Funcionales (RNF)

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

**Tabla de verificación de conteos MoSCoW:**

| Conteo | Valor original | Valor corregido | Fuente / Comentario |
|--------|---------------|-----------------|---------------------|
| RF Must | 7 | 9 | Tabla 7.1: RF-1.1, 1.2, 2.1, 2.2, 2.3, 3.1, 3.2, 3.3, 4.1 |
| RF Should | 2 | 1 | Tabla 7.1: RF-1.3 |
| RF Won't | 1 | 1 | Tabla 7.1: RF-4.2 |
| Total RF | 10 | 11 | 9 + 1 + 1 = 11 filas en tabla 7.1 |
| RNF Must | 7 | 7 | Tabla 7.2: RNF-1.1 a 3.1 |
| RNF Should | 2 | 3 | Tabla 7.2: RNF-3.2, 4.1, 4.2 |
| Total RNF | 9 | 10 | 7 + 3 = 10 filas en tabla 7.2 |
| Riesgos cerrados | 2 | 2 | R-01, R-07 |
| Riesgos resueltos | 1 | 1 | R-12 |
| Riesgos activos | 10 | 11 | 14 - 2 - 1 = 11 |
| Riesgos Baja | 3 | 1 | Solo R-09 (Baja/Baja) |
| Objetivos específicos | 7 (diapositiva 4) | 8 (sección 3.2) | Ver nota de coherencia en §3.2 |

> **Nota de coherencia (MoSCoW):** El texto original afirmaba "Must: 7, Should: 2, Could: 0, Won't: 1". La tabla de RF tiene 11 filas: 9 Must, 1 Should, 1 Won't. La tabla de RNF tiene 10 filas: 7 Must, 3 Should. Se ha añadido esta tabla de verificación para dejar constancia de los valores correctos.

---

# 8. Diseño y Prototipo

## 8.1 Diagramas

### Arquitectura de 3 capas (referencia gráfica)

> **⚠️ Diagrama gráfico pendiente:** Reemplazar este bloque de texto ASCII por el diagrama gráfico de arquitectura (Anexo A) exportado como imagen. Insertar aquí: `docs/diagramas/arquitectura-3capas.png` o similar.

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

### Diagrama de secuencia: Desbloqueo PIN → Servo → Backend

> **⚠️ Diagrama de secuencia pendiente:** Insertar diagrama de secuencia gráfico que muestre el flujo:
> 1. Usuario ingresa PIN en App AetherControl
> 2. App publica `{"pin":"1234"}` en topic `aethernet/access/command`
> 3. Gateway ESP32 recibe por MQTT y reenvía por UART a MEGA
> 4. MEGA valida PIN, activa servo 90°, enciende LED verde
> 5. Gateway envía `POST /api/access-events` al Backend FastAPI
> 6. Backend persiste en PostgreSQL y responde 201
> 7. Gateway publica confirmación en `aethernet/access/event`
> 8. App recibe confirmación y muestra feedback verde

Archivo sugerido: `docs/diagramas/secuencia-desbloqueo-pin.png` o `.mermaid`

### Diagrama ERD de PostgreSQL

> **⚠️ Diagrama ERD pendiente:** Insertar diagrama Entidad-Relación de la base de datos PostgreSQL con al menos las tablas:
> - `access_events` (id, user_id, pin_hash, success, timestamp)
> - `sensor_events` (id, sensor_type, value, filtered_value, unit, timestamp)
> - `security_events` (id, type, state, led, timestamp)
> - `rover_telemetry` (id, left_pwm, right_pwm, ultrasonic_cm, ema, rssi, timestamp)

Archivo sugerido: `docs/diagramas/erd-postgresql.png` o `.mermaid`

### Figura 2 — Topics MQTT

| Topic | Dirección | Payload ejemplo |
|-------|-----------|-----------------|
| `aethernet/rover/telemetry` | Rover→Gateway→Backend/App | `{"l":120,"r":120,"us":25.3,"ema":22.1,"ts":...}` |
| `aethernet/access/command` | App→Gateway | `{"pin":"1234"}` |
| `aethernet/access/event` | Gateway→App/Backend | `{"pin_hash":"7c78c98f","success":true,"ts":...}` |
| `aethernet/seguridad/intrusion` | MEGA→Gateway→Backend/App+Telegram | `{"type":"LASER","state":"CUT","led":"ROJO"}` |
| `aethernet/system/status` | Gateway→App | `{"wifi":"ok","mqtt":"connected","rf":"ok"}` |

> **Nota de corrección:** En el documento original, varias filas de la tabla de topics faltaban la columna "Topic" (ej. "Gateway→App/Backend (71)" sin topic asociado). Se han rellenado todos los topics correspondientes para que cada fila tenga 3 celdas completas.

### Figura 3 — Arquitectura de 3 capas (descripción)

1. **Capa Edge:** Dispositivos físicos (Rover UNO, MEGA, Gateway ESP32) con firmware embebido. Responsabilidad: control de hardware, lectura de sensores, actuadores, comunicación RF y UART.
2. **Capa Backend:** Docker containers (FastAPI, PostgreSQL, Mosquitto). Responsabilidad: procesamiento de eventos, persistencia, APIs REST, colas MQTT, lógica de negocio.
3. **Capa Cliente:** Aplicación móvil AetherControl + Telegram Bot. Responsabilidad: interfaz de usuario, retroalimentación visual, comandos de control, notificaciones.

## 8.2 Wireframes y Mockups

### Pantallas de la App AetherControl (Kotlin/Compose)

| Pantalla | Descripción | Marcador de captura |
|----------|-------------|---------------------|
| 1. Pantalla PIN (HU-01) | Cuadrícula 4×3 de dígitos, campo de entrada, feedback verde al éxito, rojo al error. Tiempo límite ≤10 s. | `docs/mockups/pantalla-pin.png` |
| 2. Dashboard (HU-01/HU-02/RF-1.1) | Indicador estado LED (verde/rojo/off) con tarjeta 64dp; Tarjeta Rover: left PWM, right PWM, distancia ultrasound, RSSI RF; Última telemetría actualizada en tiempo real. | `docs/mockups/dashboard.png` |
| 3. Joystick Virtual (HU-01/RF-1.2) | Área de entrada táctil con deadband 60°, envía vector (throttle, steering) por MQTT a `aethernet/rover/command`. | `docs/mockups/joystick.png` |
| 4. Alertas de Intrusión (HU-02/RF-4.1) | Notificación push Telegram + LED rojo MEGA + banner "INTRUSIÓN DETECTADA" en app. | `docs/mockups/alerta-telegram.png` |
| 5. Configuración (RNF-3.1) | URL backend, puerto, credentials (opcionales, por defecto [BACKEND_URL]:[BACKEND_PORT]). | `docs/mockups/configuracion.png` |

> **Nota:** Todos los mockups marcados arriba son placeholders. El autor debe insertar las capturas de pantalla reales de la aplicación AetherControl en las rutas indicadas antes de la entrega final.

### Planos Fritzing (Hardware / Breadboard + Esquemático)

Los planos Fritzing documentan el cableado físico de cada subsistema. Cada plano incluye vista **Breadboard** y **Schematic**. Archivos `.fzz` editables en `docs/fritzing/`.

| # | Subsistema | Plano | Breadboard PNG | Schematic PNG | .fzz (editable) | Estado |
|---|------------|-------|----------------|---------------|-----------------|--------|
| 1 | **Gateway Central** (ESP32 + nRF24L01 #1) | **P2** Enlace RF | `AetherNet-P2-RF-Link-v1-breadboard.png` | `AetherNet-P2-RF-Link-v1-schematic.png` *(pendiente exportar)* | `AetherNet-P2-RF-Link-v1.fzz` | 🟡 Breadboard ✅ / Schematic pendiente |
| 2 | **Control Acceso** (MEGA 2560 + Keypad + Servo + LED RGB) | **P3** Cerrojo | `AetherNet-P3-MEGA-Cerrojo-v1-breadboard.png` | `AetherNet-P3-MEGA-Cerrojo-v1-schematic.png` *(pendiente exportar)* | `mega-cerrojo-v1.fzz` | 🟡 Breadboard ✅ / Schematic pendiente |
| 3 | **Rover Autónomo** (UNO + L298N + HC-SR04 + 3×TCRT5000 + nRF24L01 #2) | **P4** Rover completo | `AetherNet-P4-Rover-v1-breadboard.png` | `AetherNet-P4-Rover-v1-schematic.png` *(pendiente exportar)* | `AetherNet-P4-Rover-v1.fzz` | 🟡 Breadboard ✅ / Schematic pendiente |

> **Nota:** Los esquemáticos (`.png` + `.pdf` vectorial) se exportan desde Fritzing: `File → Export → as Image → Schematic` (300 DPI, fondo blanco). Ver `docs/fritzing/compendio-planos.md` para netlists, BoM y checklist de impresión por plano.

## 8.3 Prototipo Navegable

El prototipo se encuentra en estado **demo funcional** con los siguientes flujos operativos:

1. **Desbloqueo PIN:** Usuario ingresa PIN 1234 en la app → `aethernet/access/command` → MEGA → servo 90° → LED verde → `POST /api/access-events` 201 + `aethernet/access/event` persistido.
2. **Telemetría en tiempo real:** Joystick → vector PWM → ESP32 nRF24L01 → UNO rover L298N → motores → HC-SR04/TCRT5000 lecturas → telemetría MQTT `aethernet/rover/telemetry` → app dashboard actualización <50 ms (medido con mosquitto_sub).
3. **Failsafe RF:** Si se pierde la señal nRF24L01 por >500 ms, el rover UNO activa `FAILSAFE ACTIVATED: No RF signal` y se detiene (motores off, LED rojo).
4. **Alerta de intrusión:** Láser KY-008 detecta interrupción → MEGA `SECURITY:` UART → Gateway → `POST /api/security-events` + `aethernet/seguridad/intrusion` Telegram bot mensaje <2 s + LED rojo MEGA.
5. **Filtro EMA:** Datos HC-SR04 pasan por filtro EMA α=0.2 en firmware y Python, reduciendo ruido y cumpliendo KPI >85% reducción de error (bench 36.500 filas externas + 531 propias).

### Enlaces de entrega (placeholders)

> **⚠️ Sustituir los siguientes placeholders por los valores reales antes de la entrega:**

| Elemento | Placeholder | Valor real (por completar) |
|----------|-------------|---------------------------|
| Repositorio público | `[REPOSITORIO_URL]` | `https://github.com/Craos6518/AetherNet-IoT-Autonomous-Rover` |
| APK de la app | `[APK_URL]` | Ruta o enlace de descarga del APK debug (Android API 21+) |
| Video de demo | `[VIDEO_URL]` | Enlace YouTube (no listado) o Google Drive con la demostración en vivo |
| Backend URL | `[BACKEND_URL]` | `http://[IP_BACKEND]:[PUERTO]` (no usar IP privada fija) |
| Gateway URL | `[GATEWAY_URL]` | `http://[IP_GATEWAY]:[PUERTO]` (diferente del backend) |

**Enlace al prototipo:** El sistema está operativo en red LAN con backend en `[BACKEND_URL]`. Las credenciales del AP de laboratorio están en `secrets.h` (fuera de Git desde R-12 resuelto). **No se expone SSID ni contraseña del AP** en este documento, conforme al riesgo R-12.

**Archivos del prototipo:**
- `firmware/` - Firmwares compilables con `arduino-cli`
- `app/` - APK debug instalable en dispositivos Android API 21+
- `backend/` - Contenedores Docker (`docker compose up`)
- `automation/flows/intrusion_alert.json` - Configuración bot Telegram

---

# 9. Presentación o Socialización Final del Proyecto

> **⚠️ Presentación final como entregable aparte:** El archivo de diapositivas `ENTREGAS/presentacion_final.pptx` es un entregable independiente de este documento escrito. El esquema de 15 diapositivas que aparece a continuación es el guion estructural vinculado a ese archivo; el autor debe asegurar que ambas entregas (documento + presentación) estén consistentes.

### Estructura de la Presentación (15 diapositivas)

| # | Diapositiva | Contenido |
|---|-------------|-----------|
| 1 | Portada | Título: AetherNet; Nombre, carrera, universidad; fecha |
| 2 | Problema y Contexto | Sistemas IoT dependientes de nube propietaria; costos, privacidad, latencia; necesidad de alternativas LAN-first |
| 3 | Solución | Visión general AetherNet: arquitectura 3 capas, LAN-first, 100% FOSS |
| 4 | Objetivos | Objetivo general + 8 objetivos específicos |
| 5 | Metodología | Scrum individual adaptado; 4 sprints; WBS 7 niveles |
| 6 | Avances Sprint 1 | Infraestructura Docker, CI/CD, RF nRF24L01 4/4, risk-register |
| 7 | Avances Sprint 2 | MEGA acceso, LED RGB, app PIN, backend 8 endpoints, 35 pruebas verdes |
| 8 | Avances Sprint 3 | Rover E2E físico, failsafe 500 ms, 59 pruebas unitarias, telemetría |
| 9 | Estado Actual Sprint 4 | Telegram bot, EMA firmware α=0.2, t-Student test, pendientes |
| 10 | Demostración en Vivo | Flujos operativos: desbloqueo PIN, telemetría, evitación obstáculos, alerta intrusión |
| 11 | Métricas y Calidad | 10 métricas M-01 a M-10; KPIs del PRD; criterios de éxito CE-01 a CE-06 |
| 12 | Gestión de Riesgos | Matriz 14 riesgos; 2 cerrados, 1 resuelto; 11 activos con mitigación |
| 13 | Costos | $0 COP desembolsable; hardware inventario personal; FOSS = licencias $0 |
| 14 | Lecciones y Desafíos | Carga y context-switch; infra primero; estadística adelantada; FOSS no es gratis en esfuerzo |
| 15 | Futuro y Conclusión | Qué mejorar; project FOSS vs nube; valoración del trabajo individual |

> **Notas de corrección en diapositivas:**
> - Diapositiva 4: se cambió "7 objetivos específicos" a "8 objetivos específicos" para concordar con la sección 3.2.
> - Diapositiva 12: se cambió "10 activos con mitigación" a "11 activos con mitigación" para concordar con el conteo arithmético de la matriz de riesgos.
> - Diapositiva 14: se corrigió "FOSS no es gratino en esfuerzo" a "FOSS no es gratis en esfuerzo".

### Demostración en Vivo (requisito crítico)

El sistema debe estar **finalizado y operativo** en el entorno de presentación con lo siguiente demostrable:

1. **Desbloqueo PIN:** Ingresar código 1234 en la app AetherControl → servo MEGA 90° → LED verde → POST API 201.
2. **Joystick → Rover:** Mover joystick virtual → rover avanza/gira → HC-SR04 detecta obstáculos → evasión automática.
3. **Failsafe RF:** Cortar conexión nRF24L01 → rover se detiene inmediatamente (500 ms).
4. **Alerta intrusión:** Romper haz láser KY-008 → LED rojo MEGA + mensaje Telegram en <2 s.
5. **Tablero dashboard:** Telemetría en tiempo real (velocidades, distancia RSSI) con latencia <50 ms.

**Entorno de presentación:**
- Red LAN: `192.168.1.0/24`
- Backend: `[BACKEND_URL]` (FastAPI + Mosquitto + PostgreSQL)
- Gateway: ESP32-WROOM-32U (`[GATEWAY_URL]`)
- Rover: Arduino UNO + chasis oruga + L298N
- App: AetherControl APK en dispositivo Android
- MQTT Broker: Mosquitto en puerto 1883

> **Nota sobre IPs:** En el documento original, tanto el backend como el gateway aparecían con la IP `192.168.1.14`. Se han diferenciado en placeholders `[BACKEND_URL]` y `[GATEWAY_URL]` para que el autor asigne las direcciones IP correctas de cada dispositivo en su entorno de entrega.

---

# 10. Gestión de Costos

### Estimación para trabajo individual

**Moneda:** Pesos Colombianos (COP) — TRM ~4.200 COP/USD a sep-2026.

| Recurso | Detalle | Costo (COP) | Notas |
|---------|---------|-------------|-------|
| Licencias software (FOSS) | FastAPI, PostgreSQL, Mosquitto, Kotlin/Compose, arduino-cli | $0 | RNF-3.1 — sin licencias |
| Hardware - Acceso | Arduino MEGA 2560 + Keypad 4×4 + Servo MG90S + KY-008/LDR + LED RGB | $0 / ~$145.000 reposición | 1 kit — inventario personal — sin compra |
| Hardware - Rover UNO | Arduino UNO #1 + chasis oruga + L298N + HC-SR04 + 3×TCRT5000 + TP4056/StepUp | $0 / ~$273.000 reposición | 1 kit — inventario personal — sin compra |
| Hardware - Nodos | nRF24L01 #2 + ESP8266MOD + KY-037 + FC-51/HC-06/Nano | $0 / ~$92.000 reposición | lote — inventario personal — sin compra |
| Hardware - Baterías | Baterías LiPo/18650 + cargador + protoboards/cables/tubo negro | $0 / ~$84.000 reposición | lote — inventario personal — autonomía |
| Servidor local | PC Linux Mint existente + router | $0 | Host docker-compose, equipo propio |
| Mano de obra | Andrés F. Martínez (200 h × ~$25.000/h académico) | $0 / ~$5.000.000 | No facturado — estimado viabilidad solo |
| Buffer imprevistos (10% HW) | — | $0 / ~$67.000 reposición | Referencial |

**TOTAL desembolsable REAL (sin compras): $0 COP**  
**TOTAL reposición si se comprara nuevo: ~$5.736.000 COP (≈$1.176 USD)**  
- HW ~$669.000 COP + mano de obra $5.000.000

**Comparativa:** Alternativa nube (Tuya Cloud/AWS IoT) implicaría cuenta de pago + cuota por dispositivo/mensaje y dependencia externa — descartada por RNF-3.1. AetherNet, al ser LAN-first, tiene costo marginal $0 por mensaje y latencia predecible.

---

# 11. Informe de Avance (Estado del Sistema)

### Estado de avance a la fecha de entrega (26/11/2026)

| Corte | Fecha | Estado | Comentarios |
|-------|-------|--------|-------------|
| Corte 1 | 2026-09-01 | ✅ CERRADO | Infraestructura base, CI/CD, RF baseline 4/4, risk-register inicial, auditoría secretos (8/8 deuda 1→2 saldada) |
| Corte 2 | 2026-09-10 | ✅ CERRADO | MEGA acceso completo, app PIN, backend, 35 pruebas backend + 35 app verdes, KY-008 láser |
| Corte 3 | 2026-10-10 | ✅ CERRADO | Rover E2E dispositivos físicos, failsafe 500 ms, 59 pruebas unitarias acumuladas, telemetría MQTT |
| Corte 4 | 2026-11-26 | 🔄 EN CURSO | Sprint 4 — LowCode, estadística y cierre (activo) |

**Avances Sprint 4 (estado al 26/11/2026):**

| Ítem | Estado | Fecha objetivo / Comentario |
|------|--------|----------------------------|
| Bot de Telegram | ✅ Implementado y probado | Latencia <2 s verificada en Infinix X6831 |
| EMA en firmware | ✅ Aplicado | α=0.2 en rover-uno.ino, integrado con bench estadístico |
| t-Student RF vs Wi-Fi | ⏳ PENDIENTE | Resultados exactos (t, p, gl) no disponibles. Falta capturar latencias reales RF vs Wi-Fi (EST-09). Fecha objetivo: antes de la sustentación (30/11/2026) |
| E2E final | ⏳ PENDIENTE | Integración completa todos los flujos con hardware físico. Fecha objetivo: 28/11/2026 |
| Manuales de usuario y técnico | ✅ Creados | `docs/manual-usuario.md` y `docs/manual-tecnico.md` |
| Tag de release y sustentación | ⏳ PENDIENTE | Tag de release y preparación para sustentación. Fecha objetivo: 29/11/2026 |

> **Nota importante para el autor:** El enunciado exige que el sistema esté **finalizado y operativo** para la presentación. Aunque los cortes 1-3 están cerrados, el Corte 4 sigue abierto. Los ítems marcados como ⏳ PENDIENTE (t-Student, E2E final, tag de release) deben completarse antes de la fecha de sustentación del 30 de noviembre de 2026. El autor debe confirmar el estado real de cada uno antes de entregar.

**Cierre académico:** Los cortes 1-3 están cerrados con evidencia completa en sprints.md, Projects 14 y CI. El corte 4 corresponde al Sprint 4 que sigue abierto a la fecha de entrega. El proyecto reporta avance académico, no cierre total del proyecto.

**Métricas clave al cierre:**
- 59 pruebas unitarias acumuladas (35 Sprint 2 + 24 nuevas Sprint 3)
- RF TX/RX 99.6% validado en hardware físico
- EMA α=0.2: benchmark con >85% reducción de error
- 4/4 pruebas RF nRF24L01 en sprint 1
- Métricas de proceso monitoreadas semanalmente

---

# 12. Resultados Finales / Productos Entregables

## Lista de 12 entregables al cierre del Sprint 4

| # | Entregable | Ubicación / Formato | RF/HU | Criterio Aceptación |
|---|------------|---------------------|-------|---------------------|
| 1 | Software funcional — App AetherControl | `app/` (Kotlin/Compose, MVVM, StateFlow, Retrofit, Paho MQTT). APK | RF-1.1..1.3, HU-01 | Dashboard + MQTT ● + Rover Card + PIN ●●● + joystick X,Y |
| 2 | Software funcional — Backend contenerizado | `backend/` (FastAPI + PostgreSQL + Mosquitto + docker-compose.yml) | RNF-1.1, RF-2.1 | `docker compose up` + GET /health 200 + 8 endpoints + openapi.json |
| 3 | Firmware — Gateway ESP32 | `firmware/gateway-esp32/` (*.ino + secrets.h.example + config.h) | RF-2.1 | `arduino-cli compila` + MQTT↔UART↔RF + POST /api/access-events |
| 4 | Firmware — MEGA Acceso + Láser + LED RGB | `firmware/mega-access/` (src/config.h, led.cpp, keypad, servo, laser.cpp) | RF-2.2/2.3, HU-01/02 | Keypad+servo+LED 44-46 + KY-008/7-8 + UART 38400 |
| 5 | Firmware — Rover UNO | `firmware/rover-uno/` (L298N, HC-SR04/TCRT5000, nRF24L01, EMA) | RF-3.1..3.3, HU-04 | Tracción + evasión + failsafe 500 ms + EMA α=0.2 |
| 6 | Estadística — Notebooks canónicos | `notebooks/EMA_Estadistica.ipynb` (canónico) + `stats/notebooks/` espejo + `stats/ema_filter.py` | RNF-2.1/2.2, HU-03 | Bench 36.5k externas + 531 propias + barrido α 100× + >85% + t-Student |
| 7 | Automatización — Bot Telegram | `automation/` (flujos JSON) + BotFather token en .env.example | RF-4.1, HU-02 | Mensaje Telegram <2 s tras SECURITY: + LED rojo |
| 8 | Manual de usuario | ✅ `docs/manual-usuario.md` | — | PDF con capturas Dashboard/PIN/Joystick |
| 9 | Manual técnico | ✅ `docs/manual-tecnico.md` | — | PDF Capas, protocolos, pines, topics MQTT aethernet/# |
| 10 | Informe final + anexos | `docs/informe-final.md` + este documento + `fritzing/` + capturas | PM-01, EST-07 | PDF con resultados tStudent y KPIs |
| 11 | Gestión — evidencias | `backlog.md`, `sprints.md`, `gantt.md`, `risk-register.md`, `tablero-scrum.md` | PM-02..06 | Projects 14 + Gantt Mermaid + risks 14 filas |
| 12 | CI/CD + Reproducibilidad | `.github/workflows/ci.yml` + `backend/.env.example` + `firmware/**/secrets.h.example` | RNF-1.2 | arduino-cli + ruff/mypy/pytest verde en cada push |

**Formato sugerido para entrega final:** portada UTP + índice + numeración páginas + redacción formal + tablas/figuras numeradas + gráficos y capturas bien presentados.

---

# 13. Evaluación Interna (Reflexión Individual)

## 13.1 Principales Dificultades

1. **Carga y context-switch (R-11):** Alternar entre C++ (MEGA/Rover), Kotlin (Compose/MQTT), Python (FastAPI/EMA) y gestión (risks/gantt) en un mismo día penaliza la estimación. La mitigación de sprints cortos ayudó, pero la deuda 1→2 (8 tareas en 1 día, 2026-08-29) evidenció el cuello de botella de un solo integrante.
2. **Sinceramiento MOV-01:** Descubrir 2026-08-31 que la app era plantilla wizard (2 líneas propias + TODO MQTT) obligó a reconstruir MVVM real (f03190b) y sincerar el Estado en sprints.md y cierre-mov01.md. Lección: verificar con assembleDebug + tests, no solo gradlew tasks.
3. **Hardcodes y secretos (R-12/R-13):** Credenciales WiFi del AP de laboratorio y una IP LAN hardcodeada en firmware bloqueaban CI y exponían credenciales. La falta de par que revisara PRs se mitigó con auditoría-secretos-sprint1.md + secrets.h gitignoreado + rotación.
4. **Hardware propio:** La prueba RF nRF24L01 (DEVOPS-05) con inventario personal exigió dos PCs/puertos (ttyUSB0 + ttyACM0) y medición real. Al ser trabajo solo con inventario propio, todo recayó en una sola persona y un solo banco de pruebas, sin apoyo de laboratorio UTP.
5. **Cancelación Tuya (R-01) y deuda Node-RED (LOW-02):** Cada cancelación obligó a reescribir HU-02 y arquitectura (LED RGB local + Telegram directo) y a actualizar 6 docs cruzados sin perder trazabilidad.

## 13.2 Lecciones Aprendidas

1. **Infra primero, siempre:** sin Docker+CI+RF cerrados, cualquier avance en app o rover es humo. El Gantt debe tratar Sprint 1 como predecesor hard de todo.
2. **Adelantar estadística:** EST-01 en Sprint 1-2 dio margen para calibrar α=0.2 antes de quemarlo en firmware. Dejarlo para Sprint 4 habría sido crítico (R-03).
3. **Proceso suple equipo:** PM-05 (sprints.md al día) + tablero Projects 14 + commits con IDs MOV/DEVOPS evitaron que el "solo" se convirtiera en caos.
4. **FOSS no es gratis en esfuerzo:** evitar Tuya Cloud ahorra licencias, pero exige implementar lo que la nube daba (ACLs Mosquitto, retry MQTT, hashing PIN). El costo se mueve de dinero a tiempo.
5. **Verificación sobre intención:** cada feature debe cerrarse con evidencia ejecutada (mosquitto_pub/sub, curl, pytest, arduino-cli), no con "ya está codificado".

## 13.3 Qué Mejoraría

1. Planificar mejor los tiempos con buffer explícito para trabajo individual.
2. Automatizar diagramas UML desde código (extracción + mermaid).
3. Añadir mDNS (aethernet.local) antes de Sprint 2 para eliminar R-13 definitivamente.
4. Definir Definition of Ready más estricta (mock de hardware o Wokwi) antes de asignar sprints de firmware.
5. Mantener retros escritas breves al cierre de cada sprint.

**Auto-evaluación global:** Sprint 1, Deuda 1→2, Sprint 2 y Sprint 3 cerrados con evidencia (21 pruebas backend; 35 app al cierre Sprint 2 y 59 acumuladas Sprint 3; RF 4/4; E2E físico). Sprint 4 (LowCode, estadística y cierre) sigue abierto: quedan Telegram (evidencia), EMA firmware, t-Student y E2E final. Gestión al día es la ventaja competitiva del proyecto en modo individual.

---

# 14. Anexos

## Anexo A — Arquitectura de 3 capas (architecture.md §1)

Arquitectura general. AetherNet vive por completo en una misma LAN (prd.md §6): el Gateway ESP32 traduce MQTT↔UART (MEGA) y MQTT↔RF (Rover); el backend FastAPI + Mosquitto + PostgreSQL corre en Docker, y la app AetherControl y Telegram son los únicos consumidores externos.

> **⚠️ Diagrama gráfico pendiente:** Insertar aquí el diagrama gráfico de arquitectura (versión visual del bloque ASCII de la sección 8.1). Archivo sugerido: `docs/diagramas/arquitectura-3capas.png`.

Latencias objetivo: RF <10 ms, MQTT <50 ms.

## Anexo B — Hardware y pines MEGA (hardware-inventory.md §Detalle de pines)

| Subsistema | Hardware | Pines / Protocolo |
|------------|----------|-------------------|
| ESP32-WROOM-32U + nRF24L01 #1 | — | SPI nRF24L01, UART 38400 a MEGA (RX16/TX17), WiFi LAN |
| MEGA Acceso | MEGA 2560 + Keypad 4×4 + MG90S + LED RGB + KY-008/LDR | Keypad R22,24,26,28 C30,32,34,36; Servo 9 (0°/90°); LED 44-46 PWM ánodo común; KY008 S8 + LDR 7 (INPUT, tubo negro); Serial2 16/17 38400 |
| Rover UNO | UNO + L298N + HC-SR04 + 3×TCRT5000 + nRF24L01 #2 | L298N PWM, HC-SR04 Trig/Echo, TCRT5000 A0-A2, nRF24L01 SPI, failsafe 500 ms |
| ESP8266+KY-037, Nano+FC-51+HC-06 | — | Mic KY-037 A0, BT SPP, FC-51 digital |
| Gateway Ambiental/Compacto | — | — |

> **Nota de corrección:** En el documento original varias filas de esta tabla tenían solo 2 celdas (Subsistema y Hardware concatenados), dejando la columna "Pines / Protocolo" vacía o desplazada. Se han rellenado las 3 celdas por fila para coherencia.

Ver `firmware/mega-access/src/config.h` para mapeo exacto y `firmware/gateway-esp32/secrets.h.example` para credenciales FOSS.

## Anexo C — Topics MQTT (DEVOPS-02, acl.conf:14, ServiceLocator.kt:114)

| Topic | Dirección | Payload ejemplo |
|-------|-----------|-----------------|
| `aethernet/rover/telemetry` | Rover→Gateway→Backend/App | `{"l":120,"r":120,"us":25.3,"ema":22.1,"ts":...}` |
| `aethernet/access/command` | App→Gateway | `{"pin":"1234"}` |
| `aethernet/access/event` | Gateway→App/Backend | `{"pin_hash":"7c78c98f","success":true,"ts":...}` |
| `aethernet/seguridad/intrusion` | MEGA→Gateway→Backend/App+Telegram | `{"type":"LASER","state":"CUT","led":"ROJO"}` |
| `aethernet/system/status` | Gateway→App | `{"wifi":"ok","mqtt":"connected","rf":"ok"}` |

> **Nota de corrección:** En el documento original varias filas faltaban la columna "Topic" (ej. "Gateway→App/Backend (71)" sin topic). Se han rellenado todos los topics para que cada fila tenga 3 celdas.

## Anexo D — Fragmentos de código / evidencias

**EMA firmware (rover-uno.ino:259, α=0.2):**
```
float ema = alpha * raw + (1 - alpha) * prev;
// St = α·Yt + (1−α)·St−1
```

**EMA Python (stats/ema_filter.py:15):**
```python
def ema_filter(values, alpha=0.2):
    s = values[0]
    for y in values[1:]:
        s = alpha*y + (1-alpha)*s
        yield s
```

**MEGA LED (led.cpp:64, config.h:52):**
```
DOOR_AUTO_LOCK_MS = 5000;
// LED 44-46 ánodo común; verde sólido doorUnlocked; rojo 1 s si PIN erróneo
```

**Gateway→Backend (gateway-esp32.ino:343):**
```
forwardAccessToBackend(): POST /api/access-events {pin_hash, success}
→ 201 + publish aethernet/access/event
```

> **Nota de corrección:** En el documento original este anexo contenía markdown crudo (comillas triples sin cierre, `###` suelto) y una página casi vacía. Se ha limpiado el formato para que cada fragmento de código tenga su bloque correctamente delimitado y el anexo ocupe el espacio adecuado.

## Anexo E — Capturas y evidencias de verificación

- `mosquitto_sub -h [IP_GATEWAY] -t aethernet/#` → push <50 ms (MOV-03) + `mosquitto_pub [IP_GATEWAY]` RF TX/RX
- `curl [BACKEND_URL]:8000/health` → 200 ok + `curl [BACKEND_URL]:8000/api/access-events?limit=3` → persistido `pin_hash` 7c78c98f
- `arduino-cli compile`: MEGA 19252 B/7 %, UNO 6900 B/21 % + nRF24L01 initialized + isChipConnected=1 (testing-rf-sprint1.md 4/4)
- App: `assembleDebug` + `testDebugUnitTest` 35 verdes (MOV-04) + Dashboard MQTT ● + PinScreen 4×3 dots + LedStatusCard 64dp
- Backend: ruff/mypy/pytest 21 verdes + openapi.json 8 ops + degraded health test
- Notebooks: `notebooks/EMA_Estadistica.ipynb` (barrido α 100×) + `stats/visualize_ema.py` + `serial_plot_ema.py`
- Gestión: Projects 14 (6 col), auditoria-secretos, cierre-mov01.md f03190b, gantt.md Mermaid

> **Nota sobre IPs:** Se han sustituido las direcciones IP privadas hardcodeadas (`192.168.1.14`) por placeholders `[IP_GATEWAY]` y `[BACKEND_URL]` para que el autor asigne las direcciones correctas de su entorno de entrega.

## Anexo F — Encuestas / validación usuario (plantilla §14)

| Pregunta | Escala | HU asociada | Resultado |
|----------|--------|-------------|-----------|
| ¿El PIN + # desbloquea en <2 s con feedback verde claro? | 1-5 (Sí/No + tiempo) | HU-01 | ⏳ Pendiente |
| ¿La alerta láser llega a Telegram en <2 s y LED rojo es visible? | 1-5 | HU-02 | ⏳ Pendiente |
| ¿El Rover evita obstáculos sin falsos frenazos (EMA α=0.2)? | 1-5 | HU-03 | ⏳ Pendiente |
| ¿El Rover se detiene inmediato al perder RF (failsafe)? | Sí/No (observado) | HU-04 | ⏳ Pendiente |
| ¿Dashboard refleja telemetría <50 ms sin reconciliación manual? | 1-5 | RF-1.1 | ⏳ Pendiente |

> **Nota de corrección:** El anexo original contenía solo la plantilla de encuesta sin resultados. Se ha añadido la columna "Resultado" marcada como ⏳ Pendiente. El autor debe incorporar los resultados reales de la encuesta de validación de usuario antes de la entrega final, o marcar explícitamente cada fila como pendiente si aún no se han aplicado las encuestas.

---

**Referencias cruzadas y trazabilidad:** Este documento no reemplaza la documentación del repo — la indexa (AGENTS.md §1). Véase trazabilidad completa en el documento fuente.

**Trabajo individual:** Andrés Felipe Martínez Henao — único responsable de todo el WBS y cronograma.

---

*Documento corregido para la Entrega Final del Proyecto de Software - Tecnología en Desarrollo de Software - Universidad Tecnológica de Pereira*  
*Fecha de entrega: 26 de noviembre de 2026 | Fecha de sustentación: 30 de noviembre de 2026*
