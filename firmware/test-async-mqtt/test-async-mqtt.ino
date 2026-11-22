/*
 * Minimal AsyncMqttClient test for ESP32
 */
#include <WiFi.h>
#include <AsyncMqttClient.h>

#define WIFI_SSID "FELIPE."
#define WIFI_PASSWORD "2516f751"
#define MQTT_BROKER "192.168.1.14"
#define MQTT_PORT 1883
#define MQTT_CLIENT_ID "test-async-mqtt"

AsyncMqttClient mqttClient;

void onMqttConnect(bool sessionPresent) {
    Serial.println(">>> MQTT CONNECTED <<<");
    Serial.printf("Session present: %d\n", sessionPresent);
    uint16_t packetIdSub = mqttClient.subscribe("aethernet/rover/command", 1);
    Serial.printf("Subscribed, packetId: %d\n", packetIdSub);
}

void onMqttDisconnect(AsyncMqttClientDisconnectReason reason) {
    Serial.printf(">>> MQTT DISCONNECTED: reason=%d <<<\n", reason);
}

void onMqttMessage(char* topic, char* payload, AsyncMqttClientMessageProperties properties, size_t len, size_t index, size_t total) {
    Serial.println(">>> ASYNC MQTT MESSAGE <<<");
    String topicStr = String(topic);
    String payloadStr = String(payload).substring(0, len);
    Serial.printf("RX: %s -> %s\n", topicStr.c_str(), payloadStr.c_str());
}

void onMqttSubscribe(uint16_t packetId, uint8_t qos) {
    Serial.printf("Subscribed ACK: packetId=%d qos=%d\n", packetId, qos);
}

void setup() {
    Serial.begin(115200);
    while (!Serial) delay(10);
    Serial.println("\n=== AsyncMqttClient Test ===");

    WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
    Serial.print("WiFi connecting");
    while (WiFi.status() != WL_CONNECTED) {
        delay(500);
        Serial.print(".");
    }
    Serial.printf("\nWiFi connected: %s\n", WiFi.localIP().toString().c_str());

    mqttClient.setClientId(MQTT_CLIENT_ID);
    mqttClient.setServer(MQTT_BROKER, MQTT_PORT);
    mqttClient.onConnect(onMqttConnect);
    mqttClient.onDisconnect(onMqttDisconnect);
    mqttClient.onMessage(onMqttMessage);
    mqttClient.onSubscribe(onMqttSubscribe);
    mqttClient.setCleanSession(true);
    mqttClient.setKeepAlive(15).setWill("aethernet/system/status", 1, true, "offline");

    Serial.println("Connecting to MQTT...");
    mqttClient.connect();
}

void loop() {
    static unsigned long lastDbg = 0;
    if (millis() - lastDbg > 5000) {
        lastDbg = millis();
        Serial.printf("[DBG] MQTT connected: %d\n", mqttClient.connected());
    }
    delay(10);
}