package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface

/**
 * Original real-estate listing sheet renderer.
 * Shows project stats, room schedule and key features — free and offline.
 */
object ListingSheet {

    fun render(project: Project, unit: LengthUnit): Bitmap {
        val w = 1240
        val h = 1754
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFF123A5C.toInt())

        val top = 0
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); typeface = Typeface.DEFAULT_BOLD; textSize = 34f }
        c.drawText("🏠 Real Estate Listing", 60f, top + 50f, paint)
        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD0EAF7.toInt(); typeface = Typeface.DEFAULT_BOLD; textSize = 18f }
        c.drawText("Project: ${project.name}", 60f, top + 90f, sub)
        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFA5D6FF.toInt(); typeface = Typeface.DEFAULT; textSize = 16f }
        c.drawText("Chettriz Smart AI Floor Planner — free, offline", 60f, top + 122f, unitPaint)

        var y = top + 170f
        fun row(label: String, value: String) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD0EAF7.toInt(); typeface = Typeface.DEFAULT; textSize = 16f }
            val vp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); typeface = Typeface.DEFAULT_BOLD; textSize = 16f }
            c.drawText(label, 60f, y, tp)
            c.drawText(value, w - 60f - vp.measureText(value), y, vp)
            y += 34f
        }
        val totalArea = project.areaM2()
        row("Total area", formatArea(totalArea, unit))
        row("Rooms", project.rooms.size.toString())
        row("Floors", project.usedFloorCount().toString())
        row("Furnished items", project.items.size.toString())
        val outdoor = project.items.count { Catalog.find(it.catalogId)?.category == "Outdoor" }
        row("Outdoor features", outdoor.toString())
        val kitchen = project.items.count { Catalog.find(it.catalogId)?.category == "Kitchen" }
        row("Kitchen items", kitchen.toString())

        // room schedule
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF4FC3F7.toInt(); typeface = Typeface.DEFAULT_BOLD; textSize = 18f }
        c.drawText("Room schedule", 60f, y, headerPaint)
        y += 40f
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE8F4FD.toInt(); typeface = Typeface.DEFAULT; textSize = 15f }
        for (room in project.rooms) {
            val dims = "${formatLen(room.w, unit)} x ${formatLen(room.h, unit)}"
            val area = formatArea(room.w * room.h / 10000f, unit)
            val line = "${room.name} | ${dims} | ${area}"
            c.drawText(line, 60f, y, rowPaint)
            y += 28f
        }

        // footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF90A4AE.toInt(); typeface = Typeface.DEFAULT; textSize = 13f }
        c.drawText("Free, offline · Chettriz Smart AI Floor Planner", 60f, h - 50f, footerPaint)
        return bmp
    }
}
