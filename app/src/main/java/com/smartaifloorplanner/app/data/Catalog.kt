package com.smartaifloorplanner.app.data

data class CatalogItem(
    val id: String,
    val name: String,
    val category: String,
    val emoji: String,
    val w: Float,
    val d: Float,
    val h: Float,
    val colors: List<Int>,
    val sill: Float = 0f,
    val openingKind: String = ""
) {
    val defaultColor: Int get() = colors.first()
    val isOpening: Boolean get() = openingKind.isNotEmpty()
}

object Catalog {
    val items: List<CatalogItem> = listOf(
        // Seating
        CatalogItem("sofa", "Sofa", "Seating", "\uD83D\uDECB\uFE0F", 200f, 90f, 80f,
            listOf(0xFF607D8B.toInt(), 0xFF8D6E63.toInt(), 0xFF455A64.toInt(), 0xFF7E57C2.toInt())),
        CatalogItem("armchair", "Armchair", "Seating", "\uD83D\uDCBA", 90f, 90f, 85f,
            listOf(0xFF8D6E63.toInt(), 0xFF5D4037.toInt(), 0xFF90A4AE.toInt())),
        CatalogItem("dining_chair", "Dining Chair", "Seating", "\uD83E\uDE91", 45f, 50f, 90f,
            listOf(0xFF795548.toInt(), 0xFF546E7A.toInt(), 0xFFE0E0E0.toInt())),
        CatalogItem("office_chair", "Office Chair", "Seating", "\uD83D\uDCBC", 60f, 60f, 100f,
            listOf(0xFF37474F.toInt(), 0xFF546E7A.toInt())),
        CatalogItem("stool", "Stool", "Seating", "\uD83E\uDE91", 40f, 40f, 45f,
            listOf(0xFFA1887F.toInt(), 0xFF6D4C41.toInt())),
        CatalogItem("bench", "Bench", "Seating", "\uD83E\uDE91", 120f, 40f, 45f,
            listOf(0xFF8D6E63.toInt(), 0xFF90A4AE.toInt())),
        CatalogItem("rocking_chair", "Rocking Chair", "Seating", "\uD83E\uDE91", 70f, 85f, 95f,
            listOf(0xFF8D6E63.toInt(), 0xFF5D4037.toInt())),
        // Tables
        CatalogItem("coffee_table", "Coffee Table", "Tables", "\u2615", 110f, 60f, 40f,
            listOf(0xFF8D6E63.toInt(), 0xFFD7CCC8.toInt(), 0xFF3E2723.toInt())),
        CatalogItem("dining_table", "Dining Table", "Tables", "\uD83C\uDF7D\uFE0F", 160f, 90f, 75f,
            listOf(0xFF8D6E63.toInt(), 0xFFF5F5F5.toInt())),
        CatalogItem("desk", "Desk", "Tables", "\uD83D\uDDA5\uFE0F", 130f, 65f, 75f,
            listOf(0xFF6D4C41.toInt(), 0xFFBCAAA4.toInt())),
        CatalogItem("side_table", "Side Table", "Tables", "\uD83D\uDD59", 45f, 45f, 55f,
            listOf(0xFF8D6E63.toInt(), 0xFFCFD8DC.toInt())),
        CatalogItem("tv_stand", "TV Stand", "Tables", "\uD83D\uDCFA", 150f, 40f, 50f,
            listOf(0xFF3E2723.toInt(), 0xFF455A64.toInt())),
        CatalogItem("console_table", "Console Table", "Tables", "\uD83D\uDDC4\uFE0F", 110f, 35f, 80f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        // Storage
        CatalogItem("wardrobe", "Wardrobe", "Storage", "\uD83D\uDEAA", 180f, 60f, 220f,
            listOf(0xFFD7CCC8.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("bookshelf", "Bookshelf", "Storage", "\uD83D\uDCDA", 100f, 35f, 190f,
            listOf(0xFF8D6E63.toInt(), 0xFF5D4037.toInt(), 0xFFF5F5F5.toInt())),
        CatalogItem("dresser", "Dresser", "Storage", "\uD83E\uDDF3", 120f, 50f, 85f,
            listOf(0xFFBCAAA4.toInt(), 0xFF6D4C41.toInt())),
        CatalogItem("nightstand", "Nightstand", "Storage", "\uD83D\uDD6E", 45f, 40f, 55f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("cabinet", "Cabinet", "Storage", "\uD83D\uDDC4\uFE0F", 80f, 40f, 90f,
            listOf(0xFF90A4AE.toInt(), 0xFFD7CCC8.toInt())),
        CatalogItem("shoe_rack", "Shoe Rack", "Storage", "\uD83D\uDC5E", 80f, 35f, 60f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("vanity", "Vanity", "Storage", "\uD83D\uDC85", 100f, 50f, 80f,
            listOf(0xFFD7CCC8.toInt(), 0xFF8D6E63.toInt())),
        // Beds
        CatalogItem("double_bed", "Double Bed", "Beds", "\uD83D\uDECF\uFE0F", 160f, 200f, 50f,
            listOf(0xFF90CAF9.toInt(), 0xFFEF9A9A.toInt(), 0xFFC8E6C9.toInt(), 0xFFE1BEE7.toInt())),
        CatalogItem("single_bed", "Single Bed", "Beds", "\uD83D\uDECC", 90f, 200f, 45f,
            listOf(0xFF90CAF9.toInt(), 0xFFA5D6A7.toInt())),
        CatalogItem("bunk_bed", "Bunk Bed", "Beds", "\uD83D\uDECF\uFE0F", 100f, 200f, 160f,
            listOf(0xFFB0BEC5.toInt(), 0xFF8D6E63.toInt())),
        // Kitchen
        CatalogItem("fridge", "Refrigerator", "Kitchen", "\uD83E\uDDCA", 70f, 70f, 185f,
            listOf(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("kitchen_counter", "Kitchen Counter", "Kitchen", "\uD83D\uDDC4\uFE0F", 180f, 60f, 90f,
            listOf(0xFFE0E0E0.toInt(), 0xFF8D6E63.toInt())),
        CatalogItem("stove", "Stove", "Kitchen", "\uD83C\uDF73", 60f, 60f, 90f,
            listOf(0xFFB0BEC5.toInt(), 0xFF424242.toInt())),
        CatalogItem("sink_unit", "Kitchen Sink", "Kitchen", "\uD83D\uDEB0", 100f, 60f, 90f,
            listOf(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("kitchen_island", "Kitchen Island", "Kitchen", "\uD83C\uDF7D\uFE0F", 160f, 80f, 90f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("dishwasher", "Dishwasher", "Kitchen", "\uD83E\uDDFA", 60f, 60f, 85f,
            listOf(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("microwave", "Microwave", "Kitchen", "\uD83D\uDD25", 50f, 40f, 30f,
            listOf(0xFFB0BEC5.toInt(), 0xFF424242.toInt())),
        CatalogItem("washing_machine", "Washing Machine", "Kitchen", "\uD83E\uDDFA", 60f, 60f, 85f,
            listOf(0xFFECEFF1.toInt(), 0xFFCFD8DC.toInt())),
        // Bath
        CatalogItem("bathtub", "Bathtub", "Bath", "\uD83D\uDEC1", 170f, 75f, 55f,
            listOf(0xFFF5F5F5.toInt(), 0xFFB3E5FC.toInt())),
        CatalogItem("toilet", "Toilet", "Bath", "\uD83D\uDEBD", 40f, 68f, 78f,
            listOf(0xFFF5F5F5.toInt())),
        CatalogItem("bathroom_sink", "Bathroom Sink", "Bath", "\uD83E\uDEA3", 60f, 45f, 82f,
            listOf(0xFFF5F5F5.toInt(), 0xFFCFD8DC.toInt())),
        CatalogItem("shower", "Shower", "Bath", "\uD83D\uDEBF", 90f, 90f, 200f,
            listOf(0xFFB3E5FC.toInt(), 0xFFE0F7FA.toInt())),
        CatalogItem("towel_rack", "Towel Rack", "Bath", "\uD83E\uDDFA", 70f, 12f, 70f,
            listOf(0xFFECEFF1.toInt(), 0xFFB0BEC5.toInt(), 0xFF8D6E63.toInt())),
        // Lighting
        CatalogItem("floor_lamp", "Floor Lamp", "Lighting", "\uD83D\uDCA1", 35f, 35f, 165f,
            listOf(0xFFFFF176.toInt(), 0xFFFFB74D.toInt(), 0xFFE0E0E0.toInt())),
        CatalogItem("table_lamp", "Table Lamp", "Lighting", "\uD83D\uDD6F\uFE0F", 25f, 25f, 45f,
            listOf(0xFFFFF176.toInt(), 0xFFFFB74D.toInt())),
        CatalogItem("pendant_lamp", "Pendant Lamp", "Lighting", "\uD83D\uDC61", 30f, 30f, 50f,
            listOf(0xFFFFF176.toInt(), 0xFFE0E0E0.toInt())),
        CatalogItem("ceiling_lamp", "Ceiling Lamp", "Lighting", "\uD83D\uDCA1", 50f, 50f, 15f,
            listOf(0xFFFFF176.toInt(), 0xFFE0E0E0.toInt())),
        // Decor
        CatalogItem("rug", "Rug", "Decor", "\uD83E\uDDF6", 200f, 140f, 1f,
            listOf(0xFFB39DDB.toInt(), 0xFFEF9A9A.toInt(), 0xFF80CBC4.toInt(), 0xFFCE93D8.toInt())),
        CatalogItem("plant", "Plant", "Decor", "\uD83E\uDEB4", 50f, 50f, 110f,
            listOf(0xFF66BB6A.toInt(), 0xFF81C784.toInt())),
        CatalogItem("tv", "TV", "Decor", "\uD83D\uDCFA", 120f, 10f, 70f,
            listOf(0xFF212121.toInt())),
        CatalogItem("painting", "Painting", "Decor", "\uD83D\uDDBC\uFE0F", 80f, 4f, 60f,
            listOf(0xFF8D6E63.toInt(), 0xFF90CAF9.toInt(), 0xFFF48FB1.toInt())),
        CatalogItem("mirror", "Mirror", "Decor", "\uD83E\uDE9E", 60f, 6f, 150f,
            listOf(0xFFB0BEC5.toInt())),
        CatalogItem("wall_clock", "Wall Clock", "Decor", "\uD83D\uDD70\uFE0F", 30f, 4f, 30f,
            listOf(0xFF37474F.toInt(), 0xFF8D6E63.toInt())),
        CatalogItem("coat_rack", "Coat Rack", "Decor", "\uD83E\uDDF4", 60f, 20f, 180f,
            listOf(0xFF8D6E63.toInt(), 0xFF546E7A.toInt())),
        CatalogItem("curtains", "Curtains", "Decor", "\uD83E\uDE82", 160f, 10f, 220f,
            listOf(0xFFB3E5FC.toInt(), 0xFFF8BBD0.toInt(), 0xFFC8E6C9.toInt(), 0xFFD1C4E9.toInt(), 0xFFFFF9C4.toInt())),
        // Structure
        CatalogItem("stairs", "Stairs", "Structure", "\uD83E\uDE9C", 100f, 260f, 250f,
            listOf(0xFFB0BEC5.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("stairs_small", "Small Stairs", "Structure", "\uD83E\uDE9C", 90f, 200f, 250f,
            listOf(0xFFB0BEC5.toInt(), 0xFF8D6E63.toInt())),
        CatalogItem("stairs_spiral", "Spiral Stairs", "Structure", "\uD83C\uDF00", 160f, 160f, 270f,
            listOf(0xFFB0BEC5.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("column", "Column", "Structure", "\uD83C\uDFDB\uFE0F", 30f, 30f, 250f,
            listOf(0xFFECEFF1.toInt(), 0xFF90A4AE.toInt())),
        CatalogItem("railing", "Railing", "Structure", "\uD83E\uDEB2", 140f, 8f, 100f,
            listOf(0xFF90A4AE.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt(), 0xFF37474F.toInt())),
        CatalogItem("beam", "Ceiling Beam", "Structure", "\uD83E\uDEB5", 220f, 20f, 25f,
            listOf(0xFF8D6E63.toInt(), 0xFFD7CCC8.toInt(), 0xFF607D8B.toInt())),
        CatalogItem("elevator", "Elevator", "Structure", "\uD83D\uDED7", 160f, 160f, 220f,
            listOf(0xFFB0BEC5.toInt(), 0xFFECEFF1.toInt(), 0xFF37474F.toInt())),
        CatalogItem("fireplace", "Fireplace", "Structure", "\uD83D\uDD25", 140f, 45f, 110f,
            listOf(0xFF8D6E63.toInt(), 0xFF9E9E9E.toInt(), 0xFF37474F.toInt(), 0xFFD7997A.toInt())),
        CatalogItem("arch", "Arch", "Structure", "\uD83C\uDFDB\uFE0F", 100f, 20f, 220f,
            listOf(0xFFECEFF1.toInt(), 0xFFD7CCC8.toInt(), 0xFF90A4AE.toInt())),
        CatalogItem("passageway", "Passageway", "Structure", "\uD83D\uDEB6", 140f, 28f, 220f,
            listOf(0xFFECEFF1.toInt(), 0xFFD7CCC8.toInt(), 0xFF90A4AE.toInt(), 0xFFB3E5FC.toInt(), 0xFFFFF8E1.toInt())),
        // Openings (doors & windows) — placed on walls
        CatalogItem("door", "Door", "Openings", "\uD83D\uDEAA", 90f, 12f, 200f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt(), 0xFF546E7A.toInt()),
            sill = 0f, openingKind = "door"),
        CatalogItem("door_double", "Double Door", "Openings", "\uD83D\uDEAA", 160f, 12f, 210f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt()),
            sill = 0f, openingKind = "double"),
        CatalogItem("door_sliding", "Sliding Door", "Openings", "\uD83D\uDEAA", 180f, 12f, 210f,
            listOf(0xFF90A4AE.toInt(), 0xFF8D6E63.toInt()),
            sill = 0f, openingKind = "sliding"),
        CatalogItem("window", "Window", "Openings", "\uD83E\uDE9F", 120f, 12f, 130f,
            listOf(0xFFB3E5FC.toInt(), 0xFFE0F7FA.toInt(), 0xFFFFF9C4.toInt()),
            sill = 90f, openingKind = "window"),
        CatalogItem("window_wide", "Panorama Window", "Openings", "\uD83E\uDE9F", 200f, 12f, 150f,
            listOf(0xFFB3E5FC.toInt(), 0xFFE0F7FA.toInt()),
            sill = 60f, openingKind = "window"),
        CatalogItem("window_small", "Small Window", "Openings", "\uD83E\uDE9F", 60f, 12f, 60f,
            listOf(0xFFB3E5FC.toInt(), 0xFFE0F7FA.toInt()),
            sill = 120f, openingKind = "window")
    )

    val categories: List<String> = listOf("All") + items.map { it.category }.distinct()

    private val byId = items.associateBy { it.id }

    fun find(id: String): CatalogItem? = byId[id]

    fun findByName(text: String): CatalogItem? {
        val t = text.lowercase().trim()
        if (t.isEmpty()) return null
        byId[t]?.let { return it }
        items.firstOrNull { it.name.lowercase() == t }?.let { return it }
        // Prefer the longest catalog name found inside the phrase ("spiral stairs" before "stairs")
        items.filter { it.name.lowercase().length >= 3 && t.contains(it.name.lowercase()) }
            .maxByOrNull { it.name.length }?.let { return it }
        items.firstOrNull { it.name.lowercase().contains(t) }?.let { return it }
        val syn = mapOf(
            "couch" to "sofa", "settee" to "sofa", "bed" to "double_bed",
            "table" to "dining_table", "counter" to "kitchen_counter",
            "fridge" to "fridge", "refrigerator" to "fridge",
            "tv" to "tv", "television" to "tv", "lamp" to "floor_lamp",
            "carpet" to "rug", "flower" to "plant", "tub" to "bathtub",
            "bench" to "bench", "drawers" to "dresser", "cupboard" to "wardrobe",
            "closet" to "wardrobe", "shelf" to "bookshelf", "toilet" to "toilet",
            "mirror" to "mirror", "desk" to "desk", "chair" to "dining_chair",
            "window" to "window", "door" to "door", "entrance" to "door",
            "panorama" to "window_wide", "washer" to "washing_machine",
            "staircase" to "stairs", "stair" to "stairs", "steps" to "stairs", "spiral" to "stairs_spiral",
            "pillar" to "column", "post" to "column", "fence" to "railing", "balustrade" to "railing",
            "girder" to "beam", "lift" to "elevator", "fire place" to "fireplace", "hearth" to "fireplace",
            "drape" to "curtains", "curtain" to "curtains", "towel" to "towel_rack",
            "passage" to "passageway", "walkway" to "passageway", "gateway" to "passageway", "archway" to "arch"
        )
        syn.entries.filter { t.contains(it.key) }.maxByOrNull { it.key.length }?.let { return byId[it.value] }
        return null
    }
}

val WALL_COLORS = listOf(
    "White" to 0xFFECEFF1.toInt(),
    "Ivory" to 0xFFFFF8E1.toInt(),
    "Cream" to 0xFFF5E6C8.toInt(),
    "Peach" to 0xFFFFDAB9.toInt(),
    "Blush" to 0xFFF8BBD0.toInt(),
    "Rose" to 0xFFE8C4C4.toInt(),
    "Coral" to 0xFFFFAB91.toInt(),
    "Terracotta" to 0xFFD7997A.toInt(),
    "Mustard" to 0xFFE6C86E.toInt(),
    "Sky" to 0xFFB3E5FC.toInt(),
    "Ocean" to 0xFF80DEEA.toInt(),
    "Teal" to 0xFF80CBC4.toInt(),
    "Mint" to 0xFFC8E6C9.toInt(),
    "Sage" to 0xFFC5D6C0.toInt(),
    "Olive" to 0xFFBCAAA4.toInt(),
    "Lavender" to 0xFFD1C4E9.toInt(),
    "Lilac" to 0xFFE1BEE7.toInt(),
    "Sand" to 0xFFD7CCC8.toInt(),
    "Slate" to 0xFF90A4AE.toInt(),
    "Charcoal" to 0xFF546E7A.toInt(),
    "Graphite" to 0xFF455A64.toInt(),
    "Navy" to 0xFF3F51B5.toInt()
)

val FLOOR_COLORS = listOf(
    "Oak" to 0xFFD7B899.toInt(),
    "Maple" to 0xFFE6D3B3.toInt(),
    "Walnut" to 0xFF8D6E63.toInt(),
    "Cherry" to 0xFFA1887F.toInt(),
    "Espresso" to 0xFF5D4037.toInt(),
    "White" to 0xFFECEFF1.toInt(),
    "Grey" to 0xFFB0BEC5.toInt(),
    "Slate" to 0xFF607D8B.toInt(),
    "Sage" to 0xFFC5D6C0.toInt(),
    "Sand" to 0xFFE6D3B3.toInt(),
    "Rose" to 0xFFE8C4C4.toInt(),
    "Blush" to 0xFFF8BBD0.toInt(),
    "Terracotta" to 0xFFD7997A.toInt(),
    "Marble" to 0xFFF5F5F5.toInt(),
    "Terrazzo" to 0xFFD7D2CC.toInt(),
    "Concrete" to 0xFF9E9E9E.toInt(),
    "Checker" to 0xFFCFD8DC.toInt(),
    "Ocean" to 0xFF80DEEA.toInt(),
    "Emerald" to 0xFFA5D6A7.toInt(),
    "Midnight" to 0xFF455A64.toInt()
)

fun colorNameArgb(name: String): Int? {
    val t = name.lowercase()
    val map = mapOf(
        "white" to 0xFFECEFF1.toInt(), "ivory" to 0xFFFFF8E1.toInt(),
        "cream" to 0xFFF5E6C8.toInt(), "peach" to 0xFFFFDAB9.toInt(),
        "blush" to 0xFFF8BBD0.toInt(), "pink" to 0xFFF8BBD0.toInt(),
        "rose" to 0xFFE8C4C4.toInt(), "coral" to 0xFFFFAB91.toInt(),
        "orange" to 0xFFD7997A.toInt(), "terracotta" to 0xFFD7997A.toInt(),
        "mustard" to 0xFFE6C86E.toInt(), "yellow" to 0xFFFFF59D.toInt(),
        "sky" to 0xFFB3E5FC.toInt(), "blue" to 0xFFB3E5FC.toInt(),
        "ocean" to 0xFF80DEEA.toInt(), "turquoise" to 0xFF80DEEA.toInt(),
        "teal" to 0xFF80CBC4.toInt(), "mint" to 0xFFC8E6C9.toInt(),
        "green" to 0xFFC8E6C9.toInt(), "sage" to 0xFFC5D6C0.toInt(),
        "olive" to 0xFFBCAAA4.toInt(), "lavender" to 0xFFD1C4E9.toInt(),
        "purple" to 0xFFD1C4E9.toInt(), "lilac" to 0xFFE1BEE7.toInt(),
        "beige" to 0xFFD7CCC8.toInt(), "sand" to 0xFFD7CCC8.toInt(),
        "gray" to 0xFF9E9E9E.toInt(), "grey" to 0xFF9E9E9E.toInt(),
        "slate" to 0xFF90A4AE.toInt(), "dark" to 0xFF546E7A.toInt(),
        "charcoal" to 0xFF546E7A.toInt(), "graphite" to 0xFF455A64.toInt(),
        "navy" to 0xFF3F51B5.toInt(), "red" to 0xFFEF9A9A.toInt(),
        "gold" to 0xFFE6C86E.toInt(), "silver" to 0xFFCFD8DC.toInt()
    )
    return map.entries.filter { t.contains(it.key) }.maxByOrNull { it.key.length }?.value
}
