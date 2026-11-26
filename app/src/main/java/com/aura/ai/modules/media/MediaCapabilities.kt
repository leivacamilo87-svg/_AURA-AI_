package com.aura.ai.modules.media
/** Honest capability report: it never claims generated media without a real engine/provider. */
data class MediaCapabilities(val imageGeneration: Boolean, val videoGeneration: Boolean, val avatar3d: Boolean, val details: List<String>) {
    companion object { fun current() = MediaCapabilities(false, false, false, listOf("Imágenes: falta integrar un motor de difusión o proveedor.", "Vídeo: requiere motor dedicado y recursos considerables.", "Avatar 3D: requiere modelos, rig, animaciones y renderizador; el orbe 2D sí existe.")) }
}
