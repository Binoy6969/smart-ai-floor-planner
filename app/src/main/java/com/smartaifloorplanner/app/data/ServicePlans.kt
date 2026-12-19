package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.sqrt

enum class ServiceKind(val id: String, val title: String, val emoji: String) {
    ELECTRICAL("electrical", "Electrical Plan", "⚡"),
    PLUMBING("plumbing", "Plumbing Plan", "🚰"),
    LIGHTING("lighting", "Lighting Plan", "💡")
}

/** A symbol placed on a service plan. [symbol] is a short code shown in the marker (L, F, S, WC…). */
data class ServicePoint(
    val x: Float,
    val y: Float,
    val symbol: String,
    val label: String,
    val loadW: Int = 0,
    val circuit: String = ""
)

/** A schematic run between two plan points: supply (water/circuit) or drain. */
data class ServiceLine(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val kind: String = "supply"
)

data class ServicePlan(
    val kind: ServiceKind,
    val floor: Int,
    val points: List<ServicePoint> = emptyList(),
    val lines: List<ServiceLine> = emptyList(),
    val legend: List<Pair<String, String>> = emptyList(),
    val notes: List<String> = emptyList(),
    val totalLoadW: Int = 0,
    val schedule: List<Pair<String, Int>> = emptyList()
)

/**
 * Original, deterministic offline service-plan engine.
 * Derives electrical, plumbing and lighting schematic layouts from the rooms and openings of a project.
 * These are planning overlays for concepts and coordination — not stamped engineering drawings.
 */
object ServicePlans {

    fun build(project: Project, kind: ServiceKind, floor: Int): ServicePlan {
        val rooms = project.rooms.filter { it.floor == floor }
        return when (kind) {
            ServiceKind.ELECTRICAL -> electrical(project, rooms, floor)
            ServiceKind.PLUMBING -> plumbing(project, rooms, floor)
            ServiceKind.LIGHTING -> lighting(project, rooms, floor)
        }
    }

    private fun clampTo(room: Room, x: Float, y: Float, margin: Float = 22f): Pair<Float, Float> {
        val mx = minOf(margin, room.w / 2f - 1f).coerceAtLeast(1f)
        val my = minOf(margin, room.h / 2f - 1f).coerceAtLeast(1f)
        return x.coerceIn(room.x + mx, room.x + room.w - mx) to y.coerceIn(room.y + my, room.y + room.h - my)
    }

    private fun area(room: Room): Float = room.w * room.h / 10000f

    private fun wallPoint(room: Room, wall: Int, pos: Float): Pair<Float, Float> = when (wall) {
        0 -> (room.x + pos) to room.y
        1 -> (room.x + room.w) to (room.y + pos)
        2 -> (room.x + pos) to (room.y + room.h)
        else -> room.x to (room.y + pos)
    }

    private fun firstDoor(project: Project, room: Room): Opening? =
        project.openings.firstOrNull { it.roomId == room.id && it.kind != "window" }
            ?: project.openings.firstOrNull { it.roomId == room.id }

    // ------------------------------------------------------------------ electrical

    private fun electrical(project: Project, rooms: List<Room>, floor: Int): ServicePlan {
        val points = mutableListOf<ServicePoint>()
        val lines = mutableListOf<ServiceLine>()
        val schedule = mutableListOf<Pair<String, Int>>()
        var total = 0
        var circuitNo = 0

        if (rooms.isNotEmpty()) {
            val dbX = rooms.minOf { it.x } - 34f
            val dbY = rooms.minOf { it.y } - 34f
            points.add(ServicePoint(dbX, dbY, "DB", "Distribution board", 0, "Main"))
        }

        for (room in rooms) {
            val style = Furnish.styleForName(room.name)
            val a = area(room)
            circuitNo++
            val circuit = "C$circuitNo"

            // Ceiling lights: roughly one 12 W LED point per 10 m²
            val lightCount = max(1, ceil(a / 10f).toInt()).coerceAtMost(6)
            val lightPositions = mutableListOf<Pair<Float, Float>>()
            if (lightCount == 1) {
                lightPositions.add(clampTo(room, room.cx, room.cy))
            } else {
                val cols = if (lightCount <= 3) lightCount else ceil(lightCount / 2f).toInt()
                val rows = ceil(lightCount.toFloat() / cols).toInt()
                var placed = 0
                for (r in 0 until rows) {
                    for (cIdx in 0 until cols) {
                        if (placed >= lightCount) break
                        val fx = (cIdx + 1f) / (cols + 1f)
                        val fy = if (rows == 1) 0.5f else 0.22f + 0.56f * r / (rows - 1)
                        lightPositions.add(clampTo(room, room.x + room.w * fx, room.y + room.h * fy, 30f))
                        placed++
                    }
                }
            }
            lightPositions.forEachIndexed { i, (lx, ly) ->
                points.add(ServicePoint(lx, ly, "L", "${room.name} • LED ceiling light 12 W", 12, circuit))
                if (i == 0 && rooms.isNotEmpty()) {
                    lines.add(ServiceLine(rooms.minOf { it.x } - 34f, rooms.minOf { it.y } - 34f, lx, ly, "circuit"))
                }
            }
            total += lightPositions.size * 12
            schedule.add("${room.name} – light points" to lightPositions.size)

            // Ceiling fan in living/bed/dining/kids/office/studio rooms of useful size
            if (style in setOf("living", "bedroom", "dining", "kids", "office", "studio") && a >= 6.0f) {
                val (fx, fy) = clampTo(room, room.cx, room.cy + minOf(28f, room.h * 0.14f), 34f)
                points.add(ServicePoint(fx, fy, "F", "${room.name} • ceiling fan 60 W", 60, circuit))
                total += 60
                schedule.add("${room.name} – ceiling fans" to 1)
            }

            // Socket outlets along walls: at least 2, plus one per additional 7 m²
            val socketCount = max(2, ceil(a / 7f).toInt()).coerceAtMost(8)
            for (i in 0 until socketCount) {
                val t = (i + 1f) / (socketCount + 1f)
                val onTop = i % 2 == 0
                val (sx, sy) = if (onTop) {
                    clampTo(room, room.x + room.w * t, room.y + 16f, 16f)
                } else {
                    clampTo(room, room.x + room.w * t, room.y + room.h - 16f, 16f)
                }
                points.add(ServicePoint(sx, sy, "S", "${room.name} • 6 A socket point", 100, circuit))
            }
            total += socketCount * 100
            schedule.add("${room.name} – socket points" to socketCount)

            // Switch beside the door (or on the bottom wall when no door exists)
            val door = firstDoor(project, room)
            val (swx, swy) = if (door != null) {
                val (px, py) = wallPoint(room, door.wall, door.pos)
                val inside = when (door.wall) {
                    0 -> px to (room.y + 26f)
                    1 -> (room.x + room.w - 26f) to py
                    2 -> px to (room.y + room.h - 26f)
                    else -> (room.x + 26f) to py
                }
                clampTo(room, inside.first + if (door.wall == 1) 0f else 22f, inside.second, 18f)
            } else {
                clampTo(room, room.x + 40f, room.y + room.h - 26f, 18f)
            }
            points.add(ServicePoint(swx, swy, "SW", "${room.name} • switch board", 0, circuit))

            // Air-conditioner point in larger bedrooms / living / office
            if (style in setOf("bedroom", "living", "office", "studio") && a >= 9.0f) {
                val (ax, ay) = clampTo(room, room.cx + room.w * 0.24f, room.y + 22f, 20f)
                points.add(ServicePoint(ax, ay, "AC", "${room.name} • AC point (16 A)", 1500, circuit))
                total += 1500
                schedule.add("${room.name} – AC points" to 1)
            }

            // Wet / kitchen appliance points
            when (style) {
                "bathroom" -> {
                    val (wx, wy) = clampTo(room, room.x + 26f, room.y + 26f, 18f)
                    points.add(ServicePoint(wx, wy, "WH", "${room.name} • geyser point (16 A)", 2000, circuit))
                    total += 2000
                    schedule.add("${room.name} – geyser points" to 1)
                }
                "kitchen" -> {
                    val (kx, ky) = clampTo(room, room.cx, room.y + 24f, 18f)
                    points.add(ServicePoint(kx, ky, "K", "${room.name} • kitchen power point (16 A)", 2500, circuit))
                    total += 2500
                    val (rx, ry) = clampTo(room, room.x + 24f, room.y + 24f, 18f)
                    points.add(ServicePoint(rx, ry, "R", "${room.name} • refrigerator point", 200, circuit))
                    total += 200
                    schedule.add("${room.name} – kitchen appliance points" to 2)
                }
                "living", "studio" -> {
                    val (tx, ty) = clampTo(room, room.cx, room.y + room.h - 22f, 18f)
                    points.add(ServicePoint(tx, ty, "TV", "${room.name} • TV / media point", 150, circuit))
                    total += 150
                }
                "terrace" -> {
                    val (tx, ty) = clampTo(room, room.cx, room.cy, 22f)
                    points.add(ServicePoint(tx, ty, "WP", "${room.name} • weatherproof outdoor light/socket", 100, circuit))
                    total += 100
                }
            }
        }

        val legend = listOf(
            "DB" to "Distribution board",
            "L" to "LED ceiling light • 12 W",
            "F" to "Ceiling fan • 60 W",
            "S" to "6 A socket point • 100 W assumed",
            "SW" to "Switch board",
            "AC" to "AC point (16 A) • 1500 W",
            "WH" to "Geyser (16 A) • 2000 W",
            "K / R" to "Kitchen 16 A / fridge • 2500 W / 200 W",
            "TV" to "TV / media point • 150 W",
            "WP" to "Weatherproof outdoor point • 100 W"
        )
        val notes = listOf(
            "Connected load on this floor: ${String.format(java.util.Locale.US, "%.2f", total / 1000f)} kW (${schedule.sumOf { it.second }} points).",
            "One circuit per room is suggested for planning; split loads and size cables/breakers per local electrical code.",
            "Provide 30 mA RCD protection, proper earthing and licensed electrical supervision before construction."
        )
        return ServicePlan(
            kind = ServiceKind.ELECTRICAL, floor = floor, points = points, lines = lines,
            legend = legend, notes = notes, totalLoadW = total, schedule = schedule
        )
    }

    // ------------------------------------------------------------------ plumbing

    private fun plumbing(project: Project, rooms: List<Room>, floor: Int): ServicePlan {
        val points = mutableListOf<ServicePoint>()
        val lines = mutableListOf<ServiceLine>()
        val schedule = mutableListOf<Pair<String, Int>>()

        val wetRooms = rooms.filter { r ->
            Furnish.styleForName(r.name) in setOf("bathroom", "kitchen", "terrace", "dressing")
        }
        val allRooms = rooms.ifEmpty { return ServicePlan(ServiceKind.PLUMBING, floor) }

        val inletX = allRooms.minOf { it.x } - 38f
        val inletY = allRooms.minOf { it.y } - 38f
        points.add(ServicePoint(inletX, inletY, "IN", "Incoming water supply / riser"))

        for (room in wetRooms) {
            val style = Furnish.styleForName(room.name)
            val roomPoints = mutableListOf<ServicePoint>()
            fun add(x: Float, y: Float, code: String, label: String) {
                val (cx, cy) = clampTo(room, x, y, 20f)
                roomPoints.add(ServicePoint(cx, cy, code, "${room.name} • $label"))
            }
            when (style) {
                "bathroom" -> {
                    add(room.x + 32f, room.y + 36f, "WC", "water closet")
                    add(room.x + room.w - 34f, room.y + 34f, "WB", "wash basin")
                    add(room.x + room.w - 36f, room.y + room.h - 36f, "SH", "shower / floor drain")
                    add(room.cx, room.y + 20f, "WH", "water heater")
                    if (area(room) >= 5.2f) add(room.x + 32f, room.y + room.h - 36f, "WM", "washing machine")
                    schedule.add("${room.name} – bathroom fixtures" to roomPoints.size)
                }
                "kitchen" -> {
                    add(room.cx - minOf(35f, room.w * 0.15f), room.y + 32f, "SK", "kitchen sink")
                    add(room.cx + minOf(45f, room.w * 0.18f), room.cy + 10f, "FD", "floor drain")
                    if (area(room) >= 6.5f) add(room.x + 34f, room.y + 34f, "WM", "washing machine / dishwasher")
                    schedule.add("${room.name} – sink & drain" to 2)
                }
                "terrace" -> {
                    add(room.x + 30f, room.y + 30f, "TP", "garden tap")
                    add(room.x + 30f, room.y + 56f, "FD", "floor drain")
                    add(room.x + room.w - 30f, room.y + 32f, "WT", "rainwater / overhead tank outlet")
                    schedule.add("${room.name} – outdoor tap & drain" to 3)
                }
                "dressing" -> {
                    // typically no wet points
                }
            }
            if (roomPoints.isEmpty()) continue

            // Drain stack just outside the room's top-right corner
            val dsX = room.x + room.w + 24f
            val dsY = room.y + 24f
            points.add(ServicePoint(dsX, dsY, "DS", "${room.name} • drain stack"))
            // Supply main from the riser to the room's first point and on to every fixture
            var prevX = inletX
            var prevY = inletY
            roomPoints.forEach { pt ->
                lines.add(ServiceLine(prevX, prevY, pt.x, pt.y, "supply"))
                prevX = pt.x
                prevY = pt.y
                if (pt.symbol in setOf("WC", "WB", "SH", "SK", "FD", "TP", "WM")) {
                    lines.add(ServiceLine(pt.x, pt.y, dsX, dsY, "drain"))
                }
            }
            points.addAll(roomPoints)
        }

        val legend = listOf(
            "IN" to "Incoming supply / riser",
            "WC" to "Water closet",
            "WB" to "Wash basin",
            "SH" to "Shower + floor drain",
            "WH" to "Water heater",
            "SK" to "Kitchen sink",
            "FD" to "Floor drain",
            "WM" to "Washing machine / dishwasher",
            "TP / WT" to "Garden tap / tank outlet",
            "DS" to "Drain stack"
        )
        val notes = listOf(
            "Schematic only: solid supply runs feed fixtures from the riser; dashed drain runs fall to the nearest stack.",
            "Pipe sizes, slopes, traps, venting and hot-water returns must follow local plumbing codes.",
            "Keep wet areas on the same stack where possible and provide accessible cleanouts."
        )
        return ServicePlan(
            kind = ServiceKind.PLUMBING, floor = floor, points = points, lines = lines,
            legend = legend, notes = notes, schedule = schedule
        )
    }

    // ------------------------------------------------------------------ lighting

    private fun lighting(project: Project, rooms: List<Room>, floor: Int): ServicePlan {
        val points = mutableListOf<ServicePoint>()
        val schedule = mutableListOf<Pair<String, Int>>()
        var total = 0

        fun targetLux(style: String): Int = when (style) {
            "living" -> 150
            "bedroom" -> 100
            "kitchen" -> 300
            "bathroom" -> 150
            "dining" -> 200
            "office", "studio" -> 300
            "kids" -> 150
            "corridor", "dressing" -> 100
            "terrace" -> 60
            "parking" -> 50
            "pooja" -> 100
            else -> 120
        }

        for (room in rooms) {
            val style = Furnish.styleForName(room.name)
            val a = area(room)
            val lux = targetLux(style)
            // 1200 lm LED panel (~15 W), utilisation × maintenance ≈ 0.55 → ~660 effective lm
            val panelCount = max(1, ceil(a * lux / 660f).toInt()).coerceAtMost(12)
            val cols = ceil(sqrt((panelCount * room.w / max(1f, room.h)).toDouble()).toFloat()).toInt().coerceIn(1, panelCount)
            val rows = ceil(panelCount.toFloat() / cols).toInt()
            var placed = 0
            for (r in 0 until rows) {
                for (cIdx in 0 until cols) {
                    if (placed >= panelCount) break
                    val fx = (cIdx + 1f) / (cols + 1f)
                    val fy = (r + 1f) / (rows + 1f)
                    val (px, py) = clampTo(room, room.x + room.w * fx, room.y + room.h * fy, 26f)
                    points.add(ServicePoint(px, py, "L", "${room.name} • LED panel 15 W / 1200 lm", 15))
                    placed++
                }
            }
            total += panelCount * 15
            schedule.add("${room.name} – LED panels (${lux} lx target)" to panelCount)

            // Task / accent layers
            fun accent(x: Float, y: Float, code: String, label: String, watts: Int) {
                val (px, py) = clampTo(room, x, y, 18f)
                points.add(ServicePoint(px, py, code, "${room.name} • $label", watts))
                total += watts
            }
            when (style) {
                "kitchen" -> {
                    val n = 2
                    for (i in 0 until n) accent(room.x + room.w * (i + 1f) / (n + 1f), room.y + 16f, "T", "under-cabinet task strip 9 W", 9)
                    schedule.add("${room.name} – task strips" to n)
                }
                "bathroom" -> {
                    accent(room.cx, room.y + 16f, "T", "mirror light 12 W", 12)
                    accent(room.cx, room.y + room.h - 16f, "T", "shower downlight 9 W", 9)
                    schedule.add("${room.name} – mirror / shower lights" to 2)
                }
                "office", "studio" -> {
                    accent(room.cx, room.y + room.h - 24f, "T", "desk task lamp 9 W", 9)
                    schedule.add("${room.name} – desk task light" to 1)
                }
                "bedroom" -> {
                    if (a >= 7f) {
                        accent(room.cx - 55f, room.y + 22f, "T", "bedside reading light 7 W", 7)
                        accent(room.cx + 55f, room.y + 22f, "T", "bedside reading light 7 W", 7)
                        schedule.add("${room.name} – bedside lights" to 2)
                    }
                }
                "living" -> {
                    accent(room.x + 26f, room.y + room.h - 26f, "A", "floor / accent lamp 9 W", 9)
                    schedule.add("${room.name} – accent lamp" to 1)
                }
                "dining" -> {
                    accent(room.cx, room.cy, "P", "pendant over dining table 18 W", 18)
                    schedule.add("${room.name} – pendant" to 1)
                }
                "kids" -> {
                    accent(room.x + 26f, room.y + 24f, "A", "night light 5 W", 5)
                    schedule.add("${room.name} – night light" to 1)
                }
                "corridor" -> {
                    if (a >= 4f && panelCount < 6) {
                        accent(room.cx, room.y + 16f, "T", "wall sconce 7 W", 7)
                        schedule.add("${room.name} – wall sconce" to 1)
                    }
                }
            }
        }

        val legend = listOf(
            "L" to "Recessed LED panel • 1200 lm / 15 W",
            "T" to "Task / mirror / under-cabinet light",
            "P" to "Pendant over dining table • 18 W",
            "A" to "Accent / floor / night light",
            "Note" to "Effective lumens per panel ≈ 660 lm (utilisation × maintenance 0.55)"
        )
        val notes = listOf(
            "Connected lighting load on this floor: ${total} W (${schedule.sumOf { it.second }} luminaires).",
            "Panel counts target typical residential illuminance by room (living 150 lx, kitchen 300 lx, bedroom 100 lx).",
            "Use warm 2700–3000 K in living and bedrooms, neutral 3500–4000 K in kitchen and bathrooms, and CRI ≥ 90 throughout."
        )
        return ServicePlan(
            kind = ServiceKind.LIGHTING, floor = floor, points = points, lines = emptyList(),
            legend = legend, notes = notes, totalLoadW = total, schedule = schedule
        )
    }

    // ------------------------------------------------------------------ advanced editable data

    /** Builds a fully detailed, persisted plan from the deterministic engine. */
    /**
     * Stable signature of the rooms and openings on [floor]. When it no longer matches the
     * signature stored in a generated plan, the plan is stale and should be regenerated.
     */
    fun sourceSignature(project: Project, floor: Int): String {
        val rooms = project.rooms.filter { it.floor == floor }
        val sb = StringBuilder()
        rooms.forEach { r ->
            sb.append(r.id).append(':').append(r.x.toInt()).append(',').append(r.y.toInt()).append(',')
                .append(r.w.toInt()).append(',').append(r.h.toInt()).append(',').append(r.name).append(';')
        }
        val roomIds = rooms.map { it.id }.toSet()
        project.openings.filter { it.roomId in roomIds }.forEach { o ->
            sb.append(o.roomId).append('/').append(o.wall).append(',').append(o.pos.toInt()).append(',')
                .append(o.width.toInt()).append(',').append(o.kind).append(';')
        }
        return Integer.toHexString(sb.toString().hashCode())
    }

    fun buildData(project: Project, kind: ServiceKind, floor: Int, name: String? = null): ServicePlanData {
        val legacy = build(project, kind, floor)
        val fixtures = legacy.points.map { pt ->
            ServiceFixture(
                symbol = pt.symbol,
                label = pt.label,
                x = pt.x, y = pt.y,
                loadW = pt.loadW,
                circuit = pt.circuit,
                spec = specFor(kind, pt.symbol),
                room = project.rooms.firstOrNull { it.floor == floor && it.contains(pt.x, pt.y) }?.name ?: "—"
            )
        }
        val runs = legacy.lines.map { l ->
            ServiceRun(
                x1 = l.x1, y1 = l.y1, x2 = l.x2, y2 = l.y2,
                kind = l.kind,
                size = when (kind) {
                    ServiceKind.ELECTRICAL -> "2.5 mm²"
                    ServiceKind.PLUMBING -> if (l.kind == "drain") "75 mm" else "20 mm"
                    ServiceKind.LIGHTING -> "1.5 mm²"
                }
            )
        }
        val circuits = when (kind) {
            ServiceKind.LIGHTING -> buildLightingCircuits(fixtures)
            ServiceKind.ELECTRICAL -> buildElectricalCircuits(fixtures)
            ServiceKind.PLUMBING -> emptyList()
        }
        val extra = when (kind) {
            ServiceKind.ELECTRICAL -> listOf(
                "Cable sizes are indicative copper, multicore, 90 °C; derate for grouping and ambient temperature.",
                "Split large circuits, verify voltage drop (< 3.5% final circuit) and coordinate breakers with the distribution board."
            )
            ServiceKind.PLUMBING -> listOf(
                "Provide traps and vents at every fixture; slope 40 mm drains 1:60 and 75–110 mm drains 1:100.",
                "Pressure-test supply lines before closing walls; insulate hot lines and provide isolation valves at each wet room."
            )
            ServiceKind.LIGHTING -> listOf(
                "Illuminance targets by room: living 150 lx, kitchen 300 lx, bedroom 100 lx, bath 150 lx, study 300 lx.",
                "Use CRI ≥ 90; 2700–3000 K in living/bedrooms, 3500–4000 K in kitchen/bathrooms."
            )
        }
        return ServicePlanData(
            kind = kind.id,
            floor = floor,
            name = name ?: "${kind.title} — Floor ${floor + 1}",
            fixtures = fixtures,
            runs = runs,
            circuits = circuits,
            notes = legacy.notes + extra,
            sourceHash = sourceSignature(project, floor),
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun buildElectricalCircuits(fixtures: List<ServiceFixture>): List<ServiceCircuit> {
        return fixtures.groupBy { it.circuit.ifBlank { "Misc" } }.map { (circuit, items) ->
            val load = items.sumOf { it.loadW * it.qty }
            val heavy = items.any { it.symbol in setOf("AC", "WH", "K", "R") }
            val socket = items.any { it.symbol in setOf("S", "TV", "WP") }
            ServiceCircuit(
                name = circuit,
                area = items.map { it.room }.distinct().joinToString(", "),
                points = items.sumOf { it.qty },
                loadW = load,
                diversity = if (heavy) 0.8f else if (socket) 0.6f else 0.9f,
                cable = if (heavy) "4 mm²" else if (socket) "2.5 mm²" else "1.5 mm²",
                breaker = if (heavy) "32 A" else if (socket) "16 A" else "6 A",
                notes = items.map { it.symbol }.distinct().joinToString(", ")
            )
        }.sortedBy { it.name }
    }

    private fun buildLightingCircuits(fixtures: List<ServiceFixture>): List<ServiceCircuit> {
        val load = fixtures.sumOf { it.loadW * it.qty }
        return listOf(
            ServiceCircuit(
                name = "L1",
                area = "All rooms",
                points = fixtures.sumOf { it.qty },
                loadW = load,
                diversity = 0.9f,
                cable = if (load > 1200) "2.5 mm²" else "1.5 mm²",
                breaker = if (load > 1200) "16 A" else "6 A",
                notes = "Lighting final circuit"
            )
        )
    }

    private fun specFor(kind: ServiceKind, symbol: String): String = when (kind) {
        ServiceKind.ELECTRICAL -> when (symbol) {
            "DB" -> "8-way distribution board, 30 mA RCD"
            "L" -> "12 W LED luminaire, ~1000 lm"
            "F" -> "Ceiling fan, 60 W"
            "S" -> "6 A switched socket, 2.5 mm²"
            "SW" -> "6 A switch board"
            "AC" -> "16 A AC point, 4 mm²"
            "WH" -> "16 A water-heater point, 4 mm²"
            "K" -> "16 A kitchen power point, 4 mm²"
            "R" -> "Refrigerator point, 2.5 mm²"
            "TV" -> "TV / media point, 2.5 mm²"
            "WP" -> "IP65 weatherproof point, 2.5 mm²"
            else -> "Electrical point"
        }
        ServiceKind.PLUMBING -> when (symbol) {
            "IN" -> "25 mm incoming supply / riser"
            "WC" -> "WC, 15 mm feed, 100 mm drain"
            "WB" -> "Wash basin, 15 mm feed, 40 mm drain"
            "SH" -> "Shower, 15 mm feed, 40 mm floor drain"
            "WH" -> "Water heater, 20 mm feed"
            "SK" -> "Kitchen sink, 20 mm feed, 40 mm drain"
            "FD" -> "Floor drain, 75 mm"
            "WM" -> "Washing machine, 15 mm feed, 40 mm drain"
            "TP" -> "Garden tap, 20 mm feed"
            "WT" -> "Overhead tank outlet, 25 mm"
            "DS" -> "100 mm drain stack with vent"
            else -> "Plumbing fixture"
        }
        ServiceKind.LIGHTING -> when (symbol) {
            "L" -> "LED panel 15 W / 1200 lm / 4000 K / CRI ≥ 90"
            "T" -> "Task / mirror light 9 W / 3000 K"
            "P" -> "Dining pendant 18 W / 3000 K"
            "A" -> "Accent / night light 9 W / 2700 K"
            else -> "Luminaire"
        }
    }
}

/** Draws a service plan on top of a washed-out floor plan in the exact same frame as Exporter.planBitmap. */
object ServicePlanRenderer {

    fun accentColor(kind: ServiceKind): Int = when (kind) {
        ServiceKind.ELECTRICAL -> 0xFFD97706.toInt()
        ServiceKind.PLUMBING -> 0xFF0284C7.toInt()
        ServiceKind.LIGHTING -> 0xFF7C3AED.toInt()
    }

    fun bitmap(project: Project, unit: LengthUnit, floor: Int, plan: ServicePlan): Bitmap {
        val frame = Exporter.planFrame(project, floor)
        val base = Exporter.planBitmap(project, unit, floor)
        val bmp = base.copy(Bitmap.Config.ARGB_8888, true) ?: base
        val c = Canvas(bmp)
        val sc = (bmp.width / 1000f).coerceIn(0.75f, 2.2f)
        val accent = accentColor(plan.kind)

        // Wash out the plan so service symbols stay readable
        c.drawColor(android.graphics.Color.argb(150, 255, 255, 255))

        // Schematic lines (supply / circuit solid, drain dashed)
        plan.lines.forEach { l ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.2f * sc
                color = if (l.kind == "drain") 0xFF8D6E63.toInt() else accent
                alpha = 185
                if (l.kind == "drain") pathEffect = DashPathEffect(floatArrayOf(11f * sc, 7f * sc), 0f)
                strokeCap = Paint.Cap.ROUND
            }
            c.drawLine(frame.x(l.x1), frame.y(l.y1), frame.x(l.x2), frame.y(l.y2), p)
        }

        // Symbol markers
        val r = 17f * sc
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * sc
        }
        val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCCFFFFFF.toInt() }
        plan.points.forEach { pt ->
            val cx = frame.x(pt.x)
            val cy = frame.y(pt.y)
            c.drawCircle(cx, cy, r + 2.5f * sc, halo)
            c.drawCircle(cx, cy, r, fill)
            c.drawCircle(cx, cy, r, ring)
            val label = pt.symbol
            val size = when {
                label.length <= 1 -> 19f * sc
                label.length == 2 -> 15f * sc
                else -> 11.5f * sc
            }
            codePaint.textSize = size
            val fm = codePaint.fontMetrics
            c.drawText(label, cx, cy - (fm.ascent + fm.descent) / 2f, codePaint)
        }

        // Legend panel (top-left)
        val pad = 16f * sc
        val rowH = 25f * sc
        val boxW = 330f * sc
        val boxH = pad * 2 + (34f + 22f + plan.legend.size * 25f) * sc
        val left = 18f * sc
        val top = 18f * sc
        c.drawRoundRect(RectF(left, top, left + boxW, top + boxH), 14f * sc, 14f * sc, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF2FFFFFF.toInt() })
        c.drawRoundRect(RectF(left, top, left + boxW, top + boxH), 14f * sc, 14f * sc, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent; style = Paint.Style.STROKE; strokeWidth = 2.2f * sc
        })
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent; typeface = Typeface.DEFAULT_BOLD; textSize = 19f * sc
        }
        c.drawText("${plan.kind.emoji} ${plan.kind.title.uppercase()} • F${plan.floor + 1}", left + 14f * sc, top + 28f * sc, titlePaint)
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF44506A.toInt(); textSize = 12.5f * sc }
        val sub = if (plan.totalLoadW > 0) {
            "Connected load ${String.format(java.util.Locale.US, "%.2f", plan.totalLoadW / 1000f)} kW • total ${plan.totalLoadW} W"
        } else "Schematic layout • not for construction"
        c.drawText(sub, left + 14f * sc, top + 46f * sc, subPaint)
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1F2A3C.toInt(); textSize = 13f * sc }
        val codeTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent; typeface = Typeface.DEFAULT_BOLD; textSize = 13f * sc
        }
        var y = top + 72f * sc
        plan.legend.forEach { (code, desc) ->
            c.drawText(code, left + 14f * sc, y, codeTxt)
            c.drawText(desc, left + 88f * sc, y, rowPaint)
            y += rowH
        }

        // Footer notes in the empty footer band of the base plan
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF37474F.toInt(); textSize = 12.5f * sc }
        val noteStartY = frame.y(frame.maxY - 86f)
        plan.notes.forEachIndexed { i, note ->
            c.drawText("• $note", 30f * sc, noteStartY + i * 19f * sc, notePaint)
        }
        return bmp
    }
}
