package com.smartaifloorplanner.app.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** World-to-pixel mapping used by every plan bitmap and overlay renderer. */
data class PlanFrame(
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float,
    val pxPerCm: Float,
    val width: Int,
    val height: Int
) {
    fun x(v: Float): Float = (v - minX) * pxPerCm
    fun y(v: Float): Float = (v - minY) * pxPerCm
    fun s(v: Float): Float = v * pxPerCm
}

/** Exports: floor-plan PNG (per floor or all), 3D OBJ, CSV, project file — all free and offline. */
object Exporter {

    /** Computes the plan bitmap frame (bounds, padding, scale, size) for a floor or all floors. */
    fun planFrame(project: Project, floor: Int? = null): PlanFrame {
        val scopedLabels = if (floor == null) project.labels else project.labels.filter { it.floor == floor }
        val scopedDims = if (floor == null) project.dimensions else project.dimensions.filter { it.floor == floor }
        val bb = project.bounds(floor)
        var minX = bb?.get(0) ?: Float.MAX_VALUE
        var minY = bb?.get(1) ?: Float.MAX_VALUE
        var maxX = bb?.get(2) ?: -Float.MAX_VALUE
        var maxY = bb?.get(3) ?: -Float.MAX_VALUE
        for (l in scopedLabels) {
            minX = min(minX, l.x - 45f); maxX = max(maxX, l.x + 45f)
            minY = min(minY, l.y - 22f); maxY = max(maxY, l.y + 22f)
        }
        for (d in scopedDims) {
            minX = min(minX, min(d.x1, d.x2) - 25f); maxX = max(maxX, max(d.x1, d.x2) + 25f)
            minY = min(minY, min(d.y1, d.y2) - 25f); maxY = max(maxY, max(d.y1, d.y2) + 25f)
        }
        if (minX > maxX || minY > maxY) {
            minX = 0f; minY = 0f; maxX = 500f; maxY = 420f
        }
        minX -= 60f
        minY -= 60f
        maxX += 60f
        maxY += 60f + 80f // extra space for footer
        val worldW = max(100f, maxX - minX)
        val worldH = max(100f, maxY - minY)
        val maxPx = 2048f
        val pxPerCm = min(maxPx / worldW, maxPx / worldH).coerceIn(0.5f, 4f)
        val w = max(320, (worldW * pxPerCm).toInt())
        val h = max(320, (worldH * pxPerCm).toInt())
        return PlanFrame(minX, minY, maxX, maxY, pxPerCm, w, h)
    }

    private fun safeName(name: String): String =
        name.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "smartaifloorplanner" }

    // ------------------------------------------------------------------ PNG plan

    fun planBitmap(project: Project, unit: LengthUnit, floor: Int? = null): Bitmap {
        val scopedRooms = if (floor == null) project.rooms else project.rooms.filter { it.floor == floor }
        val roomIds = scopedRooms.map { it.id }.toSet()
        val scopedItems = if (floor == null) project.items else project.items.filter { it.floor == floor }
        val scopedPartitions = if (floor == null) project.partitions else project.partitions.filter { it.floor == floor }
        val scopedLabels = if (floor == null) project.labels else project.labels.filter { it.floor == floor }
        val scopedDims = if (floor == null) project.dimensions else project.dimensions.filter { it.floor == floor }
        val frame = planFrame(project, floor)
        val minX = frame.minX
        val minY = frame.minY
        val maxX = frame.maxX
        val maxY = frame.maxY
        val pxPerCm = frame.pxPerCm
        val w = frame.width
        val h = frame.height
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFFFFFFF.toInt())

        fun x(v: Float) = (v - minX) * pxPerCm
        fun y(v: Float) = (v - minY) * pxPerCm
        fun s(v: Float) = v * pxPerCm

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEEF2F7.toInt()
            strokeWidth = max(1f, 1f * pxPerCm / 10f)
        }
        val grid = 50f
        var gx = kotlin.math.floor(minX / grid) * grid
        while (gx <= maxX) {
            c.drawLine(x(gx), 0f, x(gx), h.toFloat(), gridPaint)
            gx += grid
        }
        var gy = kotlin.math.floor(minY / grid) * grid
        while (gy <= maxY) {
            c.drawLine(0f, y(gy), w.toFloat(), y(gy), gridPaint)
            gy += grid
        }

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD
            textSize = 22f
        }
        val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF44506A.toInt()
            textSize = 16f
        }
        val wallPx = max(6f, s(project.wallThickness).coerceIn(6f, 26f))

        for (room in scopedRooms) {
            val l = x(room.x)
            val t = y(room.y)
            val rw = s(room.w)
            val rh = s(room.h)
            val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = room.floorColor }
            c.drawRect(l, t, l + rw, t + rh, floorPaint)
            drawFloorPattern(c, room.floorType, l, t, rw, rh, pxPerCm)

            // openings cut into the wall
            for (o in project.openings.filter { it.roomId == room.id }) {
                val e = openingEndpoints(room, o)
                val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFF2F5FA.toInt()
                    strokeWidth = wallPx * 1.25f
                    strokeCap = Paint.Cap.BUTT
                }
                c.drawLine(x(e[0]), y(e[1]), x(e[2]), y(e[3]), cutPaint)
                drawOpeningSymbol(c, room, o, e, ::x, ::y, pxPerCm, wallPx)
            }

            val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF37474F.toInt()
                style = Paint.Style.STROKE
                strokeWidth = wallPx
            }
            c.drawRect(l, t, l + rw, t + rh, wallPaint)

            // re-draw opening symbols over the wall so they stay crisp
            for (o in project.openings.filter { it.roomId == room.id }) {
                val e = openingEndpoints(room, o)
                val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFF2F5FA.toInt()
                    strokeWidth = wallPx * 1.25f
                }
                c.drawLine(x(e[0]), y(e[1]), x(e[2]), y(e[3]), cutPaint)
                drawOpeningSymbol(c, room, o, e, ::x, ::y, pxPerCm, wallPx)
                // width measurement tag on the opening
                val mx = (x(e[0]) + x(e[2])) / 2f
                val my = (y(e[1]) + y(e[3])) / 2f
                val base = when (o.wall) { 0 -> 0f to 1f; 1 -> -1f to 0f; 2 -> 0f to -1f; else -> 1f to 0f }
                val sx = if (o.flip) -base.first else base.first
                val sy = if (o.flip) -base.second else base.second
                val off = wallPx * 0.65f + 15f
                val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF263238.toInt()
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = Paint.Align.CENTER
                }
                val tag = formatLenShort(o.width, unit)
                val tw = tagPaint.measureText(tag)
                val fm = tagPaint.fontMetrics
                val th = fm.descent - fm.ascent
                val lx = mx + sx * off
                val ly = my + sy * off
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xE6FFFFFF.toInt() }
                c.drawRoundRect(RectF(lx - tw / 2f - 4f, ly - th / 2f - 1f, lx + tw / 2f + 4f, ly + th / 2f + 1f), 5f, 5f, bgPaint)
                c.drawText(tag, lx, ly - (fm.ascent + fm.descent) / 2f, tagPaint)
            }

            // room name + dimensions + area
            labelPaint.color = 0xFF1F2A3C.toInt()
            c.drawText(room.name, l + wallPx + 10f, t + wallPx + 28f, labelPaint)
            val dims = "${formatLen(room.w, unit)} × ${formatLen(room.h, unit)}"
            val area = formatArea(room.w * room.h / 10000f, unit)
            smallPaint.color = 0xFF44506A.toInt()
            smallPaint.textSize = 16f
            c.drawText(dims, l + wallPx + 10f, t + wallPx + 50f, smallPaint)
            smallPaint.textSize = 13f
            c.drawText(area, l + wallPx + 10f, t + wallPx + 69f, smallPaint)
        }

        // CAD partition walls (curved walls are drawn as sampled Bezier paths)
        for (p in scopedPartitions) {
            val t = max(3f, s(p.thickness).coerceIn(3f, 32f))
            val outer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.color
                strokeWidth = t
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                style = Paint.Style.STROKE
            }
            val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x8878909C.toInt()
                strokeWidth = t * 0.28f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                style = Paint.Style.STROKE
            }
            val pts = p.curvePoints(28)
            val path = android.graphics.Path()
            var i = 0
            while (i + 1 < pts.size) {
                val px0 = x(pts[i]); val py0 = y(pts[i + 1])
                if (i == 0) path.moveTo(px0, py0) else path.lineTo(px0, py0)
                i += 2
            }
            c.drawPath(path, outer)
            c.drawPath(path, core)
            if (abs(p.bulge) >= 1f) {
                val mid = p.curveMidpoint()
                val tag = "⌒ " + formatLenShort(p.curveLength(), unit)
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF37474F.toInt(); typeface = Typeface.DEFAULT_BOLD; textSize = 13f; textAlign = Paint.Align.CENTER
                }
                val tw = tp.measureText(tag)
                val fm = tp.fontMetrics
                val mx = x(mid.first); val my = y(mid.second)
                c.drawRoundRect(RectF(mx - tw / 2f - 4f, my - 11f, mx + tw / 2f + 4f, my + 11f), 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xE6FFFFFF.toInt() })
                c.drawText(tag, mx, my - (fm.ascent + fm.descent) / 2f, tp)
            }
        }

        // furniture
        for (item in scopedItems) {
            val cx = x(item.x)
            val cy = y(item.y)
            val iw = s(item.w)
            val ih = s(item.d)
            val shape = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = item.color }
            val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x55000000
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            c.save()
            c.translate(cx, cy)
            c.rotate(item.rotation)
            val rect = RectF(-iw / 2f, -ih / 2f, iw / 2f, ih / 2f)
            val rad = min(iw, ih) * 0.18f
            if (item.catalogId != "rug") {
                c.drawRoundRect(rect, rad, rad, shape)
                c.drawRoundRect(rect, rad, rad, outline)
            } else {
                shape.alpha = 170
                c.drawRoundRect(rect, rad, rad, shape)
            }
            val emoji = Catalog.find(item.catalogId)?.emoji
            val emojiSize = min(item.w, item.d) * pxPerCm * 0.30f
            if (!emoji.isNullOrEmpty() && emojiSize >= 12f) {
                val ep = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = emojiSize.coerceIn(12f, 90f)
                    textAlign = Paint.Align.CENTER
                }
                val fm = ep.fontMetrics
                c.drawText(emoji, 0f, -(fm.ascent + fm.descent) / 2f, ep)
            }
            c.restore()
        }

        // text annotations
        for (l in scopedLabels) {
            val cx = x(l.x)
            val cy = y(l.y)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = l.color
                typeface = Typeface.DEFAULT_BOLD
                textSize = (l.fontSize * 1.9f * pxPerCm).coerceIn(15f, 76f)
                textAlign = Paint.Align.CENTER
            }
            val tw = tp.measureText(l.text)
            val fm = tp.fontMetrics
            val th = fm.descent - fm.ascent
            val padH = 8f
            val padV = 4f
            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xE6FFFFFF.toInt() }
            c.drawRoundRect(
                RectF(cx - tw / 2f - padH, cy - th / 2f - padV, cx + tw / 2f + padH, cy + th / 2f + padV),
                8f, 8f, boxPaint
            )
            c.drawText(l.text, cx, cy - (fm.ascent + fm.descent) / 2f, tp)
        }

        // pinned dimension annotations
        for (d in scopedDims) {
            val ax = x(d.x1); val ay = y(d.y1); val bx = x(d.x2); val by = y(d.y2)
            val ddx = bx - ax; val ddy = by - ay
            val lenPx = hypot(ddx.toDouble(), ddy.toDouble()).toFloat()
            if (lenPx < 1f) continue
            val ux = ddx / lenPx; val uy = ddy / lenPx
            val nx = -uy; val ny = ux
            val tick = 11f
            val dp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = d.color; strokeWidth = 3.2f; strokeCap = Paint.Cap.ROUND; style = Paint.Style.STROKE
            }
            c.drawLine(ax, ay, bx, by, dp)
            c.drawLine(ax - nx * tick, ay - ny * tick, ax + nx * tick, ay + ny * tick, dp)
            c.drawLine(bx - nx * tick, by - ny * tick, bx + nx * tick, by + ny * tick, dp)
            val arrow = 15f
            c.drawLine(ax, ay, ax + ux * arrow + nx * arrow * 0.42f, ay + uy * arrow + ny * arrow * 0.42f, dp)
            c.drawLine(ax, ay, ax + ux * arrow - nx * arrow * 0.42f, ay + uy * arrow - ny * arrow * 0.42f, dp)
            c.drawLine(bx, by, bx - ux * arrow + nx * arrow * 0.42f, by - uy * arrow + ny * arrow * 0.42f, dp)
            c.drawLine(bx, by, bx - ux * arrow - nx * arrow * 0.42f, by - uy * arrow - ny * arrow * 0.42f, dp)
            val tag = formatLenShort(d.length, unit)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = d.color; typeface = Typeface.DEFAULT_BOLD; textSize = 18f; textAlign = Paint.Align.CENTER
            }
            val tw = tp.measureText(tag)
            val fm = tp.fontMetrics
            val th = fm.descent - fm.ascent
            val lx = (ax + bx) / 2f + nx * 20f
            val ly = (ay + by) / 2f + ny * 20f
            c.drawRoundRect(RectF(lx - tw / 2f - 7f, ly - th / 2f - 3f, lx + tw / 2f + 7f, ly + th / 2f + 3f), 7f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF2FFFFFF.toInt() })
            c.drawText(tag, lx, ly - (fm.ascent + fm.descent) / 2f, tp)
        }

        // footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2A3550.toInt()
            typeface = Typeface.DEFAULT_BOLD
            textSize = 20f
        }
        val footerY = y(maxY - 55f)
        val title = if (floor != null) "🏠 ${project.name} — Floor ${floor + 1}" else "🏠 ${project.name}"
        c.drawText(title, 20f, footerY, footerPaint)
        val totalArea = scopedRooms.sumOf { (it.w * it.h / 10000f).toDouble() }.toFloat()
        footerPaint.typeface = Typeface.DEFAULT
        footerPaint.textSize = 15f
        footerPaint.color = 0xFF5B6B8C.toInt()
        val areaLabel = if (floor != null) "Floor ${floor + 1} area" else "Total area"
        val floorExtra = if (floor == null && project.usedFloorCount() > 1) "  •  ${project.usedFloorCount()} floors" else ""
        c.drawText(
            "$areaLabel: ${formatArea(totalArea, unit)}  •  ${scopedRooms.size} room(s)  •  ${scopedItems.size} item(s)$floorExtra  •  Chettriz Smart AI Floor Planner",
            20f, footerY + 24f, footerPaint
        )
        return bmp
    }

    /** Procedural floor-finish pattern (same design language as the 2D editor) drawn over the room fill. */
    private fun drawFloorPattern(c: Canvas, type: String, left: Float, top: Float, w: Float, h: Float, pxPerCm: Float) {
        if (type.isBlank() || type == "Plain") return
        val density = (pxPerCm * 1.5f).coerceIn(1.2f, 5f)
        fun stroke(color: Int, alpha: Int, width: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color; this.alpha = alpha; style = Paint.Style.STROKE; strokeWidth = width
        }
        c.save()
        c.clipRect(left, top, left + w, top + h)
        when (type) {
            "Tile", "Checker" -> {
                val step = max(12f, 40f * pxPerCm)
                if (type == "Checker") {
                    val shade = Paint().apply { color = 0xFF263238.toInt(); alpha = 26 }
                    var col = 0
                    var x = left
                    while (x < left + w) {
                        var row = 0
                        var y = top
                        while (y < top + h) {
                            if ((col + row) % 2 == 0) c.drawRect(x, y, min(x + step, left + w), min(y + step, top + h), shade)
                            y += step; row++
                        }
                        x += step; col++
                    }
                }
                val grid = stroke(0xFF263238.toInt(), 36, density)
                var x = left
                while (x <= left + w + 0.5f) { c.drawLine(x, top, x, top + h, grid); x += step }
                var y = top
                while (y <= top + h + 0.5f) { c.drawLine(left, y, left + w, y, grid); y += step }
            }
            "Marble" -> {
                val vein = stroke(0xFF78909C.toInt(), 62, 2.2f * density)
                for (i in 0..5) {
                    val x0 = left + w * Finishes.hash(i, 3, 5)
                    val y0 = top + h * Finishes.hash(i, 7, 5)
                    val dx = (Finishes.hash(i, 11, 5) - 0.5f) * w * 0.9f
                    val dy = (Finishes.hash(i, 13, 5) - 0.5f) * h * 0.9f
                    c.drawLine(x0, y0, x0 + dx, y0 + dy, vein)
                    val x1 = x0 + dx * 0.55f + (Finishes.hash(i, 17, 5) - 0.5f) * w * 0.25f
                    val y1 = y0 + dy * 0.55f + (Finishes.hash(i, 19, 5) - 0.5f) * h * 0.25f
                    c.drawLine(x0 + dx * 0.3f, y0 + dy * 0.3f, x1, y1, stroke(0xFFB0BEC5.toInt(), 72, 1.6f * density))
                }
            }
            "Terrazzo" -> {
                val cols = intArrayOf(0xFF8D6E63.toInt(), 0xFF90A4AE.toInt(), 0xFFB0BEC5.toInt(), 0xFFD7997A.toInt(), 0xFF80CBC4.toInt())
                val step = max(11f, 22f * pxPerCm)
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 88 }
                var ix = 0
                var x = left + step * 0.3f
                while (x < left + w) {
                    var iy = 0
                    var y = top + step * 0.3f
                    while (y < top + h) {
                        val hx = Finishes.hash(ix, iy, 91)
                        val hy = Finishes.hash(ix, iy, 37)
                        val ci = (Finishes.hash(ix, iy, 53) * cols.size).toInt().coerceIn(0, cols.size - 1)
                        p.color = cols[ci]
                        c.drawCircle(x + (hy - 0.5f) * step * 0.7f, y + (hx - 0.5f) * step * 0.7f, (1.4f + hx * 2.6f) * pxPerCm, p)
                        y += step; iy++
                    }
                    x += step; ix++
                }
            }
            "Carpet" -> {
                val step = max(5f, 7f * pxPerCm)
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF263238.toInt(); alpha = 30 }
                val r = max(0.9f, 0.9f * density)
                var ix = 0
                var x = left + step * 0.5f
                while (x < left + w) {
                    var iy = 0
                    var y = top + step * 0.5f
                    while (y < top + h) {
                        if ((ix + iy) % 2 == 0) c.drawCircle(x, y, r, p)
                        y += step; iy++
                    }
                    x += step; ix++
                }
            }
            "Concrete" -> {
                val joint = stroke(0xFF263238.toInt(), 40, 1.4f * density)
                val step = max(40f, 120f * pxPerCm)
                var x = left + step
                while (x < left + w) { c.drawLine(x, top, x, top + h, joint); x += step }
                var y = top + step
                while (y < top + h) { c.drawLine(left, y, left + w, y, joint); y += step }
                val patch = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF546E7A.toInt(); alpha = 18 }
                for (i in 0..3) {
                    val cx = left + w * Finishes.hash(i, 1, 77)
                    val cy = top + h * Finishes.hash(i, 2, 77)
                    c.drawCircle(cx, cy, min(w, h) * (0.08f + 0.10f * Finishes.hash(i, 3, 77)), patch)
                }
            }
            "Herringbone" -> {
                val cell = max(10f, 26f * pxPerCm)
                val ink = stroke(0xFF263238.toInt(), 44, 1.3f * density)
                val cols = (w / cell).toInt() + 1
                val rows = (h / cell).toInt() + 1
                for (r in 0 until rows) for (col in 0 until cols) {
                    val x = left + col * cell
                    val y = top + r * cell
                    val x2 = min(x + cell, left + w)
                    val y2 = min(y + cell, top + h)
                    if ((r + col) % 2 == 0) c.drawLine(x, y, x2, y2, ink) else c.drawLine(x2, y, x, y2, ink)
                }
            }
            else -> { // Wood planks
                val plank = max(9f, 17f * pxPerCm)
                val seam = stroke(0xFF263238.toInt(), 32, 1.1f * density)
                var yLine = top + plank
                while (yLine < top + h) { c.drawLine(left, yLine, left + w, yLine, seam); yLine += plank }
                val joint = max(30f, 110f * pxPerCm)
                var yy = top
                var rIdx = 0
                while (yy < top + h) {
                    val end = min(yy + plank, top + h)
                    var x = left + joint * (0.35f + 0.4f * Finishes.hash(rIdx, 5, 23))
                    while (x < left + w) { c.drawLine(x, yy, x, end, seam); x += joint }
                    yy += plank; rIdx++
                }
            }
        }
        c.restore()
    }

    private fun drawOpeningSymbol(
        c: Canvas,
        room: Room,
        o: Opening,
        e: FloatArray,
        x: (Float) -> Float,
        y: (Float) -> Float,
        pxPerCm: Float,
        wallPx: Float
    ) {
        val ax = x(e[0]); val ay = y(e[1]); val bx = x(e[2]); val by = y(e[3])
        val dx = bx - ax
        val dy = by - ay
        val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (len <= 0f) return
        val ux = dx / len
        val uy = dy / len
        val nx = -uy
        val ny = ux
        if (o.kind == "window") {
            val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF263238.toInt()
                strokeWidth = wallPx * 0.9f
                strokeCap = Paint.Cap.BUTT
            }
            val glass = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = o.color
                strokeWidth = wallPx * 0.5f
                strokeCap = Paint.Cap.BUTT
            }
            c.drawLine(ax, ay, bx, by, frame)
            c.drawLine(ax, ay, bx, by, glass)
        } else {
            // door: coloured gap + swing arc
            val gap = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                strokeWidth = wallPx * 0.95f
                strokeCap = Paint.Cap.BUTT
            }
            c.drawLine(ax, ay, bx, by, gap)
            val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = o.color
                style = Paint.Style.STROKE
                strokeWidth = max(2f, wallPx * 0.22f)
            }
            val baseIn = when (o.wall) { 0 -> 0f to 1f; 1 -> -1f to 0f; 2 -> 0f to -1f; else -> 1f to 0f }
            val inx = if (o.flip) -baseIn.first else baseIn.first
            val iny = if (o.flip) -baseIn.second else baseIn.second
            val leaf = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = o.color
                strokeWidth = max(2f, wallPx * 0.3f)
                strokeCap = Paint.Cap.ROUND
            }
            // door leaf opened 90°; hinge can be moved to either jamb
            if (o.kind == "double") {
                val midX = (ax + bx) / 2f; val midY = (ay + by) / 2f
                val t1x = ax + inx * len / 2f; val t1y = ay + iny * len / 2f
                val t2x = bx + inx * len / 2f; val t2y = by + iny * len / 2f
                c.drawLine(ax, ay, t1x, t1y, leaf)
                c.drawLine(bx, by, t2x, t2y, leaf)
                val p1 = Path()
                fun Float.norm(): Float { var v = this; while (v > 180f) v -= 360f; while (v < -180f) v += 360f; return v }
                val a1 = Math.toDegrees(atan2((t1y - ay).toDouble(), (t1x - ax).toDouble())).toFloat()
                val w1 = Math.toDegrees(atan2((midY - ay).toDouble(), (midX - ax).toDouble())).toFloat()
                p1.addArc(RectF(ax - len / 2f, ay - len / 2f, ax + len / 2f, ay + len / 2f), a1, (w1 - a1).norm())
                c.drawPath(p1, accent)
                val p2 = Path()
                val a2 = Math.toDegrees(atan2((t2y - by).toDouble(), (t2x - bx).toDouble())).toFloat()
                val w2 = Math.toDegrees(atan2((midY - by).toDouble(), (midX - bx).toDouble())).toFloat()
                p2.addArc(RectF(bx - len / 2f, by - len / 2f, bx + len / 2f, by + len / 2f), a2, (w2 - a2).norm())
                c.drawPath(p2, accent)
            } else {
                val hx0 = if (o.hingeFlip) bx else ax
                val hy0 = if (o.hingeFlip) by else ay
                val ox0 = if (o.hingeFlip) ax else bx
                val oy0 = if (o.hingeFlip) ay else by
                val ex = hx0 + inx * len
                val ey = hy0 + iny * len
                c.drawLine(hx0, hy0, ex, ey, leaf)
                val path = Path()
                val rect = RectF(hx0 - len, hy0 - len, hx0 + len, hy0 + len)
                val startAngle = Math.toDegrees(atan2((ey - hy0).toDouble(), (ex - hx0).toDouble())).toFloat()
                val wallAngle = Math.toDegrees(atan2((oy0 - hy0).toDouble(), (ox0 - hx0).toDouble())).toFloat()
                var sweep = wallAngle - startAngle
                while (sweep > 180f) sweep -= 360f
                while (sweep < -180f) sweep += 360f
                path.addArc(rect, startAngle, sweep)
                c.drawPath(path, accent)
            }
            // jamb ticks
            val jamb = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF37474F.toInt()
                strokeWidth = wallPx * 0.5f
            }
            c.drawLine(ax - nx * wallPx * 0.5f, ay - ny * wallPx * 0.5f, ax + nx * wallPx * 0.5f, ay + ny * wallPx * 0.5f, jamb)
            c.drawLine(bx - nx * wallPx * 0.5f, by - ny * wallPx * 0.5f, bx + nx * wallPx * 0.5f, by + ny * wallPx * 0.5f, jamb)
        }
    }

    private fun inwardNormal(room: Room, wall: Int): Pair<Float, Float> = when (wall) {
        0 -> 0f to 1f
        1 -> -1f to 0f
        2 -> 0f to -1f
        else -> 1f to 0f
    }

    // ------------------------------------------------------------------ OBJ 3D model

    /** Professional A4-style plan sheet (1240 × 1754) with drawing frame, scale bar, legend and title block. */
    fun planSheetBitmap(project: Project, unit: LengthUnit, floor: Int): Bitmap {
        val w = 1240
        val h = 1754
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFFFFFFF.toInt())

        val navy = 0xFF122A66.toInt()
        val ink = 0xFF1F2A3C.toInt()
        val muted = 0xFF5B6B8C.toInt()
        val accent = 0xFF3B6BFF.toInt()
        fun paint(color: Int, size: Float = 22f, bold: Boolean = false, align: Paint.Align = Paint.Align.LEFT): Paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color; textSize = size
                typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                textAlign = align
            }
        fun fitText(text: String, p: Paint, maxW: Float): String {
            if (p.measureText(text) <= maxW) return text
            var t = text
            while (t.length > 1 && p.measureText(t + "…") > maxW) t = t.dropLast(1)
            return t + "…"
        }

        // drawing border
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 4f }
        c.drawRect(34f, 34f, (w - 34).toFloat(), (h - 34).toFloat(), border)
        val thin = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFB8C4DA.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.5f }
        c.drawRect(44f, 44f, (w - 44).toFloat(), (h - 44).toFloat(), thin)

        // header band
        c.drawRect(46f, 46f, (w - 46).toFloat(), 200f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy })
        c.drawRect(46f, 190f, (w - 46).toFloat(), 200f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
        c.drawText("CHETTRIZ SMART AI FLOOR PLANNER  •  FLOOR PLAN SHEET", 76f, 92f, paint(0xFFB9C8FF.toInt(), 21f, true).apply { letterSpacing = 0.08f })
        c.drawText(fitText(project.name, paint(0xFFFFFFFF.toInt(), 46f, true), 760f), 76f, 154f, paint(0xFFFFFFFF.toInt(), 46f, true))
        val floors = project.usedFloorCount()
        c.drawText("FLOOR ${floor + 1} OF $floors", (w - 76).toFloat(), 96f, paint(0xFFFFFFFF.toInt(), 24f, true, Paint.Align.RIGHT))
        c.drawText(
            java.text.SimpleDateFormat("dd MMM yyyy", Locale.US).format(java.util.Date()),
            (w - 76).toFloat(), 136f, paint(0xFFC9D4F2.toInt(), 20f, false, Paint.Align.RIGHT)
        )
        c.drawText("ROOM PLANNING • FREE & OFFLINE", (w - 76).toFloat(), 166f, paint(0xFF9FB2E0.toInt(), 15f, false, Paint.Align.RIGHT))

        // plan frame
        val frameL = 64f; val frameT = 228f; val frameR = (w - 64).toFloat(); val frameB = 1230f
        c.drawRoundRect(RectF(frameL, frameT, frameR, frameB), 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF5F8FE.toInt() })
        c.drawRoundRect(RectF(frameL, frameT, frameR, frameB), 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD3DCEC.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f })

        val plan = planBitmap(project, unit, floor)
        // use a slightly inset copy without its own footer by drawing the plan scaled into the frame
        val pad = 26f
        val availW = frameR - frameL - pad * 2
        val availH = frameB - frameT - pad * 2
        val sc = min(availW / plan.width, availH / plan.height)
        val dw = plan.width * sc
        val dh = plan.height * sc
        val dl = frameL + (frameR - frameL - dw) / 2f
        val dt = frameT + (frameB - frameT - dh) / 2f
        c.drawBitmap(plan, null, RectF(dl, dt, dl + dw, dt + dh), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        c.drawRect(RectF(dl, dt, dl + dw, dt + dh), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFC5D0E4.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.5f })
        plan.recycle()

        // north arrow (top-right of plan frame)
        val nx = frameR - 62f
        val ny = frameT + 66f
        c.drawCircle(nx, ny, 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF0FFFFFF.toInt() })
        c.drawCircle(nx, ny, 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 2.5f })
        val arrowPath = Path().apply {
            moveTo(nx, ny - 24f); lineTo(nx + 10f, ny + 10f); lineTo(nx, ny + 3f); lineTo(nx - 10f, ny + 10f); close()
        }
        c.drawPath(arrowPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
        c.drawText("N", nx, ny + 28f, paint(navy, 13f, true, Paint.Align.CENTER))

        // ---- lower band: legend (left) and title block (right)
        val bandT = 1252f
        val bandB = 1668f
        val legL = 64f; val legR = 560f
        val tbL = 584f; val tbR = (w - 64).toFloat()
        c.drawRoundRect(RectF(legL, bandT, legR, bandB), 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF7F9FD.toInt() })
        c.drawRoundRect(RectF(legL, bandT, legR, bandB), 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD3DCEC.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f })
        c.drawText("LEGEND & SCALE", legL + 22f, bandT + 38f, paint(accent, 18f, true).apply { letterSpacing = 0.06f })

        val rowY = bandT + 78f
        val rowH = 48f
        val swx = legL + 28f
        // wall
        c.drawRect(swx, rowY - 15f, swx + 46f, rowY - 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF37474F.toInt() })
        c.drawText("Room wall (${formatLenShort(project.wallThickness, unit)} thick)", swx + 64f, rowY, paint(ink, 19f))
        // partition
        c.drawRect(swx, rowY + rowH - 14f, swx + 46f, rowY + rowH - 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF546E7A.toInt() })
        c.drawText("CAD partition wall (straight or curved)", swx + 64f, rowY + rowH, paint(ink, 19f))
        // opening
        c.drawLine(swx, rowY + rowH * 2, swx + 20f, rowY + rowH * 2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF37474F.toInt(); strokeWidth = 6f })
        c.drawLine(swx + 20f, rowY + rowH * 2 - 8f, swx + 44f, rowY + rowH * 2 + 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8D6E63.toInt(); strokeWidth = 3f })
        c.drawLine(swx + 46f, rowY + rowH * 2, swx + 60f, rowY + rowH * 2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF37474F.toInt(); strokeWidth = 6f })
        c.drawText("Door / window opening", swx + 64f, rowY + rowH * 2, paint(ink, 19f))
        // dimension
        c.drawLine(swx, rowY + rowH * 3, swx + 46f, rowY + rowH * 3, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; strokeWidth = 3f })
        c.drawLine(swx, rowY + rowH * 3 - 8f, swx, rowY + rowH * 3 + 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; strokeWidth = 3f })
        c.drawLine(swx + 46f, rowY + rowH * 3 - 8f, swx + 46f, rowY + rowH * 3 + 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; strokeWidth = 3f })
        c.drawText("Pinned dimension (measured line)", swx + 64f, rowY + rowH * 3, paint(ink, 19f))
        // furniture
        c.drawRoundRect(RectF(swx + 6f, rowY + rowH * 4 - 16f, swx + 40f, rowY + rowH * 4 + 6f), 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF607D8B.toInt() })
        c.drawText("Furniture, fittings & outdoor items", swx + 64f, rowY + rowH * 4, paint(ink, 19f))

        // scale bar
        val noteY = rowY + rowH * 4 + 34f
        c.drawText("All dimensions in ${unit.label}. Verify on site before construction.", legL + 24f, noteY, paint(muted, 16f))
        val spx = 48f
        val barY = noteY + 26f
        val barL = legL + 24f
        val seg = spx
        for (i in 0 until 4) {
            c.drawRect(
                barL + i * seg, barY, barL + (i + 1) * seg, barY + 14f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (i % 2 == 0) navy else 0xFFFFFFFF.toInt() }
            )
            c.drawRect(
                barL + i * seg, barY, barL + (i + 1) * seg, barY + 14f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 1.5f }
            )
        }
        val halfUnitCm = 100f
        c.drawText("0", barL, barY + 34f, paint(muted, 14f, false, Paint.Align.CENTER))
        c.drawText(configUnitLabel(unit, halfUnitCm), barL + seg * 2, barY + 34f, paint(muted, 14f, false, Paint.Align.CENTER))
        c.drawText(configUnitLabel(unit, halfUnitCm * 2), barL + seg * 4, barY + 34f, paint(muted, 14f, false, Paint.Align.CENTER))
        c.drawText("Graphic scale bar", barL + seg * 4 + 68f, barY + 13f, paint(muted, 15f))

        // title block
        c.drawRoundRect(RectF(tbL, bandT, tbR, bandB), 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawRoundRect(RectF(tbL, bandT, tbR, bandB), 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 2.5f })
        c.drawRect(RectF(tbL, bandT, tbR, bandT + 42f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy })
        c.drawText("TITLE BLOCK", tbL + 20f, bandT + 29f, paint(0xFFFFFFFF.toInt(), 17f, true).apply { letterSpacing = 0.08f })
        c.drawText("CHETTRIZ SMART AI FLOOR PLANNER", tbR - 20, bandT + 29f, paint(0xFFC9D4F2.toInt(), 15f, true, Paint.Align.RIGHT))

        val roomsOn = project.rooms.filter { it.floor == floor }
        val areaOn = roomsOn.sumOf { (it.w * it.h / 10000f).toDouble() }.toFloat()
        val itemsOn = project.items.count { it.floor == floor }
        val rows = listOf(
            "PROJECT" to project.name,
            "DRAWING" to "Furniture & partition layout plan — Floor ${floor + 1}",
            "CARPET AREA" to formatArea(areaOn, unit),
            "ROOMS / ITEMS" to "${roomsOn.size} room(s)  •  $itemsOn item(s)",
            "UNITS / DATE" to "${unit.label}  •  ${java.text.SimpleDateFormat("dd MMM yyyy", Locale.US).format(java.util.Date())}",
            "STATUS" to "Concept plan • free offline export • not a construction drawing"
        )
        var ry = bandT + 74f
        val cellL = tbL + 20f
        val cellR = tbR - 20f
        rows.forEachIndexed { i, (label, value) ->
            c.drawText(label, cellL, ry, paint(accent, 14f, true).apply { letterSpacing = 0.05f })
            c.drawText(fitText(value, paint(ink, 20f, i == 0), cellR - cellL), cellL, ry + 26f, paint(ink, 20f, i == 0))
            ry += 58f
            if (i < rows.lastIndex) {
                c.drawLine(cellL, ry - 24f, cellR, ry - 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE1E7F2.toInt(); strokeWidth = 1.5f })
            }
        }

        // footer
        c.drawLine(64f, 1694f, (w - 64).toFloat(), 1694f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD3DCEC.toInt(); strokeWidth = 1.5f })
        c.drawText(
            "Generated offline for free by Chettriz Smart AI Floor Planner • support: dethlive@gmail.com • No ads, no paywalls, no accounts",
            64f, 1722f, paint(muted, 17f)
        )
        return bmp
    }

    private fun configUnitLabel(unit: LengthUnit, cm: Float): String = when (unit) {
        LengthUnit.FT -> "${String.format(Locale.US, "%.1f", cm / 30.48f)} ft"
        LengthUnit.IN -> "${String.format(Locale.US, "%.0f", cm / 2.54f)} in"
        else -> formatLenShort(cm, unit)
    }

    fun toObj(project: Project): String {
        val sb = StringBuilder()
        sb.append("# Chettriz Smart AI Floor Planner 3D export\n# project: ").append(project.name).append('\n')
        sb.append("# floors: ").append(project.usedFloorCount()).append(", floor height: ").append(f(project.floorHeight / 100f)).append(" m\n")
        var vIndex = 1
        val wallH = project.wallHeight / 100f
        val thick = project.wallThickness / 100f
        val floorH = project.floorHeight / 100f
        val floors = project.usedFloorCount()

        fun quad(a: FloatArray, b: FloatArray, c: FloatArray, d: FloatArray) {
            listOf(a, b, c, d).forEach { sb.append("v ").append(f(it[0])).append(' ').append(f(it[1])).append(' ').append(f(it[2])).append('\n') }
            sb.append("f ").append(vIndex).append(' ').append(vIndex + 1).append(' ').append(vIndex + 2).append(' ').append(vIndex + 3).append('\n')
            vIndex += 4
        }
        fun box(cx: Float, y0: Float, cz: Float, w: Float, d: Float, h: Float, yawDeg: Float = 0f) {
            val a = Math.toRadians(yawDeg.toDouble())
            val cosA = cos(a).toFloat(); val sinA = sin(a).toFloat()
            val hw = w / 2f; val hd = d / 2f; val y1 = y0 + h
            fun px(lx: Float, lz: Float) = cx + lx * cosA - lz * sinA
            fun pz(lx: Float, lz: Float) = cz + lx * sinA + lz * cosA
            fun p(lx: Float, yy: Float, lz: Float) = floatArrayOf(px(lx, lz), yy, pz(lx, lz))
            // top, bottom, front, back, left, right
            quad(p(-hw, y1, -hd), p(-hw, y1, hd), p(hw, y1, hd), p(hw, y1, -hd))
            quad(p(-hw, y0, hd), p(-hw, y0, -hd), p(hw, y0, -hd), p(hw, y0, hd))
            quad(p(-hw, y0, hd), p(hw, y0, hd), p(hw, y1, hd), p(-hw, y1, hd))
            quad(p(hw, y0, -hd), p(-hw, y0, -hd), p(-hw, y1, -hd), p(hw, y1, -hd))
            quad(p(hw, y0, hd), p(hw, y0, -hd), p(hw, y1, -hd), p(hw, y1, hd))
            quad(p(-hw, y0, -hd), p(-hw, y0, hd), p(-hw, y1, hd), p(-hw, y1, -hd))
        }

        for (fl in 0 until floors) {
            val baseY = fl * floorH
            sb.append("o Floor_").append(fl + 1).append('\n')
            for (room in project.rooms.filter { it.floor == fl }) {
                val x0 = room.x / 100f; val z0 = room.y / 100f
                val x1 = x0 + room.w / 100f; val z1 = z0 + room.h / 100f
                sb.append("g ").append(room.name.replace(' ', '_')).append("_F").append(fl + 1).append('\n')
                quad(
                    floatArrayOf(x0, baseY, z0), floatArrayOf(x0, baseY, z1),
                    floatArrayOf(x1, baseY, z1), floatArrayOf(x1, baseY, z0)
                )
                // 4 walls split around openings
                for (wall in 0..3) {
                    val horizontal = wall == 0 || wall == 2
                    val wallLen = if (horizontal) room.w / 100f else room.h / 100f
                    val fixed = when (wall) {
                        0 -> z0; 1 -> x1; 2 -> z1; else -> x0
                    }
                    val start = if (horizontal) x0 else z0
                    val ops = project.openings.filter { it.roomId == room.id && it.wall == wall }
                        .map { Triple(it.pos / 100f - it.width / 200f, it.width / 100f, it) }
                        .sortedBy { it.first }
                    fun segment(from: Float, to: Float, yLow: Float, yHigh: Float) {
                        if (to - from <= 0.001f || yHigh - yLow <= 0.001f) return
                        val mid = start + (from + to) / 2f
                        if (horizontal) box(mid, baseY + yLow, fixed, to - from, thick, yHigh - yLow)
                        else box(fixed, baseY + yLow, mid, thick, to - from, yHigh - yLow)
                    }
                    var cursor = 0f
                    for ((opStart, opW, o) in ops) {
                        val s = opStart.coerceIn(0f, wallLen)
                        val e = (opStart + opW).coerceIn(0f, wallLen)
                        segment(cursor, s, 0f, wallH)
                        val sill = (o.sill / 100f).coerceIn(0f, wallH)
                        val top = (sill + o.height / 100f).coerceIn(0f, wallH)
                        segment(s, e, 0f, sill)          // below window
                        segment(s, e, top, wallH)        // lintel
                        cursor = max(cursor, e)
                    }
                    segment(cursor, wallLen, 0f, wallH)
                }
            }

            // CAD partition walls on this floor (curved walls are exported as short straight segments)
            val parts = project.partitions.filter { it.floor == fl }
            if (parts.isNotEmpty()) {
                sb.append("g Partitions_F").append(fl + 1).append('\n')
                for (p in parts) {
                    if (p.length < 1f) continue
                    val pts = p.curvePoints(18)
                    var i = 2
                    while (i + 1 < pts.size) {
                        val xa = pts[i - 2]; val ya = pts[i - 1]; val xb = pts[i]; val yb = pts[i + 1]
                        val dx = xb - xa; val dy = yb - ya
                        val seg = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                        if (seg >= 0.5f) {
                            val cx = (xa + xb) / 200f
                            val cz = (ya + yb) / 200f
                            val yaw = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            box(cx, baseY, cz, seg / 100f + 0.012f, p.thickness / 100f, p.height / 100f, yaw)
                        }
                        i += 2
                    }
                }
            }
        }

        sb.append("o Furniture\n")
        for (item in project.items) {
            val baseY = item.floor * floorH
            val y0 = baseY + when (item.catalogId) {
                "painting", "mirror" -> 1.05f
                "tv" -> 0.55f
                "pendant_lamp" -> 2.0f
                "table_lamp" -> 0.2f
                else -> 0f
            }
            box(item.x / 100f, y0, item.y / 100f, item.w / 100f, item.d / 100f, max(0.02f, item.h / 100f), item.rotation)
        }
        for (l in project.labels) {
            sb.append("# Label (floor ").append(l.floor + 1).append("): ").append(l.text)
                .append(" @ ").append(f(l.x)).append(',').append(f(l.y)).append(" cm\n")
        }
        return sb.toString()
    }

    private fun f(v: Float): String = String.format(Locale.US, "%.4f", v)

    // ------------------------------------------------------------------ CSV

    fun toCsv(project: Project, unit: LengthUnit): String {
        val sb = StringBuilder()
        sb.append("Type,Name,Floor,Room,Wall,Width,Height,Depth,Sill,Rotation,PositionX,PositionY,Notes\n")
        fun col(v: String): String = "\"" + v.replace("\"", "\"\"") + "\""
        fun row(vararg cols: String) {
            sb.append(cols.joinToString(",") { col(it) }).append('\n')
        }
        for (r in project.rooms) {
            val floor = (r.floor + 1).toString()
            row(
                "Room", r.name, floor, "", "", formatLen(r.w, unit), formatLen(r.h, unit),
                "", "", "", "", "",
                "${r.floorType}; floor area ${formatArea(r.w * r.h / 10000f, unit)}"
            )
            for (o in project.openings.filter { it.roomId == r.id }) {
                row(
                    "Opening", o.name, floor, r.name, wallName(o.wall),
                    formatLen(o.width, unit), formatLen(o.height, unit), "", formatLen(o.sill, unit),
                    "", formatLen(o.pos, unit), "", o.kind
                )
            }
        }
        for (it in project.items) {
            val room = project.rooms.firstOrNull { r ->
                r.floor == it.floor && it.x >= r.x && it.x <= r.x + r.w && it.y >= r.y && it.y <= r.y + r.h
            }
            row(
                "Furniture", it.name, (it.floor + 1).toString(), room?.name ?: "", "",
                formatLen(it.w, unit), formatLen(it.h, unit), formatLen(it.d, unit), "",
                it.rotation.toInt().toString(), ifloor(it.x), ifloor(it.y), ""
            )
        }
        for (p in project.partitions) {
            val len = p.curveLength()
            val angle = Math.toDegrees(atan2((p.y2 - p.y1).toDouble(), (p.x2 - p.x1).toDouble())).toFloat()
            row(
                "Partition", if (abs(p.bulge) >= 1f) "Curved wall" else "Wall", (p.floor + 1).toString(), "", "",
                formatLen(len, unit), formatLen(p.height, unit), formatLen(p.thickness, unit),
                "", "", f(p.x1), f(p.y1),
                "angle ${String.format(Locale.US, "%.1f", angle)}°" + if (abs(p.bulge) >= 1f) "; curve bulge ${formatLenShort(abs(p.bulge), unit)}" else ""
            )
        }
        for (d in project.dimensions) {
            row(
                "Dimension", "Pinned dimension", (d.floor + 1).toString(), "", "",
                formatLen(d.length, unit), "", "",
                "", "", f(d.x1), f(d.y1),
                "from (${formatLenShort(d.x1, unit)}, ${formatLenShort(d.y1, unit)}) to (${formatLenShort(d.x2, unit)}, ${formatLenShort(d.y2, unit)})"
            )
        }
        for (l in project.labels) {
            row(
                "Label", l.text, (l.floor + 1).toString(), "", "", "", "", "",
                "", "", f(l.x), f(l.y), "font ${l.fontSize.toInt()}"
            )
        }
        return sb.toString()
    }

    private fun ifloor(v: Float) = kotlin.math.floor(v).toInt().toString()
    private fun csv(s: String): String = "\"" + s.replace("\"", "\"\"") + "\""
    fun wallName(wall: Int): String = when (wall) { 0 -> "Top"; 1 -> "Right"; 2 -> "Bottom"; else -> "Left" }

    // ------------------------------------------------------------------ saving & sharing

    fun saveBitmapToPictures(context: Context, bmp: Bitmap, name: String): String {
        val fileName = "${safeName(name)}_${System.currentTimeMillis()}.png"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Chettriz Smart AI Floor Planner")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    "Pictures/Chettriz Smart AI Floor Planner/$fileName"
                } else "Could not save image"
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
                val f = File(dir, fileName)
                f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                f.absolutePath
            }
        } catch (e: Exception) {
            "Could not save (${e.message})"
        }
    }

    /** Writes a text export to cacheDir/exports and returns the File (for sharing). */
    fun writeExportFile(context: Context, name: String, text: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val f = File(dir, name)
        f.writeText(text)
        return f
    }

    fun saveBitmapFile(context: Context, bmp: Bitmap, name: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val f = File(dir, name)
        f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return f
    }

    fun shareFile(context: Context, file: File, mime: String, title: String) {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        context.startActivity(chooser)
    }

    fun projectFileJson(project: Project): String = project.toJson().toString(2)

    // ------------------------------------------------------------------ PDF

    /** Builds a multi-page A4 PDF: one page per floor with the plan, title and area footer. */
    fun buildPdf(project: Project, unit: LengthUnit): ByteArray {
        val doc = PdfDocument()
        val pageW = 595
        val pageH = 842
        val floors = project.usedFloorCount()
        for (fl in 0 until floors) {
            val bmp = planBitmap(project, unit, fl)
            val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, fl + 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(android.graphics.Color.WHITE)
            val margin = 28f
            val headerH = 36f
            val footerH = 24f
            val availW = pageW - margin * 2
            val availH = pageH - headerH - footerH - margin * 2
            val scale = min(availW / bmp.width, availH / bmp.height)
            val dw = bmp.width * scale
            val dh = bmp.height * scale
            val left = (pageW - dw) / 2f
            val top = margin + headerH + (availH - dh) / 2f
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(bmp, null, RectF(left, top, left + dw, top + dh), paint)
            val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF1F2A3C.toInt(); textSize = 17f; typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText(project.name, margin, margin + 20f, title)
            val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF5B6B8C.toInt(); textSize = 11f; textAlign = Paint.Align.RIGHT
            }
            canvas.drawText("Floor ${fl + 1} of $floors  •  Chettriz Smart AI Floor Planner free plan", pageW - margin, margin + 20f, sub)
            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDDE6FF.toInt(); strokeWidth = 1.5f }
            canvas.drawLine(margin, margin + 27f, pageW - margin, margin + 27f, line)
            val foot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF5B6B8C.toInt(); textSize = 9.5f; textAlign = Paint.Align.CENTER
            }
            val area = project.rooms.filter { it.floor == fl }.sumOf { (it.w * it.h / 10000f).toDouble() }.toFloat()
            val roomCount = project.rooms.count { it.floor == fl }
            canvas.drawText(
                "Floor ${fl + 1} area ${formatArea(area, unit)}  •  $roomCount room(s)  •  Exported with Chettriz Smart AI Floor Planner — free & offline",
                pageW / 2f, pageH - margin + 2f, foot
            )
            doc.finishPage(page)
        }
        val out = java.io.ByteArrayOutputStream()
        doc.writeTo(out)
        doc.close()
        return out.toByteArray()
    }

    /** Writes a PDF into cacheDir/exports for sharing. */
    fun pdfFile(context: Context, project: Project, unit: LengthUnit, name: String): File {
        val bytes = buildPdf(project, unit)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val f = File(dir, safeName(name) + ".pdf")
        f.writeBytes(bytes)
        return f
    }

    /** Saves a PDF into the device Downloads/Chettriz Smart AI Floor Planner folder (no permissions needed on Android 10+). */
    fun savePdfToDownloads(context: Context, project: Project, unit: LengthUnit, name: String): String =
        savePdfBytesToDownloads(context, buildPdf(project, unit), name)

    private fun savePdfBytesToDownloads(context: Context, bytes: ByteArray, name: String): String {
        val fileName = "${safeName(name)}_${System.currentTimeMillis()}.pdf"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Chettriz Smart AI Floor Planner")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    "Downloads/Chettriz Smart AI Floor Planner/$fileName"
                } else "Could not save PDF"
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir, "Chettriz Smart AI Floor Planner").apply { mkdirs() }
                val f = File(dir, fileName)
                f.writeBytes(bytes)
                f.absolutePath
            }
        } catch (e: Exception) {
            "Could not save PDF (${e.message})"
        }
    }

    /** Wraps any tall bitmap (for example the cost estimate) into a scrollable-looking multi-page A4 PDF. */
    fun buildBitmapPdf(bmp: Bitmap): ByteArray {
        val doc = PdfDocument()
        val pageW = 595
        val pageH = 842
        val margin = 24f
        val usableW = pageW - margin * 2
        val scale = usableW / bmp.width
        val sliceSourceH = ((pageH - margin * 2) / scale).toInt().coerceAtLeast(100)
        var srcTop = 0
        var pageNo = 1
        while (srcTop < bmp.height) {
            val srcH = min(sliceSourceH, bmp.height - srcTop)
            val src = Bitmap.createBitmap(bmp, 0, srcTop, bmp.width, srcH)
            val info = PdfDocument.PageInfo.Builder(pageW, pageH, pageNo++).create()
            val page = doc.startPage(info)
            val canvas = page.canvas
            canvas.drawColor(android.graphics.Color.WHITE)
            val dstH = srcH * scale
            canvas.drawBitmap(src, null, RectF(margin, margin, margin + usableW, margin + dstH), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            doc.finishPage(page)
            src.recycle()
            srcTop += srcH
        }
        val out = java.io.ByteArrayOutputStream()
        doc.writeTo(out)
        doc.close()
        return out.toByteArray()
    }

    fun saveBitmapPdfToDownloads(context: Context, bmp: Bitmap, name: String): String =
        savePdfBytesToDownloads(context, buildBitmapPdf(bmp), name)

    /** Writes binary export bytes to cacheDir/exports and returns the File (for sharing). */
    fun writeExportBytes(context: Context, name: String, bytes: ByteArray): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val f = File(dir, name)
        f.writeBytes(bytes)
        return f
    }

    /** Saves an animated GIF (or any image bytes) into Pictures/Chettriz Smart AI Floor Planner. */
    fun saveGifToPictures(context: Context, bytes: ByteArray, name: String): String {
        val fileName = "${safeName(name)}_${System.currentTimeMillis()}.gif"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/gif")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Chettriz Smart AI Floor Planner")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    "Pictures/Chettriz Smart AI Floor Planner/$fileName"
                } else "Could not save GIF"
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
                val f = File(dir, fileName)
                f.writeBytes(bytes)
                f.absolutePath
            }
        } catch (e: Exception) {
            "Could not save GIF (${e.message})"
        }
    }
}
