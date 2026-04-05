#include <ESP8266WiFi.h>         // Wi-Fi library for ESP8266
#include "DHT.h"                // DHT library
#include <FirebaseESP8266.h>    // Firebase library for ESP8266

// Wi-Fi credentials
#define WIFI_SSID "ssid"        //  Wi-Fi SSID
#define WIFI_PASSWORD "password"         //  Wi-Fi Password

// Firebase credentials
FirebaseESP8266 firebase("firebase_url"); // Firebase URL
bool firebaseConnected = false;

// Pins
int gas_analog_pin = A0;    // MQ2 analog pin
int gas_digital_pin = D1;   // MQ2 digital pin
int flame_pin = D2;         // Flame sensor pin
int DHT_pin = D3;           // DHT sensor pin

// LED and Buzzer Pins
int led_temp = D4;          // LED for temperature
int led_gas = D5;           // LED for gas detection
int led_fire = D6;          // LED for fire detection
int buzzer = D7;            // Buzzer

// DHT sensor type
#define DHTTYPE DHT11       // DHT11 sensor type
DHT dht(DHT_pin, DHTTYPE);  // DHT object

void setup() {
  Serial.begin(115200);

  // Pin configuration
  pinMode(gas_analog_pin, INPUT);
  pinMode(gas_digital_pin, INPUT);
  pinMode(flame_pin, INPUT);
  pinMode(led_temp, OUTPUT);
  pinMode(led_gas, OUTPUT);
  pinMode(led_fire, OUTPUT);
  pinMode(buzzer, OUTPUT);

  dht.begin(); // Initialize DHT sensor

  // Connect to Wi-Fi
  Serial.println("Connecting to Wi-Fi...");
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println("\nWi-Fi connected");

  // Set Firebase connection status
  firebaseConnected = true;

  // Initialize Firebase with sample data
  firebase.setString("FireAlarm/Status", "System Initialized");
  firebase.setBool("FireAlarm/Connected", firebaseConnected);
}

void loop() {
  // Analog gas reading
  float gasAnalogReading = analogRead(gas_analog_pin); // Read analog gas sensor
  String gasState = digitalRead(gas_digital_pin) == LOW ? "yes" : "no"; // Gas state

  // Flame reading
  int flameReading = digitalRead(flame_pin); // Read flame sensor
  String fireState = flameReading == LOW ? "yes" : "no"; // Fire state

  // Temperature reading
  float tempReading = dht.readTemperature(); // Read temperature

  // Reading problem check
  if (isnan(tempReading)) {
    Serial.println("Failed to read from DHT sensor!"); // Sensor error
    return;
  }

  // Display temperature
  Serial.print("Temperature: ");
  Serial.print(tempReading);
  Serial.println(" °C");

  // Display gas state
  Serial.print("Gas State: ");
  Serial.println(gasState);

  // Display fire state
  Serial.print("Fire State: ");
  Serial.println(fireState);

  // Firebase updates
  firebase.setFloat("sensors/temperature/value", tempReading);
  firebase.setString("sensors/gasstate/state", gasState);
  firebase.setString("sensors/fire/state", fireState);
  firebase.setFloat("sensors/gas/value", gasAnalogReading);

  // Check conditions and activate LEDs/Buzzer
  bool alert = false;

  if (tempReading > 27.0) {
    digitalWrite(led_temp, HIGH); // Turn on temperature LED
    alert = true;
  } else {
    digitalWrite(led_temp, LOW); // Turn off temperature LED
  }

  if (gasAnalogReading > 500.0 || gasState == "yes") {
    digitalWrite(led_gas, HIGH); // Turn on gas LED
    alert = true;
  } else {
    digitalWrite(led_gas, LOW); // Turn off gas LED
  }

  if (fireState == "yes") {
    digitalWrite(led_fire, HIGH); // Turn on fire LED
    alert = true;
  } else {
    digitalWrite(led_fire, LOW); // Turn off fire LED
  }

  // Activate buzzer if any alert
  if (alert) {
    digitalWrite(buzzer, HIGH);  // Turn the buzzer on
    delay(500);                   // Keep the buzzer on for 500 milliseconds
    digitalWrite(buzzer, LOW);   // Turn the buzzer off
    delay(500);  
  } else {
    digitalWrite(buzzer, LOW);
  }

}
