package com.aura.ai.advanced.characters

import android.content.Context
import com.aura.ai.advanced.memory.EncryptedKnowledgeStore

/** Encrypted, character-scoped memory. IDs are namespaced to prevent cross-character reads. */
class CharacterMemoryStore(context: Context) {
    private val store = EncryptedKnowledgeStore(context)

    fun save(characterId: String, memoryId: String, content: String) {
        store.put(key(characterId, memoryId), content)
    }

    fun read(characterId: String, memoryId: String): String? =
        store.get(key(characterId, memoryId))

    fun delete(characterId: String, memoryId: String): Boolean =
        store.delete(key(characterId, memoryId))

    private fun key(characterId: String, memoryId: String): String {
        require(characterId.matches(Regex("[A-Za-z0-9_-]{1,36}")))
        require(memoryId.matches(Regex("[A-Za-z0-9_-]{1,36}")))
        return "char_${characterId}_$memoryId"
    }
}
