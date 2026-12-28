BADBOY FIGHT EDITION — starter Android project

Requirements:
- Android Studio (recommended) with Android SDK 35
- JDK 17
- Android 8.0+ (targetSdk 35; designed for Android 16)

Build:
1. Unzip the project.
2. Open the folder in Android Studio.
3. Allow Gradle sync.
4. Connect your Android phone with USB debugging enabled, or use Build > Build Bundle(s) / APK(s) > Build APK(s).
5. The APK will be under app/build/outputs/apk/debug/.

What this starter does:
- Requests microphone permission.
- Captures microphone input locally.
- Exposes device-supported BassBoost, Equalizer preset, and LoudnessEnhancer controls.
- A wired 3.5mm headset can be used as the phone's audio input/output if the phone/headset supports a mic.

Limitations:
- This starter does not yet record WAV files or implement echo processing.
- Android normally does not allow a regular third-party app to replace/inject processed microphone audio into another app such as Likee Live. Therefore Likee Live effects are NOT guaranteed and this project must not be advertised as working inside Likee.
- Audio effects depend on device audio hardware/driver support.
