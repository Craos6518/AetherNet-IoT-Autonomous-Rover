# Manual de Usuario — AetherControl

**AetherNet: Sistema IoT LAN-first para Control de Acceso y Rover Autónomo**
Universidad Tecnológica de Pereira — Proyecto Integrador de Software

---

## 1. Introducción

AetherControl es la aplicación móvil de AetherNet. Te permite:
- Desbloquear el cerrojo mediante PIN de 4 dígitos.
- Ver la telemetría del rover en tiempo real (distancia, motores, RSSI).
- Mover el rover con un joystick virtual.
- Recibir alertas de intrusión por Telegram.

Todo funciona en red local (LAN), sin servicios en la nube.

---

## 2. Requisitos previos

| Requisito | Detalle |
|-----------|---------|
| Dispositivo | Android API 21+ |
| App | `AetherControl.apk` (build debug) |
| Red | Conectado a la misma LAN que el backend (`192.168.1.0/24`) |
| Backend | `192.168.1.14:8000` (FastAPI + Mosquitto + PostgreSQL) |

> La AP de laboratorio es `FELIPE./2516f751` (credenciales en `secrets.h`, fuera de Git).

---

## 3. Pantalla PIN — Desbloqueo de acceso (HU-01)

1. Abre la app y ve a la pantalla **PIN**.
2. Ingresa un PIN de 4 dígitos en el teclado numérico 4×3.
3. Pulsa **#** para enviar.
4. Feedback:
   - ✅ Verde: PIN correcto → el servo del MEGA gira 90° y el cerrojo se abre.
   - ❌ Rojo: PIN incorrecto → acceso denegado.
5. Tiempo límite: el desbloqueo debe completarse en ≤10 s.
6. Seguridad: tras 5 intentos fallidos en 60 s, el sexto queda bloqueado.

---

## 4. Dashboard — Telemetría en tiempo real (RF-1.1)

Desde el dashboard puedes ver:
- **Estado del LED** (verde / rojo / apagado).
- **Rover:** PWM izquierdo, PWM derecho, distancia por ultrasonido, RSSI RF.
- **Última telemetría** actualizada automáticamente (<50 ms).

La telemetría llega por MQTT al topic `aethernet/rover/telemetry`.

---

## 5. Joystick virtual — Control del rover (RF-1.2)

1. Ve a la pantalla **Joystick**.
2. Arrastra el mando:
   - Arriba = avanza; abajo = retrocede.
   - Izquierda/derecha = gira.
3. Deadband de 60°: movimientos pequeños cerca del centro no envían comando (evita desplazamientos accidentales).
4. El comando se publica por MQTT a `aethernet/rover/command`.
5. El rover responde en <10 ms (RF nRF24L01).

---

## 6. Alertas de intrusión (HU-02 / RF-4.1)

Cuando el láser KY-008 detecta una interrupción:
- El MEGA enciende el **LED rojo**.
- El bot de Telegram envía un aviso en <2 s.
- La app muestra un banner **"INTRUSIÓN DETECTADA"**.

---

## 7. Configuración

Desde **Configuración** puedes ajustar:
- URL del backend (por defecto `192.168.1.14:8000`).
- Puerto MQTT (por defecto 1883).
- Credenciales (opcionales).

---

## 8. Solución de problemas comunes

| Síntoma | Posible causa | Qué hacer |
|---------|--------------|-----------|
| No conecta el dashboard | Backend caído o Wi-Fi distinto | Verifica `curl http://192.168.1.14:8000/health` y que estés en la misma LAN |
| El rover no responde al joystick | Enlace RF nRF24L01 perdido | El rover activa fail-safe tras 500 ms sin señal; restaura la conexión RF |
| PIN no se acepta | Más de 6 dígitos o caracteres no numéricos | Ingresa exactamente 4 dígitos |
| Alerta Telegram no llega | Sin Internet o bot caído | El LED rojo sigue funcionando localmente; verifica el bot |

---

## 9. Contacto y soporte

Responsable del proyecto: Andrés Felipe Martínez Henao  
Asesor: Valentina Martinez Zapata  
Universidad Tecnológica de Pereira

---

*Última actualización: 30 de noviembre de 2026*
