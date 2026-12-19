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
    val dimensions = mutableListOf<DimensionLine>()
    private var roof = false
    private var roofType = "gabled"
    private var roofColor = 0xFFA6513F.toInt()
    private var roofPitch = 32f
    private var roofOverhang = 35f

    fun withRoof(type: String = "gabled", color: Int = 0xFFA6513F.toInt(), pitch: Float = 32f, overhang: Float = 35f) {
        roof = true; roofType = type; roofColor = color; roofPitch = pitch; roofOverhang = overhang
    }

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

    fun partition(floor: Int, x1: Float, y1: Float, x2: Float, y2: Float, bulge: Float = 0f) {
        partitions.add(Partition(floor = floor, x1 = x1, y1 = y1, x2 = x2, y2 = y2, bulge = bulge))
    }

    fun curvedPartition(floor: Int, x1: Float, y1: Float, x2: Float, y2: Float, bulge: Float = 55f) {
        partitions.add(Partition(floor = floor, x1 = x1, y1 = y1, x2 = x2, y2 = y2, bulge = bulge))
    }

    fun dimension(floor: Int, x1: Float, y1: Float, x2: Float, y2: Float) {
        dimensions.add(DimensionLine(floor = floor, x1 = x1, y1 = y1, x2 = x2, y2 = y2))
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
        dimensions = dimensions,
        updatedAt = System.currentTimeMillis(),
        template = "gallery",
        roofEnabled = roof,
        roofType = roofType,
        roofColor = roofColor,
        roofPitch = roofPitch,
        roofOverhang = roofOverhang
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
                dimension(0, 0f, 0f, 640f, 0f)
                dimension(0, 1020f, -24f, 1020f, 780f)
            }.build()
        },

        GalleryDesign("garden_retreat", "Garden Retreat Villa", "Curved living room, outdoor kitchen, gazebo, pond & hip roof", "🌿", 1, 5, 80.6f) {
            DesignBuilder("Gallery · Garden Retreat", 1).apply {
                withRoof("hip", 0xFF546E7A.toInt(), 34f, 55f)
                room("Living Room", 0f, 0f, 520f, 420f, style = "living", floorColor = OAK)
                room("Bedroom", 520f, 0f, 400f, 300f, style = "bedroom", floorColor = WOOD)
                room("Kitchen", 520f, 300f, 400f, 160f, style = "kitchen", floorType = "Tile", floorColor = TILE)
                room("Garden", 0f, 420f, 920f, 360f, style = "studio", floorType = "Concrete", floorColor = 0xFFB8C4A8.toInt(), furnish = false)
                room("Gazebo Deck", 0f, 780f, 300f, 240f, style = "studio", floorType = "Wood", floorColor = 0xFFC8A27A.toInt(), furnish = false)
                curvedPartition(0, 260f, 70f, 260f, 330f, bulge = 65f)
                item("outdoor_sofa", 420f, 480f, 0, 0)
                item("coffee_table", 420f, 560f, 0, 0)
                item("outdoor_kitchen", 600f, 452f, 0, 0)
                itemSized("pergola", 760f, 530f, 240f, 150f, 250f, rotation = 0f)
                item("dining_set", 760f, 530f, 0f, 0)
                item("gazebo", 150f, 900f, 0f, 0)
                item("pathway", 300f, 720f, 0f, 0)
                item("pathway", 420f, 720f, 90f, 0)
                item("pond", 150f, 660f, 0f, 0)
                item("garden_light", 60f, 740f, 0f, 0)
                item("garden_light", 880f, 440f, 0f, 0)
                item("plant", 30f, 445f, 0, 0)
                item("plant", 880f, 740f, 0, 1)
                label("🌿 Garden & outdoor kitchen", 30f, 446f)
                dimension(0, 0f, 0f, 920f, 0f)
                dimension(0, -24f, 0f, -24f, 420f)
                label("F1 · Garden retreat · curved feature wall", 20f, -46f)
            }.build()
        },

        GalleryDesign("courtyard_haveli", "Courtyard Haveli", "Two floors around a courtyard, curved arches, shed roof & fountain", "🏛️", 2, 8, 112.6f) {
            DesignBuilder("Gallery · Courtyard Haveli", 2, floorHeight = 290f).apply {
                withRoof("shed", 0xFFB87333.toInt(), 26f, 50f)
                // Floor 0: U-shape around the courtyard
                room("Courtyard", 0f, 0f, 460f, 380f, floor = 0, style = "studio", floorType = "Marble", floorColor = 0xFFE8E0D0.toInt(), furnish = false)
                room("Living Room", 460f, 0f, 420f, 380f, floor = 0, style = "living", floorColor = OAK)
                room("Dining", 0f, 380f, 460f, 260f, floor = 0, style = "living", floorColor = OAK)
                room("Kitchen", 460f, 380f, 420f, 260f, floor = 0, style = "kitchen", floorType = "Tile", floorColor = TILE)
                curvedPartition(0, 460f, 0f, 460f, 380f, bulge = -70f)
                item("fountain", 230f, 190f, 0f, 0)
                item("outdoor_sofa", 110f, 300f, 0, 0)
                item("outdoor_sofa", 350f, 300f, 180, 1)
                item("garden_light", 70f, 70f, 0f, 0)
                item("garden_light", 390f, 70f, 0f, 0)
                item("garden_light", 70f, 310f, 0f, 0)
                item("garden_light", 390f, 310f, 0f, 0)
                item("plant", 40f, 40f, 0, 0)
                item("plant", 420f, 40f, 0, 1)
                item("plant", 40f, 340f, 0, 1)
                item("planter_box", 230f, 356f, 0, 0)
                label("Courtyard fountain", 170f, 460f, floor = 0)
                dimension(0, 0f, 0f, 460f, 0f)
                dimension(0, 0f, -26f, 0f, 380f)
                label("F1 · Courtyard, living, dining & kitchen", 460f, 660f, floor = 0)
                // Floor 1
                room("Master Bedroom", 0f, 0f, 460f, 380f, floor = 1, style = "bedroom", floorColor = WOOD)
                room("Study", 460f, 0f, 420f, 380f, floor = 1, style = "office", floorColor = SAGE)
                room("Family Lounge", 0f, 380f, 460f, 260f, floor = 1, style = "living", floorColor = OAK)
                room("Bath", 460f, 380f, 420f, 260f, floor = 1, style = "bathroom", floorType = "Tile", floorColor = BATH)
                item("terrace_deck", 24f, 380f, 0f, 0, floor = 1)
                dimension(1, 0f, 0f, 460f, 0f)
                label("F2 · Bedrooms, study & family lounge", 20f, 660f, floor = 1)
            }.build()
        },

        GalleryDesign("minimal_penthouse", "Minimal Penthouse", "Flat roof, open studio, curved glass wall & 360° views", "🌆", 1, 4, 66.6f) {
            DesignBuilder("Gallery · Minimal Penthouse", 1, floorHeight = 300f).apply {
                withRoof("flat", 0xFF37474F.toInt(), 15f, 45f)
                room("Open Living", 0f, 0f, 560f, 420f, style = "living", floorColor = 0xFFE6D3B3.toInt())
                room("Bedroom", 560f, 0f, 420f, 300f, style = "bedroom", floorColor = OAK)
                room("Bath", 560f, 300f, 420f, 120f, style = "bathroom", floorType = "Tile", floorColor = BATH)
                room("Sky Terrace", 0f, 420f, 980f, 260f, style = "studio", floorType = "Concrete", floorColor = GREY, furnish = false)
                curvedPartition(0, 280f, 120f, 280f, 380f, bulge = -75f)
                curvedPartition(0, 280f, 380f, 480f, 380f, bulge = 48f)
                item("outdoor_sofa", 220f, 500f, 0, 0)
                item("coffee_table", 220f, 570f, 0, 0)
                item("pathway", 560f, 500f, 0, 0)
                item("pathway", 700f, 500f, 0, 0)
                item("garden_light", 840f, 460f, 0f, 0)
                item("planter_box", 860f, 640f, 0, 0)
                item("plant", 60f, 460f, 0, 0)
                item("plant", 920f, 460f, 0, 1)
                label("Sky terrace", 30f, 446f)
                dimension(0, 0f, 0f, 980f, 0f)
                dimension(0, -26f, 0f, -26f, 420f)
                label("F1 · Minimal penthouse · curved glass feature wall", 20f, -48f)
            }.build()
        },

        GalleryDesign("rooftop_lounge", "Skyline Rooftop", "Open-air rooftop with pergola lounge, sunset bar, garden beds, solar panels & water tank", "🌇", 2, 5, 52.8f) {
            DesignBuilder("Gallery · Skyline Rooftop", 2, floorHeight = 290f).apply {
                // Floor 0: stair core below the rooftop landing
                room("Stair Core", 0f, 420f, 240f, 260f, floor = 0, style = "corridor", floorType = "Concrete", floorColor = GREY, furnish = false, openings = false)
                item("stairs", 120f, 550f, 0f, 0, floor = 0)
                label("F1 · Stair core", 30f, 648f, floor = 0)
                // Floor 1: rooftop lounge
                room("Sky Deck", 0f, 0f, 620f, 420f, floor = 1, style = "terrace", floorType = "Wood", floorColor = 0xFFC8A27A.toInt(), furnish = false)
                room("Sunset Bar", 620f, 0f, 340f, 240f, floor = 1, style = "dining", floorType = "Tile", floorColor = 0xFFD7CCC8.toInt(), furnish = false)
                room("Garden Nook", 620f, 240f, 340f, 180f, floor = 1, style = "terrace", floorType = "Concrete", floorColor = SAGE, furnish = false)
                room("Stair Landing", 0f, 420f, 240f, 260f, floor = 1, style = "corridor", floorType = "Concrete", floorColor = GREY, furnish = false)
                item("stairs", 120f, 550f, 0f, 0, floor = 1)
                // Decking runs across the sky deck
                itemSized("terrace_deck", 310f, 210f, 600f, 400f, 6f, rotation = 0f, colorIndex = 0, floor = 1)
                // Pergola lounge
                itemSized("rooftop_pergola", 300f, 125f, 260f, 170f, 245f, rotation = 0f, colorIndex = 0, floor = 1)
                item("outdoor_sofa", 300f, 100f, 0f, 0, floor = 1)
                item("coffee_table", 300f, 175f, 0f, 0, floor = 1)
                item("cushion", 250f, 100f, 0f, 0, floor = 1)
                item("cushion", 350f, 100f, 0f, 1, floor = 1)
                // Sun loungers and parasol
                item("lounger", 60f, 300f, 0f, 0, floor = 1)
                item("lounger", 145f, 300f, 0f, 1, floor = 1)
                item("parasol", 112f, 290f, 0f, 0, floor = 1)
                // Planters and deck lights
                item("rooftop_garden", 100f, 388f, 0f, 0, floor = 1)
                item("rooftop_garden", 520f, 388f, 0f, 1, floor = 1)
                item("plant", 40f, 40f, 0f, 0, floor = 1)
                item("plant", 580f, 40f, 0f, 1, floor = 1)
                item("plant", 225f, 50f, 0f, 0, floor = 1)
                item("garden_light", 40f, 200f, 0f, 0, floor = 1)
                item("garden_light", 580f, 200f, 0f, 0, floor = 1)
                item("skylight", 548f, 300f, 0f, 0, floor = 1)
                // Sunset bar
                itemSized("rooftop_bar", 790f, 55f, 280f, 65f, 105f, rotation = 0f, colorIndex = 0, floor = 1)
                item("stool", 700f, 125f, 0f, 0, floor = 1)
                item("stool", 790f, 125f, 0f, 1, floor = 1)
                item("stool", 880f, 125f, 0f, 0, floor = 1)
                item("dining_chair", 790f, 185f, 0f, 0, floor = 1)
                item("plant", 645f, 35f, 0f, 0, floor = 1)
                // Garden corner: green roof bed, solar array and water tank
                item("rooftop_garden", 712f, 272f, 0f, 1, floor = 1)
                itemSized("solar_panel", 730f, 360f, 170f, 100f, 35f, rotation = 0f, colorIndex = 0, floor = 1)
                item("water_tank", 880f, 325f, 0f, 0, floor = 1)
                // Rooftop parapet walls along the outer edges
                itemSized("rooftop_parapet", 310f, 8f, 620f, 12f, 95f, rotation = 0f, colorIndex = 0, floor = 1)
                itemSized("rooftop_parapet", 8f, 210f, 12f, 420f, 95f, rotation = 0f, colorIndex = 0, floor = 1)
                itemSized("rooftop_parapet", 790f, 8f, 340f, 12f, 95f, rotation = 0f, colorIndex = 0, floor = 1)
                itemSized("rooftop_parapet", 952f, 120f, 12f, 240f, 95f, rotation = 0f, colorIndex = 0, floor = 1)
                itemSized("rooftop_parapet", 8f, 550f, 12f, 260f, 95f, rotation = 0f, colorIndex = 0, floor = 1)
                itemSized("rooftop_parapet", 120f, 676f, 240f, 12f, 95f, rotation = 0f, colorIndex = 0, floor = 1)
                // Labels and pinned dimensions
                label("F2 · Skyline rooftop · pergola lounge, bar & garden", 20f, -46f, floor = 1)
                label("Pergola lounge", 240f, 240f, floor = 1)
                label("Sunset bar", 690f, 212f, floor = 1)
                label("Garden + solar", 650f, 430f, floor = 1)
                dimension(1, 0f, 0f, 620f, 0f)
                dimension(1, 620f, 0f, 960f, 0f)
                dimension(1, -24f, 0f, -24f, 420f)
                dimension(1, 984f, 0f, 984f, 420f)
            }.build()
        }
    )

    fun build(design: GalleryDesign): Project = design.builder()

    /** Simple pre-formatted area text used on gallery cards (m²). */
    fun areaText(d: GalleryDesign): String = String.format(java.util.Locale.US, "%.0f m²", d.areaM2)
}
