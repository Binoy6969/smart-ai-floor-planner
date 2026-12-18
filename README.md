# Smart AI Floor Planner

**Free, offline-first AI floor plan, 3D room design and home planner app for Android.**
No ads, no accounts, no paywalls — 2D/3D views, AI assistant, renders and every export are 100% free.

- **Package:** `com.smartaifloorplanner.app`
- **Version:** 1.0.0 (versionCode 1) · Android 7.0+ (API 24)
- **Tech:** Kotlin + Jetpack Compose, single module, no third-party UI or analytics libraries
- **Download:** [Releases](../../releases) — APK + AAB
- **Privacy policy:** https://binoy6969.github.io/Binoy6969/
- **Support:** dethlive@gmail.com

## Features

- **2D floor plan editor** — draw rooms, drag resize handles, snap to 5 cm, pan/zoom, undo/redo (80 steps)
- **Doors, windows & passageways** — place on any wall, slide, resize, flip swing, switch hinge side
- **CAD partition walls** — draw interior walls with 15° angle snap, edit thickness/height/colour
- **Furniture catalog** — 64 original free items (furniture, stairs, columns, railing, elevator, fireplace…) with resize, rotate, recolour, copy
- **Labels & measuring** — text labels, ruler/measure tool, live dimensions on rooms, openings and walls
- **Multi-floor plans** — add, switch, duplicate and delete floors, storey height for 3D
- **Templates & gallery** — quick-start templates and 6 ready-made designs (Studio Loft, One-Bedroom Flat, Family Flat, Two-Storey Duplex, Modern Office Suite, Cozy Café)
- **3D view** — orbit, zoom and free 3D PNG render
- **Exports (all free)** — PDF of all floors, 2D plan PNGs, 3D render PNG, OBJ 3D model, CSV, project JSON
- **AI assistant** — built-in offline command engine with natural-language plan editing; optional user-supplied OpenAI-compatible cloud model (OpenAI, OpenRouter, Groq, Ollama, custom endpoint) with the API key encrypted via Android Keystore
- **In-app Help & Guide** — step-by-step manual for every tool, AI commands and cloud setup

## Privacy

- Projects and settings stay on the device (app-private storage).
- Only permission: `INTERNET`, used solely for the optional cloud AI you configure yourself.
- No ads, analytics, tracking, accounts or advertising ID.
- Full policy: https://binoy6969.github.io/Binoy6969/

## Building from source

Requirements: JDK 17, Android SDK (compileSdk 37), Gradle wrapper included.

```sh
./gradlew assembleDebug        # debug APK
./gradlew assembleRelease      # release APK (needs keystore.properties, see below)
./gradlew bundleRelease        # release AAB for Play / Indus Appstore
```

To make a signed release, create a `keystore.properties` file in the project root (it is git-ignored):

```properties
storeFile=keystore/your-upload.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

Signing keys are **not** included in this repository. Never commit a keystore or its passwords.

## Store listing kit

The `store-assets/` folder contains the store listing text, 9 real screenshots (`screenshots/store/` 1080×1920, `screenshots/real/` full height), app icon, feature graphic and privacy policy copy.

## License / copyright

© 2026 Smart AI Floor Planner. All rights reserved. Original code and assets.
