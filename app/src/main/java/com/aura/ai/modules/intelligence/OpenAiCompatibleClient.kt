package com.aura.ai.modules.intelligence

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** OpenAI-compatible HTTPS chat client. Must be called on Dispatchers.IO. */
class OpenAiCompatibleClient {
    fun complete(connection: ModelConnection, systemPrompt: String, userPrompt: String, timeoutMs: Int = 45_000): String {
        require(connection.endpoint.startsWith("https://", true)) { "Configura un endpoint HTTPS válido." }
        require(connection.model.isNotBlank()) { "Falta el nombre del modelo." }
        val endpoint = connection.endpoint.trimEnd('/') + "/chat/completions"
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", systemPrompt))
            .put(JSONObject().put("role", "user").put("content", userPrompt))
        val body = JSONObject().put("model", connection.model).put("messages", messages)
        val http = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            if (connection.apiKey.isNotBlank()) setRequestProperty("Authorization", "Bearer ${connection.apiKey}")
        }
        try {
            http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val stream = if (code in 200..299) http.inputStream else http.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("Proveedor respondió HTTP $code: ${response.take(350)}")
            return JSONObject(response).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content").trim()
        } finally { http.disconnect() }
    }
}
