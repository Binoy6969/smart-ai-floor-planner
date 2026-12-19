package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Original blueprint-style sheet renderer (cyan on dark navy, A4 landscape ratio).
 * Draws rooms, partitions, furniture footprints and annotations; free and offline.
 */
object BlueprintSheet {

    fun render(project: Project, unit: LengthUnit, floor: Int?): Bitmap {
        val w = 1240
        val h = 1754
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFF0B1B33.toInt())

        val frame = Exporter.planFrame(project, floor)
        val X: (Float) -> Float = { v -> frame.x(v) }
        val Y: (Float) -> Float = { v -> frame.y(v) }

        // background grid (cyan, faint)
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF123A5C.toInt()
            strokeWidth = 1f
        }
        val grid = 50f
        var g = kotlin.math.floor(frame.minX / grid) * grid
        while (g <= frame.maxX) {
            c.drawLine((g - frame.minX) * frame.pxPerCm, 0f, (g - frame.minX) * frame.pxPerCm, h.toFloat(), gridPaint)
            g += grid
        }
        var gy = kotlin.math.floor(frame.minY / grid) * grid
        while (gy <= frame.maxY) {
            c.drawLine(0f, (gy - frame.minY) * frame.pxPerCm, w.toFloat(), (gy - frame.minY) * frame.pxPerCm, gridPaint)
            gy += grid
        }

        val cyan = 0xFF4FC3F7.toInt()
        val textWhite = 0xFFFFFFFF.toInt()
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1B3A5E.toInt()
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cyan
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cyan
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }

        val scopedRooms = if (floor == null) project.rooms else project.rooms.filter { it.floor == floor }
        val scopedItems = if (floor == null) project.items else project.items.filter { it.floor == floor }
        val scopedParts = if (floor == null) project.partitions else project.partitions.filter { it.floor == floor }
        val scopedLabels = if (floor == null) project.labels else project.labels.filter { it.floor == floor }
        val scopedDims = if (floor == null) project.dimensions else project.dimensions.filter { it.floor == floor }

        // rooms: outline + translucent fill
        for (room in scopedRooms) {
            c.drawRect(X(room.x), Y(room.y), X(room.x + room.w), Y(room.y + room.h), fillPaint)
            c.drawRect(X(room.x), Y(room.y), X(room.x + room.w), Y(room.y + room.h), strokePaint)
            // room name text
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textWhite
                typeface = Typeface.DEFAULT_BOLD
                textSize = 18f
            }
            c.drawText(room.name, X(room.x) + 8f, Y(room.y) + 14f, tp)
        }
        // partitions as paths
        for (p in scopedParts) {
            val pts = p.curvePoints(24)
            val path = Path()
            var i = 0
            while (i + 1 < pts.size) {
                val px0 = X(pts[i])
                val py0 = Y(pts[i + 1])
                if (i == 0) path.moveTo(px0, py0) else path.lineTo(px0, py0)
                i += 2
            }
            c.drawPath(path, strokePaint)
        }
        // furniture footprints
        for (it in scopedItems) {
            c.save()
            c.translate(X(it.x), Y(it.y))
            c.rotate(it.rotation)
            val iw = frame.pxPerCm * it.w
            val ih = frame.pxPerCm * it.d
            val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2A5A7A.toInt() }
            c.drawRoundRect(-iw / 2f, -ih / 2f, iw / 2f, ih / 2f, 4f, 4f, fp)
            c.restore()
        }
        // labels and dimension lines
        for (l0 in scopedLabels) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textWhite
                typeface = Typeface.DEFAULT_BOLD
                textSize = 16f
            }
            c.drawText(l0.text, X(l0.x), Y(l0.y), tp)
        }
        for (d in scopedDims) {
            c.drawLine(X(d.x1), Y(d.y1), X(d.x2), Y(d.y2), dimPaint)
        }

        // title block (bottom right)
        val tbW = 300f
        val tbH = 110f
        val tbX = w - tbW - 40f
        val tbY = h - tbH - 40f
        val tbBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF123A5C.toInt() }
        c.drawRoundRect(android.graphics.RectF(tbX, tbY, tbX + tbW, tbY + tbH), 6f, 6f, tbBg)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cyan
            typeface = Typeface.DEFAULT_BOLD
            textSize = 15f
        }
        c.drawText("PROJECT: ${project.name}", tbX + 14f, tbY + 26f, tp)
        val tp2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textWhite
            typeface = Typeface.DEFAULT_BOLD
            textSize = 15f
        }
        val date = SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).format(Date())
        c.drawText("SHEET: Blueprint", tbX + 14f, tbY + 52f, tp2)
        c.drawText("SCALE: 1 : ${(minOf(frame.maxX - frame.minX, frame.maxY - frame.minY) / 100f).coerceAtLeast(1f).toInt()}", tbX + 14f, tbY + 78f, tp2)
        c.drawText("DATE: $date", tbX + 14f, tbY + 104f, tp2)

        return bmp
    }
}
