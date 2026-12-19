package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Offline style-palette extraction: reads the dominant colours from any photo the user picks
 * and returns them as opaque ARGB swatches. Runs fully on-device (no upload, free).
 */
object PhotoPalette {

    data class Swatch(val color: Int, val share: Float)

    private fun luminance(c: Int): Float =
        0.2126f * Color.red(c) + 0.7152f * Color.green(c) + 0.0722f * Color.blue(c)

    /** Returns up to [count] dominant colours, ordered by visual region (light -> dark) and weighted by area. */
    fun extract(bitmap: Bitmap, count: Int = 6): List<Swatch> {
        val bmp = if (bitmap.width > 96 || bitmap.height > 96) {
            val scale = 96f / maxOf(bitmap.width, bitmap.height)
            Bitmap.createScaledBitmap(bitmap, maxOf(8, (bitmap.width * scale).toInt()), maxOf(8, (bitmap.height * scale).toInt()), true)
        } else bitmap
        val buckets = HashMap<Int, LongArray>() // key -> [count, sumR, sumG, sumB]
        val stepX = maxOf(1, bmp.width / 64)
        val stepY = maxOf(1, bmp.height / 64)
        var total = 0L
        var y = 0
        while (y < bmp.height) {
            var x = 0
            while (x < bmp.width) {
                val p = bmp.getPixel(x, y)
                val a = Color.alpha(p)
                if (a >= 160) {
                    val r = Color.red(p)
                    val g = Color.green(p)
                    val b = Color.blue(p)
                    // skip pure backdrop extremes only when they dominate everything? keep them, they matter for interior photos
                    val key = ((r / 36) shl 16) or ((g / 36) shl 8) or (b / 36)
                    val arr = buckets.getOrPut(key) { LongArray(4) }
                    arr[0]++; arr[1] += r.toLong(); arr[2] += g.toLong(); arr[3] += b.toLong()
                    total++
                }
                x += stepX
            }
            y += stepY
        }
        if (bmp !== bitmap) bmp.recycle()
        if (buckets.isEmpty() || total == 0L) return emptyList()

        data class Cand(val color: Int, val share: Float, val lum: Float)
        val candidates = buckets.values.map { arr ->
            val n = arr[0].toFloat()
            val c = Color.rgb((arr[1] / arr[0]).toInt(), (arr[2] / arr[0]).toInt(), (arr[3] / arr[0]).toInt())
            Cand(c, arr[0].toFloat() / total, luminance(c))
        }.sortedByDescending { it.share }

        fun dist(a: Int, b: Int): Float {
            val dr = Color.red(a) - Color.red(b)
            val dg = Color.green(a) - Color.green(b)
            val db = Color.blue(a) - Color.blue(b)
            return kotlin.math.sqrt((dr * dr + dg * dg + db * db).toDouble()).toFloat()
        }

        val picked = mutableListOf<Cand>()
        // first pass: most dominant
        for (cand in candidates) {
            if (picked.isEmpty()) { picked.add(cand); continue }
            if (picked.size >= count) break
            if (picked.all { dist(it.color, cand.color) >= 58f }) picked.add(cand)
        }
        // second pass: fill remaining slots with distinct but closer colours
        if (picked.size < count) {
            for (cand in candidates) {
                if (picked.size >= count) break
                if (picked.none { it.color == cand.color } && picked.all { dist(it.color, cand.color) >= 28f }) picked.add(cand)
            }
        }
        return picked.sortedByDescending { it.lum }.map { Swatch(it.color, it.share) }
    }

    /** Lightest swatch is best for walls. */
    fun wallColor(palette: List<Int>): Int = palette.maxByOrNull { luminance(it) } ?: 0xFFECEFF1.toInt()

    /** Warm mid/dark swatch is best for floors. */
    fun floorColor(palette: List<Int>): Int =
        palette.filter { luminance(it) < 190f }.maxByOrNull { luminance(it) } ?: (palette.minByOrNull { luminance(it) } ?: 0xFFD7B899.toInt())

    /** Most saturated swatch works best as a furniture accent. */
    fun accentColor(palette: List<Int>): Int {
        fun sat(c: Int): Float {
            val mx = maxOf(Color.red(c), Color.green(c), Color.blue(c))
            val mn = minOf(Color.red(c), Color.green(c), Color.blue(c))
            return if (mx == 0) 0f else (mx - mn) / mx.toFloat()
        }
        return palette.maxByOrNull { sat(it) * 100f + (255f - kotlin.math.abs(luminance(it) - 128f)) / 10f } ?: palette.firstOrNull() ?: 0xFF607D8B.toInt()
    }
}
