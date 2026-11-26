package com.aura.ai.advanced

import com.aura.ai.advanced.model.GgufModel
import com.aura.ai.advanced.model.GgufModelValidator
import com.aura.ai.advanced.model.ModelValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GgufModelValidatorTest {
    @Test fun rejectsMissingModel() {
        val result = GgufModelValidator.validate(GgufModel("missing", "Missing", File("/no/such/model.gguf")))
        assertTrue(result is ModelValidation.Invalid)
    }

    @Test fun rejectsNonGgufHeader() {
        val file = File.createTempFile("aura-invalid", ".gguf")
        try {
            file.writeBytes(byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8))
            val result = GgufModelValidator.validate(GgufModel("invalid", "Invalid", file))
            assertTrue(result is ModelValidation.Invalid)
            assertEquals("El archivo no tiene cabecera GGUF", (result as ModelValidation.Invalid).reason)
        } finally { file.delete() }
    }

    @Test fun acceptsGgufMagicAndValidContext() {
        val file = File.createTempFile("aura-valid", ".gguf")
        try {
            file.writeBytes(byteArrayOf('G'.code.toByte(), 'G'.code.toByte(), 'U'.code.toByte(), 'F'.code.toByte(), 3, 0, 0, 0))
            assertEquals(ModelValidation.Valid, GgufModelValidator.validate(GgufModel("valid", "Valid", file, contextLength = 1024)))
        } finally { file.delete() }
    }

    @Test fun rejectsContextOutsideSupportedRange() {
        val file = File.createTempFile("aura-context", ".gguf")
        try {
            file.writeBytes(byteArrayOf('G'.code.toByte(), 'G'.code.toByte(), 'U'.code.toByte(), 'F'.code.toByte()))
            val result = GgufModelValidator.validate(GgufModel("badctx", "Bad context", file, contextLength = 128))
            assertTrue(result is ModelValidation.Invalid)
        } finally { file.delete() }
    }
}
