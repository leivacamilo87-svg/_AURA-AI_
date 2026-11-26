package com.aura.ai.advanced.voice

data class VoiceProfile(
    val id: String,
    val displayName: String,
    val languageTag: String = "es-CL",
    val pitch: Float = 1f,
    val speechRate: Float = 1f,
    /** Optional exact Android TTS voice name; null lets Android choose the best installed voice. */
    val engineVoiceName: String? = null
) {
    init {
        require(id.isNotBlank())
        require(pitch in 0.5f..2f)
        require(speechRate in 0.5f..2f)
    }
}

object BuiltInVoiceProfiles {
    val all = listOf(
        VoiceProfile("aura-warm", "AURA · Cálida", pitch = 1.02f, speechRate = 0.96f),
        VoiceProfile("lumen-calm", "LUMEN · Serena", pitch = 0.94f, speechRate = 0.92f),
        VoiceProfile("nova-bright", "NOVA · Enérgica", pitch = 1.12f, speechRate = 1.04f)
    )
}
