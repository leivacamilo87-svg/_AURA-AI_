package com.aura.ai.core

/** Offline starter engine. It is deliberately transparent: this is not an LLM. */
object AuraEngine {
    fun reply(input: String, character: String = "AURA"): String {
        val text = input.trim().lowercase()
        val greeting = when (character) {
            "LUMEN" -> "Estoy aquí contigo."
            "NOVA" -> "¡Vamos a explorar esa idea!"
            else -> "Estoy aquí."
        }
        return when {
            text.matches(Regex(".*\\b(hola|buenas|hey|holi)\\b.*")) -> "$greeting Soy $character, el perfil local de AURA AI."
            text.contains("quién eres") || text.contains("quien eres") -> "Soy $character, un perfil de AURA AI. Esta versión utiliza respuestas locales básicas; todavía no tiene conectado un modelo de lenguaje generativo."
            text.contains("qué puedes hacer") || text.contains("que puedes hacer") -> "En esta versión puedo mantener una conversación básica sin conexión, cambiar entre perfiles y guardar el historial localmente. Las funciones avanzadas aún deben integrarse."
            text.contains("aura") && (text.contains("proyecto") || text.contains("app") || text.contains("aplicación")) -> "AURA AI está en su primera base ejecutable. El siguiente paso es integrar y probar un modelo LLM local, memoria semántica y después voz y avatares."
            else -> "He recibido tu mensaje. Esta compilación todavía no incluye un modelo de IA generativa, así que no puedo razonar libremente sobre ese tema sin inventar una respuesta. Cuando integremos un modelo local o un proveedor que autorices, podré responder de forma mucho más amplia."
        }
    }
}
