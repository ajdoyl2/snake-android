# Snake

Classic Snake for Android 8.0+ (API 26), targeting Android 15 (API 35).

Kotlin · Jetpack Compose · Material 3 · DataStore high scores.

## Features

- Swipe on the board **or** on-screen D-pad
- Score, best score (persisted), and length
- Speed ramps up as you eat
- Pause / resume (auto-pauses when the app backgrounds)
- Game over + play again
- Dark arcade aesthetic

## Requirements

- JDK 17+ (project uses 17 bytecode; JDK 21 works)
- Android SDK 35 + Build-Tools 35.0.0
- Android Studio Ladybug+ **or** command-line Gradle

## Build

```bash
export JAVA_HOME=$(/usr/libexec/java_home 2>/dev/null || echo /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home)
export ANDROID_HOME=${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}

# Debug APK
./gradlew :app:assembleDebug

# Release APK (unsigned / debug-signed via default)
./gradlew :app:assembleRelease

# Unit tests
./gradlew :app:testDebugUnitTest
```

APK output:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk` (or signed if you configure signing)

## Install on a device / emulator

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Open in Android Studio

File → Open → this folder. Let AGP sync, then Run.

## Project layout

```
app/src/main/java/com/ajdoyle/snake/
  MainActivity.kt
  SnakeViewModel.kt
  game/SnakeEngine.kt      # pure game logic
  data/HighScoreStore.kt   # DataStore
  ui/SnakeScreen.kt        # Compose UI + canvas
  ui/theme/Theme.kt
```

## Controls

| Input | Action |
|---|---|
| Swipe on board | Change direction |
| D-pad buttons | Change direction |
| Play / Pause | Toggle running |
| Refresh | New game |

Opposite-direction turns are ignored so you can't fold into yourself in one tick.
