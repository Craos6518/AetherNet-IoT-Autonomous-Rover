# nRF24L01 - Diagrama de Condensadores Anti-Brownout

## Problema
El ESP32 se resetea (brownout) al transmitir por nRF24L01: pico de corriente TX ~75-115mA > regulador 3.3V onboard.

## Solución: Condensadores en VCC/GND del nRF24L01

### Esquema de conexión (ambos módulos: Gateway ESP32 + Rover UNO)

```
                    nRF24L01 MODULE
                    ┌─────────────┐
                    │             │
           VCC ────►│1  ▄▄▄▄▄▄▄  8│◄──── GND
                    │  █ nRF █   │
                    │  █ 24L01█  │
                    │  █      █  │
                    │  ▀▀▀▀▀▀▀   │
                    │             │
                    └─────────────┘
                          │
                    ┌─────┴─────┐
                    ▼           ▼
               ┌───────┐   ┌──────────┐
               │ 10µF  │   │ 100-470µF│
               │Ceram. │   │Electrol. │
               │ (cerca)│  │ (bulk)   │
               └───────┘   └──────────┘
                    │           │
                    └─────┬─────┘
                          ▼
                        GND
```

### Lista de materiales (por cada nRF24L01 - necesitas 2 sets)

| Componente | Valor | Tipo | Ubicación |
|------------|-------|------|-----------|
| C1 | **10µF** | Cerámico (0805/1206 o SMD) | **Lo más cerca posible** del pin VCC del nRF24 |
| C2 | **100µF a 470µF** | Electrolítico (baja ESR preferible) | Cerca del nRF24, polaridad correcta |

> **Nota:** Si no tienes 470µF, 100µF + 10µF cerámico suele ser suficiente. El cerámico responde rápido a picos; el electrolítico da reserva de energía.

---

## Pinout nRF24L01 (para referencia de cableado)

```
nRF24L01 (vista superior, pines hacia abajo)

  1  VCC  ◄── 3.3V ONLY (¡NO 5V!) ──► C1(10µF) + C2(100-470µF) a GND
  2  GND  ◄── GND común
  3  CE   ◄── GPIO (Gateway: 5, Rover: 4)
  4  CSN  ◄── GPIO (Gateway: 15, Rover: 10)
  5  SCK  ◄── SPI CLK  (Gateway: 18, Rover: 13)
  6  MOSI ◄── SPI MOSI (Gateway: 23, Rover: 11)
  7  MISO ◄── SPI MISO (Gateway: 19, Rover: 12)
  8  IRQ  ◄── No usado (opcional)
```

---

## Conexión por módulo

### 1. Gateway ESP32 (ttyUSB0)

| nRF24 Pin | ESP32 GPIO | Nota |
|-----------|------------|------|
| VCC | 3.3V (pin 3V3) | **+ C1 10µF cerámico + C2 100-470µF electrolítico a GND** |
| GND | GND | Común con ESP32 |
| CE | GPIO 5 | |
| CSN | GPIO 15 | **¡No GPIO 18! (colisiona con SCK)** |
| SCK | GPIO 18 | SPI hardware |
| MOSI | GPIO 23 | SPI hardware |
| MISO | GPIO 19 | SPI hardware |

**Ubicación capacitores:** Soldar C1 (10µF cerámico) **directamente en los pines VCC/GND** del módulo nRF24 (patas cortas). C2 electrolítico al lado, respetando polaridad (+ a VCC, - a GND).

---

### 2. Rover UNO (ttyACM0)

| nRF24 Pin | UNO Pin | Nota |
|-----------|---------|------|
| VCC | 3.3V (pin 3.3V) | **+ C1 10µF cerámico + C2 100-470µF electrolítico a GND** |
| GND | GND | Común con UNO |
| CE | D4 | |
| CSN | D10 | SS hardware |
| SCK | D13 | SPI hardware |
| MOSI | D11 | SPI hardware |
| MISO | D12 | SPI hardware |

**Importante UNO:** El pin 3.3V del UNO (regulador onboard) solo da ~50mA. **Si el Rover también tiene brownout al TX**, alimenta el nRF24 del Rover desde una fuente 3.3V externa (ej. AMS1117-3.3 desde 5V/VIN) o desde el step-up 5V con regulador dedicado.

---

## Verificación rápida

Después de instalar:

```bash
# 1. Subir firmware gateway
pio run -d firmware/gateway-esp32 -t upload --upload-port /dev/ttyUSB0

# 2. Subir firmware rover
pio run -d firmware/rover-uno -t upload --upload-port /dev/ttyACM0

# 3. Monitor gateway - NO debe resetearse al enviar comando
python3 -c "
import serial, subprocess, time
ser = serial.Serial('/dev/ttyUSB0', 115200, timeout=1)
time.sleep(5)
subprocess.run(['docker','exec','aethernet-mosquitto','mosquitto_pub','-h','localhost','-t','aethernet/rover/command','-m','{\"left_pwm\":100,\"right_pwm\":100,\"mode\":1}'])
time.sleep(3)
for _ in range(40):
    l = ser.readline()
    if l: print(l.decode().strip())
"

# 4. Verificar en rover que sale de FAIL-SAFE
python3 -c "
import serial, time
ser = serial.Serial('/dev/ttyACM0', 115200, timeout=1)
time.sleep(3)
for _ in range(40):
    l = ser.readline()
    if l: print(l.decode().strip())
"
```

**Éxito =** Gateway imprime `RF TX: L=100 R=100 mode=1` **sin reset**, y Rover imprime `RF RX: L=100 R=100 mode=1` + **NO** `FAIL-SAFE ACTIVATED`.

---

## Alternativa si no tienes capacitores ahora

Puente temporal (solo test, no producción):
- Alimentar nRF24 del Gateway desde **fuente de laboratorio 3.3V 500mA+** en vez del pin 3.3V del ESP32
- Común GND entre fuente, ESP32 y nRF24