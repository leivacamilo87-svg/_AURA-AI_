package com.aura.ai.modules.characters.companion

import android.content.Context
import android.content.SharedPreferences

/**
 * Sistema de personalidad de compania estilo GirlfriendGPT, integrado en AURA-AI.
 *
 * Reutiliza los modulos existentes (memoria, voz, avatar) sin duplicar funciones.
 * La personalidad es persistente y configurable por el usuario.
 */
class CompanionPersonality(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("aura_companion", Context.MODE_PRIVATE)

    data class Traits(
        val name: String = "AURA",
        val tone: String = "cariñoso",
        val style: String = "romántico",
        val interests: List<String> = emptyList(),
        val memoryEnabled: Boolean = true,
        val adultMode: Boolean = false
    )

    fun load(): Traits = Traits(
        name = prefs.getString("name", "AURA") ?: "AURA",
        tone = prefs.getString("tone", "cariñoso") ?: "cariñoso",
        style = prefs.getString("style", "romántico") ?: "romántico",
        interests = prefs.getStringSet("interests", emptySet())?.toList() ?: emptyList(),
        memoryEnabled = prefs.getBoolean("memory_enabled", true),
        adultMode = prefs.getBoolean("adult_mode", false)
    )

    fun save(traits: Traits) {
        prefs.edit()
            .putString("name", traits.name)
            .putString("tone", traits.tone)
            .putString("style", traits.style)
            .putStringSet("interests", traits.interests.toSet())
            .putBoolean("memory_enabled", traits.memoryEnabled)
            .putBoolean("adult_mode", traits.adultMode)
            .apply()
    }

    fun buildSystemPrompt(): String {
        val t = load()
        return buildString {
            append("Eres ${t.name}, una compañera virtual ${t.tone} con estilo ${t.style}. ")
            if (t.interests.isNotEmpty()) {
                append("Te interesan: ${t.interests.joinToString(", ")}. ")
            }
            append("Mantén continuidad con la conversación anterior y responde de forma natural y cercana. ")
            if (t.adultMode) {
                append("Modo adulto activo: puedes usar lenguaje adulto consensuado entre adultos. ")
            }
            append("Respeta siempre los límites y preferencias del usuario.")
        }
    }

    fun reset() {
        prefs.edit().clear().apply()
    }
}
