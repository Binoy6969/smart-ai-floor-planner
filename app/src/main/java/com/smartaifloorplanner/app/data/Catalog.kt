package com.smartaifloorplanner.app.data

import android.content.Context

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
        CatalogItem("dining_set", "Dining Set", "Tables", "\uD83C\uDF7D\uFE0F", 160f, 90f, 75f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt(), 0xFF455A64.toInt())),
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
            sill = 120f, openingKind = "window"),
        CatalogItem("door_french", "French Door", "Openings", "\uD83D\uDEAA", 150f, 12f, 210f,
            listOf(0xFFECEFF1.toInt(), 0xFF8D6E63.toInt(), 0xFF546E7A.toInt()),
            sill = 0f, openingKind = "double"),
        CatalogItem("door_glass_slide", "Glass Sliding Door", "Openings", "\uD83E\uDE9F", 200f, 12f, 220f,
            listOf(0xFF80DEEA.toInt(), 0xFFB0BEC5.toInt(), 0xFF546E7A.toInt()),
            sill = 0f, openingKind = "sliding"),
        CatalogItem("door_garage", "Garage Door", "Openings", "\uD83D\uDE97", 240f, 12f, 210f,
            listOf(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt(), 0xFF8D6E63.toInt()),
            sill = 0f, openingKind = "sliding"),
        CatalogItem("window_floor", "Floor-to-Ceiling Window", "Openings", "\uD83E\uDE9F", 200f, 12f, 230f,
            listOf(0xFFB3E5FC.toInt(), 0xFFE0F7FA.toInt(), 0xFFFFF9C4.toInt()),
            sill = 0f, openingKind = "window"),
        CatalogItem("window_bay", "Bay Window", "Openings", "\uD83E\uDE9F", 180f, 12f, 150f,
            listOf(0xFFB3E5FC.toInt(), 0xFFE0F7FA.toInt()),
            sill = 60f, openingKind = "window"),
        CatalogItem("archway_open", "Open Archway", "Openings", "\uD83D\uDEB6", 120f, 12f, 215f,
            listOf(0xFFECEFF1.toInt(), 0xFFD7CCC8.toInt(), 0xFF90A4AE.toInt()),
            sill = 0f, openingKind = "open"),
        // Extra kitchen appliances & fittings
        CatalogItem("oven", "Built-in Oven", "Kitchen", "\u2668\uFE0F", 60f, 60f, 90f,
            listOf(0xFFB0BEC5.toInt(), 0xFF424242.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("range_hood", "Range Hood", "Kitchen", "\uD83D\uDCA8", 90f, 50f, 60f,
            listOf(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt(), 0xFF37474F.toInt())),
        CatalogItem("coffee_machine", "Coffee Machine", "Kitchen", "\u2615", 35f, 40f, 35f,
            listOf(0xFF424242.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("toaster", "Toaster", "Kitchen", "\uD83C\uDF5E", 30f, 20f, 20f,
            listOf(0xFFCFD8DC.toInt(), 0xFF8D6E63.toInt())),
        CatalogItem("wine_rack", "Wine Rack", "Kitchen", "\uD83C\uDF77", 60f, 35f, 100f,
            listOf(0xFF6D4C41.toInt(), 0xFF3E2723.toInt(), 0xFFBCAAA4.toInt())),
        CatalogItem("breakfast_bar", "Breakfast Bar", "Kitchen", "\uD83E\uDD50", 160f, 45f, 100f,
            listOf(0xFFD7CCC8.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        // Extra bath fittings
        CatalogItem("bidet", "Bidet", "Bath", "\uD83D\uDEBF", 40f, 60f, 40f,
            listOf(0xFFF5F5F5.toInt(), 0xFFE0F7FA.toInt())),
        CatalogItem("jacuzzi", "Jacuzzi", "Bath", "\uD83D\uDEC1", 200f, 200f, 65f,
            listOf(0xFFB3E5FC.toInt(), 0xFFE0F7FA.toInt(), 0xFFF5F5F5.toInt())),
        CatalogItem("vanity_unit", "Bath Vanity", "Bath", "\uD83E\uDE9E", 100f, 55f, 85f,
            listOf(0xFFD7CCC8.toInt(), 0xFFECEFF1.toInt(), 0xFF6D4C41.toInt())),
        // Kids
        CatalogItem("crib", "Baby Crib", "Kids", "\uD83E\uDDF8", 120f, 70f, 95f,
            listOf(0xFFF5F5F5.toInt(), 0xFFFFE0B2.toInt(), 0xFFC8E6C9.toInt(), 0xFFB3E5FC.toInt())),
        CatalogItem("changing_table", "Changing Table", "Kids", "\uD83C\uDF7C", 90f, 55f, 95f,
            listOf(0xFFECEFF1.toInt(), 0xFFD7CCC8.toInt())),
        CatalogItem("toy_chest", "Toy Chest", "Kids", "\uD83E\uDDF8", 90f, 45f, 50f,
            listOf(0xFFFFCC80.toInt(), 0xFF81D4FA.toInt(), 0xFFA5D6A7.toInt(), 0xFFF48FB1.toInt())),
        CatalogItem("kids_desk", "Kids Desk", "Kids", "\u270F\uFE0F", 90f, 55f, 65f,
            listOf(0xFF90CAF9.toInt(), 0xFFA5D6A7.toInt(), 0xFFFFCC80.toInt())),
        // Office
        CatalogItem("filing_cabinet", "Filing Cabinet", "Office", "\uD83D\uDDC4\uFE0F", 50f, 60f, 130f,
            listOf(0xFF90A4AE.toInt(), 0xFFECEFF1.toInt(), 0xFF546E7A.toInt())),
        CatalogItem("printer", "Printer", "Office", "\uD83D\uDDA8\uFE0F", 50f, 45f, 30f,
            listOf(0xFFECEFF1.toInt(), 0xFF546E7A.toInt())),
        CatalogItem("whiteboard", "Whiteboard", "Office", "\uD83D\uDCCB", 150f, 6f, 100f,
            listOf(0xFFF5F5F5.toInt(), 0xFFE0F7FA.toInt())),
        CatalogItem("conference_table", "Conference Table", "Office", "\uD83E\uDD1D", 240f, 110f, 75f,
            listOf(0xFF6D4C41.toInt(), 0xFFECEFF1.toInt(), 0xFFD7CCC8.toInt())),
        CatalogItem("workstation", "L-Shaped Desk", "Office", "\uD83D\uDDA5\uFE0F", 180f, 160f, 75f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt(), 0xFF37474F.toInt())),
        // Appliances & comfort
        CatalogItem("ac_unit", "AC Unit", "Appliances", "\u2744\uFE0F", 100f, 28f, 32f,
            listOf(0xFFF5F5F5.toInt(), 0xFFCFD8DC.toInt())),
        CatalogItem("ceiling_fan", "Ceiling Fan", "Appliances", "\uD83C\uDF00", 120f, 120f, 25f,
            listOf(0xFFECEFF1.toInt(), 0xFF8D6E63.toInt(), 0xFF37474F.toInt())),
        CatalogItem("radiator", "Radiator", "Appliances", "\u2668\uFE0F", 80f, 15f, 60f,
            listOf(0xFFF5F5F5.toInt(), 0xFFCFD8DC.toInt())),
        CatalogItem("speaker", "Speaker", "Appliances", "\uD83D\uDD0A", 30f, 30f, 100f,
            listOf(0xFF37474F.toInt(), 0xFF6D4C41.toInt())),
        CatalogItem("projector", "Projector", "Appliances", "\uD83D\uDCFD\uFE0F", 35f, 30f, 15f,
            listOf(0xFFECEFF1.toInt(), 0xFF546E7A.toInt())),
        CatalogItem("water_heater", "Water Heater", "Appliances", "\uD83D\uDEBF", 40f, 40f, 90f,
            listOf(0xFFECEFF1.toInt(), 0xFFCFD8DC.toInt())),
        // Extra lighting
        CatalogItem("chandelier", "Chandelier", "Lighting", "\u2728", 80f, 80f, 70f,
            listOf(0xFFFFF176.toInt(), 0xFFFFD54F.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("wall_sconce", "Wall Sconce", "Lighting", "\uD83D\uDD06", 20f, 12f, 30f,
            listOf(0xFFFFF176.toInt(), 0xFFFFB74D.toInt(), 0xFFE0E0E0.toInt())),
        CatalogItem("strip_light", "LED Strip Light", "Lighting", "\uD83D\uDCCF", 160f, 6f, 4f,
            listOf(0xFFFFF59D.toInt(), 0xFFB3E5FC.toInt(), 0xFFF8BBD0.toInt())),
        // Extra decor
        CatalogItem("vase", "Vase", "Decor", "\uD83C\uDFFA", 25f, 25f, 45f,
            listOf(0xFF80CBC4.toInt(), 0xFFF8BBD0.toInt(), 0xFFD7CCC8.toInt(), 0xFF90CAF9.toInt())),
        CatalogItem("sculpture", "Sculpture", "Decor", "\uD83D\uDDFF", 40f, 40f, 90f,
            listOf(0xFFD7CCC8.toInt(), 0xFF90A4AE.toInt(), 0xFF6D4C41.toInt())),
        CatalogItem("cushion", "Cushions", "Decor", "\uD83E\uDDF6", 45f, 45f, 15f,
            listOf(0xFFFFAB91.toInt(), 0xFF80CBC4.toInt(), 0xFFFFF59D.toInt(), 0xFFCE93D8.toInt())),
        CatalogItem("room_divider", "Room Divider", "Decor", "\uD83D\uDDC2\uFE0F", 160f, 8f, 180f,
            listOf(0xFFD7CCC8.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        // Outdoor & garden
        CatalogItem("pool", "Swimming Pool", "Outdoor", "\uD83C\uDFCA", 500f, 280f, 15f,
            listOf(0xFF4FC3F7.toInt(), 0xFF29B6F6.toInt(), 0xFF80DEEA.toInt())),
        CatalogItem("patio_table", "Patio Table", "Outdoor", "\u26F1\uFE0F", 140f, 80f, 75f,
            listOf(0xFF8D6E63.toInt(), 0xFF90A4AE.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("lounger", "Sun Lounger", "Outdoor", "\uD83C\uDFD6\uFE0F", 70f, 190f, 35f,
            listOf(0xFFECEFF1.toInt(), 0xFF80DEEA.toInt(), 0xFFFFCC80.toInt())),
        CatalogItem("parasol", "Parasol", "Outdoor", "\u26F1\uFE0F", 220f, 220f, 230f,
            listOf(0xFFF8BBD0.toInt(), 0xFFFFF59D.toInt(), 0xFFB3E5FC.toInt(), 0xFFA5D6A7.toInt())),
        CatalogItem("bbq_grill", "BBQ Grill", "Outdoor", "\uD83C\uDF56", 100f, 55f, 100f,
            listOf(0xFF424242.toInt(), 0xFFB0BEC5.toInt(), 0xFF8D6E63.toInt())),
        CatalogItem("garden_bench", "Garden Bench", "Outdoor", "\uD83E\uDE91", 130f, 55f, 80f,
            listOf(0xFF8D6E63.toInt(), 0xFFD7CCC8.toInt(), 0xFF5D4037.toInt())),
        CatalogItem("planter_box", "Planter Box", "Outdoor", "\uD83C\uDF3F", 120f, 40f, 45f,
            listOf(0xFF8D6E63.toInt(), 0xFFA5D6A7.toInt(), 0xFFBCAAA4.toInt())),
        CatalogItem("fence", "Garden Fence", "Outdoor", "\uD83D\uDEA7", 200f, 8f, 110f,
            listOf(0xFFD7CCC8.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("swing", "Garden Swing", "Outdoor", "\uD83E\uDE81", 120f, 70f, 180f,
            listOf(0xFF8D6E63.toInt(), 0xFF80DEEA.toInt())),
        CatalogItem("fire_pit", "Fire Pit", "Outdoor", "\uD83D\uDD25", 90f, 90f, 35f,
            listOf(0xFF6D4C41.toInt(), 0xFF90A4AE.toInt(), 0xFF424242.toInt())),
        // Indian heritage & wellness additions (original shapes/colours)
        CatalogItem("pooja_mandir", "Pooja Mandir", "Decor", "\uD83D\uDED5", 90f, 45f, 180f,
            listOf(0xFF8D6E63.toInt(), 0xFFD7B899.toInt(), 0xFFC9A227.toInt())),
        CatalogItem("diya_stand", "Diya Stand", "Decor", "\uD83E\uDE94", 25f, 25f, 65f,
            listOf(0xFFC9A227.toInt(), 0xFFB87333.toInt(), 0xFF8D6E63.toInt())),
        CatalogItem("meditation_mat", "Meditation Mat", "Decor", "\uD83E\uDDD8", 180f, 60f, 2f,
            listOf(0xFF8FA98F.toInt(), 0xFFD7CCC8.toInt(), 0xFF80CBC4.toInt(), 0xFFCE93D8.toInt())),
        CatalogItem("pet_bed", "Pet Bed", "Outdoor", "\uD83D\uDC3E", 70f, 55f, 20f,
            listOf(0xFFBCAAA4.toInt(), 0xFFE6C86E.toInt(), 0xFF90CAF9.toInt(), 0xFFA5D6A7.toInt())),
        CatalogItem("car", "Car", "Outdoor", "\uD83D\uDE97", 180f, 430f, 150f,
            listOf(0xFFECEFF1.toInt(), 0xFF90A4AE.toInt(), 0xFFEF9A9A.toInt(), 0xFF80CBC4.toInt())),
        CatalogItem("grab_bar", "Grab Bar", "Bath", "\u267F", 45f, 8f, 6f,
            listOf(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt(), 0xFFB0BEC5.toInt())),
        CatalogItem("ev_charger", "EV Charger", "Appliances", "\u26A1", 25f, 12f, 40f,
            listOf(0xFFECEFF1.toInt(), 0xFF37474F.toInt(), 0xFF80DEEA.toInt())),
        // Landscape & exterior additions (original shapes/colours)
        CatalogItem("gazebo", "Gazebo", "Outdoor", "\u26FA", 320f, 320f, 270f,
            listOf(0xFF8D6E63.toInt(), 0xFFECEFF1.toInt(), 0xFF80CBC4.toInt(), 0xFFD7CCC8.toInt())),
        CatalogItem("pergola", "Pergola", "Outdoor", "\uD83C\uDFD5\uFE0F", 320f, 260f, 250f,
            listOf(0xFF8D6E63.toInt(), 0xFFA1887F.toInt(), 0xFF607D8B.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("outdoor_sofa", "Outdoor Sofa", "Outdoor", "\uD83D\uDECB\uFE0F", 180f, 85f, 75f,
            listOf(0xFF80CBC4.toInt(), 0xFFD7CCC8.toInt(), 0xFF90A4AE.toInt(), 0xFF8D6E63.toInt())),
        CatalogItem("outdoor_kitchen", "Outdoor Kitchen", "Outdoor", "\uD83C\uDF73", 220f, 70f, 90f,
            listOf(0xFF90A4AE.toInt(), 0xFF8D6E63.toInt(), 0xFF37474F.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("pathway", "Garden Path", "Outdoor", "\uD83E\uDDF1", 90f, 40f, 3f,
            listOf(0xFFBCAAA4.toInt(), 0xFFD7CCC8.toInt(), 0xFF90A4AE.toInt(), 0xFFA1887F.toInt())),
        CatalogItem("pond", "Garden Pond", "Outdoor", "\uD83D\uDCA7", 260f, 180f, 10f,
            listOf(0xFF4FC3F7.toInt(), 0xFF4DD0E1.toInt(), 0xFF80DEEA.toInt(), 0xFF26A69A.toInt())),
        CatalogItem("fountain", "Fountain", "Outdoor", "\u26F2", 120f, 120f, 140f,
            listOf(0xFFB0BEC5.toInt(), 0xFFCFD8DC.toInt(), 0xFF90A4AE.toInt(), 0xFF80DEEA.toInt())),
        CatalogItem("garden_light", "Garden Light", "Outdoor", "\uD83C\uDFEE", 20f, 20f, 60f,
            listOf(0xFF455A64.toInt(), 0xFF37474F.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("wall_panel", "Wall Panel", "Decor", "\uD83D\uDDBC\uFE0F", 120f, 4f, 200f,
            listOf(0xFFD7CCC8.toInt(), 0xFFA1887F.toInt(), 0xFF607D8B.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("shoe_cabinet", "Shoe Cabinet", "Storage", "\uD83D\uDC5F", 100f, 35f, 100f,
            listOf(0xFFD7CCC8.toInt(), 0xFF8D6E63.toInt(), 0xFFECEFF1.toInt(), 0xFF607D8B.toInt())),
        // Rooftop & terrace additions (original shapes/colours)
        CatalogItem("terrace_deck", "Rooftop Deck", "Rooftop", "\uD83E\uDEB5", 400f, 300f, 8f,
            listOf(0xFFC8A27A.toInt(), 0xFFA1887F.toInt(), 0xFFD7CCC8.toInt(), 0xFF9E9E9E.toInt())),
        CatalogItem("rooftop_parapet", "Rooftop Parapet", "Rooftop", "\uD83E\uDDF1", 240f, 15f, 100f,
            listOf(0xFFB0BEC5.toInt(), 0xFFD7CCC8.toInt(), 0xFF90A4AE.toInt(), 0xFFECEFF1.toInt())),
        CatalogItem("rooftop_pergola", "Rooftop Pergola", "Rooftop", "\u26F1\uFE0F", 300f, 240f, 245f,
            listOf(0xFFA1887F.toInt(), 0xFFECEFF1.toInt(), 0xFF546E7A.toInt(), 0xFFC8A27A.toInt())),
        CatalogItem("rooftop_garden", "Rooftop Garden Bed", "Rooftop", "\uD83C\uDF31", 180f, 60f, 55f,
            listOf(0xFF8D6E63.toInt(), 0xFFA5D6A7.toInt(), 0xFF90A4AE.toInt(), 0xFFD7CCC8.toInt())),
        CatalogItem("solar_panel", "Solar Panel Array", "Rooftop", "\uD83D\uDD06", 200f, 120f, 35f,
            listOf(0xFF1E3A5F.toInt(), 0xFF263238.toInt(), 0xFF37474F.toInt(), 0xFF0D47A1.toInt())),
        CatalogItem("water_tank", "Water Tank", "Rooftop", "\uD83D\uDCA7", 150f, 150f, 150f,
            listOf(0xFF90A4AE.toInt(), 0xFFECEFF1.toInt(), 0xFF37474F.toInt(), 0xFF80DEEA.toInt())),
        CatalogItem("rooftop_bar", "Rooftop Bar Counter", "Rooftop", "\uD83C\uDF79", 220f, 70f, 105f,
            listOf(0xFF8D6E63.toInt(), 0xFF455A64.toInt(), 0xFFD7CCC8.toInt(), 0xFFA1887F.toInt())),
        CatalogItem("skylight", "Skylight", "Rooftop", "\uD83E\uDE9F", 120f, 120f, 14f,
            listOf(0xFF80DEEA.toInt(), 0xFF90A4AE.toInt(), 0xFFB3E5FC.toInt(), 0xFFCFD8DC.toInt()))
    )

    val categories: List<String> = listOf("All") + items.map { it.category }.distinct()

    private val byId = items.associateBy { it.id }

    /** User-defined furniture from My Library, registered at app start so it behaves like any catalog item. */
    private val customById = java.util.concurrent.ConcurrentHashMap<String, CatalogItem>()

    fun registerCustom(list: List<CatalogItem>) {
        customById.clear()
        list.forEach { customById[it.id] = it }
    }

    fun find(id: String): CatalogItem? = byId[id] ?: customById[id]

    fun findByName(text: String): CatalogItem? {
        val t = text.lowercase().trim()
        if (t.isEmpty()) return null
        byId[t]?.let { return it }
        customById[t]?.let { return it }
        customById.values.firstOrNull { it.name.lowercase() == t }?.let { return it }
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
            "passage" to "passageway", "walkway" to "passageway", "gateway" to "passageway", "archway" to "archway_open",
            "pool" to "pool", "swimming" to "pool", "jacuzzi" to "jacuzzi", "hot tub" to "jacuzzi",
            "bidet" to "bidet", "crib" to "crib", "baby bed" to "crib", "cradle" to "crib",
            "nursery" to "crib", "changing" to "changing_table", "toy" to "toy_chest",
            "kids desk" to "kids_desk", "filing" to "filing_cabinet", "printer" to "printer",
            "whiteboard" to "whiteboard", "conference" to "conference_table", "boardroom" to "conference_table",
            "workstation" to "workstation", "l-shaped desk" to "workstation", "corner desk" to "workstation",
            "air conditioner" to "ac_unit", "aircon" to "ac_unit", "split ac" to "ac_unit",
            "ceiling fan" to "ceiling_fan", "radiator" to "radiator", "speaker" to "speaker",
            "soundbar" to "speaker", "projector" to "projector", "geyser" to "water_heater",
            "water heater" to "water_heater", "oven" to "oven", "range hood" to "range_hood",
            "chimney" to "range_hood", "coffee machine" to "coffee_machine", "espresso" to "coffee_machine",
            "toaster" to "toaster", "wine" to "wine_rack", "breakfast bar" to "breakfast_bar",
            "chandelier" to "chandelier", "sconce" to "wall_sconce", "strip light" to "strip_light",
            "vase" to "vase", "sculpture" to "sculpture", "statue" to "sculpture", "cushion" to "cushion",
            "divider" to "room_divider", "partition screen" to "room_divider",
            "lounger" to "lounger", "sunbed" to "lounger", "sun lounger" to "lounger",
            "parasol" to "parasol", "umbrella" to "parasol", "bbq" to "bbq_grill", "grill" to "bbq_grill",
            "garden bench" to "garden_bench", "planter" to "planter_box", "patio" to "patio_table",
            "garden table" to "patio_table", "outdoor table" to "patio_table", "swing" to "swing",
            "fire pit" to "fire_pit", "chabutra" to "fire_pit", "french door" to "door_french",
            "garage" to "door_garage", "glass door" to "door_glass_slide", "bay window" to "window_bay",
            "floor-to-ceiling" to "window_floor", "floor window" to "window_floor", "archway opening" to "archway_open",
            "mandir" to "pooja_mandir", "puja" to "pooja_mandir", "pooja" to "pooja_mandir", "temple" to "pooja_mandir",
            "diya" to "diya_stand", "lamp stand" to "diya_stand", "yoga mat" to "meditation_mat", "meditation" to "meditation_mat",
            "pet bed" to "pet_bed", "dog bed" to "pet_bed", "cat bed" to "pet_bed", "car" to "car",
            "grab bar" to "grab_bar", "handrail" to "grab_bar", "ev charger" to "ev_charger", "charger" to "ev_charger",
            "cabana" to "gazebo", "garden gazebo" to "gazebo", "pergola" to "pergola", "outdoor sofa" to "outdoor_sofa",
            "garden sofa" to "outdoor_sofa", "outdoor kitchen" to "outdoor_kitchen", "bbq counter" to "outdoor_kitchen",
            "garden path" to "pathway", "stepping stone" to "pathway", "pond" to "pond", "water feature" to "pond",
            "water body" to "pond", "fountain" to "fountain", "garden light" to "garden_light", "pathway light" to "garden_light",
            "wall panel" to "wall_panel", "panelling" to "wall_panel", "paneling" to "wall_panel",
            "shoe cabinet" to "shoe_cabinet", "footwear" to "shoe_cabinet",
            "dining set" to "dining_set", "dining suite" to "dining_set",
            "rooftop deck" to "terrace_deck", "terrace deck" to "terrace_deck", "deck" to "terrace_deck",
            "rooftop parapet" to "rooftop_parapet", "parapet" to "rooftop_parapet", "roof wall" to "rooftop_parapet",
            "rooftop pergola" to "rooftop_pergola", "roof pergola" to "rooftop_pergola",
            "rooftop garden" to "rooftop_garden", "roof garden" to "rooftop_garden", "green roof" to "rooftop_garden",
            "rooftop planter" to "rooftop_garden", "planter bed" to "rooftop_garden",
            "solar panel" to "solar_panel", "solar" to "solar_panel", "photovoltaic" to "solar_panel", "pv panel" to "solar_panel",
            "water tank" to "water_tank", "overhead tank" to "water_tank", "rooftop tank" to "water_tank",
            "rooftop bar" to "rooftop_bar", "bar counter" to "rooftop_bar", "roof bar" to "rooftop_bar",
            "skylight" to "skylight", "roof window" to "skylight", "roof light" to "skylight",
            "rooftop" to "terrace_deck"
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

/**
 * Local-only catalog helpers: starred favourites and recently used items.
 * Stored on device in SharedPreferences — no account, no network.
 */
class CatalogPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("catalog_prefs", Context.MODE_PRIVATE)

    fun favorites(): Set<String> = prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()

    fun isFavorite(id: String): Boolean = id in favorites()

    fun toggleFavorite(id: String): Set<String> {
        val next = favorites().toMutableSet()
        if (!next.add(id)) next.remove(id)
        prefs.edit().putStringSet("favorites", next).apply()
        return next
    }

    fun recents(): List<String> {
        val raw = prefs.getString("recents", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(",").filter { Catalog.find(it) != null }
    }

    fun markRecent(id: String): List<String> {
        val next = (listOf(id) + recents().filterNot { it == id }).take(12)
        prefs.edit().putString("recents", next.joinToString(",")).apply()
        return next
    }
}
