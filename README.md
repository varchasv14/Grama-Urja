# Grama-Urja — Android Studio Setup Guide

## Prerequisites
- Android Studio Ladybug (2024.2+) or newer
- JDK 17+
- Android device or emulator (API 26+)
- A Firebase project

---

## Step 1 — Open the Project
1. Launch Android Studio
2. Click **File → Open**
3. Select the `GramaUrja` folder
4. Wait for Gradle sync to complete

---

## Step 2 — Firebase Setup
1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Create a new project (e.g. "grama-urja")
3. Click **Add App → Android**
4. Package name: `com.gramaUrja`
5. Download `google-services.json`
6. **Replace** `app/google-services.json` with your downloaded file

---

## Step 3 — Enable Firebase Services
In Firebase Console:

### Authentication
- Go to **Authentication → Sign-in method**
- Enable **Google**
- Set your support email

### Firestore
- Go to **Firestore Database → Create database**
- Start in **test mode** (for development)
- Choose a region close to you (e.g. `asia-south1` for India)

### Cloud Messaging (optional, for push notifications)
- Already enabled by default in new projects

---

## Step 4 — Add Web Client ID
1. In Firebase Console → **Project Settings → General**
2. Scroll to **Your apps** → find the **Web client (auto created)**
3. Copy the **Client ID** (ends with `.apps.googleusercontent.com`)
4. Open `app/src/main/res/values/strings.xml`
5. Replace `YOUR_WEB_CLIENT_ID_HERE` with your Client ID

---

## Step 5 — Run the App
1. Connect your Android device (enable USB debugging) or start an emulator
2. Click the **Run** button (▶) in Android Studio
3. Select your device
4. The app will build and launch

---

## Project Structure
```
GramaUrja/
├── app/
│   ├── src/main/java/com/gramaUrja/
│   │   ├── data/
│   │   │   ├── Zone.kt              # Data models + crop data
│   │   │   ├── ZoneRepository.kt    # Firestore operations
│   │   │   └── FirebaseModule.kt    # Hilt DI bindings
│   │   ├── ui/
│   │   │   ├── screens/
│   │   │   │   ├── LoginScreen.kt   # Google Sign-In
│   │   │   │   ├── HomeScreen.kt    # Power status + toggle
│   │   │   │   ├── PumpTimerScreen.kt # Crop timer calculator
│   │   │   │   ├── ZonesMapScreen.kt  # All zones overview
│   │   │   │   └── ProfileScreen.kt   # User profile
│   │   │   └── theme/Theme.kt       # Material 3 color scheme
│   │   ├── viewmodel/
│   │   │   └── MainViewModel.kt     # State management
│   │   ├── GramaUrjaApp.kt          # Hilt Application
│   │   ├── MainActivity.kt          # Nav host + bottom nav
│   │   └── GramaUrjaMessagingService.kt # FCM push notifications
│   ├── google-services.json         # ← REPLACE WITH YOUR FILE
│   └── build.gradle.kts
└── gradle/libs.versions.toml        # All dependency versions
```

---

## Key Features
| Feature | Implementation |
|---|---|
| Real-time sync | Firestore `addSnapshotListener` (< 2 sec) |
| Freshness display | Computed from `updatedAt` timestamp |
| Google Sign-In | Firebase Auth + Play Services |
| Pump Timer | Crop × Acres lookup table with countdown |
| Push Notifications | Firebase Cloud Messaging (FCM) |
| Offline-first UI | Firestore local cache |
| High-contrast UI | Material 3 + Green/Red status colors |

---

## Firestore Security Rules (paste in Firebase Console)
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /zones/{zoneId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```
