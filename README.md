# Pulse Fit ⚡ — Premium Jetpack Compose Fitness Tracker App

Pulse Fit is a production-ready, feature-rich Android Fitness Tracker application built using **Kotlin**, **Jetpack Compose (Material 3)**, and **Clean Architecture + MVVM**. It features real-time sensor tracking, background execution, custom graphics, and beautiful modern animations.

---

## ✨ Features

### 1. Real-Time Telemetry & Sensors
*   **Step Counter**: Tracks footsteps using hardware step sensors.
*   **Fallback Sensor Simulator**: Automatically detects if hardware step sensors are absent (e.g., in emulators) and generates simulated footsteps so you can test features smoothly.
*   **Live Metrics**: Computes distance traveled (in kilometers/miles) and active calories burned based on activity profiles.

### 2. Foreground Tracking Service
*   **Background Updates**: Includes a persistent Android Foreground Service ([TrackingService](file:///app/src/main/java/com/example/fitnesstrackerapp/data/service/TrackingService.kt)) that continues updating steps, time, and distance even if the app is minimized or the screen is off.
*   **System Notification**: Shows real-time metrics inside a custom system notification banner with fast control hooks.

### 3. Rich Interactive Visualizations (No Third-Party Bloat)
*   **Animated Line Chart**: A custom-drawn Compose `Canvas` line chart showing daily step trends over the week/month.
*   **Animated Bar Chart**: A custom `Canvas` bar chart illustrating daily calorie burn statistics.
*   **Animated Fitness Rings**: Dynamic gradient progress rings that expand and fill as daily step/water goals are reached.

### 4. Streak Tracking & Achievements
*   **Confetti Emitter**: Renders a performance-optimized coroutine particle-based celebration when entering the achievements page.
*   **Milestone Badges**: Award system (e.g., "First Steps", "5K Achiever", "Hydration Hero") with glowing neon card designs.

### 5. Hydration & Profile Settings
*   **Hydration Tracker**: Easy tracking of daily water intake (quick 250ml/500ml logging).
*   **BMI Calculator**: Live Body Mass Index calculator with a custom visual slider indicator.
*   **Flexible Unit Selector**: Seamless conversion between Metric (cm, kg, km) and Imperial (in, lbs, miles) units.
*   **Mock Exporter**: Generates textual workout summaries that can be copied directly to the clipboard.

---

## 🎨 Theme & UI Style

Pulse Fit features a responsive, dynamic design that works seamlessly in light and dark modes:
*   **Vibrant Dark Mode**: Deep slate background (`#0F172A`) paired with glowing Electric Cyan and Neon Green accents for high readability at night.
*   **Premium Light Mode**: Elegant soft teal (`#0F766E`) accents over clean white cards and light-gray backdrops (`#F8FAFC`).
*   **Glassmorphic Accents**: Beautiful translucent cards with frosted borders (`GlassCard`) providing depth.

---

## 🏗️ Architecture & Packages

This project adheres strictly to **Clean Architecture** guidelines, splitting tasks into decoupled layers:

```
com.example.fitnesstrackerapp
├── FitnessApp.kt (Application Startup / Hilt Init)
├── MainActivity.kt (Compose Navigation Host & Scaffolds)
│
├── di/
│   └── AppModule.kt (Dagger Hilt Modules for DB & Repositories)
│
├── domain/
│   ├── model/         # Business domain entities (UserProfile, DailyActivity, etc.)
│   └── repository/    # Core interface declarations
│
├── data/
│   ├── local/         # Room Database configuration, Entities, and DAOs
│   ├── preferences/   # Preferences DataStore caching
│   ├── repository/    # Concrete Repository Implementations
│   └── service/       # Sensor managers & Foreground Tracking Service
│
└── presentation/
    ├── navigation/    # Compose Navigation setup
    ├── components/    # Reusable custom canvas charts, rings, and confetti views
    ├── viewmodel/     # ViewModels handling state flows
    └── screens/       # Theme-aware Jetpack Compose UI Screens
```

---

## 🛠️ Technical Stack & Libraries

*   **Kotlin**: Modern, safe language for Android.
*   **Jetpack Compose**: Declarative UI engine (Material 3).
*   **Dagger Hilt**: Standard dependency injection solution.
*   **Room DB**: SQLite ORM caching layer.
*   **Preferences DataStore**: Modern replacement for SharedPreferences.
*   **Coroutines & Kotlin Flow**: Declarative, asynchronous streams.
*   **Compose Navigation**: Type-safe navigation mapping.

---

## 🚀 Getting Started

### Prerequisites
*   **Android Studio Jellyfish+** or newer
*   **Android SDK 24+** (Min SDK target)
*   **JDK 17** configured in build tools

### Installation
1.  Clone this repository:
    ```bash
    git clone https://github.com/Gowthami1214/FitnessTrackerApp.git
    cd FitnessTrackerApp
    ```
2.  Open the project in Android Studio.
3.  Let Gradle sync complete.
4.  Run the application on a physical device or emulator.

### Gradle Check Compilation
To run compilation checks locally using Gradle offline cache, execute:
```bash
.\gradlew compileDebugKotlin --offline
```
