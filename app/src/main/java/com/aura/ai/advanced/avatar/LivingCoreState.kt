package com.aura.ai.advanced.avatar

enum class AuraState { IDLE, LISTENING, THINKING, SPEAKING, LEARNING, CREATING, ALERT, OFFLINE }
enum class LivingCoreAppearance { HOLOGRAPHIC_ORB, HUMAN_3D }
enum class HumanStyle { REALISTIC, ANIME_3D }

data class LivingCoreConfig(
    val appearance: LivingCoreAppearance = LivingCoreAppearance.HOLOGRAPHIC_ORB,
    val humanStyle: HumanStyle = HumanStyle.REALISTIC,
    val state: AuraState = AuraState.IDLE,
    val reducedMotion: Boolean = false
)

/** State model shared by the orb and any future 3D renderer. */
class LivingCoreController(initial: LivingCoreConfig = LivingCoreConfig()) {
    var config: LivingCoreConfig = initial
        private set
    fun setAppearance(value: LivingCoreAppearance) { config = config.copy(appearance = value) }
    fun setHumanStyle(value: HumanStyle) { config = config.copy(humanStyle = value) }
    fun setState(value: AuraState) { config = config.copy(state = value) }
    fun setReducedMotion(value: Boolean) { config = config.copy(reducedMotion = value) }
}

/** Implement this using a real glTF/Filament/SceneView renderer; no 3D engine is bundled here. */
interface LivingCoreRenderer {
    fun render(config: LivingCoreConfig)
    fun release()
}
