package com.aura.ai.modules.intelligence

import android.content.Context
import com.aura.ai.modules.security.SecretStore

data class ModelConnection(
    val endpoint: String,
    val apiKey: String,
    val model: String
)

data class AdvancedParams(
    val temperature: Double = 0.7,
    val maxTokens: Int = 2048,
    val topP: Double = 1.0,
    val streamEnabled: Boolean = true
)

/**
 * Configuración avanzada del modelo con parámetros de采样 y proveedor.
 * La API key se cifra con Android Keystore.
 */
class ModelSettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("aura_model_settings", Context.MODE_PRIVATE)
    private val secrets = SecretStore(context)

    fun read() = ModelConnection(
        prefs.getString("endpoint", "") ?: "",
        secrets.get("remote_api_key").orEmpty(),
        prefs.getString("model", "") ?: ""
    )
    
    fun readAdvancedParams() = AdvancedParams(
        temperature = prefs.getFloat("temperature", 0.7f).toDouble(),
        maxTokens = prefs.getInt("max_tokens", 2048),
        topP = prefs.getFloat("top_p", 1.0f).toDouble(),
        streamEnabled = prefs.getBoolean("stream_enabled", true)
    )

    fun remoteConsent(): Boolean = prefs.getBoolean("remote_consent", false)

    fun setRemoteConsent(enabled: Boolean) {
        prefs.edit().putBoolean("remote_consent", enabled).apply()
    }

    fun save(value: ModelConnection) {
        require(value.endpoint.isBlank() || value.endpoint.startsWith("https://", ignoreCase = true)) {
            "Usa HTTPS para el endpoint remoto."
        }
        prefs.edit()
            .putString("endpoint", value.endpoint.trim())
            .putString("model", value.model.trim())
            .apply()
        if (value.apiKey.isNotBlank()) {
            secrets.put("remote_api_key", value.apiKey.trim())
        }
    }
    
    fun saveAdvancedParams(params: AdvancedParams) {
        prefs.edit()
            .putFloat("temperature", params.temperature.toFloat())
            .putInt("max_tokens", params.maxTokens)
            .putFloat("top_p", params.topP.toFloat())
            .putBoolean("stream_enabled", params.streamEnabled)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
        secrets.clear("remote_api_key")
    }
}
