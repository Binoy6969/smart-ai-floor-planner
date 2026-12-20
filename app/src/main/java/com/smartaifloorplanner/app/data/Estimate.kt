package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One line of the indicative bill of quantities / cost estimate. */
data class EstimateRow(
    val group: String,
    val label: String,
    val detail: String,
    val amount: Float
)

/**
 * Offline bill-of-quantities & cost estimator. All rates are indicative Indian market averages (₹),
 * clearly labelled as estimates — no paid service, no upload, everything calculated on-device.
 */
object Estimate {

    private fun floorRate(type: String): Float = when (type) {
        "Herringbone" -> 1850f
        "Tile" -> 1150f
        "Marble" -> 2600f
        "Terrazzo" -> 2100f
        "Concrete" -> 950f
        "Carpet" -> 850f
        "Checker" -> 1300f
        "Wood" -> 1450f
        else -> 1200f
    }

    private const val PAINT_RATE_PER_M2 = 320f
    private const val PARTITION_RATE_PER_M2 = 380f

    private fun openingPrice(kind: String): Float = when (kind) {
        "double" -> 18000f
        "sliding" -> 17000f
        "window" -> 9500f
        "open" -> 4000f
        else -> 8500f
    }

    private fun openingLabel(kind: String): String = when (kind) {
        "double" -> "Double / French doors"
        "sliding" -> "Sliding & garage doors"
        "window" -> "Windows"
        "open" -> "Open archways"
        else -> "Single doors"
    }

    private val itemPrices: Map<String, Float> = mapOf(
        // Seating
        "sofa" to 32000f, "armchair" to 14000f, "dining_chair" to 3500f, "office_chair" to 9000f,
        "stool" to 1800f, "bench" to 7500f, "rocking_chair" to 9500f,
        // Tables
        "coffee_table" to 8000f, "dining_table" to 22000f, "desk" to 14000f, "side_table" to 4500f,
        "tv_stand" to 10000f, "console_table" to 9500f,
        // Storage
        "wardrobe" to 38000f, "bookshelf" to 9500f, "dresser" to 18000f, "nightstand" to 5500f,
        "cabinet" to 11000f, "shoe_rack" to 4500f, "vanity" to 16000f,
        // Beds
        "double_bed" to 32000f, "single_bed" to 16000f, "bunk_bed" to 28000f,
        // Kitchen
        "fridge" to 48000f, "kitchen_counter" to 16000f, "stove" to 18000f, "sink_unit" to 12000f,
        "kitchen_island" to 28000f, "dishwasher" to 38000f, "microwave" to 9000f,
        "washing_machine" to 32000f, "oven" to 28000f, "range_hood" to 14000f,
        "coffee_machine" to 12000f, "toaster" to 2500f, "wine_rack" to 9000f, "breakfast_bar" to 18000f,
        // Bath
        "bathtub" to 30000f, "toilet" to 12000f, "bathroom_sink" to 9000f, "shower" to 22000f,
        "towel_rack" to 2500f, "bidet" to 14000f, "jacuzzi" to 95000f, "vanity_unit" to 18000f,
        // Lighting
        "floor_lamp" to 5500f, "table_lamp" to 2500f, "pendant_lamp" to 4500f,
        "ceiling_lamp" to 3500f, "chandelier" to 18000f, "wall_sconce" to 2800f, "strip_light" to 1200f,
        // Decor
        "rug" to 9000f, "plant" to 1800f, "tv" to 42000f, "painting" to 4500f, "mirror" to 6500f,
        "wall_clock" to 2200f, "coat_rack" to 3500f, "curtains" to 5500f, "vase" to 1500f,
        "sculpture" to 6000f, "cushion" to 1200f, "room_divider" to 8500f,
        // Structure
        "stairs" to 65000f, "stairs_small" to 45000f, "stairs_spiral" to 95000f, "column" to 7000f,
        "railing" to 8500f, "beam" to 6000f, "elevator" to 450000f, "fireplace" to 55000f,
        "arch" to 12000f, "passageway" to 8000f,
        // Kids
        "crib" to 14000f, "changing_table" to 9000f, "toy_chest" to 5000f, "kids_desk" to 7000f,
        // Office
        "filing_cabinet" to 8500f, "printer" to 15000f, "whiteboard" to 6500f,
        "conference_table" to 38000f, "workstation" to 22000f,
        // Appliances
        "ac_unit" to 42000f, "ceiling_fan" to 5500f, "radiator" to 7500f, "speaker" to 12000f,
        "projector" to 35000f, "water_heater" to 14000f,
        // Outdoor
        "pool" to 350000f, "patio_table" to 18000f, "lounger" to 9500f, "parasol" to 8000f,
        "bbq_grill" to 16000f, "garden_bench" to 9000f, "planter_box" to 3500f, "fence" to 5500f,
        "swing" to 22000f, "fire_pit" to 12000f,
        // Landscape & exterior additions
        "gazebo" to 180000f, "pergola" to 85000f, "outdoor_sofa" to 38000f,
        "outdoor_kitchen" to 95000f, "pathway" to 900f, "pond" to 65000f,
        "fountain" to 42000f, "garden_light" to 2200f, "wall_panel" to 8500f,
        "shoe_cabinet" to 12000f, "dining_set" to 28000f,
        // Rooftop & terrace
        "terrace_deck" to 185000f, "rooftop_parapet" to 42000f, "rooftop_pergola" to 115000f,
        "rooftop_garden" to 18000f, "solar_panel" to 65000f, "water_tank" to 28000f,
        "rooftop_bar" to 48000f, "skylight" to 32000f
    )

    private fun categoryPrice(category: String): Float = when (category) {
        "Seating" -> 12000f
        "Tables" -> 11000f
        "Storage" -> 14000f
        "Beds" -> 22000f
        "Kitchen" -> 15000f
        "Bath" -> 12000f
        "Lighting" -> 3500f
        "Decor" -> 3000f
        "Structure" -> 12000f
        "Kids" -> 7000f
        "Office" -> 10000f
        "Appliances" -> 12000f
        "Outdoor" -> 9000f
        "Rooftop" -> 14000f
        else -> 8000f
    }

    fun priceOf(item: PlacedItem): Float =
        itemPrices[item.catalogId] ?: categoryPrice(Catalog.find(item.catalogId)?.category ?: "")

    fun money(v: Float): String =
        "₹" + NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).format(Math.round(v).toDouble())

    fun rows(project: Project): List<EstimateRow> {
        val out = mutableListOf<EstimateRow>()

        // 1. Flooring by finish
        for (type in Finishes.floorTypes + project.rooms.map { it.floorType }.distinct()) {
            val rooms = project.rooms.filter { it.floorType == type }
            if (rooms.isEmpty()) continue
            if (out.any { it.group == "Flooring" && it.label.contains("— $type ") }) continue
            val area = rooms.sumOf { (it.w * it.h / 10000f).toDouble() }.toFloat()
            out.add(
                EstimateRow(
                    "Flooring", "Flooring — $type",
                    String.format(Locale.US, "%.1f m² • %s/m²", area, money(floorRate(type))),
                    area * floorRate(type)
                )
            )
        }

        // 2. Wall paint (room perimeter × wall height, minus openings) + partitions
        var wallArea = 0f
        for (r in project.rooms) {
            val perimeterM = 2f * (r.w + r.h) / 100f
            val hM = project.wallHeight / 100f
            val openingsArea = project.openings.filter { it.roomId == r.id }
                .sumOf { ((it.width / 100f) * (it.height / 100f)).toDouble() }.toFloat()
            wallArea += maxOf(0f, perimeterM * hM - openingsArea)
        }
        if (wallArea > 0f) {
            out.add(
                EstimateRow(
                    "Finishes", "Wall paint & putty",
                    String.format(Locale.US, "%.1f m² • %s/m²", wallArea, money(PAINT_RATE_PER_M2)),
                    wallArea * PAINT_RATE_PER_M2
                )
            )
        }
        val partArea = project.partitions.sumOf { (it.length / 100f * it.height / 100f * 2f).toDouble() }.toFloat()
        if (partArea > 0f) {
            out.add(
                EstimateRow(
                    "Finishes", "Partition walls (both sides)",
                    String.format(Locale.US, "%.1f m² • %s/m²", partArea, money(PARTITION_RATE_PER_M2)),
                    partArea * PARTITION_RATE_PER_M2
                )
            )
        }

        // 3. Doors, windows & archways
        for (kind in listOf("door", "double", "sliding", "window", "open")) {
            val ops = project.openings.filter { it.kind == kind }
            if (ops.isEmpty()) continue
            val each = openingPrice(kind)
            out.add(
                EstimateRow(
                    "Doors & windows", "${openingLabel(kind)} × ${ops.size}",
                    "${money(each)} each (supply + fitting)",
                    each * ops.size
                )
            )
        }

        // 4. Furniture & fittings grouped by catalog item
        val grouped = project.items.groupBy { it.catalogId to it.name }
        val order = Catalog.items.mapIndexed { i, c -> c.id to i }.toMap()
        grouped.entries.sortedWith(
            compareBy({ Catalog.find(it.key.first)?.category ?: "zzz" }, { order[it.key.first] ?: 9999 }, { it.key.second })
        ).forEach { (key, list) ->
            val sample = list.first()
            val each = priceOf(sample)
            val cat = Catalog.find(key.first)?.category ?: "Other"
            out.add(
                EstimateRow(
                    cat, "${key.second} × ${list.size}",
                    "${money(each)} each • indicative",
                    each * list.size
                )
            )
        }
        return out
    }

    fun total(project: Project): Float = rows(project).sumOf { it.amount.toDouble() }.toFloat()

    fun summary(project: Project): String {
        val t = total(project)
        val rows = rows(project)
        return "Indicative cost estimate for \"${project.name}\": ${money(t)} across ${rows.size} item(s) — " +
            "flooring, paint, doors/windows and furniture at average Indian market rates. " +
            "Open ⋮ → 💰 Cost estimate (BOQ) for the full breakdown. This is a planning estimate, not a quotation."
    }

    // ------------------------------------------------------------------ Pretty PNG estimate

    private fun fit(paint: Paint, text: String, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var lo = 0
        var hi = text.length
        while (lo < hi) {
            val mid = (lo + hi + 1) / 2
            if (paint.measureText(text.substring(0, mid) + "…") <= maxWidth) lo = mid else hi = mid - 1
        }
        return text.substring(0, lo) + "…"
    }

    fun bitmap(project: Project): Bitmap {
        val data = rows(project)
        val total = data.sumOf { it.amount.toDouble() }.toFloat()
        val w = 1080
        val rowH = 70
        val groupH = 44
        val groups = data.groupBy { it.group }
        val headerH = 190
        val footerH = 170
        val bodyH = groups.entries.sumOf { groupH + it.value.size * rowH + 12 } + 20
        val h = headerH + bodyH + 120 + footerH
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFF6F8FD.toInt())

        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF122A66.toInt(); textSize = 44f; typeface = Typeface.DEFAULT_BOLD }
        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF44557A.toInt(); textSize = 24f }
        val groupPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3B6BFF.toInt(); textSize = 24f; typeface = Typeface.DEFAULT_BOLD }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1F2A3C.toInt(); textSize = 26f; typeface = Typeface.DEFAULT_BOLD }
        val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF63708A.toInt(); textSize = 20f }
        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1F2A3C.toInt(); textSize = 26f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.RIGHT }
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE1E7F2.toInt(); strokeWidth = 2f }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF122A66.toInt(); textSize = 40f; typeface = Typeface.DEFAULT_BOLD }
        val note = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF63708A.toInt(); textSize = 20f }

        // header card
        val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDDE6FF.toInt() }
        c.drawRoundRect(36f, 32f, w - 36f, headerH - 18f, 28f, 28f, hp)
        c.drawText("💰 Cost estimate (BOQ)", 64f, 86f, title)
        c.drawText(fit(sub, project.name, w - 128f), 64f, 124f, sub)
        val roomCount = project.rooms.size
        val itemCount = project.items.size
        c.drawText(
            "$roomCount rooms • ${project.usedFloorCount()} floor(s) • $itemCount items • ${SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(project.updatedAt))}",
            64f, 156f, sub
        )

        var y = headerH.toFloat() + 10f
        for ((group, list) in groups) {
            c.drawText(group.uppercase(Locale.getDefault()), 48f, y + 26f, groupPaint)
            y += groupH
            for (r in list) {
                c.drawLine(44f, y, w - 44f, y, line)
                c.drawText(fit(labelPaint, r.label, w - 44f - 48f - 220f), 48f, y + 30f, labelPaint)
                c.drawText(fit(detailPaint, r.detail, w - 44f - 48f - 220f), 48f, y + 56f, detailPaint)
                c.drawText(money(r.amount), (w - 48).toFloat(), y + 42f, amountPaint)
                y += rowH
            }
            y += 12f
        }

        // total bar
        c.drawRoundRect(36f, y + 6f, w - 36f, y + 104f, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE8EEFF.toInt() })
        c.drawText("Estimated total (indicative)", 64f, y + 66f, labelPaint)
        c.drawText(money(total), (w - 64).toFloat(), y + 70f, totalPaint)
        y += 126f
        c.drawText("Rates are average Indian market estimates for planning only — not a quotation.", 48f, y + 20f, note)
        c.drawText("Generated offline by Chettriz Smart AI Floor Planner • support: dethlive@gmail.com", 48f, y + 48f, note)
        return bmp
    }
}
