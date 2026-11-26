package com.aura.ai.core

import com.aura.ai.core.AuraEngine
import com.aura.ai.modules.characters.CharacterProfiles
import com.aura.ai.modules.intelligence.CompletionManager
import com.aura.ai.modules.intelligence.UniversalStreamingClient
import com.aura.ai.modules.memory.SemanticMemoryStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * AURA mejorado: combina el motor local con IA remota, memoria semántica y contexto.
 */
object EnhancedAuraEngine {
    
    /**
     * Chat principal con streaming y memoria integrada.
     */
    fun chat(
        input: String,
        characterId: String = "AURA",
        conversationId: String? = null,
        useRemote: Boolean = false,
        context: android.content.Context? = null
    ): Flow<UniversalStreamingClient.StreamEvent> = flow {
        
        val character = CharacterProfiles.byId(characterId)
            ?: CharacterProfiles.AURA
        
        // 1. Recuperar memoria relevante
        val memories = if (context != null && conversationId != null) {
            SemanticMemoryStore.get(context, conversationId)
                .recall(input, limit = 3)
        } else emptyList()
        
        val contextPrefix = if (memories.isNotEmpty()) {
            "Contexto relevante:\n${memories.joinToString("\n")}\n\n"
        } else ""
        
        val systemPrompt = buildString {
            append(character.personality)
            append("\n\n")
            append(character.style)
            if (contextPrefix.isNotEmpty()) {
                append("\n\n")
                append(contextPrefix)
            }
        }
        
        // 2. Si useRemote y hay consentimiento, usar IA remota
        if (useRemote && context != null) {
            val manager = CompletionManager(context)
            val messages = listOf(
                UniversalStreamingClient.ChatMessage("system", systemPrompt),
                UniversalStreamingClient.ChatMessage("user", input)
            )
            
            var fullResponse = ""
            manager.streamChat(messages, character.name).collect { event ->
                emit(event)
                if (event is UniversalStreamingClient.StreamEvent.Token) {
                    fullResponse += event.text
                }
            }
            
            // Guardar en memoria semántica
            if (fullResponse.isNotBlank() && conversationId != null) {
                SemanticMemoryStore.get(context, conversationId)
                    .remember("$input -> $fullResponse", importance = 0.6f)
            }
        } else {
            // 3. Fallback: motor local
            val response = AuraEngine.reply(input, character.name)
            emit(UniversalStreamingClient.StreamEvent.Token(response))
            emit(UniversalStreamingClient.StreamEvent.Done(null))
        }
    }
    
    private fun buildCharacterPrompt(character: CharacterProfile): String {
        return if (character.systemPrompt.isNotBlank()) {
            "${character.personality}\n${character.systemPrompt}"
        } else {
            "${character.personality}\n${character.style}"
        }
    }
}
