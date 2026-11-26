package com.aura.ai.modules.intelligence.catalog

object ModelCatalog {
    data class ModelPreset(
        val id: String,
        val name: String,
        val provider: String,
        val baseUrl: String,
        val model: String,
        val local: Boolean = false,
        val description: String
    )

    val cloudPresets = listOf(
        ModelPreset("gpt-4o", "GPT-4o", "OpenAI", "https://api.openai.com/v1", "gpt-4o", false, "Modelo multimodal de OpenAI"),
        ModelPreset("gpt-4o-mini", "GPT-4o Mini", "OpenAI", "https://api.openai.com/v1", "gpt-4o-mini", false, "Rapido y economico"),
        ModelPreset("gpt-4.5", "GPT-4.5", "OpenAI", "https://api.openai.com/v1", "gpt-4.5-preview", false, "Razonamiento avanzado"),
        ModelPreset("claude-3.5-sonnet", "Claude 3.5 Sonnet", "Anthropic", "https://api.anthropic.com/v1", "claude-3-5-sonnet-20241022", false, "Razonamiento avanzado"),
        ModelPreset("claude-3.7-sonnet", "Claude 3.7 Sonnet", "Anthropic", "https://api.anthropic.com/v1", "claude-3-7-sonnet-20250219", false, "Razonamiento extendido"),
        ModelPreset("gemini-1.5-pro", "Gemini 1.5 Pro", "Google", "https://generativelanguage.googleapis.com/v1beta", "gemini-1.5-pro", false, "Contexto largo"),
        ModelPreset("gemini-2.0-flash", "Gemini 2.0 Flash", "Google", "https://generativelanguage.googleapis.com/v1beta", "gemini-2.0-flash", false, "Rapido y multimodal"),
        ModelPreset("deepseek-chat", "DeepSeek Chat", "DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat", false, "Razonamiento y codigo"),
        ModelPreset("deepseek-r1", "DeepSeek R1", "DeepSeek", "https://api.deepseek.com/v1", "deepseek-reasoner", false, "Razonamiento profundo"),
        ModelPreset("ollama-llama3", "Llama 3 (Ollama)", "Ollama", "http://localhost:11434/v1", "llama3", false, "Modelo local via Ollama"),
        ModelPreset("ollama-mistral", "Mistral (Ollama)", "Ollama", "http://localhost:11434/v1", "mistral", false, "Modelo local via Ollama"),
        ModelPreset("ollama-llama3.3", "Llama 3.3 70B (Ollama)", "Ollama", "http://localhost:11434/v1", "llama3.3", false, "Razonamiento local avanzado")
    )

    val localPresets = listOf(
        ModelPreset("llama-3.2-3b", "Llama 3.2 3B", "Local", "", "llama-3.2-3b-instruct.gguf", true, "Modelo local ligero"),
        ModelPreset("mistral-7b", "Mistral 7B", "Local", "", "mistral-7b-instruct.gguf", true, "Razonamiento general"),
        ModelPreset("qwen-2.5-7b", "Qwen 2.5 7B", "Local", "", "qwen2.5-7b-instruct.gguf", true, "Multilingue"),
        ModelPreset("llama-3.3-70b", "Llama 3.3 70B", "Local", "", "llama-3.3-70b-instruct.gguf", true, "Razonamiento avanzado")
    )

    fun all() = cloudPresets + localPresets

    fun findById(id: String): ModelPreset? = all().firstOrNull { it.id == id }
}
