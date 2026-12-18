package com.smartaifloorplanner.app.data

import java.util.UUID

/** Curated ready-made designs for the in-app Gallery (all original, generated from the free catalog). */
data class GalleryDesign(
    val id: String,
    val name: String,
    val subtitle: String,
    val emoji: String,
    val floorCount: Int,
    val roomCount: Int,
    val areaM2: Float,
    val builder: () -> Project
)

private class DesignBuilder(val name: String, val floors: Int, val floorHeight: Float = 280f) {
    val rooms = mutableListOf<Room>()
    val items = mutableListOf<PlacedItem>()
    val openings = mutableListOf<Opening>()
    val partitions = mutableListOf<Partition>()
    val labels = mutableListOf<PlanLabel>()
    private var roof = false

    fun withRoof() { roof = true }

    fun room(
        roomName: String,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        floor: Int = 0,
        style: String = Furnish.styleForName(roomName),
        floorType: String = "Wood",
        floorColor: Int = 0xFFD7B899.toInt(),
        wallColor: Int = 0xFFECEFF1.toInt(),
        furnish: Boolean = true,
        openings: Boolean = true
    ): Room {
        val r = Room(
            name = roomName, x = x, y = y, w = w, h = h,
            wallColor = wallColor, floorColor = floorColor,
            floorType = floorType, floor = floor
        )
        rooms.add(r)
        if (furnish) {
            items.addAll(Furnish.designRoom(r, style).map { it.copy(floor = floor) })
        }
        if (openings) {
            this.openings.addAll(Furnish.defaultOpenings(r, style))
        }
        return r
    }

    fun item(catalogId: String, x: Float, y: Float, rotation: Number = 0f, colorIndex: Int = 0, floor: Int = 0) {
        Furnish.makeItem(catalogId, x, y, rotation.toFloat(), colorIndex)?.let { items.add(it.copy(floor = floor)) }
    }

    fun itemSized(
        catalogId: String, x: Float, y: Float, w: Float, d: Float, h: Float? = null,
        rotation: Number = 0f, colorIndex: Int = 0, floor: Int = 0
    ) {
        Furnish.makeItem(catalogId, x, y, rotation.toFloat(), colorIndex)?.let {
            items.add(it.copy(x = x, y = y, w = w, d = d, h = h ?: it.h, floor = floor))
        }
    }

    fun label(text: String, x: Float, y: Float, floor: Int = 0) {
        labels.add(PlanLabel(floor = floor, x = x, y = y, text = text))
    }

    fun partition(floor: Int, x1: Float, y1: Float, x2: Float, y2: Float) {
        partitions.add(Partition(floor = floor, x1 = x1, y1 = y1, x2 = x2, y2 = y2))
    }

    fun build(): Project = Project(
        id = UUID.randomUUID().toString(),
        name = name,
        rooms = rooms,
        items = items,
        openings = openings,
        wallHeight = 250f,
        wallThickness = 12f,
        floorCount = floors,
        floorHeight = floorHeight,
        partitions = partitions,
        labels = labels,
        updatedAt = System.currentTimeMillis(),
        template = "gallery",
        roofEnabled = roof
    )
}

object Gallery {

    private val WOOD = 0xFFD7B899.toInt()
    private val OAK = 0xFFE6D3B3.toInt()
    private val TILE = 0xFFCFD8DC.toInt()
    private val BATH = 0xFFD6E4EA.toInt()
    private val GREY = 0xFFB0BEC5.toInt()
    private val SAGE = 0xFFC5D6C0.toInt()

    val designs: List<GalleryDesign> = listOf(
        GalleryDesign("studio_loft", "Studio Loft", "Open studio with kitchen and bath", "🏠", 1, 3, 30.8f) {
            DesignBuilder("Gallery · Studio Loft", 1).apply {
                room("Studio", 0f, 0f, 420f, 460f, style = "studio", floorColor = OAK)
                room("Kitchen", 420f, 0f, 250f, 260f, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Bathroom", 420f, 260f, 250f, 200f, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                label("Loft · 1 floor", 20f, -26f)
            }.build()
        },

        GalleryDesign("one_bed", "One-Bedroom Flat", "Living, bedroom, kitchen, bath & hall", "🛋️", 1, 5, 67.2f) {
            DesignBuilder("Gallery · One-Bedroom Flat", 1).apply {
                room("Living Room", 0f, 0f, 520f, 420f, style = "living", floorColor = OAK)
                room("Bedroom", 520f, 0f, 440f, 420f, style = "bedroom", floorColor = WOOD)
                room("Kitchen", 0f, 420f, 380f, 280f, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Bathroom", 380f, 420f, 240f, 280f, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Hall", 620f, 420f, 340f, 280f, style = "studio", floorColor = OAK, furnish = false)
                item("coat_rack", 650f, 455f, 0)
                item("shoe_rack", 780f, 690f, 180)
                item("mirror", 950f, 560f, 90)
                item("plant", 930f, 680f, 0, 0)
                label("Hall · entrance", 630f, 470f)
            }.build()
        },

        GalleryDesign("family_flat", "Family Flat", "2 bedrooms, office, living, kitchen, bath & hall", "🏡", 1, 7, 110.9f) {
            DesignBuilder("Gallery · Family Flat", 1).apply {
                room("Living Room", 0f, 0f, 520f, 460f, style = "living", floorColor = OAK)
                room("Kitchen", 520f, 0f, 380f, 300f, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Bathroom", 520f, 300f, 380f, 160f, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Home Office", 900f, 0f, 360f, 460f, style = "office", floorColor = SAGE)
                room("Master Bedroom", 0f, 460f, 440f, 420f, style = "bedroom", floorColor = WOOD)
                room("Kids Room", 440f, 460f, 420f, 420f, style = "bedroom", floorColor = 0xFFE1D5C4.toInt())
                room("Hall", 860f, 460f, 400f, 420f, style = "studio", floorColor = OAK, furnish = false)
                item("coat_rack", 890f, 500f, 0)
                item("shoe_rack", 1050f, 840f, 180)
                item("mirror", 1220f, 600f, 90)
                item("sofa", 1060f, 700f, 90, 1)
                item("plant", 1200f, 840f, 0, 0)
                item("bookshelf", 900f, 700f, 90, 0)
                label("Family Flat · 7 rooms", 20f, -26f)
            }.build()
        },

        GalleryDesign("duplex", "Two-Storey Duplex", "Ground floor + upper floor with staircase", "🏘️", 2, 10, 160.8f) {
            DesignBuilder("Gallery · Two-Storey Duplex", 2, floorHeight = 280f).apply {
                // ---- Floor 0 (ground)
                room("Living Room", 0f, 0f, 600f, 480f, floor = 0, style = "living", floorColor = OAK)
                room("Kitchen", 600f, 0f, 400f, 300f, floor = 0, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Bathroom", 600f, 300f, 400f, 200f, floor = 0, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Hall", 600f, 480f, 400f, 320f, floor = 0, style = "studio", floorColor = OAK, furnish = false)
                room("Guest Room", 0f, 480f, 600f, 320f, floor = 0, style = "bedroom", floorColor = WOOD)
                // staircase going up (base on floor 0)
                item("stairs", 800f, 640f, floor = 0, rotation = 0f, colorIndex = 0)
                item("coat_rack", 640f, 520f, floor = 0)
                item("plant", 950f, 760f, floor = 0)
                label("F1 · Ground floor — stairs to F2", 20f, -26f, floor = 0)

                // ---- Floor 1 (upper)
                room("Master Bedroom", 0f, 0f, 600f, 480f, floor = 1, style = "bedroom", floorColor = WOOD)
                room("Family Bath", 600f, 0f, 400f, 200f, floor = 1, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Kids Room", 600f, 200f, 400f, 280f, floor = 1, style = "bedroom", floorColor = 0xFFE1D5C4.toInt())
                room("Landing", 600f, 480f, 400f, 320f, floor = 1, style = "studio", floorColor = OAK, furnish = false)
                room("Study", 0f, 480f, 600f, 320f, floor = 1, style = "office", floorColor = SAGE)
                // stairwell on the upper floor, aligned with the stairs below
                item("stairs", 800f, 640f, floor = 1, rotation = 0f, colorIndex = 2)
                item("bookshelf", 940f, 520f, floor = 1, rotation = 270f, colorIndex = 2)
                item("plant", 640f, 760f, floor = 1)
                item("armchair", 660f, 520f, floor = 1, rotation = 180f, colorIndex = 2)
                label("F2 · Upper floor — landing & stairwell", 20f, -26f, floor = 1)
            }.build()
        },

        GalleryDesign("office", "Modern Office Suite", "Open office, meeting room, manager, kitchenette, lounge & bath", "💼", 1, 6, 86.4f) {
            DesignBuilder("Gallery · Modern Office Suite", 1).apply {
                room("Open Office", 0f, 0f, 680f, 520f, style = "office", floorColor = 0xFFE6E0D6.toInt())
                room("Meeting Room", 680f, 0f, 400f, 300f, style = "office", floorColor = OAK)
                room("Manager Office", 680f, 300f, 400f, 220f, style = "office", floorColor = WOOD)
                room("Kitchenette", 0f, 520f, 380f, 280f, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Lounge", 380f, 520f, 320f, 280f, style = "living", floorColor = OAK)
                room("Bathroom", 700f, 520f, 380f, 280f, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                item("plant", 40f, 40f)
                item("plant", 40f, 480f)
                item("plant", 640f, 40f)
                item("wall_clock", 340f, 14f)
                item("coat_rack", 1020f, 540f)
                label("Office Suite · 6 rooms", 20f, -26f)
            }.build()
        },

        GalleryDesign("cafe", "Cozy Café", "Dining hall, open kitchen, WC & terrace", "☕", 1, 4, 70.0f) {
            DesignBuilder("Gallery · Cozy Café", 1).apply {
                room("Café Hall", 0f, 0f, 1000f, 460f, style = "studio", floorColor = WOOD, furnish = false)
                room("Kitchen", 0f, 460f, 450f, 240f, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("WC", 450f, 460f, 200f, 240f, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Terrace", 650f, 460f, 350f, 240f, style = "studio", floorType = "Concrete", floorColor = GREY, furnish = false)
                // café tables x4 with chairs
                listOf(200f, 420f, 640f, 860f).forEachIndexed { idx, tx ->
                    item("dining_table", tx, 230f, rotation = 0f, colorIndex = if (idx % 2 == 0) 0 else 1)
                    item("dining_chair", tx - 55f, 230f, rotation = 90f)
                    item("dining_chair", tx + 55f, 230f, rotation = 270f)
                    item("dining_chair", tx, 178f, rotation = 0f)
                    item("dining_chair", tx, 282f, rotation = 180f)
                }
                // counter / bar along the top wall
                item("kitchen_island", 500f, 60f, rotation = 0f, colorIndex = 0)
                item("kitchen_island", 680f, 60f, rotation = 0f, colorIndex = 0)
                item("stool", 450f, 110f)
                item("stool", 550f, 110f)
                item("stool", 630f, 110f)
                item("stool", 730f, 110f)
                item("plant", 60f, 60f)
                item("plant", 940f, 60f)
                item("sofa", 120f, 390f, rotation = 0f, colorIndex = 1)
                item("coffee_table", 120f, 330f)
                // terrace furniture
                item("dining_table", 750f, 580f, rotation = 0f)
                item("dining_chair", 700f, 580f, rotation = 90f)
                item("dining_chair", 800f, 580f, rotation = 270f)
                item("plant", 950f, 650f)
                item("plant", 700f, 660f)
                item("floor_lamp", 940f, 560f)
                label("☕ Café Hall · order at the counter", 30f, 40f)
                label("Terrace", 680f, 500f)
            }.build()
        },

        GalleryDesign("lshape_2bhk", "L-Shaped 2BHK", "Living, kitchen, bath, bedroom & study hall", "📐", 1, 5, 64.0f) {
            DesignBuilder("Gallery · L-Shaped 2BHK", 1).apply {
                room("Living Room", 0f, 0f, 460f, 420f, style = "living", floorColor = OAK)
                room("Kitchen", 460f, 0f, 320f, 260f, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Bathroom", 460f, 260f, 320f, 160f, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Master Bedroom", 0f, 420f, 460f, 400f, style = "bedroom", floorColor = WOOD)
                room("Study Hall", 460f, 420f, 320f, 400f, style = "studio", floorColor = OAK, furnish = false)
                item("coat_rack", 505f, 458f, 0)
                item("console_table", 488f, 560f, 90, 1)
                item("mirror", 474f, 560f, 90)
                item("shoe_rack", 600f, 790f, 180)
                item("bookshelf", 742f, 640f, 270, 2)
                item("plant", 735f, 462f, 0, 0)
                label("Study & entry hall", 480f, 444f)
                label("F1 · L-shaped 2BHK · 5 rooms", 20f, -26f)
            }.build()
        },

        GalleryDesign("terrace_villa", "Terrace Villa", "Two-floor villa with pool deck, roof & 10 rooms", "🏖️", 2, 10, 142.1f) {
            DesignBuilder("Gallery · Terrace Villa", 2, floorHeight = 280f).apply {
                withRoof()
                // ---- Floor 0
                room("Living Room", 0f, 0f, 560f, 420f, floor = 0, style = "living", floorColor = OAK)
                room("Kitchen", 560f, 0f, 380f, 280f, floor = 0, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Bathroom", 560f, 280f, 380f, 140f, floor = 0, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Hall", 560f, 420f, 380f, 300f, floor = 0, style = "studio", floorColor = OAK, furnish = false)
                room("Pool Deck", 0f, 420f, 560f, 420f, floor = 0, style = "studio", floorType = "Concrete", floorColor = GREY, furnish = false)
                item("stairs", 750f, 570f, floor = 0, rotation = 0f, colorIndex = 0)
                item("coat_rack", 590f, 455f, floor = 0)
                item("plant", 900f, 680f, floor = 0)
                item("shoe_rack", 620f, 688f, 180, floor = 0)
                itemSized("pool", 280f, 680f, 500f, 280f, 15f, colorIndex = 0, floor = 0)
                item("lounger", 110f, 484f, 90, 0, floor = 0)
                item("lounger", 310f, 484f, 90, 1, floor = 0)
                item("parasol", 470f, 478f, 0, 0, floor = 0)
                item("planter_box", 150f, 452f, 0, 0, floor = 0)
                item("plant", 36f, 816f, 0, 0, floor = 0)
                item("plant", 526f, 816f, 0, 0, floor = 0)
                label("🏊 Pool deck", 30f, 446f, floor = 0)
                label("F1 · Living, kitchen, pool deck & stairs", 20f, -26f, floor = 0)

                // ---- Floor 1
                room("Master Bedroom", 0f, 0f, 560f, 420f, floor = 1, style = "bedroom", floorColor = WOOD)
                room("Master Bath", 560f, 0f, 380f, 180f, floor = 1, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                room("Kids Room", 560f, 180f, 380f, 240f, floor = 1, style = "kids", floorColor = 0xFFE1D5C4.toInt())
                room("Study", 0f, 420f, 560f, 300f, floor = 1, style = "office", floorColor = SAGE)
                room("Landing", 560f, 420f, 380f, 300f, floor = 1, style = "studio", floorColor = OAK, furnish = false)
                item("stairs", 750f, 570f, floor = 1, rotation = 0f, colorIndex = 2)
                item("plant", 900f, 466f, floor = 1)
                item("bookshelf", 579f, 560f, 90, 0, floor = 1)
                item("armchair", 660f, 674f, 0, 2, floor = 1)
                item("floor_lamp", 900f, 682f, 0, 0, floor = 1)
                label("F2 · Bedrooms, study & landing", 20f, -26f, floor = 1)
            }.build()
        },

        GalleryDesign("yoga_studio", "Yoga & Wellness Studio", "Yoga hall, changing room & reception lounge", "🧘", 1, 3, 37.7f) {
            DesignBuilder("Gallery · Yoga Studio", 1).apply {
                room("Studio Hall", 0f, 0f, 600f, 460f, style = "studio", floorColor = OAK, furnish = false)
                room("Changing Room", 600f, 0f, 220f, 220f, style = "dressing", floorType = "Tile", floorColor = 0xFFE8D5C4.toInt())
                room("Reception Lounge", 600f, 220f, 220f, 240f, style = "studio", floorColor = WOOD, furnish = false)
                // yoga mats
                listOf(110f, 190f, 270f, 350f, 430f).forEachIndexed { i, mx ->
                    itemSized("rug", mx, 220f, 180f, 60f, 2f, rotation = 90f, colorIndex = i % 4)
                }
                item("mirror", 14f, 140f, 90)
                item("mirror", 14f, 230f, 90)
                item("mirror", 14f, 320f, 90)
                item("bench", 300f, 428f, 0, 0)
                item("speaker", 584f, 70f, 270, 0)
                item("plant", 44f, 46f, 0, 0)
                item("plant", 556f, 46f, 0, 1)
                item("plant", 44f, 418f, 0, 0)
                item("plant", 556f, 418f, 0, 1)
                label("🧘 Yoga Hall", 150f, 60f)
                // reception lounge
                item("sofa", 710f, 400f, 0, 2)
                item("console_table", 618f, 280f, 90, 0)
                item("plant", 800f, 446f, 0, 0)
                item("floor_lamp", 800f, 250f, 0, 0)
                label("Reception", 640f, 250f)
                label("F1 · Yoga studio", 20f, -26f)
            }.build()
        },

        GalleryDesign("hotel_suite", "Boutique Hotel Suite", "Bedroom, lounge, bath, dressing room & balcony", "🛎️", 1, 5, 50.9f) {
            DesignBuilder("Gallery · Boutique Hotel Suite", 1).apply {
                room("Bedroom", 0f, 0f, 480f, 420f, style = "bedroom", floorColor = WOOD)
                room("Lounge", 480f, 0f, 360f, 300f, style = "living", floorColor = OAK)
                room("Bath", 480f, 300f, 360f, 180f, style = "bathroom", floorType = "Tile", floorColor = BATH)
                room("Dressing", 0f, 420f, 260f, 160f, style = "studio", floorColor = OAK, furnish = false)
                room("Balcony", 260f, 420f, 580f, 160f, style = "studio", floorType = "Concrete", floorColor = GREY, furnish = false)
                item("wardrobe", 110f, 456f, 0, 0)
                item("dresser", 232f, 492f, 90, 0)
                item("mirror", 252f, 492f, 90)
                item("bench", 100f, 548f, 180, 0)
                item("patio_table", 430f, 500f, 0, 0)
                item("dining_chair", 430f, 450f, 0, 1)
                item("dining_chair", 430f, 550f, 180, 1)
                item("plant", 808f, 446f, 0, 0)
                item("plant", 288f, 556f, 0, 0)
                item("floor_lamp", 790f, 552f, 0, 0)
                label("Balcony", 280f, 442f)
                label("F1 · Boutique suite · 5 rooms", 20f, -26f)
            }.build()
        },

        GalleryDesign("startup_office", "Startup Studio Office", "Open office, meeting room, pantry, reception & WC", "🚀", 1, 5, 69.2f) {
            DesignBuilder("Gallery · Startup Studio Office", 1).apply {
                room("Open Office", 0f, 0f, 640f, 460f, style = "office", floorColor = 0xFFE6E0D6.toInt())
                room("Meeting Room", 640f, 0f, 380f, 320f, style = "office", floorColor = OAK)
                room("Kitchenette", 640f, 320f, 380f, 220f, style = "kitchen", floorType = "Tile", floorColor = TILE, furnish = false)
                room("Reception", 0f, 460f, 440f, 300f, style = "studio", floorColor = OAK, furnish = false)
                room("Bathroom", 440f, 460f, 200f, 300f, style = "bathroom", floorType = "Tile", floorColor = BATH, wallColor = 0xFFB3E5FC.toInt())
                item("whiteboard", 830f, 16f, 0, 0)
                item("plant", 30f, 32f, 0, 0)
                item("plant", 610f, 430f, 0, 1)
                item("wall_clock", 320f, 14f, 0, 0)
                // pantry
                item("fridge", 982f, 358f, 0, 0)
                item("kitchen_counter", 800f, 356f, 0, 0)
                item("coffee_machine", 680f, 350f, 0, 0)
                item("microwave", 740f, 352f, 0, 1)
                itemSized("breakfast_bar", 840f, 510f, 160f, 45f, 100f, rotation = 0f, colorIndex = 0)
                item("stool", 790f, 478f, 0, 0)
                item("stool", 880f, 478f, 0, 0)
                // reception
                item("rug", 120f, 590f, 0, 0)
                item("sofa", 120f, 520f, 0, 2)
                item("coffee_table", 120f, 620f, 0, 0)
                itemSized("console_table", 404f, 600f, 110f, 35f, 80f, rotation = 90f, colorIndex = 0)
                item("floor_lamp", 220f, 486f, 0, 0)
                item("plant", 30f, 722f, 0, 0)
                item("plant", 410f, 722f, 0, 1)
                label("Reception", 310f, 478f)
                label("F1 · Startup studio office · 5 rooms", 20f, -26f)
            }.build()
        }
    )

    fun build(design: GalleryDesign): Project = design.builder()

    /** Simple pre-formatted area text used on gallery cards (m²). */
    fun areaText(d: GalleryDesign): String = String.format(java.util.Locale.US, "%.0f m²", d.areaM2)
}
