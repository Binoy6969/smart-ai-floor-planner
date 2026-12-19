package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.max
import kotlin.math.min
import kotlin.math.hypot

/** Individual layers of a floor-plan export: base (grid), walls, openings, furniture, labels. */
enum class PlanLayer { BASE, WALLS, OPENINGS, FURNITURE, LABELS }

/** Splits a floor plan into per-layer PNGs (base/walls/openings/furniture/labels) plus a composite. */
object LayerExporter {

    fun layerName(layer: PlanLayer): String = when (layer) {
        PlanLayer.BASE -> "Base"
        PlanLayer.WALLS -> "Walls"
        PlanLayer.OPENINGS -> "Openings"
        PlanLayer.FURNITURE -> "Furniture"
        PlanLayer.LABELS -> "Labels"
    }

    fun renderLayer(project: Project, unit: LengthUnit, floor: Int?, layer: PlanLayer): Bitmap {
        val frame = Exporter.planFrame(project, floor)
        val bmp = Bitmap.createBitmap(max(1, frame.width), max(1, frame.height), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        if (layer == PlanLayer.BASE) c.drawColor(0xFFFFFFFF.toInt())

        fun X(v: Float) = frame.x(v)
        fun Y(v: Float) = frame.y(v)
        fun S(v: Float) = v * frame.pxPerCm
        val scopedRooms = if (floor == null) project.rooms else project.rooms.filter { it.floor == floor }
        val scopedItems = if (floor == null) project.items else project.items.filter { it.floor == floor }
        val scopedParts = if (floor == null) project.partitions else project.partitions.filter { it.floor == floor }
        val scopedLabels = if (floor == null) project.labels else project.labels.filter { it.floor == floor }
        val scopedDims = if (floor == null) project.dimensions else project.dimensions.filter { it.floor == floor }
        val wallPx = max(6f, S(project.wallThickness).coerceIn(6f, 26f))

        when (layer) {
            PlanLayer.BASE -> {
                drawBaseGrid(c, frame)
                for (room in scopedRooms) {
                    val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = room.floorColor }
                    c.drawRect(X(room.x), Y(room.y), X(room.x + room.w), Y(room.y + room.h), fp)
                }
            }
            PlanLayer.WALLS -> {
                for (room in scopedRooms) {
                    val wp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFF37474F.toInt()
                        style = Paint.Style.STROKE
                        strokeWidth = wallPx
                    }
                    c.drawRect(X(room.x), Y(room.y), X(room.x + room.w), Y(room.y + room.h), wp)
                }
                for (p in scopedParts) drawPartitionPath(c, p, frame)
            }
            PlanLayer.OPENINGS -> {
                for (room in scopedRooms) {
                    for (o in project.openings.filter { it.roomId == room.id }) {
                        val e = openingEndpoints(room, o)
                        val cut = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = 0xFFF2F5FA.toInt()
                            strokeWidth = wallPx * 1.25f
                            strokeCap = Paint.Cap.BUTT
                        }
                        c.drawLine(X(e[0]), Y(e[1]), X(e[2]), Y(e[3]), cut)
                        val cx = (X(e[0]) + X(e[2])) / 2f
                        val cy = (Y(e[1]) + Y(e[3])) / 2f
                        val msz = max(4f, min(S(o.width), S(o.height)) / 2f)
                        val mp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (o.kind == "window") 0xFF3B6BFF.toInt() else 0xFF8D6E63.toInt()
                            style = Paint.Style.STROKE
                            strokeWidth = 2f
                        }
                        c.drawRect(cx - msz / 2f, cy - msz / 2f, cx + msz / 2f, cy + msz / 2f, mp)
                    }
                }
            }
            PlanLayer.FURNITURE -> {
                for (item in scopedItems) {
                    val cx = X(item.x)
                    val cy = Y(item.y)
                    val iw = S(item.w)
                    val ih = S(item.d)
                    c.save()
                    c.translate(cx, cy)
                    c.rotate(item.rotation)
                    val shape = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = item.color }
                    val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0x55000000
                        style = Paint.Style.STROKE
                        strokeWidth = 2f
                    }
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
                    if (!emoji.isNullOrEmpty()) {
                        val emojiSize = min(item.w, item.d) * frame.pxPerCm * 0.30f
                        if (emojiSize >= 12f) {
                            val ep = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                textSize = emojiSize.coerceIn(12f, 90f)
                                textAlign = Paint.Align.CENTER
                            }
                            val fm = ep.fontMetrics
                            c.drawText(emoji, 0f, -(fm.ascent + fm.descent) / 2f, ep)
                        }
                    }
                    c.restore()
                }
            }
            PlanLayer.LABELS -> {
                for (room in scopedRooms) {
                    val l = X(room.x)
                    val t = Y(room.y)
                    val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFF1F2A3C.toInt()
                        typeface = Typeface.DEFAULT_BOLD
                        textSize = 22f
                    }
                    c.drawText(room.name, l + wallPx + 10f, t + wallPx + 28f, lp)
                    val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFF44506A.toInt()
                        textSize = 16f
                    }
                    c.drawText("${formatLen(room.w, unit)} × ${formatLen(room.h, unit)}", l + wallPx + 10f, t + wallPx + 50f, sp)
                    val ap = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFF44506A.toInt()
                        textSize = 13f
                    }
                    c.drawText("Area: ${formatArea(room.w * room.h / 10000f, unit)}", l + wallPx + 10f, t + wallPx + 69f, ap)
                }
                for (l0 in scopedLabels) {
                    val cx = X(l0.x)
                    val cy = Y(l0.y)
                    val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = l0.color
                        typeface = Typeface.DEFAULT_BOLD
                        textSize = (l0.fontSize * 1.9f * frame.pxPerCm).coerceIn(15f, 76f)
                        textAlign = Paint.Align.CENTER
                    }
                    val tw = tp.measureText(l0.text)
                    val fm = tp.fontMetrics
                    val th = fm.descent - fm.ascent
                    c.drawRoundRect(
                        RectF(cx - tw / 2f - 8f, cy - th / 2f - 4f, cx + tw / 2f + 8f, cy + th / 2f + 4f),
                        8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xE6FFFFFF.toInt() }
                    )
                    c.drawText(l0.text, cx, cy - (fm.ascent + fm.descent) / 2f, tp)
                }
                for (d in scopedDims) drawDimensionLine(c, d, frame, unit)
            }
        }
        return bmp
    }

    fun renderAllLayers(project: Project, unit: LengthUnit, floor: Int?): Bitmap {
        val bmp = renderLayer(project, unit, floor, PlanLayer.BASE)
        val c = Canvas(bmp)
        for (layer in listOf(PlanLayer.WALLS, PlanLayer.OPENINGS, PlanLayer.FURNITURE, PlanLayer.LABELS)) {
            val b = renderLayer(project, unit, floor, layer)
            c.drawBitmap(b, 0f, 0f, null)
        }
        return bmp
    }

    // ---------------------------------------------------------------- helpers

    private fun drawBaseGrid(c: Canvas, frame: PlanFrame) {
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEEF2F7.toInt()
            strokeWidth = max(1f, 1f * frame.pxPerCm / 10f)
        }
        val grid = 50f
        var g = kotlin.math.floor(frame.minX / grid) * grid
        while (g <= frame.maxX) {
            c.drawLine((g - frame.minX) * frame.pxPerCm, 0f, (g - frame.minX) * frame.pxPerCm, frame.height.toFloat(), gridPaint)
            g += grid
        }
        var gy = kotlin.math.floor(frame.minY / grid) * grid
        while (gy <= frame.maxY) {
            c.drawLine(0f, (gy - frame.minY) * frame.pxPerCm, frame.width.toFloat(), (gy - frame.minY) * frame.pxPerCm, gridPaint)
            gy += grid
        }
    }

    private fun drawPartitionPath(c: Canvas, p: Partition, frame: PlanFrame) {
        val t = max(3f, (p.thickness * frame.pxPerCm).coerceIn(3f, 32f))
        val outer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = p.color
            strokeWidth = t
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            style = Paint.Style.STROKE
        }
        val pts = p.curvePoints(28)
        val path = android.graphics.Path()
        var i = 0
        while (i + 1 < pts.size) {
            val px0 = frame.x(pts[i])
            val py0 = frame.y(pts[i + 1])
            if (i == 0) path.moveTo(px0, py0) else path.lineTo(px0, py0)
            i += 2
        }
        c.drawPath(path, outer)
    }

    private fun drawDimensionLine(c: Canvas, d: DimensionLine, frame: PlanFrame, unit: LengthUnit) {
        val ax = frame.x(d.x1)
        val ay = frame.y(d.y1)
        val bx = frame.x(d.x2)
        val by = frame.y(d.y2)
        val ddx = bx - ax
        val ddy = by - ay
        val lenPx = hypot(ddx.toDouble(), ddy.toDouble()).toFloat()
        if (lenPx < 1f) return
        val ux = ddx / lenPx
        val uy = ddy / lenPx
        val nx = -uy
        val ny = ux
        val dp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = d.color
            strokeWidth = 3.2f
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }
        c.drawLine(ax, ay, bx, by, dp)
        val tick = 11f
        c.drawLine(ax - nx * tick, ay - ny * tick, ax + nx * tick, ay + ny * tick, dp)
        c.drawLine(bx - nx * tick, by - ny * tick, bx + nx * tick, by + ny * tick, dp)
        val tag = formatLenShort(d.length, unit)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = d.color
            typeface = Typeface.DEFAULT_BOLD
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
        val tw = tp.measureText(tag)
        val fm = tp.fontMetrics
        val th = fm.descent - fm.ascent
        val lx = (ax + bx) / 2f + nx * 20f
        val ly = (ay + by) / 2f + ny * 20f
        c.drawRoundRect(RectF(lx - tw / 2f - 7f, ly - th / 2f - 3f, lx + tw / 2f + 7f, ly + th / 2f + 3f), 7f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF2FFFFFF.toInt() })
        c.drawText(tag, lx, ly - (fm.ascent + fm.descent) / 2f, tp)
    }
}
