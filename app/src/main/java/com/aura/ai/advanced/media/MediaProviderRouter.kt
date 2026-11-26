package com.aura.ai.advanced.media

/** Explicit provider registry. No provider is silently selected and no prompt is sent remotely by default. */
class MediaProviderRouter(providers: List<MediaGenerationProvider> = emptyList()) {
    private val byId = providers.associateBy { it.providerId }
    fun availableProviders(): Set<String> = byId.keys
    suspend fun generate(providerId: String, request: MediaRequest, allowRemote: Boolean = false): Result<GeneratedMedia> {
        val provider = byId[providerId] ?: return Result.failure(IllegalArgumentException("Proveedor no configurado"))
        if (providerId.startsWith("remote:") && !allowRemote) return Result.failure(SecurityException("El usuario no autorizó el envío remoto"))
        return provider.generate(request).mapCatching { output ->
            require(MediaOutputValidator.validate(output)) { "El proveedor devolvió un archivo inválido" }
            output
        }
    }
}
