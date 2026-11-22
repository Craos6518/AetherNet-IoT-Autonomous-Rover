#include <Arduino.h>

void setup() {
  Serial.begin(115200);
  Serial.println("DEBUG: setup start");
  delay(100);
  Serial.println("DEBUG: setup end");
}

void loop() {
  Serial.println("DEBUG: loop");
  delay(1000);
}
