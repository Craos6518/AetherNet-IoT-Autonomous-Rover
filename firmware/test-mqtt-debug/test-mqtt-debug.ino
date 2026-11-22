/*
 * Minimal MQTT test for ESP32 - isolates PubSubClient callback issue
 */
#include <WiFi.h>
#include <PubSubClient.h>

#define WIFI_SSID "FELIPE."
#define WIFI_PASSWORD "2516f751"
#define MQTT_BROKER "192.168.1.14"
#define MQTT_PORT 1883
#define MQTT_CLIENT_ID "test-mqtt-debug"

WiFiClient wifiClient;
PubSubClient mqttClient(wifiClient);

void mqttCallback(char* topic, byte* payload, unsigned int length) {
    Serial.println(">>> CALLBACK FIRED <<<");
    String topicStr = String(topic);
    String payloadStr;
    payloadStr.reserve(length + 1);
    for (unsigned int i = 0; i < length; i++) payloadStr += (char)payload[i];
    Serial.printf("RX: %s -> %s\n", topicStr.c_str(), payloadStr.c_str());
}

void setup() {
    Serial.begin(115200);
    while (!Serial) delay(10);
    Serial.println("\n=== Minimal MQTT Test ===");

    WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
    Serial.print("WiFi connecting");
    while (WiFi.status() != WL_CONNECTED) {
        delay(500);
        Serial.print(".");
    }
    Serial.printf("\nWiFi connected: %s\n", WiFi.localIP().toString().c_str());

    mqttClient.setServer(MQTT_BROKER, MQTT_PORT);
    mqttClient.setCallback(mqttCallback);
    mqttClient.setBufferSize(1024);

    Serial.println("Attempting MQTT connect...");
    if (mqttClient.connect(MQTT_CLIENT_ID)) {
        Serial.println("MQTT connected");
        bool sub = mqttClient.subscribe("aethernet/rover/command");
        Serial.printf("Subscribed: %d\n", sub);
    } else {
        Serial.printf("MQTT connect failed: %d\n", mqttClient.state());
    }
}

void loop() {
    if (!mqttClient.connected()) {
        Serial.println("MQTT disconnected, reconnecting...");
        if (mqttClient.connect(MQTT_CLIENT_ID)) {
            mqttClient.subscribe("aethernet/rover/command");
        }
        delay(5000);
    } else {
        bool loopOk = mqttClient.loop();
        static unsigned long lastDbg = 0;
        if (millis() - lastDbg > 5000) {
            lastDbg = millis();
            Serial.printf("[DBG] loop()=%d connected=%d\n", loopOk, mqttClient.connected());
        }
    }
    delay(10);
}