package com.smartaifloorplanner.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartaifloorplanner.app.data.Catalog
import com.smartaifloorplanner.app.data.Gallery
import com.smartaifloorplanner.app.data.ProjectStore

private const val APP_VERSION = "1.7.1"

private data class HelpSection(
    val emoji: String,
    val title: String,
    val lines: List<String>
)

private fun helpSections(): List<HelpSection> = listOf(
    HelpSection(
        "🚀", "Quick start",
        listOf(
            "1. On the home screen, type an idea in the ✨ AI Design Studio card (e.g. \"modern 2BHK apartment\" or \"Scandinavian living room\"), pick a style chip and tap ✨ Generate my design — or tap New project for a blank plan, one of the ${ProjectStore.templateKinds.size} one-room templates, or one of the ${Gallery.designs.size} gallery designs.",
            "2. In the editor, pick a tool from the bottom bar and work on the grid. Two fingers pan and zoom the plan.",
            "3. Tap anything to select it. A property bar appears at the bottom with colour, size, flip and edit options.",
            "4. Your project saves automatically after every change. Tap ← (top-left) to go back home.",
            "5. Open ⋮ (top-right) for Gallery, Floors, Project settings, PDF/PNG/3D/OBJ/CSV/JSON exports and this Help guide."
        )
    ),
    HelpSection(
        "☝️", "Select, move and undo",
        listOf(
            "• Select mode: tap a room, wall, door, window, item or label to select it. Tap empty grid to deselect.",
            "• Drag a selected item, door, window, partition, label or room to move it. Snapping snaps to 5 cm.",
            "• Moving a room also carries the furniture that sits inside it.",
            "• Undo ↶ / Redo ↷ (top bar) step through up to 80 changes. Back button cancels the current tool first."
        )
    ),
    HelpSection(
        "✏️", "Drawing & resizing rooms",
        listOf(
            "• Tap ✏️ Room, then drag on the grid to draw a new room (minimum 60 × 60 cm).",
            "• A new room gets a door and window chosen from its name (bedroom, kitchen, bathroom, corridor, studio, …).",
            "• Select a room and drag the blue corner/edge handles to resize it. Furniture inside is pushed to stay inside.",
            "• Tap ✏️ Edit on the room bar to type an exact name, width, height, floor type and floor colour.",
            "• Room bar swatches recolour walls and floor for that room. ✏️ Edit also has 8 procedural floor finishes (wood, herringbone, tile, marble, terrazzo, concrete, carpet, checker), a 🎨 Custom HSV colour picker for wall paint and floor colour, and 🔗 Attach adjoining room (Right/Left/Below/Above) which adds a matching room and cuts a connecting doorway in both shared walls.",
            "• Clear plan is in the top-right ⋮ menu (asks to confirm; undo restores it)."
        )
    ),
    HelpSection(
        "🧱", "CAD partition walls",
        listOf(
            "• Tap 🧱 Wall, then drag on the plan to draw an interior partition wall — snaps to 15° and 5 cm.",
            "• Curved walls: select a partition and drag the ◉ midpoint handle sideways to bend it into a smooth arc, or use the 🌙 Curve slider in the property bar / Edit sheet (Straighten resets it).",
            "• Tap a partition to select it. Drag either endpoint to lengthen or reshape it; drag the middle to move it.",
            "• Property bar: ⟳ Rotate 90°, ✏️ Edit thickness / height / colour / curve, 🗑 Delete. Curved partitions render as segmented arcs in 3D and exports."
        )
    ),
    HelpSection(
        "🚪", "Doors, windows & passageways",
        listOf(
            "• Tap 🚪 Door or 🪟 Window, then tap any wall of a room to place it. Tap another wall to place more, then Done.",
            "• For other openings (double door, sliding door, panorama window, passageway) use 🛋️ Catalog → Openings.",
            "• Select a door/window and drag along the wall to slide it; drag its end handles to resize it.",
            "• Doors: ↔ flip between inward and outward swing, ⇄ switch the hinge side, ✏️ Edit for exact size / wall / position.",
            "• 🚶 Passage opens a passageway you can position and resize like furniture."
        )
    ),
    HelpSection(
        "🛋️", "Furniture catalog (${Catalog.items.size} free items)",
        listOf(
            "• Tap 🛋️ Catalog to slide open the inline catalog over the bottom of the plan. Swipe down on its header, tap Done or tap the dimmed plan behind it to close it. Browse all ${Catalog.items.size} items across ${Catalog.categories.size - 1} categories, all free, no locked items.",
            "• Search by name, tap a category chip, or switch between All, ★ Favorites and Recent. Tap ☆ on any card to save it as a favorite (stored on your device).",
            "• Every card shows real measurements W×D×H plus floor footprint (doors & windows show W×H and sill height) in your chosen unit — tap the 📏 unit chip to change units everywhere.",
            "• Tap a card to auto-place it in the selected room, or long-press a card and drag it onto the plan: furniture drops exactly where your finger is (clamped inside the room) and doors/windows snap to the nearest wall.",
            "• Rooftop kit (${Catalog.items.count { it.category == "Rooftop" }} items): Rooftop Deck, Rooftop Parapet, Rooftop Pergola, Rooftop Garden Bed, Solar Panel Array, Water Tank, Rooftop Bar Counter and Skylight — plus a Dining Set. Pair them with planters, outdoor sofas, a pergola and garden lights for a complete rooftop lounge; they render in 2D, 3D and exports. Tip: start from Gallery → Skyline Rooftop or say \"Add a rooftop lounge\".",
            "• Drag a selected item to move it. Drag the blue corner handles to resize; drag the orange dot to rotate (5° steps).",
            "• Property bar: − Smaller / ＋ Bigger, ✏️ Size & colour for exact width, depth, height, rotation presets, catalog size reference and ↺ Reset size, colour swatches and a 🎨 Custom HSV colour picker, ⧉ Copy, 🗑 Delete."
        )
    ),
    HelpSection(
        "🏷️", "Labels & measurements",
        listOf(
            "• Tap 🏷️ Label and tap the plan to add a text label. Select it to drag or open ✏️ Edit (text, size, colour).",
            "• Tap 📐 Dim and drag between two points to pin a permanent dimension annotation — drag it to move or drag either endpoint to change what it measures. Pinned dimensions appear in 2D, 3D-aware exports, PNG, PDF, plan sheets, OBJ notes and CSV.",
            "• Tap 📏 Measure and drag between two points to read a quick on-screen distance — also works as a ruler over furniture and walls.",
            "• Every room shows its width × height and area; every door, window and partition shows its live dimension.",
            "• Tap the 📏 unit chip (top-left, e.g. ft) to cycle metres → centimetres → feet → inches everywhere in the app."
        )
    ),
    HelpSection(
        "🏢", "Multi-floor plans",
        listOf(
            "• Tap the F1/▾ floor chip or ⋮ → Floors & storey height to open the floor manager.",
            "• Add floor, switch floors, Copy floor below (duplicates rooms, furniture, doors, walls and labels), Delete floor.",
            "• Set the storey height for 3D views. Floor 3D shows every floor together; the floor chip limits nothing in 3D.",
            "• The top-left chip shows the active floor so you always know where you are drawing."
        )
    ),
    HelpSection(
        "🖼️", "Templates, gallery & projects",
        listOf(
            "• Home screen templates (${ProjectStore.templateKinds.size}): Studio Apartment, Cozy Living Room, Bedroom, Home Office, Kitchen & Dining, Bathroom Retreat, Corridor & Hall, Kids Room, Dining Room, Balcony Terrace.",
            "• Gallery designs (${Gallery.designs.size}, in ⋮ or on home): Studio Loft, One-Bedroom Flat, Family Flat, Two-Storey Duplex, Modern Office Suite, Cozy Café, L-Shaped 2BHK, Terrace Villa (2 floors + hip roof), Yoga Studio, Boutique Hotel Suite, Startup Studio Office, Garden Retreat Villa (curved wall + gazebo + pond), Courtyard Haveli (2 floors + fountain + shed roof), Minimal Penthouse (flat roof + curved glass wall) and Skyline Rooftop (rooftop deck, pergola lounge, sunset bar, garden beds, solar panels & water tank).",
            "• Loading a gallery design replaces the current plan — Undo ↶ immediately restores your previous plan.",
            "• Home → your project card: open, ⧉ Duplicate or 🗑 Delete (asks for confirmation). Everything is stored on your device.",
            "• 📥 Import .json on the My projects header imports a project file exported from this app (or shared with you) as a new project with a fresh ID."
        )
    ),
    HelpSection(
        "✨", "AI Assistant — free, works offline",
        listOf(
            "Open ✨ AI in the editor and type a command or tap a suggestion. Examples:",
            "• \"Design a modern 2BHK apartment\" · \"Scandinavian 1BHK\" · \"Luxury 3BHK\" · \"Two-storey duplex\" · \"Terrace villa\" — generates a complete furnished home with palette, doors, windows and cost estimate (replaces the canvas; Undo ↶ restores it).",
            "• \"Design a 3BHK with pooja room, study, balcony & parking for a family of 5\" — adds the requested Pooja Room, Study Room, Balcony, Parking bay and extra bedrooms automatically.",
            "• \"Design a 12x14 luxury bedroom\" · \"Design a boho living room in Japandi style\" · \"Design a vastu 2BHK\" — single room or full home with exact size, palette and requirements.",
            "• \"Design my living room\" · \"Design my bedroom\" · \"Design my study room\" — furnishes that room (creates it if missing).",
            "• \"Makeover in Japandi style\" · \"Restyle the kitchen in coastal style\" · \"Refurnish in luxury style\" · \"Redesign the master bedroom in coastal style\" — AI makeover (refurnish replaces furniture too).",
            "• \"Analyze my plan\" · \"Score breakdown\" — AI plan check with score, grade, score breakdown bars and improvement tips.",
            "• \"Vastu check\" · \"Feng shui tips\" — traditional rule-based compass-zone guidance for your room positions (advisory only, never edits the plan).",
            "• \"Compare Modern and Coastal\" · \"Japandi vs Bohemian\" — side-by-side style comparison; apply either one afterwards.",
            "• \"Make it pet friendly\" — adds a pet bed and pet-friendly touches. \"Make it wheelchair accessible\" — widens doors to ≥95 cm, removes loose rugs and adds grab bars in bathrooms.",
            "• \"Add a pooja room\" · \"Add a study room\" · \"Add a balcony\" · \"Add parking\" — fully furnished lifestyle rooms (mandir, diyas & mats; desk, chair & bookshelf; outdoor seating & planters; car, EV charger & planter).",
            "• \"Switch to night lighting\" · \"golden hour lighting\" · \"studio lighting\" · \"cozy lighting\" — sets the 3D lighting mood and keeps it when AI replaces your plan.",
            "• \"Add a sofa to the living room\" · \"Add a window to the bedroom\" · \"Add a door to the kitchen\" · \"Add stairs\".",
            "• \"Add a kitchen\" · \"Add a bathroom\" · \"Add a corridor\" — new rooms with sensible size and openings.",
            "• \"Paint the walls blue\" · \"Paint all walls white\" · \"Change the floor to oak wood\" · \"Make the sofa green\".",
            "• \"Flip the doors outward\" · \"Flip doors inward\" · \"Flip the door hinge\".",
            "• \"Add a partition wall\" · \"Add a curved partition wall\" · \"Add a label Living area\" · \"Add a dimension\" · \"Add a floor\" · \"Make the room 5x4\" · \"Rotate the sofa left\".",
            "• \"Remove the sofa\" · \"Remove the kitchen\" · \"Clear furniture\" · \"Clear all\" · \"Rename the project to My Home\".",
            "• \"What's in my project?\" — lists every room, item and opening.",
            "• \"Add a roof for 3D\" · \"Add a hip roof with 40 degree pitch\" · \"Make the roof slate colour\" · \"Set eave overhang 50 cm\" · \"Remove the roof\" — controls the 3D roof shape, colour, pitch and overhang.",
            "• \"Estimate my project cost\" — returns a free offline BOQ cost estimate. Floor commands also understand marble, terrazzo, herringbone and checker."
        )
    ),
    HelpSection(
        "🎨", "AI Studio — makeovers, plan check & moodboards",
        listOf(
            "Open ✨ AI → 🎨 AI Studio tab in the editor (everything is offline, private and free).",
            "• 🔍 AI Plan Check scores your plan out of 100 with a grade, score breakdown bars (Furnishing, Daylight, Lighting, Flow & labels, Palette, Greenery & extras) and design tips. It updates live as you edit.",
            "• 🎨 AI Makeover: pick one of the 12 looks (Modern, Scandinavian, Minimalist, Industrial, Japandi, Bohemian, Luxury, Indian, Coastal, Mid-Century, Kids, Outdoor), choose All rooms or a single room, then tap Makeover (repaint walls/floors + recolour furniture) or Refurnish (also replaces loose furniture). Stairs, columns, pools and partitions are kept. Undo ↶ restores the old look.",
            "• ⚖️ Compare Two Looks: put the selected style head-to-head with any other style (palette, walls, floor, tagline) and apply either one to all rooms or the chosen room in a tap.",
            "• 💡 3D Lighting Moods: Day, Golden, Night, Studio and Cozy — change sky colour, sun angle, ambient light and tint in 3D and saved renders. Also available from the 3D view's mood bar and ⋮ → Project settings. Your lighting mood is kept when an AI design replaces the plan.",
            "• ✨ One-tap AI Designs: complete homes and rooms such as Modern 2BHK, Scandinavian 1BHK, Luxury 3BHK, Japandi studio, Terrace villa, Duplex, 3BHK with pooja room & study and Pet-friendly 2BHK for a family of 4.",
            "• 🖼️ AI Moodboard: exports a 1080×1440 concept board in the selected makeover style with colour palette, floor finish, mini floor plan, design notes, key pieces and indicative cost — Save PNG (Pictures/Chettriz Smart AI Floor Planner), Share or export PDF (Downloads). No watermark.",
            "• Home screen ✨ AI Design Studio card: type any prompt, pick a style chip or tap a quick idea to generate a plan instantly; search finds styles, templates and gallery designs."
        )
    ),
    HelpSection(
        "🎨", "Floor finishes & custom colours",
        listOf(
            "• Each room has 8 procedural finishes: Wood, Herringbone, Tile, Marble, Terrazzo, Concrete, Carpet and Checkerboard — all drawn in code, no downloaded textures.",
            "• The finish pattern draws under the room in 2D and in PNG exports. Picking a finish resets the tint to its default; change it with floor colour swatches or 🎨 Custom.",
            "• 🎨 Custom opens a free HSV colour picker (Hue, Saturation, Brightness sliders, quick shade swatches and hex preview). It works for room wall paint, floor colour, furniture items, doors/windows, partition walls and labels.",
            "• In 3D the floor slab is tinted with your chosen floor colour."
        )
    ),
    HelpSection(
        "🔗", "Attach adjoining rooms",
        listOf(
            "• Select a room → ✏️ Edit → 🔗 Attach adjoining room. Choose Right ➡, Left ⬅, Below ⬇ or Above ⬆.",
            "• A new room of the same width × height is added flush against that side, copying its floor finish and colours.",
            "• Doors are automatically cut into both shared walls at the centre so the rooms connect.",
            "• The new room becomes selected — drag it, resize it, or rename it; everything is one undo step."
        )
    ),
    HelpSection(
        "🧵", "Trace image under the plan",
        listOf(
            "• Open ⋮ → 🧵 Trace image over plan to pick a floor-plan photo, scan or sketch — or a single-page PDF plan (⋮ → 📄 Import PDF / image plan as trace). Images are copied to private storage and PDFs are rendered on-device with Android PdfRenderer, so no storage permission is needed.",
            "• The image appears beneath rooms and walls on the floor where you added it. Open ⋮ → 🧵 Trace image settings to adjust it.",
            "• Sliders: Opacity (5–100%), Width (height follows the picture's aspect ratio), Position X and Y. 🎯 Center and 📐 Fit to rooms place it for you.",
            "• Use 35–50% opacity, resize the trace to match one known wall, then draw rooms on top in ✏️ Room mode.",
            "• 🔁 Replace image swaps the picture; 🗑 Remove deletes the file. Trace images stay on your device and are not included in PNG/PDF exports."
        )
    ),
    HelpSection(
        "💰", "Cost estimate (BOQ)",
        listOf(
            "• Open ⋮ → 💰 Cost estimate (BOQ) for an instant offline bill of quantities.",
            "• It lists visible, editable rows grouped by floors & finishes, wall painting, partitions, doors & windows, and furniture/fittings — with quantities, unit rates and amounts.",
            "• Indicative Indian market rates are built in (flooring by finish per m², wall paint ₹320/m², partition walls ₹380/m², per-opening and per-item prices, with category fallbacks).",
            "• Save PNG to Pictures/Chettriz Smart AI Floor Planner, Save PDF (multi-page) to Downloads/Chettriz Smart AI Floor Planner, or Share PNG to any app — free, no watermark.",
            "• The estimate is a planning aid, not a quotation. Actual prices vary by city, brand and finish. Ask the AI \"Estimate my project cost\" for a quick summary."
        )
    ),
    HelpSection(
        "🔌", "Pro Tools — service plans, layers, DXF, GLB, blueprint, listing, GIF",
        listOf(
            "• Tap ⚡ Services in the top bar (or the ⚡ tool in the dock, or ⋮ → 🛠️ Pro Tools → Service plan editor) to open the editable service-plan sheet. Choose Electrical / Plumbing / Lighting and a floor; plans are generated from the rooms then saved with the project.",
            "• To edit: tap any point, run or circuit card (or its ✎ Edit button) to open the edit dialog — Save applies immediately and writes to the project file.",
            "• Edit any point (symbol, description, specification, room, circuit, quantity, watts each, X/Y in cm), any run (kind, size, endpoints) and any circuit (name, area, points, load, diversity %, cable, breaker). Add or delete entries and notes (delete uses the ✕ on each card); tap ↻ Regenerate to rebuild from the current floor plan — a status line shows the time and counts, and a warning banner appears when rooms or walls changed since the plan was generated.",
            "• Sheet renders a title block, schematic plan, symbol legend, circuit / fixture schedule with connected load and diversified demand, and engineering notes. Overlay draws the service symbols over the floor plan; DXF exports points and runs on POINTS/RUNS/LABELS layers.",
            "• Pro Tools → 📑 All service sheets (batch) saves Sheet + Overlay PNGs for Electrical, Plumbing and Lighting on the current floor in one tap. Exporting from a sheet closes it so the result toast is visible.",
            "• 🧩 Layer exports saves base / walls / openings / furniture / labels PNGs plus an all-layers composite.",

            "• 📐 Export CAD (DXF) writes an original ASCII DXF (R12) with WALLS / OPENINGS / FURNITURE / LABELS layers (rooms, partitions, openings, furniture footprints, labels, dimensions).",
            "• 🧊 Export 3D model (GLB) writes an original glTF 2.0 binary (.glb) reusing the 3D scene mesh with positions, normals and vertex colours.",
            "• 📄 Blueprint sheet and 🏠 Real-estate listing save blueprint-style and listing-style renders (PNG).",
            "• 🎞 Animated plan GIF (turntable) rotates the floor plan into a looping animated GIF; 🎥 3D turntable GIF captures the 3D view from 12 angles (open 3D first). Both save to Pictures/Chettriz Smart AI Floor Planner.",
            "• All Pro Tools are free, offline and original — no accounts, ads, paywalls or cloud services."
        )
    ),
    HelpSection(
        "🧰", "My Library — your furniture & finishes",
        listOf(
            "• Open ⋮ → 🧰 My library to create custom furniture (name, category, emoji, real width/depth/height in cm, colour) and place it on the plan at true scale. Tap 🎨 Colour in the piece editor to pick a shade; placed pieces appear in 2D, 3D, renders and exports, and are stored only on this device.",
            "• Create custom finishes (name, floor type from Wood / Herringbone / Tile / Marble / Terrazzo / Concrete / Carpet / Checker, colour) and apply them to one room or all rooms. Finishes are procedural original patterns — no downloaded textures.",
            "• Custom pieces are reusable in every project. Unlike photo-to-3D services, pieces are defined by real dimensions you type in — no uploads, no credits and no account."
        )
    ),
    HelpSection(
        "🧬", "Design variations",
        listOf(
            "• Open ⋮ → 🧬 Design variations, type a brief (e.g. \"modern 2BHK apartment\") and tap Generate to get several distinct, editable plans in different styles.",
            "• Tap Load on any option to open it in the editor. Undo ↶ restores your previous plan."
        )
    ),
    HelpSection(
        "☁️", "Optional cloud AI (your own key)",
        listOf(
            "• The offline AI works fully without internet. For open-ended questions you can connect an OpenAI-compatible model.",
            "• Home → ⚙️ Settings → AI Assistant: switch on Use OpenAI / cloud AI model, choose a provider (OpenAI, OpenRouter, Groq, Ollama, Custom), paste your API key, pick or type a model, then Save.",
            "• OpenAI keys come from platform.openai.com/api-keys. Usage is billed by that provider to your account — the app never supplies a key.",
            "• Ollama on the same phone/computer works free via http://127.0.0.1:11434 (cleartext HTTP is allowed only for localhost / 127.0.0.1 / 10.0.2.2).",
            "• Your key is encrypted with Android Keystore and stored only on this device — it is never backed up.",
            "• If a cloud request fails, the assistant shows the exact error (HTTP code + provider message) and falls back to offline mode. Check key, model name, endpoint and internet connection.",
            "• Cloud replies can also edit the plan: the model may add a final CMD line such as add sofa to living room, which the app runs locally."
        )
    ),
    HelpSection(
        "📤", "Exports — every format is free",
        listOf(
            "Open ⋮ → Save PDF / Images / Data exports:",
            "• Save PDF — all floors: every floor as a clean printable plan, saved to Downloads/Chettriz Smart AI Floor Planner.",
            "• Share PDF — all floors: opens Android share sheet (Drive, Gmail, WhatsApp…).",
            "• 📋 Save plan sheet with title block / 📤 Share plan sheet: professional A4-style sheet with drawing frame, north arrow, legend, graphic scale bar and title block (project, floor, carpet area, units, date) — free, no watermark.",
            "• 🌐 Save 360° four-view panorama: in 3D, captures four yaw angles (0°/90°/180°/270°) and saves a combined panorama strip to Pictures.",
            "• 🎨 Style palette from photo: extracts up to 6 dominant colours from any interior photo on-device and applies them to walls, floors and furniture accents (or all at once).",
            "• Save Floor N plan PNG / Save all floors PNG: renders 2D plans to Pictures/Chettriz Smart AI Floor Planner (Android 10+) or app storage.",
            "• Share floor plan PNG, Save 3D render PNG (from the 3D view, 📷 Render 3D), Export 3D model (.obj, all floors), Export CSV (rooms, walls, openings, items), Share project file (.json).",
            "• If a save fails the app shows the exact error message in a toast — check free space and storage permissions."
        )
    ),
    HelpSection(
        "🧊", "3D view",
        listOf(
            "• Tap the 3D button in the top bar to switch from 2D to 3D and back with 2D.",
            "• Drag to orbit, pinch to zoom. The 3D scene includes all floors, walls, partitions, doors, windows and furniture.",
            "• Tap 📷 Render 3D to save a PNG of the current 3D angle for free.",
            "• Tap 🔄 Tour for an auto-rotating 360° view (⏸ Tour stops it).",
            "• Tap the 💡 Mood bar in 3D (or ⋮ → Project settings) to switch between Day, Golden, Night, Studio and Cozy lighting — sky colour, sun angle and warm/cool tint update live.",
            "• Open ⋮ → ⚙️ Project settings → Roof: turn the roof on/off, choose Gabled, Hip, Shed or Flat, pick from 8 roof colours, and set pitch (10–60°) and eave overhang (0–150 cm).",
            "• 🌐 360° four-view panorama in ⋮ captures the 3D view at four angles and saves a combined strip image."
        )
    ),
    HelpSection(
        "⚖️", "Open-source license (MIT)",
        listOf(
            "MIT License — Copyright (c) 2026 Binoy6969",
            "Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the \"Software\"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:",
            "The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.",
            "THE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.",
            "Full text: https://github.com/Binoy6969/smart-ai-floor-planner/blob/main/LICENSE"
        )
    ),
    HelpSection(
        "🔒", "Privacy, support & about",
        listOf(
            "• No account, no login, no ads, no analytics, no tracking. Projects and settings stay on your device.",
            "• Only permission: Internet, used solely for the optional cloud AI you configure yourself.",
            "• Privacy & data safety dialog is in Home → ⚙️ Settings → 🔒 Privacy.",
            "• Support, comments & bug reports: dethlive@gmail.com",
            "• Privacy policy: https://binoy6969.github.io/Binoy6969/",
            "• License: MIT open-source — free to use, modify and share with attribution.",
            "• Chettriz Smart AI Floor Planner $APP_VERSION — 100% free, made for Android 7.0+."
        )
    )
)

@Composable
private fun HelpSectionCard(section: HelpSection) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                "${section.emoji} ${section.title}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            section.lines.forEach { line ->
                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text(
                        line,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Scrollable in-app help & guide. Designed to be shown inside a ModalBottomSheet. */
@Composable
fun HelpSheetContent() {
    val sections = remember { helpSections() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.88f)
            .padding(horizontal = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "📖 Help & Guide",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            Text("Free", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
        Text(
            "Everything Chettriz Smart AI Floor Planner can do — tap a section to read the tips.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(sections) { sec -> HelpSectionCard(sec) }
            item {
                SelectionContainer {
                    Text(
                        "Support: dethlive@gmail.com\nPrivacy policy: https://binoy6969.github.io/Binoy6969/\nLicense: MIT — Copyright (c) 2026 Binoy6969\nChettriz Smart AI Floor Planner $APP_VERSION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                }
            }
        }
    }
}
