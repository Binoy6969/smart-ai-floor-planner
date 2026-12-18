package com.smartaifloorplanner.app.data

import kotlin.math.max
import kotlin.math.min

/** Offline layout generator: places a curated furniture set and doors/windows inside a rectangular room. */
object Furnish {

    fun makeItem(
        catalogId: String,
        x: Float,
        y: Float,
        rotation: Float = 0f,
        colorIndex: Int = 0
    ): PlacedItem? {
        val c = Catalog.find(catalogId) ?: return null
        val colors = c.colors
        return PlacedItem(
            catalogId = c.id,
            name = c.name,
            x = x,
            y = y,
            rotation = rotation,
            w = c.w,
            d = c.d,
            h = c.h,
            color = colors[colorIndex % colors.size]
        )
    }

    fun makeOpening(
        room: Room,
        catalogId: String,
        wall: Int,
        pos: Float,
        colorIndex: Int = 0
    ): Opening? {
        val c = Catalog.find(catalogId) ?: return null
        if (!c.isOpening) return null
        val len = room.wallLength(wall)
        val width = min(c.w, max(40f, len - 20f))
        val p = pos.coerceIn(width / 2f + 5f, max(width / 2f + 5f, len - width / 2f - 5f))
        return Opening(
            roomId = room.id,
            wall = wall.coerceIn(0, 3),
            pos = p,
            width = width,
            height = c.h,
            sill = c.sill,
            kind = c.openingKind,
            name = c.name,
            color = c.colors[colorIndex % c.colors.size]
        )
    }

    /** Door on the bottom wall + window on the top/other wall, chosen per room style. */
    fun defaultOpenings(room: Room, style: String): List<Opening> {
        val out = mutableListOf<Opening>()
        fun add(id: String, wall: Int, pos: Float) {
            makeOpening(room, id, wall, pos)?.let { out.add(it) }
        }
        when (style) {
            "bedroom" -> {
                add("window", 0, room.w / 2f)
                add("door", 2, room.w * 0.78f)
            }
            "living" -> {
                add("window_wide", 0, room.w / 2f)
                add("door", 2, room.w * 0.22f)
            }
            "kitchen" -> {
                add("window_wide", 0, room.w * 0.45f)
                add("door", 1, room.h * 0.55f)
            }
            "bathroom" -> {
                add("window_small", 1, room.h * 0.78f)
                add("door", 2, room.w * 0.5f)
            }
            "office" -> {
                add("window", 0, room.w * 0.78f)
                add("door", 2, room.w * 0.28f)
            }
            "corridor" -> {
                add("window_wide", 0, room.w * 0.5f)
                add("door", 3, room.h * 0.5f)
                add("door", 1, room.h * 0.5f)
            }
            else -> {
                add("window_wide", 0, room.w * 0.62f)
                add("door", 2, room.w * 0.78f)
            }
        }
        return out
    }

    /** Places an item at an offset from the room's top-left corner, clamped inside the room. */
    private fun place(
        room: Room,
        catalogId: String,
        rx: Float,
        ry: Float,
        rotation: Float = 0f,
        colorIndex: Int = 0
    ): PlacedItem? {
        val c = Catalog.find(catalogId) ?: return null
        val rotated = ((rotation % 180f) + 180f) % 180f == 90f
        val halfW = (if (rotated) c.d else c.w) / 2f
        val halfD = (if (rotated) c.w else c.d) / 2f
        val margin = 8f
        val cx = (room.x + rx).coerceIn(
            room.x + margin + min(halfW, room.w / 2f),
            room.x + room.w - margin - min(halfW, room.w / 2f)
        )
        val cy = (room.y + ry).coerceIn(
            room.y + margin + min(halfD, room.h / 2f),
            room.y + room.h - margin - min(halfD, room.h / 2f)
        )
        return makeItem(catalogId, cx, cy, rotation, colorIndex)
    }

    fun designRoom(room: Room, style: String): List<PlacedItem> {
        val w = room.w
        val h = room.h
        val out = mutableListOf<PlacedItem>()
        fun add(id: String, x: Float, y: Float, rotation: Float = 0f, colorIndex: Int = 0) {
            place(room, id, x, y, rotation, colorIndex)?.let { out.add(it) }
        }
        when (style) {
            "bedroom" -> {
                add("double_bed", w / 2f, 25f + 100f, colorIndex = 0)
                add("nightstand", w / 2f - 85f - 25f, 25f + 30f, colorIndex = 0)
                add("nightstand", w / 2f + 85f + 25f, 25f + 30f, colorIndex = 0)
                add("wardrobe", w - 35f, h * 0.55f, rotation = 90f, colorIndex = 0)
                add("rug", w / 2f, h * 0.68f, colorIndex = 0)
                add("floor_lamp", 30f, h - 45f)
                add("plant", w - 45f, h - 45f)
                add("painting", w / 2f, 6f)
            }
            "living" -> {
                add("sofa", w / 2f, 25f + 45f, colorIndex = 0)
                add("coffee_table", w / 2f, 25f + 90f + 45f + 10f, colorIndex = 0)
                add("tv_stand", w / 2f, h - 25f, rotation = 180f)
                add("tv", w / 2f, h - 8f, rotation = 180f)
                add("armchair", w - 55f, h * 0.5f, rotation = 270f)
                add("rug", w / 2f, h * 0.55f, colorIndex = 1)
                add("bookshelf", 22f, h * 0.45f, rotation = 90f)
                add("floor_lamp", 45f, h - 50f)
                add("plant", w - 40f, 45f)
            }
            "kitchen" -> {
                add("fridge", 25f + 35f, 25f + 35f)
                add("sink_unit", 25f + 70f + 50f, 25f + 30f)
                add("stove", 25f + 70f + 100f + 30f, 25f + 30f)
                add("kitchen_counter", min(150f, w * 0.34f), 25f + 30f)
                add("dishwasher", w - 50f, 25f + 30f)
                add("dining_table", w / 2f, h * 0.64f)
                add("dining_chair", w / 2f - 45f, h * 0.64f, rotation = 90f)
                add("dining_chair", w / 2f + 45f, h * 0.64f, rotation = 270f)
                add("stool", w / 2f, h - 40f)
            }
            "bathroom" -> {
                add("bathtub", 20f + 85f, 20f + 38f)
                add("toilet", w - 50f, 45f)
                add("bathroom_sink", w - 45f, h * 0.55f, rotation = 270f)
                add("shower", 65f, h - 65f)
                add("washing_machine", 25f + 30f, h - 30f)
                add("mirror", w - 8f, h * 0.55f, rotation = 270f)
            }
            "office" -> {
                add("desk", w / 2f, 25f + 33f)
                add("office_chair", w / 2f, 25f + 65f + 35f, rotation = 180f)
                add("bookshelf", w - 22f, h * 0.5f, rotation = 270f)
                add("floor_lamp", 40f, h - 45f)
                add("plant", w - 45f, h - 45f)
                add("rug", w / 2f, h * 0.62f, colorIndex = 1)
            }
            "corridor" -> {
                add("rug", w * 0.30f, h / 2f, colorIndex = 0)
                add("rug", w * 0.72f, h / 2f, colorIndex = 1)
                add("console_table", 24f, h / 2f, rotation = 90f)
                add("mirror", 8f, h / 2f, rotation = 90f)
                add("coat_rack", w - 65f, 26f)
                add("bench", w * 0.50f, h - 25f, rotation = 180f, colorIndex = 0)
                add("plant", w - 45f, 45f)
                add("plant", w - 45f, h - 45f)
                add("painting", w * 0.35f, 8f)
            }
            else -> { // studio / generic
                add("sofa", w / 2f, 25f + 45f, colorIndex = 0)
                add("coffee_table", w / 2f, 25f + 90f + 50f)
                add("double_bed", 25f + 80f, h - 25f - 100f, rotation = 0f, colorIndex = 1)
                add("wardrobe", w - 35f, h * 0.35f, rotation = 90f)
                add("nightstand", 25f + 165f, h - 25f - 185f)
                add("rug", w / 2f, 25f + 90f + 50f, colorIndex = 0)
                add("floor_lamp", 35f, h - 45f)
                add("plant", w - 40f, 45f)
            }
        }
        return out
    }

    /** Guess a layout style from a room's name. */
    fun styleForName(name: String): String {
        val n = name.lowercase()
        return when {
            n.contains("bed") -> "bedroom"
            n.contains("living") || n.contains("lounge") || n.contains("family") -> "living"
            n.contains("kitchen") || n.contains("dining") -> "kitchen"
            n.contains("bath") || n.contains("toilet") || n.contains("wc") -> "bathroom"
            n.contains("office") || n.contains("study") || n.contains("work") -> "office"
            n.contains("corridor") || n.contains("hall") || n.contains("passage") || n.contains("entry") -> "corridor"
            else -> "studio"
        }
    }
}
