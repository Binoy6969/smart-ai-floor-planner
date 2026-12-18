package com.smartaifloorplanner.app.data

import kotlin.random.Random

/** Floor finish metadata. Patterns are drawn procedurally in 2D and PNG exports — no downloaded textures, all original code. */
object Finishes {

    val floorTypes: List<String> = listOf(
        "Wood", "Herringbone", "Tile", "Marble", "Terrazzo", "Concrete", "Carpet", "Checker"
    )

    fun defaultColor(type: String): Int = when (type) {
        "Tile" -> 0xFFCFD8DC.toInt()
        "Marble" -> 0xFFF5F5F5.toInt()
        "Terrazzo" -> 0xFFD7D2CC.toInt()
        "Concrete" -> 0xFF9E9E9E.toInt()
        "Carpet" -> 0xFFB0BEC5.toInt()
        "Checker" -> 0xFFCFD8DC.toInt()
        "Herringbone" -> 0xFFD7B899.toInt()
        else -> 0xFFD7B899.toInt()
    }

    fun label(type: String): String = when (type) {
        "Herringbone" -> "Herringbone wood"
        "Checker" -> "Checkerboard tile"
        else -> type
    }

    /** Deterministic pseudo random in [0, 1) from integer coordinates (so 2D and exports match). */
    fun hash(x: Int, y: Int, seed: Int = 17): Float {
        var h = x * 374761393 + y * 668265263 + seed * 1442695041
        h = (h xor (h ushr 13)) * 1274126177
        h = h xor (h ushr 16)
        return (h and 0x7fffffff) / 2147483648f
    }

}

/**
 * Floor pattern strokes described in generic primitives so both the Compose plan canvas and the
 * Android-Canvas PNG exporter can draw identical finishes. Coordinates are fractions (0..1) of the room rect,
 * plus a few speck dots. Colors are ARGB ints with alpha applied by the caller.
 */
object PatternSpec {
    const val GRID = 0
    const val DIAGONAL = 1
    const val HERINGBONE = 2
    const val VEINS = 3
    const val PLANKS = 4
    const val SPECKLE = 5
    const val CHECKER = 6
    const val STIPPLE = 7

    fun of(type: String): Int = when (type) {
        "Herringbone" -> HERINGBONE
        "Tile" -> GRID
        "Marble" -> VEINS
        "Terrazzo" -> SPECKLE
        "Concrete" -> PLANKS
        "Carpet" -> STIPPLE
        "Checker" -> CHECKER
        else -> PLANKS
    }
}
