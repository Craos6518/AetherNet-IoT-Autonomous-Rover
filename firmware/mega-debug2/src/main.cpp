#include <Arduino.h>
#include "config.h"
#include "led.h"
#include "door.h"
#include "keypad_control.h"
#include "laser.h"
#include "uart_protocol.h"

void setup() {
  Serial.begin(115200);
  Serial.println("DEBUG: setup start");

  Serial.println("DEBUG: before ledInit");
  ledInit();
  Serial.println("DEBUG: after ledInit");

  Serial.println("DEBUG: before doorInit");
  doorInit();
  Serial.println("DEBUG: after doorInit");

  Serial.println("DEBUG: before laserInit");
  laserInit();
  Serial.println("DEBUG: after laserInit");

  Serial.println("DEBUG: before uartInit");
  uartInit();
  Serial.println("DEBUG: after uartInit");

  Serial.println("DEBUG: before keypadInit");
  keypadInit();
  Serial.println("DEBUG: after keypadInit");

  Serial.println("DEBUG: setup complete");
}

void loop() {
  Serial.println("DEBUG: loop");
  delay(1000);
}