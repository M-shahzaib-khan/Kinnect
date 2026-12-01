# 🔗 Kinnect

A **social networking Android app** built in **Kotlin** with a **Firebase** backend. Kinnect brings together a Facebook/Instagram-style feed, stories, chat, friends and a marketplace in one app, with 23 fully designed screens.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSDK_24-3DDC84?logo=android&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth_%2B_Realtime_DB-FFCA28?logo=firebase&logoColor=black)
![Material](https://img.shields.io/badge/UI-Material_Design-757575)

## ✨ What's inside

### Firebase backend (live)
- **Authentication** — email/password sign-up and log-in with Firebase Auth, input validation, and a "recent login" quick-access card
- **User profiles** — stored in Firebase Realtime Database; edit your name, bio, website, phone, gender and birthday
- **Unique usernames** — enforced in the database via a dedicated `usernames` index and security rules
- **Online presence** — real-time online/offline status and last-seen, kept accurate with `onDisconnect` handlers and app-lifecycle tracking
- **Security rules** — signed-in users can read profiles, but only write their own (`database.rules.json`)

### App screens (23)
Splash · Log in · Sign up · Home feed with stories · Reaction picker · Comments (threaded replies) · Create post · Photo picker · Camera · Story editor (stickers, music, brightness) · Story viewer · Your story · Search (recent searches, filter chips) · Friends & requests · Profile · Edit profile · Other user's profile · Notifications · Menu · Chats · One-to-one chat · Voice call · Marketplace

> **Status:** authentication, profiles, usernames and presence are wired to Firebase. The feed, stories, chat, marketplace and similar screens are implemented as complete UI with sample content and are the next part to connect to the backend.

## 🏗️ Tech stack
- **Kotlin**, XML layouts, Material Components
- **Firebase Authentication** and **Realtime Database**
- Android Lifecycle (`ProcessLifecycleOwner`) for presence
- Gradle (Kotlin DSL) with version catalog
- **Espresso** instrumented tests for key navigation flows

## 📁 Structure
```
app/src/main/java/.../
├── Backend.kt        Firebase access, User model, session helpers
├── Presence.kt       Online / last-seen tracking
├── KinnectApp.kt     Application class
├── *Activity.kt      One activity per screen
└── TabBar.kt         Shared bottom tab bar
app/src/main/res/     Layouts, drawables, Figtree font, themes
database.rules.json   Realtime Database security rules
```

## 🛠️ Run it yourself
The Firebase config file is not committed, so you connect your own free Firebase project:

1. Create a project at the [Firebase console](https://console.firebase.google.com/).
2. Add an **Android app** with package name `com.teamkinnect.i230850_i230692` and download `google-services.json` into the `app/` folder.
3. Enable **Authentication → Email/Password**.
4. Create a **Realtime Database** and paste in the rules from `database.rules.json`.
5. Open the project in Android Studio and run the `app` configuration (or `./gradlew assembleDebug`).

**Requirements:** Android Studio, JDK 17+, an emulator or device on Android 7.0 (API 24) or newer.

## 👥 Team
Built as a two-person project:
- **Shahzaib Khan** — [@M-shahzaib-khan](https://github.com/M-shahzaib-khan)
- **Muhammad Umer Abbas** — [@aum1618](https://github.com/aum1618)
