package com.smartaifloorplanner.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class ProjectStore(private val context: Context) {
    private val file: File get() = File(context.filesDir, "projects.json")

    @Synchronized
    fun loadAll(): List<Project> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            val list = mutableListOf<Project>()
            for (i in 0 until arr.length()) list.add(Project.fromJson(arr.getJSONObject(i)))
            list.sortedByDescending { it.updatedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveAll(list: List<Project>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        // Write atomically so an interrupted save never corrupts existing projects.
        val tmp = File(context.filesDir, "projects.json.tmp")
        tmp.writeText(arr.toString())
        if (!tmp.renameTo(file)) {
            file.writeText(arr.toString())
            tmp.delete()
        }
    }

    @Synchronized
    fun load(id: String): Project? = loadAll().firstOrNull { it.id == id }

    @Synchronized
    fun upsert(project: Project) {
        val all = loadAll().toMutableList()
        val idx = all.indexOfFirst { it.id == project.id }
        if (idx >= 0) all[idx] = project else all.add(project)
        saveAll(all)
    }

    @Synchronized
    fun delete(id: String) {
        saveAll(loadAll().filterNot { it.id == id })
    }

    companion object {
        val templateKinds = listOf(
            TemplateInfo("Studio Apartment", "studio", "A compact studio with sleeping and lounging zones", 640f, 520f, "Studio"),
            TemplateInfo("Cozy Living Room", "living", "Sofa, coffee table, TV wall and reading corner", 520f, 440f, "Living Room"),
            TemplateInfo("Bedroom", "bedroom", "Double bed, wardrobe and nightstands", 440f, 420f, "Bedroom"),
            TemplateInfo("Home Office", "office", "Desk, ergonomic chair and bookshelf", 380f, 340f, "Office"),
            TemplateInfo("Kitchen & Dining", "kitchen", "Appliances, counters and a dining set", 520f, 460f, "Kitchen"),
            TemplateInfo("Bathroom Retreat", "bathroom", "Bathtub, shower, vanity and laundry corner", 340f, 300f, "Bathroom"),
            TemplateInfo("Corridor & Hall", "corridor", "Long hallway with runner rugs, console, mirror & plants", 560f, 160f, "Corridor"),
            TemplateInfo("Kids Room", "kids", "Crib, changing table, toy chest and study desk", 360f, 340f, "Kids Room"),
            TemplateInfo("Dining Room", "dining", "Six-seat dining table, console, chandelier and plants", 440f, 380f, "Dining Room"),
            TemplateInfo("Balcony Terrace", "terrace", "Patio table, loungers, parasol, planters and BBQ", 460f, 340f, "Terrace")
        )
    }
}

data class TemplateInfo(
    val name: String,
    val style: String,
    val description: String,
    val width: Float,
    val height: Float,
    val roomName: String
)

fun templateProject(info: TemplateInfo): Project {
    val room = Room(
        name = info.roomName,
        x = 0f,
        y = 0f,
        w = info.width,
        h = info.height,
        floorType = when (info.style) {
            "bathroom", "kitchen" -> "Tile"
            "terrace" -> "Concrete"
            else -> "Wood"
        },
        floorColor = when (info.style) {
            "bathroom" -> 0xFFCFD8DC.toInt()
            "corridor" -> 0xFFE6D3B3.toInt()
            "terrace" -> 0xFF9E9E9E.toInt()
            "kitchen" -> 0xFFCFD8DC.toInt()
            "kids" -> 0xFFE1D5C4.toInt()
            else -> 0xFFD7B899.toInt()
        }
    )
    val items = Furnish.designRoom(room, info.style)
    val openings = Furnish.defaultOpenings(room, info.style)
    return Project(
        id = UUID.randomUUID().toString(),
        name = info.name,
        rooms = listOf(room),
        items = items,
        openings = openings,
        updatedAt = System.currentTimeMillis(),
        template = info.style
    )
}
