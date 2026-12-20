package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

/**
 * Original service-plan renderer: a presentation sheet with the schematic plan,
 * a symbol legend, a circuit / fixture schedule and engineering notes.
 * Driven by editable [ServicePlanData], so every number comes from the data model.
 */
object ServicePlanSheet {

    fun accent(kind: String): Int = when (kind) {
        "electrical" -> 0xFFD97706.toInt()
        "plumbing" -> 0xFF0284C7.toInt()
        else -> 0xFF7C3AED.toInt()
    }

    /** The service schematic over the plan (same frame as Exporter.planBitmap). */
    fun overlay(project: Project, unit: LengthUnit, plan: ServicePlanData): Bitmap {
        val fr = Exporter.planFrame(project, plan.floor)
        val base = Exporter.planBitmap(project, unit, plan.floor)
        val bmp = base.copy(Bitmap.Config.ARGB_8888, true) ?: base
        val c = Canvas(bmp)
        val col = accent(plan.kind)
        val sc = (bmp.width / 1000f).coerceIn(0.75f, 2.2f)
        c.drawColor(android.graphics.Color.argb(150, 255, 255, 255))

        plan.runs.forEach { r ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.2f * sc
                color = if (r.kind == "drain" || r.kind == "waste") 0xFF8D6E63.toInt() else col
                alpha = 185
                if (r.kind == "drain" || r.kind == "waste") pathEffect = DashPathEffect(floatArrayOf(11f * sc, 7f * sc), 0f)
                strokeCap = Paint.Cap.ROUND
            }
            c.drawLine(fr.x(r.x1), fr.y(r.y1), fr.x(r.x2), fr.y(r.y2), p)
        }
        val radius = 17f * sc
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col }
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f * sc }
        val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCCFFFFFF.toInt() }
        plan.fixtures.forEach { f ->
            val cx = fr.x(f.x)
            val cy = fr.y(f.y)
            c.drawCircle(cx, cy, radius + 2.5f * sc, halo)
            c.drawCircle(cx, cy, radius, fill)
            c.drawCircle(cx, cy, radius, ring)
            txt.textSize = when {
                f.symbol.length <= 1 -> 19f * sc
                f.symbol.length == 2 -> 15f * sc
                else -> 11.5f * sc
            }
            val fm = txt.fontMetrics
            c.drawText(f.symbol, cx, cy - (fm.ascent + fm.descent) / 2f, txt)
        }
        return bmp
    }

    /** Full A4-style engineering sheet. */
    fun sheet(project: Project, unit: LengthUnit, plan: ServicePlanData): Bitmap {
        val w = 1240
        val h = 1754
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFFFFFFF.toInt())
        val col = accent(plan.kind)
        val ink = 0xFF1F2A3C.toInt()
        val muted = 0xFF5B6B8C.toInt()

        fun p(color: Int, size: Float = 15f, bold: Boolean = false, align: Paint.Align = Paint.Align.LEFT) =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = size
                typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                textAlign = align
            }

        // header
        c.drawRect(0f, 0f, w.toFloat(), 96f, p(col))
        c.drawText("${serviceEmoji(plan.kind)}  ${serviceTitle(plan.kind).uppercase()}  •  FLOOR ${plan.floor + 1}", 34f, 42f, p(0xFFFFFFFF.toInt(), 24f, true))
        c.drawText("${project.name}    |    ${plan.name}    |    ${formatArea(project.areaM2(plan.floor), unit)}", 34f, 74f, p(0xFFEAF0FF.toInt(), 15f))

        // ---- schematic plan box ----
        val box = RectF(30f, 118f, w - 30f, 880f)
        c.drawRoundRect(box, 10f, 10f, p(0xFFF5F8FD.toInt()))
        c.drawRoundRect(box, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col; style = Paint.Style.STROKE; strokeWidth = 2f })
        val fr = Exporter.planFrame(project, plan.floor)
        val scale = min((box.width() - 24f) / fr.width, (box.height() - 24f) / fr.height).coerceAtLeast(0.001f)
        val ox = box.left + 12f
        val oy = box.top + 12f
        fun mx(v: Float) = ox + fr.x(v) * scale
        fun my(v: Float) = oy + fr.y(v) * scale

        val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF37474F.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.6f }
        project.rooms.filter { it.floor == plan.floor }.forEach { r ->
            c.drawRect(mx(r.x), my(r.y), mx(r.x + r.w), my(r.y + r.h), wallPaint)
            c.drawText(r.name, mx(r.x) + 4f, my(r.y) + 14f, p(muted, 11f))
        }
        plan.runs.forEach { r ->
            val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.4f
                color = if (r.kind == "drain" || r.kind == "waste") 0xFF8D6E63.toInt() else col
                if (r.kind == "drain" || r.kind == "waste") pathEffect = DashPathEffect(floatArrayOf(8f, 5f), 0f)
            }
            c.drawLine(mx(r.x1), my(r.y1), mx(r.x2), my(r.y2), lp)
        }
        val dot = 11f
        val dotFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col }
        val dotRing = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f }
        val code = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER; textSize = 11f }
        plan.fixtures.forEach { f ->
            val fx = mx(f.x)
            val fy = my(f.y)
            c.drawCircle(fx, fy, dot + 1.5f, p(0xCCFFFFFF.toInt()))
            c.drawCircle(fx, fy, dot, dotFill)
            c.drawCircle(fx, fy, dot, dotRing)
            val fm = code.fontMetrics
            val label = if (f.symbol.length > 3) f.symbol.take(3) else f.symbol
            c.drawText(label, fx, fy - (fm.ascent + fm.descent) / 2f, code)
        }
        c.drawText(
            "Solid line = supply / circuit; dashed = drain / waste. Symbols are labelled in the legend. Not for construction.",
            34f, box.bottom - 14f, p(muted, 12f)
        )

        var y = 914f
        // ---- legend ----
        c.drawText("SYMBOL LEGEND", 34f, y, p(col, 17f, true))
        y += 26f
        val symbols = plan.fixtures.distinctBy { it.symbol }.take(10)
        symbols.forEach { f ->
            c.drawCircle(46f, y - 5f, 9f, dotFill)
            val fm = code.fontMetrics
            c.drawText(f.symbol, 46f, y - 5f - (fm.ascent + fm.descent) / 2f, code)
            c.drawText(f.spec.ifBlank { f.label }, 68f, y, p(ink, 12.5f))
            y += 24f
        }
        if (symbols.isEmpty()) {
            c.drawText("No fixtures yet — generate or add points.", 68f, y, p(muted, 12.5f))
            y += 24f
        }

        // ---- schedule ----
        y += 12f
        c.drawText(
            if (plan.kind == "plumbing") "FIXTURE SCHEDULE" else "CIRCUIT / LUMINAIRE SCHEDULE",
            34f, y, p(col, 17f, true)
        )
        y += 28f
        val header = if (plan.kind == "plumbing") {
            arrayOf("Symbol", "Fixture & spec", "Room", "Qty")
        } else {
            arrayOf("Circuit", "Area", "Pts", "Load", "Diversity", "Demand", "Cable", "Breaker")
        }
        val cols = if (plan.kind == "plumbing") floatArrayOf(90f, 620f, 350f, 110f) else floatArrayOf(90f, 330f, 60f, 100f, 120f, 110f, 150f, 150f)
        var cx = 34f
        header.forEachIndexed { i, title ->
            c.drawText(title, cx, y, p(col, 12f, true))
            cx += cols[i]
        }
        y += 12f
        c.drawLine(34f, y, w - 34f, y, p(0xFFC9D4F2.toInt(), 1f))
        y += 20f
        if (plan.kind == "plumbing") {
            plan.fixtures.take(16).forEach { f ->
                val row = arrayOf(f.symbol, f.spec.ifBlank { f.label }, f.room, f.qty.toString())
                var rx = 34f
                row.forEachIndexed { i, cell ->
                    c.drawText(cell.take(if (i == 1) 46 else 16), rx, y, p(ink, 12f))
                    rx += cols[i]
                }
                y += 23f
            }
            c.drawText("Total fixtures: ${plan.fixtureCount}", 34f, y + 6f, p(col, 13f, true))
        } else {
            plan.circuits.take(12).forEach { circuit ->
                val row = arrayOf(
                    circuit.name, circuit.area.take(22), circuit.points.toString(), "${circuit.loadW} W",
                    "${(circuit.diversity * 100).toInt()}%", "${circuit.demandW} W", circuit.cable, circuit.breaker
                )
                var rx = 34f
                row.forEachIndexed { i, cell ->
                    c.drawText(cell.take(if (i == 1) 18 else 12), rx, y, p(ink, 12f))
                    rx += cols[i]
                }
                y += 23f
            }
            if (plan.circuits.isEmpty()) {
                c.drawText("No circuits recorded.", 34f, y, p(muted, 12f))
                y += 23f
            }
            c.drawText(
                "Connected load ${plan.connectedLoadW} W  •  Diversified demand ${plan.demandLoadW} W  •  ${plan.fixtureCount} points",
                34f, y + 6f, p(col, 13f, true)
            )
        }

        // ---- notes / footer ----
        var ny = (y + 44f).coerceAtMost(h - 180f)
        c.drawText("NOTES", 34f, ny, p(col, 16f, true))
        ny += 24f
        plan.notes.take(6).forEach { note ->
            val wrapped = wrap(note, 108)
            wrapped.forEach { line ->
                c.drawText("• $line", 34f, ny, p(ink, 12f))
                ny += 17f
            }
        }
        c.drawLine(30f, h - 72f, w - 30f, h - 72f, p(0xFFC9D4F2.toInt(), 1f))
        val date = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        c.drawText("CHETTRIZ SMART AI FLOOR PLANNER  •  ${serviceTitle(plan.kind)}  •  $date", 34f, h - 46f, p(muted, 12f))
        c.drawText("Design-stage coordination drawing — have a licensed professional review before construction.", 34f, h - 26f, p(muted, 11f))
        return bmp
    }

    private fun serviceEmoji(kind: String) = when (kind) {
        "electrical" -> "⚡"
        "plumbing" -> "🚰"
        else -> "💡"
    }

    private fun serviceTitle(kind: String) = when (kind) {
        "electrical" -> "Electrical Plan"
        "plumbing" -> "Plumbing Plan"
        else -> "Lighting Plan"
    }

    private fun wrap(text: String, max: Int): List<String> {
        if (text.length <= max) return listOf(text)
        val out = mutableListOf<String>()
        var rest = text
        while (rest.length > max) {
            var cut = max
            while (cut > 0 && rest[cut] != ' ') cut--
            if (cut <= 0) cut = max
            out.add(rest.substring(0, cut))
            rest = rest.substring(cut).trimStart()
        }
        if (rest.isNotEmpty()) out.add(rest)
        return out
    }
}
