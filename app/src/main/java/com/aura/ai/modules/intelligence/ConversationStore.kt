package com.aura.ai.modules.intelligence

import android.content.Context
import com.aura.ai.modules.memory.SemanticMemoryStore

/**
 * Gestor de conversaciones múltiples con historiales separados.
 * Cada conversación tiene su propio contexto y memoria.
 */
class ConversationStore private constructor(context: Context) {
    
    private val prefs = context.applicationContext
        .getSharedPreferences("aura_conversations", Context.MODE_PRIVATE)
    
    data class Conversation(
        val id: String,
        val title: String,
        val characterId: String,
        val messageCount: Int,
        val lastMessage: Long
    )
    
    data class Message(
        val role: String,
        val content: String,
        val timestamp: Long
    )
    
    /**
     * Lista todas las conversaciones guardadas.
     */
    fun listConversations(): List<Conversation> {
        val set = prefs.getStringSet("conversation_ids", emptySet()) ?: emptySet()
        return set.mapNotNull { id ->
            val title = prefs.getString("title_$id", null) ?: return@mapNotNull null
            val character = prefs.getString("char_$id", null) ?: "AURA"
            val count = prefs.getInt("count_$id", 0)
            val last = prefs.getLong("last_$id", 0)
            Conversation(id, title, character, count, last)
        }.sortedByDescending { it.lastMessage }
    }
    
    /**
     * Carga mensajes de una conversación.
     */
    fun loadMessages(conversationId: String): List<Message> {
        val json = prefs.getString("messages_$conversationId", null) ?: return emptyList()
        return try {
            val array = org.json.JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                Message(
                    role = obj.getString("role"),
                    content = obj.getString("content"),
                    timestamp = obj.optLong("timestamp", 0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
    
    /**
     * Guarda un mensaje en la conversación actual.
     */
    fun appendMessage(conversationId: String, role: String, content: String) {
        val messages = loadMessages(conversationId).toMutableList()
        messages.add(Message(role, content, System.currentTimeMillis()))
        
        val array = org.json.JSONArray()
        messages.takeLast(100).forEach { msg ->
            array.put(org.json.JSONObject().apply {
                put("role", msg.role)
                put("content", msg.content)
                put("timestamp", msg.timestamp)
            })
        }
        
        prefs.edit()
            .putString("messages_$conversationId", array.toString())
            .putInt("count_$conversationId", messages.size)
            .putLong("last_$conversationId", System.currentTimeMillis())
            .apply()
    }
    
    /**
     * Crea una nueva conversación.
     */
    fun createConversation(title: String, characterId: String = "AURA"): String {
        val id = "conv_${System.currentTimeMillis()}"
        prefs.edit()
            .putStringSet("conversation_ids", 
                (prefs.getStringSet("conversation_ids", emptySet()) ?: emptySet()) + id)
            .putString("title_$id", title)
            .putString("char_$id", characterId)
            .putInt("count_$id", 0)
            .putLong("last_$id", System.currentTimeMillis())
            .apply()
        return id
    }
    
    /**
     * Elimina una conversación y su memoria semántica.
     */
    suspend fun deleteConversation(context: Context, conversationId: String) {
        prefs.edit()
            .remove("title_$conversationId")
            .remove("char_$conversationId")
            .remove("count_$conversationId")
            .remove("last_$conversationId")
            .remove("messages_$conversationId")
            .putStringSet("conversation_ids",
                (prefs.getStringSet("conversation_ids", emptySet()) ?: emptySet()) - conversationId)
            .apply()
        
        // Limpiar memoria semántica asociada
        SemanticMemoryStore.get(context, conversationId).clear()
    }
    
    companion object {
        @Volatile private var instance: ConversationStore? = null
        
        fun get(context: Context): ConversationStore {
            return instance ?: synchronized(this) {
                instance ?: ConversationStore(context).also { instance = it }
            }
        }
    }
}
