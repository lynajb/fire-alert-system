# Fire Alert System 🔥

A smart IoT fire and gas detection system built with NodeMCU ESP8266 and an Android mobile app. The system monitors temperature, gas levels, and flame presence in real time, sends alerts via Firebase, and notifies the user through the app with options to call emergency services directly.

> 📱 **Live demo:** [Watch the system in action on LinkedIn](https://www.linkedin.com/posts/linajbara_iot-mobileappdevelopment-firealertsystem-ugcPost-7276243301849042944-IwD8)

---

## System Architecture

```
[ESP8266 + Sensors] ──Firebase Realtime DB──▶ [Android App]
        │
   DHT11 / MQ-2 / Flame sensor / LEDs / Buzzer
```

---

## Features

- 🌡️ Real-time temperature monitoring via DHT11
- 💨 Gas/smoke detection via MQ-2 (analog + digital)
- 🔥 Flame detection via LM393 flame sensor
- 🔔 Buzzer and LED alerts triggered on threshold breach
- ☁️ Firebase Realtime Database for cloud data sync
- 📱 Android app showing live sensor data with emergency call option

---

## Project Structure

```
fire-alert-system/
├── arduino/
│   └── FireAlertSystemFinal.ino   # ESP8266 firmware
├── android-app/                   # Android Studio project
└── demo/
    ├── flame_smoke_nodemcu_scheme.png   # Full wiring diagram
    ├── final_circuit_proteus.png        # Proteus simulation screenshot
    ├── FireAlertSystem.pdsprj           # Proteus simulation file
    ├── DHT11 cablage.png                # DHT11 wiring
    ├── mq2 cablage .png                 # MQ-2 wiring
    └── USER_INTERFACE.jpg               # App screenshot
```

---

## Hardware

**Board:** NodeMCU ESP8266

| Component | Pin | Role |
|-----------|-----|------|
| DHT11 | D3 | Temperature & humidity |
| MQ-2 (analog) | A0 | Gas concentration level |
| MQ-2 (digital) | D1 | Gas threshold detection |
| Flame sensor (LM393) | D2 | Fire detection |
| LED (temperature) | D4 | Visual alert |
| LED (gas) | D5 | Visual alert |
| LED (fire) | D6 | Visual alert |
| Buzzer | D7 | Audio alert |

### Circuit Diagram

![Wiring Diagram](demo/flame_smoke_nodemcu_scheme.png)

### Proteus Simulation

![Proteus Circuit](demo/final_circuit_proteus.png)

---

## Alert Logic

| Condition | Trigger |
|-----------|---------|
| Temperature > 27°C | Temperature LED + Buzzer |
| Gas analog > 500 or digital LOW | Gas LED + Buzzer |
| Flame sensor LOW | Fire LED + Buzzer |

---

## Mobile App

Built with Android Studio (Java). Connects to Firebase Realtime Database to display live sensor readings and send push alerts when thresholds are exceeded.

![App Interface](demo/USER_INTERFACE.jpg)

---

## Setup

### ESP8266 Firmware
1. Open `arduino/FireAlertSystemFinal.ino` in Arduino IDE
2. Install libraries: `ESP8266WiFi`, `DHT`, `FirebaseESP8266`
3. Replace WiFi credentials and Firebase URL with your own
4. Flash to NodeMCU ESP8266

### Android App
1. Open `android-app/` in Android Studio
2. Connect your Firebase project via `google-services.json`
3. Build and run on your device

---

## Built With

![ESP8266](https://img.shields.io/badge/Board-ESP8266-blue)
![Firebase](https://img.shields.io/badge/Cloud-Firebase-orange)
![Android](https://img.shields.io/badge/Mobile-Android%20Studio-green)
![Proteus](https://img.shields.io/badge/Simulation-Proteus-red)

---

## Author

**Lina Jbara** — IoT & AI Engineering Student, ISSAT Mahdia
