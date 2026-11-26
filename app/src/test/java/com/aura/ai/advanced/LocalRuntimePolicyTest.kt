package com.aura.ai.advanced

import com.aura.ai.advanced.model.GgufModel
import com.aura.ai.advanced.model.GgufModelValidator
import com.aura.ai.advanced.model.ModelValidation
import com.aura.ai.advanced.model.RedmiInferenceProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LocalRuntimePolicyTest {
    @Test fun redmiProfileIsConservative() {
        val profile = RedmiInferenceProfile.conservative(8)
        assertTrue(profile.threads in 2..4)
        assertEquals(1024, profile.contextTokens)
        assertEquals(256, profile.maxOutputTokens)
        assertEquals(2.0, profile.recommendedModelParameterBillions, 0.0)
    }

    @Test fun rejectsNonGgufFiles() {
        val file = File.createTempFile("aura-model", ".bin")
        try {
            file.writeBytes(byteArrayOf(1, 2, 3, 4))
            val result = GgufModelValidator.validate(GgufModel("test", "test", file))
            assertTrue(result is ModelValidation.Invalid)
        } finally { file.delete() }
    }
}
