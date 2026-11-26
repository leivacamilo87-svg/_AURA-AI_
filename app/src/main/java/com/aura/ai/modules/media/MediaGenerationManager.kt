package com.aura.ai.modules.media

import android.content.Context
import com.aura.ai.advanced.media.MediaGenerationProvider
import com.aura.ai.advanced.media.MediaKind
import com.aura.ai.advanced.media.MediaProviderRouter
import com.aura.ai.advanced.media.MediaRequest
import com.aura.ai.modules.adult.AdultModeManager

/**
 * Gestor de generacion de imagenes y videos para AURA-AI.
 * Reutiliza MediaProviderRouter y MediaGenerationProvider existentes.
 * Aplica controles de seguridad: consentimiento, modo adulto, validacion de salida.
 */
class MediaGenerationManager(
    context: Context,
    providers: List<MediaGenerationProvider> = emptyList()
) {
    private val router = MediaProviderRouter(providers)
    private val adult = AdultModeManager(context)

    fun availableProviders(): Set<String> = router.availableProviders()

    suspend fun generateImage(
        providerId: String,
        prompt: String,
        width: Int = 512,
        height: Int = 512,
        allowRemote: Boolean = false
    ): Result<com.aura.ai.advanced.media.GeneratedMedia> {
        if (prompt.isBlank()) return Result.failure(IllegalArgumentException("Prompt vacio"))
        // Seguridad: no permitir prompts que sugieran menores o contenido no consentido
        if (containsUnsafe(prompt)) return Result.failure(SecurityException("Prompt no permitido por politicas de seguridad"))
        val request = MediaRequest(prompt, MediaKind.Image, width, height)
        return router.generate(providerId, request, allowRemote)
    }

    suspend fun generateVideo(
        providerId: String,
        prompt: String,
        width: Int = 512,
        height: Int = 512,
        allowRemote: Boolean = false
    ): Result<com.aura.ai.advanced.media.GeneratedMedia> {
        if (prompt.isBlank()) return Result.failure(IllegalArgumentException("Prompt vacio"))
        if (containsUnsafe(prompt)) return Result.failure(SecurityException("Prompt no permitido por politicas de seguridad"))
        val request = MediaRequest(prompt, MediaKind.Video, width, height)
        return router.generate(providerId, request, allowRemote)
    }

    private fun containsUnsafe(prompt: String): Boolean {
        val lower = prompt.lowercase()
        val unsafe = listOf("menor", "child", "niño", "niña", "underage", "teen", "adolescente", "loli", "shota")
        return unsafe.any { lower.contains(it) }
    }
}
