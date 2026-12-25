# LeakAlert – Smart Water Leak Detection

## 1. App Name
**LeakAlert – Smart Water Leak Detection** (`com.leakalert.app`, v1.1.0)

---

## 2. App Description
**LeakAlert** is an Android mobile application designed to monitor residential water systems, detect simulated water leaks across multiple building floors, visualize plumbing and sensor status on an interactive 2D blueprint, and control the main water supply valve. Built with a clean Material 3 interface supporting both Light Mode and Dark Mode, the application delivers real-time simulated telemetry, instant Android notifications, and persistent local leak history without requiring external cloud services or physical IoT hardware.

---

## 3. Key Features

### Multi-Floor & Rooftop Interactive 2D Blueprint
- **Clickable Floor Navigation**: Switch seamlessly between **Floor 1 (Basement)**, **Floor 2 (Hall & Kitchen)**, **Floor 3 (Bedrooms)**, and **Rooftop**, with live leak indicator dots on any floor experiencing an active alert.
- **Floor 1 – Basement**: Displays Basement Water Storage (with water-level visualization), Pump & Sump Zone, Basement Corridor, supply/heater pipes, and 2 leakage sensors.
- **Floor 2 – Hall & Kitchen**: Displays the Hall and Kitchen with cold and hot water pipe lines, Kitchen Sink Sensor, and Dishwasher Line Sensor.
- **Floor 3 – Bedrooms**: Displays the Main Bedroom, Main Bath, Guest Bedroom, and Guest Bath with connected plumbing lines and bathroom sensors.
- **Rooftop – Water Tank & Main Valve**: Displays the Main Water Tank, Supply Manifold, Tank Overflow Sensor, Main Manifold Sensor, and an **interactive Main Water Supply Valve**.
- **Interactive Sensor Inspection**: Tap any sensor node on the blueprint to view live moisture percentage, flow rate (L/min), battery level, and status, or to simulate/clear a leak and toggle sensor activity.

### Water Tank & Main Water Valve Control
- **Water Tank Monitoring**: Tracks moisture and flow telemetry at both the **Rooftop Main Water Tank** and **Basement Water Storage**.
- **Smart Main Valve Control**: Toggle the main water supply **ON/OFF** from the Home dashboard, the Rooftop blueprint valve, or Settings. Closing the valve stops animated pipe flow across all floors and updates sensor flow rates.
- **Automatic Leak Shutoff**: Configurable setting to automatically close the main water valve when a leak is detected.

### Leak Detection, Sensor Monitoring & Instant Alerts
- **Sensor Monitoring**: Dedicated Sensors screen with status filters (`All`, `Active`, `Inactive`, `Leak Detected`), moisture progress bars, and per-sensor test/activation controls across all 8 sensors.
- **Instant Android Notifications**: Triggers high-priority system notifications (`NotificationCompat` with runtime `POST_NOTIFICATIONS` support on Android 13+) when a simulated leak occurs or when testing alerts.
- **Leak History & Resolution**: Saves every leak event locally with affected room, sensor name, severity, peak moisture, auto-shutoff status, and timestamps. Supports filtering (`All`, `Active`, `Resolved`) and one-tap leak resolution.

### Dark Mode, Local Persistence & Simulation Lab
- **Dark Mode & Light Mode**: Persistent theme switch in Settings that updates all five screens (`Home`, `Blueprint`, `Sensors`, `Alerts`, `Settings`), navigation bars, cards, and the 2D blueprint canvas.
- **Local Data Persistence**: Stores sensor states, smart valve status, leak history, and user preferences locally in `SharedPreferences` (JSON) so all data survives app restarts.
- **Test & Simulation Controls**: Built-in buttons on Home and Settings to simulate random or room-specific leaks (Basement, Kitchen, Bath, Rooftop), send test notifications, resolve all leaks, or reset demo data.

> **Note:** All sensor readings and smart valve controls are software-simulated for demonstration and testing; no physical hardware sensors or motorized valves are connected.

---

## 4. Technology Stack / Technical Aspects
- **Language**: Kotlin (JVM 17)
- **UI Framework**: Jetpack Compose with Material 3 (`androidx.compose:compose-bom:2024.06.00`)
- **2D Graphics & Animation**: Jetpack Compose `Canvas`, `PathEffect` animated pipe flow, and `rememberInfiniteTransition` pulsing leak indicators
- **Architecture**: MVVM (`AndroidViewModel` + Kotlin `StateFlow` reactive state management)
- **Local Storage**: Android `SharedPreferences` with `org.json` serialization (`LeakAlertStorage`)
- **Notifications**: `NotificationCompat` / `NotificationManagerCompat` with high-importance `NotificationChannel`
- **Build & Compatibility**: Gradle 8.7, Android Gradle Plugin 8.5.2, `minSdk = 24` (Android 7.0+), `targetSdk = 34`, `compileSdk = 34`
- **Unit Testing**: JUnit 4 tests (`LeakAlertLogicTest`) covering multi-floor layout integrity, JSON serialization round-trips (including Dark Mode), and state count calculations

---

## 5. End User Benefits
- **Rapid Leak Awareness**: Instantly identifies which floor and room has a leak through system notifications, alert banners, and highlighted blueprint zones.
- **Proactive Damage Prevention**: One-tap main valve shutoff and optional auto-shutoff demonstrate how water damage can be minimized immediately upon leak detection.
- **Clear Spatial Visibility**: Floor-by-floor 2D blueprints make it easy to locate water tanks, pipes, valves, and individual sensors without guesswork.
- **Comfortable Viewing**: Full Light Mode and Dark Mode support ensures readability in any lighting condition.
- **Reliable Offline Access**: All alert logs, valve states, and preferences remain available locally even after closing or restarting the app.

---

## 6. Project Outcomes
- Delivered a complete, responsive native Android application (`LeakAlert-1.1.0.apk`) with 5 fully functional navigation screens (`Home`, `Blueprint`, `Sensors`, `Alerts`, `Settings`).
- Implemented an interactive 3-floor plus Rooftop 2D architectural blueprint with live pipe flow animation, water tank monitoring, and an interactive main water supply valve.
- Achieved verified unit test coverage for layout, persistence, and state logic alongside clean release APK builds (`assembleRelease` and `lintVitalRelease`).
