package com.aura.ai.advanced

import com.aura.ai.advanced.avatar.*
import com.aura.ai.advanced.learning.*
import com.aura.ai.advanced.vpn.WireGuardProfileValidator
import org.junit.Assert.*
import org.junit.Test

class AdvancedPolicyTest {
    @Test fun livingCoreCanSwitchAppearanceAndState() {
        val c = LivingCoreController()
        c.setAppearance(LivingCoreAppearance.HUMAN_3D)
        c.setHumanStyle(HumanStyle.ANIME_3D)
        c.setState(AuraState.SPEAKING)
        assertEquals(HumanStyle.ANIME_3D, c.config.humanStyle)
        assertEquals(AuraState.SPEAKING, c.config.state)
    }
    @Test fun learningRequiresExplicitAuthorizationAndHash() {
        assertTrue(LearningWorkPolicy.mayProcess(LearningJob("doc-1", true, "a".repeat(64))))
        assertFalse(LearningWorkPolicy.mayProcess(LearningJob("doc-1", false, "a".repeat(64))))
    }
    @Test fun wireGuardProfileReportsMissingSections() {
        assertTrue(WireGuardProfileValidator.validate("[Interface]").isNotEmpty())
    }
}
