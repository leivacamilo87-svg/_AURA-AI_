package com.aura.ai.modules.intelligence

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers

/**
 * Gestor unificado de completions con streaming y fallback.
 * Router inteligente que elige el mejor backend disponible.
 */
class CompletionManager(private val context: Context) {
    
    private val settings = ModelSettings(context)
    private val streamingClient = UniversalStreamingClient()
    
    /**
     * Stream de tokens desde el proveedor configurado.
     * Emite tokens en tiempo real mientras se generan.
     */
    fun streamChat(
        messages: List<UniversalStreamingClient.ChatMessage>,
        characterName: String = "AURA"
    ): Flow<UniversalStreamingClient.StreamEvent> = flow {
        val connection = settings.read()
        val params = settings.readAdvancedParams()
        
        if (!settings.remoteConsent()) {
            emit(UniversalStreamingClient.StreamEvent.Error(
                "Debes activar el consentimiento remoto en Ajustes para usar el proveedor LLM."
            ))
            return@flow
        }
        
        if (connection.endpoint.isBlank() || connection.model.isBlank()) {
            emit(UniversalStreamingClient.StreamEvent.Error(
                "Configura el endpoint y modelo en Ajustes."
            ))
            return@flow
        }
        
        val completionParams = UniversalStreamingClient.CompletionParams(
            temperature = params.temperature,
            maxTokens = params.maxTokens,
            topP = params.topP,
            stream = params.streamEnabled
        )
        
        streamingClient.streamCompletion(
            connection = connection,
            messages = messages,
            params = completionParams,
            timeoutMs = 60_000
        ).collect { event ->
            emit(event)
        }
    }.flowOn(Dispatchers.IO)
    
    /**
     * Versión no-streaming (fallback).
     */
    suspend fun complete(
        messages: List<UniversalStreamingClient.ChatMessage>
    ): Result<String> = kotlinx.coroutines.withContext(Dispatchers.IO) {
        try {
            val connection = settings.read()
            val params = settings.readAdvancedParams()
            
            if (!settings.remoteConsent()) {
                return@withContext Result.failure(
                    IllegalStateException("Consentimiento remoto desactivado")
                )
            }
            
            // Usar streaming y acumular
            val sb = StringBuilder()
            streamChat(messages).collect { event ->
                when (event) {
                    is UniversalStreamingClient.StreamEvent.Token -> sb.append(event.text)
                    is UniversalStreamingClient.StreamEvent.Error -> 
                        return@withContext Result.failure(RuntimeException(event.message))
                    else -> {}
                }
            }
            
            Result.success(sb.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
