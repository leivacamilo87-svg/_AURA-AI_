package com.aura.ai.modules

enum class ModuleState { IMPLEMENTED_BASE, INTEGRATION_REQUIRED, NOT_IMPLEMENTED }
data class ModuleStatus(val id: String, val title: String, val state: ModuleState, val detail: String)

/** Single source of truth for capabilities shipped in this build; no UI-only feature is marked complete. */
object ModuleCatalog {
    val all = listOf(
        ModuleStatus("chat", "Chat e historial", ModuleState.IMPLEMENTED_BASE, "Chat local básico; el historial se cifra con AES-GCM y Android Keystore."),
        ModuleStatus("memory", "Memoria local", ModuleState.IMPLEMENTED_BASE, "SQLite: guardar, listar, buscar y borrar recuerdos. La base SQLite aún no está cifrada."),
        ModuleStatus("learning", "Importación de conocimientos", ModuleState.IMPLEMENTED_BASE, "Importa archivos de texto elegidos por el usuario, los fragmenta y guarda; no entrena pesos del modelo."),
        ModuleStatus("characters", "Perfiles de personaje", ModuleState.IMPLEMENTED_BASE, "Perfiles AURA, LUMEN y NOVA influyen en el prompt y locale TTS; no son agentes autónomos separados."),
        ModuleStatus("tts", "Voz de salida", ModuleState.IMPLEMENTED_BASE, "Android TextToSpeech; disponibilidad y voces dependen del motor instalado."),
        ModuleStatus("stt", "Reconocimiento de voz", ModuleState.IMPLEMENTED_BASE, "Botón de dictado, permiso de micrófono en tiempo de ejecución y servicio de reconocimiento Android instalado."),
        ModuleStatus("llm-remote", "LLM remoto compatible", ModuleState.IMPLEMENTED_BASE, "Cliente HTTPS tipo OpenAI integrado en el chat; endpoint, modelo y clave son configurables; clave cifrada en Android Keystore. Requiere proveedor y conexión."),
        ModuleStatus("llm-local", "LLM local GGUF", ModuleState.NOT_IMPLEMENTED, "Falta integrar NDK/JNI, llama.cpp, gestión de modelos GGUF y pruebas de memoria/temperatura."),
        ModuleStatus("ghost", "AURA Ghost", ModuleState.INTEGRATION_REQUIRED, "Historial y credencial API cifrados; confirmación de credencial Android. Falta cifrar memoria SQLite, biometría vinculada y bloqueo global."),
        ModuleStatus("updates", "Integridad de actualizaciones", ModuleState.IMPLEMENTED_BASE, "Verificación SHA-256; no descarga, instala ni ejecuta código automáticamente."),
        ModuleStatus("avatars", "Avatar 3D realista/anime", ModuleState.NOT_IMPLEMENTED, "Faltan modelos 3D, rig, animaciones, renderizador y sincronización labial."),
        ModuleStatus("media", "Generación de imágenes y vídeo", ModuleState.NOT_IMPLEMENTED, "Faltan motores/proveedores reales, contratos, credenciales y gestión de recursos."),
        ModuleStatus("vpn", "AURA VPN", ModuleState.NOT_IMPLEMENTED, "Falta integrar WireGuard, VpnService, servidor, claves y pruebas de fugas DNS/kill switch."),
        ModuleStatus("evolution", "Autodesarrollo", ModuleState.NOT_IMPLEMENTED, "Falta sandbox de compilación, revisión, pruebas aisladas, firma, distribución y rollback." )
    )
}
