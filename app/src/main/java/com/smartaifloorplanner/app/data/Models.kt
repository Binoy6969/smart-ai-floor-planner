package com.smartaifloorplanner.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Room(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Room",
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val wallColor: Int = 0xFFECEFF1.toInt(),
    val floorColor: Int = 0xFFD7B899.toInt(),
    val floorType: String = "Wood",
    val floor: Int = 0
) {
    val cx: Float get() = x + w / 2f
    val cy: Float get() = y + h / 2f

    fun wallLength(side: Int): Float = if (side == 0 || side == 2) w else h

    fun contains(px: Float, py: Float): Boolean = px in x..(x + w) && py in y..(y + h)

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("name", name)
        .put("x", x.toDouble()).put("y", y.toDouble())
        .put("w", w.toDouble()).put("h", h.toDouble())
        .put("wallColor", wallColor.toLong() and 0xffffffffL)
        .put("floorColor", floorColor.toLong() and 0xffffffffL)
        .put("floorType", floorType)
        .put("floor", floor)

    companion object {
        fun fromJson(o: JSONObject) = Room(
            id = o.optString("id", UUID.randomUUID().toString()),
            name = o.optString("name", "Room"),
            x = o.optDouble("x", 0.0).toFloat(),
            y = o.optDouble("y", 0.0).toFloat(),
            w = o.optDouble("w", 400.0).toFloat(),
            h = o.optDouble("h", 400.0).toFloat(),
            wallColor = o.optLong("wallColor", 0xFFECEFF1L).toInt(),
            floorColor = o.optLong("floorColor", 0xFFD7B899L).toInt(),
            floorType = o.optString("floorType", "Wood"),
            floor = o.optInt("floor", 0)
        )
    }
}

/** A door or window built into a wall of a room. wall: 0=top, 1=right, 2=bottom, 3=left. */
data class Opening(
    val id: String = UUID.randomUUID().toString(),
    val roomId: String,
    val wall: Int,
    val pos: Float,           // cm along the wall from its start corner to the opening center
    val width: Float = 90f,   // cm
    val height: Float = 200f, // cm
    val sill: Float = 0f,     // cm from floor to bottom of opening
    val kind: String = "door", // door | double | sliding | window
    val name: String = "Door",
    val color: Int = 0xFF8D6E63.toInt(),
    val flip: Boolean = false,      // doors: swing to the opposite side of the wall (outward)
    val hingeFlip: Boolean = false  // single doors: hinge at the other end of the opening
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("roomId", roomId).put("wall", wall)
        .put("pos", pos.toDouble()).put("width", width.toDouble())
        .put("height", height.toDouble()).put("sill", sill.toDouble())
        .put("kind", kind).put("name", name)
        .put("color", color.toLong() and 0xffffffffL)
        .put("flip", flip).put("hingeFlip", hingeFlip)

    companion object {
        fun fromJson(o: JSONObject) = Opening(
            id = o.optString("id", UUID.randomUUID().toString()),
            roomId = o.optString("roomId", ""),
            wall = o.optInt("wall", 0),
            pos = o.optDouble("pos", 100.0).toFloat(),
            width = o.optDouble("width", 90.0).toFloat(),
            height = o.optDouble("height", 200.0).toFloat(),
            sill = o.optDouble("sill", 0.0).toFloat(),
            kind = o.optString("kind", "door"),
            name = o.optString("name", "Door"),
            color = o.optLong("color", 0xFF8D6E63L).toInt(),
            flip = o.optBoolean("flip", false),
            hingeFlip = o.optBoolean("hingeFlip", false)
        )
    }
}

data class PlacedItem(
    val id: String = UUID.randomUUID().toString(),
    val catalogId: String,
    val name: String,
    val x: Float,
    val y: Float,
    val rotation: Float = 0f,
    val w: Float,
    val d: Float,
    val h: Float,
    val color: Int,
    val floor: Int = 0
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("catalogId", catalogId).put("name", name)
        .put("x", x.toDouble()).put("y", y.toDouble())
        .put("rotation", rotation.toDouble())
        .put("w", w.toDouble()).put("d", d.toDouble()).put("h", h.toDouble())
        .put("color", color.toLong() and 0xffffffffL)
        .put("floor", floor)

    companion object {
        fun fromJson(o: JSONObject) = PlacedItem(
            id = o.optString("id", UUID.randomUUID().toString()),
            catalogId = o.optString("catalogId", ""),
            name = o.optString("name", "Item"),
            x = o.optDouble("x", 0.0).toFloat(),
            y = o.optDouble("y", 0.0).toFloat(),
            rotation = o.optDouble("rotation", 0.0).toFloat(),
            w = o.optDouble("w", 50.0).toFloat(),
            d = o.optDouble("d", 50.0).toFloat(),
            h = o.optDouble("h", 50.0).toFloat(),
            color = o.optLong("color", 0xFF607D8BL).toInt(),
            floor = o.optInt("floor", 0)
        )
    }
}

/** Interior / partition wall drawn freely on a floor (CAD wall tool). */
data class Partition(
    val id: String = UUID.randomUUID().toString(),
    val floor: Int = 0,
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val thickness: Float = 12f,
    val height: Float = 250f,
    val color: Int = 0xFF37474F.toInt()
) {
    val length: Float get() = kotlin.math.hypot((x2 - x1).toDouble(), (y2 - y1).toDouble()).toFloat()

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("floor", floor)
        .put("x1", x1.toDouble()).put("y1", y1.toDouble())
        .put("x2", x2.toDouble()).put("y2", y2.toDouble())
        .put("thickness", thickness.toDouble()).put("height", height.toDouble())
        .put("color", color.toLong() and 0xffffffffL)

    companion object {
        fun fromJson(o: JSONObject) = Partition(
            id = o.optString("id", UUID.randomUUID().toString()),
            floor = o.optInt("floor", 0),
            x1 = o.optDouble("x1", 0.0).toFloat(),
            y1 = o.optDouble("y1", 0.0).toFloat(),
            x2 = o.optDouble("x2", 100.0).toFloat(),
            y2 = o.optDouble("y2", 0.0).toFloat(),
            thickness = o.optDouble("thickness", 12.0).toFloat(),
            height = o.optDouble("height", 250.0).toFloat(),
            color = o.optLong("color", 0xFF37474FL).toInt()
        )
    }
}

/** Text annotation / dynamic label placed on the plan. */
data class PlanLabel(
    val id: String = UUID.randomUUID().toString(),
    val floor: Int = 0,
    val x: Float,
    val y: Float,
    val text: String,
    val color: Int = 0xFF1F2A3C.toInt(),
    val fontSize: Float = 13f
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("floor", floor)
        .put("x", x.toDouble()).put("y", y.toDouble())
        .put("text", text).put("color", color.toLong() and 0xffffffffL)
        .put("fontSize", fontSize.toDouble())

    companion object {
        fun fromJson(o: JSONObject) = PlanLabel(
            id = o.optString("id", UUID.randomUUID().toString()),
            floor = o.optInt("floor", 0),
            x = o.optDouble("x", 0.0).toFloat(),
            y = o.optDouble("y", 0.0).toFloat(),
            text = o.optString("text", "Label"),
            color = o.optLong("color", 0xFF1F2A3CL).toInt(),
            fontSize = o.optDouble("fontSize", 13.0).toFloat()
        )
    }
}

data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Untitled",
    val rooms: List<Room> = emptyList(),
    val items: List<PlacedItem> = emptyList(),
    val openings: List<Opening> = emptyList(),
    val wallHeight: Float = 250f,
    val wallThickness: Float = 12f,
    val updatedAt: Long = System.currentTimeMillis(),
    val template: String? = null,
    val floorCount: Int = 1,
    val floorHeight: Float = 280f,
    val partitions: List<Partition> = emptyList(),
    val labels: List<PlanLabel> = emptyList(),
    /** Optional reference floor-plan image (file name inside the app's filesDir) shown under the 2D plan for tracing. */
    val tracePath: String? = null,
    val traceFloor: Int = 0,
    val traceX: Float = 0f,
    val traceY: Float = 0f,
    val traceW: Float = 600f,
    val traceH: Float = 450f,
    val traceOpacity: Float = 0.45f,
    /** Draw a free gabled roof over the top floor in the 3D view. */
    val roofEnabled: Boolean = false,
    /** 3D lighting mood preset id: Day, Golden, Night, Studio or Cozy. */
    val lighting: String = "Day"
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("name", name)
        .put("updatedAt", updatedAt)
        .put("wallHeight", wallHeight.toDouble())
        .put("wallThickness", wallThickness.toDouble())
        .put("template", template ?: JSONObject.NULL)
        .put("floorCount", floorCount)
        .put("floorHeight", floorHeight.toDouble())
        .put("rooms", JSONArray().apply { rooms.forEach { put(it.toJson()) } })
        .put("items", JSONArray().apply { items.forEach { put(it.toJson()) } })
        .put("openings", JSONArray().apply { openings.forEach { put(it.toJson()) } })
        .put("partitions", JSONArray().apply { partitions.forEach { put(it.toJson()) } })
        .put("labels", JSONArray().apply { labels.forEach { put(it.toJson()) } })
        .put("tracePath", tracePath ?: JSONObject.NULL)
        .put("traceFloor", traceFloor)
        .put("traceX", traceX.toDouble())
        .put("traceY", traceY.toDouble())
        .put("traceW", traceW.toDouble())
        .put("traceH", traceH.toDouble())
        .put("traceOpacity", traceOpacity.toDouble())
        .put("roofEnabled", roofEnabled)
        .put("lighting", lighting)

    companion object {
        fun fromJson(o: JSONObject): Project {
            val rooms = mutableListOf<Room>()
            val ra = o.optJSONArray("rooms") ?: JSONArray()
            for (i in 0 until ra.length()) rooms.add(Room.fromJson(ra.getJSONObject(i)))
            val items = mutableListOf<PlacedItem>()
            val ia = o.optJSONArray("items") ?: JSONArray()
            for (i in 0 until ia.length()) items.add(PlacedItem.fromJson(ia.getJSONObject(i)))
            val openings = mutableListOf<Opening>()
            val oa = o.optJSONArray("openings") ?: JSONArray()
            for (i in 0 until oa.length()) openings.add(Opening.fromJson(oa.getJSONObject(i)))
            val partitions = mutableListOf<Partition>()
            val pa = o.optJSONArray("partitions") ?: JSONArray()
            for (i in 0 until pa.length()) partitions.add(Partition.fromJson(pa.getJSONObject(i)))
            val labels = mutableListOf<PlanLabel>()
            val la = o.optJSONArray("labels") ?: JSONArray()
            for (i in 0 until la.length()) labels.add(PlanLabel.fromJson(la.getJSONObject(i)))
            val maxFloor = maxOf(
                0,
                rooms.maxOfOrNull { it.floor } ?: 0,
                items.maxOfOrNull { it.floor } ?: 0,
                partitions.maxOfOrNull { it.floor } ?: 0,
                labels.maxOfOrNull { it.floor } ?: 0
            ) + 1
            return Project(
                id = o.optString("id", UUID.randomUUID().toString()),
                name = o.optString("name", "Untitled"),
                rooms = rooms,
                items = items,
                openings = openings,
                wallHeight = o.optDouble("wallHeight", 250.0).toFloat(),
                wallThickness = o.optDouble("wallThickness", 12.0).toFloat(),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                template = if (o.isNull("template")) null else o.optString("template"),
                floorCount = maxOf(o.optInt("floorCount", 1), maxFloor),
                floorHeight = o.optDouble("floorHeight", 280.0).toFloat(),
                partitions = partitions,
                labels = labels,
                tracePath = if (o.isNull("tracePath")) null else o.optString("tracePath").takeIf { it.isNotBlank() },
                traceFloor = o.optInt("traceFloor", 0),
                traceX = o.optDouble("traceX", 0.0).toFloat(),
                traceY = o.optDouble("traceY", 0.0).toFloat(),
                traceW = o.optDouble("traceW", 600.0).toFloat(),
                traceH = o.optDouble("traceH", 450.0).toFloat(),
                traceOpacity = o.optDouble("traceOpacity", 0.45).toFloat().coerceIn(0.05f, 1f),
                roofEnabled = o.optBoolean("roofEnabled", false),
                lighting = o.optString("lighting", "Day").ifBlank { "Day" }
            )
        }
    }
}

fun Project.bounds(floor: Int? = null): FloatArray? {
    val rs = if (floor == null) rooms else rooms.filter { it.floor == floor }
    val its = if (floor == null) items else items.filter { it.floor == floor }
    val parts = if (floor == null) partitions else partitions.filter { it.floor == floor }
    if (rs.isEmpty() && its.isEmpty() && parts.isEmpty()) return null
    var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE
    var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
    rs.forEach {
        minX = minOf(minX, it.x); minY = minOf(minY, it.y)
        maxX = maxOf(maxX, it.x + it.w); maxY = maxOf(maxY, it.y + it.h)
    }
    its.forEach {
        minX = minOf(minX, it.x - it.w / 2f); minY = minOf(minY, it.y - it.d / 2f)
        maxX = maxOf(maxX, it.x + it.w / 2f); maxY = maxOf(maxY, it.y + it.d / 2f)
    }
    parts.forEach {
        minX = minOf(minX, minOf(it.x1, it.x2)); minY = minOf(minY, minOf(it.y1, it.y2))
        maxX = maxOf(maxX, maxOf(it.x1, it.x2)); maxY = maxOf(maxY, maxOf(it.y1, it.y2))
    }
    return floatArrayOf(minX, minY, maxX, maxY)
}

/** Number of storeys that actually exist or contain content (at least 1). */
fun Project.usedFloorCount(): Int = maxOf(
    1,
    floorCount,
    (rooms.maxOfOrNull { it.floor } ?: 0) + 1,
    (items.maxOfOrNull { it.floor } ?: 0) + 1,
    (openings.maxOfOrNull { o -> rooms.firstOrNull { it.id == o.roomId }?.floor ?: 0 } ?: 0) + 1,
    (partitions.maxOfOrNull { it.floor } ?: 0) + 1,
    (labels.maxOfOrNull { it.floor } ?: 0) + 1
)

fun Project.areaM2(floor: Int? = null): Float =
    (if (floor == null) rooms else rooms.filter { it.floor == floor }).sumOf { (it.w * it.h / 10000f).toDouble() }.toFloat()

fun Project.floorRooms(floor: Int): List<Room> = rooms.filter { it.floor == floor }
fun Project.floorItems(floor: Int): List<PlacedItem> = items.filter { it.floor == floor }
fun Project.floorOpenings(floor: Int): List<Opening> = openings.filter { o -> rooms.any { it.id == o.roomId && it.floor == floor } }
fun Project.floorPartitions(floor: Int): List<Partition> = partitions.filter { it.floor == floor }
fun Project.floorLabels(floor: Int): List<PlanLabel> = labels.filter { it.floor == floor }
