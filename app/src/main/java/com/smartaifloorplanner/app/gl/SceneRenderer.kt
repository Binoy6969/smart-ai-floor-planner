package com.smartaifloorplanner.app.gl

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import com.smartaifloorplanner.app.data.Lighting
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.bounds
import com.smartaifloorplanner.app.data.curvePoints
import com.smartaifloorplanner.app.data.usedFloorCount
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.tan

private class MeshBuilder {
    private var data = FloatArray(8192)
    private var count = 0

    private fun ensure(n: Int) {
        if (count + n > data.size) data = data.copyOf(maxOf(data.size * 2, count + n))
    }

    fun vertex(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, color: Int) {
        ensure(10)
        data[count++] = x
        data[count++] = y
        data[count++] = z
        data[count++] = nx
        data[count++] = ny
        data[count++] = nz
        data[count++] = ((color shr 16) and 0xff) / 255f
        data[count++] = ((color shr 8) and 0xff) / 255f
        data[count++] = (color and 0xff) / 255f
        data[count++] = 1f
    }

    fun quad(
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        cx: Float, cy: Float, cz: Float,
        dx: Float, dy: Float, dz: Float,
        nx: Float, ny: Float, nz: Float,
        color: Int
    ) {
        vertex(ax, ay, az, nx, ny, nz, color)
        vertex(bx, by, bz, nx, ny, nz, color)
        vertex(cx, cy, cz, nx, ny, nz, color)
        vertex(ax, ay, az, nx, ny, nz, color)
        vertex(cx, cy, cz, nx, ny, nz, color)
        vertex(dx, dy, dz, nx, ny, nz, color)
    }

    fun box(
        centerX: Float, y0: Float, centerZ: Float,
        w: Float, d: Float, h: Float,
        yawDeg: Float, color: Int
    ) {
        val a = Math.toRadians(yawDeg.toDouble())
        val c = cos(a).toFloat()
        val s = sin(a).toFloat()
        val hw = w / 2f
        val hd = d / 2f
        val y1 = y0 + h

        fun px(lx: Float, lz: Float) = centerX + lx * c - lz * s
        fun pz(lx: Float, lz: Float) = centerZ + lx * s + lz * c
        fun nx(lx: Float, lz: Float) = lx * c - lz * s
        fun nz(lx: Float, lz: Float) = lx * s + lz * c

        // top
        quad(
            px(-hw, -hd), y1, pz(-hw, -hd),
            px(-hw, hd), y1, pz(-hw, hd),
            px(hw, hd), y1, pz(hw, hd),
            px(hw, -hd), y1, pz(hw, -hd),
            0f, 1f, 0f, color
        )
        // suffix "fn" names: front (+z local)
        var nX = nx(0f, 1f); var nZ = nz(0f, 1f)
        quad(
            px(-hw, hd), y0, pz(-hw, hd),
            px(hw, hd), y0, pz(hw, hd),
            px(hw, hd), y1, pz(hw, hd),
            px(-hw, hd), y1, pz(-hw, hd),
            nX, 0f, nZ, color
        )
        // back (-z local)
        nX = nx(0f, -1f); nZ = nz(0f, -1f)
        quad(
            px(hw, -hd), y0, pz(hw, -hd),
            px(-hw, -hd), y0, pz(-hw, -hd),
            px(-hw, -hd), y1, pz(-hw, -hd),
            px(hw, -hd), y1, pz(hw, -hd),
            nX, 0f, nZ, color
        )
        // right (+x local)
        nX = nx(1f, 0f); nZ = nz(1f, 0f)
        quad(
            px(hw, hd), y0, pz(hw, hd),
            px(hw, -hd), y0, pz(hw, -hd),
            px(hw, -hd), y1, pz(hw, -hd),
            px(hw, hd), y1, pz(hw, hd),
            nX, 0f, nZ, color
        )
        // left (-x local)
        nX = nx(-1f, 0f); nZ = nz(-1f, 0f)
        quad(
            px(-hw, -hd), y0, pz(-hw, -hd),
            px(-hw, hd), y0, pz(-hw, hd),
            px(-hw, hd), y1, pz(-hw, hd),
            px(-hw, -hd), y1, pz(-hw, -hd),
            nX, 0f, nZ, color
        )
        // bottom (closed look from low angles)
        quad(
            px(-hw, hd), y0, pz(-hw, hd),
            px(-hw, -hd), y0, pz(-hw, -hd),
            px(hw, -hd), y0, pz(hw, -hd),
            px(hw, hd), y0, pz(hw, hd),
            0f, -1f, 0f, color
        )
    }

    fun toArray(): FloatArray = data.copyOf(count)
    fun floatCount(): Int = count
}

private fun shade(color: Int, factor: Float): Int {
    val a = (color ushr 24) and 0xFF
    val r = ((color shr 16) and 0xFF) * factor
    val g = ((color shr 8) and 0xFF) * factor
    val b = (color and 0xFF) * factor
    return (a shl 24) or (r.toInt().coerceIn(0, 255) shl 16) or (g.toInt().coerceIn(0, 255) shl 8) or b.toInt().coerceIn(0, 255)
}

private enum class RoofKind {
    GABLED, HIP, SHED, FLAT;

    companion object {
        fun of(id: String?): RoofKind = when (id?.trim()?.lowercase()) {
            "hip" -> HIP
            "shed" -> SHED
            "flat" -> FLAT
            else -> GABLED
        }
    }
}

class SceneRenderer : GLSurfaceView.Renderer {

    @Volatile private var pendingProject: Project? = null
    @Volatile private var currentProject: Project? = null
    @Volatile private var shotRequested = false
    @Volatile private var shotCallback: ((Bitmap?) -> Unit)? = null

    @Volatile var yaw = 35f
    @Volatile var pitch = 50f
    @Volatile var distance = 14f
    @Volatile var autoRotate = false

    private var targetX = 0f
    private var targetY = 0.8f
    private var targetZ = 0f

    private var program = 0
    private var aPos = 0
    private var aNorm = 0
    private var aColor = 0
    private var uMvp = 0
    private var uLight = 0
    private var uAmbient = 0
    private var uTint = 0

    private var vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder()).asFloatBuffer()
    private var vertexCount = 0

    private var viewW = 1
    private var viewH = 1

    private val proj = FloatArray(16)
    private val view = FloatArray(16)
    private val mvp = FloatArray(16)
    private var fittedKey: String? = null

    private val mainHandler = Handler(Looper.getMainLooper())

    private val vertexShader = """
        uniform mat4 uMvp;
        attribute vec3 aPos;
        attribute vec3 aNorm;
        attribute vec4 aColor;
        varying vec4 vColor;
        varying vec3 vNorm;
        void main() {
            gl_Position = uMvp * vec4(aPos, 1.0);
            vNorm = aNorm;
            vColor = aColor;
        }
    """.trimIndent()

    private val fragmentShader = """
        precision mediump float;
        uniform vec3 uLight;
        uniform float uAmbient;
        uniform vec3 uTint;
        varying vec4 vColor;
        varying vec3 vNorm;
        void main() {
            float d = max(dot(normalize(vNorm), normalize(uLight)), 0.0);
            float shade = uAmbient + (1.0 - uAmbient) * d;
            gl_FragColor = vec4(vColor.rgb * shade * uTint, 1.0);
        }
    """.trimIndent()

    fun update(project: Project) {
        if (currentProject == project) return
        pendingProject = project
    }

    fun orbit(dx: Float, dy: Float) {
        yaw -= dx * 0.30f
        pitch = (pitch + dy * 0.25f).coerceIn(12f, 86f)
    }

    fun zoom(factor: Float) {
        distance = (distance * factor).coerceIn(2.5f, 70f)
    }

    fun requestScreenshot(cb: (Bitmap?) -> Unit) {
        shotCallback = cb
        shotRequested = true
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.93f, 0.95f, 0.98f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        program = createProgram(vertexShader, fragmentShader)
        aPos = GLES20.glGetAttribLocation(program, "aPos")
        aNorm = GLES20.glGetAttribLocation(program, "aNorm")
        aColor = GLES20.glGetAttribLocation(program, "aColor")
        uMvp = GLES20.glGetUniformLocation(program, "uMvp")
        uLight = GLES20.glGetUniformLocation(program, "uLight")
        uAmbient = GLES20.glGetUniformLocation(program, "uAmbient")
        uTint = GLES20.glGetUniformLocation(program, "uTint")
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewW = max(1, width)
        viewH = max(1, height)
        GLES20.glViewport(0, 0, viewW, viewH)
    }

    override fun onDrawFrame(gl: GL10?) {
        pendingProject?.let {
            pendingProject = null
            currentProject = it
            val arr = buildMeshData(it)
            vertexCount = arr.size / 10
            vertexBuffer = ByteBuffer.allocateDirect(arr.size * 4).order(ByteOrder.nativeOrder())
                .asFloatBuffer().apply {
                    put(arr)
                    position(0)
                }
        }
        var lp = Lighting.byId(null)
        currentProject?.let { project ->
            lp = Lighting.byId(project.lighting)
            val b = project.bounds()
            val floors = project.usedFloorCount()
            val key = if (b == null) "empty" else "${b[0]},${b[1]},${b[2]},${b[3]},${floors},${project.wallHeight},${project.floorHeight},${project.roofEnabled},${project.roofType},${project.roofPitch},${project.roofOverhang},${project.roofColor}"
            if (key != fittedKey) {
                fittedKey = key
                if (b != null) {
                    targetX = (b[0] + b[2]) / 200f
                    targetZ = (b[1] + b[3]) / 200f
                    val roofPitchRad = Math.toRadians(project.roofPitch.coerceIn(10f, 60f).toDouble())
                    val shortSpanM = minOf(b[2] - b[0], b[3] - b[1]) / 100f
                    val roofExtra = if (project.roofEnabled) {
                        if (project.roofType == "flat") 0.3f else (shortSpanM / 2f * kotlin.math.tan(roofPitchRad) + 0.25f).toFloat()
                    } else 0f
                    val buildingH = project.wallHeight / 100f + (floors - 1) * project.floorHeight / 100f + roofExtra
                    targetY = max(1.0f, buildingH * 0.48f)
                    val span = max(b[2] - b[0], b[3] - b[1]) / 100f
                    val focus = max(span, buildingH * 1.25f)
                    distance = max(6f, focus * 1.85f)
                }
            }
        }

        if (autoRotate) yaw = (yaw + 0.55f) % 360f

        GLES20.glClearColor(lp.skyR, lp.skyG, lp.skyB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val yawRad = Math.toRadians(yaw.toDouble())
        val pitchRad = Math.toRadians(pitch.toDouble())
        val eyeX = targetX + distance * cos(pitchRad).toFloat() * sin(yawRad).toFloat()
        val eyeY = targetY + distance * sin(pitchRad).toFloat()
        val eyeZ = targetZ + distance * cos(pitchRad).toFloat() * cos(yawRad).toFloat()

        Matrix.setLookAtM(view, 0, eyeX, eyeY, eyeZ, targetX, targetY, targetZ, 0f, 1f, 0f)
        val aspect = viewW.toFloat() / viewH.toFloat()
        Matrix.perspectiveM(proj, 0, 45f, aspect, 0.1f, 250f)
        Matrix.multiplyMM(mvp, 0, proj, 0, view, 0)

        if (vertexCount > 0) {
            GLES20.glUseProgram(program)
            GLES20.glUniformMatrix4fv(uMvp, 1, false, mvp, 0)
            GLES20.glUniform3f(uLight, lp.lightX, lp.lightY, lp.lightZ)
            GLES20.glUniform1f(uAmbient, lp.ambient)
            GLES20.glUniform3f(uTint, lp.tintR, lp.tintG, lp.tintB)
            vertexBuffer.position(0)
            GLES20.glEnableVertexAttribArray(aPos)
            GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 40, vertexBuffer)
            vertexBuffer.position(3)
            GLES20.glEnableVertexAttribArray(aNorm)
            GLES20.glVertexAttribPointer(aNorm, 3, GLES20.GL_FLOAT, false, 40, vertexBuffer)
            vertexBuffer.position(6)
            GLES20.glEnableVertexAttribArray(aColor)
            GLES20.glVertexAttribPointer(aColor, 4, GLES20.GL_FLOAT, false, 40, vertexBuffer)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
            GLES20.glDisableVertexAttribArray(aPos)
            GLES20.glDisableVertexAttribArray(aNorm)
            GLES20.glDisableVertexAttribArray(aColor)
        }

        if (shotRequested) {
            shotRequested = false
            val cb = shotCallback
            shotCallback = null
            val bmp = readPixels()
            if (cb != null) mainHandler.post { cb(bmp) }
        }
    }

    private fun readPixels(): Bitmap? {
        if (viewW <= 0 || viewH <= 0) return null
        val buf = ByteBuffer.allocateDirect(viewW * viewH * 4).order(ByteOrder.nativeOrder())
        GLES20.glReadPixels(0, 0, viewW, viewH, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf)
        val bmp = Bitmap.createBitmap(viewW, viewH, Bitmap.Config.ARGB_8888)
        val row = ByteArray(viewW * 4)
        val pixels = IntArray(viewW)
        for (y in 0 until viewH) {
            buf.position((viewH - 1 - y) * viewW * 4)
            buf.get(row, 0, viewW * 4)
            for (x in 0 until viewW) {
                val r = row[x * 4].toInt() and 0xff
                val g = row[x * 4 + 1].toInt() and 0xff
                val b = row[x * 4 + 2].toInt() and 0xff
                pixels[x] = (0xff shl 24) or (r shl 16) or (g shl 8) or b
            }
            bmp.setPixels(pixels, 0, viewW, 0, y, viewW, 1)
        }
        return bmp
    }

    fun buildMeshData(project: Project, includeGround: Boolean = true): FloatArray {
        val mb = MeshBuilder()

        // ground
        if (includeGround) mb.quad(
            -30f, -0.02f, -30f,
            -30f, -0.02f, 30f,
            30f, -0.02f, 30f,
            30f, -0.02f, -30f,
            0f, 1f, 0f, 0xFFE3E7EC.toInt()
        )

        val wallH = max(0.5f, project.wallHeight / 100f)
        val t = max(0.05f, project.wallThickness / 100f)
        val floorH = max(1.5f, project.floorHeight / 100f)
        val floors = project.usedFloorCount()

        for (fl in 0 until floors) {
            val baseY = fl * floorH
            for (room in project.rooms) {
                if (room.floor != fl) continue
                val x0 = room.x / 100f
                val z0 = room.y / 100f
                val w = room.w / 100f
                val h = room.h / 100f
                val x1 = x0 + w
                val z1 = z0 + h

                // structural slab for upper floors
                if (fl > 0) {
                    mb.box(x0 + w / 2f, baseY - 0.14f, z0 + h / 2f, w, h, 0.14f, 0f, shade(room.floorColor, 0.86f))
                }

                // floor
                mb.quad(
                    x0, baseY + 0.005f, z0,
                    x0, baseY + 0.005f, z1,
                    x1, baseY + 0.005f, z1,
                    x1, baseY + 0.005f, z0,
                    0f, 1f, 0f, room.floorColor
                )

                // 4 walls, split around doors and windows so real openings are visible
                for (wall in 0..3) {
                    val horizontal = wall == 0 || wall == 2
                    val wallLen = if (horizontal) w else h
                    val fixed = when (wall) {
                        0 -> z0
                        1 -> x1
                        2 -> z1
                        else -> x0
                    }
                    val start = if (horizontal) x0 else z0
                    fun segment(from: Float, to: Float, yBottom: Float, yTop: Float) {
                        if (to - from <= 0.002f || yTop - yBottom <= 0.002f) return
                        val mid = start + (from + to) / 2f
                        if (horizontal) mb.box(mid, baseY + yBottom, fixed, to - from, t, yTop - yBottom, 0f, room.wallColor)
                        else mb.box(fixed, baseY + yBottom, mid, t, to - from, yTop - yBottom, 0f, room.wallColor)
                    }
                    val ops = project.openings
                        .filter { it.roomId == room.id && it.wall == wall }
                        .map { Triple(it.pos / 100f - it.width / 200f, it.width / 100f, it) }
                        .sortedBy { it.first }
                    var cursor = 0f
                    for ((opStartRaw, opW, o) in ops) {
                        val s = opStartRaw.coerceIn(0f, wallLen)
                        val e = (opStartRaw + opW).coerceIn(0f, wallLen)
                        segment(cursor, s, 0f, wallH)
                        val sill = (o.sill / 100f).coerceIn(0f, wallH)
                        val top = (sill + o.height / 100f).coerceIn(0f, wallH)
                        segment(s, e, 0f, sill)
                        segment(s, e, top, wallH)
                        // window glass / sliding door leaf hint
                        val mid = start + (s + e) / 2f
                        if (o.kind == "window") {
                            val glassH = max(0.05f, top - sill)
                            val midY = baseY + sill + glassH / 2f
                            if (horizontal) mb.box(mid, midY - glassH / 2f, fixed, e - s, 0.04f, glassH, 0f, o.color)
                            else mb.box(fixed, midY - glassH / 2f, mid, 0.04f, e - s, glassH, 0f, o.color)
                        } else if (o.kind == "sliding") {
                            val dh = max(0.05f, top)
                            if (horizontal) mb.box(mid, baseY, fixed, e - s, 0.05f, dh, 0f, o.color)
                            else mb.box(fixed, baseY, mid, 0.05f, e - s, dh, 0f, o.color)
                        }
                        cursor = max(cursor, e)
                    }
                    segment(cursor, wallLen, 0f, wallH)
                }
            }
        }

        // CAD partition walls (curved walls are built from short straight segments)
        for (p in project.partitions) {
            val baseY = p.floor * floorH
            val thickM = max(0.04f, p.thickness / 100f)
            val heightM = max(0.3f, p.height / 100f)
            if (abs(p.bulge) < 0.01f) {
                val dx = p.x2 - p.x1
                val dy = p.y2 - p.y1
                val lenCm = kotlin.math.hypot(dx.toDouble(), dy.toDouble())
                if (lenCm < 1.0) continue
                val yaw = Math.toDegrees(Math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
                mb.box(
                    (p.x1 + p.x2) / 200f, baseY, (p.y1 + p.y2) / 200f,
                    lenCm.toFloat() / 100f, thickM, heightM, yaw, p.color
                )
            } else {
                val pts = p.curvePoints(12)
                var i = 2
                var segIdx = 0
                while (i + 1 < pts.size) {
                    val xa = pts[i - 2]; val ya = pts[i - 1]; val xb = pts[i]; val yb = pts[i + 1]
                    val dx = xb - xa; val dy = yb - ya
                    val seg = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                    if (seg >= 0.5f) {
                        val cx = (xa + xb) / 200f
                        val cz = (ya + yb) / 200f
                        val yaw = Math.toDegrees(Math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        val c = if (segIdx % 2 == 0) p.color else shade(p.color, 0.94f)
                        mb.box(cx, baseY, cz, seg / 100f + 0.014f, thickM, heightM, yaw, c)
                    }
                    segIdx++
                    i += 2
                }
            }
        }

        // furniture & staircases
        for (item in project.items) {
            val baseY = item.floor * floorH
            val cx = item.x / 100f
            val cz = item.y / 100f
            val w = item.w / 100f
            val d = item.d / 100f
            val h = max(0.02f, item.h / 100f)
            if (item.catalogId == "stairs" || item.catalogId == "stairs_small") {
                val steps = if (item.catalogId == "stairs") 10 else 7
                val stepD = d / steps
                val rad = Math.toRadians(item.rotation.toDouble())
                val cosR = cos(rad).toFloat()
                val sinR = sin(rad).toFloat()
                for (i in 0 until steps) {
                    val lz = -d / 2f + (i + 0.5f) * stepD
                    val stepCx = cx - lz * sinR
                    val stepCz = cz + lz * cosR
                    val stepH = h * (i + 1) / steps
                    val c = if (i % 2 == 0) item.color else shade(item.color, 0.88f)
                    mb.box(stepCx, baseY, stepCz, w, stepD * 1.04f, stepH, item.rotation, c)
                }
            } else if (item.catalogId == "stairs_spiral") {
                val steps = 12
                val radius = minOf(w, d) / 2f
                val rad0 = Math.toRadians(item.rotation.toDouble())
                val cosR = cos(rad0).toFloat()
                val sinR = sin(rad0).toFloat()
                mb.box(cx, baseY, cz, 0.12f, 0.12f, h, item.rotation, 0xFF607D8B.toInt())
                for (i in 0 until steps) {
                    val b = i * (2.0 * Math.PI / steps)
                    val lx = Math.cos(b).toFloat() * radius * 0.46f
                    val lz = Math.sin(b).toFloat() * radius * 0.46f
                    val wx = cx + lx * cosR - lz * sinR
                    val wz = cz + lx * sinR + lz * cosR
                    val stepH = h * (i + 1) / steps
                    val yaw = item.rotation + Math.toDegrees(b).toFloat()
                    val c = if (i % 2 == 0) item.color else shade(item.color, 0.88f)
                    mb.box(wx, baseY, wz, radius * 0.95f, radius * 0.34f, max(0.05f, stepH * 0.5f), yaw, c)
                }
            } else if (item.catalogId == "gazebo" || item.catalogId == "pergola" || item.catalogId == "rooftop_pergola") {
                // four posts + top slab / pitched cap built from simple boxes
                val rad0 = Math.toRadians(item.rotation.toDouble())
                val cosR = cos(rad0).toFloat()
                val sinR = sin(rad0).toFloat()
                val post = max(0.12f, minOf(w, d) * 0.06f)
                for (sx in listOf(-1f, 1f)) for (sz in listOf(-1f, 1f)) {
                    val lx = sx * (w / 2f - post * 0.9f)
                    val lz = sz * (d / 2f - post * 0.9f)
                    val px = cx + lx * cosR - lz * sinR
                    val pz = cz + lx * sinR + lz * cosR
                    mb.box(px, baseY, pz, post, post, h, item.rotation, shade(item.color, 0.82f))
                }
                if (item.catalogId == "gazebo") {
                    val eave = baseY + h - 0.2f
                    val ridge = baseY + h
                    val topW = w + 0.12f
                    val topD = d + 0.12f
                    val apexTop = Math.toDegrees(Math.atan2((ridge - eave).toDouble(), (minOf(topW, topD) / 2f).toDouble())).toFloat()
                    val py = ridge
                    mb.box(cx, eave, cz, topW, topD, max(0.08f, ridge - eave), item.rotation, item.color)
                    // small pyramidal cap
                    val rad = Math.toRadians(item.rotation.toDouble())
                    val c2 = cos(rad).toFloat(); val s2 = sin(rad).toFloat()
                    fun wx(lx: Float, lz: Float) = cx + lx * c2 - lz * s2
                    fun wz(lx: Float, lz: Float) = cz + lx * s2 + lz * c2
                    val hw = topW / 2f; val hd = topD / 2f
                    val capH = minOf(topW, topD) * 0.24f
                    val corners = listOf(-hw to -hd, hw to -hd, hw to hd, -hw to hd)
                    for (k in 0..3) {
                        val (ax, az) = corners[k]
                        val (bx, bz) = corners[(k + 1) % 4]
                        mb.quad(
                            wx(ax, az), py, wz(ax, az),
                            wx(bx, bz), py, wz(bx, bz),
                            cx, py + capH, cz,
                            cx, py + capH, cz,
                            0f, 1f, 0f, shade(item.color, 0.9f)
                        )
                    }
                } else {
                    // pergola: parallel rafters over the top slab
                    mb.box(cx, baseY + h - 0.12f, cz, w + 0.1f, d + 0.1f, 0.1f, item.rotation, item.color)
                    val n = 5
                    for (k in 0 until n) {
                        val lz = -d / 2f + (k + 0.5f) * d / n
                        val px = cx - lz * sinR
                        val pz = cz + lz * cosR
                        mb.box(px, baseY + h - 0.02f, pz, w + 0.16f, 0.09f, 0.08f, item.rotation, shade(item.color, 0.84f))
                    }
                }
            } else if (item.catalogId == "solar_panel") {
                // low mounting frame + dark PV panel with a silver grid cross
                val panelH = max(0.06f, h * 0.14f)
                mb.box(cx, baseY, cz, w, d, 0.12f, item.rotation, shade(0xFF90A4AE.toInt(), 0.92f))
                mb.box(cx, baseY + 0.12f, cz, w * 0.94f, d * 0.9f, panelH, item.rotation, item.color)
                mb.box(cx, baseY + 0.12f + panelH, cz, w * 0.94f, 0.03f, 0.012f, item.rotation, 0xFFCFD8DC.toInt())
                mb.box(cx, baseY + 0.12f + panelH, cz, 0.03f, d * 0.9f, 0.012f, item.rotation, 0xFFCFD8DC.toInt())
            } else if (item.catalogId == "water_tank") {
                // tank body with a stepped lid and base plinth
                val r = minOf(w, d)
                val bodyH = h * 0.86f
                mb.box(cx, baseY, cz, r * 0.98f, r * 0.98f, h * 0.08f, item.rotation, shade(item.color, 0.78f))
                mb.box(cx, baseY + h * 0.08f, cz, r * 0.9f, r * 0.9f, bodyH - h * 0.08f, item.rotation, item.color)
                mb.box(cx, baseY + bodyH, cz, r * 0.72f, r * 0.72f, h - bodyH, item.rotation, shade(item.color, 0.88f))
            } else if (item.catalogId == "skylight") {
                // metal curb with a raised glazed cap
                val curbH = max(0.05f, h * 0.4f)
                mb.box(cx, baseY, cz, w, d, curbH, item.rotation, shade(0xFF90A4AE.toInt(), 0.9f))
                mb.box(cx, baseY + curbH, cz, w * 0.86f, d * 0.86f, max(0.04f, h - curbH), item.rotation, item.color)
            } else if (item.catalogId == "fountain") {
                mb.box(cx, baseY, cz, w * 0.92f, d * 0.92f, h * 0.22f, item.rotation, item.color)
                mb.box(cx, baseY + h * 0.22f, cz, w * 0.16f, d * 0.16f, h * 0.5f, item.rotation, shade(item.color, 0.86f))
                mb.box(cx, baseY + h * 0.68f, cz, w * 0.62f, d * 0.62f, h * 0.1f, item.rotation, shade(item.color, 0.94f))
                mb.box(cx, baseY + h * 0.78f, cz, w * 0.12f, d * 0.12f, h * 0.2f, item.rotation, shade(0xFF4FC3F7.toInt(), 0.95f))
            } else {
                val y0 = baseY + when (item.catalogId) {
                    "painting", "mirror" -> 1.05f
                    "tv" -> 0.55f
                    "pendant_lamp" -> 2.0f
                    "table_lamp" -> 0.2f
                    else -> 0f
                }
                mb.box(cx, y0, cz, w, d, h, item.rotation, item.color)
            }
        }

        // optional roof over the top floor (gabled / hip / shed / flat)
        if (project.roofEnabled) {
            val b = project.bounds()
            if (b != null) {
                val ext = project.roofOverhang.coerceIn(0f, 150f) / 100f
                val x0 = b[0] / 100f - ext
                val z0 = b[1] / 100f - ext
                val x1 = b[2] / 100f + ext
                val z1 = b[3] / 100f + ext
                val eaveY = (floors - 1) * floorH + wallH + 0.06f
                val roofColor = project.roofColor
                val gableColor = shade(project.rooms.lastOrNull { it.floor == floors - 1 }?.wallColor ?: (project.rooms.lastOrNull()?.wallColor ?: 0xFFECEFF1.toInt()), 0.92f)
                val spanX = x1 - x0
                val spanZ = z1 - z0
                val cx = (x0 + x1) / 2f
                val cz = (z0 + z1) / 2f
                val pitchRad = Math.toRadians(project.roofPitch.coerceIn(10f, 60f).toDouble())
                val tanP = kotlin.math.tan(pitchRad).toFloat().coerceIn(0.15f, 2.2f)
                // short ridge-line helper values
                fun unitNormal(ax: Float, ay: Float, az: Float): FloatArray {
                    val l = kotlin.math.sqrt((ax * ax + ay * ay + az * az).toDouble()).toFloat().coerceAtLeast(0.0001f)
                    return floatArrayOf(ax / l, ay / l, az / l)
                }
                when (RoofKind.of(project.roofType)) {
                    RoofKind.FLAT -> {
                        mb.box(cx, eaveY, cz, spanX, spanZ, 0.16f, 0f, roofColor)
                        val ph = 0.14f
                        val pt = 0.12f
                        mb.box(cx, eaveY + 0.16f, z0 + pt / 2f, spanX, pt, ph, 0f, shade(roofColor, 0.86f))
                        mb.box(cx, eaveY + 0.16f, z1 - pt / 2f, spanX, pt, ph, 0f, shade(roofColor, 0.86f))
                        mb.box(x0 + pt / 2f, eaveY + 0.16f, cz, pt, spanZ, ph, 0f, shade(roofColor, 0.86f))
                        mb.box(x1 - pt / 2f, eaveY + 0.16f, cz, pt, spanZ, ph, 0f, shade(roofColor, 0.86f))
                    }
                    RoofKind.SHED -> {
                        val rise = spanZ * tanP
                        val highY = eaveY + rise
                        // top slope rising toward +z
                        val nTop = unitNormal(0f, spanZ, -rise)
                        mb.quad(
                            x0, eaveY, z0, x1, eaveY, z0, x1, highY, z1, x0, highY, z1,
                            nTop[0], nTop[1], nTop[2], roofColor
                        )
                        val nBottom = unitNormal(0f, -spanZ, rise)
                        mb.quad(
                            x0, eaveY - 0.04f, z0, x1, eaveY - 0.04f, z0, x1, highY - 0.04f, z1, x0, highY - 0.04f, z1,
                            nBottom[0], nBottom[1], nBottom[2], shade(roofColor, 0.8f)
                        )
                        // side triangles (gable walls)
                        mb.quad(x0, eaveY, z0, x0, eaveY, z1, x0, highY, z1, x0, highY, z1, -1f, 0f, 0f, gableColor)
                        mb.quad(x1, eaveY, z1, x1, eaveY, z0, x1, highY, z1, x1, highY, z1, 1f, 0f, 0f, gableColor)
                        mb.box(cx, eaveY + rise - 0.06f, z1, spanX, 0.14f, 0.12f, 0f, shade(roofColor, 0.82f))
                    }
                    RoofKind.HIP -> {
                        val halfMin = minOf(spanX, spanZ) / 2f
                        val hipH = halfMin * tanP
                        val ridgeY = eaveY + hipH
                        val inv = 1f / kotlin.math.hypot(1.0, (hipH / halfMin).toDouble()).toFloat()
                        val nSlope = (hipH / halfMin) * inv
                        if (spanX >= spanZ) {
                            val rh = max(0f, (spanX - spanZ) / 2f)
                            // front (+z) & back (-z) trapezoids
                            mb.quad(x0, eaveY, z1, x1, eaveY, z1, cx + rh, ridgeY, cz, cx - rh, ridgeY, cz, 0f, inv, nSlope, roofColor)
                            mb.quad(x1, eaveY, z0, x0, eaveY, z0, cx - rh, ridgeY, cz, cx + rh, ridgeY, cz, 0f, inv, -nSlope, shade(roofColor, 0.92f))
                            // hip ends (triangles)
                            mb.quad(x0, eaveY, z0, x0, eaveY, z1, cx - rh, ridgeY, cz, cx - rh, ridgeY, cz, -nSlope, inv, 0f, shade(roofColor, 0.96f))
                            mb.quad(x1, eaveY, z1, x1, eaveY, z0, cx + rh, ridgeY, cz, cx + rh, ridgeY, cz, nSlope, inv, 0f, shade(roofColor, 0.88f))
                            mb.box(cx, ridgeY - 0.04f, cz, rh * 2f + 0.1f, 0.13f, 0.1f, 0f, shade(roofColor, 0.8f))
                        } else {
                            val rh = max(0f, (spanZ - spanX) / 2f)
                            mb.quad(x1, eaveY, z0, x1, eaveY, z1, cx, ridgeY, cz + rh, cx, ridgeY, cz - rh, nSlope, inv, 0f, roofColor)
                            mb.quad(x0, eaveY, z1, x0, eaveY, z0, cx, ridgeY, cz - rh, cx, ridgeY, cz + rh, -nSlope, inv, 0f, shade(roofColor, 0.92f))
                            mb.quad(x1, eaveY, z1, x0, eaveY, z1, cx, ridgeY, cz + rh, cx, ridgeY, cz + rh, 0f, inv, nSlope, shade(roofColor, 0.96f))
                            mb.quad(x0, eaveY, z0, x1, eaveY, z0, cx, ridgeY, cz - rh, cx, ridgeY, cz - rh, 0f, inv, -nSlope, shade(roofColor, 0.88f))
                            mb.box(cx, ridgeY - 0.04f, cz, 0.13f, rh * 2f + 0.1f, 0.1f, 0f, shade(roofColor, 0.8f))
                        }
                    }
                    else -> { // GABLED
                        val ridgeH = minOf(spanX, spanZ) / 2f * tanP
                        val ridgeY = eaveY + ridgeH
                        if (spanX >= spanZ) {
                            val inv = 1f / kotlin.math.hypot(1.0, (ridgeH / (spanZ / 2f)).toDouble()).toFloat()
                            val nz = (ridgeH / (spanZ / 2f)) * inv
                            mb.quad(x0, eaveY, z1, x1, eaveY, z1, x1, ridgeY, cz, x0, ridgeY, cz, 0f, inv, nz, roofColor)
                            mb.quad(x1, eaveY, z0, x0, eaveY, z0, x0, ridgeY, cz, x1, ridgeY, cz, 0f, inv, -nz, shade(roofColor, 0.94f))
                            mb.quad(x0, eaveY, z0, x0, eaveY, z1, x0, ridgeY, cz, x0, eaveY, z0, -1f, 0f, 0f, gableColor)
                            mb.quad(x1, eaveY, z1, x1, eaveY, z0, x1, ridgeY, cz, x1, eaveY, z1, 1f, 0f, 0f, gableColor)
                            mb.box(cx, ridgeY - 0.04f, cz, spanX + 0.06f, 0.14f, 0.1f, 0f, shade(roofColor, 0.82f))
                        } else {
                            val inv = 1f / kotlin.math.hypot(1.0, (ridgeH / (spanX / 2f)).toDouble()).toFloat()
                            val nx = (ridgeH / (spanX / 2f)) * inv
                            mb.quad(x1, eaveY, z0, x1, eaveY, z1, cx, ridgeY, z1, cx, ridgeY, z0, nx, inv, 0f, roofColor)
                            mb.quad(x0, eaveY, z1, x0, eaveY, z0, cx, ridgeY, z0, cx, ridgeY, z1, -nx, inv, 0f, shade(roofColor, 0.94f))
                            mb.quad(x0, eaveY, z0, x1, eaveY, z0, cx, ridgeY, z0, x0, eaveY, z0, 0f, 0f, -1f, gableColor)
                            mb.quad(x1, eaveY, z1, x0, eaveY, z1, cx, ridgeY, z1, x1, eaveY, z1, 0f, 0f, 1f, gableColor)
                            mb.box(cx, ridgeY - 0.04f, cz, 0.14f, spanZ + 0.06f, 0.1f, 0f, shade(roofColor, 0.82f))
                        }
                    }
                }
            }
        }

        return mb.toArray()
    }

    private fun createProgram(vs: String, fs: String): Int {
        val v = compile(GLES20.GL_VERTEX_SHADER, vs)
        val f = compile(GLES20.GL_FRAGMENT_SHADER, fs)
        val p = GLES20.glCreateProgram()
        GLES20.glAttachShader(p, v)
        GLES20.glAttachShader(p, f)
        GLES20.glLinkProgram(p)
        val status = IntArray(1)
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(p)
            GLES20.glDeleteProgram(p)
            throw RuntimeException("Program link failed: $log")
        }
        return p
    }

    private fun compile(type: Int, src: String): Int {
        val sh = GLES20.glCreateShader(type)
        GLES20.glShaderSource(sh, src)
        GLES20.glCompileShader(sh)
        val status = IntArray(1)
        GLES20.glGetShaderiv(sh, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES20.glGetShaderInfoLog(sh)
            GLES20.glDeleteShader(sh)
            throw RuntimeException("Shader compile failed: $log")
        }
        return sh
    }
}

class SceneView(context: Context) : GLSurfaceView(context) {
    val renderer = SceneRenderer()

    private var lastX = 0f
    private var lastY = 0f
    private var downX = 0f
    private var downY = 0f
    private var downDist = 0f
    private var pinching = false

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
        renderMode = RENDERMODE_WHEN_DIRTY
        preserveEGLContextOnPause = true
    }

    private fun pointerDist(e: MotionEvent): Float {
        if (e.pointerCount < 2) return 0f
        val dx = e.getX(0) - e.getX(1)
        val dy = e.getY(0) - e.getY(1)
        return hypot(dx, dy)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
                downX = event.x
                downY = event.y
                pinching = false
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 2) {
                    downDist = pointerDist(event)
                    pinching = true
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val d = pointerDist(event)
                    if (downDist > 0f && d > 0f) {
                        renderer.zoom(downDist / d)
                        downDist = d
                    }
                } else if (!pinching) {
                    val dx = event.x - lastX
                    val dy = event.y - lastY
                    renderer.orbit(dx, dy)
                    lastX = event.x
                    lastY = event.y
                    requestRender()
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                pinching = false
                if (event.pointerCount >= 1) {
                    lastX = event.getX(0)
                    lastY = event.getY(0)
                }
            }
            MotionEvent.ACTION_UP -> {
                if (!pinching && hypot((event.x - downX).toDouble(), (event.y - downY).toDouble()) < 12.0) {
                    performClick()
                }
            }
        }
        requestRender()
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
