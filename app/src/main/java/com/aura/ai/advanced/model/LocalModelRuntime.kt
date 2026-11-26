package com.aura.ai.advanced.model

import android.app.ActivityManager
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lifecycle-safe facade for the optional llama.cpp JNI runtime.
 * A GGUF file alone is not an inference engine: libaura_llama.so must be packaged
 * for the device ABI before this class can load a model.
 */
class LocalModelRuntime(context: Context) : AutoCloseable {
    private val app = context.applicationContext
    private val bridge = LocalInferenceBridge()
    private var openedModelId: String? = null

    fun status(): LocalRuntimeStatus {
        val activityManager = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val profile = RedmiInferenceProfile.conservative()
        return LocalRuntimeStatus(
            nativeLibraryAvailable = bridge.isNativeRuntimeAvailable(),
            memoryClassMb = activityManager.memoryClass,
            profile = profile,
            activeModelId = openedModelId
        )
    }

    suspend fun open(model: GgufModel): Result<LocalRuntimeStatus> = withContext(Dispatchers.IO) {
        runCatching {
            when (val validation = GgufModelValidator.validate(model)) {
                ModelValidation.Valid -> Unit
                is ModelValidation.Invalid -> error(validation.reason)
            }
            val current = status()
            check(current.nativeLibraryAvailable) {
                "El motor nativo llama.cpp no está instalado para esta arquitectura Android. Importar un GGUF no instala el motor."
            }
            bridge.close()
            val profile = current.profile
            check(bridge.open(model.file.absolutePath, profile.threads, profile.contextTokens)) {
                "llama.cpp no pudo abrir el modelo. Comprueba RAM, formato y compatibilidad."
            }
            openedModelId = model.id
            status()
        }
    }

    suspend fun generate(prompt: String, maxTokens: Int = 256): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(prompt.isNotBlank()) { "El prompt está vacío" }
            check(openedModelId != null) { "Primero selecciona y abre un modelo GGUF" }
            bridge.generate(prompt, maxTokens)
        }
    }

    override fun close() {
        bridge.close()
        openedModelId = null
    }
}

data class LocalRuntimeStatus(
    val nativeLibraryAvailable: Boolean,
    val memoryClassMb: Int,
    val profile: InferenceProfile,
    val activeModelId: String?
)
