package com.smartaifloorplanner.app.data

import java.util.Locale

/**
 * Original, dependency-free ASCII DXF (R12) exporter.
 * Writes rooms, partitions, openings, furniture footprints and labels as DXF entities
 * on layers (WALLS, OPENINGS, FURNITURE, LABELS). Coordinates are in metres.
 */
object CadExporter {

    private val LAYERS = listOf("WALLS", "OPENINGS", "FURNITURE", "LABELS")

    fun build(project: Project, floor: Int? = null): String {
        val sb = StringBuilder()
        sb.append("0\nSECTION\n2\nHEADER\n")
        sb.append("9\n\$ACADVER\n1\nAC1009\n")
        sb.append("9\n\$INSUNITS\n1\n1\n")
        sb.append("0\nENDSEC\n")
        sb.append("0\nSECTION\n2\nTABLES\n")
        sb.append("0\nTABLE\n2\nLAYER\n70\n").append(LAYERS.size + 1).append("\n")
        sb.append(layerRecord("0", 7))
        for ((i, l) in LAYERS.withIndex()) sb.append(layerRecord(l, i + 1))
        sb.append("0\nENDTAB\n0\nENDSEC\n")
        sb.append("0\nSECTION\n2\nENTITIES\n")

        // local emitters (they close over sb)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, layer: String) {
            sb.append("0\nLINE\n8\n").append(layer).append("\n10\n").append(fmt(x1)).append("\n20\n").append(fmt(y1))
                .append("\n30\n0.0\n11\n").append(fmt(x2)).append("\n21\n").append(fmt(y2)).append("\n31\n0.0\n")
        }

        fun text(x: Float, y: Float, layer: String, content: String) {
            sb.append("0\nTEXT\n8\n").append(layer).append("\n10\n").append(fmt(x)).append("\n20\n").append(fmt(y))
                .append("\n40\n8.0\n1\n").append(escapeDxf(content)).append("\n")
        }

        val scopedRooms = if (floor == null) project.rooms else project.rooms.filter { it.floor == floor }
        val scopedItems = if (floor == null) project.items else project.items.filter { it.floor == floor }
        val scopedParts = if (floor == null) project.partitions else project.partitions.filter { it.floor == floor }
        val scopedLabels = if (floor == null) project.labels else project.labels.filter { it.floor == floor }
        val scopedDims = if (floor == null) project.dimensions else project.dimensions.filter { it.floor == floor }

        for (room in scopedRooms) {
            line(room.x, room.y, room.x + room.w, room.y, "WALLS")
            line(room.x, room.y, room.x, room.y + room.h, "WALLS")
            line(room.x + room.w, room.y, room.x + room.w, room.y + room.h, "WALLS")
            line(room.x + room.w, room.y + room.h, room.x, room.y + room.h, "WALLS")
            text(room.x, room.y, "LABELS", "${room.name} (${formatLen(room.w, LengthUnit.M)} x ${formatLen(room.h, LengthUnit.M)})")
        }
        for (p in scopedParts) {
            val pts = p.curvePoints(24)
            var i = 0
            while (i + 3 < pts.size) {
                line(pts[i], pts[i + 1], pts[i + 2], pts[i + 3], "WALLS")
                i += 2
            }
        }
        for (o in project.openings) {
            val room = project.rooms.firstOrNull { it.id == o.roomId } ?: continue
            if (floor != null && room.floor != floor) continue
            val e = openingEndpoints(room, o)
            line(e[0], e[1], e[2], e[3], "OPENINGS")
        }
        for (it in scopedItems) {
            val hw = it.w / 2f
            val hh = it.d / 2f
            val rad = Math.toRadians(it.rotation.toDouble())
            val cos = kotlin.math.cos(rad)
            val sin = kotlin.math.sin(rad)
            fun rot(lx: Float, ly: Float): Pair<Float, Float> {
                val wx = (it.x + (lx * cos - ly * sin)).toFloat()
                val wy = (it.y + (lx * sin + ly * cos)).toFloat()
                return wx to wy
            }
            val c1 = rot(-hw, -hh)
            val c2 = rot(hw, -hh)
            val c3 = rot(hw, hh)
            val c4 = rot(-hw, hh)
            line(c1.first, c1.second, c2.first, c2.second, "FURNITURE")
            line(c2.first, c2.second, c3.first, c3.second, "FURNITURE")
            line(c3.first, c3.second, c4.first, c4.second, "FURNITURE")
            line(c4.first, c4.second, c1.first, c1.second, "FURNITURE")
            text(it.x, it.y, "FURNITURE", it.name)
        }
        for (l0 in scopedLabels) text(l0.x, l0.y, "LABELS", l0.text)
        for (d in scopedDims) {
            line(d.x1, d.y1, d.x2, d.y2, "LABELS")
            text((d.x1 + d.x2) / 2f, (d.y1 + d.y2) / 2f, "LABELS", formatLenShort(d.length, LengthUnit.M))
        }

        sb.append("0\nENDSEC\n0\nEOF\n")
        return sb.toString()
    }

    /** Exports an editable service plan as DXF: symbols as TEXT, runs as LINEs. */
    fun buildService(plan: ServicePlanData): String {
        val sb = StringBuilder()
        sb.append("0\nSECTION\n2\nHEADER\n9\n\$ACADVER\n1\nAC1009\n0\nENDSEC\n")
        sb.append("0\nSECTION\n2\nTABLES\n0\nTABLE\n2\nLAYER\n70\n3\n")
        sb.append(layerRecord("POINTS", 1))
        sb.append(layerRecord("RUNS", 5))
        sb.append(layerRecord("LABELS", 7))
        sb.append("0\nENDTAB\n0\nENDSEC\n0\nSECTION\n2\nENTITIES\n")
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            sb.append("0\nLINE\n8\nRUNS\n10\n").append(fmt(x1)).append("\n20\n").append(fmt(y1))
                .append("\n30\n0.0\n11\n").append(fmt(x2)).append("\n21\n").append(fmt(y2)).append("\n31\n0.0\n")
        }
        fun text(x: Float, y: Float, layer: String, content: String) {
            sb.append("0\nTEXT\n8\n").append(layer).append("\n10\n").append(fmt(x)).append("\n20\n").append(fmt(y))
                .append("\n40\n12.0\n1\n").append(escapeDxf(content)).append("\n")
        }
        plan.runs.forEach { line(it.x1, it.y1, it.x2, it.y2) }
        plan.fixtures.forEach {
            text(it.x, it.y, "POINTS", it.symbol)
            text(it.x + 18f, it.y - 18f, "LABELS", it.label.ifBlank { it.spec })
        }
        sb.append("0\nENDSEC\n0\nEOF\n")
        return sb.toString()
    }

    private fun layerRecord(name: String, color: Int): String =
        "0\nLAYER\n2\n$name\n70\n0\n62\n$color\n6\nCONTINUOUS\n"

    private fun escapeDxf(s: String): String = s.replace("\\", "\\\\").replace("\n", " ").replace("\"", "\\\"")

    private fun fmt(v: Float): String = String.format(Locale.US, "%.3f", v)
}
