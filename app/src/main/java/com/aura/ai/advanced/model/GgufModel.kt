package com.aura.ai.advanced.model

import java.io.File

/** Metadata for a model stored by the user in app-private storage. */
data class GgufModel(
    val id: String,
    val displayName: String,
    val file: File,
    val expectedSha256: String? = null,
    val contextLength: Int = 2048
)

sealed interface ModelValidation {
    data object Valid : ModelValidation
    data class Invalid(val reason: String) : ModelValidation
}

object GgufModelValidator {
    private val magic = byteArrayOf('G'.code.toByte(), 'G'.code.toByte(), 'U'.code.toByte(), 'F'.code.toByte())

    fun validate(model: GgufModel): ModelValidation {
        if (!model.file.exists() || !model.file.isFile) return ModelValidation.Invalid("El archivo del modelo no existe")
        if (model.file.length() < 4L) return ModelValidation.Invalid("El archivo es demasiado pequeño")
        if (!model.file.inputStream().use { input ->
            val header = ByteArray(4)
            var offset = 0
            while (offset < header.size) {
                val count = input.read(header, offset, header.size - offset)
                if (count < 0) break
                offset += count
            }
            offset == 4 && header.contentEquals(magic)
        }) {
            return ModelValidation.Invalid("El archivo no tiene cabecera GGUF")
        }
        if (model.contextLength !in 256..131072) return ModelValidation.Invalid("Contexto fuera del rango admitido")
        model.expectedSha256?.let { expected ->
            val actual = sha256(model.file)
            if (!actual.equals(expected, ignoreCase = true)) return ModelValidation.Invalid("SHA-256 no coincide")
        }
        return ModelValidation.Valid
    }

    private fun sha256(file: File): String = file.inputStream().use { input ->
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }
}
