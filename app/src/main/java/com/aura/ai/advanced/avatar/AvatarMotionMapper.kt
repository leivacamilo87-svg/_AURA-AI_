package com.aura.ai.advanced.avatar

/** Renderer-neutral animation cues; a 3D engine must consume these cues to animate a rig. */
enum class AvatarExpression { NEUTRAL, ATTENTIVE, THINKING, HAPPY, CONCERNED, SPEAKING, SLEEPING }
data class AvatarMotionCue(val expression: AvatarExpression, val breathing: Boolean, val mouthOpen: Float = 0f, val reducedMotion: Boolean = false)
object AvatarMotionMapper {
    fun from(config: LivingCoreConfig, audioLevel: Float = 0f): AvatarMotionCue {
        val expression = when (config.state) {
            AuraState.IDLE -> AvatarExpression.NEUTRAL
            AuraState.LISTENING -> AvatarExpression.ATTENTIVE
            AuraState.THINKING, AuraState.LEARNING, AuraState.CREATING -> AvatarExpression.THINKING
            AuraState.SPEAKING -> AvatarExpression.SPEAKING
            AuraState.ALERT -> AvatarExpression.CONCERNED
            AuraState.OFFLINE -> AvatarExpression.SLEEPING
        }
        return AvatarMotionCue(expression, breathing = !config.reducedMotion && config.state != AuraState.OFFLINE,
            mouthOpen = if (config.state == AuraState.SPEAKING) audioLevel.coerceIn(0f, 1f) else 0f,
            reducedMotion = config.reducedMotion)
    }
}
