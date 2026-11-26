package com.aura.ai.advanced.media

import java.io.File

sealed interface MediaKind { data object Image : MediaKind; data object Video : MediaKind; data object Animation : MediaKind }

data class MediaRequest(val prompt: String, val kind: MediaKind, val width: Int = 512, val height: Int = 512) {
    init { require(prompt.isNotBlank()); require(width in 64..2048); require(height in 64..2048) }
}

data class GeneratedMedia(val file: File, val mimeType: String)

/** A real provider adapter must implement this and return a validated local file. */
interface MediaGenerationProvider {
    val providerId: String
    suspend fun generate(request: MediaRequest): Result<GeneratedMedia>
}

object MediaOutputValidator {
    fun validate(output: GeneratedMedia): Boolean = output.file.isFile && output.file.length() > 0L &&
        when (output.mimeType) {
            "image/png", "image/jpeg", "image/webp", "video/mp4", "image/gif" -> true
            else -> false
        }
}
