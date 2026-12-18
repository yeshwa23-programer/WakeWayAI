# 🚀 WakeWay AI

[![JitPack](https://jitpack.io/v/yeshwa23-programer/WakeWayAI.svg)](https://jitpack.io/#yeshwa23-programer/WakeWayAI)

**WakeWay AI** is an intelligent travel companion and destination wake-up alert application for Android. Built to guide users during commute and travel, WakeWay AI offers AI-powered assistance, destination tracking with location-aware proximity alarms, nearby services exploration, multimodal transport search, multilingual support (English, Tamil, Tanglish), and robust safety tools.

---

## ✨ Features

- 🤖 **AI Assistant (Gemini Powered)**: Conversational travel AI for instant queries, route advice, and trip assistance.
- 🎤 **Voice Interaction**: Multilingual voice command recognition supporting English, Tamil, and Tanglish.
- 📍 **Destination & Proximity Wake-Up Alarm**: Set your destination and custom alert distance. Background service tracks location and alerts you before reaching your stop (so you never miss your destination while resting).
- 🗺️ **Interactive Maps**: Full-screen map visualization powered by MapLibre GL and OpenStreetMap.
- 🏬 **Nearby Places Explorer**: Search for hospitals, restaurants, ATMs, fuel stations, and rest stops using OpenStreetMap/Overpass API with optional Google Places integration.
- 🚌 **Transport Hub**: Quick access to buses, trains, cabs, and auto services with direct booking shortcuts.
- 🚨 **Safety Assistant**: Quick emergency contacts, live location sharing, and safety guidelines.
- 🔐 **Firebase Authentication**: Email/Password and Google Sign-In support with Cloud Firestore user profiles.
- 🌐 **Multilingual UI**: Seamless switching between English and Tamil (தமிழ்).

---

## 🛠️ Tech Stack & Architecture

- **Language**: Java 11 / Android SDK (minSdk 26, targetSdk 37)
- **UI Architecture**: Android XML Layouts, Material Design 3, Dark & Light Theme support
- **AI Integration**: Google Gemini AI REST API
- **Maps & Location**: MapLibre GL SDK, Google Play Services Fused Location Client, OpenStreetMap / Overpass API
- **Backend & Auth**: Firebase Auth, Google Sign-In, Firebase Cloud Firestore
- **Networking**: OkHttp 4
- **Background Tasks**: Foreground Services (`JourneyTrackingService`), Notification Manager

---

## 🚀 Getting Started & Setup

### Prerequisites

- Android Studio Ladybug | 2024.2.1 or newer
- JDK 11 or higher
- Android device or emulator running API 26 (Android 8.0) or higher

### Steps to Run

1. **Clone the Repository**
   ```bash
   git clone https://github.com/yeshwa23-programer/WakeWayAI.git
   cd WakeWayAI
   ```

2. **Open in Android Studio**
   Open Android Studio and choose **Open**, then select the `WakeWayAI` project directory.

3. **Configure API Keys**
   - **Google Gemini API Key**: Obtain a key from [Google AI Studio](https://aistudio.google.com/). Set `GEMINI_API_KEY` in `ChatActivity.java` or add it to your configuration.
   - **Firebase Setup**: Add your `google-services.json` to the `app/` folder.
   - **Google Places API Key** *(Optional)*: Set `GOOGLE_PLACES_API_KEY` in `NearbyActivity.java` or `strings.xml`.

4. **Build and Run**
   Sync Gradle project and click **Run** (`Shift + F10`) to deploy to your emulator or connected device.

---

## 📜 License

This project is licensed under the MIT License - see the LICENSE file for details.
