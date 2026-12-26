# NordicMart — Native Android App (Kotlin + Jetpack Compose)

Express grocery delivery & live courier tracking Android application built with **Kotlin** and **Jetpack Compose**.

## Screens
- **Catalog Feed:** Delivery header, promo banner (`NORDIC20`), category filter chips, product grid with quick-add cart buttons.
- **Product Detail:** Full description, interactive quantity stepper, `Add to Cart` action.
- **Live Order Tracking:** Custom Compose `Canvas` courier route map, progress bar, and ETA card.
- **Bag / Checkout:** Order summary & instant checkout transitioning to live tracking.

## Build APK
Open in **Android Studio** (JDK 17, Android SDK 34) and run:
```bash
./gradlew assembleDebug
```
