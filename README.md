# BayScope (`bay-scope`)

Decode OBD-II faults and inspect spark plugs, belts, and engine leaks side by side.

## Overview
BayScope is an advanced offline-first automotive diagnostic command deck built for DIY mechanics and workshop professionals. It pairs a robust offline SAE J2012 P/B/C/U fault code decoder with freeze-frame plausibility calculations and an interactive engine-bay wear atlas.

## Key Features
- **Offline SAE J2012 Decoder**: Instant P/B/C/U fault code lookup with severity scoring and likely-cause probability ranking without requiring an active internet connection.
- **Freeze-Frame Plausibility Calculator**: Evaluates STFT/LTFT fuel trims, coolant warm-up slopes, and charging voltages to spot hidden vacuum leaks or failing thermostats.
- **Interactive Bay Atlas**: Visual comparative guide for spark-plug insulator deposits, serpentine belt rib cracking, and colored fluid-leak identification.
- **Session Logging & Handoff**: Record diagnostic sessions and export clean plain-text or CSV mechanic handoff notes.
- **Pro Gemini 2.5 Flash Triage (Pro Tier)**: Multimodal AI engine-bay photo analysis correlating fault codes with spark plug and fluid condition.
- **Multi-Device Garage Sync**: Secure vehicle fleet backup via Firebase Auth (Google Sign-In) and Cloud Firestore.
- **Branded Mechanic Briefs**: Generate comprehensive PDF reports combining live OBD telemetry with annotated engine bay inspection photos.

## Architecture & Tech Stack
- **UI**: Jetpack Compose, Material 3, Barlow Condensed & JetBrains Mono typography, edge-to-edge support.
- **Architecture**: Clean MVVM, Kotlin Coroutines & Flow, Room local database, DataStore preferences.
- **Dual Flavors**: `foss` (100% open-source, zero trackers/proprietary binaries) and `play` (Google Play Billing v8, Firebase Auth, Gemini AI).

## Privacy Policy
[BayScope Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Build Instructions
```bash
# Assemble FOSS debug APK
./gradlew :app:assembleFossDebug

# Run unit and instrumented tests
./gradlew :app:testFossDebugUnitTest
```

## License
Apache-2.0 © 2026 Northfield Software LTD.
