package com.aura.ai.modules.adult

import android.content.Context
import android.content.SharedPreferences

/**
 * Gestiona el modo adulto (+18) de forma segura y opcional.
 *
 * Reglas de seguridad:
 *  - Siempre requiere confirmacion de mayoria de edad.
 *  - El contenido sexual solo puede involucrar adultos ficticios o adultos reales con consentimiento.
 *  - No se generan imagenes intimas de personas reales sin consentimiento explicito.
 *  - No se usan menores ni personajes que aparenten ser menores en contextos sexuales.
 *  - La memoria adulta se guarda separada de la memoria general y se puede borrar.
 */
class AdultModeManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("aura_adult", Context.MODE_PRIVATE)

    enum class ContentLevel { NORMAL, ROMANTIC, ADULT }

    data class AdultSettings(
        val enabled: Boolean = false,
        val ageConfirmed: Boolean = false,
        val contentLevel: ContentLevel = ContentLevel.NORMAL,
        val pinProtected: Boolean = false,
        val separateMemory: Boolean = true
    )

    fun load(): AdultSettings = AdultSettings(
        enabled = prefs.getBoolean("enabled", false),
        ageConfirmed = prefs.getBoolean("age_confirmed", false),
        contentLevel = ContentLevel.valueOf(prefs.getString("content_level", ContentLevel.NORMAL.name) ?: ContentLevel.NORMAL.name),
        pinProtected = prefs.getBoolean("pin_protected", false),
        separateMemory = prefs.getBoolean("separate_memory", true)
    )

    fun setEnabled(enabled: Boolean, ageConfirmed: Boolean): Boolean {
        if (enabled && !ageConfirmed) return false
        prefs.edit()
            .putBoolean("enabled", enabled)
            .putBoolean("age_confirmed", ageConfirmed || load().ageConfirmed)
            .apply()
        return true
    }

    fun confirmAge(): Boolean {
        prefs.edit().putBoolean("age_confirmed", true).apply()
        return true
    }

    fun setContentLevel(level: ContentLevel) {
        prefs.edit().putString("content_level", level.name).apply()
    }

    fun setPinProtected(enabled: Boolean) {
        prefs.edit().putBoolean("pin_protected", enabled).apply()
    }

    fun setSeparateMemory(enabled: Boolean) {
        prefs.edit().putBoolean("separate_memory", enabled).apply()
    }

    fun disableCompletely() {
        prefs.edit().clear().apply()
    }

    fun isAdultEnabled(): Boolean = load().enabled && load().ageConfirmed

    /** Prefijo para claves de memoria adulta, separadas de la memoria general. */
    fun memoryKey(base: String): String =
        if (load().separateMemory) "adult_$base" else base
}
