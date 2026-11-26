package com.aura.ai.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import com.aura.ai.modules.security.SecretStore

/** Chat history encrypted with AES-GCM; the key is protected by Android Keystore. */
class ChatStore(context: Context) {
    private val appContext = context.applicationContext
    private val secrets = SecretStore(appContext)
    private val legacyPrefs = appContext.getSharedPreferences("aura_private_chat", Context.MODE_PRIVATE)

    fun load(): List<ChatMessage> {
        val raw = secrets.get(KEY) ?: legacyPrefs.getString("messages_json", null)?.also {
            secrets.put(KEY, it)
            legacyPrefs.edit().remove("messages_json").apply()
        } ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(ChatMessage(item.getString("role"), item.getString("text"), item.getLong("timestamp")))
                }
            }
        } catch (_: Exception) { emptyList() }
    }

    fun save(messages: List<ChatMessage>) {
        val array = JSONArray()
        messages.takeLast(500).forEach { message ->
            array.put(JSONObject().put("role", message.role).put("text", message.text).put("timestamp", message.timestamp))
        }
        secrets.put(KEY, array.toString())
    }

    fun clear() { secrets.clear(KEY); legacyPrefs.edit().clear().apply() }

    private companion object { const val KEY = "encrypted_chat_history" }
}
