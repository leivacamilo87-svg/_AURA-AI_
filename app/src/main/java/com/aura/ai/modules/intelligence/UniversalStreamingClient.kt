package com.aura.ai.modules.intelligence

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Cliente universal con streaming SSE para OpenAI, Anthropic, Gemini y APIs compatibles.
 * Soporta respuestas en tiempo real token por token.
 */
class UniversalStreamingClient {
    
    data class ChatMessage(val role: String, val content: String)
    
    data class CompletionParams(
        val temperature: Double = 0.7,
        val maxTokens: Int = 2048,
        val topP: Double = 1.0,
        val stream: Boolean = true
    )
    
    sealed class StreamEvent {
        data class Token(val text: String) : StreamEvent()
        data class Done(val usage: Map<String, Int>?) : StreamEvent()
        data class Error(val message: String) : StreamEvent()
    }
    
    /**
     * Stream de tokens desde cualquier proveedor compatible.
     * Soporta OpenAI, Anthropic, Gemini y variantes.
     */
    fun streamCompletion(
        connection: ModelConnection,
        messages: List<ChatMessage>,
        params: CompletionParams = CompletionParams(),
        timeoutMs: Int = 60_000
    ): Flow<StreamEvent> = flow {
        require(connection.endpoint.startsWith("https://", true)) { 
            "Se requiere HTTPS para el endpoint remoto." 
        }
        
        val provider = detectProvider(connection.endpoint)
        
        try {
            when (provider) {
                Provider.OPENAI -> streamOpenAI(connection, messages, params, timeoutMs)
                Provider.ANTHROPIC -> streamAnthropic(connection, messages, params, timeoutMs)
                Provider.GEMINI -> streamGemini(connection, messages, params, timeoutMs)
                Provider.CUSTOM -> streamOpenAI(connection, messages, params, timeoutMs)
            }.collect { emit(it) }
        } catch (e: Exception) {
            emit(StreamEvent.Error(e.message ?: "Error desconocido"))
        }
    }
    
    private enum class Provider { OPENAI, ANTHROPIC, GEMINI, CUSTOM }
    
    private fun detectProvider(endpoint: String): Provider = when {
        endpoint.contains("api.anthropic.com", true) -> Provider.ANTHROPIC
        endpoint.contains("generativelanguage.googleapis.com", true) -> Provider.GEMINI
        endpoint.contains("api.openai.com", true) -> Provider.OPENAI
        else -> Provider.CUSTOM
    }
    
    private suspend fun streamOpenAI(
        connection: ModelConnection,
        messages: List<ChatMessage>,
        params: CompletionParams,
        timeoutMs: Int
    ): Flow<StreamEvent> = flow {
        val url = connection.endpoint.trimEnd('/') + "/chat/completions"
        val body = JSONObject().apply {
            put("model", connection.model)
            put("messages", JSONArray().apply {
                messages.forEach { msg ->
                    put(JSONObject().put("role", msg.role).put("content", msg.content))
                }
            })
            put("temperature", params.temperature)
            put("max_tokens", params.maxTokens)
            put("top_p", params.topP)
            put("stream", params.stream)
        }
        
        val http = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            if (connection.apiKey.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer ${connection.apiKey}")
            }
        }
        
        http.outputStream.use { it.write(body.toString().toByteArray()) }
        
        val code = http.responseCode
        if (code !in 200..299) {
            val err = http.errorStream?.bufferedReader()?.readText() ?: ""
            throw RuntimeException("HTTP $code: ${err.take(200)}")
        }
        
        var usage: Map<String, Int>? = null
        
        http.inputStream.bufferedReader().useLines { lines ->
            lines.forEach { line ->
                when {
                    line.startsWith("data: ") -> {
                        val data = line.removePrefix("data: ").trim()
                        if (data == "[DONE]") {
                            emit(StreamEvent.Done(usage))
                        } else {
                            try {
                                val json = JSONObject(data)
                                val delta = json.optJSONArray("choices")
                                    ?.optJSONObject(0)
                                    ?.optJSONObject("delta")
                                val token = delta?.optString("content", "")
                                if (!token.isNullOrEmpty()) {
                                    emit(StreamEvent.Token(token))
                                }
                                json.optJSONObject("usage")?.let { u ->
                                    usage = mapOf(
                                        "prompt_tokens" to u.optInt("prompt_tokens", 0),
                                        "completion_tokens" to u.optInt("completion_tokens", 0),
                                        "total_tokens" to u.optInt("total_tokens", 0)
                                    )
                                }
                            } catch (_: Exception) {}
                        }
                    }
                }
            }
        }
        
        http.disconnect()
    }
    
    private suspend fun streamAnthropic(
        connection: ModelConnection,
        messages: List<ChatMessage>,
        params: CompletionParams,
        timeoutMs: Int
    ): Flow<StreamEvent> = flow {
        val url = connection.endpoint.trimEnd('/') + "/messages"
        
        // Anthropic requiere system separado
        val systemMsg = messages.find { it.role == "system" }?.content ?: ""
        val userMsgs = messages.filter { it.role != "system" }
        
        val body = JSONObject().apply {
            put("model", connection.model)
            put("max_tokens", params.maxTokens)
            put("temperature", params.temperature)
            put("stream", true)
            if (systemMsg.isNotBlank()) put("system", systemMsg)
            put("messages", JSONArray().apply {
                userMsgs.forEach { msg ->
                    put(JSONObject().put("role", msg.role).put("content", msg.content))
                }
            })
        }
        
        val http = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-api-key", connection.apiKey)
            setRequestProperty("anthropic-version", "2023-06-01")
        }
        
        http.outputStream.use { it.write(body.toString().toByteArray()) }
        
        val code = http.responseCode
        if (code !in 200..299) {
            val err = http.errorStream?.bufferedReader()?.readText() ?: ""
            throw RuntimeException("Anthropic HTTP $code: ${err.take(200)}")
        }
        
        http.inputStream.bufferedReader().useLines { lines ->
            lines.forEach { line ->
                when {
                    line.startsWith("event:") -> {
                        val eventType = line.removePrefix("event:").trim()
                        if (eventType == "message_stop") {
                            emit(StreamEvent.Done(null))
                        }
                    }
                    line.startsWith("data: ") -> {
                        val data = line.removePrefix("data: ").trim()
                        try {
                            val json = JSONObject(data)
                            if (json.optString("type") == "content_block_delta") {
                                val delta = json.optJSONObject("delta")
                                val text = delta?.optString("text", "")
                                if (!text.isNullOrEmpty()) {
                                    emit(StreamEvent.Token(text))
                                }
                            }
                        } catch (_: Exception) {}
                    }
                }
            }
        }
        
        http.disconnect()
    }
    
    private suspend fun streamGemini(
        connection: ModelConnection,
        messages: List<ChatMessage>,
        params: CompletionParams,
        timeoutMs: Int
    ): Flow<StreamEvent> = flow {
        // Gemini usa generateContent con streamGenerateContent para SSE
        val url = connection.endpoint.trimEnd('/') + "/models/${connection.model}:streamGenerateContent?key=${connection.apiKey}&alt=sse"
        
        val contents = JSONArray()
        messages.filter { it.role != "system" }.forEach { msg ->
            contents.put(JSONObject().apply {
                put("role", if (msg.role == "assistant") "model" else "user")
                put("parts", JSONArray().put(JSONObject().put("text", msg.content)))
            })
        }
        
        val body = JSONObject().apply {
            put("contents", contents)
            put("generationConfig", JSONObject().apply {
                put("temperature", params.temperature)
                put("maxOutputTokens", params.maxTokens)
                put("topP", params.topP)
            })
        }
        
        val http = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }
        
        http.outputStream.use { it.write(body.toString().toByteArray()) }
        
        val code = http.responseCode
        if (code !in 200..299) {
            val err = http.errorStream?.bufferedReader()?.readText() ?: ""
            throw RuntimeException("Gemini HTTP $code: ${err.take(200)}")
        }
        
        http.inputStream.bufferedReader().useLines { lines ->
            lines.forEach { line ->
                if (line.startsWith("data: ")) {
                    val data = line.removePrefix("data: ").trim()
                    try {
                        val json = JSONObject(data)
                        val candidates = json.optJSONArray("candidates")
                        val text = candidates?.optJSONObject(0)
                            ?.optJSONObject("content")
                            ?.optJSONArray("parts")
                            ?.optJSONObject(0)
                            ?.optString("text", "")
                        if (!text.isNullOrEmpty()) {
                            emit(StreamEvent.Token(text))
                        }
                    } catch (_: Exception) {}
                }
            }
        }
        
        emit(StreamEvent.Done(null))
        http.disconnect()
    }
}
