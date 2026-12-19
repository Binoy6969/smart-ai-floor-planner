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
        val (qx, qy, d) = if (abs(p.bulge) < 0.01f) {
            val t = if (len2 <= 0f) 0f else (((px - p.x1) * dx + (py - p.y1) * dy) / len2).coerceIn(0f, 1f)
            val sx = p.x1 + dx * t
            val sy = p.y1 + dy * t
            Triple(sx, sy, hypot((px - sx).toDouble(), (py - sy).toDouble()).toFloat())
        } else p.nearestOnCurve(px, py)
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

// ------------------------------------------------------------------ Curved partitions & dimensions

/** Quadratic Bezier control point: chord midpoint pushed sideways so the curve midpoint sits [Partition.bulge] cm off the chord. */
fun Partition.controlPoint(): Pair<Float, Float> {
    val mx = (x1 + x2) / 2f
    val my = (y1 + y2) / 2f
    val dx = x2 - x1
    val dy = y2 - y1
    val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
    if (len < 0.001f || abs(bulge) < 0.001f) return mx to my
    val nx = -dy / len
    val ny = dx / len
    return (mx + nx * bulge * 2f) to (my + ny * bulge * 2f)
}

/** Point on a partition's centre line for t in 0..1 (straight line when bulge is zero). */
fun Partition.curvePoint(t: Float): Pair<Float, Float> {
    val (cx, cy) = controlPoint()
    val u = 1f - t
    val px = u * u * x1 + 2f * u * t * cx + t * t * x2
    val py = u * u * y1 + 2f * u * t * cy + t * t * y2
    return px to py
}

/** Flattened polyline [x0,y0,x1,y1,...] along the partition centre line. */
fun Partition.curvePoints(steps: Int = 24): FloatArray {
    val n = steps.coerceAtLeast(2)
    val out = FloatArray((n + 1) * 2)
    val (cx, cy) = controlPoint()
    for (i in 0..n) {
        val t = i.toFloat() / n
        val u = 1f - t
        out[i * 2] = u * u * x1 + 2f * u * t * cx + t * t * x2
        out[i * 2 + 1] = u * u * y1 + 2f * u * t * cy + t * t * y2
    }
    return out
}

/** True arc length of the partition centre line (polyline approximation). */
fun Partition.curveLength(): Float {
    if (abs(bulge) < 0.01f) return length
    val pts = curvePoints(20)
    var total = 0f
    var i = 2
    while (i + 1 < pts.size) {
        total += hypot((pts[i] - pts[i - 2]).toDouble(), (pts[i + 1] - pts[i - 1]).toDouble()).toFloat()
        i += 2
    }
    return total
}

/** Point at the visual middle of the curve plus its tangent direction (for drawing the bend handle). */
fun Partition.curveMidpoint(): Pair<Float, Float> = curvePoint(0.5f)

/** Signed perpendicular offset of a plan point from the chord — becomes the new bulge when the bend handle is dragged. */
fun Partition.bulgeToward(px: Float, py: Float): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
    if (len < 0.001f) return 0f
    val nx = -dy / len
    val ny = dx / len
    val mx = (x1 + x2) / 2f
    val my = (y1 + y2) / 2f
    return ((px - mx) * nx + (py - my) * ny).coerceIn(-160f, 160f)
}

/** Closest sample on a partition curve: returns (x, y, distance). */
fun Partition.nearestOnCurve(px: Float, py: Float): Triple<Float, Float, Float> {
    val pts = curvePoints(24)
    var bestX = x1
    var bestY = y1
    var bestD = Float.MAX_VALUE
    var i = 2
    while (i + 1 < pts.size) {
        val ax = pts[i - 2]; val ay = pts[i - 1]
        val bx = pts[i]; val by = pts[i + 1]
        val dx = bx - ax; val dy = by - ay
        val len2 = dx * dx + dy * dy
        val t = if (len2 <= 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / len2).coerceIn(0f, 1f)
        val qx = ax + dx * t
        val qy = ay + dy * t
        val d = hypot((px - qx).toDouble(), (py - qy).toDouble()).toFloat()
        if (d < bestD) {
            bestD = d; bestX = qx; bestY = qy
        }
        i += 2
    }
    return Triple(bestX, bestY, bestD)
}

/** Hit-test a dimension line on a floor (distance to its segment, including the text midpoint). */
fun Project.hitTestDimension(px: Float, py: Float, tolerance: Float, floor: Int? = null): DimensionLine? {
    var best: DimensionLine? = null
    var bestDist = tolerance
    for (d in dimensions.asReversed()) {
        if (floor != null && d.floor != floor) continue
        val dx = d.x2 - d.x1
        val dy = d.y2 - d.y1
        val len2 = dx * dx + dy * dy
        val t = if (len2 <= 0f) 0f else (((px - d.x1) * dx + (py - d.y1) * dy) / len2).coerceIn(0f, 1f)
        val qx = d.x1 + dx * t
        val qy = d.y1 + dy * t
        val dist = hypot((px - qx).toDouble(), (py - qy).toDouble()).toFloat()
        if (dist <= bestDist) {
            bestDist = dist
            best = d
        }
    }
    return best
}

/** Bounding box [minX,minY,maxX,maxY] of a dimension line. */
fun DimensionLine.bounds(): FloatArray =
    floatArrayOf(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2))
