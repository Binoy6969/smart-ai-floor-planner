package com.smartaifloorplanner.app.data

import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * One curated design style. Every colour, note and layout is original to Chettriz Smart AI Floor Planner
 * and generated procedurally on-device — no third-party content or assets.
 */
data class StylePreset(
    val id: String,
    val name: String,
    val emoji: String,
    val tagline: String,
    val wall: Int,
    val floorType: String,
    val floorColor: Int,
    val palette: List<Int>,
    val seats: List<Int>,
    val linen: Int,
    val rug: Int,
    val accent: Int,
    val note: String,
    val defaultRoom: String = "living"
)

/** Result of an offline "AI plan check" — a transparent, rule-based design review. */
data class PlanInsight(
    val score: Int,
    val grade: String,
    val headline: String,
    val tips: List<String>,
    val stats: List<Pair<String, String>>,
    /** Rule-based sub-scores (0–100) shown as bars in AI Studio and on request. */
    val breakdown: List<Pair<String, Int>> = emptyList()
)

/**
 * Original, deterministic offline "AI" design engine:
 *  - natural-language prompt -> single room or full BHK layout (studio, 1-4 BHK, duplex, villa)
 *  - coherent style makeovers
 *  - plan analysis / feedback
 * All calculations are local, instant and free.
 */
object AiDesigner {

    val styles: List<StylePreset> = listOf(
        StylePreset(
            "modern", "Modern", "🏙️", "Clean lines, warm neutrals, brass accents.",
            0xFFF1F3F6.toInt(), "Wood", 0xFFC9A77C.toInt(),
            listOf(0xFF2F3640.toInt(), 0xFFF7F3EE.toInt(), 0xFFC9A227.toInt(), 0xFF8FA98F.toInt(), 0xFF274060.toInt()),
            listOf(0xFF2F3640.toInt(), 0xFF8D6E63.toInt(), 0xFFF7F3EE.toInt(), 0xFF8FA98F.toInt(), 0xFF274060.toInt()),
            0xFFE8E2D9.toInt(), 0xFFDDD8D0.toInt(), 0xFFC9A227.toInt(),
            "Layer a charcoal anchor with warm wood, cream textiles and a single brass accent. Keep sightlines open and light the room in three layers (ambient, task, accent)."
        ),
        StylePreset(
            "scandinavian", "Scandinavian", "🌿", "Light oak, soft sage, hygge comfort.",
            0xFFFAF8F5.toInt(), "Wood", 0xFFE8D5B7.toInt(),
            listOf(0xFFFFFFFF.toInt(), 0xFFE6DCCF.toInt(), 0xFFD2B48C.toInt(), 0xFFA8BFA5.toInt(), 0xFF2B2B2B.toInt()),
            listOf(0xFFD2B48C.toInt(), 0xFFC9CDD2.toInt(), 0xFFA8BFA5.toInt(), 0xFFF2EFE9.toInt(), 0xFF2B2B2B.toInt()),
            0xFFF3EFE8.toInt(), 0xFFE3DACD.toInt(), 0xFFA8BFA5.toInt(),
            "Maximise daylight with pale walls, light oak floors and wool throws. A sage cushion, one large plant and a soft rug keep the palette calm but warm."
        ),
        StylePreset(
            "minimal", "Minimalist", "◻️", "Calm, uncluttered, only the essentials.",
            0xFFF5F4F0.toInt(), "Concrete", 0xFFD8D5CF.toInt(),
            listOf(0xFFFFFFFF.toInt(), 0xFFC8C3BA.toInt(), 0xFF3A3A3A.toInt(), 0xFFB89C7D.toInt(), 0xFF7C8B6F.toInt()),
            listOf(0xFFC8C3BA.toInt(), 0xFFF5F4F0.toInt(), 0xFF3A3A3A.toInt(), 0xFFB89C7D.toInt(), 0xFF7C8B6F.toInt()),
            0xFFECEAE4.toInt(), 0xFFDCD9D1.toInt(), 0xFF7C8B6F.toInt(),
            "Stick to a tight five-colour palette, hide storage behind handle-less fronts and choose sculptural furniture with quiet texture. Let empty space breathe."
        ),
        StylePreset(
            "industrial", "Industrial", "🏭", "Raw concrete, black steel, cognac leather.",
            0xFFD9D4CC.toInt(), "Concrete", 0xFFA9A49B.toInt(),
            listOf(0xFF3B3B3B.toInt(), 0xFFB87333.toInt(), 0xFF8C7B6B.toInt(), 0xFFA31621.toInt(), 0xFFD9D4CC.toInt()),
            listOf(0xFF3B3B3B.toInt(), 0xFF8C4A2F.toInt(), 0xFF6D4C41.toInt(), 0xFFA31621.toInt(), 0xFFD9D4CC.toInt()),
            0xFFC9C1B6.toInt(), 0xFF8C7B6B.toInt(), 0xFFB87333.toInt(),
            "Expose concrete floors, pair black metal frames with cognac leather and add warm vintage-bulb lighting. One brick-red or rust accent stops the grey feeling cold."
        ),
        StylePreset(
            "japandi", "Japandi", "🎋", "Japanese calm meets Nordic craft.",
            0xFFF1EDE6.toInt(), "Wood", 0xFFD9C3A5.toInt(),
            listOf(0xFFE7E1D8.toInt(), 0xFFB8A58C.toInt(), 0xFF4A4A45.toInt(), 0xFF8A9A7B.toInt(), 0xFF2E3A36.toInt()),
            listOf(0xFFB8A58C.toInt(), 0xFF4A4A45.toInt(), 0xFF8A9A7B.toInt(), 0xFFE7E1D8.toInt(), 0xFF2E3A36.toInt()),
            0xFFEFE9DF.toInt(), 0xFFD9D2C5.toInt(), 0xFF8A9A7B.toInt(),
            "Balance low-profile oak furniture with charcoal accents, linen textiles and one sculptural branch or plant. Keep surfaces sparse and let negative space do the work."
        ),
        StylePreset(
            "bohemian", "Bohemian", "🧶", "Terracotta, teal, cane and layered textiles.",
            0xFFF6EDE1.toInt(), "Wood", 0xFFC99B6B.toInt(),
            listOf(0xFFD98E73.toInt(), 0xFFE9C46A.toInt(), 0xFF2A9D8F.toInt(), 0xFF8E5B3E.toInt(), 0xFFF4F1DE.toInt()),
            listOf(0xFFD98E73.toInt(), 0xFFE9C46A.toInt(), 0xFF2A9D8F.toInt(), 0xFF8E5B3E.toInt(), 0xFFC99B6B.toInt()),
            0xFFF4F1DE.toInt(), 0xFFB5654A.toInt(), 0xFF2A9D8F.toInt(),
            "Mix patterns fearlessly inside a terracotta–mustard–teal palette. Add cane, a vintage rug, layered throws and plenty of plants for a collected, lived-in feel."
        ),
        StylePreset(
            "luxury", "Luxury", "💎", "Marble, velvet, gold and quiet drama.",
            0xFFEFE9DF.toInt(), "Marble", 0xFFE9E4DC.toInt(),
            listOf(0xFF1C1B1A.toInt(), 0xFFC9A227.toInt(), 0xFF6D1F2B.toInt(), 0xFFE8DCC7.toInt(), 0xFF2E4057.toInt()),
            listOf(0xFF2F4F4F.toInt(), 0xFFC9A227.toInt(), 0xFF6D1F2B.toInt(), 0xFFE8DCC7.toInt(), 0xFF1C1B1A.toInt()),
            0xFFF0EADF.toInt(), 0xFFD6C7B2.toInt(), 0xFFC9A227.toInt(),
            "Use marble floors, jewel-tone velvet, brushed gold and a statement chandelier on a calm cream base. Limit each room to two showpiece moments so the scheme stays elegant."
        ),
        StylePreset(
            "indian", "Indian", "🪔", "Marble, teak, marigold and heritage craft.",
            0xFFF6E7C8.toInt(), "Marble", 0xFFE8DCC7.toInt(),
            listOf(0xFF7B2D26.toInt(), 0xFFD4A017.toInt(), 0xFF0F6B6B.toInt(), 0xFFFFF8E7.toInt(), 0xFF5B3A29.toInt()),
            listOf(0xFF7B2D26.toInt(), 0xFFD4A017.toInt(), 0xFF0F6B6B.toInt(), 0xFF5B3A29.toInt(), 0xFFFFF8E7.toInt()),
            0xFFF7EBD3.toInt(), 0xFF9C3D2E.toInt(), 0xFFD4A017.toInt(),
            "Pair marble floors with teak furniture, maroon and mustard textiles, brass lamps and one teal accent. Handcrafted detail and warm pools of light make the space feel festive yet grounded."
        ),
        StylePreset(
            "coastal", "Coastal", "🌊", "Whitewashed wood, ocean blue, sandy linen.",
            0xFFF3F9FB.toInt(), "Wood", 0xFFDCC8A8.toInt(),
            listOf(0xFF1F3A5F.toInt(), 0xFF8ECAE6.toInt(), 0xFFEADBC8.toInt(), 0xFFF28482.toInt(), 0xFFFFFFFF.toInt()),
            listOf(0xFFF7F4EF.toInt(), 0xFF8ECAE6.toInt(), 0xFF1F3A5F.toInt(), 0xFFF28482.toInt(), 0xFFEADBC8.toInt()),
            0xFFF6F2E9.toInt(), 0xFFD9E6EC.toInt(), 0xFF1F3A5F.toInt(),
            "Keep walls airy, choose washed wood and linen slipcovers, and anchor with navy or coral accents. Mirrors bounce the light while plants and a jute rug add texture."
        ),
        StylePreset(
            "midcentury", "Mid-Century", "🪑", "Walnut, mustard, olive and burnt orange.",
            0xFFF2EADF.toInt(), "Wood", 0xFFC08A5E.toInt(),
            listOf(0xFFD4A017.toInt(), 0xFF6B705C.toInt(), 0xFFC75B39.toInt(), 0xFF5B3A29.toInt(), 0xFFF2EADF.toInt()),
            listOf(0xFFC75B39.toInt(), 0xFFD4A017.toInt(), 0xFF6B705C.toInt(), 0xFF5B3A29.toInt(), 0xFFF2EADF.toInt()),
            0xFFEAE0D0.toInt(), 0xFFB98B5E.toInt(), 0xFFC75B39.toInt(),
            "Choose tapered-leg walnut furniture, a mustard sofa and burnt-orange cushions with olive accents. A sculptural floor lamp and geometric rug lock in the retro mood."
        ),
        StylePreset(
            "kids", "Kids", "🧸", "Playful pastels built for play and learning.",
            0xFFFFF4E0.toInt(), "Wood", 0xFFEAD7B7.toInt(),
            listOf(0xFF7EC8E3.toInt(), 0xFFFF8A80.toInt(), 0xFFFFD166.toInt(), 0xFF9FE2BF.toInt(), 0xFFB388EB.toInt()),
            listOf(0xFF7EC8E3.toInt(), 0xFFFF8A80.toInt(), 0xFFFFD166.toInt(), 0xFF9FE2BF.toInt(), 0xFFB388EB.toInt()),
            0xFFBEE3F0.toInt(), 0xFFFFE19A.toInt(), 0xFFFF8A80.toInt(),
            "Use rounded, safe furniture, a low bed or crib, toy storage at child height and a washable rug in playful colours. Keep one calm wall so the toys can be the stars.",
            defaultRoom = "kids"
        ),
        StylePreset(
            "outdoor", "Outdoor", "🌴", "Terrace living with teak, greens and shade.",
            0xFFEAF2E3.toInt(), "Concrete", 0xFFC9C4BA.toInt(),
            listOf(0xFF4C8C4A.toInt(), 0xFFC46A4A.toInt(), 0xFFE6D5B8.toInt(), 0xFF8B6B4A.toInt(), 0xFF8ECAE6.toInt()),
            listOf(0xFF8B6B4A.toInt(), 0xFF4C8C4A.toInt(), 0xFFC46A4A.toInt(), 0xFFE6D5B8.toInt(), 0xFF8ECAE6.toInt()),
            0xFFF0EAD8.toInt(), 0xFFB9C4A8.toInt(), 0xFF4C8C4A.toInt(),
            "Use weather-ready teak and concrete, shade with a parasol or pergola, and layer planters, loungers and warm festoon-style lighting for evenings.",
            defaultRoom = "terrace"
        )
    )

    private val defaultStyle: StylePreset get() = styles.first()

    private val styleKeywords: List<Pair<String, List<String>>> = listOf(
        "scandinavian" to listOf("scandinavian", "scandi", "nordic", "hygge"),
        "midcentury" to listOf("mid-century", "midcentury", "mid century", "retro", "sixties", "60s"),
        "bohemian" to listOf("bohemian", "boho", "eclectic"),
        "industrial" to listOf("industrial", "loft style", "warehouse", "factory"),
        "luxury" to listOf("luxury", "luxurious", "luxe", "glam", "glamorous", "opulent", "high-end", "premium style"),
        "indian" to listOf("indian", "desi", "heritage", "ethnic", "traditional indian", "rajasthani", "marigold"),
        "coastal" to listOf("coastal", "beach", "seaside", "mediterranean", "hamptons", "nautical"),
        "japandi" to listOf("japandi", "wabi-sabi", "wabi sabi", "zen style"),
        "minimal" to listOf("minimal", "minimalist", "minimalism", "less is more"),
        "modern" to listOf("modern", "contemporary", "urban", "sleek"),
        "kids" to listOf("playful style", "kids style", "nursery style", "pastel"),
        "outdoor" to listOf("outdoor style", "tropical", "resort style", "garden style", "terrace style")
    )

    private val seatingIds = setOf(
        "sofa", "armchair", "dining_chair", "office_chair", "stool", "bench",
        "rocking_chair", "lounger", "garden_bench", "cushion", "pouf"
    )
    private val bedIds = setOf("double_bed", "single_bed", "bunk_bed", "crib")
    private val accentIds = setOf("curtains", "painting", "rug", "cushion", "vase", "sculpture")
    private val lightIds = setOf(
        "floor_lamp", "table_lamp", "pendant_lamp", "ceiling_lamp", "chandelier",
        "wall_sconce", "strip_light"
    )
    private val keepDuringMakeover = setOf(
        "stairs", "stairs_small", "stairs_spiral", "pool", "fire_pit", "column", "railing",
        "beam", "elevator", "fireplace", "arch", "passageway",
        "terrace_deck", "rooftop_parapet", "rooftop_pergola", "solar_panel", "water_tank", "skylight"
    )

    // ------------------------------------------------------------------ style lookup

    fun style(id: String?): StylePreset? =
        styles.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) || it.name.equals(id?.trim(), ignoreCase = true) }

    fun detectStyle(text: String): StylePreset? {
        val lower = text.lowercase(Locale.ROOT)
        for ((id, words) in styleKeywords) {
            if (words.any { lower.contains(it) }) return style(id)
        }
        return null
    }

    /** Closest preset by wall/floor colours — used for moodboards and default makeovers. */
    fun bestStyleFor(project: Project): StylePreset {
        val rooms = project.rooms
        if (rooms.isEmpty()) return defaultStyle
        fun dist(a: Int, b: Int): Double {
            val dr = ((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)
            val dg = ((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)
            val db = (a and 0xFF) - (b and 0xFF)
            return (dr * dr + dg * dg + db * db).toDouble()
        }
        return styles.minByOrNull { st ->
            rooms.sumOf { r ->
                dist(r.wallColor, st.wall) * 1.0 + dist(r.floorColor, st.floorColor) * 0.45 +
                    if (r.floorType.equals(st.floorType, ignoreCase = true)) 0.0 else 900.0
            }
        } ?: defaultStyle
    }

    // ------------------------------------------------------------------ prompt parsing

    data class Brief(
        val style: StylePreset,
        val homeType: String?,
        val galleryId: String?,
        val roomStyle: String,
        val roomName: String,
        val widthCm: Float?,
        val heightCm: Float?,
        val areaM2: Float?,
        val roof: Boolean,
        val budget: String?,
        val styleExplicit: Boolean = false,
        /** Extra requirements detected in the brief: pooja, study, balcony, parking, pet, accessible, vastu, fengshui. */
        val needs: Set<String> = emptySet(),
        val familySize: Int? = null
    )

    fun detectRoomStyle(text: String): String? {
        val lower = text.lowercase(Locale.ROOT)
        return when {
            Regex("\\b(pooja room|pooja|puja room|puja|prayer room|mandir|pooja mandir|meditation room)\\b").containsMatchIn(lower) -> "pooja"
            Regex("\\b(parking|garage|car porch|car park)\\b").containsMatchIn(lower) -> "parking"
            Regex("\\b(kids|kid|nursery|child|children|baby|toddler)\\b").containsMatchIn(lower) -> "kids"
            Regex("\\b(dining room|dining hall|dining area|dining)\\b").containsMatchIn(lower) && !lower.contains("kitchen") -> "dining"
            Regex("\\b(dressing|walk[- ]in closet|closet|wardrobe room)\\b").containsMatchIn(lower) -> "dressing"
            Regex("\\b(terrace|rooftop|roof terrace|sky deck|balcony|patio|garden|deck|outdoor|poolside)\\b").containsMatchIn(lower) -> "terrace"
            Regex("\\b(living|lounge|family room|drawing room|sitting room)\\b").containsMatchIn(lower) -> "living"
            Regex("\\b(bedroom|bed room|master bed|guest bed|bed)\\b").containsMatchIn(lower) -> "bedroom"
            Regex("\\b(kitchen|pantry|kitchenette)\\b").containsMatchIn(lower) -> "kitchen"
            Regex("\\b(bathroom|bath|toilet|washroom|wc|ensuite|powder room)\\b").containsMatchIn(lower) -> "bathroom"
            Regex("\\b(office|study|workspace|work room|cabin)\\b").containsMatchIn(lower) -> "office"
            Regex("\\b(corridor|hallway|hall|entrance|entry|foyer|lobby|passage)\\b").containsMatchIn(lower) -> "corridor"
            Regex("\\b(studio)\\b").containsMatchIn(lower) -> "studio"
            else -> null
        }
    }

    private fun roomLabelFor(style: String, lower: String): String = when (style) {
        "pooja" -> "Pooja Room"
        "parking" -> "Parking"
        "kids" -> "Kids Room"
        "dining" -> "Dining Room"
        "dressing" -> "Dressing Room"
        "terrace" -> when {
            lower.contains("rooftop") || lower.contains("roof terrace") || lower.contains("sky deck") -> "Rooftop Terrace"
            lower.contains("balcony") -> "Balcony"
            else -> "Terrace"
        }
        "living" -> "Living Room"
        "bedroom" -> "Master Bedroom"
        "kitchen" -> "Kitchen"
        "bathroom" -> "Bathroom"
        "office" -> if (Regex("\\b(study|reading|library|homework)\\b").containsMatchIn(lower)) "Study Room" else "Home Office"
        "corridor" -> if (lower.contains("hall")) "Hallway" else "Corridor"
        "studio" -> "Studio"
        else -> "Room"
    }

    private fun defaultRoomSize(style: String): Pair<Float, Float> = when (style) {
        "pooja" -> 240f to 220f
        "parking" -> 360f to 560f
        "bedroom" -> 420f to 400f
        "kitchen" -> 380f to 320f
        "bathroom" -> 260f to 240f
        "office" -> 360f to 320f
        "kids" -> 360f to 340f
        "dining" -> 440f to 380f
        "dressing" -> 300f to 280f
        "terrace" -> 480f to 360f
        "corridor" -> 560f to 180f
        "studio" -> 460f to 420f
        else -> 480f to 420f
    }

    private fun parseAreaM2(lower: String): Float? {
        Regex("(\\d+(?:\\.\\d+)?)\\s*(?:sq\\.?\\s*ft|sqft|square\\s*feet|square\\s*foot|sft)\\b").find(lower)?.let {
            it.groupValues[1].toFloatOrNull()?.let { v -> return v * 0.092903f }
        }
        Regex("(\\d+(?:\\.\\d+)?)\\s*(?:sq\\.?\\s*m|sqm|square\\s*met(?:er|re)s?|m2|m²)\\b").find(lower)?.let {
            it.groupValues[1].toFloatOrNull()?.let { v -> return v }
        }
        return null
    }

    /** Parse explicit W x H dimensions and normalize to centimetres. */
    private fun parseDims(lower: String): Pair<Float, Float>? {
        val m = Regex("(\\d+(?:\\.\\d+)?)\\s*(m|ft|feet|foot|meter|meters|metre|metres|cm)?\\s*(?:x|×|by)\\s*(\\d+(?:\\.\\d+)?)\\s*(m|ft|feet|foot|meter|meters|metre|metres|cm)?")
            .find(lower) ?: return null
        val a = m.groupValues[1].toFloatOrNull() ?: return null
        val b = m.groupValues[3].toFloatOrNull() ?: return null
        if (a <= 0f || b <= 0f) return null
        val unit = m.groupValues[2].ifBlank { m.groupValues[4] }.lowercase(Locale.ROOT)
        val factor = when {
            unit.startsWith("ft") || unit.startsWith("feet") || unit.startsWith("foot") -> 30.48f
            unit == "cm" -> 1f
            unit.startsWith("m") -> 100f
            max(a, b) > 60f -> 1f            // already centimetres
            max(a, b) > 8f -> 30.48f         // likely feet (e.g. 12x10)
            else -> 100f                     // metres (e.g. 4x5 or 3.5x4)
        }
        return (a * factor).coerceIn(150f, 2500f) to (b * factor).coerceIn(150f, 2500f)
    }

    fun isWholeHomeRequest(text: String): Boolean {
        val lower = text.lowercase(Locale.ROOT)
        if (Regex("\\b[1-4]\\s*-?\\s*bhk\\b").containsMatchIn(lower)) return true
        if (Regex("\\b(studio\\s+(?:apartment|flat|home|unit|suite)|[1-4]\\s*-?\\s*(?:bedroom|bed)s?\\s+(?:apartment|flat|home|house|layout|plan)|(?:apartment|flat|home|house)\\s+with\\s+[1-4]\\s*-?\\s*(?:bedrooms?|beds?))\\b").containsMatchIn(lower)) return true
        if (Regex("\\b(duplex|villa|bungalow|farmhouse|full home|entire home|whole home|complete home|full house|entire house|two[- ]storey|two[- ]story|2[- ]storey|2[- ]story|2[- ]floor)\\b").containsMatchIn(lower)) return true
        if (Regex("\\b(apartment|flat|house|home)\\b").containsMatchIn(lower) &&
            (detectRoomStyle(lower) == null ||
                Regex("\\b(?:with|plus|and|having|including)\\s+(?:a\\s+|an\\s+)?(?:home office|office|pooja room|pooja|puja|prayer|study room|study|balcony|rooftop|roof terrace|parking|garage|garden|terrace|pet|wheelchair)\\b").containsMatchIn(lower))
        ) return true
        return false
    }

    fun parse(prompt: String, styleOverride: String? = null): Brief {
        val lower = prompt.lowercase(Locale.ROOT)
        val detectedLook = style(styleOverride) ?: detectStyle(lower)
        val styleExplicit = detectedLook != null
        val roomStyle = detectRoomStyle(lower) ?: detectedLook?.defaultRoom ?: "living"
        val style = detectedLook ?: when (roomStyle) {
            "kids" -> style("kids")
            "terrace" -> style("outdoor")
            else -> null
        } ?: defaultStyle

        val noRoof = Regex("\\b(no|without|skip|remove|detach)\\s+(?:the\\s+)?(?:roof|gable)\\b").containsMatchIn(lower)
        val roof = !noRoof && Regex("\\b(roof|gable|villa|bungalow|farmhouse|duplex|two[- ]storey|two[- ]story|2[- ]storey|2[- ]story|house|full home|entire home|whole home)\\b").containsMatchIn(lower)

        val areaM2 = parseAreaM2(lower)
        val budget = when {
            Regex("\\b(budget|economy|cheap|low[- ]cost|affordable|saver)\\b").containsMatchIn(lower) -> "Budget"
            Regex("\\b(luxury|premium|high[- ]end|no budget|unlimited)\\b").containsMatchIn(lower) -> "Premium"
            Regex("\\b(mid[- ]range|standard|value)\\b").containsMatchIn(lower) -> "Standard"
            else -> null
        }

        val galleryId = when {
            Regex("\\b(duplex|two[- ]storey|two[- ]story|2[- ]storey|2[- ]story|2[- ]floor|two floor|two-storey)\\b").containsMatchIn(lower) -> "duplex"
            Regex("\\b(villa|bungalow|farmhouse)\\b").containsMatchIn(lower) -> "terrace_villa"
            Regex("\\b(cafe|café|coffee shop|coffee house|restaurant|bistro|bakery)\\b").containsMatchIn(lower) -> "cafe"
            Regex("\\b(yoga|wellness centre|wellness center|pilates)\\b").containsMatchIn(lower) -> "yoga_studio"
            Regex("\\b(hotel|boutique suite|guest suite|homestay|resort suite)\\b").containsMatchIn(lower) -> "hotel_suite"
            else -> null
        }

        var homeType: String? = null
        if (galleryId == null) {
            val bhk = Regex("\\b([1-4])\\s*-?\\s*bhk\\b").find(lower)?.groupValues?.get(1)?.toIntOrNull()
            val bedrooms = Regex("\\b([1-4])\\s*-?\\s*(?:bedroom|bed|bhk)s?\\b").find(lower)?.groupValues?.get(1)?.toIntOrNull()
            val rawRoomStyle = detectRoomStyle(lower)
            homeType = when {
                bhk != null -> "${bhk}bhk"
                bedrooms != null && Regex("\\b(apartment|flat|home|house|layout|plan)\\b").containsMatchIn(lower) -> "${bedrooms}bhk"
                Regex("\\bstudio\\s+(apartment|flat|home|unit|suite)\\b").containsMatchIn(lower) -> "studio"
                Regex("\\b(full home|entire home|whole home|complete home|full house|entire house|full apartment|whole apartment|family home|family house|home with|house with|apartment with|flat with|home for)\\b").containsMatchIn(lower) -> "2bhk"
                Regex("\\b(apartment|flat)\\b").containsMatchIn(lower) && rawRoomStyle == null -> "2bhk"
                Regex("\\b(dream home|my home|a home|new home|our home|house plan|home plan)\\b").containsMatchIn(lower) && rawRoomStyle == null -> "2bhk"
                else -> null
            }
        }

        val roomName = roomLabelFor(roomStyle, lower)

        // Lifestyle requirements (all built locally as extra rooms / furnishings)
        val needs = mutableSetOf<String>()
        if (Regex("\\b(pooja|puja|prayer room|mandir|pooja room|puja room|meditation room)\\b").containsMatchIn(lower)) needs.add("pooja")
        if (Regex("\\b(study room|study|library|reading room|work from home|wfh|home office)\\b").containsMatchIn(lower) ||
            Regex("\\b(?:with|plus|and|having|including)\\s+(?:a\\s+|an\\s+)?office\\b").containsMatchIn(lower)) needs.add("study")
        if (Regex("\\b(balcony|sit[- ]out|rooftop|roof terrace|sky deck|garden|patio|deck)\\b").containsMatchIn(lower)) needs.add("balcony")
        if (Regex("\\b(rooftop|roof terrace|sky deck)\\b").containsMatchIn(lower)) needs.add("rooftop")
        if (Regex("\\b(parking|garage|car porch|car park|ev charger|ev charging)\\b").containsMatchIn(lower)) needs.add("parking")
        if (Regex("\\b(pet|pets|pet[- ]friendly|dog|cat|puppy|kitten)\\b").containsMatchIn(lower)) needs.add("pet")
        if (Regex("\\b(wheelchair|accessible|accessibility|elderly|senior[- ]friendly|barrier[- ]free|handicap|old age)\\b").containsMatchIn(lower)) needs.add("accessible")
        if (Regex("\\b(vastu|vaastu)\\b").containsMatchIn(lower)) needs.add("vastu")
        if (Regex("\\b(feng ?shui|fengshui)\\b").containsMatchIn(lower)) needs.add("fengshui")
        val familySize = Regex("\\b(?:family of|for a family of|family size(?: of)?|home for|family of size)\\s*(\\d{1,2})\\b").find(lower)?.groupValues?.get(1)?.toIntOrNull()
            ?: Regex("\\b(\\d{1,2})\\s*(?:people|persons|members|family members|of us)\\b").find(lower)?.groupValues?.get(1)?.toIntOrNull()

        var dims: Pair<Float, Float>? = null
        if (homeType == null && galleryId == null) {
            val parsedDims = parseDims(lower)
            val (defW, defH) = defaultRoomSize(roomStyle)
            dims = when {
                parsedDims != null -> parsedDims
                areaM2 != null -> {
                    val factor = sqrt(areaM2 * 10000f / (defW * defH)).coerceIn(0.6f, 2.5f)
                    (defW * factor) to (defH * factor)
                }
                else -> null
            }
        }

        return Brief(
            style = style,
            homeType = homeType,
            galleryId = galleryId,
            roomStyle = roomStyle,
            roomName = roomName,
            widthCm = dims?.first,
            heightCm = dims?.second,
            areaM2 = areaM2,
            roof = roof,
            budget = budget,
            styleExplicit = styleExplicit,
            needs = needs,
            familySize = familySize
        )
    }

    // ------------------------------------------------------------------ public design API

    fun design(prompt: String, styleOverride: String? = null): Project {
        val text = prompt.trim().ifBlank { "Design a modern living room" }
        val brief = parse(text, styleOverride)

        brief.galleryId?.let { id ->
            val design = Gallery.designs.firstOrNull { it.id == id }
            if (design != null) {
                var p = Gallery.build(design)
                if (brief.styleExplicit) p = restyle(p, brief.style.id, replaceFurniture = false)
                if (brief.needs.isNotEmpty() || brief.familySize != null) p = applyNeeds(p, brief.needs, brief.familySize, brief.style)
                p = p.copy(
                    id = UUID.randomUUID().toString(),
                    name = if (brief.styleExplicit) "AI ${brief.style.name} ${design.name}" else "AI ${design.name}",
                    roofEnabled = id == "terrace_villa" || brief.roof,
                    template = "ai",
                    updatedAt = System.currentTimeMillis()
                )
                brief.areaM2?.let { target -> p = scaleToArea(p, target) }
                return p
            }
        }

        if (brief.homeType != null) {
            var p = layoutHome(brief.homeType, brief.style)
            if (brief.needs.isNotEmpty() || brief.familySize != null) p = applyNeeds(p, brief.needs, brief.familySize, brief.style)
            brief.areaM2?.let { target -> p = scaleToArea(p, target) }
            val budgetTag = brief.budget?.let { " · $it budget" } ?: ""
            return p.copy(
                name = "AI ${brief.style.name} ${homeTypeLabel(brief.homeType)}$budgetTag",
                roofEnabled = brief.roof,
                template = "ai",
                updatedAt = System.currentTimeMillis()
            )
        }

        val style = brief.roomStyle
        val (defW, defH) = defaultRoomSize(style)
        val room = Room(
            name = brief.roomName,
            x = 0f, y = 0f,
            w = brief.widthCm ?: defW,
            h = brief.heightCm ?: defH,
            floor = 0
        )
        val painted = paintRoom(room, brief.style)
        val items = tintItems(Furnish.designRoom(painted, style).map { it.copy(floor = 0) }, brief.style)
        val openings = Furnish.defaultOpenings(painted, style)
        val budgetTag = brief.budget?.let { " · $it budget" } ?: ""
        return Project(
            id = UUID.randomUUID().toString(),
            name = "AI ${brief.style.name} ${painted.name}$budgetTag",
            rooms = listOf(painted),
            items = items,
            openings = openings,
            wallHeight = 250f,
            wallThickness = 12f,
            updatedAt = System.currentTimeMillis(),
            template = "ai",
            floorCount = 1,
            roofEnabled = brief.roof
        )
    }

    private fun homeTypeLabel(type: String): String = when (type) {
        "studio" -> "Studio Apartment"
        "1bhk" -> "1BHK"
        "2bhk" -> "2BHK"
        "3bhk" -> "3BHK"
        "4bhk" -> "4BHK"
        else -> "Home"
    }

    // ------------------------------------------------------------------ style application

    private fun floorForRoom(style: StylePreset, roomName: String): Pair<String, Int> {
        val roomStyle = Furnish.styleForName(roomName)
        if (roomStyle == "parking") return "Concrete" to 0xFFB0BEC5.toInt()
        if (roomStyle == "pooja") return "Marble" to Finishes.defaultColor("Marble")
        val wet = roomStyle == "kitchen" || roomStyle == "bathroom"
        val type = if (wet && (style.floorType == "Wood" || style.floorType == "Carpet" || style.floorType == "Herringbone")) "Tile" else style.floorType
        return type to style.floorColor
    }

    /** Re-paint wall & floor colours and apply the style's finish. Other room fields are preserved. */
    fun paintRoom(room: Room, style: StylePreset): Room {
        val (type, color) = floorForRoom(style, room.name)
        return room.copy(wallColor = style.wall, floorType = type, floorColor = color)
    }

    private fun pick(list: List<Int>, key: String, seed: Int = 0): Int {
        if (list.isEmpty()) return 0xFF8D6E63.toInt()
        val h = abs(key.hashCode() * 31 + seed * 17)
        return list[h % list.size]
    }

    /** Recolour seating, beds, rugs, cushions, curtains and art with the style palette. */
    fun tintItems(items: List<PlacedItem>, style: StylePreset): List<PlacedItem> = items.map { item ->
        when {
            item.catalogId in seatingIds -> when (item.catalogId) {
                "dining_chair", "office_chair", "stool", "bench", "lounger", "garden_bench" -> item.copy(color = pick(style.seats, item.catalogId, 3))
                else -> item.copy(color = pick(style.seats, item.catalogId))
            }
            item.catalogId in bedIds -> item.copy(color = style.linen)
            item.catalogId == "rug" -> item.copy(color = style.rug)
            item.catalogId in accentIds -> item.copy(color = style.accent)
            else -> item
        }
    }

    /**
     * Apply a style makeover. When [replaceFurniture] is true, each room's loose furniture is
     * regenerated in the style and re-tinted (structural items like stairs, pools and columns are kept).
     */
    fun restyle(project: Project, styleId: String, replaceFurniture: Boolean, roomId: String? = null): Project {
        val st = style(styleId) ?: return project
        val targetRooms = project.rooms.filter { roomId == null || it.id == roomId }
        if (targetRooms.isEmpty()) return project
        val targetIds = targetRooms.map { it.id }.toSet()
        val roomsNew = project.rooms.map { r ->
            if (r.id in targetIds) paintRoom(r, st) else r
        }
        val newItems = mutableListOf<PlacedItem>()
        if (replaceFurniture) {
            fun roomOf(item: PlacedItem): Room? = project.rooms.firstOrNull { r ->
                r.floor == item.floor && item.x >= r.x && item.x <= r.x + r.w && item.y >= r.y && item.y <= r.y + r.h
            }
            // keep everything outside the rooms being restyled, plus structural pieces
            project.items.forEach { item ->
                val room = roomOf(item)
                val inTarget = room != null && room.id in targetIds
                if (!inTarget || item.catalogId in keepDuringMakeover) newItems.add(item)
            }
            roomsNew.forEach { room ->
                if (room.id !in targetIds) return@forEach
                val designed = Furnish.designRoom(room, Furnish.styleForName(room.name))
                    .map { it.copy(floor = room.floor) }
                newItems.addAll(tintItems(designed, st))
            }
        } else {
            val recolored = project.items.map { item ->
                val room = project.rooms.firstOrNull { r ->
                    r.floor == item.floor && item.x >= r.x && item.x <= r.x + r.w && item.y >= r.y && item.y <= r.y + r.h
                }
                if (roomId == null || (room != null && room.id in targetIds)) {
                    tintItems(listOf(item), st).first()
                } else {
                    item
                }
            }
            newItems.addAll(recolored)
        }
        return project.copy(rooms = roomsNew, items = newItems, updatedAt = System.currentTimeMillis())
    }

    private fun scaleToArea(project: Project, targetArea: Float): Project {
        val current = project.areaM2()
        if (current <= 0.01f || targetArea <= 0.5f) return project
        val f = sqrt(targetArea / current).coerceIn(0.72f, 1.4f)
        if (abs(f - 1f) < 0.015f) return project
        val rooms = project.rooms.map { it.copy(x = it.x * f, y = it.y * f, w = it.w * f, h = it.h * f) }
        val items = project.items.map { it.copy(x = it.x * f, y = it.y * f, w = it.w * f, d = it.d * f) }
        val openings = project.openings.map { it.copy(pos = it.pos * f, width = it.width * f) }
        val parts = project.partitions.map { it.copy(x1 = it.x1 * f, y1 = it.y1 * f, x2 = it.x2 * f, y2 = it.y2 * f) }
        val labels = project.labels.map { it.copy(x = it.x * f, y = it.y * f) }
        return project.copy(rooms = rooms, items = items, openings = openings, partitions = parts, labels = labels)
    }

    // ------------------------------------------------------------------ lifestyle requirements

    private fun safeClamp(v: Float, lo: Float, hi: Float): Float =
        if (hi < lo) (lo + hi) / 2f else v.coerceIn(lo, hi)

    /**
     * Adds the rooms and fittings requested in a prompt or assistant command:
     * pooja, study, balcony, parking, extra bedrooms for a family size, pet-friendly and
     * wheelchair-accessible adaptations. Deterministic; returns the same project if nothing applies.
     */
    fun applyNeeds(
        project: Project,
        needs: Set<String>,
        familySize: Int? = null,
        style: StylePreset? = null
    ): Project {
        if (needs.isEmpty() && familySize == null) return project
        val st = style ?: bestStyleFor(project)
        val rooms = project.rooms.toMutableList()
        val items = project.items.toMutableList()
        val openings = project.openings.toMutableList()

        fun hasStyle(s: String) = rooms.any { Furnish.styleForName(it.name) == s }
        fun nextX(): Float = (rooms.filter { it.floor == 0 }.maxOfOrNull { it.x + it.w } ?: 0f).let {
            if (rooms.none { it.floor == 0 }) 0f else it + 60f
        }

        fun addRoom(name: String, w: Float, h: Float, designStyle: String) {
            val base = Room(name = name, x = nextX(), y = 0f, w = w, h = h, floor = 0)
            var r = paintRoom(base, st)
            r = when (designStyle) {
                "parking" -> r.copy(floorType = "Concrete", floorColor = 0xFFB0BEC5.toInt())
                "pooja" -> r.copy(floorType = "Marble", floorColor = Finishes.defaultColor("Marble"))
                else -> r
            }
            rooms.add(r)
            items.addAll(tintItems(Furnish.designRoom(r, designStyle).map { it.copy(floor = r.floor) }, st))
            openings.addAll(Furnish.defaultOpenings(r, designStyle))
        }

        fun placeInRoom(room: Room, catalogId: String, x: Float, y: Float): PlacedItem? {
            val c = Catalog.find(catalogId) ?: return null
            val px = safeClamp(x, room.x + c.w / 2f + 4f, room.x + room.w - c.w / 2f - 4f)
            val py = safeClamp(y, room.y + c.d / 2f + 4f, room.y + room.h - c.d / 2f - 4f)
            return Furnish.makeItem(catalogId, px, py)?.copy(floor = room.floor)
        }

        if ("pooja" in needs && !hasStyle("pooja")) addRoom("Pooja Room", 240f, 220f, "pooja")
        if ("study" in needs && !hasStyle("office")) addRoom("Study Room", 360f, 320f, "office")
        if (("balcony" in needs || "rooftop" in needs) && !hasStyle("terrace")) {
            addRoom(if ("rooftop" in needs) "Rooftop Terrace" else "Balcony", 360f, 240f, "terrace")
        }
        if ("parking" in needs && !hasStyle("parking")) addRoom("Parking", 360f, 560f, "parking")

        if (familySize != null && familySize > 0) {
            val existing = rooms.count { Furnish.styleForName(it.name) == "bedroom" }
            val target = ((familySize + 1) / 2).coerceIn(1, 5)
            for (n in existing + 1..target) {
                var idx = n
                while (rooms.any { it.name.equals("Bedroom $idx", ignoreCase = true) }) idx++
                addRoom("Bedroom $idx", 360f, 400f, "bedroom")
            }
        }

        if ("pet" in needs) {
            if (rooms.none { it.floor == 0 }) {
                val base = paintRoom(Room(name = "Living Room", x = 0f, y = 0f, w = 460f, h = 420f), st)
                rooms.add(base)
                items.addAll(tintItems(Furnish.designRoom(base, "living").map { it.copy(floor = 0) }, st))
                openings.addAll(Furnish.defaultOpenings(base, "living"))
            }
            val living = rooms.firstOrNull { it.floor == 0 && Furnish.styleForName(it.name) == "living" }
                ?: rooms.firstOrNull { it.floor == 0 } ?: rooms.first()
            val hasPetBed = items.any { it.catalogId == "pet_bed" && it.floor == living.floor && living.contains(it.x, it.y) }
            if (!hasPetBed) placeInRoom(living, "pet_bed", living.x + 62f, living.y + living.h - 55f)?.let { items.add(it) }
        }

        if ("accessible" in needs) {
            // Wider doors (≥ 95 cm clear), no loose rugs, and grab bars in every bathroom.
            val roomById = rooms.associateBy { it.id }
            for (i in openings.indices) {
                val o = openings[i]
                if (o.kind != "window") {
                    val len = roomById[o.roomId]?.wallLength(o.wall) ?: continue
                    val w = max(o.width, 95f).coerceAtMost(max(40f, len - 10f))
                    openings[i] = o.copy(width = w, pos = safeClamp(o.pos, w / 2f + 5f, max(w / 2f + 5f, len - w / 2f - 5f)))
                }
            }
            items.removeAll { it.catalogId == "rug" }
            rooms.filter { it.name.contains("bath", true) || it.name.contains("toilet", true) }.forEach { bath ->
                val hasBar = items.any { it.catalogId == "grab_bar" && it.floor == bath.floor && bath.contains(it.x, it.y) }
                if (!hasBar) placeInRoom(bath, "grab_bar", bath.x + bath.w - 26f, bath.y + 96f)?.let { items.add(it) }
            }
        }

        return project.copy(rooms = rooms, items = items, openings = openings, updatedAt = System.currentTimeMillis())
    }

    /** What the requirement set added, relative to before, for friendly assistant replies. */
    fun describeNeeds(before: Project, after: Project): String {
        val newRooms = after.rooms.filter { r -> before.rooms.none { it.id == r.id } }.map { it.name }
        val newItems = after.items.size - before.items.size
        val parts = mutableListOf<String>()
        if (newRooms.isNotEmpty()) parts.add("added ${newRooms.joinToString(", ")}")
        if (newItems > 0) parts.add("placed $newItems new piece(s) of furniture")
        if (before.openings.size != after.openings.size) parts.add("updated ${after.openings.size - before.openings.size} opening(s)")
        return if (parts.isEmpty()) "no structural change was needed" else parts.joinToString(" and ")
    }

    /** Carries an AI-generated design into the user's project without losing their lighting mood. */
    fun adoptDesign(base: Project, design: Project): Project =
        design.copy(id = base.id, lighting = base.lighting, updatedAt = System.currentTimeMillis())

    // ------------------------------------------------------------------ style comparison & details

    /** All styles mentioned in a phrase (for "compare X and Y" commands). */
    fun detectStyles(text: String): List<StylePreset> {
        val lower = text.lowercase(Locale.ROOT)
        return styles.filter { st ->
            lower.contains(st.name.lowercase(Locale.ROOT)) || lower.contains(st.id) ||
                (styleKeywords.firstOrNull { it.first == st.id }?.second?.any { lower.contains(it) } == true)
        }
    }

    fun compareStyles(a: StylePreset, b: StylePreset): String {
        fun hex(c: Int) = String.format(Locale.US, "#%06X", c and 0xFFFFFF)
        fun line(st: StylePreset) = buildString {
            append("${st.emoji} ${st.name} — ${st.tagline}\n")
            append("   Walls ${hex(st.wall)} · ${Finishes.label(st.floorType)} floor ${hex(st.floorColor)}\n")
            append("   Palette: ${st.palette.take(5).joinToString(" ") { hex(it) }}\n")
            append("   ${st.note}")
        }
        return "🎨 Style compare: ${a.name} vs ${b.name}\n\n" +
            line(a) + "\n\n" + line(b) + "\n\n" +
            "✨ Same room, different mood: ${a.name} leans ${a.tagline.lowercase(Locale.ROOT)} while ${b.name} is ${b.tagline.lowercase(Locale.ROOT)}\n" +
            "Try it free: \"Makeover in ${a.name} style\" or \"Refurnish in ${b.name} style\" — undo ↶ switches back instantly."
    }

    fun analysisDetail(project: Project): String {
        val a = analyze(project)
        return buildString {
            append("🔍 AI plan check: ${a.score}/100 — ${a.grade}\n")
            append(a.headline).append("\n\n")
            if (a.breakdown.isNotEmpty()) {
                append("Score breakdown:\n")
                a.breakdown.forEach { (label, pct) ->
                    val filled = (pct.coerceIn(0, 100) / 10)
                    append("• $label  ${"█".repeat(filled)}${"░".repeat(10 - filled)}  $pct%\n")
                }
                append("\n")
            }
            append("Top improvements:\n")
            a.tips.take(5).forEach { append("• ").append(it).append("\n") }
            append("\nFull report & one-tap makeovers: ✨ AI → 🎨 Studio tab.")
        }.trim()
    }

    // ------------------------------------------------------------------ vastu / feng shui guidance

    /**
     * Traditional compass-zone guidance derived from where each room sits on the plan.
     * Transparent rule-based tips for planning — not a substitute for professional advice.
     */
    fun vastuReport(project: Project, fengShui: Boolean = false): String {
        val rooms = project.rooms.filter { it.floor == 0 }.ifEmpty { project.rooms }
        if (rooms.isEmpty()) {
            return "🕉️ Add a room or design a home first and I'll review the room positions for ${if (fengShui) "feng shui" else "vastu"} guidance."
        }
        val minX = rooms.minOf { it.x }; val maxX = rooms.maxOf { it.x + it.w }
        val minY = rooms.minOf { it.y }; val maxY = rooms.maxOf { it.y + it.h }
        val cx = (minX + maxX) / 2f; val cy = (minY + maxY) / 2f
        val halfW = max(1f, (maxX - minX) / 2f); val halfH = max(1f, (maxY - minY) / 2f)
        fun zone(r: Room): String {
            val nx = (r.cx - cx) / halfW
            val ny = (r.cy - cy) / halfH // negative = top of the plan = North
            if (abs(nx) < 0.3f && abs(ny) < 0.3f) return "Centre"
            val ns = when { ny < -0.33f -> "North"; ny > 0.33f -> "South"; else -> "" }
            val ew = when { nx < -0.33f -> "West"; nx > 0.33f -> "East"; else -> "" }
            return listOfNotNull(ns.takeIf { it.isNotEmpty() }, ew.takeIf { it.isNotEmpty() }).joinToString("-").ifEmpty { "Centre" }
        }
        val good = mutableListOf<String>()
        val improve = mutableListOf<String>()
        val ok = mutableListOf<String>()
        for (r in rooms) {
            val z = zone(r)
            val st = Furnish.styleForName(r.name)
            when (st) {
                "kitchen" -> if (z == "South-East") good.add("Kitchen in the South-East (Agni) — the traditional fire zone. ✓") else improve.add("Kitchen sits in the $z; South-East is traditionally preferred for the fire zone.")
                "pooja" -> if (z == "North-East") good.add("Pooja Room in the North-East (Ishanya) — ideal for prayer. ✓") else improve.add("Pooja Room is in the $z; North-East is the traditional prayer corner.")
                "bathroom" -> if (z == "North-East") improve.add("${r.name} is in the North-East — traditionally kept free of water/waste; North-West or West is preferred.") else ok.add("${r.name} in the $z avoids the North-East. ✓")
                "bedroom" -> if (r.name.contains("master", true)) {
                    if (z == "South-West" || z == "South") good.add("Master bedroom in the $z — the traditional resting zone. ✓") else improve.add("Master bedroom is in the $z; South-West is traditionally favoured for the head of the family.")
                } else ok.add("${r.name} in the $z.")
                "living" -> if (z == "Centre") improve.add("Living Room covers the centre (Brahmasthan); keep the centre open, light and uncluttered.") else ok.add("Living Room in the $z brings activity there — keep it bright and clutter-free.")
                "office" -> ok.add("${r.name} in the $z — face North, East or North-East when studying/working.")
                "parking" -> ok.add("Parking in the $z — North-West or South-East are common choices.")
                "terrace" -> ok.add("${r.name} in the $z — open space here adds light and air.")
                "corridor" -> ok.add("${r.name} in the $z — keep it well lit.")
                else -> {}
            }
        }
        // Centre check: any room whose footprint contains the plan centre.
        val centreRoom = rooms.firstOrNull { it.contains(cx, cy) }
        if (centreRoom != null && Furnish.styleForName(centreRoom.name) !in setOf("living", "corridor") && zone(centreRoom) == "Centre") {
            improve.add("${centreRoom.name} occupies the centre of the plan; an open, light centre is traditionally preferred.")
        }
        val title = if (fengShui) "☯️ Feng shui review (traditional compass-school guidance)" else "🕉️ Vastu review (traditional guidance)"
        val sb = StringBuilder()
        sb.append(title).append("\n")
        sb.append("Compass assumed: top of the plan = North, right = East. ${rooms.size} room(s) checked.\n\n")
        if (good.isNotEmpty()) { sb.append("What's aligned:\n"); good.forEach { sb.append("• ").append(it).append("\n") }; sb.append("\n") }
        if (ok.isNotEmpty()) { sb.append("Layout notes:\n"); ok.take(5).forEach { sb.append("• ").append(it).append("\n") }; sb.append("\n") }
        if (improve.isNotEmpty()) { sb.append("Could improve:\n"); improve.forEach { sb.append("• ").append(it).append("\n") }; sb.append("\n") }
        if (fengShui) {
            sb.append("Feng shui touches:\n")
            sb.append("• Place the bed and desk with a solid wall behind you, facing the door diagonally.\n")
            sb.append("• Add a plant or round-leaved greenery in the East/South-East and keep the entrance bright.\n")
            sb.append("• Remove clutter from the centre and keep mirrors from facing the bed or main door.\n\n")
        } else {
            sb.append("Vastu touches:\n")
            sb.append("• Keep the North-East light, clean and free of heavy storage or toilets.\n")
            sb.append("• Put heavy furniture and wardrobes in the South-West; let the North stay open.\n")
            sb.append("• Light a lamp or diya in the North-East each morning; keep the main entrance well lit.\n\n")
        }
        sb.append("Rule-based guidance from your room positions — a starting point for planning, not professional advice.")
        return sb.toString().trim()
    }

    // ------------------------------------------------------------------ home layouts

    private fun layoutHome(type: String, style: StylePreset): Project {
        val rooms = mutableListOf<Room>()
        val items = mutableListOf<PlacedItem>()
        val openings = mutableListOf<Opening>()

        fun addRoom(name: String, x: Float, y: Float, w: Float, h: Float) {
            val base = Room(name = name, x = x, y = y, w = w, h = h, floor = 0)
            val r = paintRoom(base, style)
            rooms.add(r)
            val rs = Furnish.styleForName(name)
            items.addAll(tintItems(Furnish.designRoom(r, rs).map { it.copy(floor = 0) }, style))
            openings.addAll(Furnish.defaultOpenings(r, rs))
        }

        when (type) {
            "studio" -> {
                addRoom("Studio", 0f, 0f, 480f, 600f)
                addRoom("Kitchenette", 480f, 0f, 280f, 280f)
                addRoom("Bathroom", 480f, 280f, 280f, 320f)
            }
            "1bhk" -> {
                addRoom("Living Room", 0f, 0f, 480f, 400f)
                addRoom("Bedroom", 480f, 0f, 420f, 400f)
                addRoom("Kitchen", 0f, 400f, 340f, 260f)
                addRoom("Bathroom", 340f, 400f, 220f, 260f)
                addRoom("Hall", 560f, 400f, 340f, 260f)
            }
            "3bhk" -> {
                addRoom("Living Room", 0f, 0f, 420f, 460f)
                addRoom("Kitchen", 0f, 460f, 420f, 260f)
                addRoom("Bathroom", 0f, 720f, 420f, 180f)
                addRoom("Master Bedroom", 420f, 0f, 400f, 460f)
                addRoom("Bedroom 2", 420f, 460f, 400f, 260f)
                addRoom("Bathroom 2", 420f, 720f, 400f, 180f)
                addRoom("Dining Room", 820f, 0f, 480f, 300f)
                addRoom("Bedroom 3", 820f, 300f, 480f, 420f)
                addRoom("Hall", 820f, 720f, 480f, 180f)
            }
            "4bhk" -> {
                addRoom("Living Room", 0f, 0f, 440f, 480f)
                addRoom("Kitchen", 0f, 480f, 440f, 260f)
                addRoom("Bathroom", 0f, 740f, 440f, 240f)
                addRoom("Master Bedroom", 440f, 0f, 440f, 480f)
                addRoom("Bedroom 2", 440f, 480f, 440f, 250f)
                addRoom("Bathroom 2", 440f, 730f, 440f, 250f)
                addRoom("Dining Room", 880f, 0f, 620f, 300f)
                addRoom("Bedroom 3", 880f, 300f, 300f, 340f)
                addRoom("Bedroom 4", 1180f, 300f, 320f, 340f)
                addRoom("Hall", 880f, 640f, 620f, 340f)
            }
            else -> { // 2bhk
                addRoom("Living Room", 0f, 0f, 500f, 440f)
                addRoom("Master Bedroom", 500f, 0f, 360f, 440f)
                addRoom("Bedroom 2", 860f, 0f, 260f, 440f)
                addRoom("Kitchen", 0f, 440f, 340f, 260f)
                addRoom("Bathroom", 0f, 700f, 340f, 180f)
                addRoom("Dining Room", 340f, 440f, 380f, 260f)
                addRoom("Bathroom 2", 340f, 700f, 380f, 180f)
                addRoom("Hall", 720f, 440f, 400f, 440f)
            }
        }

        return Project(
            id = UUID.randomUUID().toString(),
            name = "AI ${style.name} ${homeTypeLabel(type)}",
            rooms = rooms,
            items = items,
            openings = openings,
            wallHeight = 250f,
            wallThickness = 12f,
            updatedAt = System.currentTimeMillis(),
            template = "ai",
            floorCount = 1
        )
    }

    // ------------------------------------------------------------------ plan check

    private val smallOkRooms = setOf("bathroom", "corridor")

    fun analyze(project: Project): PlanInsight {
        if (project.rooms.isEmpty()) {
            return PlanInsight(
                score = 12,
                grade = "Empty canvas",
                headline = "Your plan is waiting for its first room.",
                tips = listOf(
                    "✨ Type an idea in the AI Design Studio or open a template/gallery design to get started.",
                    "📐 Draw a room with the ✏️ Room tool on the 2D plan, then ask AI to furnish it.",
                    "💰 A cost estimate appears automatically once rooms and furniture exist."
                ),
                stats = listOf("Rooms" to "0", "Furniture" to "${project.items.size}", "Area" to "0.0 m²"),
                breakdown = listOf(
                    "Furnishing" to 0, "Daylight" to 0, "Lighting" to 0,
                    "Flow & labels" to 0, "Palette" to 0, "Greenery & extras" to 0
                )
            )
        }

        val rooms = project.rooms
        val items = project.items
        val openings = project.openings
        val windows = openings.count { it.kind == "window" }
        val doors = openings.count { it.kind != "window" }
        val lights = items.count { it.catalogId in lightIds }
        val plants = items.count { it.catalogId == "plant" || it.catalogId == "planter_box" || it.catalogId == "rooftop_garden" || it.catalogId == "vase" }
        val hasHall = rooms.any { Furnish.styleForName(it.name) == "corridor" }
        val roomIdsWithItems = mutableSetOf<String>()

        fun roomAt(item: PlacedItem): Room? = rooms.firstOrNull { r ->
            r.floor == item.floor && item.x >= r.x && item.x <= r.x + r.w && item.y >= r.y && item.y <= r.y + r.h
        }
        val perRoomCount = mutableMapOf<String, Int>()
        items.forEach { item ->
            val r = roomAt(item) ?: return@forEach
            roomIdsWithItems.add(r.id)
            perRoomCount[r.id] = (perRoomCount[r.id] ?: 0) + 1
        }
        val unfurnishedRooms = rooms.filter { it.id !in roomIdsWithItems }
        val denseRooms = rooms.filter { (perRoomCount[it.id] ?: 0) > 16 }
        val tinyRooms = rooms.filter { r ->
            val rs = Furnish.styleForName(r.name)
            rs !in smallOkRooms && r.w * r.h / 10000f < 4.8f
        }
        val roomsWithoutOpenings = rooms.filter { r -> openings.none { it.roomId == r.id } }

        var score = 34f
        score += 14f * (rooms.size - unfurnishedRooms.size) / rooms.size
        score += when {
            windows >= rooms.size -> 14f
            windows >= max(1, (rooms.size + 1) / 2) -> 9f
            windows > 0 -> 4f
            else -> 0f
        }
        score += when {
            lights >= rooms.size -> 10f
            lights > 0 -> 6f
            else -> 0f
        }
        score += if (plants > 0) 4f else 0f
        score += if (hasHall || rooms.size <= 2) 5f else 0f
        score += if (project.labels.isNotEmpty() || rooms.size <= 1) 3f else 0f
        score += when {
            doors >= max(1, rooms.size - 1) -> 4f
            doors > 0 -> 2f
            else -> 0f
        }
        val hasPalette = project.template != null || rooms.map { it.wallColor }.distinct().size <= 4
        score += if (hasPalette) 4f else 2f
        score += if (project.roofEnabled || project.usedFloorCount() > 1 || project.partitions.isNotEmpty()) 2f else 0f
        score += if (project.areaM2() >= 35f) 3f else 1f
        if (unfurnishedRooms.isNotEmpty()) score -= min(6f, unfurnishedRooms.size * 1.5f)
        if (denseRooms.isNotEmpty()) score -= 4f
        if (roomsWithoutOpenings.isNotEmpty()) score -= 3f
        val finalScore = score.coerceIn(8f, 100f).toInt()

        val grade = when {
            finalScore >= 90 -> "Dream-home ready"
            finalScore >= 75 -> "Great plan"
            finalScore >= 55 -> "Solid start"
            finalScore >= 35 -> "Getting there"
            else -> "Needs some love"
        }
        val headline = when {
            finalScore >= 90 -> "Beautifully balanced, well-lit and ready to show off in 3D."
            finalScore >= 75 -> "A well-planned home — a few finishing touches will make it shine."
            finalScore >= 55 -> "Good bones. Furnishing, lighting and daylight are the quick wins."
            else -> "Plenty of space to improve — start with furniture, windows and lighting."
        }

        val tips = mutableListOf<String>()
        if (windows < rooms.size) {
            tips.add("☀️ Add ${rooms.size - windows} more window(s) — aim for at least one per room for daylight and ventilation.")
        }
        if (unfurnishedRooms.isNotEmpty()) {
            val names = unfurnishedRooms.take(3).joinToString(", ") { it.name }
            val extra = if (unfurnishedRooms.size > 3) " +${unfurnishedRooms.size - 3} more" else ""
            tips.add("🛋️ Furnish $names$extra — use Room → ✏️ Edit → Auto-design or AI Studio → Apply makeover.")
        }
        if (lights == 0) {
            tips.add("💡 No light fixtures yet — add floor lamps, pendants or a chandelier, then preview the room with 🌙 Night lighting in 3D.")
        } else if (lights < (rooms.size + 1) / 2) {
            tips.add("💡 Add a few more light fixtures so every room has its own pool of light — try the 🌙 Night preset in 3D.")
        }
        if (plants == 0) {
            tips.add("🌿 Add a plant or two — greenery adds warmth and makes renders feel lived-in.")
        }
        if (!hasHall && rooms.size >= 4) {
            tips.add("🚪 Consider an entry hall or corridor so rooms connect with less wasted circulation space.")
        }
        if (project.labels.isEmpty() && rooms.size >= 3) {
            tips.add("🏷️ Add room labels with the 🏷️ Label tool so the plan is easy to read at a glance.")
        }
        if (!project.roofEnabled && project.usedFloorCount() == 1) {
            tips.add("🏠 Turn on the gabled roof in ⚙️ Project settings for a more complete exterior in 3D.")
        }
        if (denseRooms.isNotEmpty()) {
            tips.add("📦 ${denseRooms.joinToString(", ") { it.name }} look dense — remove duplicates or apply a makeover for a calmer layout.")
        }
        if (tinyRooms.isNotEmpty()) {
            tips.add("📐 ${tinyRooms.joinToString(", ") { it.name }} ${if (tinyRooms.size == 1) "is" else "are"} compact (< 4.8 m²) — check furniture fits and consider sliding doors.")
        }
        if (roomsWithoutOpenings.isNotEmpty()) {
            tips.add("🚪 ${roomsWithoutOpenings.joinToString(", ") { it.name }} has no door or window — add one so the room connects and gets light.")
        }
        if (doors == 0) {
            tips.add("🚪 Add at least one door so the 3D view has a clear entrance.")
        }
        tips.add("💰 Indicative cost: ${Estimate.money(Estimate.total(project))} — open ⋮ → Cost estimate (BOQ) for the full breakdown.")
        tips.add("🎨 Export a shareable AI concept board from AI Studio → Moodboard PNG.")

        val stats = listOf(
            "Rooms" to "${rooms.size}",
            "Area" to String.format(Locale.US, "%.1f m²", project.areaM2()),
            "Furniture" to "${items.size} pieces",
            "Natural light" to "$windows window(s)",
            "Doors" to "$doors",
            "Light fixtures" to "$lights",
            "Floors" to "${project.usedFloorCount()}",
            "Indicative cost" to Estimate.money(Estimate.total(project))
        )

        val furnishingPct = (((rooms.size - unfurnishedRooms.size) * 100 / rooms.size) - (if (denseRooms.isNotEmpty()) 20 else 0)).coerceIn(0, 100)
        val daylightPct = (windows * 100 / rooms.size).coerceIn(0, 100)
        val lightingPct = (lights * 100 / rooms.size).coerceIn(0, 100)
        val flowPct = ((when {
            doors >= max(1, rooms.size - 1) -> 60
            doors > 0 -> 35
            else -> 0
        }) + (if (hasHall || rooms.size <= 2) 25 else 0) + (if (project.labels.isNotEmpty() || rooms.size <= 1) 15 else 0)).coerceIn(0, 100)
        val palettePct = when {
            !hasPalette -> 50
            project.template != null -> 100
            else -> 90
        }
        val extrasPct = ((if (plants > 0) 40 else 0) +
            (if (project.roofEnabled || project.usedFloorCount() > 1 || project.partitions.isNotEmpty()) 30 else 0) +
            (if (project.areaM2() >= 35f) 30 else 15)).coerceIn(0, 100)
        val breakdown = listOf(
            "Furnishing" to furnishingPct,
            "Daylight" to daylightPct,
            "Lighting" to lightingPct,
            "Flow & labels" to flowPct,
            "Palette" to palettePct,
            "Greenery & extras" to extrasPct
        )

        return PlanInsight(finalScore, grade, headline, tips.take(8), stats, breakdown)
    }

    fun analysisText(project: Project): String {
        val a = analyze(project)
        return buildString {
            append("🔍 Plan check: ${a.score}/100 — ${a.grade}\n")
            append(a.headline).append("\n\n")
            a.tips.take(5).forEach { append("• ").append(it).append("\n") }
            append("Full report & moodboard: ✨ AI → 🎨 Studio tab.")
        }.trim()
    }

    // ------------------------------------------------------------------ merging plans

    /** Adds [addition] next to the existing plan (or replaces an empty project). Undo-friendly. */
    fun merge(base: Project, addition: Project): Project {
        val baseEmpty = base.rooms.isEmpty() && base.items.isEmpty() && base.partitions.isEmpty()
        if (baseEmpty) {
            return addition.copy(
                id = if (base.id.isBlank()) addition.id else base.id,
                name = addition.name.ifBlank { base.name },
                lighting = base.lighting,
                updatedAt = System.currentTimeMillis()
            )
        }
        val baseMaxX = listOfNotNull(
            base.rooms.maxOfOrNull { it.x + it.w },
            base.items.maxOfOrNull { it.x + it.w / 2f },
            base.partitions.maxOfOrNull { max(it.x1, it.x2) }
        ).maxOrNull() ?: 0f
        val addMinX = listOfNotNull(
            addition.rooms.minOfOrNull { it.x },
            addition.items.minOfOrNull { it.x - it.w / 2f },
            addition.partitions.minOfOrNull { min(it.x1, it.x2) }
        ).minOrNull() ?: 0f
        val dx = baseMaxX + 80f - addMinX
        return base.copy(
            rooms = base.rooms + addition.rooms.map { it.copy(x = it.x + dx) },
            items = base.items + addition.items.map { it.copy(x = it.x + dx) },
            openings = base.openings + addition.openings,
            partitions = base.partitions + addition.partitions.map { it.copy(x1 = it.x1 + dx, x2 = it.x2 + dx) },
            labels = base.labels + addition.labels.map { it.copy(x = it.x + dx) },
            floorCount = max(base.floorCount, addition.floorCount),
            roofEnabled = base.roofEnabled || addition.roofEnabled,
            updatedAt = System.currentTimeMillis()
        )
    }
}
