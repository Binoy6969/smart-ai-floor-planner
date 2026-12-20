package com.smartaifloorplanner.app.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.smartaifloorplanner.app.data.AiDesigner
import com.smartaifloorplanner.app.data.Catalog
import com.smartaifloorplanner.app.data.CatalogItem
import com.smartaifloorplanner.app.data.DimensionLine
import com.smartaifloorplanner.app.data.Estimate
import com.smartaifloorplanner.app.data.Finishes
import com.smartaifloorplanner.app.data.Furnish
import com.smartaifloorplanner.app.data.Lighting
import com.smartaifloorplanner.app.data.Opening
import com.smartaifloorplanner.app.data.Partition
import com.smartaifloorplanner.app.data.PlanLabel
import com.smartaifloorplanner.app.data.PlacedItem
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.RoofStyles
import com.smartaifloorplanner.app.data.Room
import com.smartaifloorplanner.app.data.colorNameArgb
import com.smartaifloorplanner.app.data.curveLength
import com.smartaifloorplanner.app.data.templateProject
import com.smartaifloorplanner.app.data.usedFloorCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class AssistantMessage(
    val fromUser: Boolean,
    val text: String
)

data class AiSettings(
    val enabled: Boolean = false,
    val endpoint: String = "https://api.openai.com/v1/chat/completions",
    val apiKey: String = "",
    val model: String = "gpt-4o-mini"
)

object AiPrefs {
    private const val KEY_ALIAS = "smart_ai_floor_planner_api_key"
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("ai_settings", Context.MODE_PRIVATE)

    private fun secretKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    private fun encryptKey(plain: String): String {
        if (plain.isBlank()) return ""
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val iv = cipher.iv
            val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            "enc:" + Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(ct, Base64.NO_WRAP)
        } catch (e: Exception) {
            plain
        }
    }

    private fun decryptKey(stored: String): String {
        if (stored.isBlank()) return ""
        if (!stored.startsWith("enc:")) return stored // migrate legacy plain value on next save
        return try {
            val parts = stored.split(":")
            if (parts.size != 3) return ""
            val iv = Base64.decode(parts[1], Base64.NO_WRAP)
            val ct = Base64.decode(parts[2], Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
    }

    fun load(ctx: Context): AiSettings {
        val p = prefs(ctx)
        return AiSettings(
            enabled = p.getBoolean("enabled", false),
            endpoint = p.getString("endpoint", "https://api.openai.com/v1/chat/completions") ?: "",
            apiKey = decryptKey(p.getString("apiKey", "") ?: ""),
            model = p.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini"
        )
    }

    fun save(ctx: Context, s: AiSettings) {
        prefs(ctx).edit()
            .putBoolean("enabled", s.enabled)
            .putString("endpoint", s.endpoint)
            .putString("apiKey", encryptKey(s.apiKey.trim()))
            .putString("model", s.model)
            .apply()
    }
}

data class AssistantReply(
    val text: String,
    val project: Project
)

class Assistant(private val context: Context) {

    suspend fun respond(
        project: Project,
        history: List<AssistantMessage>,
        input: String
    ): AssistantReply {
        // 1. Deterministic local command engine (works fully offline, free)
        val local = executeLine(project, input)
        if (local != null) return local

        // 2. Optional user-configured cloud LLM (OpenAI / OpenAI-compatible)
        val settings = AiPrefs.load(context)
        if (settings.enabled && settings.apiKey.isNotBlank() && settings.endpoint.isNotBlank()) {
            val remote = askCloud(settings, project, history, input)
            if (remote.text != null) {
                val (replyText, actionLines) = splitRemote(remote.text)
                var proj = project
                val results = mutableListOf<String>()
                actionLines.forEach { line ->
                    executeLine(proj, line)?.let {
                        proj = it.project
                        if (it.text.isNotBlank()) results.add(it.text)
                    }
                }
                val text = buildString {
                    if (replyText.isNotBlank()) append(replyText.trim())
                    if (results.isNotEmpty()) {
                        if (isNotEmpty()) append("\n\n")
                        append(results.joinToString("\n"))
                    }
                }
                return AssistantReply(text.ifBlank { "Done." }, proj)
            }
            val why = remote.error ?: "unknown error"
            return AssistantReply(
                fallback(input) + "\n\n⚠️ Cloud AI request failed: $why\n" +
                    "Check Settings → AI Assistant: API key, model name, endpoint and internet connection.",
                project
            )
        }

        if (settings.enabled && settings.apiKey.isBlank()) {
            return AssistantReply(
                fallback(input) + "\n\n⚠️ Cloud AI is enabled but no API key is set. Open Settings → AI Assistant and paste your OpenAI API key.",
                project
            )
        }

        // 3. Friendly offline fallback with suggestions
        return AssistantReply(fallback(input), project)
    }

    private fun fallback(input: String): String {
        return "I can design and edit your home right here, for free. Try one of these:\n" +
            "• \"Design a modern 2BHK apartment\" or \"Scandinavian 12x14 bedroom\"\n" +
            "• \"Design a 3BHK with pooja room, study, balcony & parking for a family of 5\"\n" +
            "• \"Makeover in Japandi style\" or \"Refurnish in luxury style\" or \"Redesign the bedroom in coastal style\"\n" +
            "• \"Analyze my plan\" or \"Score breakdown\" — AI plan check + tips\n" +
            "• \"Vastu check\" or \"Feng shui tips\" — traditional zone guidance\n" +
            "• \"Compare Japandi and Bohemian styles\"\n" +
            "• \"Make it pet friendly\" or \"Make it wheelchair accessible\"\n" +
            "• \"Switch to night lighting\" / \"golden hour lighting\"\n" +
            "• \"Add a sofa to the bedroom\" / \"Paint the walls blue\" / \"Make the room 5x4\"\n" +
            "• \"Add a pooja room\" / \"Add a study room\" / \"Add a balcony\" / \"Add a rooftop\" / \"Add parking\"\n" +
            "• \"Add a kitchen\" or \"Add a corridor\" / \"Flip the doors outward\"\n" +
            "• \"Add a partition wall\" or \"Add a curved partition wall\" / \"Add a label Living area\" / \"Add a dimension\" / \"Add a floor\"\n" +
            "• \"Add a hip roof with 40 degree pitch\" or \"Remove the roof\"\n" +
            "• \"Estimate my project cost\" — free BOQ estimate\n" +
            "• \"What's in my project?\"\n" +
            "You can also enable a cloud AI model in Settings (optional, uses your own key)."
    }

    // ---------------------------------------------------------------------
    // Local command engine
    // ---------------------------------------------------------------------

    /** Returns null when the input is not a recognized app command. */
    fun executeLine(project: Project, raw: String): AssistantReply? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        val t = text.lowercase(Locale.ROOT)

        // Greeting / help
        if (Regex("^(hi|hello|hey|yo|help|what can you do|how do you work)\\b").containsMatchIn(t)) {
            return AssistantReply(
                "Hi! I'm your free Chettriz Smart AI Floor Planner assistant. I can design rooms, add furniture, doors, windows, " +
                    "stairs and corridors, flip door swings, add partition walls, labels and floors, change colors, resize rooms, " +
                    "add a gabled / hip / shed / flat 3D roof with custom pitch, colour and overhang, draw curved partition walls, pin dimensions, estimate project cost and answer questions. " +
                    "Try: \"Design my bedroom\", \"Add a corridor\", \"Flip the doors outward\" or \"Estimate my project cost\".",
                project
            )
        }

        // Roof for 3D: on/off, type (gabled/hip/shed/flat), colour, pitch & overhang
        // Only the word "roof" — "rooftop" belongs to the rooftop lounge/terrace add-room command below
        if (Regex("\\broof\\b").containsMatchIn(t)) {
            val off = Regex("\\b(off|remove|delete|hide|disable|without|no|stop)\\b").containsMatchIn(t)
            val on = Regex("\\b(on|add|enable|show|put|create|build|with|give|turn on|need|want)\\b").containsMatchIn(t)
            val typeHit = RoofStyles.types.firstOrNull { Regex("\\b${it.id}\\b").containsMatchIn(t) || t.contains(it.label.lowercase()) }
            val colorHit = RoofStyles.colors.firstOrNull { t.contains(it.first.lowercase()) }?.second
            val pitchHit = Regex("(?:pitch|slope|angle)\\s*(?:of|to|at|=)?\\s*(\\d{1,2})\\s*°?").find(t)?.groupValues?.get(1)?.toFloatOrNull()
            val overhangHit = Regex("(?:overhang|eaves?)\\s*(?:of|to|at|=)?\\s*(\\d+(?:\\.\\d+)?)\\s*(cm|m)?").find(t)?.let { m ->
                val v = m.groupValues[1].toFloatOrNull()
                if (v == null) null else if (m.groupValues[2] == "m" || v < 5f) v * 100f else v
            }
            if (off && typeHit == null && colorHit == null && pitchHit == null && overhangHit == null) {
                return AssistantReply("Removed the roof from the 3D view.", project.copy(roofEnabled = false, updatedAt = System.currentTimeMillis()))
            }
            if (typeHit != null || colorHit != null || pitchHit != null || overhangHit != null || on) {
                val updated = project.copy(
                    roofEnabled = true,
                    roofType = typeHit?.id ?: project.roofType,
                    roofColor = colorHit ?: project.roofColor,
                    roofPitch = (pitchHit ?: project.roofPitch).coerceIn(10f, 60f),
                    roofOverhang = (overhangHit ?: project.roofOverhang).coerceIn(0f, 150f),
                    updatedAt = System.currentTimeMillis()
                )
                val cName = RoofStyles.colors.firstOrNull { it.second == updated.roofColor }?.first ?: "custom"
                return AssistantReply(
                    "🏠 3D roof set to ${RoofStyles.label(updated.roofType)} style • ${updated.roofPitch.toInt()}° pitch • ${String.format(Locale.US, "%.0f", updated.roofOverhang)} cm overhang • $cName colour. Switch to 3D to see it, or open ⚙️ Project settings → Roof.",
                    updated
                )
            }
        }

        // Pinned dimension annotation
        if (Regex("\\b(dimension|dimensions|dim|measure line|annotation)\\b").containsMatchIn(t) &&
            Regex("\\b(add|place|put|draw|create|pin|insert|show|make)\\b").containsMatchIn(t)
        ) {
            val room = pickRoom(project, t, null) ?: project.rooms.firstOrNull()
            val floor = room?.floor ?: 0
            val dim = if (room != null) {
                val inset = 28f
                DimensionLine(floor = floor, x1 = room.x, y1 = room.y - inset, x2 = room.x + room.w, y2 = room.y - inset)
            } else {
                DimensionLine(floor = floor, x1 = 0f, y1 = 0f, x2 = 300f, y2 = 0f)
            }
            return AssistantReply(
                String.format(Locale.US, "📐 Pinned a %.2f m dimension on Floor %d. Drag it to move or drag an end to change what it measures — it stays in every export.", dim.length / 100f, floor + 1),
                project.copy(dimensions = project.dimensions + dim, updatedAt = System.currentTimeMillis())
            )
        }

        // Cost / BOQ question
        if (Regex("\\b(cost|costs|budget|estimate|estimation|boq|quotation|quote|price|prices|pricing|expensive|spend|afford)\\b").containsMatchIn(t) ||
            Regex("\\bhow much\\b").containsMatchIn(t)
        ) {
            if (project.rooms.isEmpty() && project.items.isEmpty()) {
                return AssistantReply(
                    "Your project is empty — add rooms and furniture first and I'll estimate the cost. Open ⋮ → 💰 Cost estimate (BOQ) any time for the full breakdown.",
                    project
                )
            }
            if (Regex("\\b(cost|costs|budget|estimate|estimation|boq|quotation|quote|price|prices|pricing|expensive|spend|afford|how much)\\b").containsMatchIn(t) &&
                (Regex("\\b(remove|delete|clear|drop|lower|reduce|cut)\\b").containsMatchIn(t) && !t.contains("how much") && !t.contains("what"))
            ) {
                // e.g. "remove the sofa to reduce cost" — let the normal edit commands handle it
            } else {
                return AssistantReply(Estimate.summary(project), project)
            }
        }

        // Clear
        if (t.contains("clear") || t.contains("empty the") || Regex("\\bdelete all\\b").containsMatchIn(t)) {
            return when {
                saysAll(t) || t.contains("project") -> {
                    AssistantReply("Cleared the whole project. Start fresh!", project.copy(rooms = emptyList(), items = emptyList(), openings = emptyList(), partitions = emptyList(), labels = emptyList(), dimensions = emptyList(), servicePlans = emptyList(), floorCount = 1))
                }
                t.contains("furniture") || t.contains("items") || t.contains("item") || t.contains("empty the") -> {
                    AssistantReply("Removed all furniture from the project.", project.copy(items = emptyList()))
                }
                else -> AssistantReply("I can clear furniture (say \"clear furniture\") or the whole project (\"clear all\"). To remove individual rooms, walls or doors, use the editor tools — nothing was deleted.", project)
            }
        }

        // Add floor
        if (Regex("\\b(add|create|new|another)\\b.*\\bfloor\\b").containsMatchIn(t) &&
            !t.contains("floor color") && !t.contains("flooring") && !t.contains("material") && colorNameArgb(t) == null &&
            !Regex("\\b(carpet|tile|wood|wooden|parquet|concrete)\\b").containsMatchIn(t)
        ) {
            val newCount = project.floorCount.coerceAtLeast(1) + 1
            return AssistantReply(
                "Added Floor $newCount (${newCount} floors total). Open the Floors menu in the editor to switch to it or copy the floor below.",
                project.copy(floorCount = newCount, updatedAt = System.currentTimeMillis())
            )
        }

        // Flip / swing doors & windows inside or outside
        if (Regex("\\b(flip|swing|reverse|rotate)\\b").containsMatchIn(t) &&
            Regex("\\b(door|doors|window|windows|opening|openings)\\b").containsMatchIn(t)
        ) {
            val wantsWindow = t.contains("window")
            val wantsDoor = t.contains("door")
            val pool = project.openings.filter { o ->
                when {
                    wantsWindow && !wantsDoor -> o.kind == "window"
                    wantsDoor && !wantsWindow -> o.kind != "window"
                    else -> true
                }
            }
            if (pool.isEmpty()) {
                return AssistantReply("There are no matching doors or windows to flip. Add one first, e.g. \"Add a door to the living room\".", project)
            }
            val poolIds = pool.map { it.id }.toSet()
            if (t.contains("hinge")) {
                val proj = project.copy(openings = project.openings.map {
                    if (it.id in poolIds) it.copy(hingeFlip = !it.hingeFlip) else it
                }, updatedAt = System.currentTimeMillis())
                return AssistantReply("Moved the hinge to the other side on ${pool.size} opening(s). Check the 2D plan.", proj)
            }
            val setSide: Boolean? = when {
                Regex("\\b(outward|outside|exterior|out)\\b").containsMatchIn(t) -> true
                Regex("\\b(inward|inside|interior)\\b").containsMatchIn(t) -> false
                else -> null
            }
            var flipped = 0
            val proj = project.copy(openings = project.openings.map { o ->
                if (o.id in poolIds && o.kind != "window") {
                    flipped++
                    o.copy(flip = setSide ?: !o.flip)
                } else o
            }, updatedAt = System.currentTimeMillis())
            val desc = when (setSide) { true -> "outward"; false -> "inward"; else -> "to the other side" }
            return AssistantReply("Flipped $flipped door(s) to swing $desc. The plan redraws the swing arc immediately.", proj)
        }

        // Add curved / bent partition wall
        if (Regex("\\b(curved|curve|bent|arc|quarter[- ]circle)\\b").containsMatchIn(t) &&
            Regex("\\b(add|draw|create|make|new|place|put|build)\\b").containsMatchIn(t) &&
            Regex("\\b(partition|wall|walls|divider)\\b").containsMatchIn(t)
        ) {
            val room = pickRoom(project, t, null) ?: project.rooms.firstOrNull()
            if (room == null) return AssistantReply("Add a room first and I'll place a curved partition wall inside it.", project)
            val len = (room.w - 60f).coerceIn(80f, 520f)
            val bulge = Regex("(?:bulge|bend|curve)\\s*(?:of|by|to|=)?\\s*(\\d{1,3})").find(t)?.groupValues?.get(1)?.toFloatOrNull()
                ?.coerceIn(20f, 140f) ?: 55f
            val part = Partition(
                floor = room.floor,
                x1 = room.cx - len / 2f, y1 = room.cy,
                x2 = room.cx + len / 2f, y2 = room.cy,
                bulge = bulge
            )
            return AssistantReply(
                String.format(Locale.US, "Added a curved partition wall in the %s (arc ≈ %.2f m). Drag the ◉ midpoint handle on the plan to adjust the curve, or use the 🌙 Curve slider.", room.name, part.curveLength() / 100f),
                project.copy(partitions = project.partitions + part, updatedAt = System.currentTimeMillis())
            )
        }

        // Add CAD partition wall
        if (Regex("\\b(add|draw|create|make|new)\\b").containsMatchIn(t) &&
            Regex("\\b(partition|wall|walls)\\b").containsMatchIn(t) &&
            colorNameArgb(t) == null && !t.contains("color") && !t.contains("paint") &&
            !Regex("\\b(bathroom|kitchen|living|bedroom|office|corridor)\\b.*\\broom\\b").containsMatchIn(t)
        ) {
            val room = pickRoom(project, t, null) ?: project.rooms.firstOrNull()
            if (room == null) return AssistantReply("Add a room first and I'll place a partition wall inside it.", project)
            var len = room.w - 40f
            Regex("(\\d+(?:\\.\\d+)?)\\s*(m|cm)?").find(t)?.let { m ->
                val v = m.groupValues[1].toFloatOrNull()
                if (v != null) len = if (m.groupValues[2] == "cm" || v > 30f) v else v * 100f
            }
            len = len.coerceIn(50f, max(50f, room.w - 20f))
            val y = room.cy
            val part = Partition(
                floor = room.floor,
                x1 = room.cx - len / 2f, y1 = y,
                x2 = room.cx + len / 2f, y2 = y
            )
            return AssistantReply(
                "Added a ${(part.length / 100f).format1()}m partition wall in the ${room.name}. Tap it on the 2D plan to select, drag it, or open Edit to change thickness, height and color.",
                project.copy(partitions = project.partitions + part, updatedAt = System.currentTimeMillis())
            )
        }

        // Add text label
        Regex("^(?:add|place|put|create)\\s+(?:a\\s+)?(?:text\\s+)?label(?:\\s+(?:saying|with text|text))?[\\s:]*[\"']?(.+?)[\"']?\\s*$").find(t)?.let { m ->
            val labelText = m.groupValues[1].trim()
            if (labelText.isNotEmpty() && labelText.length <= 48) {
                val room = pickRoom(project, labelText, null) ?: project.rooms.firstOrNull()
                val floor = room?.floor ?: 0
                val lx = room?.cx ?: 200f
                val ly = if (room != null) room.y + 50f else 40f
                val labelEl = PlanLabel(floor = floor, x = lx, y = ly, text = m.groupValues[1].trim().replaceFirstChar { it.uppercase() })
                return AssistantReply("Added the label \"${labelEl.text}\" on Floor ${floor + 1}. Drag it anywhere on the plan.", project.copy(labels = project.labels + labelEl, updatedAt = System.currentTimeMillis()))
            }
        }

        // Traditional vastu / feng shui zone guidance (advisory only, does not edit the plan)
        if (Regex("\\b(vastu|vaastu|feng ?shui|fengshui)\\b").containsMatchIn(t) &&
            !Regex("\\b(design|create|generate|build|plan)\\b.*(?:[1-4]\\s*-?\\s*bhk|home|house|apartment|flat|villa|duplex|room)").containsMatchIn(t)
        ) {
            val isFengShui = Regex("\\b(feng ?shui|fengshui)\\b").containsMatchIn(t)
            return AssistantReply(AiDesigner.vastuReport(project, isFengShui), project)
        }

        // AI plan check / score (rule-based, works offline)
        if (Regex("\\b(plan check|check (?:my |the )?plan|analy[sz]e|analysis|review|score|rate my|audit|inspect|feedback|critique|why (?:is|did)|improve|suggest improvements|what should i)\\b").containsMatchIn(t) &&
            colorNameArgb(t) == null &&
            (Regex("\\b(plan|project|home|design|layout|room|house|apartment|space|it|this|score)\\b").containsMatchIn(t) ||
                Regex("\\b(improve|suggest improvements)\\b").containsMatchIn(t))
        ) {
            if (Regex("\\b(breakdown|detailed|detail|explain|why|how (?:is|was) (?:my )?score|score report)\\b").containsMatchIn(t)) {
                return AssistantReply(AiDesigner.analysisDetail(project), project)
            }
            return AssistantReply(AiDesigner.analysisText(project), project)
        }

        // Style comparison ("compare Japandi and Bohemian", "modern vs coastal")
        if (Regex("\\b(compare|comparison|versus|vs\\.?|difference between|which is better)\\b").containsMatchIn(t) ||
            (Regex("\\bor\\b").containsMatchIn(t) && AiDesigner.detectStyles(t).size >= 2 && Regex("\\bstyle\\b").containsMatchIn(t))
        ) {
            val pair = AiDesigner.detectStyles(t).distinctBy { it.id }
            if (pair.size >= 2) {
                return AssistantReply(AiDesigner.compareStyles(pair[0], pair[1]), project)
            }
        }

        // Pet-friendly & wheelchair-accessible adaptations on the current plan
        if (Regex("\\b(pet[- ]friendly|pet friendly|friendly for pets|dog friendly|cat friendly|wheelchair|accessible|accessibility|barrier[- ]free|barrier free|elderly|senior[- ]friendly|senior friendly|handicap|old age friendly)\\b").containsMatchIn(t) &&
            Regex("\\b(make|add|adapt|convert|turn|set|modify|need|want)\\b").containsMatchIn(t) &&
            !Regex("\\b(design|create|generate|build|plan)\\b.*(?:[1-4]\\s*-?\\s*bhk|home|house|apartment|flat|villa|duplex|room)").containsMatchIn(t)
        ) {
            if (project.rooms.isEmpty()) {
                return AssistantReply("Add rooms and furniture first, then I can adapt the plan for ${if (Regex("\\b(pet|dog|cat)\\b").containsMatchIn(t)) "pets" else "wheelchair access"}.", project)
            }
            val need = if (Regex("\\b(pet|dog|cat)\\b").containsMatchIn(t)) "pet" else "accessible"
            val after = AiDesigner.applyNeeds(project, setOf(need))
            val changed = after.rooms.size != project.rooms.size || after.items.size != project.items.size || after.openings != project.openings
            if (!changed) {
                return AssistantReply(
                    if (need == "pet") "🐾 Your plan is already pet-friendly — a pet bed is already in place."
                    else "♿ Your plan is already wheelchair-friendly: doors are at least 95 cm wide, loose rugs are removed and grab bars are in the bathrooms.",
                    project
                )
            }
            val msg = if (need == "pet") "🐾 Pet-friendly touches added: ${AiDesigner.describeNeeds(project, after)} — a cosy pet bed in your living space."
            else "♿ Wheelchair-friendly adaptation: widened doors to ≥95 cm, removed loose rugs and added grab bars in bathrooms. ${AiDesigner.describeNeeds(project, after).replaceFirstChar { it.uppercase() }}."
            return AssistantReply(msg + " Tap ↶ Undo to revert.", after)
        }

        // Moodboard / concept board guidance
        if (Regex("\\b(mood ?board|concept board|inspiration board|design board|style board)\\b").containsMatchIn(t)) {
            val st = AiDesigner.detectStyle(t) ?: AiDesigner.bestStyleFor(project)
            return AssistantReply(
                "🎨 Open ✨ AI → 🎨 Studio tab → Moodboard PNG to generate a 1080×1440 ${st.name} concept board with palette, mini plan, design notes and cost — then save to Pictures, export as PDF or share. 100% free and offline.",
                project
            )
        }

        // Whole-home AI designer (studio, 1–4 BHK, duplex, villa, apartment) & dimensioned room briefs
        val designVerb = Regex("\\b(design|create|generate|build|plan|make|give|suggest|want|need|dream|imagine|show|furnish)\\b").containsMatchIn(t)

        // 3D lighting mood (LightMix-style presets)
        val lightNoun = Regex("\\b(lighting|light|lights|mood|ambiance|ambience|atmosphere|preset)\\b").containsMatchIn(t)
        val timeWord = Regex("\\b(night|golden hour|sunset|sunrise|daylight|evening|midnight|moon)\\b").containsMatchIn(t)
        val lightVerb = Regex("\\b(switch|set|change|use|turn|apply|enable|go|put|make|give|try|want|need|show|add)\\b").containsMatchIn(t)
        val cozyWord = Regex("\\b(cozy|cosy|candlelight|candle light|romantic|intimate)\\b").containsMatchIn(t)
        val addLight = Regex("\\b(add|place|put|remove|delete|need|want|more|make)\\b").containsMatchIn(t) &&
            Regex("\\b(lamp|lamps|lights?|fixtures?|sconce|chandelier)\\b").containsMatchIn(t)
        val lightingIntent = !addLight && !(designVerb && !lightNoun && !cozyWord) &&
            (lightNoun || (timeWord && lightVerb) || (cozyWord && lightNoun) ||
                Regex("^(day|golden|night|studio|cozy|cosy)$").containsMatchIn(t.trim()))
        if (lightingIntent) {
            val preset = when {
                Regex("\\b(night|evening|dark|moon|midnight)\\b").containsMatchIn(t) -> "Night"
                Regex("\\b(golden|sunset|sunrise|warm)\\b").containsMatchIn(t) -> "Golden"
                Regex("\\b(cozy|cosy|candle|romantic|intimate)\\b").containsMatchIn(t) -> "Cozy"
                Regex("\\b(studio|photo|product|professional)\\b").containsMatchIn(t) -> "Studio"
                Regex("\\b(day|daylight|bright|morning|noon|natural)\\b").containsMatchIn(t) -> "Day"
                else -> {
                    val idx = Lighting.presets.indexOfFirst { it.id == project.lighting }
                    Lighting.presets[((if (idx < 0) 0 else idx) + 1) % Lighting.presets.size].id
                }
            }
            val lp = Lighting.byId(preset)
            return AssistantReply(
                "Set 3D lighting to ${lp.emoji} ${lp.label} mood. Open 3D view to see the new sky, tint and sun angle — the 5 moods are Day, Golden, Night, Studio and Cozy.",
                project.copy(lighting = lp.id, updatedAt = System.currentTimeMillis())
            )
        }

        val specialPrompt = Regex("\\b(cafe|café|coffee shop|restaurant|bistro|bakery|yoga studio|wellness studio|hotel suite|boutique hotel)\\b").containsMatchIn(t)
        val wholeHomePrompt = (designVerb && (AiDesigner.isWholeHomeRequest(t) || specialPrompt)) ||
            (Regex("\\b([1-4]\\s*-?\\s*bhk|duplex|villa|bungalow)\\b").containsMatchIn(t) && AiDesigner.isWholeHomeRequest(t))
        val promptDims = designVerb && AiDesigner.parse(text).widthCm != null && !t.contains("resize") &&
            !Regex("\\bmake (?:the|my|this) room\\b").containsMatchIn(t)
        if (colorNameArgb(t) == null && !t.contains("wall") && !t.contains("floor color") && (wholeHomePrompt || promptDims)) {
            val generated = AiDesigner.design(text)
            val brief = AiDesigner.parse(text)
            val replaced = project.rooms.isNotEmpty()
            val proj = AiDesigner.adoptDesign(project, generated)
            val area = ((generated.rooms.sumOf { (it.w * it.h).toDouble() } / 10000.0) * 10.0).toInt() / 10.0
            val extra = buildString {
                val extras = mutableListOf<String>()
                if (brief.needs.isNotEmpty()) extras.add(brief.needs.joinToString(", "))
                if (brief.familySize != null) extras.add("family of ${brief.familySize}")
                if (extras.isNotEmpty()) append(" Requests built in: ${extras.joinToString(" · ")}.")
                if (brief.budget != null) append(" Budget: ${brief.budget}.")
            }
            return AssistantReply(
                "✨ Designed ${generated.name} in ${brief.style.name} style: ${generated.rooms.size} room(s), ${generated.items.size} pieces of furniture, ${generated.openings.size} door(s)/window(s) and ${area}m² of living space with a matching palette, floors and a free cost estimate.$extra " +
                    (if (replaced) "It replaced the canvas — tap ↶ Undo to bring your previous plan back." else "Tap 📷 Render 3D for a free render or tell me what to change."),
                proj
            )
        }

        // Style makeover / restyle (paint + floor + furniture colours, or full refurnish)
        val look = AiDesigner.detectStyle(t)
        val designWord = Regex("\\b(design|furnish|decorate|arrange|auto[- ]?furnish|auto[- ]?design)\\b").containsMatchIn(t)
        val makeoverVerb = Regex("\\b(makeover|make over|restyle|redecorate|redesign|refresh|renew|transform|change (?:the )?style|new style|switch (?:to|style)|apply|use|give it|moderni[sz]e|update|upgrade|style my|style the|make it|make this|make my)\\b").containsMatchIn(t)
        val inStylePhrase = Regex("\\bin\\s+[a-z][a-z -]{2,20}\\s+style\\b").containsMatchIn(t)
        if (look != null && !designWord && !Regex("\\b(add|create|new|build|remove|delete)\\b").containsMatchIn(t) && (makeoverVerb || inStylePhrase)) {
            if (project.rooms.isEmpty()) {
                return AssistantReply("Add a room or design a home first, then ask me to restyle it in ${look.name} style.", project)
            }
            val replace = Regex("\\b(replace|refurnish|refurbish|new furniture|from scratch|complete makeover|full makeover|gut)\\b").containsMatchIn(t)
            val wholeHome = Regex("\\b(whole|entire|full|all rooms|every room|home|house|apartment)\\b").containsMatchIn(t) && !inStylePhrase ||
                Regex("\\b(whole|entire|all rooms|every room)\\b").containsMatchIn(t)
            val singleRoom = if (!wholeHome) {
                Regex("\\b(living room|bedroom|kitchen|bathroom|office|study|hall|hallway|corridor|dining|kids room|nursery|terrace|balcony|dressing)\\b").containsMatchIn(t)
            } else false
            val targetRoom = if (singleRoom) pickRoom(project, t, null) else null
            if (singleRoom && targetRoom == null) {
                val names = project.rooms.joinToString(", ") { it.name }
                return AssistantReply(
                    "I couldn't find that room in your plan. Your rooms: $names. Try \"restyle all rooms in ${look.name} style\" or add the room first.",
                    project
                )
            }
            val styled = AiDesigner.restyle(project, look.id, replaceFurniture = replace, roomId = targetRoom?.id)
                .copy(updatedAt = System.currentTimeMillis())
            val scope = if (targetRoom != null) "the ${targetRoom.name}" else "all ${project.rooms.size} room(s)"
            return AssistantReply(
                if (replace) "🎨 Gave $scope a full ${look.emoji} ${look.name} makeover — repainted walls and floors and refurnished with the new palette. Tap ↶ Undo to restore the old look."
                else "🎨 Restyled $scope in ${look.emoji} ${look.name}: new wall paint, floor finish and furniture colours. Say \"refurnish in ${look.name} style\" to also replace all furniture. Tap ↶ Undo to restore the old look.",
                styled
            )
        }

        // Design / furnish / decorate / style
        val designMatch = Regex("\\b(design|furnish|decorate|arrange|style|makeover|auto[- ]?furnish|auto[- ]?design)\\b").find(t)
        val implicitDesign = look != null && !designWord && AiDesigner.detectRoomStyle(t) != null && t.split(Regex("\\s+")).size <= 10
        if (designMatch != null || implicitDesign) {
            val paletteLook = AiDesigner.detectStyle(t)
            val style = detectStyle(t) ?: styleForExisting(project, t)
            val roomName = roomLabel(style, t)
            val targetRoom = pickRoom(project, t, style)
            var proj = project
            val room: Room
            if (targetRoom != null) {
                room = if (paletteLook != null) AiDesigner.paintRoom(targetRoom, paletteLook) else targetRoom
                if (paletteLook != null && room != targetRoom) {
                    proj = proj.copy(rooms = proj.rooms.map { if (it.id == room.id) room else it })
                }
                val inside = proj.items.filter { it.floor == room.floor && it.x >= room.x && it.x <= room.x + room.w && it.y >= room.y && it.y <= room.y + room.h }
                proj = proj.copy(items = proj.items - inside, updatedAt = System.currentTimeMillis())
            } else {
                val x = if (proj.rooms.isEmpty()) 0f else proj.rooms.maxOf { it.x + it.w } + 60f
                val (rw, rh) = when (style) {
                    "pooja" -> 240f to 220f
                    "parking" -> 360f to 560f
                    "bathroom" -> 260f to 240f
                    "kitchen" -> 380f to 320f
                    "office" -> 360f to 320f
                    "kids" -> 360f to 340f
                    "terrace" -> 480f to 360f
                    "corridor" -> 560f to 180f
                    "dressing" -> 300f to 280f
                    else -> 460f to 420f
                }
                val (ft, fc) = when (style) {
                    "pooja" -> "Marble" to Finishes.defaultColor("Marble")
                    "parking" -> "Concrete" to 0xFFB0BEC5.toInt()
                    "kitchen", "bathroom" -> "Tile" to 0xFFD7CCC8.toInt()
                    else -> "Wood" to 0xFFD7B899.toInt()
                }
                val baseRoom = Room(name = roomName, x = x, y = 0f, w = rw, h = rh, floorType = ft, floorColor = fc)
                room = if (paletteLook != null) AiDesigner.paintRoom(baseRoom, paletteLook) else baseRoom
                proj = proj.copy(rooms = proj.rooms + room, updatedAt = System.currentTimeMillis())
            }
            val addedRaw = Furnish.designRoom(room, style).map { it.copy(floor = room.floor) }
            val added = if (paletteLook != null) AiDesigner.tintItems(addedRaw, paletteLook) else addedRaw
            val extraOpenings = if (proj.openings.none { it.roomId == room.id }) Furnish.defaultOpenings(room, style) else emptyList()
            proj = proj.copy(items = proj.items + added, openings = proj.openings + extraOpenings, updatedAt = System.currentTimeMillis())
            val names = added.joinToString(", ") { it.name }
            val lookNote = if (paletteLook != null) " with a ${paletteLook.name} palette" else ""
            return AssistantReply(
                "I designed your ${room.name} in a ${styleName(style)} style$lookNote with ${added.size} pieces: $names. " +
                    "You can drag anything around or ask me to change colors.",
                proj
            )
        }

        // Remove item
        Regex("^(remove|delete|get rid of|take out)\\b(.*)$").find(t)?.let { m ->
            val rest = m.groupValues[2].trim()
            val opening = findOpening(project, rest)
            if (opening != null) {
                val proj = project.copy(openings = project.openings.filterNot { it.id == opening.id }, updatedAt = System.currentTimeMillis())
                return AssistantReply("Removed the ${opening.name.lowercase()} from your plan.", proj)
            }
            val item = findPlacedItem(project, rest)
            if (item != null) {
                val proj = project.copy(items = project.items.filterNot { it.id == item.id }, updatedAt = System.currentTimeMillis())
                return AssistantReply("Removed the ${item.name.lowercase()} from your plan.", proj)
            }
            val room = pickRoom(project, rest)
            val roomNamed = room != null && (
                rest.contains("room") ||
                    (detectStyle(rest) != null && room.name.lowercase(Locale.ROOT).split(" ").any { it.length > 2 && rest.contains(it) })
                )
            if (room != null && roomNamed) {
                val proj = project.copy(
                    rooms = project.rooms.filterNot { it.id == room.id },
                    items = project.items.filterNot { it.floor == room.floor && it.x >= room.x && it.x <= room.x + room.w && it.y >= room.y && it.y <= room.y + room.h },
                    openings = project.openings.filterNot { it.roomId == room.id },
                    updatedAt = System.currentTimeMillis()
                )
                return AssistantReply("Removed the ${room.name} and its furniture.", proj)
            }
            return AssistantReply("I couldn't find that item in your project. Ask \"what's in my project?\" to see everything.", project)
        }

        // Add a lifestyle room (pooja, study, balcony, parking) fully furnished
        if (Regex("\\b(add|create|new|build)\\b").containsMatchIn(t)) {
            val need = when {
                Regex("\\b(pooja|puja|prayer|meditation)\\s+room\\b").containsMatchIn(t) ||
                    Regex("\\b(add|create|new|build)\\s+(?:(?:a|an|the|new)\\s+)*(pooja|puja|prayer)(?!\\s+(?:mandir|idol|statue|stand|diya|lamp|table|shelf|corner|space))\\b").containsMatchIn(t) -> "pooja"
                Regex("\\b(study room|reading room|library room)\\b").containsMatchIn(t) ||
                    Regex("\\b(add|create|new|build)\\s+(?:(?:a|an|the|new)\\s+)*study\\b(?!\\s*(?:desk|table|chair|lamp|nook|corner))").containsMatchIn(t) -> "study"
                Regex("\\b(add|create|new|build)\\s+(?:(?:a|an|the|new)\\s+)*(balcony|sit[- ]out|rooftop(?: (?:lounge|terrace|deck|garden))?|roof terrace|sky deck)\\b").containsMatchIn(t) -> "balcony"
                Regex("\\b(add|create|new|build)\\s+(?:(?:a|an|the|new)\\s+)*(parking|garage|car porch|car park)\\b").containsMatchIn(t) ||
                    Regex("\\b(add|create|new|build)\\s+.*\\b(parking|garage)\\s+(?:space|area|bay)\\b").containsMatchIn(t) -> "parking"
                else -> null
            }
            if (need != null) {
                val before = project
                val after = AiDesigner.applyNeeds(project, setOf(need))
                if (after.rooms.size == before.rooms.size && after.items.size == before.items.size) {
                    val label = when (need) { "pooja" -> "pooja room"; "study" -> "study room"; "parking" -> "parking"; else -> "balcony" }
                    return AssistantReply("You already have a $label in your plan. Tell me to \"design my ${label}\" to refurnish it or pick a room in AI Studio.", project)
                }
                return AssistantReply(
                    "✨ Added and furnished a new ${when (need) { "pooja" -> "Pooja Room with mandir, diyas and meditation mats"; "study" -> "Study Room with desk, chair, bookshelf and reading lamp"; "parking" -> "Parking bay with car, EV charger and planter"; else -> "outdoor terrace with seating, planters and loungers" }}. ${AiDesigner.describeNeeds(before, after).replaceFirstChar { it.uppercase() }} — drag anything to fine-tune. Tap ↶ Undo to remove.",
                    after
                )
            }
        }

        // Add room
        if (Regex("\\b(add|create|new)\\b").containsMatchIn(t) && Regex("\\broom\\b|\\bbedroom\\b|\\bliving room\\b|\\bkitchen\\b|\\bbathroom\\b|\\boffice\\b|\\bstudio\\b|\\bcorridor\\b|\\bhallway\\b|\\bhall\\b").containsMatchIn(t)) {
            val style = detectStyle(t)
            // "add a sofa to the bedroom" is an item command, not a room command
            val candidateItem = Catalog.findByName(removeRoomPhrase(t).replace(Regex("\\b(add|create|new|a|an|the|to|in|into)\\b"), " ").trim())
            if (candidateItem == null || Regex("\\b(add|create|new)\\s+(a|an|the)?\\s*(new\\s+)?(room|bedroom|living room|kitchen|bathroom|office|studio)(\\s*$|[.!?])").containsMatchIn(t)) {
                val existing = if (style != null) {
                    project.rooms.firstOrNull { Furnish.styleForName(it.name) == style && it.name.lowercase(Locale.ROOT) != "room" }
                } else {
                    project.rooms.firstOrNull { t.contains(it.name.lowercase(Locale.ROOT)) }
                }
                if (existing != null && !t.contains("new") && !t.contains("another")) {
                    return AssistantReply("You already have a ${existing.name}. Try \"Design my ${existing.name.lowercase()}\" or say \"Add a new bedroom\".", project)
                }
                val newName = roomLabel(style ?: "room", t).let { if (it.equals("Room", true)) "Room ${project.rooms.size + 1}" else it }
                val x = if (project.rooms.isEmpty()) 0f else project.rooms.maxOf { it.x + it.w } + 60f
                val y = 0f
                val roomW = when (style) { "bathroom" -> 300f; "corridor" -> 560f; "kitchen" -> 460f; else -> 420f }
                val roomH = when (style) { "bathroom" -> 280f; "corridor" -> 170f; else -> 400f }
                val room = Room(
                    name = newName, x = x, y = y,
                    w = roomW, h = roomH,
                    floorType = if (style == "kitchen" || style == "bathroom") "Tile" else "Wood",
                    floorColor = when (style) {
                        "bathroom" -> 0xFFCFD8DC.toInt()
                        "corridor" -> 0xFFE6D3B3.toInt()
                        else -> 0xFFD7B899.toInt()
                    }
                )
                val newOpenings = Furnish.defaultOpenings(room, style ?: "studio")
                val proj = project.copy(rooms = project.rooms + room, openings = project.openings + newOpenings, updatedAt = System.currentTimeMillis())
                return AssistantReply(
                    "Added a new ${room.name} (${(room.w / 100).toInt()}m × ${(room.h / 100).toInt()}m) with ${newOpenings.size} door/window(s). " +
                        "Want me to furnish it? Just say \"Design my ${room.name.lowercase()}\".",
                    proj
                )
            }
        }

        // Add item
        Regex("\\b(add|place|put|insert)\\b(.*)$").find(t)?.let { m ->
            val rest = m.groupValues[2]
            val item = Catalog.findByName(stripRoomWords(rest).replace(Regex("\\b(a|an|the|some|new|and|to|in|into|at|on|my|the)\\b"), " ").trim())
                ?: Catalog.findByName(stripRoomWords(rest).regexItem() ?: "")
            if (item != null && item.isOpening) {
                var proj = project
                var room = pickRoom(project, t, null)
                if (room == null) {
                    val st = detectStyle(t) ?: "living"
                    room = Room(name = roomLabel(st, t), x = 0f, y = 0f, w = 460f, h = 420f)
                    proj = proj.copy(rooms = proj.rooms + room)
                }
                val wall = if (item.openingKind == "window") 0 else 2
                val sameWall = proj.openings.count { it.roomId == room.id && it.wall == wall }
                val pos = room.wallLength(wall) * (0.3f + 0.3f * sameWall)
                val opening = Furnish.makeOpening(room, item.id, wall, pos)
                if (opening != null) {
                    proj = proj.copy(openings = proj.openings + opening, updatedAt = System.currentTimeMillis())
                    return AssistantReply(
                        "Added a ${item.name.lowercase()} to the ${wallLabel(wall)} wall of the ${room.name}. " +
                            "Tap it on the plan to slide it or edit its size.",
                        proj
                    )
                }
            }
            if (item != null) {
                val room = pickRoom(project, t, null)
                if (room == null) {
                    val newRoom = Room(name = "Room 1", x = 0f, y = 0f, w = 440f, h = 400f)
                    val newItem = makePlaced(item, newRoom.cx, newRoom.cy, 0f, 0)
                    val proj = project.copy(
                        rooms = listOf(newRoom), items = listOf(newItem),
                        openings = Furnish.defaultOpenings(newRoom, "studio"),
                        updatedAt = System.currentTimeMillis()
                    )
                    return AssistantReply("I created a room and placed your ${item.name.lowercase()} in the middle. Drag it where you like!", proj)
                }
                val count = project.items.count { it.floor == room.floor && it.x >= room.x && it.x <= room.x + room.w && it.y >= room.y && it.y <= room.y + room.h }
                val angle = count * 1.9f
                val radius = min(room.w, room.h) * 0.16f
                val cx = (room.cx + kotlin.math.cos(angle) * radius).coerceIn(room.x + 40f, room.x + room.w - 40f)
                val cy = (room.cy + kotlin.math.sin(angle) * radius).coerceIn(room.y + 40f, room.y + room.h - 40f)
                val newItem = makePlaced(item, cx, cy, 0f, 0).copy(floor = room.floor)
                val proj = project.copy(items = project.items + newItem, updatedAt = System.currentTimeMillis())
                return AssistantReply("Placed a ${item.name.lowercase()} in the ${room.name}. Tap and drag it to fine-tune the position.", proj)
            }
        }

        // Walls color
        if (t.contains("wall")) {
            val color = colorNameArgb(t)
            if (color != null) {
                if (project.rooms.isEmpty()) {
                    return AssistantReply("Add rooms first, then I can paint walls.", project)
                }
                val all = saysAll(t)
                val targetAll = all || t.contains("partition")
                val room = pickRoom(project, t, fallbackFirst = false)
                val newRooms = if (targetAll || room == null) {
                    project.rooms.map { it.copy(wallColor = color) }
                } else {
                    project.rooms.map { if (it.id == room.id) it.copy(wallColor = color) else it }
                }
                val newPartitions = if (t.contains("partition") || all) {
                    project.partitions.map { p -> if (all || room == null || p.floor == room.floor) p.copy(color = color) else p }
                } else project.partitions
                val proj = project.copy(rooms = newRooms, partitions = newPartitions, updatedAt = System.currentTimeMillis())
                return AssistantReply("Painted the walls ${colorWord(t)}. Check it out in 2D and 3D!", proj)
            }
        }

        // Floor color / material
        if (t.contains("floor")) {
            val color = colorNameArgb(t)
            val material = when {
                t.contains("herringbone") || t.contains("chevron") -> "Herringbone"
                t.contains("marble") -> "Marble"
                t.contains("terrazzo") -> "Terrazzo"
                t.contains("checker") || t.contains("chequer") -> "Checker"
                t.contains("wood") || t.contains("wooden") || t.contains("oak") || t.contains("parquet") -> "Wood"
                t.contains("tile") || t.contains("tiles") -> "Tile"
                t.contains("carpet") -> "Carpet"
                t.contains("concrete") -> "Concrete"
                else -> null
            }
            if (color != null || material != null) {
                if (project.rooms.isEmpty()) {
                    return AssistantReply("Add rooms first, then I can update floors.", project)
                }
                val room = pickRoom(project, t, fallbackFirst = false)
                val apply: (Room) -> Room = { r ->
                    val newColor = color ?: (if (material != null) Finishes.defaultColor(material) else r.floorColor)
                    r.copy(floorType = material ?: r.floorType, floorColor = newColor)
                }
                val proj = if (room == null || saysAll(t)) project.copy(rooms = project.rooms.map(apply), updatedAt = System.currentTimeMillis())
                else project.copy(rooms = project.rooms.map { if (it.id == room.id) apply(it) else it }, updatedAt = System.currentTimeMillis())
                val desc = buildString {
                    if (material != null) append("${Finishes.label(material).lowercase()} ")
                    if (color != null) append(colorWord(t))
                    append(" floor")
                }
                return AssistantReply("Updated the floor to $desc. The pattern draws in 2D and PNG exports too.", proj)
            }
        }

        // Resize room
        Regex("(\\d+(?:\\.\\d+)?)\\s*(?:m|cm|meters?)?\\s*(?:x|by|×|\\*)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:m|cm|meters?)?").find(t)?.let { m ->
            if (t.contains("room") || t.contains("make") || t.contains("resize") || t.contains("size")) {
                val room = pickRoom(project, t) ?: return@let
                var a = m.groupValues[1].toFloatOrNull()
                var b = m.groupValues[2].toFloatOrNull()
                if (a != null && b != null) {
                    if (t.contains("cm")) {
                        // keep cm
                    } else if (a < 30f && b < 30f) {
                        a *= 100f; b *= 100f
                    }
                    val nw = a.coerceIn(100f, 3000f)
                    val nh = b.coerceIn(100f, 3000f)
                    var proj = project.copy(rooms = project.rooms.map { if (it.id == room.id) it.copy(w = nw, h = nh) else it }, updatedAt = System.currentTimeMillis())
                    proj = proj.copy(items = proj.items.map { item ->
                        if (item.floor == room.floor && item.x >= room.x - 20f && item.x <= room.x + room.w + 20f && item.y >= room.y - 20f && item.y <= room.y + room.h + 20f) {
                            val nx = item.x.coerceIn(room.x + 15f, room.x + nw - 15f)
                            val ny = item.y.coerceIn(room.y + 15f, room.y + nh - 15f)
                            item.copy(x = nx, y = ny)
                        } else item
                    })
                    return AssistantReply("Resized the ${room.name} to ${(nw / 100).format1()}m × ${(nh / 100).format1()}m.", proj)
                }
            }
        }

        // Rotate
        if (t.contains("rotate") || t.contains("turn")) {
            val left = t.contains("left") || t.contains("counter")
            val item = findPlacedItem(project, t) ?: project.items.lastOrNull()
            if (item != null) {
                val delta = if (left) -90f else 90f
                val proj = project.copy(items = project.items.map {
                    if (it.id == item.id) it.copy(rotation = (((it.rotation + delta) % 360f) + 360f) % 360f) else it
                }, updatedAt = System.currentTimeMillis())
                return AssistantReply("Rotated the ${item.name.lowercase()} 90° ${if (left) "left" else "right"}.", proj)
            }
        }

        // Paint a specific item
        val anyItem = findPlacedItem(project, t)
        val itemColor = colorNameArgb(t)
        if (anyItem != null && itemColor != null && (t.contains("make") || t.contains("paint") || t.contains("color") || t.contains("change") || t.contains("turn"))) {
            val proj = project.copy(items = project.items.map {
                if (it.id == anyItem.id) it.copy(color = itemColor) else it
            }, updatedAt = System.currentTimeMillis())
            return AssistantReply("Recolored the ${anyItem.name.lowercase()} for you.", proj)
        }

        // Rename project
        Regex("(?i)rename (?:the )?(?:project|plan) to (.+)$").find(raw.trim())?.let { m ->
            val newName = m.groupValues[1].trim()
            if (newName.isNotEmpty()) {
                return AssistantReply("Renamed the project to \"$newName\".", project.copy(name = newName, updatedAt = System.currentTimeMillis()))
            }
        }

        // Summary / question
        if (Regex("\\b(what'?s in|what is in|summary|describe|status|how many|how big|tell me about|list)\\b").containsMatchIn(t)) {
            return AssistantReply(describe(project), project)
        }

        // Size query
        if (t.contains("how big") || t.contains("size")) {
            return AssistantReply(describe(project), project)
        }

        return null
    }

    /** True only for an explicit "all" word ("wall", "hallway", "small" must not count). */
    private fun saysAll(t: String): Boolean =
        Regex("\\ball\\b").containsMatchIn(t) || t.contains("everything") || t.contains("whole")

    private fun describe(project: Project): String {
        if (project.rooms.isEmpty()) return "Your project \"${project.name}\" is empty. Ask me to add a room, for example \"Add a living room\"."
        val sb = StringBuilder()
        sb.append("Project \"${project.name}\": ${project.rooms.size} room(s), ${project.items.size} item(s), ${project.partitions.size} partition wall(s), ${project.usedFloorCount()} floor(s).\n")
        project.rooms.forEach { r ->
            val inRoom = project.items.count { it.floor == r.floor && it.x >= r.x && it.x <= r.x + r.w && it.y >= r.y && it.y <= r.y + r.h }
            val ops = project.openings.count { it.roomId == r.id }
            sb.append("• F${r.floor + 1} ${r.name}: ${(r.w / 100).format1()}m × ${(r.h / 100).format1()}m, ${r.floorType.lowercase()} floor, $ops door(s)/window(s), $inRoom item(s)\n")
        }
        if (project.items.isNotEmpty()) {
            sb.append("Furniture: ").append(project.items.groupBy { it.name }.entries.joinToString(", ") { "${it.value.size}× ${it.key}" })
        }
        return sb.toString().trim()
    }

    private fun detectStyle(t: String): String? = when {
        Regex("\\b(pooja|puja|prayer room|prayer|mandir|pooja room)\\b").containsMatchIn(t) -> "pooja"
        Regex("\\b(parking|garage|car porch|car park)\\b").containsMatchIn(t) -> "parking"
        t.contains("bedroom") || t.contains("bed room") -> "bedroom"
        t.contains("living") || t.contains("lounge") || t.contains("family room") -> "living"
        t.contains("kitchen") || t.contains("dining") -> "kitchen"
        t.contains("bath") || t.contains("toilet") || t.contains("wc") -> "bathroom"
        t.contains("office") || t.contains("study") -> "office"
        Regex("\\b(corridor|hallway|hall|passage|entry)\\b").containsMatchIn(t) -> "corridor"
        t.contains("kids") || t.contains("nursery") || t.contains("child") -> "kids"
        t.contains("dining") -> "dining"
        t.contains("terrace") || t.contains("balcony") || t.contains("garden") || t.contains("patio") -> "terrace"
        t.contains("dressing") || t.contains("closet") || t.contains("wardrobe") -> "dressing"
        t.contains("studio") || t.contains("apartment") -> "studio"
        else -> null
    }

    private fun styleForExisting(project: Project, t: String): String {
        val room = pickRoom(project, t)
        if (room != null) return Furnish.styleForName(room.name)
        return "living"
    }

    private fun styleName(style: String): String = when (style) {
        "pooja" -> "pooja room"
        "parking" -> "covered parking"
        "bedroom" -> "bedroom"
        "living" -> "living room"
        "kitchen" -> "kitchen"
        "bathroom" -> "bathroom"
        "office" -> "office"
        "corridor" -> "corridor"
        "kids" -> "kids room"
        "dining" -> "dining room"
        "terrace" -> "terrace"
        "dressing" -> "dressing room"
        else -> "studio"
    }

    private fun roomLabel(style: String, t: String): String = when (style) {
        "pooja" -> "Pooja Room"
        "parking" -> "Parking"
        "bedroom" -> "Bedroom"
        "living" -> "Living Room"
        "kitchen" -> "Kitchen"
        "bathroom" -> "Bathroom"
        "office" -> if (Regex("\\b(study|reading|library)\\b").containsMatchIn(t)) "Study Room" else "Home Office"
        "corridor" -> if (t.contains("hall")) "Hallway" else "Corridor"
        "kids" -> "Kids Room"
        "dining" -> "Dining Room"
        "terrace" -> if (Regex("\\b(balcony|patio|deck)\\b").containsMatchIn(t)) "Balcony" else "Terrace"
        "dressing" -> "Dressing Room"
        "studio" -> "Studio"
        "room" -> "Room"
        else -> "Room"
    }

    private fun pickRoom(project: Project, t: String, style: String? = null, fallbackFirst: Boolean = true): Room? {
        val lower = t.lowercase(Locale.ROOT)
        project.rooms.firstOrNull { lower.contains(it.name.lowercase(Locale.ROOT)) }?.let { return it }
        val wantedStyle = style ?: detectStyle(lower)
        if (wantedStyle != null) {
            // A specific room type was requested: only match a room of that type, otherwise null
            return project.rooms.firstOrNull {
                Furnish.styleForName(it.name) == wantedStyle && !(it.name.lowercase(Locale.ROOT) == "room" && wantedStyle == "studio")
            }
        }
        if (project.rooms.isEmpty()) return null
        // Nothing specified: pick a room whose name is mentioned, else the first room
        return project.rooms.firstOrNull { r ->
            val first = r.name.lowercase(Locale.ROOT).split(" ").firstOrNull() ?: return@firstOrNull false
            first.length > 2 && lower.contains(first)
        } ?: if (fallbackFirst) project.rooms.first() else null
    }

    private fun findPlacedItem(project: Project, t: String): PlacedItem? {
        val lower = t.lowercase(Locale.ROOT)
        // exact catalog name mention first
        val sorted = Catalog.items.sortedByDescending { it.name.length }
        for (c in sorted) {
            if (lower.contains(c.name.lowercase(Locale.ROOT))) {
                project.items.lastOrNull { it.catalogId == c.id }?.let { return it }
                // synonym fallback with same catalog item
            }
        }
        val ci = Catalog.findByName(removeRoomPhrase(lower).replace(Regex("\\b(the|a|an|my|of|from|in|to)\\b"), " ").trim())
        if (ci != null) project.items.lastOrNull { it.catalogId == ci.id }?.let { return it }
        // match by stored item name
        return project.items.lastOrNull { lower.contains(it.name.lowercase(Locale.ROOT)) }
    }

    private fun makePlaced(item: CatalogItem, x: Float, y: Float, rotation: Float, colorIndex: Int): PlacedItem =
        PlacedItem(
            catalogId = item.id, name = item.name, x = x, y = y, rotation = rotation,
            w = item.w, d = item.d, h = item.h, color = item.colors[colorIndex % item.colors.size]
        )

    private fun findOpening(project: Project, t: String): Opening? {
        val lower = t.lowercase(Locale.ROOT)
        val wantsWindow = lower.contains("window")
        val wantsDoor = lower.contains("door")
        if (!wantsWindow && !wantsDoor) return null
        val room = pickRoom(project, t, null)
        val pool = project.openings.filter { o ->
            (room == null || o.roomId == room.id) &&
                ((wantsWindow && o.kind == "window") || (wantsDoor && o.kind != "window"))
        }
        return pool.lastOrNull()
    }

    private fun wallLabel(wall: Int): String = when (wall) {
        0 -> "top"; 1 -> "right"; 2 -> "bottom"; else -> "left"
    }

    private fun colorWord(t: String): String {
        val words = listOf("white", "ivory", "cream", "peach", "blush", "rose", "coral", "terracotta", "mustard", "sky", "ocean", "teal", "mint", "sage", "olive", "lavender", "lilac", "sand", "beige", "slate", "charcoal", "graphite", "navy", "blue", "green", "pink", "purple", "gray", "grey", "dark", "orange", "yellow", "red", "gold", "silver")
        return words.firstOrNull { t.contains(it) } ?: "new color"
    }

    private fun removeRoomPhrase(t: String): String {
        var s = t
        val styles = listOf("living room", "bedroom", "bed room", "kitchen", "bathroom", "corridor", "hallway", "office", "studio", "kids room", "dining room", "dressing room", "terrace", "balcony", "nursery", "room")
        styles.forEach { s = s.replace(Regex("\\b(to|in|into|inside|of) (the |my )?$it\\b"), " ") }
        return s
    }

    private fun stripRoomWords(t: String): String {
        var s = t
        listOf("living room", "bedroom", "bed room", "kitchen", "bathroom", "corridor", "hallway", "office", "studio", "kids room", "dining room", "dressing room", "terrace", "balcony", "nursery", "room").forEach {
            s = s.replace(it, " ")
        }
        return s
    }

    private fun String.regexItem(): String? {
        // look for catalog names inside the text
        val s = lowercase(Locale.ROOT)
        return Catalog.items.sortedByDescending { it.name.length }
            .firstOrNull { s.contains(it.name.lowercase(Locale.ROOT)) }?.name
    }

    private fun Float.format1(): String {
        val whole = this.toInt()
        val dec = ((this - whole) * 10).toInt().coerceIn(0, 9)
        return if (dec == 0) "$whole" else "$whole.$dec"
    }

    // ---------------------------------------------------------------------
    // Optional cloud LLM (OpenAI-compatible chat completions)
    // ---------------------------------------------------------------------

    private fun splitRemote(raw: String): Pair<String, List<String>> {
        val reply = StringBuilder()
        val actions = mutableListOf<String>()
        raw.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("CMD:", ignoreCase = true)) {
                trimmed.substring(4).split("|").forEach { cmd ->
                    val c = cmd.trim()
                    if (c.isNotEmpty()) actions.add(c)
                }
            } else {
                if (reply.isNotEmpty()) reply.append("\n")
                reply.append(line)
            }
        }
        return reply.toString().trim() to actions
    }

    private fun projectSummary(project: Project): String {
        if (project.rooms.isEmpty()) return "No rooms yet."
        return project.rooms.joinToString("; ") { r ->
            val items = project.items.filter { it.floor == r.floor && it.x >= r.x && it.x <= r.x + r.w && it.y >= r.y && it.y <= r.y + r.h }
            val ops = project.openings.count { it.roomId == r.id }
            "${r.name} ${(r.w / 100).format1()}x${(r.h / 100).format1()}m, $ops openings (${items.joinToString(", ") { it.name }.ifBlank { "empty" }})"
        }
    }

    private data class CloudResult(val text: String? = null, val error: String? = null)

    /** Accepts either a full chat-completions URL or a base URL such as https://api.openai.com/v1 */
    private fun normalizeEndpoint(raw: String): String {
        var u = raw.trim().trimEnd('/')
        if (u.isEmpty()) u = "https://api.openai.com/v1"
        if (u.endsWith("/chat/completions")) return u
        if (u.endsWith("/v1") || u.endsWith("/openai/v1") || u.contains("/v1/")) return "$u/chat/completions"
        return "$u/v1/chat/completions"
    }

    private suspend fun askCloud(
        settings: AiSettings,
        project: Project,
        history: List<AssistantMessage>,
        input: String
    ): CloudResult = withContext(Dispatchers.IO) {
        try {
            val url = URL(normalizeEndpoint(settings.endpoint))
            val isOpenRouter = url.host.contains("openrouter.ai", ignoreCase = true)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 60000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer ${settings.apiKey.trim()}")
                if (isOpenRouter) {
                    setRequestProperty("HTTP-Referer", "https://smartaifloorplanner.app")
                    setRequestProperty("X-Title", "Chettriz Smart AI Floor Planner")
                }
            }
            val catalogList = Catalog.items.joinToString(", ") { it.name }
            val system = "You are the built-in free AI assistant of Chettriz Smart AI Floor Planner, a home design app with a 2D floor plan editor and 3D view. " +
                "Be concise and friendly (max 3 short sentences). " +
                "Current project: ${project.name}. Rooms: ${projectSummary(project)}. " +
                "You can control the app by adding ONE final line starting with 'CMD: ' with commands separated by ' | '. " +
                "Commands: add <item> to <room> (item may be a door/window/stairs/structure/outdoor item); remove <item>; design <room>; design a <style> 2BHK apartment (studio/1BHK/2BHK/3BHK/4BHK/duplex/villa); design a 12x14 <room> in <style> style; makeover in <style> style; refurnish in <style> style; analyze plan; add room <name> (bedroom, living room, kitchen, bathroom, office, corridor); add floor; flip doors outward|inward; flip door hinge; add partition wall; add label <text>; walls <color>; floor <color|wood|tile|carpet|marble|terrazzo|herringbone>; resize <room> <W>x<H> m; rotate <item>; add curved partition wall; add dimension; roof on|off|gabled|hip|shed|flat|pitch 40|overhang 40cm; lighting day|golden|night|studio|cozy; clear items; clear all. " +
                "Only add a CMD line when the user asks for an edit. " +
                "Catalog items: $catalogList."
            val messages = JSONArray()
            messages.put(JSONObject().put("role", "system").put("content", system))
            history.takeLast(10).forEach { m ->
                messages.put(JSONObject().put("role", if (m.fromUser) "user" else "assistant").put("content", m.text))
            }
            messages.put(JSONObject().put("role", "user").put("content", input))
            val body = JSONObject()
                .put("model", settings.model.ifBlank { "gpt-4o-mini" })
                .put("messages", messages)
                .put("temperature", 0.4)
            conn.outputStream.use { os ->
                OutputStreamWriter(os, Charsets.UTF_8).use { it.write(body.toString()) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            } ?: ""
            conn.disconnect()
            if (code !in 200..299) {
                val apiMsg = try {
                    JSONObject(text).optJSONObject("error")?.optString("message")
                } catch (_: Exception) { null }
                val detail = apiMsg?.takeIf { it.isNotBlank() } ?: text.take(220)
                return@withContext CloudResult(error = "HTTP $code${if (detail.isNotBlank()) ": $detail" else ""}")
            }
            val json = JSONObject(text)
            val choices = json.optJSONArray("choices") ?: return@withContext CloudResult(error = "Response had no choices")
            val first = choices.optJSONObject(0) ?: return@withContext CloudResult(error = "Response had no choices")
            val msgObj = first.optJSONObject("message") ?: return@withContext CloudResult(error = "Response had no message")
            val content = msgObj.optString("content", "")
            if (content.isBlank()) CloudResult(error = "Model returned an empty message")
            else CloudResult(text = content)
        } catch (e: Exception) {
            CloudResult(error = e.message ?: e.javaClass.simpleName)
        }
    }
}
