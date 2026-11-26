package com.aura.ai.advanced.characters

import com.aura.ai.advanced.voice.BuiltInVoiceProfiles
import com.aura.ai.advanced.voice.VoiceProfile

/** Keeps a stable, independently selectable speech profile for each fictional character. */
class CharacterVoiceRegistry(initial: Map<String, VoiceProfile> = emptyMap()) {
    private val assignments = initial.toMutableMap()
    fun assign(characterId: String, profile: VoiceProfile) {
        require(characterId.matches(Regex("[A-Za-z0-9_-]{1,80}")))
        assignments[characterId] = profile
    }
    fun profileFor(characterId: String): VoiceProfile = assignments[characterId] ?: BuiltInVoiceProfiles.all.first()
    fun remove(characterId: String) { assignments.remove(characterId) }
    fun snapshot(): Map<String, VoiceProfile> = assignments.toMap()
}
