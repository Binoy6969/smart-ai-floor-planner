package com.smartaifloorplanner.app.data

import com.smartaifloorplanner.app.gl.SceneRenderer
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Original glTF 2.0 (binary .glb) exporter.
 * Reuses the 3D scene mesh geometry (positions, normals, vertex colours).
 * The ground plane is excluded so the building geometry is the model.
 */
object GlbExporter {

    fun build(project: Project, includeGround: Boolean = false): ByteArray {
        val floats = SceneRenderer().buildMeshData(project, includeGround)
        val count = floats.size / 10
        if (count <= 0) throw IllegalArgumentException("No 3D geometry for this project")

        // ---- binary buffer: per vertex 10 floats (pos 3, normal 3, color 4) ----
        val bin = ByteBuffer.allocate(count * 40).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until count) {
            for (j in 0 until 10) {
                bin.putFloat(floats[i * 10 + j])
            }
        }
        val binBytes = bin.array()

        // ---- JSON ----
        // real position bounds (required for the POSITION accessor)
        var minPx = Float.MAX_VALUE; var minPy = Float.MAX_VALUE; var minPz = Float.MAX_VALUE
        var maxPx = -Float.MAX_VALUE; var maxPy = -Float.MAX_VALUE; var maxPz = -Float.MAX_VALUE
        for (i in 0 until count) {
            val x = floats[i * 10]
            val y = floats[i * 10 + 1]
            val z = floats[i * 10 + 2]
            if (x < minPx) minPx = x; if (x > maxPx) maxPx = x
            if (y < minPy) minPy = y; if (y > maxPy) maxPy = y
            if (z < minPz) minPz = z; if (z > maxPz) maxPz = z
        }
        val posAcc = JSONObject()
        posAcc.put("bufferView", 0)
        posAcc.put("componentType", 5126)
        posAcc.put("count", count)
        posAcc.put("type", "VEC3")
        posAcc.put("min", JSONArray().put(minPx.toDouble()).put(minPy.toDouble()).put(minPz.toDouble()))
        posAcc.put("max", JSONArray().put(maxPx.toDouble()).put(maxPy.toDouble()).put(maxPz.toDouble()))
        posAcc.put("byteOffset", 0)
        val normAcc = JSONObject()
        normAcc.put("bufferView", 0)
        normAcc.put("componentType", 5126)
        normAcc.put("count", count)
        normAcc.put("type", "VEC3")
        normAcc.put("byteOffset", 12)
        val colorAcc = JSONObject()
        colorAcc.put("bufferView", 0)
        colorAcc.put("componentType", 5126)
        colorAcc.put("count", count)
        colorAcc.put("type", "VEC4")
        colorAcc.put("byteOffset", 24)

        val prim = JSONObject()
        val attrs = JSONObject()
        attrs.put("POSITION", 0)
        attrs.put("NORMAL", 1)
        attrs.put("COLOR_0", 2)
        prim.put("attributes", attrs)
        prim.put("material", 0)

        val mat = JSONObject()
        val pbr = JSONObject()
        val base = JSONArray()
        base.put(1.0); base.put(1.0); base.put(1.0); base.put(1.0)
        pbr.put("baseColorFactor", base)
        pbr.put("metallicFactor", 0.0)
        pbr.put("roughnessFactor", 0.9)
        mat.put("pbrMetallicRoughness", pbr)

        val mesh = JSONObject()
        val prims = JSONArray()
        prims.put(prim)
        mesh.put("primitives", prims)

        val node = JSONObject()
        node.put("mesh", 0)

        val scene = JSONObject()
        val sceneNodes = JSONArray()
        sceneNodes.put(0)
        scene.put("nodes", sceneNodes)

        val root = JSONObject()
        root.put("asset", JSONObject().put("version", "2.0").put("generator", "Chettriz Smart AI Floor Planner"))
        root.put("scene", 0)
        root.put("scenes", JSONArray().put(scene))
        root.put("nodes", JSONArray().put(node))
        root.put("meshes", JSONArray().put(mesh))
        root.put("materials", JSONArray().put(mat))
        root.put("buffers", JSONArray().put(JSONObject().put("byteLength", binBytes.size)))
        val bufferViews = JSONArray()
        val bv = JSONObject()
        bv.put("buffer", 0)
        bv.put("byteOffset", 0)
        bv.put("byteLength", binBytes.size)
        bv.put("byteStride", 40)
        bufferViews.put(bv)
        root.put("bufferViews", bufferViews)
        val accessors = JSONArray()
        accessors.put(posAcc)
        accessors.put(normAcc)
        accessors.put(colorAcc)
        root.put("accessors", accessors)

        val json = root.toString().toByteArray()

        // chunk data sizes (JSON chunk padded to a multiple of 4)
        val jsonPaddedSize = ((json.size + 3) / 4) * 4
        val totalLen = 12 + (8 + jsonPaddedSize) + (8 + binBytes.size)

        // assemble the GLB
        val out = ByteArray(totalLen)
        var off = 0
        fun putBytes(bs: ByteArray) {
            System.arraycopy(bs, 0, out, off, bs.size)
            off += bs.size
        }
        fun putInt(v: Int) {
            out[off++] = (v and 0xFF).toByte()
            out[off++] = ((v shr 8) and 0xFF).toByte()
            out[off++] = ((v shr 16) and 0xFF).toByte()
            out[off++] = ((v shr 24) and 0xFF).toByte()
        }
        // GLB header: magic(4) + version(1) + reserved(3) + totalLength(4) = 12 bytes
        putBytes("glTF".toByteArray())
        out[off++] = 2.toByte()
        out[off++] = 0.toByte()
        out[off++] = 0.toByte()
        out[off++] = 0.toByte()
        putInt(totalLen)
        // JSON chunk header
        putInt(jsonPaddedSize)
        putBytes("JSON".toByteArray())
        putBytes(json)
        while (off < 12 + 8 + jsonPaddedSize) {
            out[off++] = ' '.code.toByte()
        }
        // BIN chunk header (chunk type is 4 bytes: 'B','I','N',0)
        putInt(binBytes.size)
        putBytes(byteArrayOf('B'.code.toByte(), 'I'.code.toByte(), 'N'.code.toByte(), 0))
        putBytes(binBytes)
        return out
    }
}
