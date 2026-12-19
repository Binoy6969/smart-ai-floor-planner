package com.smartaifloorplanner.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import kotlin.math.max
import kotlin.math.min

/**
 * Animated GIF helper built on the pure-Kotlin GifEncoder (GIF89a, LZW, looping).
 * Frames are scaled down to [maxSize] so the file stays small.
 */
object AnimatedGif {

    fun encode(frames: List<Bitmap>, delayMs: Int = 90, maxSize: Int = 480): ByteArray {
        if (frames.isEmpty()) return ByteArray(0)
        val scaled = frames.map { scaleToMax(it, maxSize) }
        val w = scaled[0].width
        val h = scaled[0].height
        if (w <= 0 || h <= 0) return ByteArray(0)
        val argbFrames: Array<IntArray> = scaled.map { b ->
            val pixels = IntArray(w * h)
            b.getPixels(pixels, 0, w, 0, 0, w, h)
            pixels
        }.toTypedArray()
        val delayCs = ((delayMs + 9) / 10).coerceAtLeast(1)
        return GifEncoder.encode(w, h, argbFrames, delayCs)
    }

    /**
     * Rotates a bitmap by [deg] degrees around its centre inside a square canvas
     * sized to the diagonal, so no corner is clipped and every frame has the same size.
     */
    fun rotate(bmp: Bitmap, deg: Float): Bitmap {
        val side = kotlin.math.ceil(kotlin.math.hypot(bmp.width.toDouble(), bmp.height.toDouble())).toInt()
        val dest = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val c = Canvas(dest)
        c.drawColor(0xFFFFFFFF.toInt())
        val m = Matrix()
        m.setTranslate(-bmp.width / 2f, -bmp.height / 2f)
        m.postRotate(deg)
        m.postTranslate(side / 2f, side / 2f)
        c.drawBitmap(bmp, m, null)
        return dest
    }

    /** Frame sequence for a turntable animation of the given floor plan. */
    fun planFrames(project: Project, unit: LengthUnit, floor: Int? = null, turns: Int = 4): List<Bitmap> {
        val base = Exporter.planBitmap(project, unit, floor)
        val frames = mutableListOf<Bitmap>()
        for (k in 0 until turns) {
            val deg = 360f * k / turns
            frames.add(rotate(base, deg))
        }
        return frames
    }

    private fun scaleToMax(bmp: Bitmap, maxSize: Int): Bitmap {
        val w = bmp.width
        val h = bmp.height
        if (w <= 0 || h <= 0) return bmp
        val scale = min(maxSize.toFloat() / w, maxSize.toFloat() / h)
        val s = if (scale >= 1f) 1f else scale
        val nw = max(1, (w * s).toInt())
        val nh = max(1, (h * s).toInt())
        if (nw == w && nh == h) return bmp
        val dest = Bitmap.createBitmap(nw, nh, Bitmap.Config.ARGB_8888)
        val c = Canvas(dest)
        c.save()
        c.scale(nw / w.toFloat(), nh / h.toFloat())
        c.drawBitmap(bmp, 0f, 0f, null)
        c.restore()
        return dest
    }
}
