package com.smartaifloorplanner.app.data

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/** Geometry helpers for room walls and openings. All coordinates/sizes are in centimetres. */

/** Returns [ax, ay, bx, by] of the wall in plan coordinates. wall: 0=top, 1=right, 2=bottom, 3=left. */
fun Room.wallEndpoints(wall: Int): FloatArray = when (wall) {
    0 -> floatArrayOf(x, y, x + w, y)
    1 -> floatArrayOf(x + w, y, x + w, y + h)
    2 -> floatArrayOf(x, y + h, x + w, y + h)
    else -> floatArrayOf(x, y, x, y + h)
}

/** Point on a wall at distance [pos] from its start corner. Returns (px, py). */
fun Room.wallPoint(wall: Int, pos: Float): Pair<Float, Float> = when (wall) {
    0 -> (x + pos) to y
    1 -> (x + w) to (y + pos)
    2 -> (x + pos) to (y + h)
    else -> x to (y + pos)
}

fun clampPos(room: Room, wall: Int, width: Float, pos: Float): Float {
    val len = room.wallLength(wall)
    val w = width.coerceIn(30f, max(30f, len - 10f))
    val lo = w / 2f + 5f
    val hi = max(lo, len - w / 2f - 5f)
    return pos.coerceIn(lo, hi)
}

/** Nearest wall of this room to a plan point. Returns pair (wall, pos along wall). */
fun Room.nearestWall(px: Float, py: Float): Pair<Int, Float> {
    var bestWall = 0
    var bestDist = Float.MAX_VALUE
    var bestPos = 0f
    for (wall in 0..3) {
        val e = wallEndpoints(wall)
        val dx = e[2] - e[0]
        val dy = e[3] - e[1]
        val len2 = dx * dx + dy * dy
        val t = if (len2 <= 0f) 0f else (((px - e[0]) * dx + (py - e[1]) * dy) / len2).coerceIn(0f, 1f)
        val qx = e[0] + dx * t
        val qy = e[1] + dy * t
        val d = hypot(px - qx, py - qy)
        if (d < bestDist) {
            bestDist = d
            bestWall = wall
            bestPos = t * wallLength(wall)
        }
    }
    return bestWall to bestPos
}

/** Nearest wall across all rooms within [maxDist] cm of the point. Returns (room, wall, pos) or null. */
fun Project.nearestWallAnywhere(px: Float, py: Float, maxDist: Float, floor: Int? = null): Triple<Room, Int, Float>? {
    var best: Triple<Room, Int, Float>? = null
    var bestDist = maxDist
    for (room in rooms) {
        if (floor != null && room.floor != floor) continue
        val (wall, pos) = room.nearestWall(px, py)
        val (wx, wy) = room.wallPoint(wall, pos)
        val d = hypot(px - wx, py - wy)
        if (d <= bestDist) {
            bestDist = d
            best = Triple(room, wall, pos)
        }
    }
    return best
}

/** Plan-space endpoints [ax, ay, bx, by] of an opening on its room wall. */
fun openingEndpoints(room: Room, opening: Opening): FloatArray {
    val start = opening.pos - opening.width / 2f
    val end = opening.pos + opening.width / 2f
    val a = room.wallPoint(opening.wall, start)
    val b = room.wallPoint(opening.wall, end)
    return floatArrayOf(a.first, a.second, b.first, b.second)
}

fun Project.roomOf(opening: Opening): Room? = rooms.firstOrNull { it.id == opening.roomId }

/** Unit normal pointing to the side where a door leaf swings. Windows ignore flip. */
fun Opening.inwardNormal(): Pair<Float, Float> {
    val base = when (wall) {
        0 -> 0f to 1f
        1 -> -1f to 0f
        2 -> 0f to -1f
        else -> 1f to 0f
    }
    return if (flip) (-base.first) to (-base.second) else base
}

/** True if a point is inside the opening's span on its wall (with tolerance in cm). */
fun Project.hitTestOpening(px: Float, py: Float, tolerance: Float, floor: Int? = null): Opening? {
    var best: Opening? = null
    var bestDist = tolerance
    for (o in openings.asReversed()) {
        val room = roomOf(o) ?: continue
        if (floor != null && room.floor != floor) continue
        val e = openingEndpoints(room, o)
        val dx = e[2] - e[0]
        val dy = e[3] - e[1]
        val len2 = dx * dx + dy * dy
        val t = if (len2 <= 0f) 0f else (((px - e[0]) * dx + (py - e[1]) * dy) / len2).coerceIn(0f, 1f)
        val qx = e[0] + dx * t
        val qy = e[1] + dy * t
        val d = hypot(px - qx, py - qy)
        if (d <= bestDist) {
            bestDist = d
            best = o
        }
    }
    return best
}

fun Project.itemsInRoom(room: Room): List<PlacedItem> =
    items.filter { it.floor == room.floor && it.x >= room.x && it.x <= room.x + room.w && it.y >= room.y && it.y <= room.y + room.h }

fun Project.openingsInRoom(room: Room): List<Opening> = openings.filter { it.roomId == room.id }

/** Keep items/openings inside a room after it has been resized. */
fun Project.fitContentsToRoom(roomId: String, old: Room, new: Room): Project {
    val nItems = items.map { item ->
        val inOld = item.floor == old.floor && item.x >= old.x - 1f && item.x <= old.x + old.w + 1f && item.y >= old.y - 1f && item.y <= old.y + old.h + 1f
        if (inOld) {
            val nx = item.x.coerceIn(new.x + 5f, new.x + new.w - 5f)
            val ny = item.y.coerceIn(new.y + 5f, new.y + new.h - 5f)
            item.copy(x = nx, y = ny)
        } else item
    }
    val nOpen = openings.map { o ->
        if (o.roomId == roomId) {
            val len = new.wallLength(o.wall)
            val w = min(o.width, max(30f, len - 10f))
            o.copy(width = w, pos = clampPos(new, o.wall, w, o.pos))
        } else o
    }
    return copy(items = nItems, openings = nOpen)
}

/** Resize a room by dragging a handle. handle bits: 1=left, 2=right, 4=top, 8=bottom. */
fun resizeRoom(room: Room, handle: Int, worldX: Float, worldY: Float, snap: Float = 5f): Room {
    var left = room.x
    var top = room.y
    var right = room.x + room.w
    var bottom = room.y + room.h
    val minSize = 60f
    val sx = Math.round(worldX / snap) * snap
    val sy = Math.round(worldY / snap) * snap
    if (handle and 1 != 0) left = min(sx, right - minSize)
    if (handle and 2 != 0) right = max(sx, left + minSize)
    if (handle and 4 != 0) top = min(sy, bottom - minSize)
    if (handle and 8 != 0) bottom = max(sy, top + minSize)
    // clamp extremes
    left = left.coerceIn(-1000f, 10000f)
    top = top.coerceIn(-1000f, 10000f)
    right = right.coerceIn(left + minSize, 10000f)
    bottom = bottom.coerceIn(top + minSize, 10000f)
    return room.copy(x = left, y = top, w = right - left, h = bottom - top)
}

/** Returns the resize handle under a plan point for a room, or 0. */
fun hitTestRoomHandle(room: Room, px: Float, py: Float, tol: Float, includeEdges: Boolean = false): Int {
    val l = room.x
    val t = room.y
    val r = room.x + room.w
    val b = room.y + room.h
    val cx = (l + r) / 2f
    val cy = (t + b) / 2f
    // corner bits: left=1, right=2, top=4, bottom=8
    val handles = listOf(
        5 to (l to t), 10 to (r to t), 9 to (l to b), 12 to (r to b),
        1 to (l to cy), 2 to (r to cy), 4 to (cx to t), 8 to (cx to b)
    )
    for ((code, p) in handles) {
        if (abs(px - p.first) <= tol && abs(py - p.second) <= tol) return code
    }
    if (!includeEdges) return 0
    // whole wall edges
    if (abs(py - t) <= tol && px in l..r) return 4
    if (abs(py - b) <= tol && px in l..r) return 8
    if (abs(px - l) <= tol && py in t..b) return 1
    if (abs(px - r) <= tol && py in t..b) return 2
    return 0
}


/** Hit-test a partition wall on a floor (distance to its centre line). */
fun Project.hitTestPartition(px: Float, py: Float, tolerance: Float, floor: Int? = null): Partition? {
    var best: Partition? = null
    var bestDist = Float.MAX_VALUE
    for (p in partitions.asReversed()) {
        if (floor != null && p.floor != floor) continue
        val dx = p.x2 - p.x1
        val dy = p.y2 - p.y1
        val len2 = dx * dx + dy * dy
        val t = if (len2 <= 0f) 0f else (((px - p.x1) * dx + (py - p.y1) * dy) / len2).coerceIn(0f, 1f)
        val qx = p.x1 + dx * t
        val qy = p.y1 + dy * t
        val d = hypot(px - qx, py - qy)
        val lim = tolerance + p.thickness / 2f
        if (d <= lim && d < bestDist) {
            bestDist = d
            best = p
        }
    }
    return best
}

/** Hit-test a text label on a floor. */
fun Project.hitTestLabel(px: Float, py: Float, tolerance: Float, floor: Int? = null): PlanLabel? {
    var best: PlanLabel? = null
    var bestDist = tolerance
    for (l in labels.asReversed()) {
        if (floor != null && l.floor != floor) continue
        val d = hypot(px - l.x, py - l.y)
        if (d <= bestDist) {
            bestDist = d
            best = l
        }
    }
    return best
}
