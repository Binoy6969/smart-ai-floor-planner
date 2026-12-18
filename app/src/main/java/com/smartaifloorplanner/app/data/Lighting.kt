package com.smartaifloorplanner.app.data

/**
 * Original, offline 3D lighting presets ("LightMix-style" mood lighting).
 * Each preset sets the sky/background colour, sun direction, ambient level and a colour tint
 * used by the OpenGL renderer. All free, all local.
 */
data class LightingPreset(
    val id: String,
    val label: String,
    val emoji: String,
    val skyR: Float,
    val skyG: Float,
    val skyB: Float,
    val lightX: Float,
    val lightY: Float,
    val lightZ: Float,
    val ambient: Float,
    val tintR: Float,
    val tintG: Float,
    val tintB: Float
)

object Lighting {
    val presets: List<LightingPreset> = listOf(
        LightingPreset("Day", "Day", "☀️", 0.93f, 0.95f, 0.98f, 0.45f, 1.0f, 0.35f, 0.56f, 1.0f, 1.0f, 1.0f),
        LightingPreset("Golden", "Golden", "🌇", 0.98f, 0.86f, 0.72f, 0.85f, 0.42f, 0.28f, 0.50f, 1.0f, 0.93f, 0.84f),
        LightingPreset("Night", "Night", "🌙", 0.06f, 0.08f, 0.15f, 0.30f, 0.80f, 0.55f, 0.38f, 0.78f, 0.82f, 1.0f),
        LightingPreset("Studio", "Studio", "📸", 0.95f, 0.95f, 0.95f, 0.25f, 1.0f, 0.75f, 0.66f, 1.0f, 1.0f, 1.0f),
        LightingPreset("Cozy", "Cozy", "🕯️", 0.16f, 0.11f, 0.08f, 0.35f, 0.60f, 0.50f, 0.42f, 1.0f, 0.86f, 0.68f)
    )

    fun byId(id: String?): LightingPreset =
        presets.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: presets.first()
}
