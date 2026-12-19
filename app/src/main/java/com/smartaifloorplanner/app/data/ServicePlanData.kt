package com.smartaifloorplanner.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Persistent, editable service-plan data. Each point/fixture, run and circuit is stored
 * in the project JSON so the user can edit engineering details, not just regenerate a picture.
 */
data class ServiceFixture(
    val id: String = UUID.randomUUID().toString(),
    val symbol: String = "L",
    val label: String = "",
    val x: Float = 0f,
    val y: Float = 0f,
    val loadW: Int = 0,
    val circuit: String = "",
    val qty: Int = 1,
    val spec: String = "",
    val room: String = ""
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("symbol", symbol).put("label", label)
        .put("x", x.toDouble()).put("y", y.toDouble())
        .put("loadW", loadW).put("circuit", circuit).put("qty", qty)
        .put("spec", spec).put("room", room)

    companion object {
        fun fromJson(o: JSONObject) = ServiceFixture(
            id = o.optString("id", UUID.randomUUID().toString()),
            symbol = o.optString("symbol", "L"),
            label = o.optString("label", ""),
            x = o.optDouble("x", 0.0).toFloat(),
            y = o.optDouble("y", 0.0).toFloat(),
            loadW = o.optInt("loadW", 0),
            circuit = o.optString("circuit", ""),
            qty = o.optInt("qty", 1).coerceAtLeast(1),
            spec = o.optString("spec", ""),
            room = o.optString("room", "")
        )
    }
}

/** A cable / pipe / drain run between two plan points. */
data class ServiceRun(
    val id: String = UUID.randomUUID().toString(),
    val x1: Float = 0f,
    val y1: Float = 0f,
    val x2: Float = 0f,
    val y2: Float = 0f,
    val kind: String = "supply",
    val size: String = ""
) {
    val lengthCm: Float get() = kotlin.math.hypot((x2 - x1).toDouble(), (y2 - y1).toDouble()).toFloat()

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("x1", x1.toDouble()).put("y1", y1.toDouble())
        .put("x2", x2.toDouble()).put("y2", y2.toDouble())
        .put("kind", kind).put("size", size)

    companion object {
        fun fromJson(o: JSONObject) = ServiceRun(
            id = o.optString("id", UUID.randomUUID().toString()),
            x1 = o.optDouble("x1", 0.0).toFloat(),
            y1 = o.optDouble("y1", 0.0).toFloat(),
            x2 = o.optDouble("x2", 0.0).toFloat(),
            y2 = o.optDouble("y2", 0.0).toFloat(),
            kind = o.optString("kind", "supply"),
            size = o.optString("size", "")
        )
    }
}

/** One row of the electrical / lighting circuit schedule. */
data class ServiceCircuit(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "C1",
    val area: String = "",
    val points: Int = 0,
    val loadW: Int = 0,
    val diversity: Float = 1f,
    val cable: String = "1.5 mm²",
    val breaker: String = "6 A",
    val notes: String = ""
) {
    val demandW: Int get() = (loadW * diversity.coerceIn(0f, 1f)).toInt()

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("name", name).put("area", area)
        .put("points", points).put("loadW", loadW)
        .put("diversity", diversity.toDouble())
        .put("cable", cable).put("breaker", breaker).put("notes", notes)

    companion object {
        fun fromJson(o: JSONObject) = ServiceCircuit(
            id = o.optString("id", UUID.randomUUID().toString()),
            name = o.optString("name", "C1"),
            area = o.optString("area", ""),
            points = o.optInt("points", 0),
            loadW = o.optInt("loadW", 0),
            diversity = o.optDouble("diversity", 1.0).toFloat().coerceIn(0f, 1f),
            cable = o.optString("cable", "1.5 mm²"),
            breaker = o.optString("breaker", "6 A"),
            notes = o.optString("notes", "")
        )
    }
}

/** Persisted per-floor service plan (electrical / plumbing / lighting). */
data class ServicePlanData(
    val id: String = UUID.randomUUID().toString(),
    val kind: String = "electrical",
    val floor: Int = 0,
    val name: String = "Service plan",
    val fixtures: List<ServiceFixture> = emptyList(),
    val runs: List<ServiceRun> = emptyList(),
    val circuits: List<ServiceCircuit> = emptyList(),
    val notes: List<String> = emptyList(),
    /** Signature of the room/opening layout used when this plan was generated; used to flag stale plans. */
    val sourceHash: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val connectedLoadW: Int get() = fixtures.sumOf { it.loadW * it.qty }
    val demandLoadW: Int get() = circuits.sumOf { it.demandW }.let { if (it > 0) it else connectedLoadW }
    val fixtureCount: Int get() = fixtures.sumOf { it.qty }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("kind", kind).put("floor", floor).put("name", name)
        .put("fixtures", JSONArray().apply { fixtures.forEach { put(it.toJson()) } })
        .put("runs", JSONArray().apply { runs.forEach { put(it.toJson()) } })
        .put("circuits", JSONArray().apply { circuits.forEach { put(it.toJson()) } })
        .put("notes", JSONArray().apply { notes.forEach { put(it) } })
        .put("sourceHash", sourceHash)
        .put("updatedAt", updatedAt)

    companion object {
        fun fromJson(o: JSONObject): ServicePlanData {
            val fixtures = mutableListOf<ServiceFixture>()
            val fa = o.optJSONArray("fixtures") ?: JSONArray()
            for (i in 0 until fa.length()) fixtures.add(ServiceFixture.fromJson(fa.getJSONObject(i)))
            val runs = mutableListOf<ServiceRun>()
            val ra = o.optJSONArray("runs") ?: JSONArray()
            for (i in 0 until ra.length()) runs.add(ServiceRun.fromJson(ra.getJSONObject(i)))
            val circuits = mutableListOf<ServiceCircuit>()
            val ca = o.optJSONArray("circuits") ?: JSONArray()
            for (i in 0 until ca.length()) circuits.add(ServiceCircuit.fromJson(ca.getJSONObject(i)))
            val notes = mutableListOf<String>()
            val na = o.optJSONArray("notes") ?: JSONArray()
            for (i in 0 until na.length()) notes.add(na.optString(i, ""))
            return ServicePlanData(
                id = o.optString("id", UUID.randomUUID().toString()),
                kind = o.optString("kind", "electrical"),
                floor = o.optInt("floor", 0),
                name = o.optString("name", "Service plan"),
                fixtures = fixtures, runs = runs, circuits = circuits, notes = notes,
                sourceHash = o.optString("sourceHash", ""),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
    }
}

/** Project helpers for persisted service plans. */
fun Project.servicePlan(kind: ServiceKind, floor: Int): ServicePlanData? =
    servicePlans.firstOrNull { it.kind == kind.id && it.floor == floor }

fun Project.withServicePlan(plan: ServicePlanData): Project {
    val now = System.currentTimeMillis()
    val next = servicePlans.filterNot { it.kind == plan.kind && it.floor == plan.floor } + plan.copy(updatedAt = now)
    return copy(servicePlans = next, updatedAt = now)
}
