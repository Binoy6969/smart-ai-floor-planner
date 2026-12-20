package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.util.Locale

/**
 * Original offline "AI concept board" generator: a shareable 1080 x 1440 moodboard
 * with the chosen style palette, a mini floor-plan preview, design notes and key pieces.
 * Everything is drawn procedurally on-device — no cloud render, no watermark, free.
 */
object Moodboard {

    fun bitmap(project: Project, styleId: String? = null): Bitmap {
        val preset = AiDesigner.style(styleId) ?: AiDesigner.bestStyleFor(project)
        val w = 1080
        val h = 1440
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFF7F4EF.toInt())

        fun paint(color: Int, size: Float = 24f, bold: Boolean = false): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }

        fun fit(text: String, p: Paint, maxWidth: Float): String {
            if (p.measureText(text) <= maxWidth) return text
            var s = text
            while (s.length > 1 && p.measureText("$s…") > maxWidth) s = s.dropLast(1)
            return "$s…"
        }

        fun wrap(text: String, p: Paint, maxWidth: Float, maxLines: Int): List<String> {
            val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
            val lines = mutableListOf<String>()
            var current = ""
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (p.measureText(candidate) <= maxWidth) {
                    current = candidate
                } else {
                    if (current.isNotEmpty()) lines.add(current)
                    if (lines.size == maxLines) break
                    current = word
                }
            }
            if (current.isNotEmpty() && lines.size < maxLines) lines.add(current)
            if (lines.size == maxLines) {
                val last = lines.last()
                if (p.measureText(last) > maxWidth - 20f) {
                    lines[lines.lastIndex] = fit("$last…", p, maxWidth)
                }
            }
            return lines
        }

        // ---- header gradient
        val header = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), 390f,
                intArrayOf(0xFF24337F.toInt(), 0xFF6C4DFF.toInt(), 0xFF00A6C7.toInt()),
                null, Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), 390f, header)

        // decorative translucent circles
        val deco = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x22FFFFFF }
        c.drawCircle(940f, 70f, 190f, deco)
        c.drawCircle(1020f, 320f, 110f, deco)
        val deco2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x14FFFFFF }
        c.drawCircle(760f, 10f, 130f, deco2)

        val white = 0xFFFFFFFF.toInt()
        c.drawText("AI CONCEPT BOARD  •  CHETTRIZ SMART AI FLOOR PLANNER", 64f, 86f, paint(white, 24f, true).apply { alpha = 220; letterSpacing = 0.08f })
        c.drawText(fit("${preset.emoji}  ${preset.name}", paint(white, 90f, true), 940f), 64f, 200f, paint(white, 90f, true))
        c.drawText(fit(preset.tagline, paint(white, 33f), 940f), 64f, 258f, paint(white, 33f).apply { alpha = 235 })

        val meta = "${project.name}  •  ${project.rooms.size} room(s)  •  ${String.format(Locale.US, "%.1f", project.areaM2())} m²  •  ${project.usedFloorCount()} floor(s)"
        c.drawText(fit(meta, paint(white, 28f), 952f), 64f, 322f, paint(white, 28f).apply { alpha = 225 })

        // ---- palette
        val sectionColor = 0xFF68758A.toInt()
        val ink = 0xFF1C2430.toInt()
        c.drawText("STYLE PALETTE", 64f, 458f, paint(sectionColor, 25f, true).apply { letterSpacing = 0.06f })
        val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = 0xFFFFFFFF.toInt()
        }
        val ringOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = 0xFFE3DCD1.toInt()
        }
        preset.palette.take(5).forEachIndexed { i, color ->
            val cx = 108f + i * 156f
            val cy = 528f
            c.drawCircle(cx, cy, 49f, ringOuter)
            swatchPaint.color = 0xFFFFFFFF.toInt()
            c.drawCircle(cx, cy, 43f, swatchPaint)
            swatchPaint.color = color
            c.drawCircle(cx, cy, 39f, swatchPaint)
            val hex = String.format(Locale.US, "#%06X", color and 0xFFFFFF)
            val hp = paint(sectionColor, 21f, false)
            hp.textAlign = Paint.Align.CENTER
            c.drawText(hex, cx, 606f, hp)
        }

        // finish chip
        val chipText = "Floor: ${Finishes.label(preset.floorType)}"
        val chipPaint = paint(0xFF2F3B52.toInt(), 23f, true)
        val chipW = chipPaint.measureText(chipText) + 66f
        val chipRect = RectF(64f, 632f, 64f + chipW, 682f)
        c.drawRoundRect(chipRect, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawRoundRect(chipRect, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2f; color = 0xFFE3DCD1.toInt()
        })
        swatchPaint.color = preset.floorColor
        c.drawCircle(92f, 657f, 13f, swatchPaint)
        c.drawText(chipText, 114f, 665f, chipPaint)

        // ---- floor plan preview card (moved slightly down to clear chip)
        val cardTop = 700f
        val cardBottom = 1140f
        val card = RectF(52f, cardTop, 1028f, cardBottom)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x140F1B33; maskFilter = android.graphics.BlurMaskFilter(18f, android.graphics.BlurMaskFilter.Blur.NORMAL) }
        c.drawRoundRect(RectF(card.left, card.top + 10f, card.right, card.bottom + 10f), 34f, 34f, shadow)
        c.drawRoundRect(card, 34f, 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawRoundRect(card, 34f, 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2.5f; color = 0xFFE8E2D8.toInt()
        })

        val floorToShow = project.rooms.minOfOrNull { it.floor } ?: 0
        c.drawText("FLOOR ${floorToShow + 1} PLAN PREVIEW", 88f, cardTop + 48f, paint(sectionColor, 23f, true).apply { letterSpacing = 0.05f })
        val rightLabel = "2D plan • auto-scaled"
        val rlp = paint(sectionColor, 21f, false)
        rlp.textAlign = Paint.Align.RIGHT
        c.drawText(rightLabel, 992f, cardTop + 48f, rlp)

        val plan: Bitmap = Exporter.planBitmap(project, LengthUnit.M, floorToShow)
        val area = RectF(88f, cardTop + 70f, 992f, cardBottom - 26f)
        val scale = minOf(area.width() / plan.width, area.height() / plan.height)
        val dw = plan.width * scale
        val dh = plan.height * scale
        val dst = RectF(area.left + (area.width() - dw) / 2f, area.top + (area.height() - dh) / 2f, 0f, 0f)
        dst.right = dst.left + dw
        dst.bottom = dst.top + dh
        c.drawBitmap(plan, Rect(0, 0, plan.width, plan.height), dst, Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true })
        plan.recycle()

        // ---- design notes (left)
        val notesTop = cardBottom + 52f
        c.drawText("DESIGN NOTES", 64f, notesTop, paint(sectionColor, 25f, true).apply { letterSpacing = 0.06f })
        val notePaint = paint(ink, 25f, false)
        val noteLines = wrap(preset.note, notePaint, 620f, 4)
        noteLines.forEachIndexed { i, line ->
            c.drawText(line, 64f, notesTop + 44f + i * 36f, notePaint)
        }

        // ---- key pieces & cost (right)
        val rightX = 724f
        c.drawText("KEY PIECES", rightX, notesTop, paint(sectionColor, 25f, true).apply { letterSpacing = 0.06f })
        val topItems = project.items.groupBy { it.name }.entries.sortedByDescending { it.value.size }.take(3)
        val piecePaint = paint(ink, 24f, false)
        if (topItems.isEmpty()) {
            c.drawText("No furniture yet", rightX, notesTop + 44f, piecePaint)
        } else {
            topItems.forEachIndexed { i, e ->
                val qty = if (e.value.size > 1) " ×${e.value.size}" else ""
                c.drawText(fit("• ${e.key}$qty", piecePaint, 304f), rightX, notesTop + 44f + i * 36f, piecePaint)
            }
        }
        val budget = "Indicative cost: ${Estimate.money(Estimate.total(project))}"
        c.drawText(fit(budget, paint(0xFF2F5BFF.toInt(), 23f, true), 320f), rightX, notesTop + 44f + 3 * 36f + 14f, paint(0xFF2F5BFF.toInt(), 23f, true))

        // ---- footer
        val footLine = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE3DCD1.toInt(); strokeWidth = 2f }
        c.drawLine(64f, 1392f, 1016f, 1392f, footLine)
        val footer = "Chettriz Smart AI Floor Planner  •  100% free  •  original on-device AI concept board"
        c.drawText(fit(footer, paint(sectionColor, 21f), 952f), 64f, 1424f, paint(sectionColor, 21f))
        return bmp
    }
}
