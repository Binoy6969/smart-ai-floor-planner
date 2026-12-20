# Chettriz Smart AI Floor Planner

**Free, offline-first AI floor plan, 3D room design and home planner app for Android.**
No ads, no accounts, no paywalls — 2D/3D views, AI assistant, renders and every export are 100% free.

- **Package:** `com.smartaifloorplanner.app`
- **Version:** 1.7.1 (versionCode 12) · Android 7.0+ (API 24)
- **Tech:** Kotlin + Jetpack Compose, single module, no third-party UI or analytics libraries
- **Download:** [Releases](../../releases) — APK + AAB
- **Privacy policy:** https://binoy6969.github.io/Binoy6969/
- **Support:** dethlive@gmail.com

## Features

- **2D floor plan editor** — draw rooms, drag resize handles, snap to 5 cm, pan/zoom, undo/redo (80 steps)
- **Doors, windows & passageways** — place on any wall, slide, resize, flip swing, switch hinge side
- **CAD partition walls, straight or curved** — draw interior walls with 15° angle snap, bend any wall into a smooth arc with the midpoint handle or Curve slider, edit thickness/height/colour
- **Furniture catalog** — 137 original free items across 15 categories (seating, tables, storage, beds, kitchen, appliances, bath, kids, office, lighting, decor, outdoor, rooftop, openings, structure) including the Rooftop kit (Rooftop Deck, Rooftop Parapet, Rooftop Pergola, Rooftop Garden Bed, Solar Panel Array, Water Tank, Rooftop Bar Counter, Skylight) and Dining Set, plus Gazebo, Pergola, Outdoor Sofa, Outdoor Kitchen, Pathway, Pond, Fountain, Garden Light, Wall Panel and Shoe Cabinet
- **Inline catalog panel** — swipe down on the header, tap Done or tap the dimmed plan to close; search, All / ★ Favorites / Recent filters, stored favorites, real W×D×H and footprint measurements on every card, plus long-press drag-and-drop from the catalog straight onto the plan (doors & windows snap to the nearest wall)
- **Full measurement display** — item property bar, edit sheet and catalog cards show width × depth × height, footprint and catalog defaults in m / cm / ft / in, with one-tap Reset size
- **Floor finishes & colours** — 8 procedural floor finishes (wood, herringbone, tile, marble, terrazzo, concrete, carpet, checkerboard) drawn in 2D and PNG exports, with an original HSV colour picker (hue/saturation/brightness + quick shades) for rooms, furniture, openings, partitions and labels
- **Adjoining-room quick attach** — add a matching room on any side of a selected room with connecting doorways cut into both shared walls
- **Trace image & PDF underlay** — place a photo/scan/sketch floor plan or the first page of a PDF plan (rendered on-device with PdfRenderer) under the canvas on any floor with opacity, size and position sliders, center and fit-to-rooms
- **Style palette from photo** — extract up to 6 dominant colours from any interior photo on-device and apply them to walls, floors and furniture accents (or all at once)
- **Pinned dimensions** — 📐 Dim tool drags permanent dimension annotations with arrows, ticks and labels that stay in exports
- **Cost estimate (BOQ)** — free offline bill of quantities with indicative rates for finishes, wall paint, partitions, openings and furniture; export PNG, multi-page PDF or share
- **Project JSON import** — import any exported project file as a new project from the Home screen
- **Labels & measuring** — text labels, ruler/measure tool, live dimensions on rooms, openings and walls
- **Multi-floor plans** — add, switch, duplicate and delete floors, storey height for 3D
- **Templates & gallery** — 10 quick-start templates and 15 ready-made designs (Studio Loft, One-Bedroom Flat, Family Flat, Two-Storey Duplex, Modern Office Suite, Cozy Café, L-Shaped 2BHK, Terrace Villa, Yoga Studio, Boutique Hotel Suite, Startup Studio Office, Garden Retreat Villa, Courtyard Haveli, Minimal Penthouse, Skyline Rooftop)
- **3D view & roofs** — orbit, zoom, auto-rotating tour, four-view 360° panorama strip, render PNG, and a configurable roof (gabled, hip, shed or flat) with 8 colours, 10–60° pitch and 0–150 cm overhang
- **3D lighting moods** — Day, Golden, Night, Studio and Cozy presets switch the sky colour, sun angle, ambient light and warm/cool tint live in 3D and renders; saved per project
- **AI Design Studio (home)** — redesigned AI-first home with a working prompt card, 12 style cards with procedural mini floor-plan previews, quick ideas, live search across styles/templates/gallery, one-tap room templates and gallery designs
- **AI Studio (in editor)** — 12-look AI Makeover (repaint + recolour) and Refurnish (new furniture layout), live AI Plan Check with score breakdown bars (score /100, grade, tips and stats), Compare Two Looks, one-tap complete-home designs and built-in AI design engines (12 styles, studio/1–4 BHK, duplex, villa, single room with exact dimensions, lifestyle requirements and family size)
- **AI Moodboard** — shareable 1080×1440 concept board generated on-device (palette, floor finish, mini plan, design notes, key pieces, indicative cost); save PNG, share or export PDF, no watermark
- **Exports (all free)** — PDF of all floors, 2D plan PNGs with curved walls, dimensions and floor patterns, professional plan sheet with title block/legend/scale bar (PNG/share), 3D render PNG, 360° panorama strip, OBJ 3D model, CSV, project JSON, cost-estimate PNG/PDF, AI moodboard PNG/PDF
- **AI assistant** — built-in offline command engine with natural-language plan editing (whole-home design with pooja room / study / balcony / rooftop terrace / parking / family-size bedrooms, makeover/restyle/redesign, plan check with score breakdown, vastu & feng shui zone guidance, style comparison, pet-friendly and wheelchair-accessible adaptations, lighting moods, roof type/colour/pitch/overhang, curved partition walls, pinned dimensions, floor finishes and cost estimates); optional user-supplied OpenAI-compatible cloud model (OpenAI, OpenRouter, Groq, Ollama, custom endpoint) with the API key encrypted via Android Keystore
- **Pro Tools** — editable offline service plans (Electrical / Plumbing / Lighting schematics with symbols, circuits, legend and notes), per-layer exports (base / walls / openings / furniture / labels plus a composite), ASCII DXF (R12) CAD export, glTF 2.0 (.glb) 3D model with vertex colours, blueprint sheet, real-estate listing sheet, and animated GIFs (2D plan turntable + 12-angle 3D turntable) — all free, offline, no accounts
- **Advanced service plans (editable)** — ⚡ Services: Electrical / Plumbing / Lighting plans saved in the project; edit every point (symbol, spec, room, circuit, quantity, watts, X/Y), run (kind, size, endpoints) and circuit (load, diversity, cable, breaker); A4 engineering sheet with legend, circuit/fixture schedule, connected load vs diversified demand and notes; overlay, PNG and service DXF
- **My Library (bring your own furniture & finishes)** — create custom furniture at real dimensions, place it in any plan and see it in 2D/3D; create custom floor/wall finishes and apply them room by room or to all rooms; stored only on-device
- **Design variations** — generate several distinct editable layout options from one brief and compare before choosing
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

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for the full text.

Copyright (c) 2026 Binoy6969 (Chettriz Smart AI Floor Planner).

You are free to use, copy, modify, merge, publish, distribute, sublicense and sell copies of the software, provided the copyright notice and permission notice are included. The software is provided "as is", without warranty of any kind.

Original code and assets; third-party libraries (AndroidX, Kotlin, Compose) remain under their own licenses.
