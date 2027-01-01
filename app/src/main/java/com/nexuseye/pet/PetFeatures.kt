package com.nexuseye.pet

import android.content.Context

enum class PetMood { HAPPY, SLEEPY, CURIOUS, IRRITATED }
enum class PetAccessory { NONE, GLASSES, HEADPHONES, MASK, COLLAR }

data class PetFeatures(
    val liveReactions: Boolean = true,
    val hologram: Boolean = true,
    val radialMenu: Boolean = true,
    val moodSystem: Boolean = true,
    val miniHud: Boolean = false,
    val musicMode: Boolean = false,
    val teleportation: Boolean = true,
    val wardrobe: Boolean = true,
    val voicePersonality: Boolean = false,
    val digitalRoom: Boolean = false
) {
    companion object {
        fun load(context: Context): PetFeatures {
            val p = context.getSharedPreferences("nexus_eye", Context.MODE_PRIVATE)
            return PetFeatures(
                liveReactions = p.getBoolean("module_live_reactions", true),
                hologram = p.getBoolean("module_hologram", true),
                radialMenu = p.getBoolean("module_radial_menu", true),
                moodSystem = p.getBoolean("module_mood_system", true),
                miniHud = p.getBoolean("module_mini_hud", false),
                musicMode = p.getBoolean("module_music_mode", false),
                teleportation = p.getBoolean("module_teleportation", true),
                wardrobe = p.getBoolean("module_wardrobe", true),
                voicePersonality = p.getBoolean("module_voice_personality", false),
                digitalRoom = p.getBoolean("module_digital_room", false)
            )
        }

        fun set(context: Context, key: String, enabled: Boolean) {
            context.getSharedPreferences("nexus_eye", Context.MODE_PRIVATE)
                .edit().putBoolean("module_$key", enabled).apply()
        }
    }
}