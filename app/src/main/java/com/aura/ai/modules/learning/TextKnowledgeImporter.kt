package com.aura.ai.modules.learning
import com.aura.ai.modules.memory.MemoryRepository
/** Imports text explicitly supplied by the user; it does not crawl or bypass access controls. */
class TextKnowledgeImporter(private val memory: MemoryRepository) {
    fun importText(title: String, text: String): Int {
        val normalized = text.replace("\r\n", "\n").trim()
        require(normalized.isNotEmpty()) { "El documento está vacío." }
        val chunks = normalized.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }.flatMap { it.chunked(1800) }
        chunks.forEachIndexed { index, chunk -> memory.remember("$title · parte ${index + 1}\n$chunk", "imported") }
        return chunks.size
    }
}
