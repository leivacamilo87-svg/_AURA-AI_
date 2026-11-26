package com.aura.ai.modules.memory

import android.content.Context
import com.aura.ai.modules.security.SecretStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Memoria semántica por personaje con embeddings y búsqueda vectorial simplificada.
 * Almacena fragmentos de información con vectores TF-IDF simplificados para similitud.
 */
class SemanticMemoryStore private constructor(context: Context, characterId: String) {
    
    private val memoryFile = File(context.filesDir, "aura_semantic_$characterId.json")
    private val secrets = SecretStore(context)
    private val entries = mutableListOf<MemoryEntry>()
    
    data class MemoryEntry(
        val id: String,
        val text: String,
        val embedding: FloatArray,
        val timestamp: Long,
        val importance: Float = 0.5f
    )
    
    init {
        load()
    }
    
    private fun load() {
        try {
            if (!memoryFile.exists()) return
            val json = JSONObject(memoryFile.readText())
            val array = json.getJSONArray("entries")
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val embArray = obj.getJSONArray("embedding")
                val embedding = FloatArray(embArray.length()) { embArray.getDouble(it).toFloat() }
                entries.add(
                    MemoryEntry(
                        id = obj.getString("id"),
                        text = obj.getString("text"),
                        embedding = embedding,
                        timestamp = obj.getLong("timestamp"),
                        importance = obj.optDouble("importance", 0.5).toFloat()
                    )
                )
            }
        } catch (_: Exception) {
            // Memoria corrupta: no sobrescribir silenciosamente
        }
    }
    
    private fun save() {
        try {
            val json = JSONObject().put("entries", JSONArray().apply {
                entries.forEach { entry ->
                    put(JSONObject().apply {
                        put("id", entry.id)
                        put("text", entry.text)
                        put("embedding", JSONArray().apply {
                            entry.embedding.forEach { put(it.toDouble()) }
                        })
                        put("timestamp", entry.timestamp)
                        put("importance", entry.importance.toDouble())
                    })
                }
            })
            memoryFile.writeText(json.toString())
        } catch (_: Exception) {
        }
    }
    
    /**
     * Añade un recuerdo con embedding TF-IDF simplificado.
     */
    suspend fun remember(text: String, importance: Float = 0.5f) = withContext(Dispatchers.IO) {
        val embedding = computeEmbedding(text)
        entries.add(
            MemoryEntry(
                id = System.currentTimeMillis().toString(),
                text = text,
                embedding = embedding,
                timestamp = System.currentTimeMillis(),
                importance = importance
            )
        )
        save()
    }
    
    /**
     * Busca recuerdos relevantes usando similitud coseno.
     */
    suspend fun recall(query: String, limit: Int = 5): List<String> = withContext(Dispatchers.IO) {
        if (entries.isEmpty()) return@withContext emptyList()
        
        val queryEmb = computeEmbedding(query)
        entries
            .map { entry ->
                entry to cosineSimilarity(queryEmb, entry.embedding)
            }
            .filter { it.second > 0.1f } // Umbral mínimo
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first.text }
    }
    
    suspend fun clear() = withContext(Dispatchers.IO) {
        entries.clear()
        save()
    }
    
    suspend fun count(): Int = withContext(Dispatchers.IO) { entries.size }
    
    /**
     * Embedding TF-IDF simplificado (bag-of-words normalizado).
     * En producción usarías una API de embeddings real o modelo local.
     */
    private fun computeEmbedding(text: String): FloatArray {
        val words = text.lowercase()
            .replace(Regex("[^\\w\\s]"), "")
            .split("\\s+".toRegex())
            .filter { it.length > 2 }
        
        val vocab = buildVocabulary()
        val vector = FloatArray(minOf(vocab.size, 256))
        
        words.forEach { word ->
            val idx = vocab.indexOf(word)
            if (idx >= 0 && idx < vector.size) {
                vector[idx] += 1.0f
            }
        }
        
        // Normalizar
        val norm = Math.sqrt(vector.map { it * it }.sum().toDouble()).toFloat()
        if (norm > 0) {
            for (i in vector.indices) vector[i] /= norm
        }
        
        return vector
    }
    
    private fun buildVocabulary(): List<String> {
        // Vocabulario común + palabras del dominio
        return listOf(
            "hola", "buenas", "hey", "gracias", "ayuda", "problema",
            "nombre", "llamo", "soy", "tengo", "quiero", "necesito",
            "gusta", "prefiero", "recuerda", "olvidar", "importante",
            "trabajo", "casa", "familia", "amigo", "tiempo", "día",
            "noche", "mañana", "tarde", "ahora", "después", "siempre",
            "nunca", "puede", "deber", "hacer", "decir", "pregunta",
            "respuesta", "ayuda", "proyecto", "app", "aura", "ia",
            "modelo", "código", "programa", "desarrollo", "test"
        )
    }
    
    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return 0f
        var dot = 0.0
        var normA = 0.0
        var normB = 0.0
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        return if (normA > 0 && normB > 0) {
            (dot / (Math.sqrt(normA) * Math.sqrt(normB))).toFloat()
        } else 0f
    }
    
    companion object {
        private val instances = mutableMapOf<String, SemanticMemoryStore>()
        
        fun get(context: Context, characterId: String): SemanticMemoryStore {
            return instances.getOrPut(characterId) {
                SemanticMemoryStore(context, characterId)
            }
        }
    }
}
