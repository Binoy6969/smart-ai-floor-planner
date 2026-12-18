package com.smartaifloorplanner.app.data

import android.content.Context
import java.util.Locale
import kotlin.math.roundToInt

enum class LengthUnit(val label: String, val short: String) {
    M("Meters", "m"),
    CM("Centimeters", "cm"),
    FT("Feet", "ft"),
    IN("Inches", "in");

    companion object {
        fun fromName(name: String?): LengthUnit = entries.firstOrNull { it.name == name } ?: M
    }
}

object UnitPrefs {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    fun load(ctx: Context): LengthUnit = LengthUnit.fromName(prefs(ctx).getString("unit", "M"))

    fun save(ctx: Context, unit: LengthUnit) {
        prefs(ctx).edit().putString("unit", unit.name).apply()
    }
}

fun formatLen(cm: Float, unit: LengthUnit): String = when (unit) {
    LengthUnit.M -> String.format(Locale.US, "%.2f m", cm / 100f)
    LengthUnit.CM -> String.format(Locale.US, "%.0f cm", cm)
    LengthUnit.FT -> String.format(Locale.US, "%.2f ft", cm / 30.48f)
    LengthUnit.IN -> String.format(Locale.US, "%.1f in", cm / 2.54f)
}

fun formatLenShort(cm: Float, unit: LengthUnit): String = when (unit) {
    LengthUnit.M -> String.format(Locale.US, "%.2f m", cm / 100f)
    LengthUnit.CM -> String.format(Locale.US, "%.0f cm", cm)
    LengthUnit.FT -> String.format(Locale.US, "%.2f ft", cm / 30.48f)
    LengthUnit.IN -> String.format(Locale.US, "%.1f in", cm / 2.54f)
}

fun formatArea(m2: Float, unit: LengthUnit): String = when (unit) {
    LengthUnit.FT, LengthUnit.IN -> {
        val sqft = m2 * 10.7639f
        String.format(Locale.US, "%.1f ft²", sqft)
    }
    else -> String.format(Locale.US, "%.1f m²", m2)
}

/** Full width × depth × height for a catalog or placed item in the chosen unit. */
fun formatDims(w: Float, d: Float, h: Float, unit: LengthUnit): String = when (unit) {
    LengthUnit.M -> String.format(Locale.US, "%.2f×%.2f×%.2f m", w / 100f, d / 100f, h / 100f)
    LengthUnit.CM -> String.format(Locale.US, "%.0f×%.0f×%.0f cm", w, d, h)
    LengthUnit.FT -> String.format(Locale.US, "%.1f×%.1f×%.1f ft", w / 30.48f, d / 30.48f, h / 30.48f)
    LengthUnit.IN -> String.format(Locale.US, "%.1f×%.1f×%.1f in", w / 2.54f, d / 2.54f, h / 2.54f)
}

/** Width × height for doors and windows in the chosen unit. */
fun formatWH(w: Float, h: Float, unit: LengthUnit): String = when (unit) {
    LengthUnit.M -> String.format(Locale.US, "%.2f×%.2f m", w / 100f, h / 100f)
    LengthUnit.CM -> String.format(Locale.US, "%.0f×%.0f cm", w, h)
    LengthUnit.FT -> String.format(Locale.US, "%.1f×%.1f ft", w / 30.48f, h / 30.48f)
    LengthUnit.IN -> String.format(Locale.US, "%.1f×%.1f in", w / 2.54f, h / 2.54f)
}

/** Floor footprint of an item (width × depth). */
fun formatFootprint(w: Float, d: Float, unit: LengthUnit): String = formatArea(w * d / 10000f, unit)

fun formatAreaAuto(m2: Float): String = String.format(Locale.US, "%.1f m²", m2)

/** Parse a room dimension given in the current unit into centimeters. */
fun parseLenToCm(text: String, unit: LengthUnit): Float? {
    val v = text.trim().replace(',', '.').toFloatOrNull() ?: return null
    return when (unit) {
        LengthUnit.M -> v * 100f
        LengthUnit.CM -> v
        LengthUnit.FT -> v * 30.48f
        LengthUnit.IN -> v * 2.54f
    }
}

fun roundCm(cm: Float): Float = (cm * 10f).roundToInt() / 10f
