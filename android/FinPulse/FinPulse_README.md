# FinPulse — Native Android App (Kotlin + Jetpack Compose)

Material 3 personal banking & spending analytics Android application built with **Kotlin** and **Jetpack Compose**.

## Screens
- **Home:** Total balance gradient card, quick actions (`Send`, `Add`, `Swap`, `More`), recent transactions list.
- **Analytics:** Custom Compose `Canvas` donut chart + category progress bars.
- **Cards:** Virtual card view with working `Online Payments`, `NFC Contactless`, and `Freeze / Unfreeze Card` toggles.
- **Profile:** Account overview.

## Build APK
Open in **Android Studio** (JDK 17, Android SDK 34) and run:
```bash
./gradlew assembleDebug
```
