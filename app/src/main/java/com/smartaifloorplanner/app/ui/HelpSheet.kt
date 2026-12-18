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

private data class HelpSection(
    val emoji: String,
    val title: String,
    val lines: List<String>
)

private fun helpSections(): List<HelpSection> = listOf(
    HelpSection(
        "🚀", "Quick start",
        listOf(
            "1. On the home screen tap New project — choose Blank, a one-room template, or one of the 6 ready-made gallery designs.",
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
            "• Room bar swatches recolour walls and floor for that room. Clear plan is in the top-right ⋮ menu (asks to confirm; undo restores it)."
        )
    ),
    HelpSection(
        "🧱", "CAD partition walls",
        listOf(
            "• Tap 🧱 Wall, then drag on the plan to draw an interior partition wall — snaps to 15° and 5 cm.",
            "• Tap a partition to select it. Drag either endpoint to lengthen or reshape it; drag the middle to move it.",
            "• Property bar: ⟳ Rotate 90°, ✏️ Edit thickness / height / colour, 🗑 Delete. Partitions appear in 2D, 3D and exports."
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
        "🛋️", "Furniture catalog (64 free items)",
        listOf(
            "• Tap 🛋️ Catalog to browse every item — all free, no locked items. Use the category chips to filter.",
            "• New items are placed in the selected room (or the last room on the current floor).",
            "• Drag a selected item to move it. Drag the blue corner handles to resize; drag the orange dot to rotate (5° steps).",
            "• Property bar: − Smaller / ＋ Bigger, 📐 Size for exact width, depth, height and rotation presets, colour swatches, ⧉ Copy, 🗑 Delete.",
            "• Tap 🪜 Stairs to drop a staircase straight into the current room; also inside Catalog (stairs, spiral stairs, columns, railing, elevator, fireplace…)."
        )
    ),
    HelpSection(
        "🏷️", "Labels & measurements",
        listOf(
            "• Tap 🏷️ Label and tap the plan to add a text label. Select it to drag or open ✏️ Edit (text, size, colour).",
            "• Tap 📏 Measure and drag between two points to read the distance — also works as a ruler over furniture and walls.",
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
            "• Home screen templates: Studio Apartment, Cozy Living Room, Bedroom, Home Office, Kitchen & Dining, Bathroom Retreat, Corridor & Hall.",
            "• Gallery designs (in ⋮ or on home): Studio Loft, One-Bedroom Flat, Family Flat, Two-Storey Duplex, Modern Office Suite, Cozy Café.",
            "• Loading a gallery design replaces the current plan — Undo ↶ immediately restores your previous plan.",
            "• Home → your project card: open, ⧉ Duplicate or 🗑 Delete (asks for confirmation). Everything is stored on your device."
        )
    ),
    HelpSection(
        "✨", "AI Assistant — free, works offline",
        listOf(
            "Open ✨ AI in the editor and type a command or tap a suggestion. Examples:",
            "• \"Design my living room\" · \"Design my bedroom\" · \"Design my office\" — furnishes that room (creates it if missing).",
            "• \"Add a sofa to the living room\" · \"Add a window to the bedroom\" · \"Add a door to the kitchen\" · \"Add stairs\".",
            "• \"Add a kitchen\" · \"Add a bathroom\" · \"Add a corridor\" — new rooms with sensible size and openings.",
            "• \"Paint the walls blue\" · \"Paint all walls white\" · \"Change the floor to oak wood\" · \"Make the sofa green\".",
            "• \"Flip the doors outward\" · \"Flip doors inward\" · \"Flip the door hinge\".",
            "• \"Add a partition wall\" · \"Add a label Living area\" · \"Add a floor\" · \"Make the room 5x4\" · \"Rotate the sofa left\".",
            "• \"Remove the sofa\" · \"Remove the kitchen\" · \"Clear furniture\" · \"Clear all\" · \"Rename the project to My Home\".",
            "• \"What's in my project?\" — lists every room, item and opening."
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
            "• Save PDF — all floors: every floor as a clean printable plan, saved to Downloads/Smart AI Floor Planner.",
            "• Share PDF — all floors: opens Android share sheet (Drive, Gmail, WhatsApp…).",
            "• Save Floor N plan PNG / Save all floors PNG: renders 2D plans to Pictures/Smart AI Floor Planner (Android 10+) or app storage.",
            "• Share floor plan PNG, Save 3D render PNG (from the 3D view, 📷 Render 3D), Export 3D model (.obj, all floors), Export CSV (rooms, walls, openings, items), Share project file (.json).",
            "• If a save fails the app shows the exact error message in a toast — check free space and storage permissions."
        )
    ),
    HelpSection(
        "🧊", "3D view",
        listOf(
            "• Tap the 3D button in the top bar to switch from 2D to 3D and back with 2D.",
            "• Drag to orbit, pinch to zoom. The 3D scene includes all floors, walls, partitions, doors, windows and furniture.",
            "• Tap 📷 Render 3D to save a PNG of the current 3D angle for free."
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
            "• Smart AI Floor Planner 1.0.0 — 100% free, made for Android 7.0+."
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
            "Everything Smart AI Floor Planner can do — tap a section to read the tips.",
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
                        "Support: dethlive@gmail.com\nPrivacy policy: https://binoy6969.github.io/Binoy6969/\nSmart AI Floor Planner 1.0.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                }
            }
        }
    }
}
