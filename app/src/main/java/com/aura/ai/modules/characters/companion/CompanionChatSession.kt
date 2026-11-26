package com.aura.ai.modules.characters.companion

import com.aura.ai.modules.adult.AdultModeManager
import com.aura.ai.modules.intelligence.catalog.ModelCatalog

/**
 * Sesion de chat de compania que combina personalidad, memoria y modelo.
 * Reutiliza CompanionPersonality, AdultModeManager y ModelCatalog.
 */
class CompanionChatSession(
    private val personality: CompanionPersonality,
    private val adult: AdultModeManager
) {
    private val history = mutableListOf<Pair<String, String>>()

    fun systemPrompt(): String = personality.buildSystemPrompt()

    fun addTurn(user: String, assistant: String) {
        if (personality.load().memoryEnabled) {
            history.add(user to assistant)
        }
    }

    fun context(): String = buildString {
        append(systemPrompt())
        if (history.isNotEmpty()) {
            append("\n\nHistorial reciente:\n")
            history.takeLast(6).forEach { (u, a) ->
                append("Usuario: $u\nAsistente: $a\n")
            }
        }
    }

    fun clearMemory() { history.clear() }

    fun isAdultEnabled(): Boolean = adult.isAdultEnabled()

    fun suggestedModel(): String = if (adult.isAdultEnabled()) "ollama-llama3" else "gpt-4o-mini"
}
