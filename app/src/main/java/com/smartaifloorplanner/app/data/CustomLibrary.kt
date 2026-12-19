package com.smartaifloorplanner.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** A user-defined furniture piece, stored on-device and placeable at real scale. */
data class CustomPiece(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "My piece",
    val category: String = "Furniture",
    val emoji: String = "🛋️",
    val w: Float = 120f,
    val d: Float = 80f,
    val h: Float = 75f,
    val color: Int = 0xFF8D6E63.toInt()
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("name", name).put("category", category).put("emoji", emoji)
        .put("w", w.toDouble()).put("d", d.toDouble()).put("h", h.toDouble())
        .put("color", color.toLong() and 0xffffffffL)

    /** Wraps this piece as a catalog item so the editor can place it like any other item. */
    fun asCatalogItem(): CatalogItem = CatalogItem(
        id = "custom_$id",
        name = name,
        category = category,
        emoji = emoji,
        w = w, d = d, h = h,
        colors = listOf(color)
    )

    companion object {
        fun fromJson(o: JSONObject) = CustomPiece(
            id = o.optString("id", UUID.randomUUID().toString()),
            name = o.optString("name", "My piece"),
            category = o.optString("category", "Furniture"),
            emoji = o.optString("emoji", "🛋️"),
            w = o.optDouble("w", 120.0).toFloat(),
            d = o.optDouble("d", 80.0).toFloat(),
            h = o.optDouble("h", 75.0).toFloat(),
            color = o.optLong("color", 0xFF8D6E63L).toInt()
        )
    }
}

/** A user-defined finish (paint, floor, tile, counter) that can be applied to any room. */
data class CustomFinish(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "My finish",
    val floorType: String = "Wood",
    val color: Int = 0xFFD7B899.toInt()
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("name", name).put("floorType", floorType)
        .put("color", color.toLong() and 0xffffffffL)

    companion object {
        fun fromJson(o: JSONObject) = CustomFinish(
            id = o.optString("id", UUID.randomUUID().toString()),
            name = o.optString("name", "My finish"),
            floorType = o.optString("floorType", "Wood"),
            color = o.optLong("color", 0xFFD7B899L).toInt()
        )
    }
}

/**
 * On-device custom library — the offline equivalent of "bring your own furniture"
 * and "bring your own materials". Nothing is uploaded; no account is needed.
 */
object CustomLibrary {
    private const val PREFS = "custom_library"
    private const val PIECES = "pieces"
    private const val FINISHES = "finishes"

    fun pieces(ctx: Context): List<CustomPiece> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(PIECES, "[]") ?: "[]"
        val arr = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        return (0 until arr.length()).mapNotNull { i ->
            try { CustomPiece.fromJson(arr.getJSONObject(i)) } catch (_: Exception) { null }
        }
    }

    fun savePieces(ctx: Context, list: List<CustomPiece>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(PIECES, arr.toString()).apply()
    }

    fun finishes(ctx: Context): List<CustomFinish> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(FINISHES, "[]") ?: "[]"
        val arr = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        return (0 until arr.length()).mapNotNull { i ->
            try { CustomFinish.fromJson(arr.getJSONObject(i)) } catch (_: Exception) { null }
        }
    }

    fun saveFinishes(ctx: Context, list: List<CustomFinish>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(FINISHES, arr.toString()).apply()
    }

    /** Mirror the on-device furniture into [Catalog] so custom pieces place, render and export like built-ins. */
    fun syncCatalog(ctx: Context) {
        Catalog.registerCustom(pieces(ctx).map { it.asCatalogItem() })
    }
}

/** Offline equivalents of Maket's brief-to-options flow: several distinct plans from one brief. */
object DesignVariations {
    private val STYLES = listOf("modern", "scandinavian", "japandi", "coastal", "industrial", "midcentury")

    fun generate(prompt: String, count: Int = 4): List<Pair<String, Project>> {
        val brief = prompt.trim().ifBlank { "modern 2BHK apartment" }
        val out = mutableListOf<Pair<String, Project>>()
        for (i in 0 until count.coerceIn(2, 6)) {
            val style = STYLES[i % STYLES.size]
            val project = AiDesigner.design(brief, style)
            out.add(style.replaceFirstChar { it.uppercase() } to project.copy(name = "$brief — ${style.replaceFirstChar { it.uppercase() }}"))
        }
        return out
    }
}
