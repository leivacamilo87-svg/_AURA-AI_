package com.aura.ai.advanced

import com.aura.ai.advanced.avatar.*
import com.aura.ai.advanced.characters.CharacterVoiceRegistry
import com.aura.ai.advanced.learning.*
import com.aura.ai.advanced.voice.BuiltInVoiceProfiles
import org.junit.Assert.*
import org.junit.Test

class AdvancedFeatureTest {
    @Test fun voiceAssignmentsAreIndependentPerCharacter() {
        val registry = CharacterVoiceRegistry()
        val first = BuiltInVoiceProfiles.all[0]
        val second = BuiltInVoiceProfiles.all[1]
        registry.assign("character_a", first)
        registry.assign("character_b", second)
        assertEquals(first, registry.profileFor("character_a"))
        assertEquals(second, registry.profileFor("character_b"))
    }

    @Test fun learningRequiresExplicitAuthorizationAndValidHash() {
        val hash = "a".repeat(64)
        assertTrue(LearningWorkPolicy.mayProcess(LearningJob("import_1", true, hash)))
        assertFalse(LearningWorkPolicy.mayProcess(LearningJob("import_1", false, hash)))
        assertFalse(LearningWorkPolicy.mayProcess(LearningJob("import_1", true, "bad")))
    }

    @Test fun speakingCueUsesAudioEnvelopeAndReducedMotion() {
        val speaking = LivingCoreConfig(state = AuraState.SPEAKING, reducedMotion = true)
        val cue = AvatarMotionMapper.from(speaking, 1.4f)
        assertEquals(1f, cue.mouthOpen)
        assertTrue(cue.reducedMotion)
        assertFalse(cue.breathing)
    }
}
