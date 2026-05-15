# 🚲 Parisara-Cycle — Your Green Commuter Guide
### ನಿಮ್ಮ ಹಸಿರು ಪ್ರಯಾಣ ಮಾರ್ಗದರ್ಶಿ

> An Android application that promotes eco-friendly cycling by helping users track rides, report road hazards, find pit stops, and connect with fellow cyclists — all in one app.

---

## 📱 Screenshots

<p align="center">
  <img src="screenshots/home.png" width="200"/>
  <img src="screenshots/map.png" width="200"/>
  <img src="screenshots/ecostats.png" width="200"/>
</p>

<p align="center">
  <img src="screenshots/pitstop.png" width="200"/>
  <img src="screenshots/buddy.png" width="200"/>
</p>

## 🌟 Features

### 🗺️ Safe Route Map
- Real-time **live GPS location** tracking on Google Maps
- Community-reported **hazard markers** (Potholes, Dangerous Junctions, Blocked Roads)
- **Report Hazard** feature — help fellow cyclists stay safe
- **Upvote system** to confirm reported hazards
- Safe cycling route tips

### 🌱 Eco Stats
- Track **CO₂ saved** per ride (distance × 120g/km formula)
- View **monthly CO₂ savings** dashboard
- Track **total distance** cycled across all rides
- Motivational stats to encourage green commuting

### 🔧 Pit Stop Finder
- Discover nearby **cycle repair shops**
- Locate **water points** along your route
- Find **medical/first aid** stops
- Location-based filtering

### 👥 Buddy System
- Find **cyclists going the same route**
- Create and join **ride sessions**
- Ride together for safety
- Active session management

### 🌐 Multilingual Support
- Full **English** interface
- **ಕನ್ನಡ (Kannada)** language support throughout the app

---

## 🛠️ Tech Stack

| Technology | Usage |
|------------|-------|
| **Kotlin** | Primary programming language |
| **Jetpack Compose** | Modern declarative UI framework |
| **Google Maps SDK** | Interactive maps & live location |
| **Room Database** | Local data persistence |
| **Firebase** | Backend & cloud storage |
| **Android Navigation Component** | Screen navigation (NavGraph) |
| **Kotlin Coroutines + Flow** | Async data streams |
| **Material Design 3** | UI components & theming |
| **KSP** | Kotlin Symbol Processing for Room |

---

## 🏗️ Project Structure

```
Parisara-Cycle/
├── app/
│   └── src/main/
│       ├── java/com/mindmatrix/parisara_cycle/
│       │   ├── MainActivity.kt               # App entry point
│       │   ├── ParisaraApp.kt                # Application class
│       │   ├── navigation/
│       │   │   ├── NavGraph.kt               # Navigation routes
│       │   │   └── Screen.kt                 # Screen definitions
│       │   ├── ui/
│       │   │   ├── splash/SplashScreen.kt    # Splash screen
│       │   │   ├── home/HomeScreen.kt        # Dashboard with stats
│       │   │   ├── map/MapScreen.kt          # Google Maps + hazards
│       │   │   ├── ecostats/EcoStatsScreen.kt# CO₂ tracking
│       │   │   ├── pitstop/PitStopScreen.kt  # Nearby repair points
│       │   │   ├── buddy/BuddyScreen.kt      # Buddy ride system
│       │   │   └── theme/                    # Colors, Typography, Theme
│       │   └── data/
│       │       ├── db/
│       │       │   ├── AppDatabase.kt        # Room DB setup
│       │       │   ├── entities/Entities.kt  # Ride, Hazard, PitStop, BuddySession
│       │       │   └── dao/Daos.kt           # Database queries
│       │       └── repository/Repositories.kt# Data layer
│       ├── res/
│       │   ├── values/strings.xml            # App strings
│       │   ├── values/colors.xml             # Color palette
│       │   ├── values/values-kn.xml          # Kannada translations
│       │   └── mipmap/                       # App icons
│       └── AndroidManifest.xml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## 🗄️ Database Schema

The app uses **Room Database** with 4 entities:

| Entity | Description |
|--------|-------------|
| `Ride` | Records each cycle ride with distance & CO₂ saved |
| `Hazard` | Community-reported road hazards with GPS coordinates |
| `PitStop` | Nearby repair shops, water & medical points |
| `BuddySession` | Active ride-sharing sessions between cyclists |

---

## ⚙️ Setup & Installation

### Prerequisites
- Android Studio (Hedgehog or later)
- Android device / emulator with API level 21+
- Google Maps API Key
- Firebase project (optional for cloud features)

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/Parisara-Cycle.git
cd Parisara-Cycle
```

**2. Add Google Maps API Key**

Open `app/src/main/AndroidManifest.xml` and replace:
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_API_KEY_HERE"/>
```

**3. Add Firebase Configuration** *(if using Firebase)*
- Go to [Firebase Console](https://console.firebase.google.com)
- Download `google-services.json`
- Place it in the `/app` directory

**4. Build & Run**
- Connect your Android device via USB
- Enable **Developer Mode** on your phone
- Click ▶️ **Run** in Android Studio

---

## 📊 How CO₂ Calculation Works

```
CO₂ Saved (grams) = Distance (km) × 120g/km

120g/km = Average CO₂ emitted by a car per kilometre
```

Every kilometre you cycle instead of driving saves **120 grams** of CO₂ — the app tracks this monthly and cumulatively!

---

## 🗺️ Hazard Types Supported

| Emoji | Type | Color |
|-------|------|-------|
| 🕳️ | Pothole | Orange |
| ⚠️ | Dangerous Junction | Red |
| 🚧 | Path Blocked | Purple |

---

## 🚀 Future Enhancements

- [ ] Real-time ride route recording with GPS path drawing
- [ ] Leaderboard for top eco-friendly cyclists
- [ ] Push notifications for hazards on saved routes
- [ ] Integration with fitness trackers
- [ ] Community ride event scheduling
- [ ] Offline map support

---

## 👨‍💻 Developer

**Rahul U**
- 📧 Email: rahulpoojari120@gmail.com
- 🏫 Program: Android App Development Using Gen AI
- 🏢 Internship: MindMatrix

---

## 🤝 Acknowledgements

- [Google Maps Android SDK](https://developers.google.com/maps/documentation/android-sdk)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Room Persistence Library](https://developer.android.com/training/data-storage/room)
- [MindMatrix](https://mindmatrix.io) — for the internship program

---

## 📄 License

This project was developed as part of the **MindMatrix Internship Program**.

```
Copyright © 2026 Rahul U
All rights reserved.
```

---

<div align="center">

**🌿 Cycle More. Drive Less. Save the Planet. 🌍**

⭐ If you found this project helpful, give it a star on GitHub!

</div>
